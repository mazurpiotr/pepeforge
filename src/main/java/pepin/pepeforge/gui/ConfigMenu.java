package pepin.pepeforge.gui;

import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

import org.jspecify.annotations.NonNull;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import pepin.pepeforge.item.ItemFactory;
import pepin.pepeforge.item.ItemRegistry;
import pepin.pepeforge.item.service.ItemAvailabilityService;
import org.bukkit.plugin.java.JavaPlugin;
import pepin.pepeforge.lang.PluginLang;

public final class ConfigMenu {
    public static final int METRICS_SLOT = 51;

    private ConfigMenu() {
    }

    public static @NonNull Inventory create(ItemRegistry itemRegistry, ItemFactory itemFactory,
                                            ItemAvailabilityService itemAvailability,
                                            JavaPlugin plugin, PluginLang lang) {
        ConfigText text = new ConfigText(lang);
        Inventory inventory = Objects.requireNonNull(Bukkit.createInventory(
                new Holder(),
                54,
                text.common("menu_title")));

        int slot = 0;
        Set<ItemFamily> shownFamilies = EnumSet.noneOf(ItemFamily.class);
        for (String itemId : itemRegistry.itemIds()) {
            Optional<ItemFamily> family = ItemFamily.of(itemId);
            if (family.isPresent()) {
                if (shownFamilies.add(family.get())) {
                    inventory.setItem(slot++,
                            FamilyConfigMenu.createTile(family.get(), itemFactory, itemAvailability, lang));
                }
                continue;
            }
            ItemStack item = itemFactory.create(itemId);
            if (!itemAvailability.isEnabled(itemId)) {
                ItemMeta meta = item.getItemMeta();
                if (meta != null) {
                    java.util.List<String> lore = meta.hasLore() ? meta.getLore() : new java.util.ArrayList<>();
                    lore.add(0, text.common("item_disabled"));
                    meta.setLore(lore);
                    item.setItemMeta(meta);
                }
            }
            inventory.setItem(slot++, item);
        }

        ItemStack reloadBtn = new ItemStack(Material.NETHER_STAR);
        ItemMeta meta = reloadBtn.getItemMeta();
        if (meta != null) {
            meta.setDisplayName(text.common("reload_plugin"));
            reloadBtn.setItemMeta(meta);
        }
        inventory.setItem(53, reloadBtn);
        updateMetricsButton(inventory, plugin, lang);

        return inventory;
    }

    public static void updateMetricsButton(Inventory inventory, JavaPlugin plugin, PluginLang lang) {
        boolean enabled = plugin.getConfig().getBoolean("metrics.enabled", true);
        ItemStack button = ConfigIconography.createStateButton(enabled,
                lang.text("messages.config.metrics.title"));
        ItemMeta meta = button.getItemMeta();
        if (meta != null) {
            meta.setLore(List.of(
                    lang.text("messages.config.metrics.description"),
                    lang.text("messages.config.metrics." + (enabled ? "enabled" : "disabled")),
                    lang.text("messages.config.metrics." + (enabled ? "disable" : "enable")),
                    lang.text("messages.config.metrics.immediate")));
            button.setItemMeta(meta);
        }
        inventory.setItem(METRICS_SLOT, button);
    }

    public static boolean isConfigMenu(Inventory inventory) {
        return inventory.getHolder() instanceof Holder;
    }

    private static final class Holder implements InventoryHolder {
        @Override
        public Inventory getInventory() {
            return null;
        }
    }
}
