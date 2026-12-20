package exception;

/**
 * Custom checked exception thrown when attempting to add or update
 * a student with a duplicate ID or email address.
 */
public class DuplicateStudentException extends Exception {

    public DuplicateStudentException(String message) {
        super(message);
    }
}
