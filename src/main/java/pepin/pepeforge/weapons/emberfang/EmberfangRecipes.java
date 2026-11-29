package pepin.pepeforge.weapons.emberfang;

import org.bukkit.Material;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.plugin.java.JavaPlugin;
import pepin.pepeforge.item.ItemFactory;
import pepin.pepeforge.item.service.ItemAvailabilityService;
import pepin.pepeforge.recipe.RecipeRegistrar;

public final class EmberfangRecipes {

    private final JavaPlugin plugin;
    private final ItemFactory itemFactory;
    private final ItemAvailabilityService availability;

    public EmberfangRecipes(JavaPlugin plugin, ItemFactory itemFactory, ItemAvailabilityService availability) {
        this.plugin = plugin;
        this.itemFactory = itemFactory;
        this.availability = availability;
    }

    public void registerAll() {
        RecipeRegistrar.remove(plugin, EmberfangRecipeKeys.EMBERFANG);
        if (!availability.isRecipeEnabled(EmberfangDefinition.ITEM_ID)) {
            return;
        }

        ShapedRecipe recipe = new ShapedRecipe(
                EmberfangRecipeKeys.EMBERFANG,
                itemFactory.create(EmberfangDefinition.ITEM_ID));
        recipe.setCategory(org.bukkit.inventory.recipe.CraftingBookCategory.EQUIPMENT);
        recipe.shape(" M ", " M ", " B ");
        recipe.setIngredient('M', Material.MAGMA_BLOCK);
        recipe.setIngredient('B', Material.IRON_INGOT);
        RecipeRegistrar.add(plugin, EmberfangRecipeKeys.EMBERFANG, recipe);
    }

    public void unregisterAll() {
        RecipeRegistrar.remove(plugin, EmberfangRecipeKeys.EMBERFANG);
    }
}
