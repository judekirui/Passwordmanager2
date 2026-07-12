package database;

import java.sql.*;
import model.User;

public class UserDAOImpl implements UserDAO {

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
        } catch (SQLException e) {
            System.out.println("loginUser failed: " + e.getMessage());
        }
        return null;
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
            return rows > 0;
        } catch (SQLException e) {
            System.out.println("registerUser failed: " + e.getMessage());
            return false;
        }
    }
}