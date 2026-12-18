/** Thrown when an operation would break a train rule (duplicate ID, bad position, empty train...). */
public class InvalidTrainOperationException extends Exception {
    private static final long serialVersionUID = 1L;

    public InvalidTrainOperationException(String message) {
        super(message);
    }
}
