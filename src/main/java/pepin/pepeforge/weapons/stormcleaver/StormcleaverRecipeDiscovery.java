package pepin.pepeforge.weapons.stormcleaver;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import pepin.pepeforge.item.service.ItemAvailabilityService;

public final class StormcleaverRecipeDiscovery {

    private final ItemAvailabilityService availability;

    public StormcleaverRecipeDiscovery(ItemAvailabilityService availability) {
        this.availability = availability;
    }

    public void discoverFor(Player player) {
        Inventory inventory = player.getInventory();
        if (availability.isRecipeEnabled(StormcleaverDefinition.ITEM_ID) && inventory.contains(Material.CONDUIT)) {
            player.discoverRecipe(StormcleaverRecipeKeys.STORMCLEAVER);
        }
    }
}
