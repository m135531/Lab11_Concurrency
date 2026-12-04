package lab11.task2;

/**
 * A minimal counter abstraction.
 *
 * <p><b>Why an interface?</b> Task 2 compares a thread-safe counter with an unsafe one. Coding the
 * worker ({@link CounterIncrementer}) against this interface means the same worker can drive both
 * implementations - the only thing that changes is the synchronization strategy, which isolates
 * exactly the variable we want to study.</p>
 */
public interface Counter {

    /** Adds one to the counter. */
    void increment();

    /** @return the current value of the counter */
    int get();
}
