package pepin.pepeforge.util.itemmeta;

import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.EquipmentSlot;
import pepin.pepeforge.util.itemmeta.spigot.SpigotItemDurabilityAdapter;

public final class ItemDurabilityCompat {

    private static final ItemDurabilityAdapter ADAPTER = createAdapter();

    private ItemDurabilityCompat() {
    }

    /** Wears the item in the player's slot by {@code amount} points, as vanilla tool use would. */
    public static void damage(Player player, EquipmentSlot slot, int amount) {
        if (amount > 0) {
            ADAPTER.damage(player, slot, amount);
        }
    }

    private static ItemDurabilityAdapter createAdapter() {
        try {
            LivingEntity.class.getMethod("damageItemStack", EquipmentSlot.class, int.class);
        } catch (NoSuchMethodException exception) {
            return new SpigotItemDurabilityAdapter();
        }
        try {
            return (ItemDurabilityAdapter) Class.forName(
                    "pepin.pepeforge.util.itemmeta.paper.PaperItemDurabilityAdapter")
                    .getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Could not initialize Paper item durability", exception);
        }
    }
}
