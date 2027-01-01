package com.gempukku.swccgo.ai.seats;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.lang.ref.WeakReference;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BooleanSupplier;

/**
 * The threads on which bots play in games with more than two seats. One task is one answer of one bot, so games take
 * turns on them and a table full of bots can't hold up another table. They run at a lower priority than the threads
 * that serve people. Size: {@code -Dgemp.botThreads=N}, by default one less than the number of cores, at most 2.
 */
public final class BotThreads {
    private static final Logger LOG = LogManager.getLogger(BotThreads.class);
    private static final int THREADS = Math.max(1, Integer.getInteger("gemp.botThreads",
            Math.min(2, Runtime.getRuntime().availableProcessors() - 1)));
    private static final ExecutorService POOL = create();

    private BotThreads() {
    }

    private static ExecutorService create() {
        AtomicInteger number = new AtomicInteger();
        ThreadPoolExecutor pool = new ThreadPoolExecutor(THREADS, THREADS, 60, TimeUnit.SECONDS, new LinkedBlockingQueue<>(),
                task -> {
                    Thread thread = new Thread(task, "gemp-bots-" + number.incrementAndGet());
                    thread.setDaemon(true);
                    thread.setPriority(Thread.NORM_PRIORITY - 2);
                    return thread;
                });
        pool.allowCoreThreadTimeOut(true);
        LOG.info("Bot threads: " + THREADS);
        return pool;
    }

    public static void execute(Runnable task) {
        POOL.execute(task);
    }

    /** Runs the task on these threads after a second. */
    public static void executeLater(Runnable task) {
        CompletableFuture.delayedExecutor(1, TimeUnit.SECONDS, POOL).execute(task);
    }

    /** Whether the game that plays without people is over; weak, so a game that was dropped does not stay in memory. */
    private static WeakReference<BooleanSupplier> _alone = new WeakReference<>(null);

    /**
     * A game with nobody but bots left never waits for anyone and would keep a thread busy, so only one is played at a
     * time. Asks for that place, and keeps it until the game is over.
     * @param isOver the game's own object (the same one every time) that tells when it is over
     */
    public static synchronized boolean mayPlayAlone(BooleanSupplier isOver) {
        BooleanSupplier other = _alone.get();
        if (other != null && other != isOver && !other.getAsBoolean())
            return false;
        if (other != isOver)
            _alone = new WeakReference<>(isOver);
        return true;
    }
}
