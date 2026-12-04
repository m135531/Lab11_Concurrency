package lab11.task2;

/**
 * A deliberately <b>NOT</b> thread-safe counter, used only to demonstrate a race condition.
 *
 * <p>{@code count++} is a non-atomic read-modify-write with no lock and no visibility guarantee.
 * When several threads call {@link #increment()} at once, updates are lost and the final total
 * comes out lower than expected. Never use this pattern for shared state in real code.</p>
 */
public class UnsafeCounter implements Counter {

    private int count = 0;

    @Override
    public void increment() {
        count++; // RACE: two threads can read the same value and both write value + 1
    }

    @Override
    public int get() {
        return count;
    }
}
