package pepin.pepeforge.weapons.windblade;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import pepin.pepeforge.item.service.ItemAvailabilityService;

public final class WindBladeRecipeDiscovery {

    private final ItemAvailabilityService availability;

    public WindBladeRecipeDiscovery(ItemAvailabilityService availability) {
        this.availability = availability;
    }

    public void discoverFor(Player player) {
        Inventory inventory = player.getInventory();

        if (inventory.contains(Material.BREEZE_ROD)) {
            if (availability.isRecipeEnabled(WindBladeTier.IRON.itemId())) {
                player.discoverRecipe(WindBladeRecipeKeys.IRON_WIND_BLADE);
            }
            if (availability.isRecipeEnabled(WindBladeTier.DIAMOND.itemId())) {
                player.discoverRecipe(WindBladeRecipeKeys.DIAMOND_WIND_BLADE);
            }
        }
        if (availability.isUpgradeAvailable(WindBladeTier.DIAMOND.itemId(), WindBladeTier.NETHERITE.itemId())
                && inventory.contains(Material.NETHERITE_INGOT)) {
            player.discoverRecipe(WindBladeRecipeKeys.NETHERITE_WIND_BLADE);
        }
    }
}
