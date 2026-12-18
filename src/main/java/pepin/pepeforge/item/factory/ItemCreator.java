package pepin.pepeforge.item.factory;

import org.bukkit.inventory.ItemStack;

public interface ItemCreator {

    ItemSpec spec();

    ItemStack create();
}
