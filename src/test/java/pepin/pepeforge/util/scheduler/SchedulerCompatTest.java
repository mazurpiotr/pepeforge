package pepin.pepeforge.util.scheduler;

import org.bukkit.Bukkit;
import org.junit.jupiter.api.Test;
import org.bukkit.Server;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import io.papermc.paper.threadedregions.scheduler.EntityScheduler;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitScheduler;
import org.bukkit.scheduler.BukkitTask;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.logging.Logger;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.eq;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

class SchedulerCompatTest {

    @ParameterizedTest
    @EnumSource(TimerType.class)
    void nonFoliaTimersPreserveCallbacksAndTimingAndCancelTheirOwnTask(TimerType type) {
        JavaPlugin plugin = mock(JavaPlugin.class);
        Entity entity = mock(Entity.class);
        Runnable firstCallback = mock(Runnable.class);
        Runnable secondCallback = mock(Runnable.class);
        Runnable retired = mock(Runnable.class);
        BukkitScheduler scheduler = mock(BukkitScheduler.class);
        BukkitTask firstTask = mock(BukkitTask.class);
        BukkitTask secondTask = mock(BukkitTask.class);

        try (MockedStatic<Bukkit> bukkit = mockStatic(Bukkit.class)) {
            bukkit.when(Bukkit::getScheduler).thenReturn(scheduler);
            when(scheduler.runTaskTimer(plugin, firstCallback, 0L, 7L)).thenReturn(firstTask);
            when(scheduler.runTaskTimer(plugin, secondCallback, 3L, 11L)).thenReturn(secondTask);

            ScheduledTaskCompat first = type.schedule(entity, plugin, firstCallback, retired, 0L, 7L);
            ScheduledTaskCompat second = type.schedule(entity, plugin, secondCallback, retired, 3L, 11L);

            assertNotNull(first);
            assertNotNull(second);
            verifyNoInteractions(firstCallback, secondCallback, retired, entity, firstTask, secondTask);
            ArgumentCaptor<Runnable> callback = ArgumentCaptor.forClass(Runnable.class);
            verify(scheduler).runTaskTimer(eq(plugin), callback.capture(), eq(0L), eq(7L));
            assertSame(firstCallback, callback.getValue());
            callback.getValue().run();
            verify(firstCallback).run();
            verify(scheduler).runTaskTimer(eq(plugin), callback.capture(), eq(3L), eq(11L));
            assertSame(secondCallback, callback.getValue());
            callback.getValue().run();
            verify(secondCallback).run();
            verifyNoMoreInteractions(scheduler);

            first.cancel();
            verify(firstTask).cancel();
            verify(secondTask, never()).cancel();
            second.cancel();
            verify(secondTask).cancel();
            verifyNoMoreInteractions(firstTask, secondTask);
            verifyNoInteractions(retired, entity);
        }
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void nonFoliaPlayerOverloadsDelegateTheOriginalCallbackWithoutRetirement(boolean withRetired) {
        JavaPlugin plugin = mock(JavaPlugin.class);
        Player player = mock(Player.class);
        Runnable runnable = mock(Runnable.class);
        Runnable retired = mock(Runnable.class);
        BukkitScheduler scheduler = mock(BukkitScheduler.class);

        try (MockedStatic<Bukkit> bukkit = mockStatic(Bukkit.class)) {
            bukkit.when(Bukkit::getScheduler).thenReturn(scheduler);

            if (withRetired) {
                SchedulerCompat.runForPlayer(player, plugin, runnable, retired);
            } else {
                SchedulerCompat.runForPlayer(player, plugin, runnable);
            }

            verifyNoInteractions(runnable, retired, player);
            ArgumentCaptor<Runnable> callback = ArgumentCaptor.forClass(Runnable.class);
            verify(scheduler).runTask(eq(plugin), callback.capture());
            assertSame(runnable, callback.getValue());
            callback.getValue().run();
            verify(runnable).run();
            verifyNoMoreInteractions(scheduler);
            verifyNoInteractions(retired, player);
        }
    }

    private enum TimerType {
        GLOBAL,
        ENTITY,
        ENTITY_WITH_RETIRED;

        ScheduledTaskCompat schedule(Entity entity, JavaPlugin plugin, Runnable runnable, Runnable retired,
                                     long delay, long period) {
            return switch (this) {
                case GLOBAL -> SchedulerCompat.runTimer(plugin, runnable, delay, period);
                case ENTITY -> SchedulerCompat.runTimerForEntity(entity, plugin, runnable, delay, period);
                case ENTITY_WITH_RETIRED -> SchedulerCompat.runTimerForEntity(
                        entity, plugin, runnable, retired, delay, period);
            };
        }
    }

    @Test
    void forEachOnlinePlayerRunsAtOnceOutsideFoliaAndIsolatesFailures() {
        JavaPlugin plugin = mock(JavaPlugin.class);
        Server server = mock(Server.class);
        when(plugin.getServer()).thenReturn(server);
        when(plugin.getLogger()).thenReturn(Logger.getLogger("SchedulerCompatTest"));
        Player failing = mock(Player.class);
        Player healthy = mock(Player.class);
        doReturn(List.of(failing, healthy)).when(server).getOnlinePlayers();
        List<Player> visited = new ArrayList<>();
        BukkitScheduler scheduler = mock(BukkitScheduler.class);

        try (MockedStatic<Bukkit> bukkit = mockStatic(Bukkit.class)) {
            bukkit.when(Bukkit::getScheduler).thenReturn(scheduler);
            SchedulerCompat.forEachOnlinePlayer(plugin, player -> {
                visited.add(player);
                if (player == failing) {
                    throw new IllegalStateException("test failure");
                }
            }, false);
        }

        assertEquals(List.of(failing, healthy), visited);
        verifyNoInteractions(scheduler);
    }

    @Test
    void forEachOnlinePlayerQueuesOneEntityTaskPerPlayerOnFolia() {
        JavaPlugin plugin = mock(JavaPlugin.class);
        Server server = mock(Server.class);
        when(plugin.getServer()).thenReturn(server);
        Player player = mock(Player.class);
        EntityScheduler entityScheduler =
                mock(EntityScheduler.class);
        when(player.getScheduler()).thenReturn(entityScheduler);
        when(entityScheduler.run(eq(plugin), any(), isNull()))
                .thenReturn(mock(ScheduledTask.class));
        doReturn(List.of(player)).when(server).getOnlinePlayers();
        List<Player> visited = new ArrayList<>();

        SchedulerCompat.forEachOnlinePlayer(plugin, visited::add, true);

        assertTrue(visited.isEmpty(), "The action waits for the entity task");
        @SuppressWarnings("unchecked")
        ArgumentCaptor<Consumer<ScheduledTask>> task =
                ArgumentCaptor.forClass(Consumer.class);
        verify(entityScheduler).run(eq(plugin), task.capture(), isNull());
        task.getValue().accept(mock(ScheduledTask.class));
        assertEquals(List.of(player), visited);
    }
}
