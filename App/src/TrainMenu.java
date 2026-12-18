import java.util.List;
import java.util.Map;
import java.util.Scanner;

/** Interactive text menu on top of TrainConsist. */
public class TrainMenu {

    private final TrainConsist train;
    private final Scanner in;

    public TrainMenu(TrainConsist train, Scanner in) {
        this.train = train;
        this.in = in;
    }

    public void run() {
        System.out.println("=====================================");
        System.out.println("   Train Consist Management");
        System.out.println("=====================================");
        train.printSummary();
        while (true) {
            printMenu();
            String choice = ask("Choose an option: ");
            if (choice == null) return;          // input closed
            switch (choice) {
                case "1" -> train.printSummary();
                case "2" -> add("end");
                case "3" -> add("front");
                case "4" -> add("position");
                case "5" -> removeById();
                case "6" -> removeEnd(true);
                case "7" -> removeEnd(false);
                case "8" -> showCapacity();
                case "9" -> showSorted();
                case "10" -> System.out.println("Formation: " + train.formation());
                case "0" -> {
                    System.out.println("Goodbye!");
                    return;
                }
                default -> System.out.println("Please enter a number from 0 to 10.");
            }
        }
    }

    private void printMenu() {
        System.out.println("\n 1. Show train");
        System.out.println(" 2. Add bogie at the end");
        System.out.println(" 3. Add bogie at the front");
        System.out.println(" 4. Insert bogie at a position");
        System.out.println(" 5. Remove bogie by ID");
        System.out.println(" 6. Remove first bogie");
        System.out.println(" 7. Remove last bogie");
        System.out.println(" 8. Seats by bogie type");
        System.out.println(" 9. Sort bogies by capacity");
        System.out.println("10. Show formation (distinct types in order)");
        System.out.println(" 0. Exit");
    }

    private void add(String where) {
        String id = ask("Bogie ID (e.g. BG105): ");
        if (id == null) return;
        System.out.print("Types: ");
        BogieType[] all = BogieType.values();
        for (int i = 0; i < all.length; i++) System.out.print((i == 0 ? "" : ", ") + all[i].getLabel());
        System.out.println();
        String typeText = ask("Bogie type: ");
        if (typeText == null) return;
        BogieType type = BogieType.parse(typeText);
        if (type == null) {
            System.out.println("Unknown bogie type.");
            return;
        }
        try {
            Bogie b = new Bogie(id, type);
            switch (where) {
                case "end" -> train.addEnd(b);
                case "front" -> train.addFront(b);
                default -> {
                    String pos = ask("Position (1 = front, " + (train.size() + 1) + " = end): ");
                    if (pos == null) return;
                    train.insertAt(Integer.parseInt(pos) - 1, b);
                }
            }
            System.out.println("Added " + b + ".");
            train.printSummary();
        } catch (NumberFormatException e) {
            System.out.println("Position must be a whole number.");
        } catch (IllegalArgumentException | InvalidTrainOperationException e) {
            System.out.println("Could not add: " + e.getMessage());
        }
    }

    private void removeById() {
        String id = ask("Bogie ID to remove: ");
        if (id == null) return;
        try {
            System.out.println("Removed " + train.removeById(id) + ".");
        } catch (InvalidTrainOperationException e) {
            System.out.println("Could not remove: " + e.getMessage());
        }
    }

    private void removeEnd(boolean first) {
        try {
            Bogie b = first ? train.removeFirst() : train.removeLast();
            System.out.println("Removed " + b + ".");
        } catch (InvalidTrainOperationException e) {
            System.out.println("Could not remove: " + e.getMessage());
        }
    }

    private void showCapacity() {
        System.out.println("Seats by bogie type:");
        Map<BogieType, Integer> map = train.capacityByType();
        if (map.isEmpty()) System.out.println("  (no passenger bogies)");
        for (Map.Entry<BogieType, Integer> e : map.entrySet()) {
            System.out.println("  " + e.getKey().getLabel() + " -> " + e.getValue());
        }
        System.out.println("  Total: " + train.totalCapacity());
    }

    private void showSorted() {
        String order = ask("Ascending or descending? (a/d): ");
        if (order == null) return;
        boolean asc = !order.equalsIgnoreCase("d");
        List<Bogie> sorted = train.sortedByCapacity(asc);
        System.out.println("Bogies by capacity (" + (asc ? "low to high" : "high to low") + "):");
        for (Bogie b : sorted) System.out.println("  " + b);
    }

    private String ask(String prompt) {
        System.out.print(prompt);
        if (!in.hasNextLine()) return null;
        return in.nextLine().trim();
    }
}
