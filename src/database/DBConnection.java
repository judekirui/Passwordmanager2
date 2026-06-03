package database;

import java.sql.*;

public class DBConnection {
    
    Connection con = getConnection();
    String url = "";
    String user = "";
    String password = "";
    
    public Connection getConnection(){
        Connection connection = null;
        // Step 1: Load Driver
        try{
            Class.forName("org.postgresql.Driver");
            System.out.println("Driver loaded successfully");
        }catch(ClassNotFoundException cnfe){
            System.out.println("Driver loading failed: "+cnfe.getMessage());
        }
        // Step 2: Establish Connection
        try{
            connection = DriverManager.getConnection(url, user, password);
            System.out.println("Database connected successfully");
        }catch(SQLException sqlee){
            System.out.println("Connection failed: "+sqlee.getMessage());
        }
        
        return connection;
    }
    
    
}