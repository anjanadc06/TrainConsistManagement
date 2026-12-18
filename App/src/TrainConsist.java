import java.util.*;

/**
 * A train: an ordered list of bogies (UC1, UC4) with unique IDs (UC3).
 * - LinkedList keeps the order and makes insert/remove at any position easy (UC1, UC4)
 * - HashSet of IDs rejects duplicates in O(1) (UC3)
 * - LinkedHashSet gives the formation: distinct types in first-seen order (UC5)
 * - EnumMap totals capacity per type (UC6)
 * - Comparator sorts by capacity (UC7)
 */
public class TrainConsist {

    private final LinkedList<Bogie> consist = new LinkedList<>();
    private final Set<String> ids = new HashSet<>();

    /** A ready-made train used as the starting point of the menu app. */
    public static TrainConsist sample() {
        TrainConsist t = new TrainConsist();
        try {
            t.addEnd(new Bogie("BG100", BogieType.ENGINE));
            t.addEnd(new Bogie("BG101", BogieType.SLEEPER));
            t.addEnd(new Bogie("BG102", BogieType.AC_CHAIR));
            t.addEnd(new Bogie("BG103", BogieType.FIRST_CLASS));
            t.addEnd(new Bogie("BG104", BogieType.GUARD));
        } catch (InvalidTrainOperationException e) {
            throw new IllegalStateException(e);
        }
        return t;
    }

    // ---- UC2, UC4: add and remove -------------------------------------------------

    public void addEnd(Bogie b) throws InvalidTrainOperationException {
        checkNewBogie(b);
        consist.addLast(b);
        ids.add(b.id());
    }

    public void addFront(Bogie b) throws InvalidTrainOperationException {
        checkNewBogie(b);
        consist.addFirst(b);
        ids.add(b.id());
    }

    /** Inserts at a 0-based index; valid range is 0 to size (size = at the end). */
    public void insertAt(int index, Bogie b) throws InvalidTrainOperationException {
        checkNewBogie(b);
        if (index < 0 || index > consist.size()) {
            throw new InvalidTrainOperationException(
                    "Position must be between 0 and " + consist.size() + ".");
        }
        consist.add(index, b);
        ids.add(b.id());
    }

    public Bogie removeFirst() throws InvalidTrainOperationException {
        if (consist.isEmpty()) throw new InvalidTrainOperationException("The train is empty.");
        Bogie b = consist.removeFirst();
        ids.remove(b.id());
        return b;
    }

    public Bogie removeLast() throws InvalidTrainOperationException {
        if (consist.isEmpty()) throw new InvalidTrainOperationException("The train is empty.");
        Bogie b = consist.removeLast();
        ids.remove(b.id());
        return b;
    }

    public Bogie removeById(String id) throws InvalidTrainOperationException {
        String key = id == null ? "" : id.trim().toUpperCase();
        Iterator<Bogie> it = consist.iterator();
        while (it.hasNext()) {
            Bogie b = it.next();
            if (b.id().equals(key)) {
                it.remove();
                ids.remove(key);
                return b;
            }
        }
        throw new InvalidTrainOperationException("No bogie with ID " + key + ".");
    }

    private void checkNewBogie(Bogie b) throws InvalidTrainOperationException {
        if (b == null) throw new InvalidTrainOperationException("Bogie is required.");
        if (ids.contains(b.id())) {
            throw new InvalidTrainOperationException("Bogie ID " + b.id() + " is already in the train.");
        }
    }

    // ---- UC1, UC2, UC3: inspect ---------------------------------------------------

    public int size() { return consist.size(); }

    public boolean contains(String id) {
        return id != null && ids.contains(id.trim().toUpperCase());
    }

    public List<Bogie> getBogies() { return new ArrayList<>(consist); }

    public Set<String> bogieIds() { return Collections.unmodifiableSet(ids); }

    public List<Bogie> passengerBogies() {
        List<Bogie> result = new ArrayList<>();
        for (Bogie b : consist) if (b.type().isPassenger()) result.add(b);
        return result;
    }

    public int totalCapacity() {
        int total = 0;
        for (Bogie b : consist) total += b.capacity();
        return total;
    }

    // ---- UC5: formation -----------------------------------------------------------

    /** Distinct bogie types in the order they first appear along the train. */
    public Set<BogieType> formation() {
        Set<BogieType> f = new LinkedHashSet<>();
        for (Bogie b : consist) f.add(b.type());
        return f;
    }

    // ---- UC6: capacity map --------------------------------------------------------

    /** Total seats per passenger bogie type, in enum order. */
    public Map<BogieType, Integer> capacityByType() {
        Map<BogieType, Integer> map = new EnumMap<>(BogieType.class);
        for (Bogie b : consist) {
            if (b.type().isPassenger()) map.merge(b.type(), b.capacity(), Integer::sum);
        }
        return map;
    }

    // ---- UC7: sorting -------------------------------------------------------------

    /** A sorted copy by capacity (ties broken by ID); the train itself keeps its order. */
    public List<Bogie> sortedByCapacity(boolean ascending) {
        List<Bogie> copy = new ArrayList<>(consist);
        Comparator<Bogie> byCapacity = Comparator.comparingInt(Bogie::capacity).thenComparing(Bogie::id);
        copy.sort(ascending ? byCapacity : byCapacity.reversed());
        return copy;
    }

    // ---- output -------------------------------------------------------------------

    public void printSummary() {
        System.out.println("Train consist (" + consist.size() + " bogies, "
                + totalCapacity() + " seats):");
        if (consist.isEmpty()) {
            System.out.println("  (empty)");
            return;
        }
        int pos = 1;
        for (Bogie b : consist) System.out.println("  " + pos++ + ". " + b);
    }
}
