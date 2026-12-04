package lab11.task3;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * A shared store that many reader and writer threads use at the same time, with
 * <b>no explicit locks or synchronized blocks</b> in this class or its callers.
 *
 * <p>It combines the two concurrent collections named in the lab:</p>
 * <ul>
 *   <li><b>{@link CopyOnWriteArrayList}</b> - an ordered log of every item written. Each write
 *       copies the internal array, so readers iterate over an immutable <i>snapshot</i>. Iteration
 *       therefore never throws {@code ConcurrentModificationException} and never needs a lock.
 *       Trade-off: writes cost O(n), so it suits read-mostly data (listeners, logs, configs).</li>
 *   <li><b>{@link ConcurrentHashMap}</b> - a per-writer tally. It allows many concurrent readers
 *       and fine-grained concurrent writes. We update it with {@link Map#merge}, which is
 *       <i>atomic per key</i>.</li>
 * </ul>
 *
 * <p><b>Pitfall avoided:</b> a thread-safe collection makes each <i>single</i> call safe, but a
 * compound action such as {@code map.put(k, map.get(k) + 1)} is still a race: two threads can read
 * the same old value. {@code merge(k, 1, Integer::sum)} performs the whole read-modify-write
 * atomically inside the map, so no update is lost.</p>
 *
 * <p><b>Encapsulation:</b> the collections are private and only exposed through read-only views,
 * so callers cannot replace them with a non-thread-safe type or mutate them behind the store's
 * back.</p>
 */
public class SharedDataStore {

    private final List<String> items = new CopyOnWriteArrayList<>();
    private final Map<String, Integer> writesPerWriter = new ConcurrentHashMap<>();

    /**
     * Appends an item and atomically bumps the writer's tally.
     *
     * @param writerName name of the writing thread; must not be null
     * @param item       item to store; must not be null
     */
    public void write(String writerName, String item) {
        Objects.requireNonNull(writerName, "writerName");
        Objects.requireNonNull(item, "item");
        items.add(item);                                // thread-safe append (copy-on-write)
        writesPerWriter.merge(writerName, 1, Integer::sum); // atomic read-modify-write per key
    }

    /**
     * Returns a point-in-time copy of the items. Because the list is copy-on-write, the snapshot
     * is consistent even while writers keep adding.
     *
     * @return unmodifiable snapshot of current items
     */
    public List<String> snapshot() {
        // Iterating a CopyOnWriteArrayList walks an immutable array, so copying it is safe.
        return Collections.unmodifiableList(new ArrayList<>(items));
    }

    /** @return current number of stored items */
    public int size() {
        return items.size();
    }

    /** @return read-only live view of per-writer write counts */
    public Map<String, Integer> writeCounts() {
        return Collections.unmodifiableMap(writesPerWriter);
    }
}
