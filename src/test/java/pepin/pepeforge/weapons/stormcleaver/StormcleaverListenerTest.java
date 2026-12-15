package pepin.pepeforge.weapons.stormcleaver;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import org.bukkit.NamespacedKey;
import org.bukkit.damage.DamageSource;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Zombie;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent.DamageCause;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.plugin.java.JavaPlugin;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.world.WorldMock;
import pepin.pepeforge.config.setting.ConfigSpec;
import pepin.pepeforge.item.service.ItemAvailabilityService;
import pepin.pepeforge.item.service.ItemIdentificationService;
import pepin.pepeforge.lang.PluginLang;
import pepin.pepeforge.util.charge.ChargeManager;
import pepin.pepeforge.util.scheduler.ScheduledTaskCompat;
import pepin.pepeforge.util.scheduler.SchedulerCompat;
import java.util.ArrayList;
import java.util.List;
import org.bukkit.Server;

class StormcleaverListenerTest {
    private static JavaPlugin plugin;
    private Player player;
    private StormcleaverListener listener;
    private ChargeManager charges;

    @BeforeAll
    static void startServer() {
        MockBukkit.mock();
        plugin = MockBukkit.createMockPlugin();
    }

    @AfterAll
    static void stopServer() {
        MockBukkit.unmock();
    }

    @BeforeEach
    void setUp() {
        player = MockBukkit.getMock().addPlayer();
        ItemIdentificationService identification = mock(ItemIdentificationService.class);
        ItemAvailabilityService availability = mock(ItemAvailabilityService.class);
        when(identification.matches(any(), eq(StormcleaverDefinition.ITEM_ID))).thenReturn(true);
        when(availability.isEnabled(StormcleaverDefinition.ITEM_ID)).thenReturn(true);
        PluginLang lang = mock(PluginLang.class);
        when(lang.text(anyString())).thenReturn("{bar}");
        listener = new StormcleaverListener(plugin, identification, availability, lang);
        charges = new ChargeManager(new NamespacedKey(plugin, StormcleaverDefinition.CHARGES_KEY_STRING));
    }

    @Test
    void armorStandHitsDoNotGrantCharges() {
        listener.onDamage(hit(mock(ArmorStand.class)));
        assertEquals(0, charges.getCharges(player));
    }

    @Test
    void mobHitsGrantCharges() {
        listener.onDamage(hit(mock(Zombie.class)));
        assertEquals(1, charges.getCharges(player));
        listener.stop();
    }

    @Test
    void statusTasksQueuedBeforeStopDoNotTouchThePlayer() {
        JavaPlugin owner = mock(JavaPlugin.class);
        when(owner.getName()).thenReturn("PepeForge");
        when(owner.namespace()).thenReturn("pepeforge");
        Server server = mock(Server.class);
        when(owner.getServer()).thenReturn(server);
        Player online = mock(Player.class);
        when(server.getOnlinePlayers()).thenAnswer(call -> List.of(online));
        StormcleaverListener stopped = new StormcleaverListener(owner, mock(ItemIdentificationService.class),
                mock(ItemAvailabilityService.class), mock(PluginLang.class));

        List<Runnable> playerTasks = new ArrayList<>();
        List<Runnable> timers = new ArrayList<>();
        try (var scheduler = mockStatic(SchedulerCompat.class)) {
            scheduler.when(() -> SchedulerCompat.forEachOnlinePlayer(eq(owner), any()))
                    .thenAnswer(call -> {
                        java.util.function.Consumer<Player> action = call.getArgument(1);
                        playerTasks.add(() -> action.accept(online));
                        return null;
                    });
            scheduler.when(() -> SchedulerCompat.runTimer(eq(owner), any(Runnable.class), anyLong(), anyLong()))
                    .thenAnswer(call -> {
                        timers.add(call.getArgument(1));
                        return mock(ScheduledTaskCompat.class);
                    });

            stopped.startStatusTask();
            timers.get(0).run();
            playerTasks.remove(0).run();
            verify(online).isOnline();

            timers.get(0).run();
            stopped.stop();
            clearInvocations(online);
            playerTasks.remove(0).run();
            verifyNoInteractions(online);
        }
    }

    @Test
    void chargesDecayAfterMovingToAWorldWithAYoungerClock() {
        WorldMock previous = (WorldMock) player.getWorld();
        previous.setGameTime(10_000L);
        listener.onDamage(hit(mock(Zombie.class)));
        assertEquals(1, charges.getCharges(player));

        WorldMock younger = MockBukkit.getMock().addSimpleWorld("younger_" + player.getUniqueId());
        younger.setGameTime(100L);
        player.teleport(younger.getSpawnLocation());
        listener.onWorldChange(new PlayerChangedWorldEvent(player, previous));

        List<Runnable> timers = new ArrayList<>();
        try (var scheduler = mockStatic(SchedulerCompat.class)) {
            scheduler.when(() -> SchedulerCompat.forEachOnlinePlayer(eq(plugin), any()))
                    .thenAnswer(call -> {
                        call.<java.util.function.Consumer<Player>>getArgument(1).accept(player);
                        return null;
                    });
            scheduler.when(() -> SchedulerCompat.runTimer(eq(plugin), any(Runnable.class), anyLong(), anyLong()))
                    .thenAnswer(call -> {
                        timers.add(call.getArgument(1));
                        return mock(ScheduledTaskCompat.class);
                    });
            listener.startStatusTask();

            timers.get(0).run();
            assertEquals(1, charges.getCharges(player));
            younger.setGameTime(100L + (long) ConfigSpec.Stormcleaver.CHARGE_DECAY_INTERVAL.defaultValue());
            timers.get(0).run();
            assertEquals(0, charges.getCharges(player));
        } finally {
            listener.stop();
        }
    }

    private EntityDamageByEntityEvent hit(Entity target) {
        return new EntityDamageByEntityEvent(player, target, DamageCause.ENTITY_ATTACK,
                mock(DamageSource.class), 4.0D);
    }
}
