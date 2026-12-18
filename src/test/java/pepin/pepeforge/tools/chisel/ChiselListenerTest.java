package pepin.pepeforge.tools.chisel;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.when;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockFace;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockbukkit.mockbukkit.entity.PlayerMock;
import pepin.pepeforge.item.service.ItemAvailabilityService;
import pepin.pepeforge.item.service.ItemIdentificationService;

class ChiselListenerTest {
    // MockBukkit does not implement item wear, so the requested wear is recorded instead of applied.
    private org.mockito.MockedStatic<pepin.pepeforge.util.itemmeta.ItemDurabilityCompat> durability;
    private int wear;
    private static ServerMock server;
    private static JavaPlugin plugin;

    private PlayerMock player;
    private Block block;
    private ItemStack tool;
    private EventRecorder recorder;

    @BeforeAll
    static void startServer() {
        server = MockBukkit.mock();
        plugin = MockBukkit.createMockPlugin();
    }

    @AfterAll
    static void stopServer() {
        MockBukkit.unmock();
    }

    @BeforeEach
    void setUp() {
        wear = 0;
        durability = mockStatic(pepin.pepeforge.util.itemmeta.ItemDurabilityCompat.class);
        durability.when(() -> pepin.pepeforge.util.itemmeta.ItemDurabilityCompat.damage(any(), any(), anyInt()))
                .thenAnswer(call -> {
                    wear += (int) call.getArgument(2);
                    return null;
                });
        player = server.addPlayer();
        block = server.addSimpleWorld("chisel_" + System.nanoTime()).getBlockAt(0, 64, 0);
        block.setType(Material.STONE);
        tool = new ItemStack(ChiselDefinition.BASE_MATERIAL);
        player.getInventory().setItemInMainHand(tool);
        recorder = new EventRecorder();
        server.getPluginManager().registerEvents(recorder, plugin);
    }

    @AfterEach
    void tearDown() {
        HandlerList.unregisterAll(plugin);
        durability.close();
    }

    @Test
    void placeModeConvertsWithoutDispatchingBreakEvent() {
        PlayerInteractEvent interaction = rightClick();
        listener(ChiselProtectionEvent.PLACE).onRightClick(interaction);

        assertEquals(Material.STONE_BRICKS, block.getType());
        assertTrue(recorder.breaks.isEmpty());
        assertEquals(1, recorder.places.size());
        BlockPlaceEvent placeEvent = recorder.places.get(0);
        ChiselProbeEvent probe = assertInstanceOf(ChiselProbeEvent.class, placeEvent);
        assertEquals(Material.STONE, probe.getChiselSourceMaterial());
        assertEquals(Material.STONE_BRICKS, probe.getChiselTargetMaterial());
        assertEquals(Material.STONE, placeEvent.getBlockReplacedState().getType());
        assertEquals(Material.STONE_BRICKS, recorder.placedTypeDuringEvent.get(0));
        assertTrue(interaction.isCancelled());
        assertEquals(ChiselDefinition.DURABILITY_COST, damage());
    }

    @Test
    void cancelledPlaceEventRestoresBlockAndKeepsDurability() {
        recorder.cancelPlace = true;
        PlayerInteractEvent interaction = rightClick();
        listener(ChiselProtectionEvent.PLACE).onRightClick(interaction);

        assertEquals(Material.STONE, block.getType());
        assertFalse(interaction.isCancelled());
        assertEquals(0, damage());
    }

    @Test
    void deniedBuildPermissionRestoresBlock() {
        recorder.denyBuild = true;
        listener(ChiselProtectionEvent.PLACE).onRightClick(rightClick());

        assertEquals(Material.STONE, block.getType());
        assertEquals(0, damage());
    }

    @Test
    void sneakingCyclesBackward() {
        player.setSneaking(true);
        listener(ChiselProtectionEvent.PLACE).onRightClick(rightClick());

        assertEquals(Material.CHISELED_STONE_BRICKS, block.getType());
    }

    @Test
    void breakModeDispatchesMarkedBreakEventBeforeConversion() {
        listener(ChiselProtectionEvent.BREAK).onRightClick(rightClick());

        assertEquals(Material.STONE_BRICKS, block.getType());
        assertTrue(recorder.places.isEmpty());
        assertEquals(1, recorder.breaks.size());
        BlockBreakEvent breakEvent = recorder.breaks.get(0);
        assertInstanceOf(ChiselProbeEvent.class, breakEvent);
        assertEquals(Material.STONE, recorder.brokenTypeDuringEvent.get(0));
        assertFalse(breakEvent.isDropItems());
        assertEquals(0, breakEvent.getExpToDrop());
    }

    @Test
    void cancelledBreakEventLeavesBlockUnchanged() {
        recorder.cancelBreak = true;
        listener(ChiselProtectionEvent.BREAK).onRightClick(rightClick());

        assertEquals(Material.STONE, block.getType());
        assertEquals(0, damage());
    }

    private ChiselListener listener(ChiselProtectionEvent protectionEvent) {
        ItemIdentificationService identification = mock(ItemIdentificationService.class);
        ItemAvailabilityService availability = mock(ItemAvailabilityService.class);
        when(identification.matches(any(), eq(ChiselDefinition.ITEM_ID))).thenReturn(true);
        when(availability.isEnabled(ChiselDefinition.ITEM_ID)).thenReturn(true);
        return new ChiselListener(identification, availability, new ChiselSettings(protectionEvent));
    }

    private PlayerInteractEvent rightClick() {
        return new PlayerInteractEvent(player, Action.RIGHT_CLICK_BLOCK, tool, block, BlockFace.UP,
                EquipmentSlot.HAND);
    }

    private int damage() {
        return wear;
    }

    public static final class EventRecorder implements Listener {
        private final List<BlockPlaceEvent> places = new ArrayList<>();
        private final List<BlockBreakEvent> breaks = new ArrayList<>();
        private final List<Material> placedTypeDuringEvent = new ArrayList<>();
        private final List<Material> brokenTypeDuringEvent = new ArrayList<>();
        private boolean cancelPlace;
        private boolean denyBuild;
        private boolean cancelBreak;

        @EventHandler
        public void onPlace(BlockPlaceEvent event) {
            places.add(event);
            placedTypeDuringEvent.add(event.getBlockPlaced().getType());
            event.setCancelled(cancelPlace);
            if (denyBuild) {
                event.setBuild(false);
            }
        }

        @EventHandler
        public void onBreak(BlockBreakEvent event) {
            breaks.add(event);
            brokenTypeDuringEvent.add(event.getBlock().getType());
            event.setCancelled(cancelBreak);
        }
    }
}
