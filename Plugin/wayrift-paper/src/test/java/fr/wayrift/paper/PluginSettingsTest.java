package fr.wayrift.paper;

import fr.wayrift.groups.domain.GroupTier;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import org.bukkit.configuration.file.YamlConfiguration;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PluginSettingsTest {
    @Test void invalidH3ModeGivesAnActionableConfigurationError() {
        var configuration = defaults();
        configuration.set("storage.mode", "h3");
        var error = assertThrows(IllegalArgumentException.class, () -> PluginSettings.read(configuration));
        assertTrue(error.getMessage().contains("storage.mode"));
        assertTrue(error.getMessage().contains("h2"));
        configuration.set("storage.mode", " H2 ");
        assertDoesNotThrow(() -> PluginSettings.read(configuration));
    }

    static YamlConfiguration defaults() {
        return YamlConfiguration.loadConfiguration(new InputStreamReader(
                PluginSettingsTest.class.getResourceAsStream("/config.yml"), StandardCharsets.UTF_8));
    }

    @Test void bundledConfigurationMatchesLaunchDecisions() {
        PluginSettings settings = PluginSettings.read(defaults());
        assertEquals(2, settings.rules().maxMemberships());
        assertEquals(15, settings.rules().capacities().get(GroupTier.GROUP));
        assertEquals(30, settings.rules().capacities().get(GroupTier.ORGANIZATION_SIMPLE));
        assertEquals(50, settings.rules().capacities().get(GroupTier.ORGANIZATION_ADVANCED));
        assertEquals(0, settings.creationCost());
    }

    @Test void laterSeasonUsesExplicitPaidCreationCost() {
        var configuration = defaults();
        configuration.set("groups.season", 2);
        assertEquals(35000, PluginSettings.read(configuration).creationCost());
    }

    @Test void invalidCapacityAndConfirmationFailBeforeStartup() {
        var invalidCapacity = defaults();
        invalidCapacity.set("groups.member-capacities.GROUP", 0);
        assertThrows(IllegalArgumentException.class, () -> PluginSettings.read(invalidCapacity));
        var invalidConfirmation = defaults();
        invalidConfirmation.set("groups.confirmation-seconds", 0);
        assertThrows(IllegalArgumentException.class, () -> PluginSettings.read(invalidConfirmation));
    }

    @Test void nameLimitAndQueueHaveSafetyBounds() {
        var configuration = defaults();
        configuration.set("groups.name-max-length", 101);
        assertThrows(IllegalArgumentException.class, () -> PluginSettings.read(configuration));
    }
}
