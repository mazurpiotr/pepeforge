package pepin.pepeforge.weapons.katana;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import pepin.pepeforge.item.service.ItemAvailabilityService;

public final class KatanaRecipeDiscovery {
    private final ItemAvailabilityService availability;

    public KatanaRecipeDiscovery(ItemAvailabilityService availability) {
        this.availability = availability;
    }

    public void discoverFor(Player player) {
        if (!availability.isRecipeEnabled(KatanaDefinition.ITEM_ID)) return;
        Inventory inventory = player.getInventory();
        if (inventory.contains(Material.IRON_INGOT)) {
            player.discoverRecipe(KatanaRecipeKeys.KATANA);
        }
    }
}
