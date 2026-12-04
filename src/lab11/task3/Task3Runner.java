package lab11.task3;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.concurrent.CountDownLatch;

import lab11.common.ThreadUtils;

/**
 * <h2>Lab Task 3 - Concurrent Data Structures</h2>
 *
 * <p>Simulates concurrent access to a shared collection by <b>3 writer threads</b> and <b>2 reader
 * threads</b>, using {@code CopyOnWriteArrayList} and {@code ConcurrentHashMap} (wrapped in
 * {@link SharedDataStore}). No {@code synchronized} keyword or explicit lock is used anywhere in
 * this task - the collections provide the thread safety.</p>
 *
 * <p>After all threads finish, the runner verifies:</p>
 * <ul>
 *   <li>the list holds exactly writers x itemsPerWriter items (no lost or duplicated writes);</li>
 *   <li>the ConcurrentHashMap tally for every writer equals itemsPerWriter;</li>
 *   <li>no reader ever saw the list shrink and no exception was thrown.</li>
 * </ul>
 */
public final class Task3Runner {

    private static final int WRITERS = 3;
    private static final int READERS = 2;
    private static final int ITEMS_PER_WRITER = 5;
    private static final int READS_PER_READER = 5;
    private static final long WRITE_DELAY_MS = 30;
    private static final long READ_DELAY_MS = 40;

    private Task3Runner() {
    }

    /** Runs the Task 3 demo. */
    public static void run() {
        System.out.println("=== Lab Task 3: Concurrent Data Structures ===");
        System.out.println("Writers: " + WRITERS + " x " + ITEMS_PER_WRITER + " items | Readers: "
                + READERS + " x " + READS_PER_READER + " reads");

        SharedDataStore store = new SharedDataStore();
        CountDownLatch startGate = new CountDownLatch(1);
        List<Thread> threads = new ArrayList<>();
        List<ReaderTask> readers = new ArrayList<>();

        for (int i = 1; i <= WRITERS; i++) {
            threads.add(new Thread(new WriterTask(store, ITEMS_PER_WRITER, startGate, WRITE_DELAY_MS), "Writer-" + i));
        }
        for (int i = 1; i <= READERS; i++) {
            ReaderTask reader = new ReaderTask(store, READS_PER_READER, startGate, READ_DELAY_MS);
            readers.add(reader);
            threads.add(new Thread(reader, "Reader-" + i));
        }

        ThreadUtils.startAll(threads); // threads start, then block on the gate
        startGate.countDown();         // release them all together
        boolean finished = ThreadUtils.joinAll(threads);

        // ---------- Verification ----------
        int expected = WRITERS * ITEMS_PER_WRITER;
        Map<String, Integer> counts = store.writeCounts();
        boolean sizeOk = store.size() == expected;
        boolean tallyOk = counts.size() == WRITERS
                && counts.values().stream().allMatch(c -> c == ITEMS_PER_WRITER);
        boolean readersOk = readers.stream().allMatch(ReaderTask::isMonotonic);

        System.out.println("--- Results ---");
        System.out.println("Final list size     : " + store.size() + " (expected " + expected + ") "
                + (sizeOk ? "OK" : "MISMATCH"));
        System.out.println("Writes per writer   : " + new TreeMap<>(counts) + " "
                + (tallyOk ? "OK" : "MISMATCH"));
        System.out.println("Reader snapshots    : " + (readersOk ? "never shrank, no exceptions OK" : "INCONSISTENT"));
        System.out.println(finished && sizeOk && tallyOk && readersOk
                ? "Task 3 PASSED - concurrent reads/writes were safe without explicit synchronization."
                : "Task 3 FAILED - see results above.");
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
