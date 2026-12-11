package pepin.pepeforge.recipe;

import com.google.common.collect.Multimap;
import org.bukkit.Material;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.PrepareSmithingEvent;
import org.bukkit.event.inventory.SmithItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.ItemFlag;
import org.bukkit.inventory.SmithingInventory;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.inventory.meta.Repairable;

import pepin.pepeforge.item.ItemFactory;
import pepin.pepeforge.item.ItemIds;
import pepin.pepeforge.item.service.ItemAvailabilityService;
import pepin.pepeforge.item.service.ItemIdentificationService;
import pepin.pepeforge.util.itemmeta.ItemMetaCompat;
import pepin.pepeforge.weapons.rapier.RapierItemUpdater;

import java.util.Map;

public final class SmithingUpgradeListener implements Listener {

    private static final String PEPEFORGE_NAMESPACE = "pepeforge";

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
            // Vanilla would turn the base material into netherite while keeping the custom identity.
            return new ItemStack(Material.AIR);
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
        copyPlayerData(baseItem, properResult);
        return properResult;
    }

    /**
     * Carries over what the base item gained after it was made: enchantments, wear, a custom name, other plugins'
     * persistent data and attribute modifiers, {@code Unbreakable}, item flags and the anvil repair cost. The
     * result keeps its own PepeForge data, attributes, name and lore.
     */
    static void copyPlayerData(ItemStack source, ItemStack target) {
        if (!source.hasItemMeta()) {
            return;
        }
        ItemMeta sourceMeta = source.getItemMeta();
        ItemMeta targetMeta = target.getItemMeta();
        if (sourceMeta == null || targetMeta == null) {
            return;
        }

        // Unsafe levels are allowed because enchantments from other plugins may exceed vanilla limits.
        for (Map.Entry<Enchantment, Integer> entry : sourceMeta.getEnchants().entrySet()) {
            targetMeta.addEnchant(entry.getKey(), entry.getValue(), true);
        }
        if (sourceMeta instanceof Damageable sourceDamage && targetMeta instanceof Damageable targetDamage) {
            targetDamage.setDamage(sourceDamage.getDamage());
        }
        ItemMetaCompat.copyCustomName(sourceMeta, targetMeta);
        // Without replacement the result keeps its own values for keys both items have.
        sourceMeta.getPersistentDataContainer().copyTo(targetMeta.getPersistentDataContainer(), false);
        copyForeignAttributeModifiers(sourceMeta, targetMeta);
        if (sourceMeta.isUnbreakable()) {
            targetMeta.setUnbreakable(true);
        }
        targetMeta.addItemFlags(sourceMeta.getItemFlags().toArray(ItemFlag[]::new));
        if (sourceMeta instanceof Repairable sourceRepair && targetMeta instanceof Repairable targetRepair
                && sourceRepair.hasRepairCost()) {
            targetRepair.setRepairCost(sourceRepair.getRepairCost());
        }
        target.setItemMeta(targetMeta);
    }

    private static void copyForeignAttributeModifiers(ItemMeta source, ItemMeta target) {
        // CraftBukkit's getAttributeModifiers() throws when the meta has none.
        if (!source.hasAttributeModifiers()) {
            return;
        }
        Multimap<Attribute, AttributeModifier> modifiers = source.getAttributeModifiers();
        if (modifiers == null) {
            return;
        }
        for (Map.Entry<Attribute, AttributeModifier> entry : modifiers.entries()) {
            if (!PEPEFORGE_NAMESPACE.equals(entry.getValue().getKey().getNamespace())) {
                target.addAttributeModifier(entry.getKey(), entry.getValue());
            }
        }
    }
}
