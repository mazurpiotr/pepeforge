package pepin.pepeforge.tools.scythe;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.SmithingTransformRecipe;
import org.bukkit.plugin.java.JavaPlugin;
import pepin.pepeforge.item.ItemFactory;
import pepin.pepeforge.item.ItemIds;
import pepin.pepeforge.item.service.ItemAvailabilityService;
import pepin.pepeforge.recipe.RecipeRegistrar;
import pepin.pepeforge.util.recipe.RecipeChoiceCompat;

public final class ScytheRecipes {

    private final JavaPlugin plugin;
    private final ItemFactory itemFactory;
    private final ItemAvailabilityService availability;

    public ScytheRecipes(JavaPlugin plugin, ItemFactory itemFactory, ItemAvailabilityService availability) {
        this.plugin = plugin;
        this.itemFactory = itemFactory;
        this.availability = availability;
    }

   public void registerAll() {
        registerShaped(ScytheTier.IRON);
        registerShaped(ScytheTier.DIAMOND);
        registerNetheriteUpgrade();
    }

    public void unregisterAll() {
        for (ScytheTier tier : ScytheTier.values()) {
            RecipeRegistrar.remove(plugin, ScytheRecipeKeys.forTier(tier));
        }
    }

    private void registerShaped(ScytheTier tier) {
        NamespacedKey key = ScytheRecipeKeys.forTier(tier);
        RecipeRegistrar.remove(plugin, key);

        if (!availability.isRecipeEnabled(tier.itemId())) {
            return;
        }

        ShapedRecipe recipe = new ShapedRecipe(key, itemFactory.create(tier.itemId()));
        recipe.setCategory(org.bukkit.inventory.recipe.CraftingBookCategory.EQUIPMENT);
        /*
         * [B][B][B]
         * [ ][S][ ]
         * [S][ ][ ]
         */
        recipe.shape("BBB", " S ", "S  ");
        recipe.setIngredient('B', tier.bladeMaterial());
        recipe.setIngredient('S', tier.handleMaterial());
        RecipeRegistrar.add(plugin, key, recipe);
    }

    private void registerNetheriteUpgrade() {
        NamespacedKey key = ScytheRecipeKeys.NETHERITE_SCYTHE;
        RecipeRegistrar.remove(plugin, key);
        if (!availability.isUpgradeAvailable(ScytheTier.DIAMOND.itemId(), ScytheTier.NETHERITE.itemId())) {
            return;
        }

        ItemStack result = itemFactory.create(ItemIds.NETHERITE_SCYTHE);
        SmithingTransformRecipe recipe = new SmithingTransformRecipe(
                key,
                result,
                new RecipeChoice.MaterialChoice(Material.NETHERITE_UPGRADE_SMITHING_TEMPLATE),
                RecipeChoiceCompat.exactChoice(itemFactory.create(ItemIds.DIAMOND_SCYTHE)),
                new RecipeChoice.MaterialChoice(Material.NETHERITE_INGOT)
        );
        RecipeRegistrar.add(plugin, key, recipe);
    }
}
