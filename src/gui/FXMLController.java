package gui;

import database.DBOperations;
import model.passwords;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.net.URL;
import java.util.ResourceBundle;

public class FXMLController implements Initializable {

    @FXML private TextField            websiteField;
    @FXML private TextField            usernameField;
    @FXML private PasswordField        passwordField;
    @FXML private TableView<passwords>  passwordTable;
    @FXML private TableColumn<passwords, Integer> idColumn;
    @FXML private TableColumn<passwords, String>  websiteColumn;
    @FXML private TableColumn<passwords, String>  usernameColumn;
    @FXML private TableColumn<passwords, String>  passwordColumn;
    @FXML private Label                statusLabel;

    private DBOperations dbOps;
    
    // Add a variable to hold the currently logged-in user's ID
    private int currentUserId;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        websiteColumn.setCellValueFactory(new PropertyValueFactory<>("website"));
        usernameColumn.setCellValueFactory(new PropertyValueFactory<>("siteUsername"));
        passwordColumn.setCellValueFactory(new PropertyValueFactory<>("sitePassword"));

        passwordTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> {
                    if (newValue != null) {
                        websiteField.setText(newValue.getWebsite());
                        usernameField.setText(newValue.getSiteUsername());
                        passwordField.setText(newValue.getSitePassword());
                    }
                }
        );
    }

    public void initializeWithDependencies(DBOperations dbOperations, int userId) {
        this.dbOps = dbOperations;
        this.currentUserId = userId;
        refreshTable();
    }

    @FXML
    public void onSaveButtonClick() {
        String website  = websiteField.getText().trim();
        String username = usernameField.getText().trim();
        String password = passwordField.getText().trim();

        if (website.isEmpty() || username.isEmpty() || password.isEmpty()) {
            statusLabel.setText("All fields are required.");
            return;
        }

        // Use the 5-arg constructor (no id) for new entries — the DB assigns the id
        passwords p = new passwords(currentUserId, website, username, password, "");
        
        if (dbOps.addPassword(p)) {
            statusLabel.setText("Password saved successfully.");
            refreshTable();
            clearFields();
        } else {
            statusLabel.setText("Failed to save password.");
        }
    }

    @FXML
    public void onUpdateButtonClick() {
        passwords selected = passwordTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setText("Select a record to update.");
            return;
        }

        selected.setWebsite(websiteField.getText().trim());
        selected.setSiteUsername(usernameField.getText().trim());
        selected.setSitePassword(passwordField.getText().trim());

        if (dbOps.updatePassword(selected)) {
            statusLabel.setText("Password updated successfully.");
            refreshTable();
            clearFields();
        } else {
            statusLabel.setText("Failed to update password.");
        }
    }

    @FXML
    public void onDeleteButtonClick() {
        passwords selected = passwordTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setText("Select a record to delete.");
            return;
        }

        // FIX: deletePassword requires both the password ID and the user ID
        if (dbOps.deletePassword(selected.getId(), currentUserId)) {
            statusLabel.setText("Password deleted successfully.");
            refreshTable();
            clearFields();
        } else {
            statusLabel.setText("Failed to delete password.");
        }
    }

    @FXML
    public void onClearButtonClick() {
        clearFields();
        statusLabel.setText("");
    }

    public void refreshTable() {
        // FIX: getAllPasswords requires the userId to know whose passwords to fetch
        ObservableList<passwords> data =
                FXCollections.observableArrayList(dbOps.getAllPasswords(currentUserId));
        passwordTable.setItems(data);
    }

    private void clearFields() {
        websiteField.clear();
        usernameField.clear();
        passwordField.clear();
        passwordTable.getSelectionModel().clearSelection();
    }
}