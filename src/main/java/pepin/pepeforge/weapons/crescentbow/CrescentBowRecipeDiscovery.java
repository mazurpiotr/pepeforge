package pepin.pepeforge.weapons.crescentbow;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import pepin.pepeforge.item.service.ItemAvailabilityService;

public final class CrescentBowRecipeDiscovery {

    private final ItemAvailabilityService availability;

    public CrescentBowRecipeDiscovery(ItemAvailabilityService availability) {
        this.availability = availability;
    }

    public void discoverFor(Player player) {
        Inventory inventory = player.getInventory();
        if (availability.isRecipeEnabled(CrescentBowDefinition.ITEM_ID)
                && (inventory.contains(Material.AMETHYST_SHARD) || inventory.contains(Material.PHANTOM_MEMBRANE))) {
            player.discoverRecipe(CrescentBowRecipeKeys.CRESCENT_BOW);
        }
    }
}
