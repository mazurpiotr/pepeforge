package pepin.pepeforge.weapons.rapier;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.RecipeChoice;
import org.bukkit.inventory.ShapedRecipe;
import org.bukkit.inventory.SmithingTransformRecipe;
import org.bukkit.inventory.recipe.CraftingBookCategory;
import org.bukkit.plugin.java.JavaPlugin;
import pepin.pepeforge.item.ItemFactory;
import pepin.pepeforge.item.ItemIds;
import pepin.pepeforge.item.service.ItemAvailabilityService;
import pepin.pepeforge.recipe.RecipeRegistrar;
import pepin.pepeforge.util.recipe.RecipeChoiceCompat;

public final class RapierRecipes {
    private final JavaPlugin plugin;
    private final ItemFactory itemFactory;
    private final ItemAvailabilityService availability;

    public RapierRecipes(JavaPlugin plugin, ItemFactory itemFactory, ItemAvailabilityService availability) {
        this.plugin = plugin;
        this.itemFactory = itemFactory;
        this.availability = availability;
    }

    public void registerAll() {
        unregisterAll();
        registerShaped(RapierTier.IRON);
        registerShaped(RapierTier.DIAMOND);
        registerShaped(RapierTier.ICE);
        if (isRecipeAvailable(availability, RapierTier.NETHERITE)) {
            NamespacedKey key = RapierRecipeKeys.NETHERITE_RAPIER;
            RecipeRegistrar.add(plugin, key, new SmithingTransformRecipe(key,
                    itemFactory.create(ItemIds.NETHERITE_RAPIER),
                    new RecipeChoice.MaterialChoice(Material.NETHERITE_UPGRADE_SMITHING_TEMPLATE),
                    RecipeChoiceCompat.exactChoice(itemFactory.create(ItemIds.DIAMOND_RAPIER)),
                    new RecipeChoice.MaterialChoice(Material.NETHERITE_INGOT)));
        }
    }

    public void unregisterAll() {
        for (RapierTier tier : RapierTier.values()) {
            RecipeRegistrar.remove(plugin, RapierRecipeKeys.forTier(tier));
        }
    }

    static boolean isRecipeAvailable(ItemAvailabilityService availability, RapierTier tier) {
        return tier == RapierTier.NETHERITE
                ? availability.isUpgradeAvailable(RapierTier.DIAMOND.itemId(), tier.itemId())
                : availability.isEnabled(tier.itemId()) && availability.isRecipeEnabled(tier.itemId());
    }

    private void registerShaped(RapierTier tier) {
        if (!isRecipeAvailable(availability, tier)) {
            return;
        }
        NamespacedKey key = RapierRecipeKeys.forTier(tier);
        ShapedRecipe recipe = new ShapedRecipe(key, itemFactory.create(tier.itemId()));
        recipe.setCategory(CraftingBookCategory.EQUIPMENT);
        recipe.shape("SMM");
        recipe.setIngredient('M', tier.bladeMaterial());
        recipe.setIngredient('S', tier.handleMaterial());
        RecipeRegistrar.add(plugin, key, recipe);
    }
}
