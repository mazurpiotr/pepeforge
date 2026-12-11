package pepin.pepeforge.util.itemmeta;

import org.bukkit.inventory.meta.ItemMeta;
import java.util.List;

public interface ItemMetaAdapter {
    void setDisplayName(ItemMeta meta, String name);
    void setItemName(ItemMeta meta, String name);
    String getDisplayName(ItemMeta meta);
    String getItemName(ItemMeta meta);
    void setLore(ItemMeta meta, List<String> lore);

    /**
     * Copies the custom name from {@code source} to {@code target} when it differs from the source's item name,
     * keeping all formatting the platform supports.
     *
     * @return whether a name was copied
     */
    boolean copyCustomName(ItemMeta source, ItemMeta target);
}
