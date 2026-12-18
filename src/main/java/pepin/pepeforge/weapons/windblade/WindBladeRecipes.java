package pepin.pepeforge.weapons.windblade;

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

public final class WindBladeRecipes {

    private final JavaPlugin plugin;
    private final ItemFactory itemFactory;
    private final ItemAvailabilityService availability;

    public WindBladeRecipes(JavaPlugin plugin, ItemFactory itemFactory, ItemAvailabilityService availability) {
        this.plugin = plugin;
        this.itemFactory = itemFactory;
        this.availability = availability;
    }

    public void registerAll() {
        registerShaped(WindBladeTier.IRON);
        registerShaped(WindBladeTier.DIAMOND);
        registerNetheriteUpgrade();
    }

    public void unregisterAll() {
        for (WindBladeTier tier : WindBladeTier.values()) {
            RecipeRegistrar.remove(plugin, WindBladeRecipeKeys.forTier(tier));
        }
    }

    private void registerShaped(WindBladeTier tier) {
        NamespacedKey key = WindBladeRecipeKeys.forTier(tier);
        RecipeRegistrar.remove(plugin, key);

        if (!availability.isRecipeEnabled(tier.itemId())) {
            return;
        }

        ShapedRecipe recipe = new ShapedRecipe(key, itemFactory.create(tier.itemId()));
        recipe.setCategory(org.bukkit.inventory.recipe.CraftingBookCategory.EQUIPMENT);
        /*
         * [ ][M][ ]
         * [ ][M][ ]
         * [ ][B][ ]
         */
        recipe.shape(" M ", " M ", " B ");
        recipe.setIngredient('M', tier.bladeMaterial());
        recipe.setIngredient('B', tier.handleMaterial());
        RecipeRegistrar.add(plugin, key, recipe);
    }

    private void registerNetheriteUpgrade() {
        NamespacedKey key = WindBladeRecipeKeys.NETHERITE_WIND_BLADE;
        RecipeRegistrar.remove(plugin, key);
        if (!availability.isUpgradeAvailable(WindBladeTier.DIAMOND.itemId(), WindBladeTier.NETHERITE.itemId())) {
            return;
        }

        ItemStack result = itemFactory.create(ItemIds.NETHERITE_WIND_BLADE);
        SmithingTransformRecipe recipe = new SmithingTransformRecipe(
                key,
                result,
                new RecipeChoice.MaterialChoice(Material.NETHERITE_UPGRADE_SMITHING_TEMPLATE),
                RecipeChoiceCompat.exactChoice(itemFactory.create(ItemIds.DIAMOND_WIND_BLADE)),
                new RecipeChoice.MaterialChoice(Material.NETHERITE_INGOT)
        );
        RecipeRegistrar.add(plugin, key, recipe);
    }
}
