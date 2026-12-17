package pepin.pepeforge.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import org.bukkit.Bukkit;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import pepin.pepeforge.PepeForgePlugin;
import pepin.pepeforge.gui.itemconfig.SettingButtons;
import pepin.pepeforge.gui.itemconfig.SimpleOptionsConfig;
import pepin.pepeforge.gui.itemconfig.greatsword.GreatswordConfig;
import pepin.pepeforge.gui.itemconfig.rapier.RapierConfig;
import pepin.pepeforge.gui.itemconfig.windblade.WindBladeConfig;
import pepin.pepeforge.item.ItemFactory;
import pepin.pepeforge.item.service.ItemAvailabilityService;
import pepin.pepeforge.lang.PluginLang;

/**
 * One configuration screen for a tiered item family. Rows 0-2 hold one tier each (item, availability, recipe or
 * smithing upgrade, and tier-specific settings), row 3 labels the shared settings and row 4 holds them, with the back button last.
 */
public final class FamilyConfigMenu {

    public static final int SIZE = 45;
    public static final int ICON_COLUMN = 2;
    public static final int ENABLED_COLUMN = 4;
    public static final int RECIPE_COLUMN = 5;
    public static final int TIER_SETTING_COLUMN = 6;
    public static final int SHARED_HEADER_SLOT = 31;
    /** Offset of the shared section, whose settings use the item-menu slots 18-25. */
    public static final int SHARED_OFFSET = 18;
    public static final int SHARED_FIRST_SLOT = SHARED_OFFSET + 18;
    public static final int SHARED_LAST_SLOT = SHARED_OFFSET + 25;
    public static final int BACK_SLOT = 44;

    private FamilyConfigMenu() {
    }

    public static @NonNull Inventory create(ItemFamily family, ItemFactory itemFactory,
                                            ItemAvailabilityService itemAvailability,
                                            PepeForgePlugin plugin, PluginLang lang) {
        ConfigText text = new ConfigText(lang);
        Inventory inventory = Objects.requireNonNull(Bukkit.createInventory(
                new Holder(family),
                SIZE,
                text.common("item_menu_title", "item", familyName(text, family))));
        refresh(inventory, itemFactory, itemAvailability, plugin, lang);
        return inventory;
    }

    public static void refresh(Inventory inventory, ItemFactory itemFactory, ItemAvailabilityService itemAvailability,
                               PepeForgePlugin plugin, PluginLang lang) {
        ItemFamily family = getFamily(inventory);
        if (family == null) {
            throw new IllegalArgumentException("Expected a family configuration inventory");
        }
        inventory.clear();
        ConfigText text = new ConfigText(lang);
        List<String> tiers = family.tiers();
        for (int row = 0; row < tiers.size(); row++) {
            String tierId = tiers.get(row);
            int rowStart = row * 9;
            inventory.setItem(rowStart + ICON_COLUMN, itemFactory.create(tierId));
            boolean enabled = itemAvailability.isEnabled(tierId);
            inventory.setItem(rowStart + ENABLED_COLUMN, ConfigIconography.createStateButton(enabled,
                    text.common("item_enabled", "state", text.state(enabled))));
            if (ItemConfigMenu.hasRecipeToggle(tierId)) {
                boolean recipeEnabled = itemAvailability.isRecipeEnabled(tierId);
                // The netherite tier is made by a smithing upgrade, which its recipe switch controls.
                String label = family.isUpgradeTier(tierId) ? "upgrade_enabled" : "recipe_enabled";
                inventory.setItem(rowStart + RECIPE_COLUMN, ConfigIconography.createStateButton(recipeEnabled,
                        text.common(label, "state", text.state(recipeEnabled))));
            }
            if (family == ItemFamily.RAPIER) {
                inventory.setItem(rowStart + TIER_SETTING_COLUMN,
                        new RapierConfig(plugin, text).damageButton(tierId));
            }
        }

        inventory.setItem(SHARED_HEADER_SLOT, SettingButtons.button(new ItemStack(ConfigIconography.SHARED),
                text.common("family_shared.title"), List.of(text.common("family_shared.lore"))));
        switch (family) {
            case RAPIER -> new RapierConfig(plugin, text).build(inventory, SHARED_OFFSET);
            case WIND_BLADE -> new WindBladeConfig(plugin, text).build(inventory, SHARED_OFFSET);
            case GREATSWORD -> new GreatswordConfig(plugin, text).build(inventory, SHARED_OFFSET);
            case SCYTHE -> SimpleOptionsConfig.build(family.iconItemId(), plugin, text, inventory, SHARED_OFFSET);
        }
        inventory.setItem(BACK_SLOT, ConfigIconography.createBackButton(text.common("back")));
    }

    /** The main-menu tile of a family: its netherite item named after the family, listing each tier's state. */
    public static @NonNull ItemStack createTile(ItemFamily family, ItemFactory itemFactory,
                                                ItemAvailabilityService itemAvailability, PluginLang lang) {
        ConfigText text = new ConfigText(lang);
        ItemStack tile = itemFactory.create(family.iconItemId());
        ItemMeta meta = tile.getItemMeta();
        if (meta != null) {
            String base = "families." + family.key() + ".";
            List<String> lore = new ArrayList<>();
            for (int index = 0; index < family.tiers().size(); index++) {
                boolean enabled = itemAvailability.isEnabled(family.tiers().get(index));
                lore.add(text.common("family_tier",
                        "tier", text.config(base + "tiers." + ItemFamily.TIER_KEYS.get(index)),
                        "state", text.config(base + (enabled ? "enabled" : "disabled"))));
            }
            lore.add(text.common("click_configure"));
            meta.setDisplayName(text.common("family_tile", "family", familyName(text, family)));
            meta.setLore(lore);
            tile.setItemMeta(meta);
        }
        return tile;
    }

    /** Returns the tier shown in the given row, or {@code null} outside the tier rows. */
    public static @Nullable String tierAt(ItemFamily family, int slot) {
        int row = slot / 9;
        return slot >= 0 && row < family.tiers().size() ? family.tiers().get(row) : null;
    }

    public static boolean isFamilyConfigMenu(Inventory inventory) {
        return inventory.getHolder() instanceof Holder;
    }

    public static @Nullable ItemFamily getFamily(Inventory inventory) {
        return inventory.getHolder() instanceof Holder holder ? holder.family : null;
    }

    private static String familyName(ConfigText text, ItemFamily family) {
        return text.config("families." + family.key() + ".name");
    }

    private static final class Holder implements InventoryHolder {
        private final ItemFamily family;

        Holder(ItemFamily family) {
            this.family = family;
        }

        @Override
        public Inventory getInventory() {
            return null;
        }
    }
}
