import java.util.*;

/** Dependency-free tests. Run: java -cp out TrainConsistTests (exit code 1 on failure). */
public class TrainConsistTests {

    private static int passed = 0, failed = 0;

    public static void main(String[] args) throws Exception {
        sampleTrainIsCorrect();
        addAndRemoveKeepOrder();
        duplicateIdsRejected();
        idsAreCaseInsensitive();
        badPositionsRejected();
        emptyTrainOperationsRejected();
        removeByIdWorks();
        passengerBogiesFiltered();
        formationKeepsFirstSeenOrder();
        capacityMapTotalsPerType();
        sortingByCapacity();
        sortingDoesNotChangeTrain();
        bogieValidation();
        typeParsing();
        menuEndToEnd();
        System.out.println("\n" + passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }

    static void check(String name, boolean ok) {
        System.out.println((ok ? "PASS  " : "FAIL  ") + name);
        if (ok) passed++; else failed++;
    }

    interface Action { void run() throws Exception; }

    static boolean throwsInvalid(Action a) {
        try { a.run(); return false; }
        catch (InvalidTrainOperationException e) { return true; }
        catch (Exception e) { return false; }
    }

    static List<String> ids(TrainConsist t) {
        List<String> out = new ArrayList<>();
        for (Bogie b : t.getBogies()) out.add(b.id());
        return out;
    }

    static void sampleTrainIsCorrect() {
        TrainConsist t = TrainConsist.sample();
        check("sample train has 5 bogies", t.size() == 5);
        check("sample total capacity is 72+60+40 = 172", t.totalCapacity() == 172);
    }

    static void addAndRemoveKeepOrder() throws Exception {
        TrainConsist t = new TrainConsist();
        t.addEnd(new Bogie("A", BogieType.ENGINE));
        t.addEnd(new Bogie("C", BogieType.GUARD));
        t.addFront(new Bogie("F", BogieType.CARGO));
        t.insertAt(2, new Bogie("B", BogieType.SLEEPER));
        check("front, insert and end give the right order", ids(t).equals(List.of("F", "A", "B", "C")));
        t.removeFirst();
        t.removeLast();
        check("removeFirst and removeLast work", ids(t).equals(List.of("A", "B")));
    }

    static void duplicateIdsRejected() throws Exception {
        TrainConsist t = new TrainConsist();
        t.addEnd(new Bogie("BG1", BogieType.SLEEPER));
        check("duplicate ID rejected at end", throwsInvalid(() -> t.addEnd(new Bogie("BG1", BogieType.AC_CHAIR))));
        check("duplicate ID rejected at front", throwsInvalid(() -> t.addFront(new Bogie("BG1", BogieType.AC_CHAIR))));
        check("duplicate ID rejected on insert", throwsInvalid(() -> t.insertAt(0, new Bogie("BG1", BogieType.AC_CHAIR))));
        check("train unchanged after rejected duplicates", t.size() == 1);
        t.removeById("BG1");
        t.addEnd(new Bogie("BG1", BogieType.AC_CHAIR));
        check("ID can be reused after removal", t.size() == 1 && t.contains("BG1"));
    }

    static void idsAreCaseInsensitive() throws Exception {
        TrainConsist t = new TrainConsist();
        t.addEnd(new Bogie("bg1", BogieType.SLEEPER));
        check("IDs are stored in upper case", t.contains("BG1") && t.contains("bg1"));
        check("same ID in different case is a duplicate",
                throwsInvalid(() -> t.addEnd(new Bogie("Bg1", BogieType.SLEEPER))));
    }

    static void badPositionsRejected() throws Exception {
        TrainConsist t = TrainConsist.sample();
        check("negative position rejected", throwsInvalid(() -> t.insertAt(-1, new Bogie("X", BogieType.CARGO))));
        check("position past the end rejected", throwsInvalid(() -> t.insertAt(6, new Bogie("X", BogieType.CARGO))));
        t.insertAt(5, new Bogie("X", BogieType.CARGO));
        check("position equal to size appends", t.size() == 6 && ids(t).get(5).equals("X"));
    }

    static void emptyTrainOperationsRejected() {
        TrainConsist t = new TrainConsist();
        check("removeFirst on empty train rejected", throwsInvalid(t::removeFirst));
        check("removeLast on empty train rejected", throwsInvalid(t::removeLast));
        check("removeById on empty train rejected", throwsInvalid(() -> t.removeById("A")));
    }

    static void removeByIdWorks() throws Exception {
        TrainConsist t = TrainConsist.sample();
        Bogie removed = t.removeById("bg102");
        check("removeById returns the bogie (any case)", removed.type() == BogieType.AC_CHAIR);
        check("removed bogie is gone", !t.contains("BG102") && t.size() == 4);
        check("unknown ID rejected", throwsInvalid(() -> t.removeById("NOPE")));
    }

    static void passengerBogiesFiltered() {
        TrainConsist t = TrainConsist.sample();
        check("3 passenger bogies in sample", t.passengerBogies().size() == 3);
    }

    static void formationKeepsFirstSeenOrder() throws Exception {
        TrainConsist t = new TrainConsist();
        t.addEnd(new Bogie("1", BogieType.ENGINE));
        t.addEnd(new Bogie("2", BogieType.SLEEPER));
        t.addEnd(new Bogie("3", BogieType.CARGO));
        t.addEnd(new Bogie("4", BogieType.SLEEPER));
        t.addEnd(new Bogie("5", BogieType.GUARD));
        check("formation drops repeats and keeps order",
                new ArrayList<>(t.formation()).equals(List.of(BogieType.ENGINE, BogieType.SLEEPER,
                        BogieType.CARGO, BogieType.GUARD)));
    }

    static void capacityMapTotalsPerType() throws Exception {
        TrainConsist t = new TrainConsist();
        t.addEnd(new Bogie("1", BogieType.SLEEPER));
        t.addEnd(new Bogie("2", BogieType.SLEEPER));
        t.addEnd(new Bogie("3", BogieType.FIRST_CLASS));
        t.addEnd(new Bogie("4", BogieType.ENGINE));
        Map<BogieType, Integer> m = t.capacityByType();
        check("two sleepers total 144 seats", m.get(BogieType.SLEEPER) == 144);
        check("first class totals 40", m.get(BogieType.FIRST_CLASS) == 40);
        check("non-passenger bogies are left out", !m.containsKey(BogieType.ENGINE));
    }

    static void sortingByCapacity() {
        TrainConsist t = TrainConsist.sample();
        List<Integer> asc = new ArrayList<>();
        for (Bogie b : t.sortedByCapacity(true)) asc.add(b.capacity());
        check("ascending order", asc.equals(List.of(0, 0, 40, 60, 72)));
        List<Integer> desc = new ArrayList<>();
        for (Bogie b : t.sortedByCapacity(false)) desc.add(b.capacity());
        check("descending order", desc.equals(List.of(72, 60, 40, 0, 0)));
    }

    static void sortingDoesNotChangeTrain() {
        TrainConsist t = TrainConsist.sample();
        List<String> before = ids(t);
        t.sortedByCapacity(true);
        check("sorting returns a copy and keeps the train's order", ids(t).equals(before));
    }

    static void bogieValidation() {
        boolean blank = false, nullType = false;
        try { new Bogie("  ", BogieType.CARGO); } catch (IllegalArgumentException e) { blank = true; }
        try { new Bogie("X", null); } catch (IllegalArgumentException e) { nullType = true; }
        check("blank ID rejected", blank);
        check("missing type rejected", nullType);
    }

    static void typeParsing() {
        check("parse 'ac chair'", BogieType.parse("ac chair") == BogieType.AC_CHAIR);
        check("parse 'FIRST_CLASS'", BogieType.parse("FIRST_CLASS") == BogieType.FIRST_CLASS);
        check("parse unknown gives null", BogieType.parse("Rocket") == null);
    }

    static void menuEndToEnd() {
        // add at end, bad type, duplicate, insert at 1, remove by id, sort, junk, exit
        String script = String.join("\n",
                "2", "BG105", "pantry car",
                "2", "BG106", "Rocket",
                "2", "BG105", "Sleeper",
                "4", "BG107", "Cargo", "1",
                "5", "bg101",
                "9", "d",
                "abc",
                "0") + "\n";
        TrainConsist t = TrainConsist.sample();
        new TrainMenu(t, new Scanner(script)).run();
        List<String> order = ids(t);
        check("menu: pantry added, cargo inserted at the front, BG101 removed",
                order.equals(List.of("BG107", "BG100", "BG102", "BG103", "BG104", "BG105")));
        check("menu: duplicate and unknown type were rejected", t.size() == 6);
        TrainConsist t2 = TrainConsist.sample();
        new TrainMenu(t2, new Scanner("")).run();
        check("menu: ends cleanly when input closes", t2.size() == 5);
    }
}
