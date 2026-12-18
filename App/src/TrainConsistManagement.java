import java.util.List;
import java.util.Scanner;

/**
 * Entry point.
 *   java -cp out TrainConsistManagement           interactive menu
 *   java -cp out TrainConsistManagement --demo    scripted demo of every use case, UC1 to UC7
 */
public class TrainConsistManagement {

    public static void main(String[] args) throws Exception {
        if (args.length > 0 && args[0].equals("--demo")) {
            runDemo();
            return;
        }
        new TrainMenu(TrainConsist.sample(), new Scanner(System.in)).run();
    }

    private static void runDemo() throws Exception {
        TrainConsist train = new TrainConsist();

        section("UC1: Initialize train and display summary");
        train.printSummary();
        train.addEnd(new Bogie("BG100", BogieType.ENGINE));
        train.addEnd(new Bogie("BG101", BogieType.SLEEPER));
        train.addEnd(new Bogie("BG102", BogieType.AC_CHAIR));
        train.addEnd(new Bogie("BG103", BogieType.FIRST_CLASS));
        train.addEnd(new Bogie("BG104", BogieType.GUARD));
        train.printSummary();

        section("UC2: Add and remove passenger bogies");
        System.out.println("  Passenger bogies: " + train.passengerBogies());
        System.out.println("  Removed: " + train.removeById("BG102"));
        System.out.println("  Contains BG101? " + train.contains("BG101"));
        System.out.println("  Contains BG102? " + train.contains("BG102"));

        section("UC3: Unique bogie IDs");
        try {
            train.addEnd(new Bogie("BG101", BogieType.SLEEPER));
        } catch (InvalidTrainOperationException e) {
            System.out.println("  Duplicate rejected: " + e.getMessage());
        }
        System.out.println("  Unique IDs in train: " + train.bogieIds().size());

        section("UC4: Ordered consist (insert, remove first and last)");
        train.insertAt(2, new Bogie("BG105", BogieType.PANTRY));
        train.printSummary();
        System.out.println("  Removed first: " + train.removeFirst());
        System.out.println("  Removed last: " + train.removeLast());
        train.printSummary();

        section("UC5: Formation keeps insertion order, no repeats");
        train.addEnd(new Bogie("BG106", BogieType.SLEEPER));
        train.addEnd(new Bogie("BG107", BogieType.SLEEPER));
        System.out.println("  Formation: " + train.formation());

        section("UC6: Seats by bogie type");
        train.capacityByType().forEach((type, seats) ->
                System.out.println("  " + type.getLabel() + " -> " + seats));

        section("UC7: Sort bogies by capacity");
        System.out.println("  Before: " + ids(train.getBogies()));
        System.out.println("  After (low to high): " + ids(train.sortedByCapacity(true)));
        System.out.println("  After (high to low): " + ids(train.sortedByCapacity(false)));
    }

    private static String ids(List<Bogie> bogies) {
        StringBuilder sb = new StringBuilder();
        for (Bogie b : bogies) sb.append(b.id()).append("(").append(b.capacity()).append(") ");
        return sb.toString().trim();
    }

    private static void section(String title) {
        System.out.println("\n--- " + title + " ---");
    }
}
