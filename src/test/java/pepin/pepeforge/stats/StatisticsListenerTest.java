package pepin.pepeforge.stats;

import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.CraftItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.plugin.java.JavaPlugin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import pepin.pepeforge.item.service.ItemIdentificationService;
import pepin.pepeforge.util.scheduler.ScheduledTaskCompat;
import pepin.pepeforge.util.scheduler.SchedulerCompat;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class StatisticsListenerTest {

    private static final String KNIFE = "throwing_knife";

    private final JavaPlugin plugin = mock(JavaPlugin.class);
    private final StatisticsManager stats = mock(StatisticsManager.class);
    private final ItemIdentificationService identification = mock(ItemIdentificationService.class);
    private final Player player = mock(Player.class);
    private final PlayerInventory inventory = mock(PlayerInventory.class);
    private final List<Runnable> delayed = new ArrayList<>();
    private MockedStatic<SchedulerCompat> scheduler;
    private StatisticsListener listener;

    @BeforeEach
    void setUp() {
        when(player.getInventory()).thenReturn(inventory);
        when(player.isOnline()).thenReturn(true);
        when(inventory.getStorageContents()).thenReturn(new ItemStack[0]);
        scheduler = mockStatic(SchedulerCompat.class);
        scheduler.when(() -> SchedulerCompat.runLaterForPlayer(eq(player), eq(plugin), any(Runnable.class),
                eq(1L))).thenAnswer(call -> {
                    delayed.add(call.getArgument(2));
                    return mock(ScheduledTaskCompat.class);
                });
        listener = new StatisticsListener(plugin, stats, identification);
    }

    @AfterEach
    void tearDown() {
        scheduler.close();
    }

    @Test
    void plainClickCountsOneCraft() {
        listener.onCraftItem(craft(ClickType.LEFT, knives(4), null));

        verify(stats).incrementCrafted(KNIFE);
    }

    @Test
    void clickWithAnotherItemOnTheCursorCountsNothing() {
        listener.onCraftItem(craft(ClickType.LEFT, knives(4), new ItemStack(Material.STONE)));

        verify(stats, never()).incrementCrafted(anyString());
    }

    @Test
    void shiftClickCountsCraftsFromTheInventoryChange() {
        ItemStack[] before = {knives(2)};
        ItemStack[] after = {knives(16), knives(2)};
        when(inventory.getStorageContents()).thenReturn(before);
        listener.onCraftItem(craft(ClickType.SHIFT_LEFT, knives(4), null));
        verify(stats, never()).incrementCrafted(anyString(), anyInt());

        when(inventory.getStorageContents()).thenReturn(after);
        assertEquals(1, delayed.size());
        delayed.getFirst().run();

        verify(stats).incrementCrafted(KNIFE, 4);
    }

    @Test
    void shiftClickWithAFullInventoryCountsNothing() {
        ItemStack[] full = {knives(16)};
        when(inventory.getStorageContents()).thenReturn(full);
        listener.onCraftItem(craft(ClickType.SHIFT_LEFT, knives(4), null));
        delayed.getFirst().run();

        verify(stats, never()).incrementCrafted(anyString(), anyInt());
        verify(stats, never()).incrementCrafted(KNIFE);
    }

    @Test
    void shiftClickIsNotCountedWhenThePlayerLeftBeforeTheNextTick() {
        listener.onCraftItem(craft(ClickType.SHIFT_LEFT, knives(4), null));
        when(player.isOnline()).thenReturn(false);
        delayed.getFirst().run();

        verify(stats, never()).incrementCrafted(anyString(), anyInt());
    }

    private ItemStack knives(int amount) {
        ItemStack stack = mock(ItemStack.class);
        when(stack.getType()).thenReturn(Material.IRON_NUGGET);
        when(stack.getAmount()).thenReturn(amount);
        when(stack.getMaxStackSize()).thenReturn(16);
        when(identification.getItemId(stack)).thenReturn(KNIFE);
        return stack;
    }

    private CraftItemEvent craft(ClickType click, ItemStack result, ItemStack cursor) {
        CraftItemEvent event = mock(CraftItemEvent.class);
        when(event.getCurrentItem()).thenReturn(result);
        when(event.getClick()).thenReturn(click);
        when(event.isShiftClick()).thenReturn(click.isShiftClick());
        when(event.getWhoClicked()).thenReturn(player);
        when(event.getCursor()).thenReturn(cursor);
        return event;
    }
}
