package database;

import model.passwords;
import model.User;
import java.util.List;

/**
 * DBOperations - Facade that routes each call to a fresh DBOperationsImpl.
 *
 * Mirrors database2's DBOperations pattern exactly:
 *   - Each method creates a new DBOperationsImpl (typed as its specific interface)
 *   - The caller (GUI / MainApp) only ever talks to DBOperations
 *   - DBOperationsImpl is never imported or referenced outside this package
 *
 * This is the ONLY class the rest of the application (views, MainApp) should import
 * from the database package.
 */
public class DBOperations {

    // ---- SELECT operations ----

    public List<passwords> getAllPasswords(int userId) {
        DBOSelect dbo = new DBOperationsImpl();
        return dbo.getAllPasswords(userId);
    }

    public List<passwords> searchPasswords(int userId, String keyword) {
        DBOSelect dbo = new DBOperationsImpl();
        return dbo.searchPasswords(userId, keyword);
    }

    public User loginUser(String username, String password) {
        DBOSelect dbo = new DBOperationsImpl();
        return dbo.loginUser(username, password);
    }

    // ---- INSERT operations ----

    public boolean addPassword(passwords entry) {
        DBOInsert dbo = new DBOperationsImpl();
        return dbo.addPassword(entry);
    }

    public boolean registerUser(String username, String password) {
        DBOInsert dbo = new DBOperationsImpl();
        return dbo.registerUser(username, password);
    }

    // ---- UPDATE operations ----

    public boolean updatePassword(passwords entry) {
        DBOUpdate dbo = new DBOperationsImpl();
        return dbo.updatePassword(entry);
    }

    // ---- DELETE operations ----

    public boolean deletePassword(int id, int userId) {
        DBODelete dbo = new DBOperationsImpl();
        return dbo.deletePassword(id, userId);
    }
}
