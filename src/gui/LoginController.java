package gui;

import database.DBOperations;
import model.User;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

public class LoginController implements Initializable {

    @FXML private TextField     usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label         errorLabel;

    private DBOperations dbOperations;
    private User         loggedInUser;

    // FIX: Removed non-existent AuthOperations parameter — login is handled
    //      via DBOperations.loginUser() which returns the User (or null).
    public void setDependencies(DBOperations dbOperations) {
        this.dbOperations = dbOperations;
    }

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
    }

    @FXML
    public void onLoginButtonClick() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Username and password are required.");
            return;
        }

        // FIX: Replace authOperations.verifyLogin() with dbOperations.loginUser()
        //      which returns the matching User object, or null on failure.
        loggedInUser = dbOperations.loginUser(username, password);
        if (loggedInUser != null) {
            openMainScreen();
        } else {
            errorLabel.setText("Invalid username or password.");
            passwordField.clear();
        }
    }

    private void openMainScreen() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/main.fxml"));
            Parent root = loader.load();

            FXMLController controller = loader.getController();
            // FIX: Pass loggedInUser.getId() so FXMLController knows whose
            //      passwords to load (initializeWithDependencies requires two args).
            controller.initializeWithDependencies(dbOperations, loggedInUser.getId());

            Stage stage = (Stage) usernameField.getScene().getWindow();
            stage.setScene(new Scene(root, 820, 640));
            stage.setTitle("Password Manager");
            stage.setResizable(true);
            stage.show();
        } catch (IOException e) {
            errorLabel.setText("Error loading main screen.");
            e.printStackTrace();
        }
    }
}
