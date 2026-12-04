package lab11.task4;

/**
 * Thread-safe account using {@code synchronized} methods (intrinsic lock on {@code this}).
 *
 * <p><b>Why withdraw must be synchronized as a whole:</b> a withdrawal is a
 * <i>check-then-act</i> sequence - "is balance &gt;= amount? then subtract". If the check and the
 * subtraction were not inside the same lock, two clients could both see balance = 100, both decide
 * a 100 withdrawal is allowed, and drive the balance to -100. Holding the lock across both steps
 * makes the decision and the update one indivisible action.</p>
 *
 * <p>All access to {@code balance} goes through synchronized methods, so every thread also sees the
 * latest value (lock release/acquire creates a happens-before edge).</p>
 */
public class SynchronizedBankAccount implements BankAccount {

    /** Guarded by {@code this}. */
    private int balance;

    /**
     * @param initialBalance opening balance; must be non-negative
     * @throws IllegalArgumentException if {@code initialBalance < 0}
     */
    public SynchronizedBankAccount(int initialBalance) {
        if (initialBalance < 0) {
            throw new IllegalArgumentException("initialBalance must be >= 0");
        }
        this.balance = initialBalance;
    }

    @Override
    public synchronized TransactionResult deposit(int amount) {
        requirePositive(amount);
        balance += amount;                        // read-modify-write under the lock
        return TransactionResult.success(balance);
    }

    @Override
    public synchronized TransactionResult withdraw(int amount) {
        requirePositive(amount);
        if (balance < amount) {                   // CHECK ...
            return TransactionResult.rejected(balance);
        }
        balance -= amount;                        // ... THEN ACT, still holding the same lock
        return TransactionResult.success(balance);
    }

    @Override
    public synchronized int getBalance() {
        return balance;
    }

    @Override
    public String strategyName() {
        return "synchronized methods";
    }

    /** Defensive validation: reject nonsensical amounts before touching shared state. */
    private static void requirePositive(int amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("amount must be positive, was " + amount);
        }
    }
}
