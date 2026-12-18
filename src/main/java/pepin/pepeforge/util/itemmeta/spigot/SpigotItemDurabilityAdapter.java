package pepin.pepeforge.util.itemmeta.spigot;

import java.util.concurrent.ThreadLocalRandom;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Sound;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.event.player.PlayerItemBreakEvent;
import org.bukkit.event.player.PlayerItemDamageEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import pepin.pepeforge.util.itemmeta.ItemDurabilityAdapter;

/** Mirrors vanilla tool wear on servers without {@code LivingEntity#damageItemStack}. */
public final class SpigotItemDurabilityAdapter implements ItemDurabilityAdapter {

    @Override
    public void damage(Player player, EquipmentSlot slot, int amount) {
        if (player.getGameMode() == GameMode.CREATIVE) {
            return;
        }
        PlayerInventory inventory = player.getInventory();
        ItemStack item = inventory.getItem(slot);
        if (item == null || !(item.getItemMeta() instanceof Damageable meta) || meta.isUnbreakable()) {
            return;
        }

        int wear = applyUnbreaking(amount, item.getEnchantmentLevel(Enchantment.UNBREAKING));
        if (wear <= 0) {
            return;
        }
        PlayerItemDamageEvent damageEvent = new PlayerItemDamageEvent(player, item, wear);
        Bukkit.getPluginManager().callEvent(damageEvent);
        if (damageEvent.isCancelled() || damageEvent.getDamage() <= 0) {
            return;
        }

        // Listeners may have changed the item, so read its meta again.
        ItemMeta currentMeta = item.getItemMeta();
        if (!(currentMeta instanceof Damageable damageable)) {
            return;
        }
        int maxDamage = damageable.hasMaxDamage() ? damageable.getMaxDamage() : item.getType().getMaxDurability();
        int nextDamage = damageable.getDamage() + damageEvent.getDamage();
        if (nextDamage < maxDamage) {
            damageable.setDamage(nextDamage);
            item.setItemMeta(damageable);
            inventory.setItem(slot, item);
            return;
        }

        Bukkit.getPluginManager().callEvent(new PlayerItemBreakEvent(player, item));
        player.getWorld().playSound(player.getLocation(), Sound.ENTITY_ITEM_BREAK, 1.0F, 1.0F);
        if (item.getAmount() <= 1) {
            inventory.setItem(slot, null);
            return;
        }
        item.setAmount(item.getAmount() - 1);
        damageable.setDamage(0);
        item.setItemMeta(damageable);
        inventory.setItem(slot, item);
    }

    /** Each point of wear is ignored with probability {@code level / (level + 1)}, as for vanilla tools. */
    static int applyUnbreaking(int amount, int unbreakingLevel) {
        if (unbreakingLevel <= 0) {
            return amount;
        }
        int wear = 0;
        ThreadLocalRandom random = ThreadLocalRandom.current();
        for (int point = 0; point < amount; point++) {
            if (random.nextInt(unbreakingLevel + 1) == 0) {
                wear++;
            }
        }
        return wear;
    }
}
