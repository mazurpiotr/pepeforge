package pepin.pepeforge.util.aura;

import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitScheduler;
import org.bukkit.scheduler.BukkitTask;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;
import pepin.pepeforge.util.scheduler.ScheduledTaskCompat;
import pepin.pepeforge.util.scheduler.SchedulerCompat;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AuraManagerTest {

    @Test
    void selectiveRemovalStopsOnlyTheRequestedAuraExactlyOnce() {
        JavaPlugin plugin = mock(JavaPlugin.class);
        Player player = mock(Player.class);
        when(player.getUniqueId()).thenReturn(UUID.randomUUID());
        ScheduledTaskCompat global = mock(ScheduledTaskCompat.class);
        ScheduledTaskCompat firstTask = mock(ScheduledTaskCompat.class);
        ScheduledTaskCompat otherTask = mock(ScheduledTaskCompat.class);
        TestTimedAuraEffect first = new TestTimedAuraEffect(new AtomicInteger());
        OtherTimedAuraEffect other = new OtherTimedAuraEffect();
        try (MockedStatic<SchedulerCompat> scheduler = mockStatic(SchedulerCompat.class)) {
            scheduler.when(() -> SchedulerCompat.runTimer(any(), any(), anyLong(), anyLong())).thenReturn(global);
            scheduler.when(() -> SchedulerCompat.runTimerForEntity(any(), any(), any(), any(), anyLong(), anyLong()))
                    .thenReturn(firstTask, otherTask);
            AuraManager manager = new AuraManager(plugin);
            manager.startTask();
            manager.addOrExtendActiveAura(player, first, 20);
            manager.addOrExtendActiveAura(player, other, 20);
            manager.removeActiveAura(player, TestTimedAuraEffect.class);
            manager.removeActiveAura(player.getUniqueId(), TestTimedAuraEffect.class);
            verify(firstTask).cancel();
            verify(otherTask, never()).cancel();
            assertEquals(1, first.stops.get());
            assertEquals(0, other.stops.get());
            manager.stop();
            assertEquals(1, first.stops.get());
            assertEquals(1, other.stops.get());
        }
    }

    @Test
    void retirementStopsTheEffectAndReleasesItsTaskOnce() {
        JavaPlugin plugin = mock(JavaPlugin.class);
        Player player = mock(Player.class);
        when(player.getUniqueId()).thenReturn(UUID.randomUUID());
        ScheduledTaskCompat global = mock(ScheduledTaskCompat.class);
        ScheduledTaskCompat active = mock(ScheduledTaskCompat.class);
        TestTimedAuraEffect effect = new TestTimedAuraEffect(new AtomicInteger());
        List<Runnable> retired = new java.util.ArrayList<>();
        try (MockedStatic<SchedulerCompat> scheduler = mockStatic(SchedulerCompat.class)) {
            scheduler.when(() -> SchedulerCompat.runTimer(any(), any(), anyLong(), anyLong())).thenReturn(global);
            scheduler.when(() -> SchedulerCompat.runTimerForEntity(any(), any(), any(), any(), anyLong(), anyLong()))
                    .thenAnswer(call -> {
                        retired.add(call.getArgument(3));
                        return active;
                    });
            AuraManager manager = new AuraManager(plugin);
            manager.startTask();
            manager.addOrExtendActiveAura(player, effect, 20);
            retired.getFirst().run();
            retired.getFirst().run();
            manager.stop();
            verify(active).cancel();
            assertEquals(1, effect.stops.get());
        }
    }

    @Test
    void stopCancelsGlobalAndActiveAuraTasks() {
        JavaPlugin plugin = mock(JavaPlugin.class);
        Player player = mock(Player.class);
        when(player.getUniqueId()).thenReturn(UUID.randomUUID());

        BukkitScheduler scheduler = mock(BukkitScheduler.class);
        BukkitTask globalTask = mock(BukkitTask.class);
        BukkitTask auraTask = mock(BukkitTask.class);

        try (MockedStatic<Bukkit> bukkit = mockStatic(Bukkit.class)) {
            bukkit.when(Bukkit::getScheduler).thenReturn(scheduler);
            when(scheduler.runTaskTimer(any(), any(Runnable.class), anyLong(), anyLong()))
                    .thenReturn(globalTask, auraTask);

            AuraManager manager = new AuraManager(plugin);
            manager.startTask();
            AtomicInteger auraTicks = new AtomicInteger();
            manager.addOrExtendActiveAura(player, new TestTimedAuraEffect(auraTicks), 20);

            ArgumentCaptor<Runnable> callbacks = ArgumentCaptor.forClass(Runnable.class);
            verify(scheduler, times(2)).runTaskTimer(any(), callbacks.capture(), anyLong(), anyLong());

            manager.stop();
            callbacks.getAllValues().get(1).run();

            verify(globalTask).cancel();
            verify(auraTask).cancel();
            assertEquals(0, auraTicks.get());
        }
    }

    @Test
    void clearPlayerCancelsOnlyThatPlayersActiveAuraTask() {
        JavaPlugin plugin = mock(JavaPlugin.class);
        Player player = mock(Player.class);
        when(player.getUniqueId()).thenReturn(UUID.randomUUID());

        BukkitScheduler scheduler = mock(BukkitScheduler.class);
        BukkitTask globalTask = mock(BukkitTask.class);
        BukkitTask auraTask = mock(BukkitTask.class);

        try (MockedStatic<Bukkit> bukkit = mockStatic(Bukkit.class)) {
            bukkit.when(Bukkit::getScheduler).thenReturn(scheduler);
            when(scheduler.runTaskTimer(any(), any(Runnable.class), anyLong(), anyLong()))
                    .thenReturn(globalTask, auraTask);

            AuraManager manager = new AuraManager(plugin);
            manager.startTask();
            manager.addOrExtendActiveAura(player, new TestTimedAuraEffect(new AtomicInteger()), 20);

            manager.clearPlayer(player);

            verify(auraTask).cancel();
            verify(globalTask, never()).cancel();
        }
    }

    @Test
    void queuedPassiveAuraCallbackFromBeforeStopDoesNotRunAfterRestart() {
        JavaPlugin plugin = mock(JavaPlugin.class);
        Server server = mock(Server.class);
        Player player = mock(Player.class);
        when(plugin.getServer()).thenReturn(server);
        doReturn(List.of(player)).when(server).getOnlinePlayers();
        when(player.isOnline()).thenReturn(true);

        ScheduledTaskCompat firstGlobalTask = mock(ScheduledTaskCompat.class);
        ScheduledTaskCompat restartedGlobalTask = mock(ScheduledTaskCompat.class);
        java.util.List<Runnable> timers = new java.util.ArrayList<>();
        java.util.List<Runnable> playerTasks = new java.util.ArrayList<>();

        try (MockedStatic<SchedulerCompat> compat = mockStatic(SchedulerCompat.class)) {
            compat.when(() -> SchedulerCompat.runTimer(any(), any(Runnable.class), anyLong(), anyLong()))
                    .thenAnswer(call -> {
                        timers.add(call.getArgument(1));
                        return timers.size() == 1 ? firstGlobalTask : restartedGlobalTask;
                    });
            // Queue each player's callback, as Folia's entity scheduler does.
            compat.when(() -> SchedulerCompat.forEachOnlinePlayer(any(), any()))
                    .thenAnswer(call -> {
                        java.util.function.Consumer<Player> action = call.getArgument(1);
                        playerTasks.add(() -> action.accept(player));
                        return null;
                    });

            AuraManager manager = new AuraManager(plugin);
            AtomicInteger ticks = new AtomicInteger();
            manager.registerPassiveAura(new CountingAura(ticks));
            manager.startTask();

            timers.get(0).run();
            assertEquals(1, playerTasks.size());

            manager.stop();
            manager.registerPassiveAura(new CountingAura(ticks));
            manager.startTask();

            playerTasks.get(0).run();

            assertEquals(0, ticks.get());
            verify(firstGlobalTask).cancel();
            verify(restartedGlobalTask, times(0)).cancel();
        }
    }

    private static final class TestTimedAuraEffect implements TimedAuraEffect {

        private final AtomicInteger ticks;
        private final AtomicInteger stops = new AtomicInteger();
        private long expiresAtMillis = System.currentTimeMillis() + 10_000L;

        private TestTimedAuraEffect(AtomicInteger ticks) {
            this.ticks = ticks;
        }

        @Override
        public void tick(Player player) {
            ticks.incrementAndGet();
        }

        @Override
        public int getTickInterval() {
            return 2;
        }

        @Override
        public boolean isExpired() {
            return System.currentTimeMillis() >= expiresAtMillis;
        }

        @Override
        public void extendDuration(int ticks) {
            expiresAtMillis = Math.max(expiresAtMillis, System.currentTimeMillis() + ticks * 50L);
        }

        @Override
        public void stop() {
            stops.incrementAndGet();
        }
    }

    private static final class OtherTimedAuraEffect implements TimedAuraEffect {
        private final AtomicInteger stops = new AtomicInteger();

        @Override
        public void tick(Player player) {
        }

        @Override
        public int getTickInterval() {
            return 1;
        }

        @Override
        public boolean isExpired() {
            return false;
        }

        @Override
        public void extendDuration(int ticks) {
        }

        @Override
        public void stop() {
            stops.incrementAndGet();
        }
    }

    private static final class CountingAura implements AuraEffect {

        private final AtomicInteger ticks;

        private CountingAura(AtomicInteger ticks) {
            this.ticks = ticks;
        }

        @Override
        public void tick(Player player) {
            ticks.incrementAndGet();
        }

        @Override
        public int getTickInterval() {
            return 2;
        }
    }
}
