package pepin.pepeforge.weapons.obsidianglaive;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.recipe.CraftingBookCategory;
import org.bukkit.plugin.java.JavaPlugin;
import pepin.pepeforge.item.ItemFactory;
import pepin.pepeforge.item.service.ItemAvailabilityService;
import pepin.pepeforge.recipe.RecipeRegistrar;

public final class ObsidianGlaiveRecipes {
    public static final NamespacedKey KEY = new NamespacedKey("pepeforge", "obsidian_glaive");
    private final JavaPlugin plugin;
    private final ItemFactory factory;
    private final ItemAvailabilityService availability;

    public ObsidianGlaiveRecipes(JavaPlugin plugin, ItemFactory factory, ItemAvailabilityService availability) {
        this.plugin = plugin;
        this.factory = factory;
        this.availability = availability;
    }

    public void registerAll() {
        unregisterAll();
        if (!availability.isRecipeEnabled(ObsidianGlaiveDefinition.ITEM_ID)) {
            return;
        }
        ShapedRecipe recipe = new ShapedRecipe(KEY, factory.create(ObsidianGlaiveDefinition.ITEM_ID));
        recipe.setCategory(CraftingBookCategory.EQUIPMENT);
        recipe.shape(" OO", " IO", "S  ");
        recipe.setIngredient('O', Material.OBSIDIAN);
        recipe.setIngredient('I', Material.IRON_INGOT);
        recipe.setIngredient('S', Material.STICK);
        RecipeRegistrar.add(plugin, KEY, recipe);
    }

    public void unregisterAll() {
        RecipeRegistrar.remove(plugin, KEY);
    }

    public void discoverFor(Player player) {
        if (availability.isRecipeEnabled(ObsidianGlaiveDefinition.ITEM_ID)
                && player.getInventory().contains(Material.OBSIDIAN)) {
            player.discoverRecipe(KEY);
        }
    }
}
