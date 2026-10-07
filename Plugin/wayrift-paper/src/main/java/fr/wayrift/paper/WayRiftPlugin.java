package fr.wayrift.paper;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import fr.wayrift.groups.application.GroupApplication;
import fr.wayrift.groups.domain.GroupOperations;
import fr.wayrift.groups.storage.SqlGroupRepository;
import fr.wayrift.paper.api.GroupsApi;
import java.time.Clock;
import java.util.Objects;
import org.bukkit.plugin.ServicePriority;
import org.bukkit.plugin.java.JavaPlugin;

public class WayRiftPlugin extends JavaPlugin {
    private GroupApplication application;
    private PluginSettings settings;
    private GroupOperations operations;

    @Override public void onEnable() {
        saveDefaultConfig();
        try {
            settings = PluginSettings.read(getConfig());
            Clock clock = Clock.systemUTC();
            operations = new GroupOperations(settings.rules(), clock);
            application = new GroupApplication(storage(), clock, settings.queueCapacity());
            GroupCommands commands = new GroupCommands(this, application, operations, clock);
            var command = Objects.requireNonNull(getCommand("faction"));
            command.setExecutor(commands);
            command.setTabCompleter(commands);
            Objects.requireNonNull(getCommand("creategroupe")).setExecutor(commands);
            getServer().getPluginManager().registerEvents(commands, this);
            getServer().getServicesManager().register(GroupsApi.class,
                    new GroupsApi(application, () -> operations), this, ServicePriority.Normal);
            application.start().whenComplete((ignored, error) -> onMain(() -> {
                if (error == null) getLogger().info("Gestion des groupes prête. Utilisez /f help.");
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

    private SqlGroupRepository storage() {
        String mode = PluginSettings.storageMode(getConfig());
        int poolSize = getConfig().getInt("storage.pool-size", 3);
        long timeout = getConfig().getLong("storage.connection-timeout-ms", 5000);
        if (poolSize < 2 || poolSize > 16 || timeout < 1000 || timeout > 30000) {
            throw new IllegalArgumentException("Pool de stockage invalide");
        }
        HikariConfig configuration = new HikariConfig();
        configuration.setPoolName("WayRift-groups");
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
        return new SqlGroupRepository(new HikariDataSource(configuration), mode.equals("mysql"), "wayrift:groups");
    }

    void onMain(Runnable callback) {
        if (!isEnabled()) return;
        if (getServer().isPrimaryThread()) callback.run();
        else getServer().getScheduler().runTask(this, callback);
    }

    PluginSettings settings() { return settings; }

    @Override public void onDisable() {
        getServer().getServicesManager().unregisterAll(this);
        if (application == null) return;
        try { application.close(); }
        catch (Exception error) { getLogger().severe("Fermeture du stockage incomplète : vérifier les journaux et les connexions à la base."); }
    }
}
