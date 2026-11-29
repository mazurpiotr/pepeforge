package pepin.pepeforge.weapons.rapier;

import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import pepin.pepeforge.item.service.ItemAvailabilityService;

public final class RapierRecipeDiscovery {
    private final ItemAvailabilityService availability;

    public RapierRecipeDiscovery(ItemAvailabilityService availability) {
        this.availability = availability;
    }

    public void discoverFor(Player player) {
        Inventory inventory = player.getInventory();
        for (RapierTier tier : RapierTier.values()) {
            if (RapierRecipes.isRecipeAvailable(availability, tier) && inventory.contains(tier.bladeMaterial())) {
                player.discoverRecipe(RapierRecipeKeys.forTier(tier));
            }
        }
    }
}
