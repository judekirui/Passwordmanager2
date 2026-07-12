package database;

import model.User;

public interface UserDAO {
    User loginUser(String username, String password);
    boolean registerUser(String username, String password);
}