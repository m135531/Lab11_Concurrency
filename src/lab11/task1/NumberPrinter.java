package lab11.task1;

import lab11.common.ThreadUtils;

/**
 * Prints the numbers {@code 1..limit}. Demonstrates thread creation via the
 * {@link Runnable} interface.
 *
 * <p><b>Why Runnable?</b> Implementing {@code Runnable} separates <i>the task</i> (what to do)
 * from <i>the thread</i> (how it runs). The class stays free to extend something else, and the
 * same task object could later be handed to an {@code ExecutorService} without changes. This is
 * the preferred approach in modern Java (single responsibility + composition over inheritance).</p>
 *
 * <p><b>Thread safety:</b> this class has no shared mutable state - each instance only reads its
 * own final fields - so it needs no synchronization.</p>
 */
public class NumberPrinter implements Runnable {

    private final int limit;
    private final long delayMillis;

    /**
     * @param limit       last number to print (inclusive); must be at least 1
     * @param delayMillis demo-only pause between prints so interleaving is visible
     * @throws IllegalArgumentException if {@code limit < 1} or {@code delayMillis < 0}
     */
    public NumberPrinter(int limit, long delayMillis) {
        if (limit < 1) {
            throw new IllegalArgumentException("limit must be >= 1, was " + limit);
        }
        if (delayMillis < 0) {
            throw new IllegalArgumentException("delayMillis must be >= 0, was " + delayMillis);
        }
        this.limit = limit;
        this.delayMillis = delayMillis;
    }

    /** Prints 1..limit, tagging each line with the running thread's name. */
    @Override
    public void run() {
        String name = Thread.currentThread().getName();
        for (int i = 1; i <= limit; i++) {
            // Stop cooperatively if someone interrupted this thread.
            if (Thread.currentThread().isInterrupted()) {
                System.out.println("[" + name + "] interrupted - stopping early");
                return;
            }
            System.out.println("[" + name + "] Number: " + i);
            ThreadUtils.pause(delayMillis);
        }
    }
}
