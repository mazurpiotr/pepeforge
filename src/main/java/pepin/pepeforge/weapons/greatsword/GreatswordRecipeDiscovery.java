package pepin.pepeforge.weapons.greatsword;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import pepin.pepeforge.item.service.ItemAvailabilityService;
public final class GreatswordRecipeDiscovery {

    private final ItemAvailabilityService availability;

    public GreatswordRecipeDiscovery(ItemAvailabilityService availability) {
        this.availability = availability;
    }

    public void discoverFor(Player player) {
        Inventory inventory = player.getInventory();

        if (availability.isRecipeEnabled(GreatswordTier.IRON.itemId()) && inventory.contains(Material.IRON_INGOT)) {
            player.discoverRecipe(GreatswordRecipeKeys.IRON_GREATSWORD);
        }
        if (availability.isRecipeEnabled(GreatswordTier.DIAMOND.itemId()) && inventory.contains(Material.DIAMOND)) {
            player.discoverRecipe(GreatswordRecipeKeys.DIAMOND_GREATSWORD);
        }
        if (availability.isUpgradeAvailable(GreatswordTier.DIAMOND.itemId(), GreatswordTier.NETHERITE.itemId())
                && inventory.contains(Material.NETHERITE_INGOT)) {
            player.discoverRecipe(GreatswordRecipeKeys.NETHERITE_GREATSWORD);
        }
    }
}
