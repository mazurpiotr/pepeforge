package pepin.pepeforge.weapons.solarshield;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.plugin.java.JavaPlugin;
import pepin.pepeforge.item.service.ItemAvailabilityService;

public final class SolarShieldRecipeDiscovery {

    private final JavaPlugin plugin;
    private final ItemAvailabilityService availability;

    public SolarShieldRecipeDiscovery(JavaPlugin plugin, ItemAvailabilityService availability) {
        this.plugin = plugin;
        this.availability = availability;
    }

    public void discoverFor(Player player) {
        if (!availability.isRecipeEnabled(SolarShieldDefinition.ITEM_ID)) return;
        Inventory inventory = player.getInventory();
        if (inventory.contains(Material.ECHO_SHARD)) {
            player.discoverRecipe(new org.bukkit.NamespacedKey(plugin, "solar_shield"));
        }
    }
}
