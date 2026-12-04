package lab11.task4;

import java.util.Objects;
import java.util.Random;

import lab11.common.ThreadUtils;

/**
 * A bank client (one thread) that performs random deposits and withdrawals on a shared account.
 *
 * <p><b>Minimal shared mutable state:</b> the <i>only</i> object shared between clients is the
 * {@link BankAccount}. Each client keeps its own totals in plain private fields that no other
 * thread touches while it runs (thread confinement), so those fields need no synchronization. The
 * runner reads them only after {@code join()}, which guarantees visibility.</p>
 *
 * <p><b>Why a per-client seeded {@link Random}?</b> A seed makes each client's sequence of
 * operations reproducible, which helps debugging. Sharing one {@code Random} between threads would
 * create needless contention; giving each client its own avoids that.</p>
 */
public class BankClient implements Runnable {

    private static final int MIN_AMOUNT = 10;
    private static final int MAX_AMOUNT = 500;

    private final BankAccount account;
    private final int transactions;
    private final Random random;
    private final boolean verbose;
    private final long delayMillis;

    // Thread-confined statistics: written only by this client's thread.
    private long totalDeposited;
    private long totalWithdrawn;
    private int rejectedWithdrawals;

    /**
     * @param account      shared account; must not be null
     * @param transactions number of random operations to perform; must be non-negative
     * @param seed         seed for this client's random generator
     * @param verbose      print each transaction to the console
     * @param delayMillis  demo-only pause between transactions
     */
    public BankClient(BankAccount account, int transactions, long seed, boolean verbose, long delayMillis) {
        this.account = Objects.requireNonNull(account, "account");
        if (transactions < 0) {
            throw new IllegalArgumentException("transactions must be >= 0");
        }
        this.transactions = transactions;
        this.random = new Random(seed);
        this.verbose = verbose;
        this.delayMillis = Math.max(0L, delayMillis);
    }

    @Override
    public void run() {
        String name = Thread.currentThread().getName();
        for (int i = 0; i < transactions; i++) {
            int amount = MIN_AMOUNT + random.nextInt(MAX_AMOUNT - MIN_AMOUNT + 1);
            if (random.nextBoolean()) {
                TransactionResult r = account.deposit(amount);
                totalDeposited += amount;
                log(name, "DEPOSIT ", amount, r);
            } else {
                TransactionResult r = account.withdraw(amount);
                if (r.isSuccess()) {
                    totalWithdrawn += amount;
                } else {
                    rejectedWithdrawals++;
                }
                log(name, "WITHDRAW", amount, r);
            }
            ThreadUtils.pause(delayMillis);
        }
    }

    private void log(String name, String type, int amount, TransactionResult r) {
        if (verbose) {
            System.out.printf("  [%s] %s %4d -> %s, balance = %d%n",
                    name, type, amount, r.isSuccess() ? "OK      " : "REJECTED", r.getBalanceAfter());
        }
    }

    /** @return sum of this client's successful deposits (read after join) */
    public long getTotalDeposited() {
        return totalDeposited;
    }

    /** @return sum of this client's successful withdrawals (read after join) */
    public long getTotalWithdrawn() {
        return totalWithdrawn;
    }

    /** @return number of withdrawals refused for insufficient funds (read after join) */
    public int getRejectedWithdrawals() {
        return rejectedWithdrawals;
    }
}
