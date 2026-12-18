package pepin.pepeforge.weapons.emberfang;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import pepin.pepeforge.item.service.ItemAvailabilityService;

public final class EmberfangRecipeDiscovery {

    private final ItemAvailabilityService availability;

    public EmberfangRecipeDiscovery(ItemAvailabilityService availability) {
        this.availability = availability;
    }

    public void discoverFor(Player player) {
        if (availability.isRecipeEnabled(EmberfangDefinition.ITEM_ID)) {
            Inventory inventory = player.getInventory();
            if (inventory.contains(Material.MAGMA_BLOCK)) {
                player.discoverRecipe(EmberfangRecipeKeys.EMBERFANG);
            }
        }
    }
}
