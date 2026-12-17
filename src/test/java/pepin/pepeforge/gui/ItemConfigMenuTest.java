package pepin.pepeforge.gui;

import org.junit.jupiter.api.Test;
import pepin.pepeforge.item.ItemIds;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ItemConfigMenuTest {

    @Test
    void recipeToggleIsHiddenForItemsWithoutRecipes() {
        assertFalse(ItemConfigMenu.hasRecipeToggle(ItemIds.CRIMSON_SWORD));
    }

    @Test
    void netheriteTiersExposeTheirSmithingUpgradeSwitch() {
        for (ItemFamily family : ItemFamily.values()) {
            String netherite = family.tiers().getLast();
            assertTrue(ItemConfigMenu.hasRecipeToggle(netherite), netherite);
            assertTrue(family.isUpgradeTier(netherite), netherite);
            assertFalse(family.isUpgradeTier(family.tiers().getFirst()), netherite);
        }
    }

    @Test
    void recipeToggleRemainsAvailableForItemsWithCraftingTableRecipes() {
        assertTrue(ItemConfigMenu.hasRecipeToggle(ItemIds.CRESCENT_BOW));
        assertTrue(ItemConfigMenu.hasRecipeToggle(ItemIds.IRON_GREATSWORD));
        assertTrue(ItemConfigMenu.hasRecipeToggle(ItemIds.DIAMOND_SCYTHE));
        assertTrue(ItemConfigMenu.hasRecipeToggle(ItemIds.EMBERFANG));
    }
}
