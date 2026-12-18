package pepin.pepeforge.weapons.throwingknife;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.plugin.java.JavaPlugin;
import pepin.pepeforge.item.ItemFactory;
import pepin.pepeforge.item.service.ItemAvailabilityService;
import pepin.pepeforge.recipe.RecipeRegistrar;

public final class ThrowingKnifeRecipes {

    private final JavaPlugin plugin;
    private final ItemFactory itemFactory;
    private final ItemAvailabilityService availability;

    public ThrowingKnifeRecipes(JavaPlugin plugin, ItemFactory itemFactory, ItemAvailabilityService availability) {
        this.plugin = plugin;
        this.itemFactory = itemFactory;
        this.availability = availability;
    }

    public void registerAll() {
        NamespacedKey key = ThrowingKnifeRecipeKeys.THROWING_KNIFE;
        RecipeRegistrar.remove(plugin, key);

        if (!availability.isRecipeEnabled(ThrowingKnifeDefinition.ITEM_ID)) {
            return;
        }

        ItemStack result = itemFactory.create(ThrowingKnifeDefinition.ITEM_ID);
        result.setAmount(4);

        ShapedRecipe recipe = new ShapedRecipe(key, result);
        recipe.setCategory(org.bukkit.inventory.recipe.CraftingBookCategory.EQUIPMENT);
        recipe.shape(" I", "S ");
        recipe.setIngredient('I', Material.IRON_INGOT);
        recipe.setIngredient('S', Material.STICK);

        RecipeRegistrar.add(plugin, key, recipe);
    }

    public void unregisterAll() {
        RecipeRegistrar.remove(plugin, ThrowingKnifeRecipeKeys.THROWING_KNIFE);
    }
}
