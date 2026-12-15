package pepin.pepeforge.gui;

import java.util.Objects;

import org.jspecify.annotations.NonNull;

import org.bukkit.Bukkit;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import pepin.pepeforge.PepeForgePlugin;
import pepin.pepeforge.gui.itemconfig.SimpleOptionsConfig;
import pepin.pepeforge.gui.itemconfig.anchor.AnchorConfig;
import pepin.pepeforge.gui.itemconfig.rapier.RapierConfig;
import pepin.pepeforge.gui.itemconfig.rapier.IceRapierConfig;
import pepin.pepeforge.gui.itemconfig.crescentkhopesh.CrescentKhopeshConfig;
import pepin.pepeforge.gui.itemconfig.emberfang.EmberfangConfig;
import pepin.pepeforge.gui.itemconfig.obsidianglaive.ObsidianGlaiveConfig;
import pepin.pepeforge.gui.itemconfig.greatsword.GreatswordConfig;
import pepin.pepeforge.gui.itemconfig.stormcleaver.StormcleaverConfig;
import pepin.pepeforge.gui.itemconfig.windblade.WindBladeConfig;
import pepin.pepeforge.item.ItemIds;
import pepin.pepeforge.item.service.ItemAvailabilityService;
import pepin.pepeforge.lang.PluginLang;

public final class ItemConfigMenu {

    private ItemConfigMenu() {
    }

    public static @NonNull Inventory create(String itemId, ItemAvailabilityService itemAvailability,
                                            PepeForgePlugin plugin, PluginLang lang) {
        Inventory inventory = Objects.requireNonNull(Bukkit.createInventory(
                new Holder(itemId),
                27,
                new ConfigText(lang).common("item_menu_title", "item", itemId)));

        refresh(inventory, itemAvailability, plugin, lang);
        return inventory;
    }

    public static void refresh(Inventory inventory, ItemAvailabilityService itemAvailability,
                               PepeForgePlugin plugin, PluginLang lang) {
        String itemId = getItemId(inventory);
        if (itemId == null) {
            throw new IllegalArgumentException("Expected an item configuration inventory");
        }
        inventory.clear();
        ConfigText text = new ConfigText(lang);
        buildCommonButtons(itemId, itemAvailability, inventory, text);

        if ("anchor".equals(itemId)) {
            AnchorConfig anchorConfig = new AnchorConfig(plugin, text);
            anchorConfig.build(inventory);
        }

        if (isWindBlade(itemId)) {
            WindBladeConfig windBladeConfig = new WindBladeConfig(plugin, text);
            windBladeConfig.build(inventory);
        }

        if (ItemIds.ICE_RAPIER.equals(itemId)) {
            new IceRapierConfig(plugin, text).build(inventory);
        } else if (isRapier(itemId)) {
            new RapierConfig(plugin, text).build(inventory);
        }

        if (isGreatsword(itemId)) {
            GreatswordConfig greatswordConfig = new GreatswordConfig(plugin, text);
            greatswordConfig.build(inventory);
        }

        if ("stormcleaver".equals(itemId)) {
            StormcleaverConfig stormcleaverConfig = new StormcleaverConfig(plugin, text);
            stormcleaverConfig.build(inventory);
        }

        if (ItemIds.EMBERFANG.equals(itemId)) {
            EmberfangConfig emberfangConfig = new EmberfangConfig(plugin, text);
            emberfangConfig.build(inventory);
        }

        if (ItemIds.OBSIDIAN_GLAIVE.equals(itemId)) {
            new ObsidianGlaiveConfig(plugin, text).build(inventory);
        }

        if (ItemIds.CRESCENT_KHOPESH.equals(itemId)) {
            new CrescentKhopeshConfig(plugin, text).build(inventory);
        }

        SimpleOptionsConfig.build(itemId, plugin, text, inventory);

    }

    private static void buildCommonButtons(String itemId, ItemAvailabilityService itemAvailability,
                                           Inventory inventory, ConfigText text) {
        boolean isEnabled = itemAvailability.isEnabled(itemId);
        boolean isRecipeEnabled = itemAvailability.isRecipeEnabled(itemId);

        inventory.setItem(11, ConfigIconography.createStateButton(isEnabled,
                text.common("item_enabled", "state", text.state(isEnabled))));

        if (hasRecipeToggle(itemId)) {
            inventory.setItem(15, ConfigIconography.createStateButton(isRecipeEnabled,
                    text.common("recipe_enabled", "state", text.state(isRecipeEnabled))));
        }

        inventory.setItem(26, ConfigIconography.createBackButton(text.common("back")));
    }

    public static boolean isItemConfigMenu(Inventory inventory) {
        return inventory.getHolder() instanceof Holder;
    }

    public static String getItemId(Inventory inventory) {
        if (inventory.getHolder() instanceof Holder holder) {
            return holder.itemId;
        }
        return null;
    }

    public static boolean hasRecipeToggle(String itemId) {
        return switch (itemId) {
            case ItemIds.ICE_RAPIER,
                    ItemIds.IRON_RAPIER,
                    ItemIds.DIAMOND_RAPIER,
                    ItemIds.NETHERITE_RAPIER,
                    ItemIds.CRESCENT_BOW,
                    ItemIds.CRESCENT_SPEAR,
                    ItemIds.CRESCENT_KHOPESH,
                    ItemIds.CHISEL,
                    ItemIds.KATANA,
                    ItemIds.IRON_WIND_BLADE,
                    ItemIds.DIAMOND_WIND_BLADE,
                    ItemIds.IRON_GREATSWORD,
                    ItemIds.DIAMOND_GREATSWORD,
                    ItemIds.IRON_SCYTHE,
                    ItemIds.DIAMOND_SCYTHE,
                    ItemIds.SOLAR_SHIELD,
                    ItemIds.ANCHOR,
                    ItemIds.THROWING_KNIFE,
                    ItemIds.STORMCLEAVER,
                    ItemIds.EMBERFANG,
                    ItemIds.OBSIDIAN_GLAIVE -> true;
            default -> false;
        };
    }

    public static boolean isWindBlade(String itemId) {
        return "iron_wind_blade".equals(itemId)
                || "diamond_wind_blade".equals(itemId)
                || "netherite_wind_blade".equals(itemId);
    }

    public static boolean isRapier(String itemId) {
        return ItemIds.ICE_RAPIER.equals(itemId)
                || ItemIds.IRON_RAPIER.equals(itemId)
                || ItemIds.DIAMOND_RAPIER.equals(itemId)
                || ItemIds.NETHERITE_RAPIER.equals(itemId);
    }

    public static boolean isGreatsword(String itemId) {
        return "iron_greatsword".equals(itemId)
                || "diamond_greatsword".equals(itemId)
                || "netherite_greatsword".equals(itemId);
    }

    private static final class Holder implements InventoryHolder {
        private final String itemId;

        Holder(String itemId) {
            this.itemId = itemId;
        }

        @Override
        public Inventory getInventory() {
            return null;
        }
    }
}
