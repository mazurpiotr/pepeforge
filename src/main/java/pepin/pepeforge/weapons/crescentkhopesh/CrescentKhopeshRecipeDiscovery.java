package pepin.pepeforge.weapons.crescentkhopesh;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import pepin.pepeforge.item.service.ItemAvailabilityService;

public final class CrescentKhopeshRecipeDiscovery {

    private final ItemAvailabilityService availability;

    public CrescentKhopeshRecipeDiscovery(ItemAvailabilityService availability) {
        this.availability = availability;
    }

    public void discoverFor(Player player) {
        if (availability.isRecipeEnabled(CrescentKhopeshDefinition.ITEM_ID)
                && player.getInventory().contains(Material.AMETHYST_SHARD)) {
            player.discoverRecipe(CrescentKhopeshRecipeKeys.CRESCENT_KHOPESH);
        }
    }
}
