package pepin.pepeforge.weapons.throwingknife;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyFloat;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.CALLS_REAL_METHODS;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.entity.Snowball;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.inventory.meta.ItemMeta;
import org.mockito.MockedStatic;
import pepin.pepeforge.util.itemmeta.ItemMetaCompat;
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
    private ItemFactory itemFactory;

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
        itemFactory = mock(ItemFactory.class);
        listener = new ThrowingKnifeListener(plugin, itemFactory, identification, availability,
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

    @Test
    void carrierItemIsNotEmptyAndUsesTheInvisibleAirModel() {
        try (MockedStatic<ItemMetaCompat> metadata = mockStatic(ItemMetaCompat.class, CALLS_REAL_METHODS)) {
            ItemStack carrier = ThrowingKnifeListener.carrierItem();

            assertEquals(Material.SNOWBALL, carrier.getType());
            assertFalse(carrier.isEmpty());
            metadata.verify(() -> ItemMetaCompat.setItemModel(any(ItemMeta.class),
                    eq(NamespacedKey.minecraft("air"))));
        }
    }

    @Test
    void knifeHitIsHandledWithoutVanillaSnowballHitAndRemovesTheProjectile() {
        Snowball snowball = snowball(true);
        Block block = mock(Block.class);
        when(itemFactory.create(ThrowingKnifeDefinition.ITEM_ID)).thenReturn(new ItemStack(Material.IRON_SWORD));
        ProjectileHitEvent event = new ProjectileHitEvent(snowball, null, block, BlockFace.UP);

        listener.onProjectileHit(event);

        assertTrue(event.isCancelled());
        verify(snowball).remove();
        verify(snowball.getWorld()).dropItemNaturally(any(Location.class), any(ItemStack.class));
        verify(snowball.getWorld()).playSound(any(Location.class), eq(Sound.BLOCK_METAL_HIT), anyFloat(), anyFloat());
    }

    @Test
    void foreignSnowballHitIsLeftToVanilla() {
        Snowball snowball = snowball(false);
        ProjectileHitEvent event = new ProjectileHitEvent(snowball, null, mock(Block.class), BlockFace.UP);

        listener.onProjectileHit(event);

        assertFalse(event.isCancelled());
        verify(snowball, never()).remove();
    }

    @SuppressWarnings("unchecked")
    private Snowball snowball(boolean knife) {
        Snowball snowball = mock(Snowball.class);
        PersistentDataContainer data = mock(PersistentDataContainer.class);
        World world = mock(World.class);
        when(snowball.getPersistentDataContainer()).thenReturn(data);
        when(data.has(any(NamespacedKey.class), any(PersistentDataType.class))).thenReturn(knife);
        when(snowball.getPassengers()).thenReturn(List.of());
        when(snowball.getWorld()).thenReturn(world);
        when(snowball.getLocation()).thenReturn(new Location(world, 0.0D, 64.0D, 0.0D));
        return snowball;
    }

    private PlayerInteractEvent rightClick(EquipmentSlot hand) {
        return new PlayerInteractEvent(player, Action.RIGHT_CLICK_AIR, knife, null, BlockFace.SELF, hand);
    }
}
