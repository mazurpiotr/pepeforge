package pepin.pepeforge.item;

import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.plugin.java.JavaPlugin;
import org.jspecify.annotations.NonNull;

import pepin.pepeforge.util.itemmeta.ItemMetaCompat;
import pepin.pepeforge.item.service.ItemAvailabilityService;
import pepin.pepeforge.item.service.ItemIdentificationService;
import pepin.pepeforge.weapons.obsidianglaive.ObsidianGlaiveItemState;
import pepin.pepeforge.weapons.rapier.RapierItemUpdater;
import pepin.pepeforge.weapons.solarshield.SolarShieldDefinition;
import pepin.pepeforge.weapons.solarshield.SolarShieldVisualUpdater;
import pepin.pepeforge.util.persistence.PersistentDataCompat;

import java.util.HashMap;
import java.util.Map;

public class ItemMigrator {

    private final JavaPlugin plugin;
    private final ItemFactory itemFactory;
    private final ItemIdentificationService itemIdentification;
    private final ItemAvailabilityService itemAvailability;
    private final RapierItemUpdater rapierUpdater;
    private final SolarShieldVisualUpdater solarShieldUpdater;
    private final ObsidianGlaiveItemState obsidianGlaiveItemState;
    private final Map<String, NamespacedKey> defaultModelKeys = new HashMap<>();
    private boolean active;

    public ItemMigrator(JavaPlugin plugin, ItemFactory itemFactory,
            ItemIdentificationService itemIdentification, ItemAvailabilityService itemAvailability,
            RapierItemUpdater rapierUpdater, SolarShieldVisualUpdater solarShieldUpdater,
            boolean initialState, ObsidianGlaiveItemState obsidianGlaiveItemState) {
        this.plugin = plugin;
        this.itemFactory = itemFactory;
        this.itemIdentification = itemIdentification;
        this.itemAvailability = itemAvailability;
        this.rapierUpdater = rapierUpdater;
        this.solarShieldUpdater = solarShieldUpdater;
        this.obsidianGlaiveItemState = obsidianGlaiveItemState;
        this.active = initialState;

        // Cache default item_models for each known custom item to avoid creating ItemStacks during hot migration
        for (String itemId : itemAvailability.enabledItemIds()) {
            ItemStack reference = itemFactory.create(itemId);
            if (reference.hasItemMeta()) {
                ItemMeta refMeta = reference.getItemMeta();
                if (refMeta.hasItemModel()) {
                    defaultModelKeys.put(itemId, refMeta.getItemModel());
                }
            }
        }
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public boolean migrateItem(ItemStack item) {
        if (!active || item == null || !item.hasItemMeta()) {
            return false;
        }

        String itemId = itemIdentification.getItemId(item);
        if (itemId == null) {
            return false;
        }

        if (rapierUpdater.refresh(item)) {
            return true;
        }
        if (obsidianGlaiveItemState.refresh(item)) {
            return true;
        }

        ItemMeta oldMeta = item.getItemMeta();
        if (oldMeta.hasItemModel()) {
            return false; // Already modernized
        }

        NamespacedKey defaultModel = defaultModelKeys.get(itemId);
        if (defaultModel != null) {
            ItemMetaCompat.setItemModel(oldMeta, defaultModel);
            item.setItemMeta(oldMeta);

            // Re-apply any dynamic visuals that might depend on NBT state (e.g. Solar Shield charges)
            if (itemAvailability.isEnabled(itemId)
                    && itemIdentification.matches(item, SolarShieldDefinition.ITEM_ID)) {
                @NonNull NamespacedKey chargesKey = new NamespacedKey(plugin, SolarShieldDefinition.CHARGES_KEY_STRING);
                int charges = PersistentDataCompat.getOrDefault(
                        oldMeta.getPersistentDataContainer(), chargesKey, org.bukkit.persistence.PersistentDataType.INTEGER, 0);
                solarShieldUpdater.updateVisuals(item, charges);
            }
            return true;
        }

        return false;
    }
}
