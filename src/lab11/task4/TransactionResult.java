package lab11.task4;

/**
 * Immutable outcome of one deposit or withdrawal.
 *
 * <p><b>Why immutable?</b> Immutable objects are automatically thread-safe: once constructed they
 * can be handed between threads without any locking, because nothing about them can change.
 * Returning the balance captured <i>inside</i> the atomic operation also avoids a second,
 * separate {@code getBalance()} call, which could observe other clients' later changes.</p>
 */
public final class TransactionResult {

    private final boolean success;
    private final int balanceAfter;

    private TransactionResult(boolean success, int balanceAfter) {
        this.success = success;
        this.balanceAfter = balanceAfter;
    }

    /** @return a successful result with the given post-transaction balance */
    public static TransactionResult success(int balanceAfter) {
        return new TransactionResult(true, balanceAfter);
    }

    /** @return a rejected result (e.g. insufficient funds) with the unchanged balance */
    public static TransactionResult rejected(int currentBalance) {
        return new TransactionResult(false, currentBalance);
    }

    /** @return whether the transaction was applied */
    public boolean isSuccess() {
        return success;
    }

    /** @return the balance right after this transaction (or at rejection time) */
    public int getBalanceAfter() {
        return balanceAfter;
    }
}
