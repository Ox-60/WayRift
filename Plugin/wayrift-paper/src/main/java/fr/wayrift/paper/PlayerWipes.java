package fr.wayrift.paper;

import fr.wayrift.paper.api.GroupsApi;
import fr.wayrift.player.SqlComaRepository.Coma;
import fr.wayrift.player.SqlWipeRepository;
import fr.wayrift.player.SqlWipeRepository.Job;
import fr.wayrift.player.SqlWipeRepository.Scope;
import fr.wayrift.player.SqlWipeRepository.InventoryWipe;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import net.kyori.adventure.text.Component;
import org.bukkit.attribute.Attribute;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.NamespacedKey;
import org.bukkit.persistence.PersistentDataType;

final class PlayerWipes implements CommandExecutor {
    private static final String STAFF = "wayrift.player.admin.wipe";
    private static final String SELF = "wayrift.player.wipe";
    private final WayRiftPlugin plugin;
    private final PlayerIdentity identity;
    private final PlayerComa coma;
    private final GroupsApi groups;
    private final SqlWipeRepository storage;
    private final Clock clock;
    private final NamespacedKey inventoryWipeKey;
    private final Map<String, Confirmation> confirmations = new HashMap<>();
    private final Set<UUID> running = new HashSet<>();

    PlayerWipes(WayRiftPlugin plugin, PlayerIdentity identity, PlayerComa coma,
            GroupsApi groups, SqlWipeRepository storage, Clock clock) {
        this.plugin = plugin;
        this.identity = identity;
        this.coma = coma;
        this.groups = groups;
        this.storage = storage;
        this.clock = clock;
        this.inventoryWipeKey = new NamespacedKey(plugin, "last_inventory_wipe");
    }

    Job pending(UUID account) throws java.sql.SQLException { return storage.pending(account).orElse(null); }
    InventoryWipe lastInventory(UUID account) throws java.sql.SQLException { return storage.lastInventoryWipe(account).orElse(null); }

    void announce(Player player, Coma episode) {
        if (!player.hasPermission(SELF)) return;
        new org.bukkit.scheduler.BukkitRunnable() {
            private boolean warned;
            private boolean querying;

            @Override public void run() {
                if (!player.isOnline() || !episode.equals(coma.wipeEpisode(player))) { cancel(); return; }
                if (!player.hasPermission(SELF)) return;
                Instant now = clock.instant();
                long age = Duration.between(episode.startedAt(), now).toSeconds();
                if (!SqlWipeRepository.afterFourHours(episode.startedAt(), now)) {
                    if (age >= 3600 && !warned) {
                        warned = true;
                        player.sendMessage("Wipe indisponible : encore " + (14400 - age + 59) / 60
                                + " min de coma. Un wipe confirmé efface ton personnage sans remboursement.");
                    }
                    return;
                }
                if (querying) return;
                querying = true;
                identity.query(() -> storage.eligible(episode.characterId(), episode.episode(), clock.instant()))
                        .whenComplete((allowed, failure) -> plugin.onMain(() -> {
                            querying = false;
                            if (failure != null || !allowed || isCancelled() || !episode.equals(coma.wipeEpisode(player))) return;
                            cancel();
                            player.sendMessage(OfflineBodies.choice("[Demander le wipe du personnage]", "/wayrift:wipe me"));
                        }));
            }
        }.runTaskTimer(plugin, 1, 100);
    }

    @Override public boolean onCommand(CommandSender sender, Command command, String label, String[] arguments) {
        if (!plugin.getConfig().getBoolean("player.coma-enabled", false)) {
            sender.sendMessage("Le module Joueur est désactivé sur ce serveur.");
            return true;
        }
        if (!(sender instanceof Player player) || !player.hasPermission(SELF)) {
            sender.sendMessage("Tu n’as pas la permission de demander un wipe volontaire.");
            return true;
        }
        if (arguments.length == 2 && arguments[0].equalsIgnoreCase("confirmer")) {
            confirm(sender, arguments[1], false);
        } else if (arguments.length == 1 && arguments[0].equalsIgnoreCase("me")) {
            Coma episode = coma.wipeEpisode(player);
            if (episode == null || !SqlWipeRepository.afterFourHours(episode.startedAt(), clock.instant())) {
                player.sendMessage("Le wipe volontaire exige quatre heures de coma.");
                return true;
            }
            identity.query(() -> storage.eligible(episode.characterId(), episode.episode(), clock.instant()))
                    .whenComplete((allowed, error) -> plugin.onMain(() -> {
                        if (!player.isOnline() || !episode.equals(coma.wipeEpisode(player))) return;
                        if (error != null) player.sendMessage(PlayerIdentity.UNAVAILABLE);
                        else if (!allowed) player.sendMessage("Un événement GM bloque actuellement le wipe.");
                        else propose(player, player, episode.characterId(), episode.episode(), Scope.FULL, "Wipe volontaire");
                    }));
        } else player.sendMessage("Le choix de wipe apparaît une fois les conditions de coma remplies.");
        return true;
    }

    boolean staff(CommandSender sender, String[] arguments) {
        if (!sender.hasPermission(STAFF) || !(sender instanceof Player || sender instanceof ConsoleCommandSender)) {
            sender.sendMessage("Tu n’as pas la permission de déclencher un wipe staff.");
            return true;
        }
        if (arguments.length == 3 && arguments[1].equalsIgnoreCase("confirmer")) {
            confirm(sender, arguments[2], true);
            return true;
        }
        if (arguments.length < 3) return false;
        Player target;
        try { target = plugin.getServer().getPlayer(UUID.fromString(arguments[1])); }
        catch (IllegalArgumentException invalid) { target = plugin.getServer().getPlayerExact(arguments[1]); }
        UUID character = target == null ? null : coma.wipeCharacter(target);
        if (character == null) { sender.sendMessage("Choisis un personnage connecté et disponible."); return true; }
        Scope scope = switch (arguments[2].toLowerCase(java.util.Locale.ROOT)) {
            case "complet" -> Scope.FULL;
            case "inventaire" -> Scope.INVENTORY;
            case "groupes" -> Scope.GROUPS;
            case "identite", "identité" -> Scope.IDENTITY;
            default -> null;
        };
        int reasonIndex = scope == null ? 2 : 3;
        String reason = String.join(" ", Arrays.copyOfRange(arguments, reasonIndex, arguments.length)).strip();
        if (reason.isEmpty() || reason.length() > 240) {
            sender.sendMessage("Indique un motif de 1 à 240 caractères.");
            return true;
        }
        if (scope == Scope.IDENTITY && (!identity.registrationConfigured() || !target.hasPermission("wayrift.identity.use")
                || !target.hasPermission("wayrift.identity.create"))) {
            sender.sendMessage("Le serment RP et les droits de création de la cible doivent être disponibles pour ce wipe.");
            return true;
        }
        propose(sender, target, character, null, scope == null ? Scope.FULL : scope, reason);
        return true;
    }

    private void propose(CommandSender sender, Player target, UUID character, UUID episode, Scope scope, String reason) {
        var proposal = new Confirmation(UUID.randomUUID(), target.getUniqueId(), character, episode, scope, reason,
                clock.instant().plusSeconds(120), episode == null);
        confirmations.entrySet().removeIf(entry -> !clock.instant().isBefore(entry.getValue().expires()));
        confirmations.put(actor(sender), proposal);
        sender.sendMessage("Wipe de " + target.getName() + " : " + losses(scope) + ". Confirmation valable deux minutes.");
        sendConfirm(sender, proposal);
    }

    private void confirm(CommandSender sender, String token, boolean staff) {
        String actor = actor(sender);
        Confirmation proposal = confirmations.get(actor);
        if (proposal == null || !proposal.token().toString().equals(token) || !clock.instant().isBefore(proposal.expires())
                || staff != (proposal.episode() == null) || !sender.hasPermission(staff ? STAFF : SELF)) {
            sender.sendMessage("Confirmation invalide ou expirée.");
            return;
        }
        Player target = plugin.getServer().getPlayer(proposal.account());
        if (target == null || !proposal.character().equals(coma.wipeCharacter(target))
                || !staff && !sameEpisode(target, proposal.episode())) {
            confirmations.remove(actor);
            sender.sendMessage("Le personnage ou son état a changé. Relance la demande.");
            return;
        }
        if (!proposal.lastStep()) {
            var finalStep = new Confirmation(UUID.randomUUID(), proposal.account(), proposal.character(), proposal.episode(),
                    proposal.scope(), proposal.reason(), proposal.expires(), true);
            confirmations.put(actor, finalStep);
            sender.sendMessage("Dernière confirmation. Cette opération est définitive et sans remboursement.");
            sendConfirm(sender, finalStep);
            return;
        }
        confirmations.remove(actor);
        if (!coma.lockForWipe(target, proposal.character())) {
            sender.sendMessage("Le personnage est occupé par une autre opération.");
            return;
        }
        identity.query(() -> storage.begin(proposal.account(), proposal.character(), proposal.episode(), proposal.scope(),
                actor, proposal.reason(), clock.instant())).whenComplete((job, error) -> plugin.onMain(() -> {
                    if (error != null) {
                        Throwable cause = unwrap(error);
                        if (cause instanceof IllegalStateException) {
                            sender.sendMessage(cause.getMessage());
                            identity.query(() -> storage.pending(proposal.account())).whenComplete((pending, readError) -> plugin.onMain(() -> {
                                if (readError != null) return;
                                if (pending.isPresent()) run(pending.orElseThrow());
                                else coma.rejectWipe(target);
                            }));
                        } else {
                            sender.sendMessage(PlayerIdentity.UNAVAILABLE);
                            target.sendMessage("État du wipe à vérifier. Reconnecte-toi pour la reprise.");
                        }
                        return;
                    }
                    sender.sendMessage("Wipe confirmé et journalisé.");
                    run(job);
                }));
    }

    private boolean sameEpisode(Player player, UUID episode) {
        Coma current = coma.wipeEpisode(player);
        return current != null && current.episode().equals(episode);
    }

    private void sendConfirm(CommandSender sender, Confirmation proposal) {
        String action = (proposal.episode() == null ? "/wayrift:player wipe confirmer " : "/wayrift:wipe confirmer ") + proposal.token();
        if (sender instanceof Player) sender.sendMessage(OfflineBodies.choice("[Confirmer le wipe]", action));
        else sender.sendMessage(action);
    }

    void run(Job job) {
        if (!running.add(job.id())) return;
        identity.query(() -> storage.pending(job.account())).whenComplete((pending, error) -> plugin.onMain(() -> {
            if (error != null) { failed(job); return; }
            if (pending.isEmpty()) {
                running.remove(job.id());
                Player connected = plugin.getServer().getPlayer(job.account());
                if (connected != null && connected.isOnline() && coma.wipeLocked(connected, job.character())) coma.reload(connected);
                return;
            }
            if (!pending.orElseThrow().id().equals(job.id())) { failed(job); return; }
            execute(pending.orElseThrow());
        }));
    }

    private void execute(Job job) {
        var removed = !job.prepared() && job.scope().groups()
                ? groups.removeCharacter(job.account()) : CompletableFuture.completedFuture(null);
        removed.thenCompose(ignored -> identity.query(() -> storage.prepare(job)))
                .whenComplete((prepared, error) -> plugin.onMain(() -> {
                    if (error != null) { failed(job); return; }
                    Player player = plugin.getServer().getPlayer(job.account());
                    if (prepared.scope().inventory()) {
                        if (player == null || !player.isOnline()) {
                            running.remove(job.id());
                            return;
                        }
                        if (!coma.wipeLocked(player, job.character())) { failed(job); return; }
                        try {
                            reconcileInventory(player, new InventoryWipe(prepared.id(), prepared.scope()));
                            player.saveData();
                        } catch (RuntimeException failure) { failed(job); return; }
                    }
                    identity.query(() -> { storage.complete(prepared); return null; })
                            .whenComplete((ignored, failure) -> plugin.onMain(() -> {
                                if (failure != null) { failed(job); return; }
                                running.remove(job.id());
                                Player connected = plugin.getServer().getPlayer(job.account());
                                if (connected != null && connected.isOnline()) {
                                    if (prepared.scope() == Scope.IDENTITY) {
                                        identity.refresh(connected);
                                        coma.identityWiped(connected, job.character());
                                        return;
                                    }
                                    if (prepared.scope() == Scope.FULL) {
                                        identity.refresh(connected);
                                        connected.sendMessage("Wipe terminé. Recrée ton identité RP dans le chat.");
                                    } else connected.sendMessage("Wipe ciblé terminé.");
                                    coma.reload(connected);
                                }
                            }));
                }));
    }

    boolean reconcileInventory(Player player, InventoryWipe wipe) {
        if (wipe == null) return false;
        var data = player.getPersistentDataContainer();
        String id = wipe.id().toString();
        if (id.equals(data.get(inventoryWipeKey, PersistentDataType.STRING))) return false;
        player.closeInventory();
        player.setItemOnCursor(null);
        player.getInventory().setContents(new org.bukkit.inventory.ItemStack[player.getInventory().getSize()]);
        if (wipe.scope() == Scope.FULL) {
            player.getEnderChest().clear();
            player.removePotionEffect(PotionEffectType.WEAKNESS);
            player.removePotionEffect(PotionEffectType.SLOWNESS);
            var health = player.getAttribute(Attribute.MAX_HEALTH);
            if (health != null) player.setHealth(health.getValue());
        }
        data.set(inventoryWipeKey, PersistentDataType.STRING, id);
        return true;
    }

    private void failed(Job job) {
        running.remove(job.id());
        plugin.getLogger().warning("Wipe incomplet, conservé pour reprise : " + job.id());
        Player player = plugin.getServer().getPlayer(job.account());
        if (player != null && player.isOnline()) player.sendMessage("Wipe en attente de reprise. Reconnecte-toi ou ouvre un ticket d’assistance.");
    }

    private static Throwable unwrap(Throwable error) {
        return error instanceof CompletionException && error.getCause() != null ? error.getCause() : error;
    }

    private static String actor(CommandSender sender) {
        return sender instanceof Player player ? player.getUniqueId().toString() : "console";
    }

    private static String losses(Scope scope) {
        return switch (scope) {
            case FULL -> "identité RP, inventaire, coffre personnel, oboles, appartenances et état du personnage effacés";
            case INVENTORY -> "inventaire porté effacé";
            case GROUPS -> "appartenances retirées avec succession si nécessaire";
            case IDENTITY -> "nom RP à recréer et serment à confirmer, avec conservation du personnage et de ses biens";
        };
    }

    private record Confirmation(UUID token, UUID account, UUID character, UUID episode, Scope scope, String reason,
                                Instant expires, boolean lastStep) {}
}
