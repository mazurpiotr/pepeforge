package pepin.pepeforge.util.itemmeta;

import org.bukkit.inventory.ItemStack;
import java.util.List;
import pepin.pepeforge.item.text.RenderedItemText;

public interface DataComponentAdapter {
    default boolean applyItemText(ItemStack item, RenderedItemText text) {
        return false;
    }

    void applyTranslatableItemTextData(ItemStack item, String nameTranslationKey, String nameColorName, List<String> loreTranslationKeys, List<String> loreColorNames);
    void applyMaxStackSize(ItemStack item, int maxStackSize);
}
