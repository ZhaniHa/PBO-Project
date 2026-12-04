package smarthealth.exception;

/**
 * Checked exception untuk membungkus kesalahan operasi database JDBC.
 */
public class DatabaseOperationException extends Exception {

    public DatabaseOperationException(String message) {
        super(message);
    }

    public DatabaseOperationException(String message, Throwable cause) {
        super(message, cause);
    }
}
