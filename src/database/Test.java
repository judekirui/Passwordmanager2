package database;

import java.sql.Connection;

public class Test {
    
    public static void main(String[] args) {
        System.out.println("Attemping to connect to the database...");
        
        Connection con = DBConnection.getConnection();
        
        if (con != null) {
            System.out.println("Success! Test passed.");
            DBConnection.closeConnection(); 
        } else {
            System.out.println("Failure: Connection could not be established.");
        }
    }
}
