package pepin.pepeforge.weapons.anchor;

import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.entity.ItemDisplay;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;
import org.mockito.Answers;
import org.mockito.MockedStatic;
import pepin.pepeforge.item.service.ItemAvailabilityService;
import pepin.pepeforge.item.service.ItemIdentificationService;
import pepin.pepeforge.lang.PluginLang;
import pepin.pepeforge.util.cooldown.CooldownManager;
import pepin.pepeforge.util.scheduler.ScheduledTaskCompat;
import pepin.pepeforge.util.scheduler.SchedulerCompat;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicReference;
import java.util.logging.Handler;
import java.util.logging.Level;
import java.util.logging.LogRecord;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.when;

class AnchorListenerTest {

    private ServerMock server;
    private JavaPlugin plugin;
    private World world;
    private AnchorListener listener;
    private MockedStatic<SchedulerCompat> scheduler;

    @BeforeEach
    void setUp() {
        server = MockBukkit.mock();
        // MockBukkit does not implement Server#isStopping; plugin disable is not a server stop here.
        scheduler = mockStatic(SchedulerCompat.class, Answers.CALLS_REAL_METHODS);
        scheduler.when(SchedulerCompat::isServerStopping).thenReturn(false);
        plugin = MockBukkit.createMockPlugin();
        world = server.addSimpleWorld("anchor_world");
        listener = new AnchorListener(
                plugin,
                mock(ItemIdentificationService.class),
                mock(ItemAvailabilityService.class),
                mock(CooldownManager.class),
                mock(PluginLang.class));
    }

    @AfterEach
    void tearDown() {
        scheduler.close();
        MockBukkit.unmock();
    }

    @Test
    void disabledPluginReturnsInFlightAnchorToOwnedPlayerSynchronously() throws ReflectiveOperationException {
        Player player = server.addPlayer();
        ItemStack anchor = anchorItem();
        seedThrow(player.getUniqueId(), anchor, player.getLocation());
        server.getPluginManager().disablePlugin(plugin);

        assertDoesNotThrow(listener::cleanup);

        scheduler.verify(() -> SchedulerCompat.runForPlayer(any(), any(), any()), never());

        assertEquals(anchor, player.getInventory().getItemInMainHand());
        assertTrue(activeThrows().isEmpty());
    }

    @Test
    void disabledPluginDropsAnchorSynchronouslyWhenInventoryIsFull() throws ReflectiveOperationException {
        Player player = server.addPlayer();
        player.teleport(new Location(world, 0.5D, 64.0D, 0.5D));
        fillInventory(player);
        ItemStack anchor = anchorItem();
        seedThrow(player.getUniqueId(), anchor, player.getLocation());
        server.getPluginManager().disablePlugin(plugin);

        assertDoesNotThrow(listener::cleanup);

        scheduler.verify(() -> SchedulerCompat.runAtLocation(any(), any(), any()), never());

        assertTrue(droppedItems().contains(anchor));
        assertTrue(activeThrows().isEmpty());
    }

    @Test
    void disabledPluginDropsOfflineThrowersAnchorAtThrowOrigin() throws ReflectiveOperationException {
        ItemStack anchor = anchorItem();
        seedThrow(UUID.randomUUID(), anchor, new Location(world, 4.5D, 64.0D, 4.5D));
        server.getPluginManager().disablePlugin(plugin);

        assertDoesNotThrow(listener::cleanup);

        assertTrue(droppedItems().contains(anchor));
        assertTrue(activeThrows().isEmpty());
    }

    @Test
    void disabledPluginWithoutRegionOwnershipLogsInsteadOfScheduling() throws ReflectiveOperationException {
        Player player = server.addPlayer();
        ItemStack anchor = anchorItem();
        seedThrow(player.getUniqueId(), anchor, player.getLocation());
        server.getPluginManager().disablePlugin(plugin);
        List<LogRecord> warnings = captureWarnings();

        scheduler.when(() -> SchedulerCompat.isOwnedByCurrentRegion(any(Entity.class))).thenReturn(false);

        assertDoesNotThrow(listener::cleanup);

        scheduler.verify(() -> SchedulerCompat.runForPlayer(any(), any(), any()), never());

        assertTrue(player.getInventory().getItemInMainHand().getType().isAir());
        assertTrue(activeThrows().isEmpty());
        assertFalse(warnings.isEmpty());
    }

    @Test
    void enabledPluginWithoutRegionOwnershipStillSchedulesReturn() throws ReflectiveOperationException {
        Player player = server.addPlayer();
        ItemStack anchor = anchorItem();
        seedThrow(player.getUniqueId(), anchor, player.getLocation());

        scheduler.when(() -> SchedulerCompat.isOwnedByCurrentRegion(any(Entity.class))).thenReturn(false);
        scheduler.when(() -> SchedulerCompat.runForPlayer(any(), any(), any(), any())).thenAnswer(invocation -> null);

        listener.cleanup();

        scheduler.verify(() -> SchedulerCompat.runForPlayer(any(), any(), any(), any()));

        assertEquals(anchor, activeThrows().get(player.getUniqueId()));
    }

    @Test
    void ordinaryDeathDropsTheInFlightAnchor() throws ReflectiveOperationException {
        Player player = server.addPlayer();
        ItemStack anchor = anchorItem();
        seedThrow(player.getUniqueId(), anchor, player.getLocation());
        PlayerDeathEvent event = deathEvent(player, false, false);

        die(event);

        assertTrue(event.getDrops().contains(anchor));
        assertFalse(player.getInventory().contains(Material.IRON_AXE));
    }

    @Test
    void keepInventoryDeathKeepsTheInFlightAnchor() throws ReflectiveOperationException {
        Player player = server.addPlayer();
        ItemStack anchor = anchorItem();
        seedThrow(player.getUniqueId(), anchor, player.getLocation());
        PlayerDeathEvent event = deathEvent(player, true, false);

        die(event);

        assertTrue(event.getDrops().isEmpty());
        assertTrue(player.getInventory().contains(Material.IRON_AXE));
    }

    @Test
    void cancelledDeathReturnsTheInFlightAnchor() throws ReflectiveOperationException {
        Player player = server.addPlayer();
        ItemStack anchor = anchorItem();
        seedThrow(player.getUniqueId(), anchor, player.getLocation());
        PlayerDeathEvent event = deathEvent(player, false, true);

        die(event);

        assertFalse(event.getDrops().contains(anchor));
        assertTrue(player.getInventory().contains(Material.IRON_AXE));
    }

    @Test
    void keepInventoryWithoutRoomLeavesTheAnchorInTheDrops() throws ReflectiveOperationException {
        Player player = server.addPlayer();
        fillInventory(player);
        ItemStack anchor = anchorItem();
        seedThrow(player.getUniqueId(), anchor, player.getLocation());
        PlayerDeathEvent event = deathEvent(player, true, false);

        die(event);

        assertEquals(1, event.getDrops().size());
        assertEquals(Material.IRON_AXE, event.getDrops().get(0).getType());
    }

    @Test
    void anchorRemovedFromTheDropsByAnotherPluginIsNotRestored() throws ReflectiveOperationException {
        Player player = server.addPlayer();
        ItemStack anchor = anchorItem();
        seedThrow(player.getUniqueId(), anchor, player.getLocation());
        PlayerDeathEvent event = deathEvent(player, true, false);

        listener.onPlayerDeath(event);
        event.getDrops().clear();
        listener.onPlayerDeathResult(event);

        assertFalse(player.getInventory().contains(Material.IRON_AXE));
    }

    @Test
    void retiredSnareTimerRemovesTheCoralDisplay() {
        ItemIdentificationService identification = mock(ItemIdentificationService.class);
        ItemAvailabilityService availability = mock(ItemAvailabilityService.class);
        when(identification.matches(any(), any())).thenReturn(true);
        when(availability.isEnabled(any())).thenReturn(true);
        AnchorListener snareListener = new AnchorListener(plugin, identification, availability,
                mock(CooldownManager.class), mock(PluginLang.class));
        Player attacker = server.addPlayer();
        Player target = server.addPlayer();
        AtomicReference<Runnable> retired = new AtomicReference<>();
        scheduler.when(() -> SchedulerCompat.runTimerForEntity(any(), any(), any(), any(), anyLong(), anyLong()))
                .thenAnswer(call -> {
                    retired.set(call.getArgument(3));
                    return (ScheduledTaskCompat) () -> { };
                });
        EntityDamageByEntityEvent event = mock(EntityDamageByEntityEvent.class);
        when(event.getDamager()).thenReturn(attacker);
        when(event.getEntity()).thenReturn(target);

        snareListener.onEntityDamage(event);
        ItemDisplay coral = target.getWorld().getEntitiesByClass(ItemDisplay.class).iterator().next();
        retired.get().run();

        assertFalse(coral.isValid());
    }

    private void die(PlayerDeathEvent event) {
        listener.onPlayerDeath(event);
        listener.onPlayerDeathResult(event);
    }

    private static PlayerDeathEvent deathEvent(Player player, boolean keepInventory, boolean cancelled) {
        PlayerDeathEvent event = mock(PlayerDeathEvent.class);
        List<ItemStack> drops = new ArrayList<>();
        when(event.getEntity()).thenReturn(player);
        when(event.getDrops()).thenReturn(drops);
        when(event.getKeepInventory()).thenReturn(keepInventory);
        when(event.isCancelled()).thenReturn(cancelled);
        return event;
    }

    private static ItemStack anchorItem() {
        return new ItemStack(Material.IRON_AXE);
    }

    private static void fillInventory(Player player) {
        // MockBukkit's addItem also uses armor and extra slots, so every slot must be occupied.
        for (int slot = 0; slot < player.getInventory().getContents().length; slot++) {
            player.getInventory().setItem(slot, new ItemStack(Material.STONE, 64));
        }
    }

    private List<ItemStack> droppedItems() {
        List<ItemStack> stacks = new ArrayList<>();
        for (Item item : world.getEntitiesByClass(Item.class)) {
            stacks.add(item.getItemStack());
        }
        return stacks;
    }

    private List<LogRecord> captureWarnings() {
        List<LogRecord> warnings = new ArrayList<>();
        plugin.getLogger().addHandler(new Handler() {
            @Override
            public void publish(LogRecord record) {
                if (record.getLevel().intValue() >= Level.WARNING.intValue()) {
                    warnings.add(record);
                }
            }

            @Override
            public void flush() {
            }

            @Override
            public void close() {
            }
        });
        return warnings;
    }

    private void seedThrow(UUID playerId, ItemStack anchor, Location origin) throws ReflectiveOperationException {
        activeThrows().put(playerId, anchor);
        this.<Location>mapField("throwOrigins").put(playerId, origin.clone());
    }

    private Map<UUID, ItemStack> activeThrows() throws ReflectiveOperationException {
        return mapField("activeThrows");
    }

    @SuppressWarnings("unchecked")
    private <V> Map<UUID, V> mapField(String name) throws ReflectiveOperationException {
        Field field = AnchorListener.class.getDeclaredField(name);
        field.setAccessible(true);
        return (Map<UUID, V>) field.get(listener);
    }
}
