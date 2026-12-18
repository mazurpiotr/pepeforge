package pepin.pepeforge.item.service;

import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;
import pepin.pepeforge.item.ItemRegistry;
import pepin.pepeforge.lang.PluginLang;
import pepin.pepeforge.util.persistence.PersistentDataCompat;

import java.util.Objects;

public final class ItemIdentificationService {

    private final NamespacedKey itemIdKey;
    private final ItemRegistry registry;
    private final PluginLang lang;

    public ItemIdentificationService(JavaPlugin plugin, ItemRegistry registry, PluginLang lang) {
        this.itemIdKey = new NamespacedKey(Objects.requireNonNull(plugin), "item_id");
        this.registry = Objects.requireNonNull(registry);
        this.lang = Objects.requireNonNull(lang);
    }

    public String getItemId(ItemStack item) {
        if (item == null || !item.hasItemMeta()) {
            return null;
        }
        return PersistentDataCompat.get(
                item.getItemMeta().getPersistentDataContainer(), itemIdKey, PersistentDataType.STRING);
    }

    public boolean matches(ItemStack item, String itemId) {
        return itemId != null && itemId.equals(getItemId(item));
    }

    public String getBestName(ItemStack item) {
        String itemId = getItemId(item);
        if (registry.contains(itemId)) {
            return lang.itemFallbackName(registry.requireCreator(itemId).spec().langPath());
        }
        return item == null ? "-" : item.getType().name();
    }
}
