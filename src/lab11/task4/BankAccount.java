package lab11.task4;

/**
 * Contract for a bank account that can be safely shared by many client threads.
 *
 * <p><b>Why an interface?</b> The lab allows either {@code synchronized} methods or atomic
 * variables. Two implementations ({@link SynchronizedBankAccount} and {@link AtomicBankAccount})
 * satisfy the same contract, so the clients and the verification logic are written once and
 * reused for both - the strategy can be swapped without touching any caller (Open/Closed
 * Principle, programming to an interface).</p>
 *
 * <p><b>Invariants every implementation must keep, even under concurrent access:</b></p>
 * <ol>
 *   <li>The balance is never negative.</li>
 *   <li>final balance = initial balance + all successful deposits - all successful withdrawals.</li>
 * </ol>
 */
public interface BankAccount {

    /**
     * Adds money to the account.
     *
     * @param amount amount to deposit; must be positive
     * @return result holding the balance immediately after this deposit
     * @throws IllegalArgumentException if {@code amount <= 0}
     */
    TransactionResult deposit(int amount);

    /**
     * Removes money if, and only if, enough funds are available. The check and the update happen
     * as one atomic step, so two clients can never both pass the check and overdraw the account.
     *
     * @param amount amount to withdraw; must be positive
     * @return a successful result with the new balance, or a rejected result if funds were insufficient
     * @throws IllegalArgumentException if {@code amount <= 0}
     */
    TransactionResult withdraw(int amount);

    /** @return the current balance */
    int getBalance();

    /** @return a short label describing the thread-safety strategy (for console output) */
    String strategyName();
}
