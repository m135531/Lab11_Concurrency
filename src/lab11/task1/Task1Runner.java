package lab11.task1;

import java.util.Arrays;
import java.util.List;

import lab11.common.ThreadUtils;

/**
 * <h2>Lab Task 1 - Introduction to Multithreading</h2>
 *
 * Creates two threads that run concurrently:
 * <ul>
 *   <li><b>NumberThread</b> - a {@link Thread} wrapping a {@link NumberPrinter} ({@code Runnable})
 *       that prints 1..10.</li>
 *   <li><b>SquareThread</b> - a {@link SquarePrinter} (subclass of {@code Thread}) that prints the
 *       squares of 1..10.</li>
 * </ul>
 *
 * <p><b>What to observe:</b> lines from the two threads interleave, and the exact order changes
 * from run to run. That non-determinism is the defining property of concurrent execution: the
 * operating system's scheduler decides when each thread runs. Within one thread, however, the order
 * is always preserved (1, 2, 3 ... and 1, 4, 9 ...).</p>
 */
public final class Task1Runner {

    private static final int LIMIT = 10;
    /** Small delay so the scheduler visibly alternates between threads in the console. */
    private static final long DEMO_DELAY_MS = 100;

    private Task1Runner() {
    }

    /** Runs the Task 1 demo. */
    public static void run() {
        System.out.println("=== Lab Task 1: Introduction to Multithreading ===");
        System.out.println("Main thread: " + Thread.currentThread().getName());

        // Approach 1: Runnable task handed to a Thread object.
        Thread numberThread = new Thread(new NumberPrinter(LIMIT, DEMO_DELAY_MS), "NumberThread");

        // Approach 2: subclass of Thread.
        Thread squareThread = new SquarePrinter("SquareThread", LIMIT, DEMO_DELAY_MS);

        List<Thread> threads = Arrays.asList(numberThread, squareThread);

        // start() asks the JVM to create a new call stack and invoke run() on it.
        ThreadUtils.startAll(threads);

        // Wait for both so the "finished" message is truly printed last.
        boolean finished = ThreadUtils.joinAll(threads);

        System.out.println(finished
                ? "Both threads finished. (Run again - the interleaving order will differ.)"
                : "Main thread was interrupted before workers finished.");
        System.out.println();
    }

    /**
     * Entry point so the task can be run on its own (e.g. Eclipse: Run As &gt; Java Application).
     *
     * @param args unused
     */
    public static void main(String[] args) {
        run();
    }
}
