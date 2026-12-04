package smarthealth.exception;

/**
 * Checked exception untuk menandakan input atau aturan domain kesehatan tidak valid.
 */
public class DataKesehatanTidakValidException extends Exception {

    public DataKesehatanTidakValidException(String message) {
        super(message);
    }

    public DataKesehatanTidakValidException(String message, Throwable cause) {
        super(message, cause);
    }
}
