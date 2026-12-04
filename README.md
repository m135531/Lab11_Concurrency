# Lab 11: Concurrency — Solution

**Course:** SE-314 Software Construction · **Class:** BESE 15AB · Faculty of Computing
**Instructor:** Dr. Sidra Sultana · **Lab Engineer:** Mr. Aftab Farooq

Plain Java (no external libraries). Compiles on **Java 8 or newer** (tested on JDK 21 with `--release 8`).

---

## Project structure

```
Lab11_Concurrency_Solution/
├── README.md
└── src/
    └── lab11/
        ├── Main.java                     # single entry point: runs task 1, 2, 3, 4 or all
        ├── common/
        │   └── ThreadUtils.java          # startAll / joinAll / pause helpers (shared by all tasks)
        ├── task1/  Introduction to Multithreading
        │   ├── NumberPrinter.java        # Runnable  -> prints 1..10
        │   ├── SquarePrinter.java        # extends Thread -> prints squares of 1..10
        │   └── Task1Runner.java          # starts both threads, joins them
        ├── task2/  Thread Synchronization
        │   ├── Counter.java              # interface
        │   ├── SynchronizedCounter.java  # thread-safe (synchronized)
        │   ├── UnsafeCounter.java        # deliberately unsafe, used to SHOW the race condition
        │   ├── CounterIncrementer.java   # Runnable that increments a Counter N times
        │   └── Task2Runner.java          # Part A: race demo | Part B: 3 x 100 = 300
        ├── task3/  Concurrent Data Structures
        │   ├── SharedDataStore.java      # CopyOnWriteArrayList + ConcurrentHashMap
        │   ├── WriterTask.java           # writer threads
        │   ├── ReaderTask.java           # reader threads (iterate snapshots while writers add)
        │   └── Task3Runner.java          # 3 writers + 2 readers, then verifies results
        └── task4/  Bank Transaction System
            ├── BankAccount.java          # interface (contract + invariants)
            ├── TransactionResult.java    # immutable result of one transaction
            ├── SynchronizedBankAccount.java  # strategy 1: synchronized methods
            ├── AtomicBankAccount.java        # strategy 2: AtomicInteger + CAS loop
            ├── BankClient.java           # client thread: random deposits/withdrawals
            └── Task4Runner.java          # visible run + stress run + audit, for both strategies
```

Every task has its own runner with a `main` method, so each can be run on its own.

---

## Run in Eclipse

1. **File → New → Java Project**, name it `Lab11_Concurrency`, click **Finish** (do not create `module-info.java` if asked).
2. Copy the `lab11` folder from this ZIP's `src/` into the project's `src/` folder (or drag it onto `src` in Package Explorer and choose *Copy*).
3. Right-click the project → **Refresh** (F5).
4. Open the runner you want, e.g. `lab11.task1.Task1Runner`, right-click → **Run As → Java Application**.
5. Output appears in the **Console** view.

To run everything at once: run `lab11.Main` (with no arguments it runs all four tasks).

## Run in NetBeans

**File → New Project → Java with Ant → Java Application** (untick *Create Main Class*), copy `src/lab11` into the project's *Source Packages*, then right-click a runner → **Run File** (Shift+F6).

## Run from the command line

```bash
cd Lab11_Concurrency_Solution
javac -d out $(find src -name "*.java")        # Windows PowerShell: see note below
java -cp out lab11.Main all                    # or 1, 2, 3, 4
java -cp out lab11.task2.Task2Runner           # run one task directly
```

Windows (Command Prompt):

```bat
dir /s /b src\*.java > sources.txt
javac -d out @sources.txt
java -cp out lab11.Main all
```

---

## What each task prints

| Task | What you should see |
|------|---------------------|
| 1 | `[NumberThread]` and `[SquareThread]` lines interleaved; order changes between runs |
| 2 | Part A: unsafe counter loses updates (e.g. 288945 instead of 300000). Part B: `Final counter value = 300 ... CORRECT`, then `300 300 300 300 300` |
| 3 | Writers and readers interleaved, then `Final list size : 15 ... OK` and `Task 3 PASSED` |
| 4 | Per-transaction log, an audit for each strategy (`CONSISTENT`), then `Task 4 PASSED` |

Exact numbers in Tasks 1, 3 and 4 vary per run — that is expected for concurrent programs.
The **verifications** (300, 15 items, CONSISTENT) must always pass.

---

## Key design decisions

- **Synchronization lives inside the shared object** (`SynchronizedCounter`, `BankAccount`), never in callers — so no caller can forget to lock.
- **Programming to interfaces** (`Counter`, `BankAccount`) lets the same workers run against safe and unsafe / locked and lock-free implementations.
- **Minimal shared mutable state:** each worker keeps its own statistics (thread confinement); only the counter / store / account is shared.
- **Every thread is `join()`ed** before results are read, which guarantees all writes are visible to `main`.
- **`InterruptedException` is never swallowed** — the interrupt flag is restored.
- **Defensive checks:** constructors and transactions reject negative / zero amounts and nulls.
- `Thread.sleep` is used **only** to make interleaving visible in the console, never for correctness.
