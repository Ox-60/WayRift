package fr.wayrift.paper;

import fr.wayrift.groups.domain.GroupRules;
import fr.wayrift.groups.domain.GroupTier;
import java.time.Duration;
import java.util.EnumMap;
import org.bukkit.configuration.file.FileConfiguration;

public record PluginSettings(GroupRules rules, Duration confirmationLifetime, long creationCost,
                             int queueCapacity, String uiCommand) {
    public static PluginSettings read(FileConfiguration configuration) {
        storageMode(configuration);
        var capacities = new EnumMap<GroupTier, Integer>(GroupTier.class);
        for (GroupTier tier : GroupTier.values()) capacities.put(tier, configuration.getInt("groups.member-capacities." + tier));
        GroupRules rules = new GroupRules(configuration.getInt("groups.max-memberships"), capacities,
                Duration.ofMinutes(configuration.getLong("groups.invitation-minutes")),
                configuration.getInt("groups.name-min-length"), configuration.getInt("groups.name-max-length"));
        Duration confirmation = Duration.ofSeconds(configuration.getLong("groups.confirmation-seconds"));
        int season = configuration.getInt("groups.season");
        long cost = configuration.getLong("groups.creation-cost." + (season == 1 ? "season-1" : "later-seasons"));
        int queue = configuration.getInt("storage.queue-capacity");
        if (confirmation.isZero() || confirmation.isNegative() || cost < 0 || queue < 1 || queue > 10000
                || season < 1 || rules.maxNameLength() > 100) {
            throw new IllegalArgumentException("Paramètres de confirmation/coût/file invalides");
        }
        return new PluginSettings(rules, confirmation, cost, queue, configuration.getString("ui.open-command", ""));
    }

    static String storageMode(FileConfiguration configuration) {
        String mode = configuration.getString("storage.mode", "mysql").strip().toLowerCase(java.util.Locale.ROOT);
        if (!mode.equals("mysql") && !mode.equals("h2")) {
            throw new IllegalArgumentException("storage.mode invalide : choisir h2 pour un test local ou mysql pour une base MySQL. H3 n'existe pas.");
        }
        return mode;
    }
}
