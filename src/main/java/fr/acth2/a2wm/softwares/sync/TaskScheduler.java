
package fr.acth2.a2wm.softwares.sync;

import fr.acth2.a2wm.setup.SyncManager;

import java.util.Set;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;

public class TaskScheduler {

    private final ScheduledThreadPoolExecutor executor;
    private final SyncManager syncManager;

    private final Set<Thread> heavyThreads = ConcurrentHashMap.newKeySet();
    private final AtomicBoolean stopped = new AtomicBoolean(false);

    private final Thread shutdownWatcher;

    public TaskScheduler(int threads, SyncManager syncManager) {
        if (threads < 1) {
            throw new IllegalArgumentException(
                    "Thread count must be at least 1"
            );
        }
        this.syncManager = syncManager;

        executor = new ScheduledThreadPoolExecutor(threads, r -> {
            Thread thread = new Thread(r, "A2WM-Scheduler");
            thread.setDaemon(true);
            return thread;
        });
        executor.setRemoveOnCancelPolicy(true);

        shutdownWatcher = new Thread(() -> {
            try {
                syncManager.awaitShutdown();
                shutdown();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "A2WM-ShutdownWatcher");

        shutdownWatcher.setDaemon(true);
        shutdownWatcher.start();
    }

    public ScheduledFuture<?> schedule(Runnable task, long interval, TimeUnit unit) {
        return executor.scheduleAtFixedRate(task, 0, interval, unit);
    }

    public ScheduledFuture<?> schedule(Runnable task, long initialDelay, long interval, TimeUnit unit) {
        return executor.scheduleAtFixedRate(task, initialDelay, interval, unit);
    }

    public Thread scheduleHeavy(Runnable task) {
        if (stopped.get()) {
            throw new RejectedExecutionException("TaskScheduler is stopped");
        }

        Thread thread = new Thread(() -> {
            try {
                if (!stopped.get()) {
                    task.run();
                }
            } finally {
                heavyThreads.remove(Thread.currentThread());
            }
        }, "A2WM-HeavyTask");

        thread.setDaemon(true);
        heavyThreads.add(thread);

        if (stopped.get()) {
            heavyThreads.remove(thread);
            throw new RejectedExecutionException("TaskScheduler is stopped");
        }

        thread.start();
        return thread;
    }

    public void shutdown() {
        if (!stopped.compareAndSet(false, true)) {
            return;
        }

        executor.shutdownNow();

        heavyThreads.forEach(Thread::interrupt);
        heavyThreads.clear();

        shutdownWatcher.interrupt();
    }

    public boolean isStopped() {
        return stopped.get();
    }
}
