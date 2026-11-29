package pepin.pepeforge.tools.chisel;

import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import pepin.pepeforge.item.service.ItemAvailabilityService;

public final class ChiselRecipeDiscovery {

    private final ItemAvailabilityService availability;

    public ChiselRecipeDiscovery(ItemAvailabilityService availability) {
        this.availability = availability;
    }

    public void discoverFor(Player player) {
        Inventory inventory = player.getInventory();
        if (availability.isRecipeEnabled(ChiselDefinition.ITEM_ID)
                && (inventory.contains(org.bukkit.Material.IRON_INGOT)
                || inventory.contains(org.bukkit.Material.COPPER_INGOT))) {
            player.discoverRecipe(ChiselRecipeKeys.CHISEL);
        }
    }
}
