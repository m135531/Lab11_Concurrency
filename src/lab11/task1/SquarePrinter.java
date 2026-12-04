package lab11.task1;

import lab11.common.ThreadUtils;

/**
 * Prints the squares of {@code 1..limit}. Demonstrates thread creation by
 * <b>extending</b> the {@link Thread} class.
 *
 * <p><b>Why show this approach too?</b> The lab asks for both styles. Extending {@code Thread} is
 * simple and readable for small demos, but it couples the task to the thread mechanism and uses up
 * Java's single inheritance slot. {@link NumberPrinter} shows the more flexible {@code Runnable}
 * alternative, so the two classes can be compared side by side.</p>
 *
 * <p><b>Important:</b> we override {@link #run()} but callers must invoke {@link #start()}.
 * Calling {@code run()} directly would execute the loop on the <i>caller's</i> thread - no new
 * thread would be created and nothing would run concurrently.</p>
 */
public class SquarePrinter extends Thread {

    private final int limit;
    private final long delayMillis;

    /**
     * @param threadName  name shown in console output (helps identify the thread)
     * @param limit       last base number (inclusive); must be at least 1
     * @param delayMillis demo-only pause between prints so interleaving is visible
     * @throws IllegalArgumentException if {@code limit < 1} or {@code delayMillis < 0}
     */
    public SquarePrinter(String threadName, int limit, long delayMillis) {
        super(threadName);
        if (limit < 1) {
            throw new IllegalArgumentException("limit must be >= 1, was " + limit);
        }
        if (delayMillis < 0) {
            throw new IllegalArgumentException("delayMillis must be >= 0, was " + delayMillis);
        }
        this.limit = limit;
        this.delayMillis = delayMillis;
    }

    /** Prints i*i for i = 1..limit, tagging each line with this thread's name. */
    @Override
    public void run() {
        for (int i = 1; i <= limit; i++) {
            if (isInterrupted()) {
                System.out.println("[" + getName() + "] interrupted - stopping early");
                return;
            }
            System.out.println("[" + getName() + "] Square of " + i + " = " + (i * i));
            ThreadUtils.pause(delayMillis);
        }
    }
}
