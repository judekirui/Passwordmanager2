package gui;

import database.DBOperations;
import utils.AlertHelper;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

/**
 * RegisterView - Account creation screen.
 *
 * CHANGE FROM PREVIOUS VERSION:
 *   Before: received IUserDAO.
 *   After:  receives DBOperations facade.
 *
 * Constructor signature:
 *   Before: RegisterView(IUserDAO)
 *   After:  RegisterView(DBOperations)
 *
 * Method call changes:
 *   userDAO.register(...)  →  dbOps.registerUser(...)
 */
public class RegisterView {

    // CHANGED: DBOperations replaces IUserDAO
    private final DBOperations dbOps;

    private TextField     usernameField;
    private PasswordField passwordField;
    private PasswordField confirmField;

    public RegisterView(DBOperations dbOps) {
        this.dbOps = dbOps;
    }

    public void start(final Stage stage) {
        stage.setTitle("Create New Account");

        Label titleLabel = new Label("CREATE ACCOUNT");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 22));
        titleLabel.setStyle("-fx-text-fill: #2c3e50;");

        Label subtitleLabel = new Label("Fill in the details below");
        subtitleLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 13));
        subtitleLabel.setStyle("-fx-text-fill: #7f8c8d;");

        usernameField = new TextField();
        usernameField.setPromptText("Choose a username");
        usernameField.setPrefWidth(300);
        usernameField.setStyle(
            "-fx-background-radius: 5; -fx-border-radius: 5; " +
            "-fx-padding: 12; -fx-border-color: #dcdcdc;");

        passwordField = new PasswordField();
        passwordField.setPromptText("Choose a password");
        passwordField.setPrefWidth(300);
        passwordField.setStyle(
            "-fx-background-radius: 5; -fx-border-radius: 5; " +
            "-fx-padding: 12; -fx-border-color: #dcdcdc;");

        confirmField = new PasswordField();
        confirmField.setPromptText("Confirm your password");
        confirmField.setPrefWidth(300);
        confirmField.setStyle(
            "-fx-background-radius: 5; -fx-border-radius: 5; " +
            "-fx-padding: 12; -fx-border-color: #dcdcdc;");

        Button registerBtn = new Button("REGISTER");
        registerBtn.setStyle(
            "-fx-background-color: #27ae60; -fx-text-fill: white; " +
            "-fx-font-size: 14px; -fx-font-weight: bold; " +
            "-fx-background-radius: 5; -fx-padding: 12 30 12 30;");
        registerBtn.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                handleRegister(stage);
            }
        });

        Button cancelBtn = new Button("CANCEL");
        cancelBtn.setStyle(
            "-fx-background-color: #95a5a6; -fx-text-fill: white; " +
            "-fx-font-size: 14px; -fx-font-weight: bold; " +
            "-fx-background-radius: 5; -fx-padding: 12 30 12 30;");
        cancelBtn.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                stage.close();
            }
        });

        VBox formBox = new VBox(15);
        formBox.getChildren().addAll(
            usernameField, passwordField, confirmField, registerBtn, cancelBtn);

        VBox card = new VBox(20);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(40));
        card.setStyle(
            "-fx-background-color: white; -fx-background-radius: 10; " +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 5);");
        card.getChildren().addAll(titleLabel, subtitleLabel, formBox);

        StackPane root = new StackPane(card);
        root.setStyle("-fx-background-color: #f0f2f5;");

        Scene scene = new Scene(root, 450, 500);
        stage.setScene(scene);
        stage.show();
    }

    // ----------------------------------------------------------------
    // Private actions
    // ----------------------------------------------------------------

    private void handleRegister(Stage stage) {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        String confirm  = confirmField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            AlertHelper.showWarning("Empty Fields", "Please fill all fields");
            return;
        }
        if (!password.equals(confirm)) {
            AlertHelper.showWarning("Password Mismatch", "Passwords do not match");
            return;
        }
        if (password.length() < 4) {
            AlertHelper.showWarning("Weak Password", "Password must be at least 4 characters");
            return;
        }

        // CHANGED: dbOps.registerUser() replaces userDAO.register()
        boolean success = dbOps.registerUser(username, password);

        if (success) {
            AlertHelper.showInfo("Success", "Account created! You can now login.");
            stage.close();
        } else {
            AlertHelper.showError("Registration Failed",
                "Username already exists. Choose another.");
        }
    }
}
