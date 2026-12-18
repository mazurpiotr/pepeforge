package pepin.pepeforge.gui;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.ItemStack;
import pepin.pepeforge.item.ItemFactory;
import pepin.pepeforge.item.service.ItemAvailabilityService;
import pepin.pepeforge.item.service.ItemIdentificationService;
import pepin.pepeforge.lang.PluginLang;
import pepin.pepeforge.stats.StatisticsManager;
import pepin.pepeforge.util.combat.TwoHandedEquipmentObserver;

public final class CustomItemsMenuListener implements Listener {

    private final PluginLang lang;
    private final ItemIdentificationService itemIdentification;
    private final ItemAvailabilityService itemAvailability;
    private final TwoHandedEquipmentObserver equipmentObserver;
    private final StatisticsManager statsManager;

    public CustomItemsMenuListener(PluginLang lang, ItemIdentificationService itemIdentification,
            ItemAvailabilityService itemAvailability,
            TwoHandedEquipmentObserver equipmentObserver, StatisticsManager statsManager) {
        this.lang = lang;
        this.itemIdentification = itemIdentification;
        this.itemAvailability = itemAvailability;
        this.equipmentObserver = equipmentObserver;
        this.statsManager = statsManager;
    }

    @EventHandler(ignoreCancelled = true)
    public void onClick(InventoryClickEvent event) {
        if (!CustomItemsMenu.isCustomItemsMenu(event.getView().getTopInventory())) {
            return;
        }

        if (event.getClickedInventory() == null) {
            return;
        }

        event.setCancelled(true);

        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        if (event.getClickedInventory() != event.getView().getTopInventory()) {
            return;
        }

        ItemStack clicked = event.getCurrentItem();
        if (clicked == null) {
            return;
        }

        String itemId = itemIdentification.getItemId(clicked);
        if (itemId == null || !itemAvailability.isEnabled(itemId)) {
            return;
        }

        ItemStack granted = ItemFactory.asFullStack(clicked.clone());
        player.getInventory().addItem(granted).values()
                .forEach(overflow -> player.getWorld().dropItemNaturally(player.getLocation(), overflow));
        equipmentObserver.requestRefresh(player);
        statsManager.incrementGiven(itemId);
        player.sendMessage(lang.message("messages.menu.item_received"));
    }

    @EventHandler(ignoreCancelled = true)
    public void onDrag(InventoryDragEvent event) {
        if (!CustomItemsMenu.isCustomItemsMenu(event.getView().getTopInventory())) {
            return;
        }
        event.setCancelled(true);
    }
}
