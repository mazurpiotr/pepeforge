package pepin.pepeforge.item;

import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import pepin.pepeforge.item.factory.ItemCreator;
import pepin.pepeforge.item.factory.ItemSpec;
import pepin.pepeforge.item.service.ItemAvailabilityService;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class ItemAvailabilityServiceTest {

    private YamlConfiguration config;
    private ItemAvailabilityService availability;

    @BeforeEach
    void setUp() {
        config = new YamlConfiguration();
        JavaPlugin plugin = mock(JavaPlugin.class);
        when(plugin.getConfig()).thenReturn(config);
        availability = new ItemAvailabilityService(plugin, completeRegistry());
    }

    @Test
    void missingFlagsDefaultToAvailableWithRecipeEnabled() {
        assertTrue(availability.isEnabled(ItemIds.CRESCENT_BOW));
        assertTrue(availability.isRecipeEnabled(ItemIds.CRESCENT_BOW));
    }

    @Test
    void enabledItemCanDisableItsRecipeIndependently() {
        config.set("items." + ItemIds.CRESCENT_BOW + ".enabled", true);
        config.set("items." + ItemIds.CRESCENT_BOW + ".recipe_enabled", false);

        assertTrue(availability.isEnabled(ItemIds.CRESCENT_BOW));
        assertFalse(availability.isRecipeEnabled(ItemIds.CRESCENT_BOW));
    }

    @Test
    void disabledItemAlwaysDisablesItsRecipe() {
        config.set("items." + ItemIds.CRESCENT_BOW + ".enabled", false);
        config.set("items." + ItemIds.CRESCENT_BOW + ".recipe_enabled", true);

        assertFalse(availability.isEnabled(ItemIds.CRESCENT_BOW));
        assertFalse(availability.isRecipeEnabled(ItemIds.CRESCENT_BOW));
    }

    @Test
    void explicitlyEnabledRecipeRemainsAvailable() {
        config.set("items." + ItemIds.CRESCENT_BOW + ".enabled", true);
        config.set("items." + ItemIds.CRESCENT_BOW + ".recipe_enabled", true);

        assertTrue(availability.isEnabled(ItemIds.CRESCENT_BOW));
        assertTrue(availability.isRecipeEnabled(ItemIds.CRESCENT_BOW));
    }

    @Test
    void unknownIdsRemainUnavailableRegardlessOfConfiguration() {
        config.set("items.unknown_item.enabled", true);
        config.set("items.unknown_item.recipe_enabled", true);

        assertFalse(availability.isEnabled("unknown_item"));
        assertFalse(availability.isRecipeEnabled("unknown_item"));
        assertFalse(availability.isEnabled(null));
        assertFalse(availability.isRecipeEnabled(null));
    }

    @Test
    void enabledIdsPreserveCanonicalOrder() {
        config.set("items." + ItemIds.CRESCENT_SPEAR + ".enabled", false);
        config.set("items." + ItemIds.IRON_RAPIER + ".enabled", false);

        List<String> expected = ItemIds.ALL.stream()
                .filter(itemId -> !itemId.equals(ItemIds.CRESCENT_SPEAR))
                .filter(itemId -> !itemId.equals(ItemIds.IRON_RAPIER))
                .toList();

        assertEquals(expected, availability.enabledItemIds());
    }

    private ItemRegistry completeRegistry() {
        List<ItemCreator> creators = ItemIds.ALL.stream().map(itemId -> {
            ItemSpec spec = mock(ItemSpec.class);
            when(spec.itemId()).thenReturn(itemId);
            ItemCreator creator = mock(ItemCreator.class);
            when(creator.spec()).thenReturn(spec);
            return creator;
        }).toList();
        return new ItemRegistry(creators);
    }
}
