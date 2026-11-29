package pepin.pepeforge.weapons.throwingknife;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import pepin.pepeforge.item.service.ItemAvailabilityService;

public final class ThrowingKnifeRecipeDiscovery {

    private final ItemAvailabilityService availability;

    public ThrowingKnifeRecipeDiscovery(ItemAvailabilityService availability) {
        this.availability = availability;
    }

    public void discoverFor(Player player) {
        Inventory inventory = player.getInventory();
        if (availability.isRecipeEnabled(ThrowingKnifeDefinition.ITEM_ID)
                && inventory.contains(Material.IRON_INGOT)) {
            player.discoverRecipe(ThrowingKnifeRecipeKeys.THROWING_KNIFE);
        }
    }
}
