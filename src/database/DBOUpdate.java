package database;

import model.passwords;

/**
 * DBOUpdate - Contract for all UPDATE database operations.
 *
 * Mirrors database2's DBOUpdate pattern.
 *
 * ISP: Classes that only modify existing rows depend only on this interface.
 */
public interface DBOUpdate {

    /**
     * Updates an existing password entry matched by id and userId.
     * @return true if exactly one row was updated.
     */
    boolean updatePassword(passwords entry);
}
