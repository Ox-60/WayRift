package fr.wayrift.paper;

import fr.wayrift.economy.SqlEconomyRepository;
import fr.wayrift.economy.SqlEconomyRepository.Participant;
import fr.wayrift.economy.SqlEconomyRepository.Salary;
import fr.wayrift.identity.CharacterIdentity;
import fr.wayrift.paper.api.GroupsApi;
import io.papermc.paper.event.player.AsyncChatEvent;
import java.time.Clock;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.inventory.EquipmentSlot;

final class PlayerEconomy implements Listener, CommandExecutor {
    private static final long SAMPLE_MS = 30_000;
    private final WayRiftPlugin plugin;
    private final PlayerIdentity identity;
    private final GroupsApi groups;
    private final SqlEconomyRepository storage;
    private final Clock clock;
    private final CapitalCounter counter;
    private final Map<UUID, Instant> salarySamples = new HashMap<>();
    private final Map<UUID, Draft> drafts = new ConcurrentHashMap<>();
    private final Map<UUID, Offer> offers = new HashMap<>();
    private final Map<UUID, UUID> pendingQuotes = new HashMap<>();

    PlayerEconomy(WayRiftPlugin plugin, PlayerIdentity identity, GroupsApi groups, SqlEconomyRepository storage, Clock clock,
            CapitalCounter counter) {
        this.plugin = plugin;
        this.identity = identity;
        this.groups = groups;
        this.storage = storage;
        this.clock = clock;
        this.counter = counter;
    }

    void start() { plugin.getServer().getScheduler().runTaskTimer(plugin, this::sample, 1, 600); }

    private void sample() {
        Instant now = clock.instant();
        for (Player player : plugin.getServer().getOnlinePlayers()) {
            UUID account = player.getUniqueId();
            if (!eligible(player)) {
                salarySamples.remove(account);
                continue;
            }
            Instant previous = salarySamples.put(account, now);
            if (previous != null) accrue(player, previous, now);
        }
    }

    private boolean eligible(Player player) {
        if (!groups.ready() || !plugin.canUseEconomy(player)) return false;
        try { return groups.memberships(player.getUniqueId()).isEmpty(); }
        catch (fr.wayrift.groups.domain.GroupException unavailable) { return false; }
    }

    private void accrue(Player player, Instant previous, Instant now) {
        long elapsed = Math.min(SAMPLE_MS, now.toEpochMilli() - previous.toEpochMilli());
        if (elapsed <= 0) return;
        Salary rank = salaryRank(player);
        profile(player.getUniqueId()).thenCompose(participant -> identity.query(() -> storage.salary(participant, rank, elapsed, now)))
                .whenComplete((paid, error) -> {
                    if (error == null && paid > 0) tell(player, "Salaire hors groupe : +" + paid + "¢.");
                });
    }

    private static Salary salaryRank(Player player) {
        if (player.hasPermission("wayrift.economy.salary.premium")) return Salary.VIP_PREMIUM;
        if (player.hasPermission("wayrift.economy.salary.vip-plus")) return Salary.VIP_PLUS;
        if (player.hasPermission("wayrift.economy.salary.vip")) return Salary.VIP;
        return Salary.PLAYER;
    }

    @EventHandler public void quit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        UUID account = player.getUniqueId();
        Instant previous = salarySamples.remove(account);
        if (previous != null && eligible(player) && !plugin.getServer().isStopping()) accrue(player, previous, clock.instant());
        resetSession(account);
    }

    void resetSession(UUID account) {
        if (counter != null) counter.reset(account);
        salarySamples.remove(account);
        drafts.remove(account);
        offers.remove(account);
        pendingQuotes.remove(account);
        drafts.values().removeIf(draft -> account.equals(draft.recipient()));
        offers.values().removeIf(offer -> account.equals(offer.recipient()));
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void interact(PlayerInteractEntityEvent event) {
        Player payer = event.getPlayer();
        if (event.getHand() != EquipmentSlot.HAND || !payer.isSneaking() || !payer.getInventory().getItemInMainHand().getType().isAir()
                || !(event.getRightClicked() instanceof Player recipient) || !canTrade(payer, recipient)) return;
        event.setCancelled(true);
        begin(payer, recipient.getUniqueId(), recipient.getName());
    }

    private void begin(Player payer, UUID recipient, String label) {
        UUID account = payer.getUniqueId();
        offers.remove(account);
        pendingQuotes.remove(account);
        drafts.put(account, new Draft(recipient, label, clock.instant().plusSeconds(60)));
        payer.sendMessage("Saisis le montant en oboles pour " + label + " dans le chat, ou écris « annuler ».");
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void chat(AsyncChatEvent event) {
        Player payer = event.getPlayer();
        UUID account = payer.getUniqueId();
        Draft draft = drafts.get(account);
        if (draft == null) return;
        if (!clock.instant().isBefore(draft.expires())) {
            drafts.remove(account, draft);
            return;
        }
        event.setCancelled(true);
        String input = PlainTextComponentSerializer.plainText().serialize(event.message()).strip();
        plugin.onMain(() -> {
            if (drafts.get(account) != draft || !payer.isOnline() || !plugin.canUseEconomy(payer)) return;
            if (input.equalsIgnoreCase("annuler")) {
                drafts.remove(account, draft);
                payer.sendMessage("Paiement annulé.");
                return;
            }
            long amount;
            try { amount = Long.parseLong(input); }
            catch (NumberFormatException invalid) { amount = 0; }
            if (amount <= 0) { payer.sendMessage("Indique un nombre entier positif d’oboles."); return; }
            drafts.remove(account, draft);
            propose(payer, draft.recipient(), draft.label(), amount);
        });
    }

    private void propose(Player payer, UUID recipient, String label, long amount) {
        Player target = recipient == null ? null : plugin.getServer().getPlayer(recipient);
        if (recipient != null && !canTrade(payer, target)) { payer.sendMessage("Le destinataire doit être disponible à proximité."); return; }
        UUID account = payer.getUniqueId();
        UUID quote = UUID.randomUUID();
        pendingQuotes.put(account, quote);
        var recipientProfile = recipient == null ? CompletableFuture.<Participant>completedFuture(null) : profile(recipient);
        profile(payer.getUniqueId()).thenCombine(recipientProfile, (sender, receiver) ->
                new Offer(quote, sender, receiver, amount, label, clock.instant().plusSeconds(60)))
                .whenComplete((offer, error) -> plugin.onMain(() -> {
                    if (!pendingQuotes.remove(account, quote) || !payer.isOnline() || !plugin.canUseEconomy(payer)) return;
                    if (error != null) { payer.sendMessage(reason(error)); return; }
                    offers.put(payer.getUniqueId(), offer);
                    payer.sendMessage("Verser " + amount + "¢ à " + label + " ?");
                    payer.sendMessage(OfflineBodies.choice("[Confirmer le paiement] ", "/wayrift:oboles confirmer " + offer.id())
                            .append(Component.space()).append(OfflineBodies.choice("[Annuler]", "/wayrift:oboles annuler " + offer.id())));
                }));
    }

    @Override public boolean onCommand(CommandSender sender, Command command, String label, String[] arguments) {
        if (arguments.length == 1 && arguments[0].equals("capitale")) {
            if (!sender.hasPermission("wayrift.economy.capital.inspect")) {
                sender.sendMessage("La consultation de la trésorerie est réservée au staff autorisé.");
                return true;
            }
            identity.query(storage::capital).whenComplete((capital, error) -> plugin.onMain(() ->
                    sender.sendMessage(error == null ? "Trésorerie de la Capitale : " + capital.balance() + "¢. Recettes des soins : "
                            + capital.totalCareIncome() + "¢. Versements directs : " + capital.totalDeposits()
                            + "¢. Achats de minerais : " + capital.totalMineralSpend() + "¢." : reason(error))));
            return true;
        }
        if (!(sender instanceof Player player) || !plugin.canUseEconomy(player)) {
            sender.sendMessage("Ton personnage doit être disponible pour utiliser ses oboles.");
            return true;
        }
        UUID account = player.getUniqueId();
        if (arguments.length == 0) {
            profile(account).thenCompose(participant -> identity.query(() -> storage.balance(participant)))
                    .whenComplete((balance, error) -> plugin.onMain(() -> {
                        if (!player.isOnline() || !plugin.canUseEconomy(player)) return;
                        if (error != null) { player.sendMessage(reason(error)); return; }
                        player.sendMessage("Ton solde : " + balance + "¢.");
                        player.sendMessage(OfflineBodies.choice("[Verser à la Capitale]", "/wayrift:oboles verser"));
                    }));
        } else if (arguments.length == 1 && arguments[0].equals("verser")) begin(player, null, "la Capitale");
        else if (arguments.length == 2 && arguments[0].equals("vendre") && counter != null) counter.confirm(player, arguments[1]);
        else if (arguments.length == 2 && (arguments[0].equals("confirmer") || arguments[0].equals("annuler"))) {
            Offer offer = offers.get(account);
            if (offer == null || !offer.id().toString().equals(arguments[1]) || !clock.instant().isBefore(offer.expires())) {
                player.sendMessage("Cette proposition n’est plus valide.");
            } else {
                offers.remove(account, offer);
                if (arguments[0].equals("confirmer")) commit(player, offer);
                else player.sendMessage("Paiement annulé.");
            }
        } else return false;
        return true;
    }

    private void commit(Player player, Offer offer) {
        Player target = offer.recipient() == null ? null : plugin.getServer().getPlayer(offer.recipient());
        if (offer.recipient() != null && !canTrade(player, target)) {
            player.sendMessage("Le destinataire doit rester disponible à proximité.");
            return;
        }
        identity.query(() -> offer.receiver() == null
                ? storage.deposit(offer.id(), offer.sender(), offer.amount(), clock.instant())
                : storage.transfer(offer.id(), offer.sender(), offer.receiver(), offer.amount(), clock.instant()))
                .whenComplete((paid, error) -> plugin.onMain(() -> {
                    if (error != null) { if (player.isOnline()) player.sendMessage(reason(error)); return; }
                    if (!paid) return;
                    if (player.isOnline()) player.sendMessage("Paiement enregistré : " + offer.amount() + "¢ à " + offer.label() + ".");
                    if (target != null && target.isOnline()) target.sendMessage("Tu as reçu " + offer.amount() + "¢ de " + player.getName() + ".");
                }));
    }

    private CompletableFuture<Participant> profile(UUID account) {
        return identity.activeCharacter(account).thenApply(found -> {
            CharacterIdentity active = found.filter(value -> !value.identityRequired())
                    .orElseThrow(() -> new IllegalStateException("Ton identité RP doit être disponible."));
            return new Participant(account, active.characterId());
        });
    }

    private boolean canTrade(Player first, Player second) {
        return second != null && !first.getUniqueId().equals(second.getUniqueId()) && plugin.canUseEconomy(first)
                && plugin.canUseEconomy(second) && first.getWorld().equals(second.getWorld())
                && first.getLocation().distanceSquared(second.getLocation()) <= 4;
    }

    private void tell(Player player, String message) { plugin.onMain(() -> { if (player.isOnline()) player.sendMessage(message); }); }

    private static String reason(Throwable error) {
        Throwable cause = error instanceof java.util.concurrent.CompletionException && error.getCause() != null ? error.getCause() : error;
        return cause instanceof IllegalStateException || cause instanceof IllegalArgumentException ? cause.getMessage() : PlayerIdentity.UNAVAILABLE;
    }

    private record Draft(UUID recipient, String label, Instant expires) {}
    private record Offer(UUID id, Participant sender, Participant receiver, long amount, String label, Instant expires) {
        UUID recipient() { return receiver == null ? null : receiver.account(); }
    }
}
