package pepin.pepeforge.gui;

import java.util.Objects;

import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import org.bukkit.Bukkit;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.event.inventory.InventoryType;
import pepin.pepeforge.item.ItemFactory;
import pepin.pepeforge.item.ItemRegistry;
import pepin.pepeforge.item.service.ItemAvailabilityService;
import pepin.pepeforge.lang.PluginLang;

public final class CustomItemsMenu {

    private CustomItemsMenu() {
    }

    public static @NonNull Inventory create(PluginLang lang, ItemRegistry itemRegistry,
                                            ItemFactory itemFactory,
                                            ItemAvailabilityService itemAvailability) {
        Holder holder = new Holder();

        Inventory inventory = Objects.requireNonNull(
            Bukkit.createInventory(
                holder,
                InventoryType.CHEST,
                lang.text("messages.menu.title")
        ));

        holder.setInventory(inventory);

        int slot = 0;
        for (String itemId : itemRegistry.itemIds()) {
            if (itemAvailability.isEnabled(itemId)) {
                inventory.setItem(slot++, itemFactory.create(itemId));
            }
        }

        return inventory;
    }

    private static final class Holder implements InventoryHolder {

        private @Nullable Inventory inventory;

        private void setInventory(Inventory inventory) {
            this.inventory = inventory;
        }

        @Override
        public Inventory getInventory() {
            if (inventory == null) {
                throw new IllegalStateException("Inventory has not been initialized yet");
            }
            return inventory;
        }
    }

    public static boolean isCustomItemsMenu(Inventory inventory) {
        return inventory.getHolder() instanceof Holder;
    }
}
