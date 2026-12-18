package pepin.pepeforge.util.scheduler;

import io.papermc.paper.threadedregions.scheduler.EntityScheduler;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.EntityType;
import org.bukkit.plugin.Plugin;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

class SchedulerCompatFoliaTest {

    private final EntityScheduler scheduler = mock(EntityScheduler.class);
    private final Plugin plugin = mock(Plugin.class);
    private final Runnable runnable = mock(Runnable.class);
    private final Runnable retired = mock(Runnable.class);

    @ParameterizedTest
    @EnumSource(Kind.class)
    void refusedTaskRunsTheRetiredCallbackOnce(Kind kind) {
        ScheduledTaskCompat handle = kind.schedule(scheduler, plugin, runnable, retired);

        verify(retired, times(1)).run();
        verifyNoInteractions(runnable);
        handle.cancel();
    }

    @ParameterizedTest
    @EnumSource(Kind.class)
    void refusedTaskWithoutRetiredCallbackIsDroppedQuietly(Kind kind) {
        ScheduledTaskCompat handle = kind.schedule(scheduler, plugin, runnable, null);

        verifyNoInteractions(runnable);
        handle.cancel();
    }

    @ParameterizedTest
    @EnumSource(Kind.class)
    void scheduledTaskLeavesRetirementToFoliaAndCancelsThatTask(Kind kind) {
        ScheduledTask task = mock(ScheduledTask.class);
        kind.accept(scheduler, task);

        ScheduledTaskCompat handle = kind.schedule(scheduler, plugin, runnable, retired);
        handle.cancel();

        verifyNoInteractions(retired);
        verify(task).cancel();
    }

    @Test
    void scheduledTaskRunsTheOriginalCallback() {
        ScheduledTask task = mock(ScheduledTask.class);
        when(scheduler.run(eq(plugin), any(), eq(retired))).thenReturn(task);

        SchedulerCompat.runOn(scheduler, plugin, runnable, retired);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<Consumer<ScheduledTask>> callback = ArgumentCaptor.forClass(Consumer.class);
        verify(scheduler).run(eq(plugin), callback.capture(), eq(retired));
        callback.getValue().accept(task);
        verify(runnable).run();
    }

    @Test
    void failedAsyncTeleportIsReportedWithoutASynchronousRetry() {
        Entity entity = mock(Entity.class);
        Location location = mock(Location.class);
        IllegalStateException failure = new IllegalStateException("teleport rejected");
        when(entity.teleportAsync(location)).thenThrow(failure);

        assertSame(failure, assertThrows(IllegalStateException.class,
                () -> SchedulerCompat.teleport(entity, location)));
        assertSame(failure, assertThrows(IllegalStateException.class,
                () -> SchedulerCompat.teleport(entity, location, runnable)));

        verify(entity, never()).teleport(any(Location.class));
        verifyNoInteractions(runnable);
    }

    @Test
    void asyncTeleportRunsTheCallbackOnlyAfterSuccess() {
        Entity entity = mock(Entity.class);
        when(entity.getType()).thenReturn(EntityType.ITEM_DISPLAY);
        Location location = mock(Location.class);
        CompletableFuture<Boolean> result = new CompletableFuture<>();
        when(entity.teleportAsync(location)).thenReturn(result);

        SchedulerCompat.teleport(entity, location, runnable);
        verifyNoInteractions(runnable);
        result.complete(true);

        verify(runnable).run();
        verify(entity, never()).teleport(any(Location.class));
    }

    private enum Kind {
        RUN,
        DELAYED,
        FIXED_RATE;

        ScheduledTaskCompat schedule(EntityScheduler scheduler, Plugin plugin, Runnable runnable, Runnable retired) {
            return switch (this) {
                case RUN -> SchedulerCompat.runOn(scheduler, plugin, runnable, retired);
                case DELAYED -> SchedulerCompat.runDelayedOn(scheduler, plugin, runnable, retired, 5L);
                case FIXED_RATE -> SchedulerCompat.runAtFixedRateOn(scheduler, plugin, runnable, retired, 5L, 2L);
            };
        }

        void accept(EntityScheduler scheduler, ScheduledTask task) {
            switch (this) {
                case RUN -> when(scheduler.run(any(), any(), any())).thenReturn(task);
                case DELAYED -> when(scheduler.runDelayed(any(), any(), any(), anyLong())).thenReturn(task);
                case FIXED_RATE -> when(scheduler.runAtFixedRate(any(), any(), any(), anyLong(), anyLong()))
                        .thenReturn(task);
            }
        }
    }
}
