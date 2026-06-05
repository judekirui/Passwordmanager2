package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class dbConnection {

    // 1. Define your database credentials and URL
    // Change the URL prefix depending on your DB (e.g., jdbc:postgresql, jdbc:oracle, etc.)
    private static final String URL = "jdbc:postgresql://localhost:5433/postgre";
    private static final String USER = "postgre";
    private static final String PASSWORD = "admin123";

    public static void main(String[] args) {
        System.out.println("🔄 Attempting to connect to the database...");

        // 2. Establish the connection inside a try-with-resources block
        try (Connection connection = DriverManager.getConnection(URL, USER, PASSWORD)) {
            
            if (connection != null && !connection.isClosed()) {
                System.out.println("🎉 Success! Connected to the database successfully.");
                
                // Optional: Print database details to confirm you're where you think you are
                System.out.println("Connected to: " + connection.getMetaData().getDatabaseProductName());
                System.out.println("Version: " + connection.getMetaData().getDatabaseProductVersion());
            } else {
                System.out.println("❌ Failed to make connection.");
            }

        } catch (SQLException e) {
            System.err.println("❌ Connection failed! See error details below:");
            System.err.println("SQLState: " + e.getSQLState());
            System.err.println("Error Code: " + e.getErrorCode());
            System.err.println("Message: " + e.getMessage());
            e.printStackTrace();
        }
    }
}