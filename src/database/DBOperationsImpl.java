package database;

import java.sql.Connection;
import model.passwords;
import model.User;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * DBOperationsImpl - Concrete JDBC implementation of all four operation interfaces.
 *
 * Mirrors database2's DBOperationsImpl pattern exactly:
 *  - Implements DBOSelect, DBOInsert, DBOUpdate, DBODelete in one class
 *  - Creates a new DBConnection() per method call (matches lecture style)
 *  - Uses dbc.con directly (the public field on DBConnection)
 *  - Closes dbc.con inside the try block (not in a finally, matching database2)
 *
 * MERGED from: PasswordDAOImpl + UserDAOImpl (both concrete classes collapsed here)
 *
 * SRP: Responsible for all password-manager SQL execution.
 * LSP: Fully satisfies every interface contract it implements.
 */
public class DBOperationsImpl implements DBOSelect, DBOInsert, DBOUpdate, DBODelete {

    // ----------------------------------------------------------------
    // DBOSelect
    // ----------------------------------------------------------------

    @Override
    public List<passwords> getAllPasswords(int userId) {
        Connection con = DBConnection.getConnection();
        List<passwords> entries = new ArrayList<passwords>();
        try {
            String query = "SELECT * FROM passwords WHERE user_id = ? ORDER BY website";
            PreparedStatement pst = con.prepareStatement(query);
            pst.setInt(1, userId);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                entries.add(buildEntry(rs));
            }
            con.close();
        } catch (SQLException sqlee) {
            System.out.println("getAllPasswords failed: " + sqlee.getMessage());
        }
        return entries;
    }

    @Override
    public List<passwords> searchPasswords(int userId, String keyword) {
        Connection con = DBConnection.getConnection();
        List<passwords> entries = new ArrayList<passwords>();
        try {
            String query = "SELECT * FROM passwords WHERE user_id = ? AND website ILIKE ?";
            PreparedStatement pst = con.prepareStatement(query);
            pst.setInt(1, userId);
            pst.setString(2, "%" + keyword + "%");
            ResultSet rs = pst.executeQuery();
            while (rs.next()) {
                entries.add(buildEntry(rs));
            }
            con.close();
        } catch (SQLException sqlee) {
            System.out.println("searchPasswords failed: " + sqlee.getMessage());
        }
        return entries;
    }

    @Override
    public User loginUser(String username, String password) {
        Connection con = DBConnection.getConnection();
        try {
            String query = "SELECT * FROM users WHERE username = ? AND password = ?";
            PreparedStatement pst = con.prepareStatement(query);
            pst.setString(1, username);
            pst.setString(2, password);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                User user = new User(rs.getInt("id"), rs.getString("username"));
                con.close();
                return user;
            }
            con.close();
        } catch (SQLException sqlee) {
            System.out.println("loginUser failed: " + sqlee.getMessage());
        }
        return null;
    }

    // ----------------------------------------------------------------
    // DBOInsert
    // ----------------------------------------------------------------

    @Override
    public boolean addPassword(passwords entry) {
        Connection con = DBConnection.getConnection();
        try {
            String query = "INSERT INTO passwords "
                         + "(user_id, website, site_username, site_password, notes) "
                         + "VALUES (?, ?, ?, ?, ?)";
            PreparedStatement pst = con.prepareStatement(query);
            pst.setInt(1,    entry.getUserId());
            pst.setString(2, entry.getWebsite());
            pst.setString(3, entry.getSiteUsername());
            pst.setString(4, entry.getSitePassword());
            pst.setString(5, entry.getNotes());
            int rows = pst.executeUpdate();
            con.close();
            if (rows > 0) {
                System.out.println("New password entry created");
                return true;
            }
        } catch (SQLException sqlee) {
            System.out.println("addPassword failed: " + sqlee.getMessage());
        }
        return false;
    }

    @Override
    public boolean registerUser(String username, String password) {
        Connection con = DBConnection.getConnection();
        try {
            String query = "INSERT INTO users (username, password) VALUES (?, ?)";
            PreparedStatement pst = con.prepareStatement(query);
            pst.setString(1, username);
            pst.setString(2, password);
            int rows = pst.executeUpdate();
            con.close();
            if (rows > 0) {
                System.out.println("New user account created");
                return true;
            }
        } catch (SQLException sqlee) {
            System.out.println("registerUser failed: " + sqlee.getMessage());
        }
        return false;
    }

    // ----------------------------------------------------------------
    // DBOUpdate
    // ----------------------------------------------------------------

    @Override
    public boolean updatePassword(passwords entry) {
        Connection con = DBConnection.getConnection();
        try {
            String query = "UPDATE passwords "
                         + "SET website = ?, site_username = ?, site_password = ?, notes = ? "
                         + "WHERE id = ? AND user_id = ?";
            PreparedStatement pst = con.prepareStatement(query);
            pst.setString(1, entry.getWebsite());
            pst.setString(2, entry.getSiteUsername());
            pst.setString(3, entry.getSitePassword());
            pst.setString(4, entry.getNotes());
            pst.setInt(5,    entry.getId());
            pst.setInt(6,    entry.getUserId());
            int rows = pst.executeUpdate();
            con.close();
            if (rows > 0) {
                System.out.println("Password entry updated successfully");
                return true;
            } else {
                System.out.println("Update failed: entry not found");
            }
        } catch (SQLException sqlee) {
            System.out.println("updatePassword failed: " + sqlee.getMessage());
        }
        return false;
    }

    // ----------------------------------------------------------------
    // DBODelete
    // ----------------------------------------------------------------

    @Override
    public boolean deletePassword(int id, int userId) {
        Connection con = DBConnection.getConnection();
        try {
            String query = "DELETE FROM passwords WHERE id = ? AND user_id = ?";
            PreparedStatement pst = con.prepareStatement(query);
            pst.setInt(1, id);
            pst.setInt(2, userId);
            int rows = pst.executeUpdate();
            con.close();
            if (rows > 0) {
                System.out.println("Password entry deleted successfully");
                return true;
            } else {
                System.out.println("Deletion failed: entry not found");
            }
        } catch (SQLException sqlee) {
            System.out.println("deletePassword failed: " + sqlee.getMessage());
        }
        return false;
    }

    // ----------------------------------------------------------------
    // Private helper  (SRP: row-mapping stays in one place)
    // ----------------------------------------------------------------

    private passwords buildEntry(ResultSet rs) throws SQLException {
        return new passwords(
            rs.getInt("id"),
            rs.getInt("user_id"),
            rs.getString("website"),
            rs.getString("site_username"),
            rs.getString("site_password"),
            rs.getString("notes")
        );
    }
}
