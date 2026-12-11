package pepin.pepeforge.weapons.greatsword;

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

public final class GreatswordRecipes {

    private final JavaPlugin plugin;
    private final ItemFactory itemFactory;
    private final ItemAvailabilityService availability;

    public GreatswordRecipes(JavaPlugin plugin, ItemFactory itemFactory, ItemAvailabilityService availability) {
        this.plugin = plugin;
        this.itemFactory = itemFactory;
        this.availability = availability;
    }

    public void registerAll() {
        registerShaped(GreatswordTier.IRON);
        registerShaped(GreatswordTier.DIAMOND);
        registerNetheriteUpgrade();
    }

    public void unregisterAll() {
        for (GreatswordTier tier : GreatswordTier.values()) {
            RecipeRegistrar.remove(plugin, GreatswordRecipeKeys.forTier(tier));
        }
    }

    private void registerShaped(GreatswordTier tier) {
        NamespacedKey key = GreatswordRecipeKeys.forTier(tier);
        RecipeRegistrar.remove(plugin, key);

        if (!availability.isRecipeEnabled(tier.itemId())) {
            return;
        }

        ShapedRecipe recipe = new ShapedRecipe(key, itemFactory.create(tier.itemId()));
        recipe.setCategory(org.bukkit.inventory.recipe.CraftingBookCategory.EQUIPMENT);
        /*
         * [ ][M][ ]
         * [M][M][M]
         * [ ][S][ ]
         */
        recipe.shape(" M ", "MMM", " S ");
        recipe.setIngredient('M', tier.bladeMaterial());
        recipe.setIngredient('S', tier.handleMaterial());
        RecipeRegistrar.add(plugin, key, recipe);
    }

    private void registerNetheriteUpgrade() {
        NamespacedKey key = GreatswordRecipeKeys.NETHERITE_GREATSWORD;
        RecipeRegistrar.remove(plugin, key);
        if (!availability.isUpgradeAvailable(GreatswordTier.DIAMOND.itemId(), GreatswordTier.NETHERITE.itemId())) {
            return;
        }

        ItemStack result = itemFactory.create(ItemIds.NETHERITE_GREATSWORD);
        SmithingTransformRecipe recipe = new SmithingTransformRecipe(
                key,
                result,
                new RecipeChoice.MaterialChoice(Material.NETHERITE_UPGRADE_SMITHING_TEMPLATE),
                RecipeChoiceCompat.exactChoice(itemFactory.create(ItemIds.DIAMOND_GREATSWORD)),
                new RecipeChoice.MaterialChoice(Material.NETHERITE_INGOT)
        );
        RecipeRegistrar.add(plugin, key, recipe);
    }
}
