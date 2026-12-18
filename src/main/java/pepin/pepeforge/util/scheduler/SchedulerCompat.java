package pepin.pepeforge.util.scheduler;

import io.papermc.paper.threadedregions.scheduler.EntityScheduler;
import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.plugin.Plugin;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

public final class SchedulerCompat {

    private static final boolean REGIONIZED;
    private static java.lang.reflect.Method teleportAsyncMethod;
    private static final Method serverStoppingMethod;
    private static final Method asyncSchedulerGetter;
    private static final Method asyncRunDelayedMethod;
    private static final Method asyncTaskCancelMethod;

    static {
        boolean regionized;
        try {
            Class.forName("io.papermc.paper.threadedregions.RegionizedServer");
            regionized = true;
        } catch (ClassNotFoundException ignored) {
            regionized = false;
        }
        REGIONIZED = regionized;

        try {
            teleportAsyncMethod = Entity.class.getMethod("teleportAsync", Location.class);
        } catch (NoSuchMethodException ignored) {
            teleportAsyncMethod = null;
        }

        Method stoppingMethod;
        try {
            stoppingMethod = Bukkit.class.getMethod("isStopping");
        } catch (NoSuchMethodException ignored) {
            stoppingMethod = null;
        }
        serverStoppingMethod = stoppingMethod;

        Method asyncGetter = null;
        Method asyncRunDelayed = null;
        Method asyncTaskCancel = null;
        try {
            asyncGetter = Bukkit.class.getMethod("getAsyncScheduler");
            asyncRunDelayed = asyncGetter.getReturnType().getMethod(
                    "runDelayed", Plugin.class, Consumer.class, long.class, TimeUnit.class);
            asyncTaskCancel = asyncRunDelayed.getReturnType().getMethod("cancel");
        } catch (NoSuchMethodException ignored) {
            // Older Bukkit implementations do not provide the Folia async scheduler API.
        }
        asyncSchedulerGetter = asyncGetter;
        asyncRunDelayedMethod = asyncRunDelayed;
        asyncTaskCancelMethod = asyncTaskCancel;
    }

    private SchedulerCompat() {
    }

    public static boolean isRegionized() {
        return REGIONIZED;
    }

    public static boolean isServerStopping() {
        if (serverStoppingMethod == null) {
            return false;
        }
        try {
            return (boolean) serverStoppingMethod.invoke(null);
        } catch (IllegalAccessException | InvocationTargetException exception) {
            throw new IllegalStateException("Failed to determine whether the server is stopping", exception);
        }
    }

    public static boolean isOwnedByCurrentRegion(Entity entity) {
        return !REGIONIZED || Bukkit.isOwnedByCurrentRegion(entity);
    }

    public static boolean isOwnedByCurrentRegion(Location location, int squareRadiusChunks) {
        return !REGIONIZED || Bukkit.isOwnedByCurrentRegion(location, squareRadiusChunks);
    }

    public static boolean isOwnedByCurrentRegion(org.bukkit.World world,
            int minChunkX, int minChunkZ, int maxChunkX, int maxChunkZ) {
        return !REGIONIZED || Bukkit.isOwnedByCurrentRegion(world, minChunkX, minChunkZ, maxChunkX, maxChunkZ);
    }

    /**
     * Teleports the entity, asynchronously where the server supports it. Folia rejects synchronous teleports, so
     * a failed asynchronous teleport is reported rather than retried synchronously.
     */
    public static void teleport(Entity entity, Location location) {
        if (teleportAsyncMethod != null) {
            invokeTeleportAsync(entity, location);
            return;
        }
        entity.teleport(location);
    }

    /**
     * Teleports the entity and runs {@code afterTeleport} once it is at the destination, on the thread that
     * owns it there. A teleport resets the entity's velocity, and on Paper and Folia it completes later, so
     * motion must be applied in {@code afterTeleport}. Nothing runs when the teleport fails.
     */
    public static void teleport(Entity entity, Location location, Runnable afterTeleport) {
        if (teleportAsyncMethod != null) {
            Object result = invokeTeleportAsync(entity, location);
            if (result instanceof CompletableFuture<?> future) {
                future.thenAccept(teleported -> {
                    if (Boolean.TRUE.equals(teleported)) {
                        afterTeleport.run();
                    }
                });
                return;
            }
        }
        if (entity.teleport(location)) {
            afterTeleport.run();
        }
    }

    private static Object invokeTeleportAsync(Entity entity, Location location) {
        try {
            return teleportAsyncMethod.invoke(entity, location);
        } catch (IllegalAccessException exception) {
            throw new IllegalStateException("teleportAsync is not accessible for " + entity.getType(), exception);
        } catch (InvocationTargetException exception) {
            Throwable cause = exception.getCause();
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            if (cause instanceof Error error) {
                throw error;
            }
            throw new IllegalStateException("teleportAsync failed for " + entity.getType(), cause);
        }
    }

    public static void run(
            JavaPlugin plugin,
            Runnable runnable
    ) {
        if (REGIONIZED) {
            Bukkit.getGlobalRegionScheduler().execute(
                    plugin,
                    runnable
            );
        } else {
            Bukkit.getScheduler().runTask(
                    plugin,
                    runnable
            );
        }
    }

    public static void runLater(
            JavaPlugin plugin,
            Runnable runnable,
            long delayTicks
    ) {
        if (REGIONIZED) {
            long foliaDelay = Math.max(1L, delayTicks);
            Bukkit.getGlobalRegionScheduler().runDelayed(
                    plugin,
                    task -> runnable.run(),
                    foliaDelay
            );
        } else {
            Bukkit.getScheduler().runTaskLater(
                    plugin,
                    runnable,
                    delayTicks
            );
        }
    }

    public static ScheduledTaskCompat runLaterAsync(
            Plugin plugin,
            Runnable runnable,
            long delayTicks
    ) {
        if (!REGIONIZED) {
            var task = Bukkit.getScheduler().runTaskLaterAsynchronously(
                    plugin,
                    runnable,
                    delayTicks
            );
            return task::cancel;
        }

        if (asyncSchedulerGetter == null || asyncRunDelayedMethod == null || asyncTaskCancelMethod == null) {
            throw new IllegalStateException("Folia async scheduler API is unavailable");
        }

        long delayMillis = Math.multiplyExact(Math.max(1L, delayTicks), 50L);
        try {
            Object asyncScheduler = asyncSchedulerGetter.invoke(null);
            Object task = asyncRunDelayedMethod.invoke(
                    asyncScheduler,
                    plugin,
                    (Consumer<Object>) ignored -> runnable.run(),
                    delayMillis,
                    TimeUnit.MILLISECONDS
            );
            return () -> invokeAsyncTaskCancel(task);
        } catch (IllegalAccessException | InvocationTargetException exception) {
            Throwable cause = exception instanceof InvocationTargetException invocationException
                    ? invocationException.getCause()
                    : exception;
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new IllegalStateException("Could not schedule a Folia async task", cause);
        }
    }

    private static void invokeAsyncTaskCancel(Object task) {
        try {
            asyncTaskCancelMethod.invoke(task);
        } catch (IllegalAccessException | InvocationTargetException exception) {
            Throwable cause = exception instanceof InvocationTargetException invocationException
                    ? invocationException.getCause()
                    : exception;
            if (cause instanceof RuntimeException runtimeException) {
                throw runtimeException;
            }
            throw new IllegalStateException("Could not cancel a Folia async task", cause);
        }
    }

    public static ScheduledTaskCompat runTimer(
        JavaPlugin plugin,
        Runnable runnable,
        long delayTicks,
        long periodTicks
    ) {
        if (REGIONIZED) {
            long foliaDelay = Math.max(1L, delayTicks);
            var task = Bukkit.getGlobalRegionScheduler().runAtFixedRate(
                    plugin,
                    scheduledTask -> runnable.run(),
                    foliaDelay,
                    periodTicks
            );

            return task::cancel;
        }

        var task = Bukkit.getScheduler().runTaskTimer(
                plugin,
                runnable,
                delayTicks,
                periodTicks
        );

        return task::cancel;
    }

    public static void runForPlayer(
        Player player,
        JavaPlugin plugin,
        Runnable runnable
    ) {
        runForPlayer(player, plugin, runnable, null);
    }

    public static void runForPlayer(
        Player player,
        JavaPlugin plugin,
        Runnable runnable,
        Runnable retired
    ) {
        if (REGIONIZED) {
            runOn(player.getScheduler(), plugin, runnable, retired);
        } else {
            Bukkit.getScheduler().runTask(
                    plugin,
                    runnable
            );
        }
    }

    /**
     * Runs {@code action} for every online player on the thread that owns that player. Call it only from a
     * {@link #runTimer global timer}. On Folia each player gets its own entity task, as with
     * {@link #runForPlayer}. Elsewhere the global timer already runs on the main thread, so the action runs at
     * once, without scheduling a task per player. An exception for one player is logged and does not skip the
     * remaining players, matching how separate tasks behave.
     */
    public static void forEachOnlinePlayer(JavaPlugin plugin, Consumer<Player> action) {
        forEachOnlinePlayer(plugin, action, REGIONIZED);
    }

    static void forEachOnlinePlayer(JavaPlugin plugin, Consumer<Player> action, boolean regionized) {
        for (Player player : plugin.getServer().getOnlinePlayers()) {
            if (regionized) {
                runOn(player.getScheduler(), plugin, () -> action.accept(player), null);
                continue;
            }
            try {
                action.accept(player);
            } catch (RuntimeException exception) {
                plugin.getLogger().log(java.util.logging.Level.SEVERE,
                        "Periodic task failed for player " + player.getName(), exception);
            }
        }
    }

    public static void runForEntity(
            org.bukkit.entity.Entity entity,
            JavaPlugin plugin,
            Runnable runnable
    ) {
        runForEntity(entity, plugin, runnable, null);
    }

    /**
     * Runs {@code runnable} on the thread that owns the entity. On Folia {@code retired} runs instead when the
     * entity is removed first, including when it is already gone and the task cannot be scheduled.
     */
    public static void runForEntity(
            org.bukkit.entity.Entity entity,
            JavaPlugin plugin,
            Runnable runnable,
            Runnable retired
    ) {
        if (REGIONIZED) {
            runOn(entity.getScheduler(), plugin, runnable, retired);
        } else {
            Bukkit.getScheduler().runTask(
                    plugin,
                    runnable
            );
        }
    }

    public static void runAtLocation(
            Location location,
            JavaPlugin plugin,
            Runnable runnable
    ) {
        if (REGIONIZED) {
            Bukkit.getRegionScheduler().run(
                    plugin,
                    location,
                    task -> runnable.run()
            );
        } else {
            Bukkit.getScheduler().runTask(
                    plugin,
                    runnable
            );
        }
    }

    public static ScheduledTaskCompat runTimerForEntity(
        org.bukkit.entity.Entity entity,
        JavaPlugin plugin,
        Runnable runnable,
        long delayTicks,
        long periodTicks
    ) {
        return runTimerForEntity(entity, plugin, runnable, null, delayTicks, periodTicks);
    }

    public static ScheduledTaskCompat runTimerForEntity(
        org.bukkit.entity.Entity entity,
        JavaPlugin plugin,
        Runnable runnable,
        Runnable retired,
        long delayTicks,
        long periodTicks
    ) {
        if (REGIONIZED) {
            return runAtFixedRateOn(entity.getScheduler(), plugin, runnable, retired,
                    Math.max(1L, delayTicks), periodTicks);
        }

        var task = Bukkit.getScheduler().runTaskTimer(
                plugin,
                runnable,
                delayTicks,
                periodTicks
        );

        return task::cancel;
    }

    public static ScheduledTaskCompat runLaterForPlayer(
            Player player,
            JavaPlugin plugin,
            Runnable runnable,
            long delayTicks
    ) {
        return runLaterForPlayer(player, plugin, runnable, null, delayTicks);
    }

    public static ScheduledTaskCompat runLaterForPlayer(
            Player player,
            JavaPlugin plugin,
            Runnable runnable,
            Runnable retired,
            long delayTicks
    ) {
        if (isRegionized()) {
            return runDelayedOn(player.getScheduler(), plugin, runnable, retired, Math.max(1L, delayTicks));
        }

        var task = Bukkit.getScheduler().runTaskLater(
                plugin,
                runnable,
                delayTicks
        );
        return task::cancel;
    }

    public static ScheduledTaskCompat runLaterForEntity(
            org.bukkit.entity.Entity entity,
            JavaPlugin plugin,
            Runnable runnable,
            long delayTicks
    ) {
        if (isRegionized()) {
            return runDelayedOn(entity.getScheduler(), plugin, runnable, null, Math.max(1L, delayTicks));
        }

        var task = Bukkit.getScheduler().runTaskLater(
                plugin,
                runnable,
                delayTicks
        );
        return task::cancel;
    }

    /*
     * Folia returns null instead of a task when the entity's scheduler has already retired, and then runs neither
     * the task nor its retired callback. These helpers run the callback themselves so cleanup is never lost.
     */

    static ScheduledTaskCompat runOn(EntityScheduler scheduler, Plugin plugin, Runnable runnable,
            Runnable retired) {
        ScheduledTask task = scheduler.run(plugin, scheduledTask -> runnable.run(), retired);
        return handleRefused(task, retired);
    }

    static ScheduledTaskCompat runDelayedOn(EntityScheduler scheduler, Plugin plugin, Runnable runnable,
            Runnable retired, long delayTicks) {
        ScheduledTask task = scheduler.runDelayed(plugin, scheduledTask -> runnable.run(), retired, delayTicks);
        return handleRefused(task, retired);
    }

    static ScheduledTaskCompat runAtFixedRateOn(EntityScheduler scheduler, Plugin plugin, Runnable runnable,
            Runnable retired, long delayTicks, long periodTicks) {
        ScheduledTask task = scheduler.runAtFixedRate(plugin, scheduledTask -> runnable.run(), retired,
                delayTicks, periodTicks);
        return handleRefused(task, retired);
    }

    private static ScheduledTaskCompat handleRefused(ScheduledTask task, Runnable retired) {
        if (task != null) {
            return task::cancel;
        }
        if (retired != null) {
            retired.run();
        }
        return () -> { };
    }
}
