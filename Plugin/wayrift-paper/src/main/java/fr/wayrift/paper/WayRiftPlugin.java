package fr.wayrift.paper;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import fr.wayrift.groups.application.GroupApplication;
import fr.wayrift.economy.SqlEconomyRepository;
import fr.wayrift.groups.domain.GroupOperations;
import fr.wayrift.groups.storage.SqlGroupRepository;
import fr.wayrift.identity.SqlIdentityRepository;
import fr.wayrift.player.SqlComaRepository;
import fr.wayrift.player.SqlBodyRepository;
import fr.wayrift.player.SqlGmRestrictions;
import fr.wayrift.player.SqlRestraintRepository;
import fr.wayrift.player.SqlWipeRepository;
import fr.wayrift.paper.api.GroupsApi;
import fr.wayrift.paper.api.IdentityApi;
import fr.wayrift.paper.api.RestraintItems;
import java.time.Clock;
import java.util.Objects;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;

public class WayRiftPlugin extends JavaPlugin {
    private GroupApplication application;
    private PluginSettings settings;
    private GroupOperations operations;
    private PlayerIdentity identity;
    private PlayerComa coma;
    private PlayerEconomy economy;
    private MiningAccess mining;

    @Override public void onEnable() {
        saveDefaultConfig();
        try {
            settings = PluginSettings.read(getConfig());
            Clock clock = Clock.systemUTC();
            mining = new MiningAccess(this, clock);
            Objects.requireNonNull(getCommand("wm")).setExecutor(mining);
            getServer().getPluginManager().registerEvents(mining, this);
            mining.start();
            operations = new GroupOperations(settings.rules(), clock);
            String mode = PluginSettings.storageMode(getConfig());
            HikariDataSource dataSource = storage(mode);
            application = new GroupApplication(new SqlGroupRepository(dataSource, mode.equals("mysql"), "wayrift:groups"),
                    clock, settings.queueCapacity());
            identity = new PlayerIdentity(this, new SqlIdentityRepository(dataSource), clock,
                    settings.queueCapacity(), getConfig().getString("identity.oath", ""));
            Objects.requireNonNull(getCommand("personnage")).setExecutor(identity);
            getServer().getPluginManager().registerEvents(identity, this);
            getServer().getPluginManager().registerEvents(new IdentityGate(identity), this);
            getServer().getServicesManager().register(IdentityApi.class, identity, this, ServicePriority.Normal);
            boolean gmEnabled = getConfig().getBoolean("player.gm-events-enabled", false);
            SqlComaRepository comaRepository = new SqlComaRepository(dataSource, gmEnabled);
            SqlBodyRepository bodyRepository = new SqlBodyRepository(dataSource);
            SqlRestraintRepository restraintRepository = new SqlRestraintRepository(dataSource);
            SqlWipeRepository wipeRepository = new SqlWipeRepository(dataSource, gmEnabled);
            var reviveZone = java.time.ZoneId.of(getConfig().getString("player.revive-timezone", "Europe/Paris"));
            getServer().getServicesManager().register(fr.wayrift.paper.api.HubStatus.class,
                    account -> identity.activeCharacter(account).thenCompose(profile -> identity.query(() -> {
                        var character = profile.orElse(null);
                        if (wipeRepository.pending(account).isPresent()) return fr.wayrift.paper.api.HubStatus.State.WIPE_PENDING;
                        if (character == null || character.identityRequired()) return fr.wayrift.paper.api.HubStatus.State.IDENTITY_REQUIRED;
                        var episode = comaRepository.find(character.characterId()).orElse(null);
                        if (episode == null) return fr.wayrift.paper.api.HubStatus.State.PLAYABLE;
                        if (episode.revived()) return fr.wayrift.paper.api.HubStatus.State.REVIVED;
                        return fr.wayrift.player.ReviveTariff.automatic(episode.startedAt(), clock.instant(), reviveZone).isPresent()
                                ? fr.wayrift.paper.api.HubStatus.State.REVIVE_AVAILABLE : fr.wayrift.paper.api.HubStatus.State.DOWN;
                    })), this, ServicePriority.Normal);
            var groupsApi = new GroupsApi(application, () -> operations);
            var economyRepository = new SqlEconomyRepository(dataSource);
            OfflineBodies bodies = new OfflineBodies(this, identity, bodyRepository, clock);
            var skinStore = new fr.wayrift.cosmetics.SkinDraws(dataSource);
            var skinDraw = new HubSkinDraw(this, identity, bodies.hub(), skinStore, clock);
            Objects.requireNonNull(getCommand("hubcompte")).setExecutor(new HubAccount(this, bodies.hub(), groupsApi, skinDraw));
            Objects.requireNonNull(getCommand("cle-skin")).setExecutor((sender, command, label, args) -> skinDraw.grant(sender, args));
            RestraintItems restraintItems = new RestraintItems(this);
            var prisoners = new Prisoners(this, identity, restraintRepository, restraintItems, clock);
            coma = new PlayerComa(this, identity, comaRepository, clock,
                    reviveZone,
                    getConfig().getInt("player.revive-request-seconds", 30), bodies, bodyRepository, prisoners, groupsApi, wipeRepository);
            var counterPosition = CapitalCounter.CounterLocation.read(getConfig());
            CapitalCounter counter = null;
            if (counterPosition != null) {
                if (getConfig().getBoolean("player.coma-enabled", false)) {
                    counter = new CapitalCounter(this, identity, coma, economyRepository, bodyRepository, clock, counterPosition);
                    getServer().getPluginManager().registerEvents(counter, this);
                } else getLogger().warning("Comptoir de la Capitale désactivé : la reprise d’inventaire du module Joueur doit être active.");
            }
            economy = new PlayerEconomy(this, identity, groupsApi, economyRepository, clock, counter);
            Objects.requireNonNull(getCommand("oboles")).setExecutor(economy);
            getServer().getPluginManager().registerEvents(economy, this);
            var gmEvents = new GmComaEvents(this, identity, new SqlGmRestrictions(dataSource), clock);
            Objects.requireNonNull(getCommand("gmevent")).setExecutor((sender, command, label, args) -> {
                if (gmEnabled) return gmEvents.onCommand(sender, command, label, args);
                sender.sendMessage("Les événements GM sont désactivés.");
                return true;
            });
            Objects.requireNonNull(getCommand("coma")).setExecutor(coma);
            Objects.requireNonNull(getCommand("player")).setExecutor(coma);
            Objects.requireNonNull(getCommand("wipe")).setExecutor(coma.wipes());
            if (getConfig().getBoolean("player.coma-enabled", false)) {
                getServer().getPluginManager().registerEvents(coma, this);
                if (gmEnabled) getServer().getPluginManager().registerEvents(gmEvents, this);
                getServer().getServicesManager().register(RestraintItems.class, restraintItems, this, ServicePriority.Normal);
            }
            GroupCommands commands = new GroupCommands(this, application, operations, clock);
            var command = Objects.requireNonNull(getCommand("faction"));
            command.setExecutor(commands);
            command.setTabCompleter(commands);
            Objects.requireNonNull(getCommand("creategroupe")).setExecutor(commands);
            getServer().getPluginManager().registerEvents(commands, this);
            getServer().getServicesManager().register(GroupsApi.class, groupsApi, this, ServicePriority.Normal);
            identity.start().thenCompose(ignored -> identity.query(() -> {
                comaRepository.initialize();
                bodyRepository.initialize();
                restraintRepository.initialize();
                wipeRepository.initialize();
                economyRepository.initialize();
                skinStore.initialize();
                return null;
            })).thenCompose(ignored -> application.start()).whenComplete((ignored, error) -> onMain(() -> {
                if (error == null) {
                    economy.start();
                    if (getConfig().getBoolean("player.coma-enabled", false)) {
                        if (gmEnabled) gmEvents.start();
                        prisoners.start();
                    }
                    getLogger().info("Gestion des groupes prête. Utilisez /f help.");
                }
                else getLogger().severe("Stockage indisponible : vérifier la configuration et la base, puis redémarrer. Aucun groupe n'est modifiable.");
            }));
        } catch (Exception error) {
            getLogger().severe("Activation refusée : " + error.getClass().getSimpleName()
                    + (error instanceof IllegalArgumentException ? ". " + error.getMessage()
                    : ". Vérifier les paramètres du plugin et les accès au stockage.")
                    + " Corriger plugins/WayRift/config.yml puis arrêter et redémarrer le serveur (pas /reload).");
            getServer().getPluginManager().disablePlugin(this);
        }
    }

    private HikariDataSource storage(String mode) {
        int poolSize = getConfig().getInt("storage.pool-size", 3);
        long timeout = getConfig().getLong("storage.connection-timeout-ms", 5000);
        if (poolSize < 2 || poolSize > 16 || timeout < 1000 || timeout > 30000) {
            throw new IllegalArgumentException("Pool de stockage invalide");
        }
        HikariConfig configuration = new HikariConfig();
        configuration.setPoolName("WayRift-storage");
        configuration.setMaximumPoolSize(poolSize);
        configuration.setMinimumIdle(0);
        configuration.setConnectionTimeout(timeout);
        configuration.setInitializationFailTimeout(-1);
        if (mode.equals("mysql")) {
            configuration.setDriverClassName("com.mysql.cj.jdbc.Driver");
            configuration.setJdbcUrl(Objects.requireNonNull(getConfig().getString("storage.mysql.url")));
            configuration.setUsername(getConfig().getString("storage.mysql.username", "wayrift"));
            String environment = getConfig().getString("storage.mysql.password-environment", "WAYRIFT_DB_PASSWORD");
            String password = System.getenv(environment);
            configuration.setPassword(password == null ? "" : password);
            configuration.addDataSourceProperty("connectTimeout", String.valueOf(timeout));
            configuration.addDataSourceProperty("socketTimeout", "10000");
        } else {
            configuration.setDriverClassName("org.h2.Driver");
            configuration.setJdbcUrl("jdbc:h2:file:" + getDataFolder().toPath().toAbsolutePath()
                    .resolve("groups").toString().replace('\\', '/') + ";MODE=MySQL;DB_CLOSE_ON_EXIT=FALSE");
            configuration.setUsername("sa");
            configuration.setPassword("");
        }
        return new HikariDataSource(configuration);
    }

    void onMain(Runnable callback) {
        if (!isEnabled()) return;
        if (getServer().isPrimaryThread()) callback.run();
        else getServer().getScheduler().runTask(this, callback);
    }

    PluginSettings settings() { return settings; }
    org.bukkit.Location miningReturn(org.bukkit.Location destination) { return mining.rpReturn(destination); }
    void characterCreated(org.bukkit.entity.Player player, java.util.UUID characterId) {
        coma.characterCreated(player, characterId);
    }
    boolean canLoot(org.bukkit.entity.Player player, java.util.UUID characterId) {
        return coma.canLoot(player, characterId);
    }
    boolean groupsReady() { return application != null && application.ready(); }
    void resetEconomySession(java.util.UUID account) { if (economy != null) economy.resetSession(account); }
    boolean canUseEconomy(org.bukkit.entity.Player player) {
        if (!player.isOnline() || identity.awaiting(player)) return false;
        return !getConfig().getBoolean("player.coma-enabled", false)
                || coma.canLoot(player, coma.racketCharacter(player, false));
    }
    boolean pendingWipe(java.util.UUID account) throws java.sql.SQLException { return coma.wipes().pending(account) != null; }
    boolean pendingInventoryTransfer(java.util.UUID character) throws java.sql.SQLException {
        return coma.pendingInventoryTransfer(character);
    }

    @Override public void onDisable() {
        getServer().getServicesManager().unregisterAll(this);
        if (coma != null) coma.close();
        if (identity != null) {
            try { identity.close(); }
            catch (InterruptedException error) {
                Thread.currentThread().interrupt();
                getLogger().severe("Arrêt interrompu pendant la fermeture du stockage d’identité.");
            } catch (IllegalStateException error) {
                getLogger().severe(error.getMessage());
            }
        }
        if (application == null) return;
        try { application.close(); }
        catch (Exception error) { getLogger().severe("Fermeture du stockage incomplète : vérifier les journaux et les connexions à la base."); }
    }
}
