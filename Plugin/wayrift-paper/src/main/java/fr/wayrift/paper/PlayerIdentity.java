package fr.wayrift.paper;

import io.papermc.paper.event.player.AsyncChatEvent;
import fr.wayrift.identity.CharacterIdentity;
import fr.wayrift.identity.CharacterNames;
import fr.wayrift.identity.SqlIdentityRepository;
import fr.wayrift.paper.api.IdentityApi;
import java.time.Clock;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import java.util.Optional;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.RejectedExecutionException;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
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
import org.bukkit.event.player.AsyncPlayerPreLoginEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

final class PlayerIdentity implements CommandExecutor, Listener, IdentityApi, AutoCloseable {
    static final String UNAVAILABLE = "Données WayRift indisponibles. Réessaie ou ouvre un ticket d’assistance.";
    private final WayRiftPlugin plugin;
    private final SqlIdentityRepository repository;
    private final Clock clock;
    private final ThreadPoolExecutor executor;
    private final Map<UUID, Registration> registrations = new ConcurrentHashMap<>();
    private final String oath;
    private volatile boolean ready;

    PlayerIdentity(WayRiftPlugin plugin, SqlIdentityRepository repository, Clock clock, int queueCapacity, String oath) {
        this.plugin = plugin;
        this.repository = repository;
        this.clock = clock;
        this.oath = oath;
        executor = new ThreadPoolExecutor(1, 1, 0, TimeUnit.SECONDS, new ArrayBlockingQueue<>(queueCapacity),
                task -> new Thread(task, "WayRift-identity-storage"), new ThreadPoolExecutor.AbortPolicy());
    }

    CompletableFuture<Void> start() {
        return submit(() -> {
            repository.initialize();
            ready = true;
            return null;
        });
    }

    @Override public CompletableFuture<Optional<CharacterIdentity>> activeCharacter(UUID accountId) {
        return query(() -> repository.find(accountId));
    }

    @EventHandler(priority = EventPriority.HIGHEST)
    public void preLogin(AsyncPlayerPreLoginEvent event) {
        if (event.getLoginResult() != AsyncPlayerPreLoginEvent.Result.ALLOWED) return;
        UUID accountId = event.getUniqueId();
        if (!plugin.groupsReady()) { deny(event); return; }
        boolean comaEnabled = plugin.getConfig().getBoolean("player.coma-enabled", false);
        try {
            boolean allowed = query(() -> {
                var profile = repository.login(accountId);
                return comaEnabled || !plugin.pendingWipe(accountId) && (profile.isEmpty()
                        || !plugin.pendingInventoryTransfer(profile.orElseThrow().characterId()));
            }).get(8, TimeUnit.SECONDS);
            if (!allowed || !plugin.groupsReady()) deny(event);
        } catch (InterruptedException error) {
            Thread.currentThread().interrupt();
            deny(event);
        } catch (java.util.concurrent.ExecutionException | java.util.concurrent.TimeoutException error) {
            deny(event);
        }
    }

    private static void deny(AsyncPlayerPreLoginEvent event) {
        event.disallow(AsyncPlayerPreLoginEvent.Result.KICK_OTHER, Component.text(UNAVAILABLE));
    }

    @EventHandler(priority = EventPriority.LOWEST) public void join(PlayerJoinEvent event) { refresh(event.getPlayer()); }
    @EventHandler public void quit(PlayerQuitEvent event) { registrations.remove(event.getPlayer().getUniqueId()); }
    boolean registrationConfigured() { return !oath.isBlank(); }

    void refresh(Player player) {
        UUID account = player.getUniqueId();
        plugin.resetEconomySession(account);
        Registration entry = new Registration();
        registrations.put(account, entry);
        activeCharacter(account).whenComplete((profile, error) -> plugin.onMain(() -> {
            if (!current(player, entry)) return;
            if (error != null) { player.sendMessage(UNAVAILABLE); return; }
            if (profile.isPresent() && !profile.orElseThrow().identityRequired()) {
                registrations.remove(account, entry);
                return;
            }
            player.closeInventory();
            restart(player, entry);
        }));
    }

    boolean awaiting(Player player) { return registrations.containsKey(player.getUniqueId()); }

    @EventHandler(priority = EventPriority.LOWEST)
    public void chat(AsyncChatEvent event) {
        Player player = event.getPlayer();
        Registration entry = registrations.get(player.getUniqueId());
        if (entry == null) return;
        event.setCancelled(true);
        String input = PlainTextComponentSerializer.plainText().serialize(event.message());
        plugin.onMain(() -> {
            if (!current(player, entry)) return;
            if (entry.stage != Stage.GIVEN && entry.stage != Stage.FAMILY) { prompt(player, entry); return; }
            if (!mayRegister(player)) return;
            try {
                String part = CharacterNames.part(input);
                if (entry.stage == Stage.GIVEN) {
                    entry.given = part;
                    entry.stage = Stage.FAMILY;
                    prompt(player, entry);
                } else {
                    CharacterNames.validate(entry.given + " " + part);
                    entry.family = part;
                    entry.token = UUID.randomUUID().toString();
                    entry.expires = clock.instant().plusSeconds(120);
                    entry.stage = Stage.OATH;
                    prompt(player, entry);
                }
            } catch (IllegalArgumentException error) {
                player.sendMessage(error.getMessage());
                if (entry.stage == Stage.FAMILY) {
                    player.sendMessage(OfflineBodies.choice("[Recommencer le prénom]", "/wayrift:personnage recommencer"));
                }
            }
        });
    }

    @Override public boolean onCommand(CommandSender sender, Command command, String label, String[] arguments) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("Cette commande est réservée aux joueurs.");
            return true;
        }
        Registration entry = registrations.get(player.getUniqueId());
        if (entry == null) {
            activeCharacter(player.getUniqueId()).whenComplete((profile, error) -> reply(player, error == null
                    ? profile.filter(value -> !value.identityRequired()).map(value -> "Personnage RP : " + value.name())
                            .orElse("L’identité RP est en cours de chargement.")
                    : UNAVAILABLE));
        } else if (arguments.length == 2 && arguments[0].equals("confirmer")) {
            confirm(player, entry, arguments[1]);
        } else if (arguments.length == 1 && arguments[0].equals("recommencer")
                && (entry.stage == Stage.GIVEN || entry.stage == Stage.FAMILY || entry.stage == Stage.OATH)) {
            restart(player, entry);
        } else {
            prompt(player, entry);
        }
        return true;
    }

    static String recreationMessage() { return "Ton identité RP doit être recréée. Réponds aux questions dans le chat."; }

    private void restart(Player player, Registration entry) {
        entry.stage = Stage.GIVEN;
        entry.given = null;
        entry.family = null;
        entry.token = null;
        entry.expires = null;
        prompt(player, entry);
    }

    private void prompt(Player player, Registration entry) {
        if (entry.stage == Stage.LOADING) { player.sendMessage("Chargement de ton identité RP."); return; }
        if (entry.stage == Stage.SAVING) { player.sendMessage("Enregistrement de ton identité RP."); return; }
        if (!mayRegister(player)) return;
        switch (entry.stage) {
            case GIVEN -> player.sendMessage("Quel est le prénom RP de ton personnage ? Écris-le dans le chat.");
            case FAMILY -> player.sendMessage("Quel est son nom de famille RP ? Écris-le dans le chat.");
            case OATH -> {
                if (!clock.instant().isBefore(entry.expires)) {
                    player.sendMessage("Le délai de confirmation du serment a expiré.");
                    restart(player, entry);
                    return;
                }
                player.sendMessage("Identité proposée : " + entry.given + " " + entry.family);
                player.sendMessage("Serment RP : " + oath);
                player.sendMessage(OfflineBodies.choice("[Accepter le serment]", "/wayrift:personnage confirmer " + entry.token)
                        .append(Component.space()).append(OfflineBodies.choice("[Modifier l’identité]", "/wayrift:personnage recommencer")));
            }
            default -> throw new IllegalStateException("Étape d’inscription incohérente.");
        }
    }

    private boolean mayRegister(Player player) {
        if (!player.hasPermission("wayrift.identity.create") || !player.hasPermission("wayrift.identity.use")) {
            player.sendMessage("Tu n’as pas la permission de créer un personnage. Contacte l’équipe.");
            return false;
        }
        if (!registrationConfigured()) {
            player.sendMessage("Le serment RP est en attente de configuration. Ouvre un ticket d’assistance.");
            return false;
        }
        return true;
    }

    private void confirm(Player player, Registration entry, String token) {
        if (entry.stage != Stage.OATH || !token.equals(entry.token) || !mayRegister(player)) return;
        UUID accountId = player.getUniqueId();
        Instant acceptedAt = clock.instant();
        if (!acceptedAt.isBefore(entry.expires)) { prompt(player, entry); return; }
        String given = entry.given;
        String family = entry.family;
        entry.stage = Stage.SAVING;
        query(() -> repository.create(accountId, given, family, acceptedAt)).whenComplete((identity, error) -> plugin.onMain(() -> {
            if (!current(player, entry)) return;
            if (error == null) {
                registrations.remove(accountId, entry);
                plugin.characterCreated(player, identity.characterId());
                player.sendMessage("Personnage créé : " + identity.name());
            } else {
                player.sendMessage(error instanceof IllegalArgumentException ? error.getMessage() : UNAVAILABLE);
                refresh(player);
            }
        }));
    }

    private boolean current(Player player, Registration entry) {
        return player.isOnline() && registrations.get(player.getUniqueId()) == entry;
    }

    private void reply(Player player, String message) {
        plugin.onMain(() -> { if (player.isOnline()) player.sendMessage(message); });
    }

    <Result> CompletableFuture<Result> query(Callable<Result> task) {
        if (!ready) return CompletableFuture.failedFuture(new IllegalStateException(UNAVAILABLE));
        return submit(task);
    }

    private <Result> CompletableFuture<Result> submit(Callable<Result> task) {
        var result = new CompletableFuture<Result>();
        try {
            executor.execute(() -> {
                if (result.isCancelled()) return;
                try { result.complete(task.call()); }
                catch (Exception error) { result.completeExceptionally(error); }
            });
        } catch (RejectedExecutionException error) {
            result.completeExceptionally(error);
        }
        return result;
    }

    @Override public void close() throws InterruptedException {
        ready = false;
        executor.shutdown();
        if (!executor.awaitTermination(10, TimeUnit.SECONDS)) {
            throw new IllegalStateException("Écritures d’identité encore en cours.");
        }
    }

    private enum Stage { LOADING, GIVEN, FAMILY, OATH, SAVING }

    private static final class Registration {
        private Stage stage = Stage.LOADING;
        private String given;
        private String family;
        private String token;
        private Instant expires;
    }
}
