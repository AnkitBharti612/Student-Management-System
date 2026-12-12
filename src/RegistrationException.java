// Custom Exception class to handle errors during course registration, addition, or validation
public class RegistrationException extends Exception {
    // Constructor accepting an error message
    public RegistrationException(String message) {
        super(message);
    }
}
