package pepin.pepeforge.util.itemmeta;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.Nullable;

public interface RepairMaterialAdapter {

    /**
     * Sets the only material that repairs the item in an anvil, or removes material repair when
     * {@code material} is {@code null}. Returns whether the platform supports it.
     */
    boolean apply(ItemStack item, @Nullable Material material);
}
