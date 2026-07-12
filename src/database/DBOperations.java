package database;

import model.passwords;
import model.User;
import java.util.List;

public class DBOperations {

    //SELECT operations 

    public List<passwords> getAllPasswords(int userId) {
        PasswordDAO dbo = new PasswordDAOImpl();
        return dbo.getAllPasswords(userId);
    }

    public List<passwords> searchPasswords(int userId, String keyword) {
        PasswordDAO dbo = new PasswordDAOImpl();
        return dbo.searchPasswords(userId, keyword);
    }

    public User loginUser(String username, String password) {
        UserDAO dbo = new UserDAOImpl();
        return dbo.loginUser(username, password);
    }

    //INSERT operations 

    public boolean addPassword(passwords entry) {
        PasswordDAO dbo = new PasswordDAOImpl();
        return dbo.addPassword(entry);
    }

    public boolean registerUser(String username, String password) {
        UserDAO dbo = new UserDAOImpl();
        return dbo.registerUser(username, password);
    }

    //UPDATE operations 

    public boolean updatePassword(passwords entry) {
        PasswordDAO dbo = new PasswordDAOImpl();
        return dbo.updatePassword(entry);
    }

    //DELETE operations 

    public boolean deletePassword(int id, int userId) {
        PasswordDAO dbo = new PasswordDAOImpl();
        return dbo.deletePassword(id, userId);
    }
}
