package com.earth2me.essentials.scheduler;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Server;
import org.bukkit.entity.Entity;
import org.bukkit.plugin.Plugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Scheduler compatibility layer. Paper 1.21.11 and Folia expose the same region-aware
 * scheduler API, so all tasks are routed through it: async work uses the async scheduler,
 * region-specific work uses the entity/region schedulers and everything else runs on the
 * global region. The legacy BukkitScheduler is never used, which is required for Folia
 * plugins that declare {@code folia-supported: true}.
 */
public final class FoliaScheduler {
    private static final AtomicInteger NEXT_ID = new AtomicInteger(1);
    private static final Map<Integer, ScheduledTask> TASKS = new ConcurrentHashMap<>();

    private FoliaScheduler() {
    }

    private static Server server() {
        return Bukkit.getServer();
    }

    private static int track(final ScheduledTask task) {
        final int id = NEXT_ID.getAndIncrement();
        if (task != null) {
            TASKS.put(id, task);
        }
        return id;
    }

    private static long ticksToMillis(final long ticks) {
        return Math.max(0L, ticks) * 50L;
    }

    // ---------------------------------------------------------------- global region

    public static ScheduledTask global(final Plugin plugin, final Runnable run) {
        return server().getGlobalRegionScheduler().run(plugin, task -> run.run());
    }

    public static ScheduledTask globalDelayed(final Plugin plugin, final Runnable run, final long delayTicks) {
        return server().getGlobalRegionScheduler().runDelayed(plugin, task -> run.run(), Math.max(1L, delayTicks));
    }

    public static ScheduledTask globalTimer(final Plugin plugin, final Runnable run, final long delayTicks, final long periodTicks) {
        return server().getGlobalRegionScheduler().runAtFixedRate(plugin, task -> run.run(), Math.max(1L, delayTicks), Math.max(1L, periodTicks));
    }

    // ---------------------------------------------------------------- async

    public static ScheduledTask async(final Plugin plugin, final Runnable run) {
        return server().getAsyncScheduler().runNow(plugin, task -> run.run());
    }

    public static ScheduledTask asyncDelayed(final Plugin plugin, final Runnable run, final long delayTicks) {
        return server().getAsyncScheduler().runDelayed(plugin, task -> run.run(), ticksToMillis(delayTicks), TimeUnit.MILLISECONDS);
    }

    public static ScheduledTask asyncTimer(final Plugin plugin, final Runnable run, final long delayTicks, final long periodTicks) {
        return server().getAsyncScheduler().runAtFixedRate(plugin, task -> run.run(), ticksToMillis(delayTicks), ticksToMillis(periodTicks), TimeUnit.MILLISECONDS);
    }

    // ---------------------------------------------------------------- entity / region

    public static ScheduledTask entity(final Plugin plugin, final Entity entity, final Runnable run) {
        return entity.getScheduler().run(plugin, task -> run.run(), null);
    }

    public static ScheduledTask entityDelayed(final Plugin plugin, final Entity entity, final Runnable run, final long delayTicks) {
        return entity.getScheduler().runDelayed(plugin, task -> run.run(), null, Math.max(1L, delayTicks));
    }

    public static ScheduledTask region(final Plugin plugin, final Location location, final Runnable run) {
        return server().getRegionScheduler().run(plugin, location, task -> run.run());
    }

    public static ScheduledTask regionDelayed(final Plugin plugin, final Location location, final Runnable run, final long delayTicks) {
        return server().getRegionScheduler().runDelayed(plugin, location, task -> run.run(), Math.max(1L, delayTicks));
    }

    public static int scheduleEntityTask(final Plugin plugin, final Entity entity, final Runnable run) {
        return track(entity(plugin, entity, run));
    }

    public static int scheduleEntityDelayedTask(final Plugin plugin, final Entity entity, final Runnable run, final long delayTicks) {
        return track(entityDelayed(plugin, entity, run, delayTicks));
    }

    // ---------------------------------------------------------------- BukkitTask-compatible wrappers

    public static BukkitTask runTask(final Plugin plugin, final Runnable run) {
        return new CompatTask(plugin, true, global(plugin, run));
    }

    public static BukkitTask runTaskLater(final Plugin plugin, final Runnable run, final long delay) {
        return new CompatTask(plugin, true, globalDelayed(plugin, run, delay));
    }

    public static BukkitTask runTaskTimer(final Plugin plugin, final Runnable run, final long delay, final long period) {
        return new CompatTask(plugin, true, globalTimer(plugin, run, delay, period));
    }

    public static BukkitTask runTaskAsynchronously(final Plugin plugin, final Runnable run) {
        return new CompatTask(plugin, false, async(plugin, run));
    }

    public static BukkitTask runTaskLaterAsynchronously(final Plugin plugin, final Runnable run, final long delay) {
        return new CompatTask(plugin, false, asyncDelayed(plugin, run, delay));
    }

    public static BukkitTask runTaskTimerAsynchronously(final Plugin plugin, final Runnable run, final long delay, final long period) {
        return new CompatTask(plugin, false, asyncTimer(plugin, run, delay, period));
    }

    public static int scheduleSyncDelayedTask(final Plugin plugin, final Runnable run) {
        return track(global(plugin, run));
    }

    public static int scheduleSyncDelayedTask(final Plugin plugin, final Runnable run, final long delay) {
        return track(globalDelayed(plugin, run, delay));
    }

    public static int scheduleSyncRepeatingTask(final Plugin plugin, final Runnable run, final long delay, final long period) {
        return track(globalTimer(plugin, run, delay, period));
    }

    public static void cancelTask(final int id) {
        final ScheduledTask task = TASKS.remove(id);
        if (task != null) {
            task.cancel();
        }
    }

    public static void cancel(final ScheduledTask task) {
        if (task != null) {
            task.cancel();
        }
    }

    private static final class CompatTask implements BukkitTask {
        private final Plugin owner;
        private final boolean sync;
        private final int id;
        private final ScheduledTask handle;

        private CompatTask(final Plugin owner, final boolean sync, final ScheduledTask handle) {
            this.owner = owner;
            this.sync = sync;
            this.handle = handle;
            this.id = track(handle);
        }

        @Override
        public int getTaskId() {
            return id;
        }

        @Override
        public Plugin getOwner() {
            return owner;
        }

        @Override
        public boolean isSync() {
            return sync;
        }

        @Override
        public void cancel() {
            TASKS.remove(id);
            handle.cancel();
        }

        @Override
        public boolean isCancelled() {
            return handle.isCancelled();
        }
    }
}
