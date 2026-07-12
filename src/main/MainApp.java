package main;

import database.DBOperations;
import gui.LoginView;
import utils.IPasswordStrengthChecker;
import utils.PasswordStrengthChecker;
import javafx.application.Application;
import javafx.stage.Stage;


public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {

        DBOperations dbOps = new DBOperations();

        IPasswordStrengthChecker strengthChecker = new PasswordStrengthChecker();

        LoginView loginView = new LoginView(dbOps, strengthChecker);
        loginView.start(primaryStage);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
