package database;

/**
 * DBODelete - Contract for all DELETE database operations.
 *
 * Mirrors database2's DBODelete pattern.
 *
 * ISP: Classes that only remove rows depend only on this interface.
 */
public interface DBODelete {

    /**
     * Deletes the password entry with the given id,
     * verifying ownership with userId.
     * @return true if exactly one row was deleted.
     */
    boolean deletePassword(int id, int userId);
}
