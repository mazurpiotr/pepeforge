package pepin.pepeforge.weapons.crescentkhopesh;

import org.bukkit.Material;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.plugin.java.JavaPlugin;
import pepin.pepeforge.item.ItemFactory;
import pepin.pepeforge.item.service.ItemAvailabilityService;
import pepin.pepeforge.recipe.RecipeRegistrar;

public final class CrescentKhopeshRecipes {

    private final JavaPlugin plugin;
    private final ItemFactory itemFactory;
    private final ItemAvailabilityService availability;

    public CrescentKhopeshRecipes(JavaPlugin plugin, ItemFactory itemFactory, ItemAvailabilityService availability) {
        this.plugin = plugin;
        this.itemFactory = itemFactory;
        this.availability = availability;
    }

    public void registerAll() {
        RecipeRegistrar.remove(plugin, CrescentKhopeshRecipeKeys.CRESCENT_KHOPESH);
        if (!availability.isRecipeEnabled(CrescentKhopeshDefinition.ITEM_ID)) {
            return;
        }

        ShapedRecipe recipe = new ShapedRecipe(
                CrescentKhopeshRecipeKeys.CRESCENT_KHOPESH,
                itemFactory.create(CrescentKhopeshDefinition.ITEM_ID));
        recipe.setCategory(org.bukkit.inventory.recipe.CraftingBookCategory.EQUIPMENT);
        recipe.shape(" AA", "MI ", "SM ");
        recipe.setIngredient('A', Material.AMETHYST_SHARD);
        recipe.setIngredient('M', Material.PHANTOM_MEMBRANE);
        recipe.setIngredient('I', Material.IRON_INGOT);
        recipe.setIngredient('S', Material.STICK);
        RecipeRegistrar.add(plugin, CrescentKhopeshRecipeKeys.CRESCENT_KHOPESH, recipe);
    }

    public void unregisterAll() {
        RecipeRegistrar.remove(plugin, CrescentKhopeshRecipeKeys.CRESCENT_KHOPESH);
    }
}
