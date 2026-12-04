package lab11.task3;

import java.util.Objects;
import java.util.concurrent.CountDownLatch;

import lab11.common.ThreadUtils;

/**
 * A writer thread task: adds a fixed number of items to the {@link SharedDataStore}.
 *
 * <p>All writers wait on a shared {@link CountDownLatch} "start gate" before working. This releases
 * every thread at (nearly) the same instant, maximising real overlap between readers and writers -
 * which is exactly the condition we want to test.</p>
 */
public class WriterTask implements Runnable {

    private final SharedDataStore store;
    private final int itemsToWrite;
    private final CountDownLatch startGate;
    private final long delayMillis;

    /**
     * @param store        shared store; must not be null
     * @param itemsToWrite number of items to add; must be non-negative
     * @param startGate    latch all threads wait on before starting; must not be null
     * @param delayMillis  demo-only pause between writes
     */
    public WriterTask(SharedDataStore store, int itemsToWrite, CountDownLatch startGate, long delayMillis) {
        this.store = Objects.requireNonNull(store, "store");
        this.startGate = Objects.requireNonNull(startGate, "startGate");
        if (itemsToWrite < 0) {
            throw new IllegalArgumentException("itemsToWrite must be >= 0");
        }
        this.itemsToWrite = itemsToWrite;
        this.delayMillis = Math.max(0L, delayMillis);
    }

    @Override
    public void run() {
        String name = Thread.currentThread().getName();
        try {
            startGate.await(); // wait for the "go" signal so all threads overlap
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return;
        }
        for (int i = 1; i <= itemsToWrite; i++) {
            String item = name + "-item" + i;
            store.write(name, item);
            System.out.println("  [" + name + "] wrote  " + item + "   (size now " + store.size() + ")");
            ThreadUtils.pause(delayMillis);
        }
    }
}
