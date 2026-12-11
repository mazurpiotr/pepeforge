package pepin.pepeforge.item.service;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import org.junit.jupiter.api.Test;
import pepin.pepeforge.item.ItemIds;
import pepin.pepeforge.item.ItemRegistry;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ItemAvailabilityServiceTest {

    @Test
    void upgradeIsAvailableWhenBothTiersAreEnabledByDefault() {
        assertTrue(service("").isUpgradeAvailable(ItemIds.DIAMOND_GREATSWORD, ItemIds.NETHERITE_GREATSWORD));
    }

    @Test
    void disabledResultBlocksTheUpgrade() {
        assertFalse(service("items:\n  netherite_greatsword:\n    enabled: false\n")
                .isUpgradeAvailable(ItemIds.DIAMOND_GREATSWORD, ItemIds.NETHERITE_GREATSWORD));
    }

    @Test
    void disabledResultRecipeBlocksTheUpgrade() {
        assertFalse(service("items:\n  netherite_scythe:\n    recipe_enabled: false\n")
                .isUpgradeAvailable(ItemIds.DIAMOND_SCYTHE, ItemIds.NETHERITE_SCYTHE));
    }

    @Test
    void disabledBaseBlocksTheUpgrade() {
        assertFalse(service("items:\n  diamond_wind_blade:\n    enabled: false\n")
                .isUpgradeAvailable(ItemIds.DIAMOND_WIND_BLADE, ItemIds.NETHERITE_WIND_BLADE));
    }

    @Test
    void disabledBaseRecipeDoesNotBlockTheUpgradeOfExistingItems() {
        assertTrue(service("items:\n  diamond_rapier:\n    recipe_enabled: false\n")
                .isUpgradeAvailable(ItemIds.DIAMOND_RAPIER, ItemIds.NETHERITE_RAPIER));
    }

    private static ItemAvailabilityService service(String yaml) {
        YamlConfiguration config = new YamlConfiguration();
        try {
            config.loadFromString(yaml);
        } catch (org.bukkit.configuration.InvalidConfigurationException exception) {
            throw new IllegalArgumentException(exception);
        }
        JavaPlugin plugin = mock(JavaPlugin.class);
        when(plugin.getConfig()).thenReturn(config);
        ItemRegistry registry = mock(ItemRegistry.class);
        when(registry.contains(anyString())).thenReturn(true);
        return new ItemAvailabilityService(plugin, registry);
    }
}
