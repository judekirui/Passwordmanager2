package database;

import model.passwords;
import model.User;
import java.util.List;

/**
 * DBOSelect - Contract for all SELECT database operations.
 *
 * Mirrors database2's DBOSelect pattern: one interface per SQL verb.
 * Covers both password queries and user authentication (both are SELECTs).
 *
 * ISP: Classes that only read data depend only on this interface,
 *      not on insert / update / delete operations.
 */
public interface DBOSelect {

    /** Returns all password entries for the given user, ordered by website. */
    List<passwords> getAllPasswords(int userId);

    /** Returns entries whose website contains the keyword (case-insensitive). */
    List<passwords> searchPasswords(int userId, String keyword);

    /**
     * Validates credentials and returns the matching User.
     * @return the User object, or null if credentials are invalid.
     */
    User loginUser(String username, String password);
}
