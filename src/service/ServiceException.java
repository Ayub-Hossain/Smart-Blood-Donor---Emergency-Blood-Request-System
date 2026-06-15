package service;

/**
 * ServiceException – checked exception thrown by the service layer.
 *
 * Wraps both validation errors and DAO errors into a single
 * exception type for the UI layer to handle uniformly.
 */
public class ServiceException extends Exception {

    private static final long serialVersionUID = 1L;

    public ServiceException(String message) {
        super(message);
    }

    public ServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
