package lab11.task2;

/**
 * A thread-safe counter that uses the {@code synchronized} keyword.
 *
 * <p><b>Why synchronization is needed:</b> {@code count++} looks like one step but is really three
 * - <i>read</i> count, <i>add</i> 1, <i>write</i> it back. If two threads read the same old value
 * before either writes, one increment is lost (a <b>race condition</b>, specifically a
 * "lost update").</p>
 *
 * <p><b>How synchronized fixes it:</b> both methods lock on {@code this} (the counter's intrinsic
 * monitor). The lock guarantees:</p>
 * <ol>
 *   <li><b>Mutual exclusion</b> - only one thread at a time can run the read-modify-write, so the
 *       three steps behave atomically.</li>
 *   <li><b>Visibility</b> - releasing the lock publishes the new value; the next thread to acquire
 *       the same lock is guaranteed to see it (happens-before).</li>
 * </ol>
 *
 * <p>{@link #get()} is synchronized too. Without it a reader could see a stale value, because
 * visibility is only guaranteed between threads that use the <i>same</i> lock.</p>
 *
 * <p><b>Encapsulation:</b> the field is private, so the lock cannot be bypassed from outside -
 * every access is forced through a synchronized method. This is the "guarded by this" idiom.</p>
 */
public class SynchronizedCounter implements Counter {

    /** Guarded by {@code this}. */
    private int count = 0;

    @Override
    public synchronized void increment() {
        count++; // read-modify-write, now atomic because only one thread holds the lock
    }

    @Override
    public synchronized int get() {
        return count;
    }
}
