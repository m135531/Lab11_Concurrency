package lab11.task4;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Lock-free thread-safe account using {@link AtomicInteger}.
 *
 * <p><b>Deposits</b> use {@link AtomicInteger#addAndGet(int)}, a single hardware-level atomic
 * read-modify-write - no lock needed.</p>
 *
 * <p><b>Withdrawals are the subtle part.</b> Writing
 * {@code if (balance.get() >= amount) balance.addAndGet(-amount);} would be WRONG: each call is
 * atomic on its own, but another thread can change the balance between the {@code get()} and the
 * {@code addAndGet()}. Instead we use a <b>compare-and-set (CAS) retry loop</b>:</p>
 * <ol>
 *   <li>read the current balance;</li>
 *   <li>decide using that value (reject if insufficient);</li>
 *   <li>{@code compareAndSet(current, current - amount)} - succeeds only if no other thread changed
 *       the balance in the meantime;</li>
 *   <li>if it failed, someone else won the race: loop and re-check with the fresh value.</li>
 * </ol>
 * <p>This gives the same check-then-act atomicity as a lock, without blocking threads.</p>
 */
public class AtomicBankAccount implements BankAccount {

    private final AtomicInteger balance;

    /**
     * @param initialBalance opening balance; must be non-negative
     * @throws IllegalArgumentException if {@code initialBalance < 0}
     */
    public AtomicBankAccount(int initialBalance) {
        if (initialBalance < 0) {
            throw new IllegalArgumentException("initialBalance must be >= 0");
        }
        this.balance = new AtomicInteger(initialBalance);
    }

    @Override
    public TransactionResult deposit(int amount) {
        requirePositive(amount);
        return TransactionResult.success(balance.addAndGet(amount)); // atomic add
    }

    @Override
    public TransactionResult withdraw(int amount) {
        requirePositive(amount);
        while (true) {
            int current = balance.get();
            if (current < amount) {
                return TransactionResult.rejected(current);   // insufficient funds - no change
            }
            int updated = current - amount;
            if (balance.compareAndSet(current, updated)) {
                return TransactionResult.success(updated);    // our update won
            }
            // CAS failed: another client changed the balance first. Retry with the fresh value.
        }
    }

    @Override
    public int getBalance() {
        return balance.get();
    }

    @Override
    public String strategyName() {
        return "AtomicInteger + CAS";
    }

    private static void requirePositive(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("amount must be positive, was " + amount);
        }
    }
}
