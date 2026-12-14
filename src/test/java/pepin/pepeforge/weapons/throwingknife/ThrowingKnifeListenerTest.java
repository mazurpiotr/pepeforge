package pepin.pepeforge.weapons.throwingknife;

import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import org.bukkit.block.BlockFace;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.plugin.java.JavaPlugin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import pepin.pepeforge.item.ItemFactory;
import pepin.pepeforge.item.service.ItemAvailabilityService;
import pepin.pepeforge.item.service.ItemIdentificationService;
import pepin.pepeforge.util.cooldown.CooldownManager;

class ThrowingKnifeListenerTest {

    private Player player;
    private ItemStack knife;
    private CooldownManager cooldowns;
    private ThrowingKnifeListener listener;

    @BeforeEach
    void setup() {
        MockBukkit.mock();
        JavaPlugin plugin = MockBukkit.createMockPlugin();
        ItemIdentificationService identification = mock(ItemIdentificationService.class);
        ItemAvailabilityService availability = mock(ItemAvailabilityService.class);
        cooldowns = mock(CooldownManager.class);
        player = mock(Player.class);
        knife = mock(ItemStack.class);
        PlayerInventory inventory = mock(PlayerInventory.class);
        when(player.getInventory()).thenReturn(inventory);
        when(inventory.getItemInMainHand()).thenReturn(knife);
        when(availability.isEnabled(ThrowingKnifeDefinition.ITEM_ID)).thenReturn(true);
        when(identification.matches(knife, ThrowingKnifeDefinition.ITEM_ID)).thenReturn(true);
        // Stops the throw right after the guards, so the test needs no world or scheduler.
        when(cooldowns.isOnCooldown(player, "throwing_knife")).thenReturn(true);
        listener = new ThrowingKnifeListener(plugin, mock(ItemFactory.class), identification, availability,
                cooldowns);
    }

    @AfterEach
    void tearDown() {
        MockBukkit.unmock();
    }

    @Test
    void allowedRightClickReachesTheThrow() {
        listener.onPlayerInteract(rightClick(EquipmentSlot.HAND));

        verify(cooldowns).isOnCooldown(player, "throwing_knife");
    }

    @Test
    void deniedItemUseDoesNotThrowOrConsumeTheKnife() {
        PlayerInteractEvent event = rightClick(EquipmentSlot.HAND);
        event.setUseItemInHand(Event.Result.DENY);

        listener.onPlayerInteract(event);

        verify(cooldowns, never()).isOnCooldown(player, "throwing_knife");
        verify(cooldowns, never()).setCooldown(eq(player), anyString(), anyLong());
        verify(knife, never()).setAmount(anyInt());
    }

    @Test
    void offHandEventIsIgnored() {
        listener.onPlayerInteract(rightClick(EquipmentSlot.OFF_HAND));

        verify(cooldowns, never()).isOnCooldown(player, "throwing_knife");
        verify(knife, never()).setAmount(anyInt());
    }

    private PlayerInteractEvent rightClick(EquipmentSlot hand) {
        return new PlayerInteractEvent(player, Action.RIGHT_CLICK_AIR, knife, null, BlockFace.SELF, hand);
    }
}
