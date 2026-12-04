package lab11;

import lab11.task1.Task1Runner;
import lab11.task2.Task2Runner;
import lab11.task3.Task3Runner;
import lab11.task4.Task4Runner;

/**
 * Single entry point for Lab 11: Concurrency (SE-314 Software Construction).
 *
 * <p>Usage: {@code java lab11.Main [1|2|3|4|all]} (default: {@code all}).
 * Each task also has its own {@code TaskNRunner.main} so it can be run individually in Eclipse.</p>
 *
 * <p>This class only dispatches - all task logic lives in its own package
 * (separation of concerns).</p>
 */
public final class Main {

    private Main() {
    }

    /**
     * @param args optional task selector: 1, 2, 3, 4 or all
     */
    public static void main(String[] args) {
        String choice = args.length > 0 ? args[0].trim().toLowerCase() : "all";
        switch (choice) {
            case "1": Task1Runner.run(); break;
            case "2": Task2Runner.run(); break;
            case "3": Task3Runner.run(); break;
            case "4": Task4Runner.run(); break;
            case "all":
                Task1Runner.run();
                Task2Runner.run();
                Task3Runner.run();
                Task4Runner.run();
                break;
            default:
                System.err.println("Unknown option '" + choice + "'. Use 1, 2, 3, 4 or all.");
        }
    }
}
