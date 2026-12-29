package fr.wayrift.paper;

import fr.wayrift.player.SqlBodyRepository;
import fr.wayrift.player.SqlBodyRepository.Receipt;
import fr.wayrift.player.SqlBodyRepository.Recovery;
import fr.wayrift.player.SqlBodyRepository.Slot;
import fr.wayrift.player.SqlComaRepository.Coma;
import java.time.Clock;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

final class OfflineBodies {
    private record Chunk(UUID world, int x, int z) {
        static Chunk at(Location location) {
            return new Chunk(location.getWorld().getUID(), location.getBlockX() >> 4, location.getBlockZ() >> 4);
        }
    }

    static final class Body {
        private final UUID account;
        private final Coma coma;
        private final Location position;
        private ArmorStand anchor;
        private boolean live;

        Body(UUID account, Coma coma, Location position) {
            this.account = account;
            this.coma = coma;
            this.position = position;
        }

        UUID account() { return account; }
        Coma coma() { return coma; }
        boolean live() { return live; }
    }
    private final WayRiftPlugin plugin;
    private final PlayerIdentity identity;
    private final SqlBodyRepository repository;
    private final Clock clock;
    private final ComaHub hub;
    private final Map<UUID, Body> bodies = new HashMap<>();
    private final Map<UUID, UUID> inspections = new HashMap<>();

    OfflineBodies(WayRiftPlugin plugin, PlayerIdentity identity, SqlBodyRepository repository, Clock clock) {
        this.plugin = plugin;
        this.identity = identity;
        this.repository = repository;
        this.clock = clock;
        this.hub = new ComaHub(plugin);
    }

    ComaHub hub() { return hub; }

    boolean hasBody(UUID account) { return bodies.containsKey(account); }

    boolean reachableLive(Player actor, Player patient) {
        Body body = bodies.get(patient.getUniqueId());
        return body != null && body.live() && reachable(actor, body);
    }

    void showLive(Player player, Coma coma, Location position) {
        remove(player.getUniqueId());
        Body body = new Body(player.getUniqueId(), coma, position);
        body.live = true;
        bodies.put(body.account(), body);
        show(body);
    }

    void disconnect(Player player, Coma coma) {
        disconnect(player, coma, null);
    }

    void disconnect(Player player, Coma coma, Recovery recovery) {
        UUID account = player.getUniqueId();
        Location position = hub.origin(player);
        if (position == null) position = player.getLocation();
        Location bodyPosition = position;
        remove(account);
        List<Slot> snapshot = snapshot(player);
        if (recovery != null) {
            Slot remainder = recovery.remainder();
            snapshot.removeIf(slot -> slot.index() == remainder.index());
            if (remainder.payload() != null) snapshot.add(remainder);
        }
        identity.query(() -> {
            boolean saved = repository.capture(coma, snapshot);
            if (saved && recovery != null) repository.liveRestored(coma.characterId(), recovery.receipt());
            return saved;
        }).whenComplete((saved, error) -> plugin.onMain(() -> {
            if (error != null) {
                plugin.getLogger().warning("Impossible de sauvegarder un corps hors ligne.");
                return;
            }
            Player connected = plugin.getServer().getPlayer(account);
            if (!saved || connected != null && connected.isOnline() || bodies.containsKey(account)) return;
            Body body = new Body(account, coma, bodyPosition);
            bodies.put(account, body);
            show(body);
        }));
    }

    private static ArmorStand spawn(Location position) {
        return position.getWorld().spawn(position, ArmorStand.class, stand -> {
            stand.setGravity(false);
            stand.setInvulnerable(true);
            stand.setPersistent(false);
            stand.setCanTick(false);
            stand.addDisabledSlots(org.bukkit.inventory.EquipmentSlot.HAND, org.bukkit.inventory.EquipmentSlot.OFF_HAND,
                    org.bukkit.inventory.EquipmentSlot.HEAD, org.bukkit.inventory.EquipmentSlot.CHEST,
                    org.bukkit.inventory.EquipmentSlot.LEGS, org.bukkit.inventory.EquipmentSlot.FEET);
        });
    }

    Body byEntity(UUID entity) {
        return bodies.values().stream().filter(body -> body.anchor != null && body.anchor.getUniqueId().equals(entity))
                .findFirst().orElse(null);
    }

    boolean reachable(Player player, Body body) {
        return bodies.get(body.account()) == body && body.anchor != null && body.anchor.isValid()
                && player.getWorld().equals(body.position.getWorld())
                && player.getLocation().distanceSquared(body.position) <= 4;
    }

    void remove(UUID account) {
        Body body = bodies.remove(account);
        if (body != null) hide(body);
    }

    void chunk(org.bukkit.Chunk chunk, boolean loaded) {
        var key = new Chunk(chunk.getWorld().getUID(), chunk.getX(), chunk.getZ());
        for (Body body : bodies.values()) {
            if (!Chunk.at(body.position).equals(key)) continue;
            if (loaded) show(body);
            else hide(body);
        }
    }

    private static void show(Body body) {
        Chunk key = Chunk.at(body.position);
        if (body.anchor == null && body.position.getWorld().isChunkLoaded(key.x(), key.z())) {
            body.anchor = spawn(body.position);
        }
    }

    private void hide(Body body) {
        if (body.anchor == null) return;
        UUID entity = body.anchor.getUniqueId();
        inspections.values().removeIf(entity::equals);
        body.anchor.remove();
        body.anchor = null;
    }

    void close() {
        for (UUID account : List.copyOf(bodies.keySet())) remove(account);
    }

    Optional<List<Slot>> contents(Coma coma) throws java.sql.SQLException {
        return repository.contents(coma.episode());
    }

    void restore(Player player, List<Slot> contents) {
        var items = new ItemStack[player.getInventory().getSize()];
        for (Slot slot : contents) items[slot.index()] = ItemStack.deserializeBytes(slot.payload());
        player.getInventory().setContents(items);
        player.saveData();
    }

    void restored(Coma coma) throws java.sql.SQLException { repository.restoreComplete(coma.episode()); }

    Recovery recovery(UUID character) throws java.sql.SQLException { return repository.recovery(character).orElse(null); }
    void recovered(UUID character, UUID receipt) throws java.sql.SQLException { repository.liveRestored(character, receipt); }

    static void apply(Player target, Slot slot) {
        target.getInventory().setItem(slot.index(), slot.payload() == null ? null : ItemStack.deserializeBytes(slot.payload()));
    }

    void inspect(Player actor, Body body) {
        if (!reachable(actor, body)) return;
        inspections.put(actor.getUniqueId(), body.anchor.getUniqueId());
        identity.query(() -> contents(body.coma())).whenComplete((contents, error) -> plugin.onMain(() -> {
            if (!actor.isOnline() || !reachable(actor, body)) return;
            if (error != null) { actor.sendMessage(PlayerIdentity.UNAVAILABLE); return; }
            if (contents.isEmpty() || contents.orElseThrow().isEmpty()) { actor.sendMessage("Le corps ne contient plus d’objet."); return; }
            for (Slot slot : contents.orElseThrow()) {
                ItemStack stack = ItemStack.deserializeBytes(slot.payload());
                String action = "/wayrift:coma prendre " + body.anchor.getUniqueId() + " " + slot.index() + " ";
                actor.sendMessage(stack.effectiveName().append(Component.text(" ×" + stack.getAmount() + " "))
                        .append(choice("[1] ", action + "un")).append(choice("[Moitié] ", action + "moitie"))
                        .append(choice("[Pile]", action + "pile")));
            }
        }));
    }

    void take(Player actor, UUID character, UUID entity, int index, String amount) {
        Body body = byEntity(entity);
        if (body == null || !entity.equals(inspections.get(actor.getUniqueId())) || !reachable(actor, body)) return;
        if (!List.of("un", "moitie", "pile").contains(amount)) return;
        identity.query(() -> contents(body.coma()).stream().flatMap(List::stream)
                .filter(slot -> slot.index() == index).findFirst()).whenComplete((slot, error) -> plugin.onMain(() -> {
            if (error != null) { actor.sendMessage(PlayerIdentity.UNAVAILABLE); return; }
            if (slot.isEmpty() || !actor.isOnline() || !reachable(actor, body) || !plugin.canLoot(actor, character)) return;
            byte[] expected = slot.orElseThrow().payload();
            ItemStack original = ItemStack.deserializeBytes(expected);
            int count = amount.equals("un") ? 1 : amount.equals("moitie") ? Math.max(1, original.getAmount() / 2) : original.getAmount();
            ItemStack taken = original.asQuantity(count);
            if (!fits(actor, taken)) { actor.sendMessage("Ton inventaire est plein."); return; }
            byte[] payload = taken.serializeAsBytes();
            byte[] remainder = count == original.getAmount() ? null : original.asQuantity(original.getAmount() - count).serializeAsBytes();
            identity.query(() -> repository.take(body.coma(), actor.getUniqueId(), body.account(), character,
                    index, expected, payload, remainder, clock.instant())).whenComplete((receipt, denied) -> plugin.onMain(() -> {
                        if (!actor.isOnline()) return;
                        if (denied != null) {
                            actor.sendMessage(denied instanceof IllegalStateException ? denied.getMessage() : PlayerIdentity.UNAVAILABLE);
                            return;
                        }
                        if (receipt.isEmpty()) { actor.sendMessage("Cette pile a changé. Fouille de nouveau le corps."); return; }
                        if (plugin.canLoot(actor, character)) grant(actor, character, receipt.orElseThrow());
                    }));
        }));
    }

    void collect(Player player, UUID character) {
        identity.query(() -> repository.pending(character)).whenComplete((pending, error) -> plugin.onMain(() -> {
            if (error != null || !player.isOnline() || !plugin.canLoot(player, character)) return;
            for (Receipt receipt : pending) grant(player, character, receipt);
        }));
    }

    void grant(Player player, UUID character, Receipt receipt) {
        var key = new NamespacedKey(plugin, "loot_" + receipt.id());
        var data = player.getPersistentDataContainer();
        if (!data.has(key, PersistentDataType.BYTE)) {
            ItemStack stack = ItemStack.deserializeBytes(receipt.payload());
            if (!fits(player, stack)) {
                player.sendMessage("Prélèvement enregistré. Libère de la place puis fouille un corps ou reconnecte-toi pour le récupérer.");
                return;
            }
            ItemStack[] previous = java.util.Arrays.stream(player.getInventory().getStorageContents())
                    .map(item -> item == null ? null : item.clone()).toArray(ItemStack[]::new);
            try {
                if (!player.getInventory().addItem(stack).isEmpty()) {
                    player.getInventory().setStorageContents(previous);
                    return;
                }
                data.set(key, PersistentDataType.BYTE, (byte) 1);
                player.saveData();
            } catch (RuntimeException error) {
                player.getInventory().setStorageContents(previous);
                data.remove(key);
                player.sendMessage(PlayerIdentity.UNAVAILABLE);
                return;
            }
        }
        identity.query(() -> { repository.acknowledge(character, receipt.id()); return null; });
    }

    static boolean fits(Player player, ItemStack stack) {
        int remaining = stack.getAmount();
        int maximum = Math.min(stack.getMaxStackSize(), player.getInventory().getMaxStackSize());
        for (ItemStack item : player.getInventory().getStorageContents()) {
            if (item == null || item.getType().isAir()) remaining -= maximum;
            else if (item.isSimilar(stack)) remaining -= Math.max(0, maximum - item.getAmount());
            if (remaining <= 0) return true;
        }
        return false;
    }

    private static List<Slot> snapshot(Player player) {
        List<Slot> result = new ArrayList<>();
        ItemStack[] items = player.getInventory().getContents();
        for (int index = 0; index < items.length; index++) {
            ItemStack item = items[index];
            if (item != null && !item.getType().isAir()) result.add(new Slot(index, item.serializeAsBytes()));
        }
        return result;
    }

    static Component choice(String text, String action) { return Component.text(text).clickEvent(ClickEvent.runCommand(action)); }
}
