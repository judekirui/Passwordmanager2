package gui;

import javasecurity.model.Password;
import javasecurity.repository.DBOperations;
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

    @FXML private TextField                      websiteField;
    @FXML private TextField                      usernameField;
    @FXML private PasswordField                  passwordField;
    @FXML private TableView<Password>            passwordTable;
    @FXML private TableColumn<Password, Integer> idColumn;
    @FXML private TableColumn<Password, String>  websiteColumn;
    @FXML private TableColumn<Password, String>  usernameColumn;
    @FXML private TableColumn<Password, String>  passwordColumn;
    @FXML private Label                          statusLabel;

    private DBOperations dbOps;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        idColumn.setCellValueFactory(new PropertyValueFactory<>("id"));
        websiteColumn.setCellValueFactory(new PropertyValueFactory<>("website"));
        usernameColumn.setCellValueFactory(new PropertyValueFactory<>("username"));
        passwordColumn.setCellValueFactory(new PropertyValueFactory<>("password"));

        passwordTable.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> {
                    if (newValue != null) {
                        websiteField.setText(newValue.getWebsite());
                        usernameField.setText(newValue.getUsername());
                        passwordField.setText(newValue.getPassword());
                    }
                }
        );
    }

    public void initializeWithDependencies(DBOperations dbOperations) {
        this.dbOps = dbOperations;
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

        Password p = new Password(0, website, username, password);
        if (dbOps.savePassword(p)) {
            statusLabel.setText("Password saved successfully.");
            refreshTable();
            clearFields();
        } else {
            statusLabel.setText("Failed to save password.");
        }
    }

    @FXML
    public void onUpdateButtonClick() {
        Password selected = passwordTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setText("Select a record to update.");
            return;
        }

        selected.setWebsite(websiteField.getText().trim());
        selected.setUsername(usernameField.getText().trim());
        selected.setPassword(passwordField.getText().trim());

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
        Password selected = passwordTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            statusLabel.setText("Select a record to delete.");
            return;
        }

        if (dbOps.deletePassword(selected.getId())) {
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
        ObservableList<Password> data =
                FXCollections.observableArrayList(dbOps.getAllPasswords());
        passwordTable.setItems(data);
    }

    private void clearFields() {
        websiteField.clear();
        usernameField.clear();
        passwordField.clear();
        passwordTable.getSelectionModel().clearSelection();
    }
}
