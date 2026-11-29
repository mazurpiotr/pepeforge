package pepin.pepeforge.weapons.crescentspear;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import pepin.pepeforge.item.service.ItemAvailabilityService;

public final class CrescentSpearRecipeDiscovery {

    private final ItemAvailabilityService availability;

    public CrescentSpearRecipeDiscovery(ItemAvailabilityService availability) {
        this.availability = availability;
    }

    public void discoverFor(Player player) {
        Inventory inventory = player.getInventory();
        if (availability.isRecipeEnabled(CrescentSpearDefinition.ITEM_ID)
                && inventory.contains(Material.AMETHYST_SHARD)) {
            player.discoverRecipe(CrescentSpearRecipeKeys.CRESCENT_SPEAR);
        }
    }
}
