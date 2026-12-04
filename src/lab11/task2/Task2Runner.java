package lab11.task2;

import java.util.ArrayList;
import java.util.List;

import lab11.common.ThreadUtils;

/**
 * <h2>Lab Task 2 - Thread Synchronization</h2>
 *
 * <p>Three threads share one counter and each increments it 100 times. With synchronization the
 * final value is always exactly {@code 3 x 100 = 300}.</p>
 *
 * <p>The runner has two parts:</p>
 * <ol>
 *   <li><b>Part A (the problem):</b> the same three-thread setup on an {@link UnsafeCounter}, with a
 *       much larger number of increments. 100 increments finish in microseconds, so threads rarely
 *       overlap and the race may stay hidden - a bigger workload makes the lost updates visible.
 *       This shows <i>why</i> synchronization is required.</li>
 *   <li><b>Part B (the required solution):</b> three threads x 100 increments on a
 *       {@link SynchronizedCounter}, repeated over several trials to show the result is
 *       deterministically 300 every time.</li>
 * </ol>
 */
public final class Task2Runner {

    private static final int THREAD_COUNT = 3;
    private static final int INCREMENTS_PER_THREAD = 100;
    private static final int RACE_DEMO_INCREMENTS = 100_000;
    private static final int TRIALS = 5;

    private Task2Runner() {
    }

    /**
     * Runs {@code threadCount} threads that each increment {@code counter} {@code times} times,
     * waits for all of them, and returns the final value.
     */
    static int runIncrementers(Counter counter, int threadCount, int times, boolean verbose) {
        List<Thread> threads = new ArrayList<>();
        for (int i = 1; i <= threadCount; i++) {
            threads.add(new Thread(new CounterIncrementer(counter, times, verbose), "Incrementer-" + i));
        }
        ThreadUtils.startAll(threads);
        ThreadUtils.joinAll(threads); // read the result only after every writer has finished
        return counter.get();
    }

    /** Runs the Task 2 demo. */
    public static void run() {
        System.out.println("=== Lab Task 2: Thread Synchronization ===");

        // ---------- Part A: demonstrate the race condition ----------
        int expectedRace = THREAD_COUNT * RACE_DEMO_INCREMENTS;
        int unsafeResult = runIncrementers(new UnsafeCounter(), THREAD_COUNT, RACE_DEMO_INCREMENTS, false);
        System.out.println("Part A - WITHOUT synchronization (" + THREAD_COUNT + " threads x "
                + RACE_DEMO_INCREMENTS + "):");
        System.out.println("  Expected = " + expectedRace + ", Actual = " + unsafeResult
                + (unsafeResult == expectedRace
                        ? "  (no lost updates this time - races are non-deterministic; run again)"
                        : "  -> " + (expectedRace - unsafeResult) + " updates LOST to the race condition"));
        System.out.println();

        // ---------- Part B: the required synchronized solution ----------
        int expected = THREAD_COUNT * INCREMENTS_PER_THREAD;
        System.out.println("Part B - WITH synchronized (" + THREAD_COUNT + " threads x "
                + INCREMENTS_PER_THREAD + "):");
        int safeResult = runIncrementers(new SynchronizedCounter(), THREAD_COUNT, INCREMENTS_PER_THREAD, true);
        System.out.println("  Final counter value = " + safeResult + " (expected " + expected + ") -> "
                + (safeResult == expected ? "CORRECT" : "WRONG"));

        // Repeat to show determinism: a correct program gives the same answer on every run.
        System.out.print("  Repeated trials:");
        boolean allCorrect = true;
        for (int t = 1; t <= TRIALS; t++) {
            int r = runIncrementers(new SynchronizedCounter(), THREAD_COUNT, INCREMENTS_PER_THREAD, false);
            System.out.print(" " + r);
            allCorrect &= (r == expected);
        }
        System.out.println(allCorrect ? "  -> always " + expected : "  -> INCONSISTENT");
        System.out.println();
    }

    /**
     * Entry point so the task can be run on its own.
     *
     * @param args unused
     */
    public static void main(String[] args) {
        run();
    }
}
