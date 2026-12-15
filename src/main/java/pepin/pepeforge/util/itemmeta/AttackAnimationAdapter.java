package pepin.pepeforge.util.itemmeta;

import org.bukkit.inventory.ItemStack;

public interface AttackAnimationAdapter {
    /**
     * Applies the swing animation; a non-positive duration keeps the vanilla duration.
     */
    boolean apply(ItemStack item, boolean stab, int durationTicks);
}
