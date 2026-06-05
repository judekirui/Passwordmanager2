package gui;

import database.DBOperations;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class NewFXMain extends Application {

    @Override
    public void start(Stage stage) throws Exception {
        // FIX: Removed non-existent DBOperationImpl, DBConnection, AuthOperationImpl,
        //      and AuthOperations. DBOperations is the facade — it creates its own
        //      DBConnection internally per method call, so the caller just does new DBOperations().
        DBOperations dbOperations = new DBOperations();

        FXMLLoader loader = new FXMLLoader(getClass().getResource("/login.fxml"));
        Parent root = loader.load();

        LoginController loginController = loader.getController();
        // FIX: setDependencies now takes only DBOperations (AuthOperations removed).
        loginController.setDependencies(dbOperations);

        stage.setTitle("Password Manager — Login");
        stage.setScene(new Scene(root, 400, 340));
        stage.setResizable(false);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }

}
