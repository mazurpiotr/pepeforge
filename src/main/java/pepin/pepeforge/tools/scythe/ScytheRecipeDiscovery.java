package pepin.pepeforge.tools.scythe;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import pepin.pepeforge.item.service.ItemAvailabilityService;

public final class ScytheRecipeDiscovery {

    private final ItemAvailabilityService availability;

    public ScytheRecipeDiscovery(ItemAvailabilityService availability) {
        this.availability = availability;
    }

    public void discoverFor(Player player) {
        Inventory inventory = player.getInventory();

        if (availability.isRecipeEnabled(ScytheTier.IRON.itemId()) && inventory.contains(Material.IRON_INGOT)) {
            player.discoverRecipe(ScytheRecipeKeys.IRON_SCYTHE);
        }
        if (availability.isRecipeEnabled(ScytheTier.DIAMOND.itemId()) && inventory.contains(Material.DIAMOND)) {
            player.discoverRecipe(ScytheRecipeKeys.DIAMOND_SCYTHE);
        }
        if (availability.isUpgradeAvailable(ScytheTier.DIAMOND.itemId(), ScytheTier.NETHERITE.itemId())
                && inventory.contains(Material.NETHERITE_INGOT)) {
            player.discoverRecipe(ScytheRecipeKeys.NETHERITE_SCYTHE);
        }
    }
}
