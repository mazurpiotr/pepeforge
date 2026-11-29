package pepin.pepeforge.weapons.katana;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.plugin.java.JavaPlugin;
import pepin.pepeforge.item.ItemFactory;
import pepin.pepeforge.item.service.ItemAvailabilityService;
import pepin.pepeforge.recipe.RecipeRegistrar;

public final class KatanaRecipes {

    private static final Material CORE_MATERIAL = Material.IRON_INGOT;
    private static final Material HANDLE_MATERIAL = Material.STICK;

    private final JavaPlugin plugin;
    private final ItemFactory itemFactory;
    private final ItemAvailabilityService availability;

    public KatanaRecipes(JavaPlugin plugin, ItemFactory itemFactory, ItemAvailabilityService availability) {
        this.plugin = plugin;
        this.itemFactory = itemFactory;
        this.availability = availability;
    }

    public void registerAll() {

        NamespacedKey key = KatanaRecipeKeys.KATANA;
        NamespacedKey legacyMirroredKey = KatanaRecipeKeys.KATANA_MIRRORED;

        RecipeRegistrar.remove(plugin, key);
        RecipeRegistrar.remove(plugin, legacyMirroredKey);

        if (!availability.isRecipeEnabled(KatanaDefinition.ITEM_ID)) {
            return;
        }

        ShapedRecipe recipe = new ShapedRecipe(key, itemFactory.create(KatanaDefinition.ITEM_ID));
        recipe.setCategory(org.bukkit.inventory.recipe.CraftingBookCategory.EQUIPMENT);
        /*
         * [ ][ ][I]
         * [ ][I][ ]
         * [S][ ][ ]
         */
        recipe.shape("  I", " I ", "S  ");
        recipe.setIngredient('I', CORE_MATERIAL);
        recipe.setIngredient('S', HANDLE_MATERIAL);
        RecipeRegistrar.add(plugin, key, recipe);
    }

    public void unregisterAll() {
        RecipeRegistrar.remove(plugin, KatanaRecipeKeys.KATANA);
        RecipeRegistrar.remove(plugin, KatanaRecipeKeys.KATANA_MIRRORED);
    }
}
