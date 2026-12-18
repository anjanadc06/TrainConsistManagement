/** One bogie: a unique ID plus its type. Capacity comes from the type. */
public record Bogie(String id, BogieType type) {

    public Bogie {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("Bogie ID is required.");
        }
        if (type == null) {
            throw new IllegalArgumentException("Bogie type is required.");
        }
        id = id.trim().toUpperCase();
    }

    public int capacity() {
        return type.getCapacity();
    }

    @Override
    public String toString() {
        return id + " " + type.getLabel() + (type.isPassenger() ? " (" + capacity() + " seats)" : "");
    }
}
