package pepin.pepeforge.recipe;

import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.PrepareSmithingEvent;
import org.bukkit.event.inventory.SmithItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.SmithingInventory;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import pepin.pepeforge.item.ItemFactory;
import pepin.pepeforge.item.ItemIds;
import pepin.pepeforge.item.service.ItemAvailabilityService;
import pepin.pepeforge.item.service.ItemIdentificationService;
import pepin.pepeforge.util.itemmeta.ItemMetaCompat;
import pepin.pepeforge.weapons.rapier.RapierItemUpdater;

import java.util.Map;

public final class SmithingUpgradeListener implements Listener {

    /** Diamond tiers with a netherite upgrade, mapped to the upgraded item. */
    private static final Map<String, String> NETHERITE_UPGRADES = Map.of(
            ItemIds.DIAMOND_RAPIER, ItemIds.NETHERITE_RAPIER,
            ItemIds.DIAMOND_GREATSWORD, ItemIds.NETHERITE_GREATSWORD,
            ItemIds.DIAMOND_WIND_BLADE, ItemIds.NETHERITE_WIND_BLADE,
            ItemIds.DIAMOND_SCYTHE, ItemIds.NETHERITE_SCYTHE);

    private final ItemFactory itemFactory;
    private final ItemIdentificationService itemIdentification;
    private final ItemAvailabilityService itemAvailability;
    private final RapierItemUpdater rapierUpdater;

    public SmithingUpgradeListener(ItemFactory itemFactory, ItemIdentificationService itemIdentification,
                                   ItemAvailabilityService itemAvailability,
                                   RapierItemUpdater rapierUpdater) {
        this.itemFactory = itemFactory;
        this.itemIdentification = itemIdentification;
        this.itemAvailability = itemAvailability;
        this.rapierUpdater = rapierUpdater;
    }

    // 1. EVENT: Show the custom result in the smithing table UI
    @EventHandler(priority = EventPriority.HIGHEST)
    public void onPrepareSmithing(PrepareSmithingEvent event) {
        ItemStack result = calculateCustomSmithingResult(event.getInventory());
        if (result != null) {
            event.setResult(result);
        }
    }

    // 2. EVENT: Replace the item being taken with our custom result
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onSmithItem(SmithItemEvent event) {
        if (event.getInventory() instanceof SmithingInventory inventory) {
            ItemStack result = calculateCustomSmithingResult(inventory);
            
            if (result != null) {
                if (result.getType().isAir()) {
                    event.setCancelled(true);
                    return;
                }
                // Replace the item being taken with our custom result
                event.setCurrentItem(result); 
            }
        }
    }

    // --- Main logic ---

    private ItemStack calculateCustomSmithingResult(SmithingInventory inventory) {
        ItemStack template = inventory.getItem(0);
        ItemStack baseItem = inventory.getItem(1);
        ItemStack addition = inventory.getItem(2);

        if (baseItem == null || baseItem.getType().isAir()) return null;
        if (template == null || template.getType() != Material.NETHERITE_UPGRADE_SMITHING_TEMPLATE) return null;
        if (addition == null || addition.getType() != Material.NETHERITE_INGOT) return null;

        String customId = itemIdentification.getItemId(baseItem);
        if (customId == null) return null; // Not our custom item, let vanilla handle it

        String resultId = NETHERITE_UPGRADES.get(customId);
        if (resultId == null) {
            // Prevent unsupported upgrades from losing custom item identity; vanilla handles everything else.
            return ItemIds.CRESCENT_SPEAR.equals(customId) || ItemIds.CRESCENT_KHOPESH.equals(customId)
                    ? new ItemStack(Material.AIR) : null;
        }
        // A disabled tier must also stop vanilla's netherite upgrade of the plain diamond base item.
        if (!itemAvailability.isUpgradeAvailable(customId, resultId)
                || (ItemIds.DIAMOND_RAPIER.equals(customId) && baseItem.getType() != Material.DIAMOND_SWORD)) {
            return new ItemStack(Material.AIR);
        }

        ItemStack properResult = itemFactory.create(resultId);
        if (ItemIds.DIAMOND_RAPIER.equals(customId)) {
            rapierUpdater.updateMode(properResult, rapierUpdater.getMode(baseItem));
        }
        applyEnchantmentsAndDamage(baseItem, properResult);
        return properResult;
    }

    private static void applyEnchantmentsAndDamage(ItemStack source, ItemStack target) {
        if (source == null || target == null || !source.hasItemMeta() || !target.hasItemMeta()) return;

        ItemMeta sourceMeta = source.getItemMeta();
        ItemMeta targetMeta = target.getItemMeta();

        // Copy enchantments, flag true to allow unsafe enchantments (in case of custom items)
        if (sourceMeta.hasEnchants()) {
            for (Map.Entry<Enchantment, Integer> entry : sourceMeta.getEnchants().entrySet()) {
                targetMeta.addEnchant(entry.getKey(), entry.getValue(), true);
            }
        }

        // Copy damage
        if (sourceMeta instanceof Damageable sourceDamage && targetMeta instanceof Damageable targetDamage) {
            targetDamage.setDamage(sourceDamage.getDamage());
        }

        String sourceCustomName = ItemMetaCompat.getDisplayName(sourceMeta);
        String sourceItemName = ItemMetaCompat.getItemName(sourceMeta);
        if (hasCustomDisplayName(sourceCustomName, sourceItemName)) {
            ItemMetaCompat.setDisplayName(targetMeta, sourceCustomName);
        }

        target.setItemMeta(targetMeta);
    }

    static boolean hasCustomDisplayName(String customName, String itemName) {
        return customName != null && !customName.equals(itemName);
    }
}
