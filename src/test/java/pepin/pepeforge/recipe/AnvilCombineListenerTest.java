package pepin.pepeforge.recipe;

import org.bukkit.Material;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.event.inventory.PrepareGrindstoneEvent;
import org.bukkit.inventory.AnvilInventory;
import org.bukkit.inventory.GrindstoneInventory;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.Test;
import pepin.pepeforge.item.ItemIds;
import pepin.pepeforge.item.service.ItemIdentificationService;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AnvilCombineListenerTest {

    private final ItemIdentificationService identification = mock(ItemIdentificationService.class);
    private final AnvilCombineListener listener = new AnvilCombineListener(identification);

    @Test
    void differentItemsSharingABaseItemCannotBeCombined() {
        assertAnvilBlocked(item(Material.DIAMOND_SWORD, ItemIds.OBSIDIAN_GLAIVE), item(Material.DIAMOND_SWORD, null));
        assertAnvilBlocked(item(Material.DIAMOND_SWORD, null), item(Material.DIAMOND_SWORD, ItemIds.OBSIDIAN_GLAIVE));
        assertAnvilBlocked(item(Material.DIAMOND_SWORD, ItemIds.CRESCENT_KHOPESH),
                item(Material.DIAMOND_SWORD, ItemIds.EMBERFANG));
    }

    @Test
    void sameItemsBooksMaterialsAndRenamingStayAvailable() {
        assertAnvilAllowed(item(Material.DIAMOND_SWORD, ItemIds.OBSIDIAN_GLAIVE),
                item(Material.DIAMOND_SWORD, ItemIds.OBSIDIAN_GLAIVE));
        assertAnvilAllowed(item(Material.DIAMOND_SWORD, ItemIds.OBSIDIAN_GLAIVE), item(Material.ENCHANTED_BOOK, null));
        assertAnvilAllowed(item(Material.DIAMOND_SWORD, ItemIds.OBSIDIAN_GLAIVE), item(Material.OBSIDIAN, null));
        assertAnvilAllowed(item(Material.DIAMOND_SWORD, ItemIds.OBSIDIAN_GLAIVE), null);
        assertAnvilAllowed(item(Material.DIAMOND_SWORD, null), item(Material.DIAMOND_SWORD, null));
    }

    @Test
    void grindstoneOnlyMergesCopiesOfTheSameItem() {
        PrepareGrindstoneEvent blocked = grindstone(item(Material.DIAMOND_SWORD, ItemIds.OBSIDIAN_GLAIVE),
                item(Material.DIAMOND_SWORD, null));
        listener.onPrepareGrindstone(blocked);
        verify(blocked).setResult(null);

        PrepareGrindstoneEvent same = grindstone(item(Material.DIAMOND_SWORD, ItemIds.OBSIDIAN_GLAIVE),
                item(Material.DIAMOND_SWORD, ItemIds.OBSIDIAN_GLAIVE));
        listener.onPrepareGrindstone(same);
        PrepareGrindstoneEvent single = grindstone(item(Material.DIAMOND_SWORD, ItemIds.OBSIDIAN_GLAIVE), null);
        listener.onPrepareGrindstone(single);
        verify(same, never()).setResult(any());
        verify(single, never()).setResult(any());
    }

    private void assertAnvilBlocked(ItemStack left, ItemStack right) {
        PrepareAnvilEvent event = anvil(left, right);
        listener.onPrepareAnvil(event);
        verify(event).setResult(null);
    }

    private void assertAnvilAllowed(ItemStack left, ItemStack right) {
        PrepareAnvilEvent event = anvil(left, right);
        listener.onPrepareAnvil(event);
        verify(event, never()).setResult(any());
    }

    private ItemStack item(Material material, String itemId) {
        ItemStack item = mock(ItemStack.class);
        when(item.getType()).thenReturn(material);
        when(identification.getItemId(item)).thenReturn(itemId);
        return item;
    }

    private static PrepareAnvilEvent anvil(ItemStack left, ItemStack right) {
        AnvilInventory inventory = mock(AnvilInventory.class);
        when(inventory.getItem(0)).thenReturn(left);
        when(inventory.getItem(1)).thenReturn(right);
        PrepareAnvilEvent event = mock(PrepareAnvilEvent.class);
        when(event.getInventory()).thenReturn(inventory);
        return event;
    }

    private static PrepareGrindstoneEvent grindstone(ItemStack upper, ItemStack lower) {
        GrindstoneInventory inventory = mock(GrindstoneInventory.class);
        when(inventory.getItem(0)).thenReturn(upper);
        when(inventory.getItem(1)).thenReturn(lower);
        PrepareGrindstoneEvent event = mock(PrepareGrindstoneEvent.class);
        when(event.getInventory()).thenReturn(inventory);
        return event;
    }
}
