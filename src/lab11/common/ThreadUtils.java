package lab11.common;

import java.util.List;

/**
 * Small, reusable helpers for managing thread lifecycles across all lab tasks.
 *
 * <p><b>Why this class exists:</b> every task needs to start a group of threads and then
 * wait for all of them to finish before reading shared results. Putting that logic in one
 * place avoids copy-pasted {@code join()} loops (DRY) and makes sure interruption is handled
 * the same, correct way everywhere.</p>
 *
 * <p>This is a utility class: it has no state and cannot be instantiated.</p>
 */
public final class ThreadUtils {

    private ThreadUtils() {
        // Utility class - prevent instantiation.
    }

    /**
     * Starts every thread in the list.
     *
     * @param threads threads that have been created but not yet started; must not be null
     */
    public static void startAll(List<Thread> threads) {
        for (Thread t : threads) {
            t.start();
        }
    }

    /**
     * Blocks the calling thread until every thread in the list has terminated.
     *
     * <p><b>Why join matters:</b> {@code join()} is a <i>happens-before</i> edge in the Java
     * Memory Model. Everything a worker thread wrote before it finished is guaranteed to be
     * visible to the thread that joined it. Without join, {@code main} could read a shared
     * counter or balance while workers are still running and print a wrong, partial value.</p>
     *
     * <p><b>Interruption policy:</b> if the waiting thread is interrupted we restore its
     * interrupt flag (instead of silently swallowing it) and report failure, so callers can
     * decide what to do. Swallowing {@link InterruptedException} is a classic concurrency bug.</p>
     *
     * @param threads threads to wait for; must not be null
     * @return {@code true} if all threads finished, {@code false} if waiting was interrupted
     */
    public static boolean joinAll(List<Thread> threads) {
        for (Thread t : threads) {
            try {
                t.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt(); // preserve interrupt status for callers
                System.err.println("Interrupted while waiting for " + t.getName());
                return false;
            }
        }
        return true;
    }

    /**
     * Sleeps for a short time, used ONLY to make thread interleaving visible in demo output.
     *
     * <p>Sleeping is never used for correctness in this project - correctness always comes
     * from proper synchronization. A sleep merely gives the scheduler a chance to switch
     * threads so students can observe concurrency in the console.</p>
     *
     * @param millis milliseconds to pause; negative values are treated as zero
     */
    public static void pause(long millis) {
        try {
            Thread.sleep(Math.max(0L, millis));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // let the caller's loop notice and stop
        }
    }
}
