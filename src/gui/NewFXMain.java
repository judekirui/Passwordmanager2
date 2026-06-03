package gui;

import javasecurity.repository.AuthOperationImpl;
import javasecurity.repository.AuthOperations;
import javasecurity.repository.DBConnection;
import javasecurity.repository.DBOperationImpl;
import javasecurity.repository.DBOperations;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class NewFXMain extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        DBConnection dbConnection   = new DBConnection();
        DBOperations dbOperations   = new DBOperationImpl(dbConnection);
        AuthOperations authOperations = new AuthOperationImpl(dbConnection);

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/login.fxml"));
        Parent root = loader.load();

        LoginController loginController = loader.getController();
        loginController.setDependencies(authOperations, dbOperations);

        stage.setTitle("Password Manager — Login");
        stage.setScene(new Scene(root, 400, 340));
        stage.setResizable(false);
        stage.show();
    }

    public static void main(String[]args) {
        launch(args);
    }
    
}
