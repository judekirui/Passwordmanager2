package gui;

import database.DBOperations;
import model.passwords;
import model.User;
import utils.AlertHelper;
import utils.IPasswordStrengthChecker;
import utils.PasswordGenerator;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableView;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;
import javafx.util.Callback;
import java.util.List;

/**
 * MainView - Primary screen showing the passwords table.
 *
 * CHANGE FROM PREVIOUS VERSION:
 *   Before: received IPasswordDAO + IUserDAO (two separate interface fields).
 *   After:  receives one DBOperations facade covering both.
 *
 * Constructor signature:
 *   Before: MainView(IPasswordDAO, IUserDAO, IPasswordStrengthChecker)
 *   After:  MainView(DBOperations, IPasswordStrengthChecker)
 *
 * Method call changes:
 *   passwordDAO.getAll(...)    →  dbOps.getAllPasswords(...)
 *   passwordDAO.search(...)    →  dbOps.searchPasswords(...)
 *   passwordDAO.delete(...)    →  dbOps.deletePassword(...)
 */
public class MainView {

    // CHANGED: single facade replaces IPasswordDAO + IUserDAO
    private final DBOperations             dbOps;
    private final IPasswordStrengthChecker strengthChecker;

    private TableView<passwords>      tableView;
    private ObservableList<passwords> passwordList;
    private User                          currentUser;
    private TextField                     searchField;
    private boolean                       passwordsVisible = false;

    public MainView(DBOperations dbOps, IPasswordStrengthChecker strengthChecker) {
        this.dbOps           = dbOps;
        this.strengthChecker = strengthChecker;
    }

    public void start(Stage stage, User user) {
        this.currentUser = user;
        stage.setTitle("Password Manager - " + user.getUsername());

        Label titleLabel = new Label("PASSWORD MANAGER");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 20));
        titleLabel.setStyle("-fx-text-fill: #2c3e50;");

        Label welcomeLabel = new Label("Welcome, " + user.getUsername());
        welcomeLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 14));
        welcomeLabel.setStyle("-fx-text-fill: #7f8c8d;");

        Separator separator = new Separator();

        // ---- Search bar ----
        searchField = new TextField();
        searchField.setPromptText("Search by website...");
        searchField.setPrefWidth(250);
        searchField.setStyle(
            "-fx-background-radius: 4; -fx-border-radius: 4; " +
            "-fx-padding: 8; -fx-border-color: #dcdcdc;");

        Button searchBtn = new Button("Search");
        searchBtn.setStyle(
            "-fx-background-color: #3498db; -fx-text-fill: white; " +
            "-fx-background-radius: 4; -fx-padding: 8 20 8 20;");
        searchBtn.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                searchPasswords();
            }
        });

        Button clearBtn = new Button("Clear");
        clearBtn.setStyle(
            "-fx-background-color: #95a5a6; -fx-text-fill: white; " +
            "-fx-background-radius: 4; -fx-padding: 8 20 8 20;");
        clearBtn.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                searchField.clear();
                loadPasswords();
            }
        });

        HBox searchBox = new HBox(10, searchField, searchBtn, clearBtn);

        // ---- Table columns (explicit generics - Java 6 style) ----
        TableColumn<passwords, Integer> idCol =
                new TableColumn<passwords, Integer>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<passwords, Integer>("id"));
        idCol.setPrefWidth(50);

        TableColumn<passwords, String> websiteCol =
                new TableColumn<passwords, String>("Website");
        websiteCol.setCellValueFactory(new PropertyValueFactory<passwords, String>("website"));
        websiteCol.setPrefWidth(220);

        TableColumn<passwords, String> usernameCol =
                new TableColumn<passwords, String>("Username");
        usernameCol.setCellValueFactory(new PropertyValueFactory<passwords, String>("siteUsername"));
        usernameCol.setPrefWidth(180);

        TableColumn<passwords, String> passwordCol =
                new TableColumn<passwords, String>("Password");
        passwordCol.setCellValueFactory(new PropertyValueFactory<passwords, String>("sitePassword"));
        passwordCol.setPrefWidth(180);
        passwordCol.setCellFactory(new Callback<TableColumn<passwords, String>, TableCell<passwords, String>>() {
            @Override
            public TableCell<passwords, String> call(TableColumn<passwords, String> column) {
                return new TableCell<passwords, String>() {
                    @Override
                    protected void updateItem(String item, boolean empty) {
                        super.updateItem(item, empty);
                        if (empty || item == null) {
                            setText(null);
                        } else {
                            setText(passwordsVisible ? item : maskPassword(item));
                        }
                    }
                };
            }
        });

        TableColumn<passwords, String> notesCol =
                new TableColumn<passwords, String>("Notes");
        notesCol.setCellValueFactory(new PropertyValueFactory<passwords, String>("notes"));
        notesCol.setPrefWidth(200);

        tableView = new TableView<passwords>();
        tableView.getColumns().addAll(
                idCol, websiteCol, usernameCol, passwordCol, notesCol);
        tableView.setStyle("-fx-border-color: #dcdcdc; -fx-border-radius: 4;");
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        loadPasswords();

        if (passwordList.isEmpty()) {
            tableView.setPlaceholder(new Label(
                "No passwords saved. Click 'Add Password' to get started."));
        }

        // ---- Action buttons ----
        Button addBtn = new Button("Add Password");
        addBtn.setStyle(
            "-fx-background-color: #27ae60; -fx-text-fill: white; " +
            "-fx-background-radius: 4; -fx-padding: 10 25 10 25; -fx-font-weight: bold;");
        addBtn.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                openAddForm();
            }
        });

        Button editBtn = new Button("Edit");
        editBtn.setStyle(
            "-fx-background-color: #f39c12; -fx-text-fill: white; " +
            "-fx-background-radius: 4; -fx-padding: 10 25 10 25; -fx-font-weight: bold;");
        editBtn.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                passwords selected =
                        tableView.getSelectionModel().getSelectedItem();
                if (selected != null) {
                    openEditForm(selected);
                } else {
                    AlertHelper.showWarning("No Selection",
                            "Please select a password to edit");
                }
            }
        });

        Button deleteBtn = new Button("Delete");
        deleteBtn.setStyle(
            "-fx-background-color: #e74c3c; -fx-text-fill: white; " +
            "-fx-background-radius: 4; -fx-padding: 10 25 10 25; -fx-font-weight: bold;");
        deleteBtn.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                deletePassword();
            }
        });

        Button generateBtn = new Button("Generate Password");
        generateBtn.setStyle(
            "-fx-background-color: #9b59b6; -fx-text-fill: white; " +
            "-fx-background-radius: 4; -fx-padding: 10 25 10 25; -fx-font-weight: bold;");
        generateBtn.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                showGenerator();
            }
        });

        final Button togglePasswordsBtn = new Button("Show Passwords");
        togglePasswordsBtn.setStyle(
            "-fx-background-color: #34495e; -fx-text-fill: white; " +
            "-fx-background-radius: 4; -fx-padding: 10 25 10 25; -fx-font-weight: bold;");
        togglePasswordsBtn.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                passwordsVisible = !passwordsVisible;
                togglePasswordsBtn.setText(passwordsVisible ? "Hide Passwords" : "Show Passwords");
                tableView.refresh();
            }
        });

        Button logoutBtn = new Button("Logout");
        logoutBtn.setStyle(
            "-fx-background-color: #7f8c8d; -fx-text-fill: white; " +
            "-fx-background-radius: 4; -fx-padding: 10 25 10 25; -fx-font-weight: bold;");
        logoutBtn.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                stage.close();
                // Pass the same dbOps facade back to LoginView
                LoginView loginView = new LoginView(dbOps, strengthChecker);
                loginView.start(new Stage());
            }
        });

        HBox buttonBox = new HBox(15,
                addBtn, editBtn, deleteBtn, generateBtn, togglePasswordsBtn, logoutBtn);
        buttonBox.setPadding(new Insets(15, 0, 15, 0));

        VBox topBox = new VBox(15,
                titleLabel, welcomeLabel, separator, searchBox, buttonBox);
        topBox.setPadding(new Insets(20));
        topBox.setStyle(
            "-fx-background-color: white; " +
            "-fx-border-color: #ecf0f1; -fx-border-width: 0 0 1 0;");

        BorderPane layout = new BorderPane();
        layout.setTop(topBox);
        layout.setCenter(tableView);
        layout.setPadding(new Insets(20));
        layout.setStyle("-fx-background-color: #f0f2f5;");

        Scene scene = new Scene(layout, 1200, 650);
        stage.setScene(scene);
        stage.show();
    }

    // ----------------------------------------------------------------
    // Private actions
    // ----------------------------------------------------------------

    private void loadPasswords() {
        // CHANGED: dbOps.getAllPasswords() replaces passwordDAO.getAll()
        List<passwords> entries = dbOps.getAllPasswords(currentUser.getId());
        passwordList = FXCollections.observableArrayList(entries);
        tableView.setItems(passwordList);
    }

    private void searchPasswords() {
        String keyword = searchField.getText().trim();
        if (keyword.isEmpty()) {
            loadPasswords();
        } else {
            // CHANGED: dbOps.searchPasswords() replaces passwordDAO.search()
            List<passwords> results =
                    dbOps.searchPasswords(currentUser.getId(), keyword);
            passwordList = FXCollections.observableArrayList(results);
            tableView.setItems(passwordList);
        }
    }

    private void openAddForm() {
        Stage popupStage = new Stage();
        AddEditView addEditView = new AddEditView(dbOps, strengthChecker);
        addEditView.start(popupStage, currentUser, null, new Runnable() {
            @Override
            public void run() {
                loadPasswords();
            }
        });
    }

    private void openEditForm(final passwords entry) {
        Stage popupStage = new Stage();
        AddEditView addEditView = new AddEditView(dbOps, strengthChecker);
        addEditView.start(popupStage, currentUser, entry, new Runnable() {
            @Override
            public void run() {
                loadPasswords();
            }
        });
    }

    private void deletePassword() {
        passwords selected = tableView.getSelectionModel().getSelectedItem();
        if (selected == null) {
            AlertHelper.showWarning("No Selection",
                    "Please select a password to delete");
            return;
        }

        boolean confirmed = AlertHelper.showConfirmation("Delete Password",
            "Are you sure you want to delete the password for "
                + selected.getWebsite() + "?");

        if (confirmed) {
            // CHANGED: dbOps.deletePassword() replaces passwordDAO.delete()
            boolean success =
                    dbOps.deletePassword(selected.getId(), currentUser.getId());
            if (success) {
                AlertHelper.showInfo("Deleted", "Password deleted successfully");
                loadPasswords();
            } else {
                AlertHelper.showError("Error", "Failed to delete password");
            }
        }
    }

    private void showGenerator() {
        String generated = PasswordGenerator.generate(14);
        String strength  = strengthChecker.getStrength(generated);

        TextInputDialog dialog = new TextInputDialog(generated);
        dialog.setTitle("Password Generator");
        dialog.setHeaderText("Generated Password");
        dialog.setContentText("Strength: " + strength + "\n\nCopy this password:");
        dialog.showAndWait();
    }

    private String maskPassword(String password) {
        StringBuilder masked = new StringBuilder(password.length());
        for (int i = 0; i < password.length(); i++) {
            masked.append('\u2022');
        }
        return masked.toString();
    }
}