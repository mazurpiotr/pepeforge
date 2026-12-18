package pepin.pepeforge.weapons.anchor;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import pepin.pepeforge.item.service.ItemAvailabilityService;

public final class AnchorRecipeDiscovery {

    private final ItemAvailabilityService availability;

    public AnchorRecipeDiscovery(ItemAvailabilityService availability) {
        this.availability = availability;
    }

    public void discoverFor(Player player) {
        Inventory inventory = player.getInventory();
        if (availability.isRecipeEnabled(AnchorDefinition.ITEM_ID) && inventory.contains(Material.IRON_BLOCK)) {
            player.discoverRecipe(AnchorRecipeKeys.ANCHOR);
        }
    }
}
