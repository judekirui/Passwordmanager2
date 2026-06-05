package gui;

import database.DBOperations;
import model.User;
import utils.AlertHelper;
import utils.IPasswordStrengthChecker;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

/**
 * LoginView - Login screen.
 *
 * CHANGE FROM PREVIOUS VERSION:
 *   Before: received IUserDAO + IPasswordDAO (two separate interface fields).
 *   After:  receives one DBOperations facade covering both.
 *
 * Constructor signature:
 *   Before: LoginView(IUserDAO, IPasswordDAO, IPasswordStrengthChecker)
 *   After:  LoginView(DBOperations, IPasswordStrengthChecker)
 *
 * Method call changes:
 *   userDAO.login(...)      →  dbOps.loginUser(...)
 */
public class LoginView {

    // CHANGED: single DBOperations facade replaces IUserDAO + IPasswordDAO
    private final DBOperations           dbOps;
    private final IPasswordStrengthChecker strengthChecker;

    private TextField     usernameField;
    private PasswordField passwordField;

    public LoginView(DBOperations dbOps, IPasswordStrengthChecker strengthChecker) {
        this.dbOps           = dbOps;
        this.strengthChecker = strengthChecker;
    }

    public void start(final Stage primaryStage) {
        primaryStage.setTitle("Password Manager - Login");

        Label titleLabel = new Label("PASSWORD MANAGER");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 24));
        titleLabel.setStyle("-fx-text-fill: #2c3e50;");

        Label subtitleLabel = new Label("Enter your credentials to continue");
        subtitleLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 13));
        subtitleLabel.setStyle("-fx-text-fill: #7f8c8d;");

        Label usernameLabel = new Label("Username");
        usernameLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 13));
        usernameField = new TextField();
        usernameField.setPromptText("Enter your username");
        usernameField.setPrefWidth(300);
        usernameField.setStyle(
            "-fx-background-radius: 5; -fx-border-radius: 5; " +
            "-fx-padding: 12; -fx-border-color: #dcdcdc;");

        Label passwordLabel = new Label("Password");
        passwordLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 13));
        passwordField = new PasswordField();
        passwordField.setPromptText("Enter your password");
        passwordField.setPrefWidth(300);
        passwordField.setStyle(
            "-fx-background-radius: 5; -fx-border-radius: 5; " +
            "-fx-padding: 12; -fx-border-color: #dcdcdc;");

        Button loginBtn = new Button("LOGIN");
        loginBtn.setStyle(
            "-fx-background-color: #3498db; -fx-text-fill: white; " +
            "-fx-font-size: 14px; -fx-font-weight: bold; " +
            "-fx-background-radius: 5; -fx-padding: 12 30 12 30;");
        loginBtn.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                handleLogin(primaryStage);
            }
        });

        Button registerBtn = new Button("Create New Account");
        registerBtn.setStyle(
            "-fx-background-color: transparent; " +
            "-fx-text-fill: #3498db; -fx-font-size: 12px;");
        registerBtn.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                openRegisterWindow();
            }
        });

        Label defaultHint = new Label("Default credentials: test / 1234");
        defaultHint.setFont(Font.font("Arial", FontWeight.NORMAL, 11));
        defaultHint.setStyle("-fx-text-fill: #95a5a6;");

        GridPane grid = new GridPane();
        grid.setAlignment(Pos.CENTER);
        grid.setHgap(10);
        grid.setVgap(15);
        grid.add(usernameLabel, 0, 0);
        grid.add(usernameField, 0, 1);
        grid.add(passwordLabel, 0, 2);
        grid.add(passwordField, 0, 3);
        grid.add(loginBtn,      0, 4);

        VBox card = new VBox(20);
        card.setAlignment(Pos.CENTER);
        card.setPadding(new Insets(40));
        card.setStyle(
            "-fx-background-color: white; -fx-background-radius: 10; " +
            "-fx-effect: dropshadow(gaussian, rgba(0,0,0,0.1), 10, 0, 0, 5);");
        card.getChildren().addAll(titleLabel, subtitleLabel, grid, registerBtn, defaultHint);

        StackPane root = new StackPane(card);
        root.setStyle("-fx-background-color: #f0f2f5;");

        Scene scene = new Scene(root, 500, 550);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    // ----------------------------------------------------------------
    // Private actions
    // ----------------------------------------------------------------

    private void handleLogin(Stage stage) {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            AlertHelper.showWarning("Empty Fields", "Please enter both username and password");
            return;
        }

        // CHANGED: dbOps.loginUser() replaces userDAO.login()
        User user = dbOps.loginUser(username, password);

        if (user != null) {
            AlertHelper.showInfo("Success", "Welcome " + username + "!");
            stage.close();
            // Pass the same dbOps facade to MainView
            MainView mainView = new MainView(dbOps, strengthChecker);
            mainView.start(new Stage(), user);
        } else {
            AlertHelper.showError("Login Failed", "Invalid username or password");
        }
    }

    private void openRegisterWindow() {
        Stage regStage = new Stage();
        // CHANGED: pass dbOps (not IUserDAO) to RegisterView
        RegisterView registerView = new RegisterView(dbOps);
        registerView.start(regStage);
    }
}
