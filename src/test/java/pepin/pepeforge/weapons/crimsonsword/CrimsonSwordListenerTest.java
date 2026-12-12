package pepin.pepeforge.weapons.crimsonsword;

import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.junit.jupiter.api.Test;
import pepin.pepeforge.item.service.ItemAvailabilityService;
import pepin.pepeforge.item.service.ItemIdentificationService;
import pepin.pepeforge.util.aura.AuraManager;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CrimsonSwordListenerTest {

    @Test
    void stoppedListenerNoLongerReportsAHeldSwordToQueuedAuraTicks() {
        ItemIdentificationService identification = mock(ItemIdentificationService.class);
        ItemAvailabilityService availability = mock(ItemAvailabilityService.class);
        when(identification.matches(any(), eq(CrimsonSwordDefinition.ITEM_ID))).thenReturn(true);
        when(availability.isEnabled(CrimsonSwordDefinition.ITEM_ID)).thenReturn(true);
        Player player = mock(Player.class);
        PlayerInventory inventory = mock(PlayerInventory.class);
        when(player.getInventory()).thenReturn(inventory);
        when(inventory.getItemInMainHand()).thenReturn(mock(ItemStack.class));
        CrimsonSwordListener listener = new CrimsonSwordListener(identification, availability,
                mock(CrimsonSwordManager.class), mock(AuraManager.class));

        assertTrue(listener.isHoldingCrimsonSword(player));
        listener.stop();
        assertFalse(listener.isHoldingCrimsonSword(player));
    }
}
