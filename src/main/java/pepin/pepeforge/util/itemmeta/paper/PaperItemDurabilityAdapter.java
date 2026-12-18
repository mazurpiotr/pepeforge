package pepin.pepeforge.util.itemmeta.paper;

import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import pepin.pepeforge.util.itemmeta.ItemDurabilityAdapter;

public final class PaperItemDurabilityAdapter implements ItemDurabilityAdapter {

    @Override
    public void damage(Player player, EquipmentSlot slot, int amount) {
        // Vanilla hurtAndBreak: Unbreaking, max_damage, item events, break effects and the Creative exemption.
        player.damageItemStack(slot, amount);
    }
}
