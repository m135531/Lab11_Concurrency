package lab11.task4;

import java.util.ArrayList;
import java.util.List;
import java.util.function.IntFunction;

import lab11.common.ThreadUtils;

/**
 * <h2>Lab Task 4 - Simulation of a Bank Transaction System</h2>
 *
 * <p>Several client threads perform random deposits and withdrawals on one shared account. After
 * all clients finish, the runner <b>audits</b> the account by checking the conservation invariant:</p>
 *
 * <pre>
 *   final balance == initial balance + sum(successful deposits) - sum(successful withdrawals)
 *   final balance &gt;= 0
 * </pre>
 *
 * <p>The audit is computed independently from each client's own records, so if any update had been
 * lost to a race, the two sides would disagree.</p>
 *
 * <p>The demo runs in two phases for <i>each</i> strategy (synchronized and AtomicInteger):</p>
 * <ol>
 *   <li><b>Visible run</b> - 4 clients x 5 transactions with each transaction printed.</li>
 *   <li><b>Stress run</b> - 10 clients x 10,000 transactions with no printing, to prove the
 *       invariant still holds under heavy contention.</li>
 * </ol>
 */
public final class Task4Runner {

    private static final int INITIAL_BALANCE = 1_000;

    private Task4Runner() {
    }

    /** Immutable summary of one simulation run. */
    static final class AuditReport {
        final int initial;
        final int finalBalance;
        final long deposits;
        final long withdrawals;
        final int rejected;

        AuditReport(int initial, int finalBalance, long deposits, long withdrawals, int rejected) {
            this.initial = initial;
            this.finalBalance = finalBalance;
            this.deposits = deposits;
            this.withdrawals = withdrawals;
            this.rejected = rejected;
        }

        long expectedBalance() {
            return initial + deposits - withdrawals;
        }

        boolean passed() {
            return finalBalance == expectedBalance() && finalBalance >= 0;
        }
    }

    /**
     * Creates an account with {@code factory}, runs {@code clients} threads against it, joins
     * them, and audits the result.
     */
    static AuditReport simulate(IntFunction<BankAccount> factory, int clients, int txPerClient,
                                boolean verbose, long delayMillis) {
        BankAccount account = factory.apply(INITIAL_BALANCE);
        List<BankClient> tasks = new ArrayList<>();
        List<Thread> threads = new ArrayList<>();
        for (int i = 1; i <= clients; i++) {
            BankClient c = new BankClient(account, txPerClient, 42L * i, verbose, delayMillis);
            tasks.add(c);
            threads.add(new Thread(c, "Client-" + i));
        }
        ThreadUtils.startAll(threads);
        ThreadUtils.joinAll(threads); // after this, all client statistics are safely visible

        long deposits = 0;
        long withdrawals = 0;
        int rejected = 0;
        for (BankClient c : tasks) {
            deposits += c.getTotalDeposited();
            withdrawals += c.getTotalWithdrawn();
            rejected += c.getRejectedWithdrawals();
        }
        return new AuditReport(INITIAL_BALANCE, account.getBalance(), deposits, withdrawals, rejected);
    }

    private static void printAudit(String label, AuditReport r) {
        System.out.println("  " + label + " audit:");
        System.out.printf("    %-26s: %d%n", "Initial balance", r.initial);
        System.out.printf("    %-26s: %d%n", "+ Successful deposits", r.deposits);
        System.out.printf("    %-26s: %d   (rejected for insufficient funds: %d)%n",
                "- Successful withdrawals", r.withdrawals, r.rejected);
        System.out.printf("    %-26s: %d%n", "= Expected balance", r.expectedBalance());
        System.out.printf("    %-26s: %d  -> %s%n", "Actual final balance", r.finalBalance,
                r.passed() ? "CONSISTENT" : "INCONSISTENT");
    }

    private static boolean runStrategy(String name, IntFunction<BankAccount> factory) {
        System.out.println("--- Strategy: " + name + " ---");
        AuditReport visible = simulate(factory, 4, 5, true, 20);
        printAudit("Visible run (4 clients x 5 tx)", visible);
        AuditReport stress = simulate(factory, 10, 10_000, false, 0);
        printAudit("Stress run (10 clients x 10,000 tx)", stress);
        System.out.println();
        return visible.passed() && stress.passed();
    }

    /** Runs the Task 4 demo. */
    public static void run() {
        System.out.println("=== Lab Task 4: Simulation of Bank Transaction System ===");
        System.out.println("(Console lines from different clients may appear slightly out of order;");
        System.out.println(" each printed balance is the exact value right after that transaction.)");
        System.out.println();
        boolean syncOk = runStrategy("synchronized methods", SynchronizedBankAccount::new);
        boolean atomicOk = runStrategy("AtomicInteger + CAS", AtomicBankAccount::new);
        System.out.println(syncOk && atomicOk
                ? "Task 4 PASSED - balance stayed accurate and non-negative for both strategies."
                : "Task 4 FAILED - see audit above.");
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
