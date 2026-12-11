package pepin.pepeforge.weapons.solarshield;

import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import pepin.pepeforge.util.itemmeta.ItemMetaCompat;
import pepin.pepeforge.util.persistence.PersistentDataCompat;

import java.util.Objects;

public final class SolarShieldVisualUpdater {
    private final NamespacedKey itemIdKey;
    private final NamespacedKey chargesKey;

    public SolarShieldVisualUpdater(JavaPlugin plugin) {
        Objects.requireNonNull(plugin);
        this.itemIdKey = new NamespacedKey(plugin, "item_id");
        this.chargesKey = new NamespacedKey(plugin, SolarShieldDefinition.CHARGES_KEY_STRING);
    }

    public void updateVisuals(ItemStack item, int charges) {
        if (item == null || !item.hasItemMeta() || !SolarShieldDefinition.ITEM_ID.equals(
                PersistentDataCompat.get(
                        item.getItemMeta().getPersistentDataContainer(), itemIdKey, PersistentDataType.STRING))) return;
        int clamped = Math.max(0, Math.min(SolarShieldDefinition.MAX_CHARGES, charges));
        ItemMeta meta = item.getItemMeta();
        meta.getPersistentDataContainer().set(chargesKey, PersistentDataType.INTEGER, clamped);
        int data = switch (clamped) {
            case 1 -> SolarShieldDefinition.CUSTOM_MODEL_DATA_1;
            case 2 -> SolarShieldDefinition.CUSTOM_MODEL_DATA_2;
            case 3 -> SolarShieldDefinition.CUSTOM_MODEL_DATA_3;
            default -> SolarShieldDefinition.CUSTOM_MODEL_DATA_0;
        };
        NamespacedKey model = switch (clamped) {
            case 1 -> SolarShieldDefinition.MODEL_KEY_1;
            case 2 -> SolarShieldDefinition.MODEL_KEY_2;
            case 3 -> SolarShieldDefinition.MODEL_KEY_3;
            default -> SolarShieldDefinition.MODEL_KEY_0;
        };
        ItemMetaCompat.setCustomModelData(meta, data);
        ItemMetaCompat.setItemModel(meta, model);
        item.setItemMeta(meta);
    }

    public int getCharges(ItemStack item) {
        if (item == null || !item.hasItemMeta() || !SolarShieldDefinition.ITEM_ID.equals(
                PersistentDataCompat.get(
                        item.getItemMeta().getPersistentDataContainer(), itemIdKey, PersistentDataType.STRING))) return 0;
        return PersistentDataCompat.getOrDefault(
                item.getItemMeta().getPersistentDataContainer(), chargesKey, PersistentDataType.INTEGER, 0);
    }
}
