package database;

import model.passwords;

/**
 * DBOInsert - Contract for all INSERT database operations.
 *
 * Mirrors database2's DBOInsert pattern.
 * Covers both saving a new password entry and registering a new user
 * (both are INSERT statements).
 *
 * ISP: Classes that only write new rows depend only on this interface.
 */
public interface DBOInsert {

    /**
     * Inserts a new password entry.
     * @return true if the row was created successfully.
     */
    boolean addPassword(passwords entry);

    /**
     * Creates a new user account.
     * @return true if the account was created; false if the username already exists.
     */
    boolean registerUser(String username, String password);
}
