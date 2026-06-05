package main;

import database.DBOperations;
import gui.LoginView;
import utils.IPasswordStrengthChecker;
import utils.PasswordStrengthChecker;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * MainApp - Application entry point.
 *
 * CHANGE FROM PREVIOUS VERSION:
 *   Before: created PasswordDAOImpl + UserDAOImpl separately and injected
 *           them as IPasswordDAO / IUserDAO into each view.
 *   After:  creates a single DBOperations instance (the facade) and passes
 *           it to LoginView, which hands it to every subsequent view.
 *
 * DBOperationsImpl is never instantiated here; DBOperations wraps it
 * internally — callers only ever import database.DBOperations.
 */
public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {

        // Single facade object covers all DB operations (passwords + users)
        DBOperations dbOps = new DBOperations();

        // Strength checker unchanged
        IPasswordStrengthChecker strengthChecker = new PasswordStrengthChecker();

        LoginView loginView = new LoginView(dbOps, strengthChecker);
        loginView.start(primaryStage);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
