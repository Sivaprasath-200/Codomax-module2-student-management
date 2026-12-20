package exception;

/**
 * Custom checked exception thrown when a requested student record
 * cannot be found in the system.
 */
public class StudentNotFoundException extends Exception {

    public StudentNotFoundException(String message) {
        super(message);
    }

    public StudentNotFoundException(int id) {
        super("Student with ID " + id + " was not found.");
    }
}
