package pepin.pepeforge.gui;

import org.bukkit.Material;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryView;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.entity.PlayerMock;
import pepin.pepeforge.item.ItemFactory;
import pepin.pepeforge.item.ItemRegistry;
import pepin.pepeforge.item.service.ItemAvailabilityService;
import pepin.pepeforge.item.service.ItemIdentificationService;
import pepin.pepeforge.lang.PluginLang;
import pepin.pepeforge.stats.StatisticsManager;
import pepin.pepeforge.util.combat.TwoHandedEquipmentObserver;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CustomItemsMenuListenerTest {

    private static final String KNIFE = "throwing_knife";

    @BeforeAll
    static void startServer() {
        MockBukkit.mock();
    }

    @AfterAll
    static void stopServer() {
        MockBukkit.unmock();
    }

    @Test
    void clickGrantsAFullStackAndCountsItAsGiven() {
        PluginLang lang = mock(PluginLang.class);
        when(lang.text(anyString())).thenReturn("Items");
        when(lang.message(anyString())).thenReturn("Received");
        ItemRegistry registry = mock(ItemRegistry.class);
        when(registry.itemIds()).thenReturn(List.of());
        ItemAvailabilityService availability = mock(ItemAvailabilityService.class);
        when(availability.isEnabled(KNIFE)).thenReturn(true);
        ItemIdentificationService identification = mock(ItemIdentificationService.class);
        when(identification.getItemId(any(ItemStack.class))).thenReturn(KNIFE);
        StatisticsManager stats = mock(StatisticsManager.class);
        CustomItemsMenuListener listener = new CustomItemsMenuListener(lang, identification, availability,
                mock(TwoHandedEquipmentObserver.class), stats);

        Inventory menu = CustomItemsMenu.create(lang, registry, mock(ItemFactory.class), availability);
        ItemStack shown = new ItemStack(Material.IRON_NUGGET);
        menu.setItem(0, shown);
        PlayerMock player = MockBukkit.getMock().addPlayer();
        InventoryView view = mock(InventoryView.class);
        when(view.getTopInventory()).thenReturn(menu);
        InventoryClickEvent event = mock(InventoryClickEvent.class);
        when(event.getView()).thenReturn(view);
        when(event.getClickedInventory()).thenReturn(menu);
        when(event.getWhoClicked()).thenReturn(player);
        when(event.getCurrentItem()).thenReturn(shown);

        listener.onClick(event);

        assertTrue(player.getInventory().contains(Material.IRON_NUGGET, shown.getMaxStackSize()));
        assertEquals(1, shown.getAmount());
        verify(stats).incrementGiven(KNIFE);
    }
}
