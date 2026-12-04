package lab11.task3;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CountDownLatch;

import lab11.common.ThreadUtils;

/**
 * A reader thread task: repeatedly takes snapshots of the shared list and iterates over them
 * while writers are still adding items.
 *
 * <p><b>What this proves:</b> with a plain {@code ArrayList}, iterating while another thread adds
 * would risk {@code ConcurrentModificationException} or corrupted reads. With
 * {@code CopyOnWriteArrayList} every iteration sees a stable snapshot, so the reader never needs a
 * lock and never crashes.</p>
 *
 * <p>The reader also checks a simple invariant: because writers only ever <i>add</i>, the size a
 * reader observes must never go down between reads. The result is exposed via
 * {@link #isMonotonic()} so the runner can verify it.</p>
 */
public class ReaderTask implements Runnable {

    private final SharedDataStore store;
    private final int reads;
    private final CountDownLatch startGate;
    private final long delayMillis;

    /**
     * Written by the reader thread, read by main after join() - join gives the visibility
     * guarantee, but volatile documents the cross-thread intent explicitly.
     */
    private volatile boolean monotonic = true;

    /**
     * @param store       shared store; must not be null
     * @param reads       number of snapshot reads to perform; must be non-negative
     * @param startGate   latch all threads wait on before starting; must not be null
     * @param delayMillis demo-only pause between reads
     */
    public ReaderTask(SharedDataStore store, int reads, CountDownLatch startGate, long delayMillis) {
        this.store = Objects.requireNonNull(store, "store");
        this.startGate = Objects.requireNonNull(startGate, "startGate");
        if (reads < 0) {
            throw new IllegalArgumentException("reads must be >= 0");
        }
        this.reads = reads;
        this.delayMillis = Math.max(0L, delayMillis);
    }

    @Override
    public void run() {
        String name = Thread.currentThread().getName();
        try {
            startGate.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return;
        }
        int previousSize = 0;
        for (int r = 1; r <= reads; r++) {
            List<String> snap = store.snapshot();
            int counted = 0;
            for (String ignored : snap) { // safe iteration: no lock, no ConcurrentModificationException
                counted++;
            }
            if (counted < previousSize) {
                monotonic = false;
            }
            previousSize = counted;
            String last = snap.isEmpty() ? "-" : snap.get(snap.size() - 1);
            System.out.println("  [" + name + "] read #" + r + ": " + counted + " items, latest = " + last);
            ThreadUtils.pause(delayMillis);
        }
    }

    /** @return true if this reader never observed the list shrinking */
    public boolean isMonotonic() {
        return monotonic;
    }
}
