package pepin.pepeforge.weapons.katana;

import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import pepin.pepeforge.util.itemmeta.ItemMetaCompat;
import pepin.pepeforge.util.persistence.PersistentDataCompat;

import java.util.Objects;

public final class KatanaVisualUpdater {
    private final NamespacedKey itemIdKey;

    public KatanaVisualUpdater(JavaPlugin plugin) {
        this.itemIdKey = new NamespacedKey(Objects.requireNonNull(plugin), "item_id");
    }

    public void setParryVisual(ItemStack item, boolean active) {
        setVisual(item, active ? KatanaDefinition.VisualState.PARRY_A : KatanaDefinition.VisualState.NORMAL);
    }

    public void setVisual(ItemStack item, KatanaDefinition.VisualState state) {
        if (!isKatana(item) || !item.hasItemMeta()) return;
        Objects.requireNonNull(state, "Katana visual state");
        ItemMeta meta = item.getItemMeta();
        int data;
        NamespacedKey model;
        switch (state) {
            case PARRY_A -> { data = KatanaDefinition.PARRY_MODEL_A_DATA; model = KatanaDefinition.PARRY_MODEL_A_KEY; }
            case PARRY_B -> { data = KatanaDefinition.PARRY_MODEL_B_DATA; model = KatanaDefinition.PARRY_MODEL_B_KEY; }
            case NORMAL -> { data = KatanaDefinition.CUSTOM_MODEL_DATA; model = KatanaDefinition.MODEL_KEY; }
            default -> throw new IllegalStateException("Unhandled Katana visual state: " + state);
        }
        ItemMetaCompat.setCustomModelData(meta, data);
        ItemMetaCompat.setItemModel(meta, model);
        item.setItemMeta(meta);
    }

    public boolean hasParryVisual(ItemStack item) {
        return isKatana(item) && item.hasItemMeta()
                && (ItemMetaCompat.hasCustomModelData(item.getItemMeta(), KatanaDefinition.PARRY_MODEL_A_DATA)
                || ItemMetaCompat.hasCustomModelData(item.getItemMeta(), KatanaDefinition.PARRY_MODEL_B_DATA));
    }

    private boolean isKatana(ItemStack item) {
        return item != null && item.hasItemMeta()
                && KatanaDefinition.ITEM_ID.equals(PersistentDataCompat.get(
                        item.getItemMeta().getPersistentDataContainer(), itemIdKey, PersistentDataType.STRING));
    }
}
