package database;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DBOperationsImpl implements DBOSelect, DBOInsert, DBOUpdate, DBODelete {
    
    @Override
    public void selectOperation(String id) { 
         DBConnection dbc = new DBConnection();
        // Step 3 - 4: Create, Prepare and Execute Statement, close con
        try {
            String query = "SELECT * FROM students WHERE studentid = ?";
            PreparedStatement pst = dbc.con.prepareStatement(query);
            pst.setString(1, id);
            ResultSet rs = pst.executeQuery();
            while(rs.next()){
                String sid = rs.getString(1);
                String sname = rs.getString(2);
                String scourse = rs.getString(3);
                
                System.out.println(sid + " " + sname + " " + scourse);
            }
            dbc.con.close();
        } catch(SQLException sqlee) {
            System.out.println("operation failed: " + sqlee.getMessage());
        }
    }
    
    @Override
    public void insertOperation(String id, String name, String course) {    
         DBConnection dbc = new DBConnection();
        // Step 3 - 4: Create, Prepare and Execute Statement, close con
        try {
            String query = "INSERT INTO students (studentid, studentname, studentcourse) VALUES (?,?,?)";
            PreparedStatement pst = dbc.con.prepareStatement(query);
            pst.setString(1, id);
            pst.setString(2, name);
            pst.setString(3, course);
            boolean result = pst.execute();
            if(result == false) {
                System.out.println("new student account created");
            }
            dbc.con.close();
        } catch(SQLException sqlee) {
            System.out.println("operation failed: " + sqlee.getMessage());
        }
    }

    @Override
    public void updateOperation(String id, String name, String course) {
        DBConnection dbc = new DBConnection();
        try {
            // Update the student's name and course based on their ID
            String query = "UPDATE students SET studentname = ?, studentcourse = ? WHERE studentid = ?";
            PreparedStatement pst = dbc.con.prepareStatement(query);
            pst.setString(1, name);
            pst.setString(2, course);
            pst.setString(3, id);
            
            // executeUpdate returns the number of rows affected
            int rowsAffected = pst.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Student account updated successfully.");
            } else {
                System.out.println("Update failed: Student ID not found.");
            }
            dbc.con.close();
        } catch(SQLException sqlee) {
            System.out.println("operation failed: " + sqlee.getMessage());
        }
    }

    @Override
    public void deleteOperation(String id) {
        DBConnection dbc = new DBConnection();
        try {
            // Delete the student based on their ID
            String query = "DELETE FROM students WHERE studentid = ?";
            PreparedStatement pst = dbc.con.prepareStatement(query);
            pst.setString(1, id);
            
            // executeUpdate returns the number of rows affected
            int rowsAffected = pst.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("Student account deleted successfully.");
            } else {
                System.out.println("Deletion failed: Student ID not found.");
            }
            dbc.con.close();
        } catch(SQLException sqlee) {
            System.out.println("operation failed: " + sqlee.getMessage());
        }
    }
}