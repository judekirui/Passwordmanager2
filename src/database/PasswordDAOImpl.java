package database;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.passwords;

public class PasswordDAOImpl implements PasswordDAO {

    @Override
    public List<passwords> getAllPasswords(int userId) {
        Connection con = DBConnection.getConnection();
        List<passwords> entries = new ArrayList<passwords>();
        try {
            String query = "SELECT * FROM passwords WHERE user_id = ? ORDER BY website";
            PreparedStatement pst = con.prepareStatement(query);
            pst.setInt(1, userId);
            ResultSet rs = pst.executeQuery();
            while (rs.next()) entries.add(buildEntry(rs));
            con.close();
        } catch (SQLException e) {
            System.out.println("getAllPasswords failed: " + e.getMessage());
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
            while (rs.next()) entries.add(buildEntry(rs));
            con.close();
        } catch (SQLException e) {
            System.out.println("searchPasswords failed: " + e.getMessage());
        }
        return entries;
    }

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
            return rows > 0;
        } catch (SQLException e) {
            System.out.println("addPassword failed: " + e.getMessage());
            return false;
        }
    }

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
            return rows > 0;
        } catch (SQLException e) {
            System.out.println("updatePassword failed: " + e.getMessage());
            return false;
        }
    }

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
            return rows > 0;
        } catch (SQLException e) {
            System.out.println("deletePassword failed: " + e.getMessage());
            return false;
        }
    }

    private passwords buildEntry(ResultSet rs) throws SQLException {
        return new passwords(
            rs.getInt("id"), rs.getInt("user_id"), rs.getString("website"),
            rs.getString("site_username"), rs.getString("site_password"), rs.getString("notes")
        );
    }
}