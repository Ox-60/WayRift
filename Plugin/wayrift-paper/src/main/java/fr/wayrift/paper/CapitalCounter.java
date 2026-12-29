package fr.wayrift.paper;

import fr.wayrift.economy.CapitalMineral;
import fr.wayrift.economy.SqlEconomyRepository;
import fr.wayrift.economy.SqlEconomyRepository.Participant;
import fr.wayrift.player.SqlBodyRepository;
import java.time.Clock;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import org.bukkit.block.Block;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;

final class CapitalCounter implements Listener {
    private static final double REACH_SQUARED = 25;
    private final WayRiftPlugin plugin;
    private final PlayerIdentity identity;
    private final PlayerComa coma;
    private final SqlEconomyRepository economy;
    private final SqlBodyRepository inventoryRecovery;
    private final Clock clock;
    private final CounterLocation position;
    private final Map<UUID, Quote> quotes = new HashMap<>();

    CapitalCounter(WayRiftPlugin plugin, PlayerIdentity identity, PlayerComa coma, SqlEconomyRepository economy,
            SqlBodyRepository inventoryRecovery, Clock clock, CounterLocation position) {
        this.plugin = plugin;
        this.identity = identity;
        this.coma = coma;
        this.economy = economy;
        this.inventoryRecovery = inventoryRecovery;
        this.clock = clock;
        this.position = position;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void interact(PlayerInteractEvent event) {
        Block block = event.getClickedBlock();
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK || event.getHand() != EquipmentSlot.HAND
                || block == null || !position.matches(block)) return;
        Player player = event.getPlayer();
        event.setCancelled(true);
        reset(player.getUniqueId());
        if (!atCounter(player) || !plugin.canUseEconomy(player)) return;
        ItemStack held = player.getInventory().getItemInMainHand();
        CapitalMineral mineral;
        try {
            mineral = CapitalMineral.valueOf(held.getType().name());
        } catch (IllegalArgumentException invalid) {
            player.sendMessage("Tiens en main une pile de minerais acceptée par la Capitale.");
            return;
        }
        if (!held.isSimilar(new ItemStack(held.getType())) || held.getAmount() < 1 || held.getAmount() > 64) {
            player.sendMessage("Le comptoir accepte les ressources vanilla de 1 à 64 unités.");
            return;
        }
        UUID character = coma.racketCharacter(player, false);
        if (character == null) return;
        UUID id = UUID.randomUUID();
        var quote = new Quote(id, character, mineral, held.clone(), player.getInventory().getHeldItemSlot(), clock.instant().plusSeconds(60));
        quotes.put(player.getUniqueId(), quote);
        player.sendMessage("La Capitale propose " + mineral.total(held.getAmount()) + "¢ pour " + held.getAmount()
                + " unités à " + mineral.unitPrice() + "¢ l’unité.");
        player.sendMessage(OfflineBodies.choice("[Vendre la pile]", "/wayrift:oboles vendre " + id));
    }

    void reset(UUID account) { quotes.remove(account); }

    void confirm(Player player, String token) {
        UUID account = player.getUniqueId();
        Quote quote = quotes.get(account);
        if (quote == null || !quote.id().toString().equals(token) || !clock.instant().isBefore(quote.expires())) {
            player.sendMessage("Cette offre de rachat a expiré.");
            return;
        }
        quotes.remove(account);
        if (!atCounter(player) || !plugin.canUseEconomy(player)) { player.sendMessage("Reviens au comptoir pour vendre."); return; }
        player.closeInventory();
        if (player.getInventory().getHeldItemSlot() != quote.slot() || !quote.items().equals(player.getInventory().getItemInMainHand())) {
            player.sendMessage("La pile a changé. Demande une nouvelle offre au comptoir.");
            return;
        }
        if (!coma.beginInventoryTransfer(player, quote.character(), false, quote.id())) return;
        try { player.saveData(); }
        catch (RuntimeException error) {
            coma.endInventoryTransfer(player, quote.id());
            player.sendMessage(PlayerIdentity.UNAVAILABLE);
            return;
        }
        Participant participant = new Participant(account, quote.character());
        int quantity = quote.items().getAmount();
        identity.query(() -> economy.buyMinerals(quote.id(), participant, quote.mineral(), quantity, quote.slot(), clock.instant()))
                .whenComplete((paid, error) -> plugin.onMain(() -> {
                    if (!player.isOnline() || !coma.inventoryTransferInProgress(player, quote.id())) return;
                    if (error instanceof IllegalStateException || error == null && !paid) {
                        coma.endInventoryTransfer(player, quote.id());
                        player.sendMessage(error == null ? "Cette vente est déjà enregistrée." : error.getMessage());
                        return;
                    }
                    if (error != null) { pending(player); return; }
                    try {
                        OfflineBodies.apply(player, new SqlBodyRepository.Slot(quote.slot(), null));
                        player.saveData();
                    } catch (RuntimeException failure) { pending(player); return; }
                    identity.query(() -> {
                        inventoryRecovery.liveRestored(quote.character(), quote.id());
                        return null;
                    }).whenComplete((ignored, failure) -> plugin.onMain(() -> {
                        if (!player.isOnline() || !coma.inventoryTransferInProgress(player, quote.id())) return;
                        if (failure != null) { pending(player); return; }
                        coma.endInventoryTransfer(player, quote.id());
                        player.sendMessage("Vente enregistrée : +" + quote.mineral().total(quantity) + "¢.");
                    }));
                }));
    }

    private static void pending(Player player) {
        player.sendMessage("État de la vente à vérifier. Reconnecte-toi pour la reprise de l’inventaire.");
    }

    private boolean atCounter(Player player) {
        var location = player.getLocation();
        if (!position.world().equals(location.getWorld().getName())) return false;
        double dx = location.getX() - position.x() - 0.5;
        double dy = location.getY() - position.y() - 0.5;
        double dz = location.getZ() - position.z() - 0.5;
        return dx * dx + dy * dy + dz * dz <= REACH_SQUARED;
    }

    record CounterLocation(String world, int x, int y, int z) {
        static CounterLocation read(FileConfiguration configuration) {
            String prefix = "economy.capital-counter.";
            String world = configuration.getString(prefix + "world", "").strip();
            return world.isEmpty() ? null : new CounterLocation(world, configuration.getInt(prefix + "x"),
                    configuration.getInt(prefix + "y"), configuration.getInt(prefix + "z"));
        }

        boolean matches(Block block) {
            return world.equals(block.getWorld().getName()) && x == block.getX() && y == block.getY() && z == block.getZ();
        }
    }

    private record Quote(UUID id, UUID character, CapitalMineral mineral, ItemStack items, int slot, Instant expires) {}
}
