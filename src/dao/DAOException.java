package dao;

/**
 * DAOException – unchecked runtime exception wrapping SQL exceptions
 * from the DAO layer.
 *
 * Using a custom exception keeps the service/UI layer decoupled from
 * java.sql.SQLException.
 */
public class DAOException extends Exception {

    private static final long serialVersionUID = 1L;

    public DAOException(String message) {
        super(message);
    }

    public DAOException(String message, Throwable cause) {
        super(message, cause);
    }
}
