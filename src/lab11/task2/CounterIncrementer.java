package lab11.task2;

import java.util.Objects;

/**
 * A task that increments a shared {@link Counter} a fixed number of times.
 *
 * <p><b>Design note:</b> the worker knows nothing about locking. Thread safety is the
 * <i>counter's</i> responsibility, not the caller's. Keeping synchronization inside the shared
 * object (rather than scattering {@code synchronized} blocks around every caller) means no caller
 * can forget to lock - a key Software Construction principle for safe concurrent code.</p>
 */
public class CounterIncrementer implements Runnable {

    private final Counter counter;
    private final int times;
    private final boolean verbose;

    /**
     * Creates a worker that reports when it finishes.
     *
     * @param counter shared counter to increment; must not be null
     * @param times   number of increments to perform; must be non-negative
     */
    public CounterIncrementer(Counter counter, int times) {
        this(counter, times, true);
    }

    /**
     * @param counter shared counter to increment; must not be null
     * @param times   number of increments to perform; must be non-negative
     * @param verbose whether to print a line when this worker finishes
     */
    public CounterIncrementer(Counter counter, int times, boolean verbose) {
        this.counter = Objects.requireNonNull(counter, "counter");
        if (times < 0) {
            throw new IllegalArgumentException("times must be >= 0, was " + times);
        }
        this.times = times;
        this.verbose = verbose;
    }

    @Override
    public void run() {
        for (int i = 0; i < times; i++) {
            counter.increment();
        }
        if (verbose) {
            System.out.println("  [" + Thread.currentThread().getName() + "] finished "
                    + times + " increments");
        }
    }
}
