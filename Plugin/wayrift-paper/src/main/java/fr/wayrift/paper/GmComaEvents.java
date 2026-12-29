package fr.wayrift.paper;

import fr.wayrift.identity.CharacterIdentity;
import fr.wayrift.player.SqlGmRestrictions;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.Locale;
import java.util.UUID;
import java.util.stream.Collectors;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerQuitEvent;

final class GmComaEvents implements Listener, CommandExecutor {
    private final WayRiftPlugin plugin;
    private final PlayerIdentity identity;
    private final SqlGmRestrictions restrictions;
    private final Clock clock;
    private boolean ready;
    private Instant graceEnds;

    GmComaEvents(WayRiftPlugin plugin, PlayerIdentity identity, SqlGmRestrictions restrictions, Clock clock) {
        this.plugin = plugin;
        this.identity = identity;
        this.restrictions = restrictions;
        this.clock = clock;
    }

    void start() {
        if (ready) return;
        ready = true;
        graceEnds = clock.instant().plus(Duration.ofMinutes(5));
        plugin.getServer().getScheduler().runTaskTimer(plugin, this::pruneAfterGrace, 20, 20);
    }

    private void pruneAfterGrace() {
        if (graceEnds == null || clock.instant().isBefore(graceEnds)) return;
        var online = plugin.getServer().getOnlinePlayers().stream().map(Player::getUniqueId).collect(Collectors.toSet());
        graceEnds = null;
        identity.query(() -> { restrictions.pruneAbsent(online); return null; })
                .whenComplete((ignored, error) -> {
                    if (error != null) plugin.onMain(() -> graceEnds = clock.instant().plusSeconds(5));
                });
    }

    @EventHandler public void quit(PlayerQuitEvent event) {
        if (!ready || plugin.getServer().isStopping()) return;
        UUID gm = event.getPlayer().getUniqueId();
        identity.query(() -> { restrictions.disconnected(gm); return null; })
                .whenComplete((ignored, error) -> {
                    if (error != null) plugin.onMain(() -> {
                        if (graceEnds == null) graceEnds = clock.instant().plusSeconds(5);
                    });
                });
    }

    @Override public boolean onCommand(CommandSender sender, Command command, String label, String[] arguments) {
        if (!(sender instanceof Player gm) || !ready || !gm.hasPermission("wayrift.player.admin.gmblock")) {
            sender.sendMessage("Commande réservée aux GM sur un serveur où le module Coma est actif.");
            return true;
        }
        if (arguments.length < 2) return false;
        String action = arguments[0].toLowerCase(Locale.ROOT);
        String event = arguments[1].toLowerCase(Locale.ROOT);
        if (!event.matches("[a-z0-9_-]{1,40}")) {
            sender.sendMessage("Identifiant d’événement invalide.");
            return true;
        }
        UUID gmId = gm.getUniqueId();
        UUID target = null;
        Instant expiry = null;
        if (action.equals("bloquer") && arguments.length == 4) {
            target = account(arguments[2]);
            try {
                long minutes = Long.parseLong(arguments[3]);
                if (minutes > 0) expiry = clock.instant().plus(Duration.ofMinutes(minutes));
            } catch (NumberFormatException | ArithmeticException | java.time.DateTimeException invalid) {
                expiry = null;
            }
            if (target == null || expiry == null) {
                sender.sendMessage("Indique un joueur connecté ou un UUID de compte et une durée positive en minutes.");
                return true;
            }
            try { expiry.toEpochMilli(); }
            catch (ArithmeticException invalid) { sender.sendMessage("Durée hors limites."); return true; }
        } else if (action.equals("liberer") && arguments.length == 3) {
            if (!arguments[2].equalsIgnoreCase("tous")) {
                target = account(arguments[2]);
                if (target == null) { sender.sendMessage("Joueur inconnu. Utilise son UUID de compte."); return true; }
            }
        } else if (!(arguments.length == 2 && (action.equals("rejoindre") || action.equals("quitter")))) {
            return false;
        }
        UUID accountId = target;
        Instant ends = expiry;
        var character = accountId == null
                ? java.util.concurrent.CompletableFuture.completedFuture(java.util.Optional.<CharacterIdentity>empty())
                : identity.activeCharacter(accountId);
        character.thenCompose(profile -> identity.query(() -> {
            UUID characterId = accountId == null ? null : profile.orElseThrow(
                    () -> new IllegalStateException("Aucun personnage actif pour ce compte.")).characterId();
            switch (action) {
                case "rejoindre" -> restrictions.join(event, gmId);
                case "quitter" -> restrictions.leave(event, gmId);
                case "bloquer" -> restrictions.block(event, gmId, characterId, ends);
                case "liberer" -> restrictions.unblock(event, gmId, characterId);
                default -> throw new IllegalStateException("Commande GM inconnue.");
            }
            return null;
        })).whenComplete((ignored, error) -> plugin.onMain(() -> {
            if (!gm.isOnline()) return;
            Throwable cause = error instanceof java.util.concurrent.CompletionException ? error.getCause() : error;
            gm.sendMessage(cause == null ? "Événement GM mis à jour : " + event
                    : cause instanceof IllegalStateException ? cause.getMessage() : PlayerIdentity.UNAVAILABLE);
        }));
        return true;
    }

    private UUID account(String argument) {
        try { return UUID.fromString(argument); }
        catch (IllegalArgumentException error) {
            Player player = plugin.getServer().getPlayerExact(argument);
            return player == null ? null : player.getUniqueId();
        }
    }
}
