package pepin.pepeforge.util.itemmeta;

import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;

public interface ItemDurabilityAdapter {

    /**
     * Wears the item in the player's slot the way vanilla tool use does: Unbreaking, the item's maximum damage,
     * item-damage and item-break events, the break sound and the Creative exemption all apply.
     */
    void damage(Player player, EquipmentSlot slot, int amount);
}
