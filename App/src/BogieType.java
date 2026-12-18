/** Kinds of bogies in a train, with seating capacity (UC6). Non-passenger bogies hold 0. */
public enum BogieType {
    ENGINE("Engine", 0),
    GUARD("Guard", 0),
    CARGO("Cargo", 0),
    PANTRY("Pantry Car", 0),
    SLEEPER("Sleeper", 72),
    AC_CHAIR("AC Chair", 60),
    FIRST_CLASS("First Class", 40);

    private final String label;
    private final int capacity;

    BogieType(String label, int capacity) {
        this.label = label;
        this.capacity = capacity;
    }

    public String getLabel() { return label; }
    public int getCapacity() { return capacity; }
    public boolean isPassenger() { return capacity > 0; }

    /** Case-insensitive lookup ("sleeper", "AC Chair", "ac_chair"). Returns null if unknown. */
    public static BogieType parse(String text) {
        if (text == null) return null;
        String t = text.trim();
        for (BogieType b : values()) {
            if (b.label.equalsIgnoreCase(t) || b.name().equalsIgnoreCase(t.replace(' ', '_'))) {
                return b;
            }
        }
        return null;
    }

    @Override
    public String toString() { return label; }
}
