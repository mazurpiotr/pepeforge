package pepin.pepeforge.tools.scythe;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.block.BlockState;
import org.bukkit.block.data.Ageable;
import org.bukkit.entity.Item;
import org.bukkit.event.Event;
import org.bukkit.event.EventPriority;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockDropItemEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;
import org.mockbukkit.mockbukkit.plugin.PluginMock;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;
import pepin.pepeforge.config.setting.ConfigSpec;
import pepin.pepeforge.item.ItemIds;
import pepin.pepeforge.item.service.ItemAvailabilityService;
import pepin.pepeforge.item.service.ItemIdentificationService;
import pepin.pepeforge.util.itemmeta.ItemDurabilityCompat;
import org.mockito.MockedStatic;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyBoolean;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

/** One ripe wheat crop on farmland in the middle of a 3x3 iron Scythe sweep. */
class ScytheListenerTest {

    private static ServerMock server;
    private static PluginMock probe;

    private final Listener listener = new Listener() { };
    private final List<BlockDropItemEvent> dropEvents = new ArrayList<>();
    private final List<BlockPlaceEvent> placeEvents = new ArrayList<>();
    private Consumer<BlockBreakEvent> onBreak = event -> { };
    private Consumer<BlockDropItemEvent> onDrop = event -> { };
    private Consumer<BlockPlaceEvent> onPlace = event -> { };
    private PlayerMock player;
    private ScytheListener scythe;
    private Crop crop;
    // MockBukkit does not implement item wear; tool durability is covered by the live chisel test.
    private MockedStatic<ItemDurabilityCompat> durability;

    @BeforeAll
    static void startServer() {
        server = MockBukkit.mock();
        probe = MockBukkit.createMockPlugin();
    }

    @AfterAll
    static void stopServer() {
        MockBukkit.unmock();
    }

    @BeforeEach
    void setUp() {
        durability = mockStatic(ItemDurabilityCompat.class);
        listen(BlockBreakEvent.class, event -> onBreak.accept(event));
        listen(BlockDropItemEvent.class, event -> {
            dropEvents.add(event);
            onDrop.accept(event);
        });
        listen(BlockPlaceEvent.class, event -> {
            placeEvents.add(event);
            onPlace.accept(event);
        });
        player = server.addPlayer();
        player.getInventory().clear();
        player.getInventory().setItemInMainHand(new ItemStack(Material.IRON_HOE));
        ItemIdentificationService identification = mock(ItemIdentificationService.class);
        ItemAvailabilityService availability = mock(ItemAvailabilityService.class);
        when(identification.getItemId(any())).thenReturn(ItemIds.IRON_SCYTHE);
        when(availability.isEnabled(ItemIds.IRON_SCYTHE)).thenReturn(true);
        scythe = new ScytheListener(probe, identification, availability);
        crop = new Crop();
    }

    @AfterEach
    void tearDown() {
        HandlerList.unregisterAll(listener);
        durability.close();
    }

    private <T extends Event> void listen(Class<T> type, Consumer<T> handler) {
        server.getPluginManager().registerEvent(type, listener, EventPriority.NORMAL, (ignored, event) -> {
            if (event.getClass() == type) {
                handler.accept(type.cast(event));
            }
        }, probe);
    }

    @Test
    void harvestFiresTheDropEventAndReplantsTheCropBeforeThePlaceEvent() {
        harvest();

        assertEquals(1, dropEvents.size());
        assertEquals(Material.WHEAT, dropEvents.get(0).getBlockState().getType());
        assertEquals(1, placeEvents.size());
        assertEquals(Material.WHEAT, placeEvents.get(0).getBlockPlaced().getType());
        assertEquals(Material.AIR, placeEvents.get(0).getBlockReplacedState().getType());
        assertEquals(Material.WHEAT, crop.type.get());
        assertEquals(0, crop.age.get());
        // One of the two dropped seeds was planted.
        assertEquals(1, count(Material.WHEAT));
        assertEquals(1, count(Material.WHEAT_SEEDS));
    }

    @Test
    void disabledReplantingKeepsEverySeedAndLeavesTheFieldEmpty() {
        probe.getConfig().set(ConfigSpec.Scythe.REPLANT_ENABLED.path(), false);
        player.getInventory().addItem(new ItemStack(Material.WHEAT_SEEDS, 3));
        try {
            harvest();
        } finally {
            probe.getConfig().set(ConfigSpec.Scythe.REPLANT_ENABLED.path(), null);
        }

        assertTrue(placeEvents.isEmpty());
        assertEquals(Material.AIR, crop.type.get());
        assertEquals(1, count(Material.WHEAT));
        assertEquals(5, count(Material.WHEAT_SEEDS));
    }

    @Test
    void breakWithoutDropsGivesNothingAndFiresNoDropEvent() {
        onBreak = event -> event.setDropItems(false);

        harvest();

        assertTrue(dropEvents.isEmpty());
        assertEquals(0, count(Material.WHEAT));
        // Without drops or seeds in the inventory there is nothing to replant.
        assertTrue(placeEvents.isEmpty());
        assertEquals(Material.AIR, crop.type.get());
    }

    @Test
    void cancelledDropEventGivesNothing() {
        onDrop = event -> event.setCancelled(true);
        player.getInventory().addItem(new ItemStack(Material.WHEAT_SEEDS, 3));

        harvest();

        assertEquals(0, count(Material.WHEAT));
        // The replant used a seed from the inventory instead.
        assertEquals(2, count(Material.WHEAT_SEEDS));
        assertEquals(Material.WHEAT, crop.type.get());
    }

    @Test
    void dropListenersDecideWhichItemsReachTheInventory() {
        onDrop = event -> event.getItems().removeIf(item -> item.getItemStack().getType() == Material.WHEAT);

        harvest();

        assertEquals(0, count(Material.WHEAT));
        assertEquals(1, count(Material.WHEAT_SEEDS));
    }

    @Test
    void refusedReplantRevertsTheCropAndKeepsTheSeed() {
        onPlace = event -> event.setCancelled(true);

        harvest();

        assertEquals(1, placeEvents.size());
        assertEquals(Material.AIR, crop.type.get());
        assertEquals(1, count(Material.WHEAT));
        assertEquals(2, count(Material.WHEAT_SEEDS));
    }

    @Test
    void refusedBreakLeavesTheCropUntouched() {
        onBreak = event -> event.setCancelled(true);

        harvest();

        assertTrue(dropEvents.isEmpty());
        assertTrue(placeEvents.isEmpty());
        assertEquals(Material.WHEAT, crop.type.get());
        assertEquals(7, crop.age.get());
    }

    private void harvest() {
        scythe.onCropBreak(new BlockBreakEvent(crop.block, player));
    }

    private int count(Material material) {
        int total = 0;
        for (ItemStack stack : player.getInventory().getStorageContents()) {
            if (stack != null && stack.getType() == material) {
                total += stack.getAmount();
            }
        }
        return total;
    }

    /** A wheat block whose type, age and snapshots behave like a real block. */
    private static final class Crop {
        private final World world = mock(World.class);
        private final Block block = mock(Block.class);
        private final AtomicReference<Material> type = new AtomicReference<>(Material.WHEAT);
        private final AtomicInteger age = new AtomicInteger(7);

        private Crop() {
            Block soil = mock(Block.class);
            when(soil.getType()).thenReturn(Material.FARMLAND);
            Block outside = mock(Block.class);
            when(outside.getType()).thenReturn(Material.DIRT);
            when(world.getBlockAt(anyInt(), anyInt(), anyInt())).thenAnswer(call ->
                    (int) call.getArgument(0) == 0 && (int) call.getArgument(2) == 0 ? block : outside);
            when(world.createEntity(any(Location.class), eq(Item.class))).thenAnswer(call -> item());

            when(block.getWorld()).thenReturn(world);
            when(block.getX()).thenReturn(0);
            when(block.getY()).thenReturn(64);
            when(block.getZ()).thenReturn(0);
            when(block.getLocation()).thenAnswer(call -> new Location(world, 0.0D, 64.0D, 0.0D));
            when(block.getRelative(0, -1, 0)).thenReturn(soil);
            when(block.getRelative(BlockFace.DOWN)).thenReturn(soil);
            when(block.getType()).thenAnswer(call -> type.get());
            when(block.getBlockData()).thenAnswer(call -> ageable());
            doAnswer(call -> {
                type.set(call.getArgument(0));
                age.set(0);
                return null;
            }).when(block).setType(any(Material.class), anyBoolean());
            doAnswer(call -> {
                age.set(((Ageable) call.getArgument(0)).getAge());
                return null;
            }).when(block).setBlockData(any(), anyBoolean());
            when(block.getState()).thenAnswer(call -> snapshot());
            when(block.getDrops(any(ItemStack.class), any())).thenAnswer(call -> List.of(
                    new ItemStack(Material.WHEAT), new ItemStack(Material.WHEAT_SEEDS, 2)));
        }

        private Object ageable() {
            if (type.get().isAir()) {
                return mock(org.bukkit.block.data.BlockData.class);
            }
            Ageable data = mock(Ageable.class);
            when(data.getAge()).thenAnswer(call -> age.get());
            when(data.getMaximumAge()).thenReturn(7);
            doAnswer(call -> {
                when(data.getAge()).thenReturn(call.getArgument(0));
                return null;
            }).when(data).setAge(anyInt());
            return data;
        }

        private BlockState snapshot() {
            Material savedType = type.get();
            int savedAge = age.get();
            BlockState state = mock(BlockState.class);
            when(state.getType()).thenReturn(savedType);
            when(state.getBlock()).thenReturn(block);
            when(state.update(anyBoolean(), anyBoolean())).thenAnswer(call -> {
                type.set(savedType);
                age.set(savedAge);
                return true;
            });
            return state;
        }

        private static Item item() {
            Item item = mock(Item.class);
            AtomicReference<ItemStack> stack = new AtomicReference<>();
            doAnswer(call -> {
                stack.set(call.getArgument(0));
                return null;
            }).when(item).setItemStack(any());
            when(item.getItemStack()).thenAnswer(call -> stack.get());
            return item;
        }
    }
}
