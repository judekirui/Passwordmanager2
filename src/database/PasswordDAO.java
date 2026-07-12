package database;

import model.passwords;
import java.util.List;

public interface PasswordDAO {
    List<passwords> getAllPasswords(int userId);
    List<passwords> searchPasswords(int userId, String keyword);
    boolean addPassword(passwords entry);
    boolean updatePassword(passwords entry);
    boolean deletePassword(int id, int userId);
}