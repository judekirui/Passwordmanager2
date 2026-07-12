package gui;

import database.DBOperations;
import model.passwords;
import model.User;
import utils.AlertHelper;
import utils.IPasswordStrengthChecker;
import utils.PasswordGenerator;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.event.ActionEvent;
import javafx.event.EventHandler;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.Separator;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Stage;

/**
 * AddEditView - Form for creating and editing password entries.
 *
 * CHANGE FROM PREVIOUS VERSION:
 *   Before: received IPasswordDAO + IPasswordStrengthChecker.
 *   After:  receives DBOperations + IPasswordStrengthChecker.
 *
 * Constructor signature:
 *   Before: AddEditView(IPasswordDAO, IPasswordStrengthChecker)
 *   After:  AddEditView(DBOperations, IPasswordStrengthChecker)
 *
 * Method call changes:
 *   passwordDAO.update(...)  →  dbOps.updatePassword(...)
 *   passwordDAO.add(...)     →  dbOps.addPassword(...)
 */
public class AddEditView {

    // CHANGED: DBOperations facade replaces IPasswordDAO
    private final DBOperations             dbOps;
    private final IPasswordStrengthChecker strengthChecker;

    public AddEditView(DBOperations dbOps, IPasswordStrengthChecker strengthChecker) {
        this.dbOps           = dbOps;
        this.strengthChecker = strengthChecker;
    }

    public void start(final Stage stage,
                      final User user,
                      final passwords entry,
                      final Runnable onSave) {

        final boolean isEdit = (entry != null);
        stage.setTitle(isEdit ? "Edit Password" : "Add Password");

        Label titleLabel = new Label(isEdit ? "EDIT PASSWORD" : "ADD PASSWORD");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        titleLabel.setStyle("-fx-text-fill: #2c3e50;");

        Separator separator = new Separator();

        // ---- Form fields ----
        Label websiteLabel = new Label("Website");
        websiteLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 13));
        final TextField websiteField = new TextField();
        websiteField.setPromptText("e.g. google.com");
        websiteField.setPrefWidth(350);
        websiteField.setStyle(
            "-fx-background-radius: 4; -fx-border-radius: 4; " +
            "-fx-padding: 10; -fx-border-color: #dcdcdc;");

        Label usernameLabel = new Label("Username");
        usernameLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 13));
        final TextField usernameField = new TextField();
        usernameField.setPromptText("Username or email");
        usernameField.setPrefWidth(350);
        usernameField.setStyle(
            "-fx-background-radius: 4; -fx-border-radius: 4; " +
            "-fx-padding: 10; -fx-border-color: #dcdcdc;");

        Label passwordLabel = new Label("Password");
        passwordLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 13));

        final String passwordFieldStyle =
            "-fx-background-radius: 4; -fx-border-radius: 4; " +
            "-fx-padding: 10; -fx-border-color: #dcdcdc;";

        // Masked field (default view)
        final PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Enter password");
        passwordField.setPrefWidth(350);
        passwordField.setStyle(passwordFieldStyle);

        // Plain-text field, shown only when the user toggles "show password"
        final TextField visiblePasswordField = new TextField();
        visiblePasswordField.setPromptText("Enter password");
        visiblePasswordField.setPrefWidth(350);
        visiblePasswordField.setStyle(passwordFieldStyle);
        visiblePasswordField.setVisible(false);
        visiblePasswordField.setManaged(false);

        // Keep both fields in sync regardless of which one is visible
        visiblePasswordField.textProperty().bindBidirectional(passwordField.textProperty());

        final StackPane passwordStack = new StackPane(passwordField, visiblePasswordField);
        passwordStack.setAlignment(Pos.CENTER_LEFT);

        // Toggle button to show/hide the password text
        final Button togglePasswordBtn = new Button("Show");
        togglePasswordBtn.setStyle(
            "-fx-background-color: #ecf0f1; -fx-text-fill: #2c3e50; " +
            "-fx-background-radius: 4; -fx-padding: 10 12 10 12;");
        togglePasswordBtn.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                boolean isCurrentlyHidden = !visiblePasswordField.isVisible();
                visiblePasswordField.setVisible(isCurrentlyHidden);
                visiblePasswordField.setManaged(isCurrentlyHidden);
                passwordField.setVisible(!isCurrentlyHidden);
                passwordField.setManaged(!isCurrentlyHidden);
                togglePasswordBtn.setText(isCurrentlyHidden ? "Hide" : "Show");
            }
        });

        HBox passwordBox = new HBox(10, passwordStack, togglePasswordBtn);
        passwordBox.setAlignment(Pos.CENTER_LEFT);

        Label notesLabel = new Label("Notes (Optional)");
        notesLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 13));
        final TextArea notesArea = new TextArea();
        notesArea.setPromptText("Additional notes...");
        notesArea.setPrefRowCount(3);
        notesArea.setPrefWidth(350);
        notesArea.setStyle(
            "-fx-background-radius: 4; -fx-border-radius: 4; " +
            "-fx-padding: 10; -fx-border-color: #dcdcdc;");

        // ---- Live strength indicator ----
        final Label strengthLabel = new Label();
        strengthLabel.setFont(Font.font("Arial", FontWeight.NORMAL, 11));

        // Java 6 style: anonymous ChangeListener
        passwordField.textProperty().addListener(new ChangeListener<String>() {
            @Override
            public void changed(ObservableValue<? extends String> observable,
                                String oldValue, String newValue) {
                if (newValue != null && !newValue.isEmpty()) {
                    String strength = strengthChecker.getStrength(newValue);
                    strengthLabel.setText("Strength: " + strength);
                    if ("Strong".equals(strength)) {
                        strengthLabel.setStyle(
                            "-fx-text-fill: #27ae60; -fx-font-weight: bold;");
                    } else if ("Medium".equals(strength)) {
                        strengthLabel.setStyle(
                            "-fx-text-fill: #f39c12; -fx-font-weight: bold;");
                    } else {
                        strengthLabel.setStyle(
                            "-fx-text-fill: #e74c3c; -fx-font-weight: bold;");
                    }
                } else {
                    strengthLabel.setText("");
                }
            }
        });

        // Pre-fill fields when editing
        if (isEdit) {
            websiteField.setText(entry.getWebsite());
            usernameField.setText(entry.getSiteUsername());
            passwordField.setText(entry.getSitePassword());
            notesArea.setText(entry.getNotes());
        }

        // ---- Buttons ----
        Button generateBtn = new Button("Generate Strong Password");
        generateBtn.setStyle(
            "-fx-background-color: #9b59b6; -fx-text-fill: white; " +
            "-fx-background-radius: 4; -fx-padding: 8 15 8 15;");
        generateBtn.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                passwordField.setText(PasswordGenerator.generate(14));
            }
        });

        Button saveBtn = new Button("SAVE");
        saveBtn.setStyle(
            "-fx-background-color: #27ae60; -fx-text-fill: white; " +
            "-fx-background-radius: 4; -fx-padding: 10 30 10 30; -fx-font-weight: bold;");
        saveBtn.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                String website      = websiteField.getText().trim();
                String siteUsername = usernameField.getText().trim();
                String sitePassword = passwordField.getText();
                String notes        = notesArea.getText();

                if (website.isEmpty()) {
                    AlertHelper.showWarning("Missing Field", "Website is required");
                    return;
                }
                if (siteUsername.isEmpty()) {
                    AlertHelper.showWarning("Missing Field", "Username is required");
                    return;
                }
                if (sitePassword.isEmpty()) {
                    AlertHelper.showWarning("Missing Field", "Password is required");
                    return;
                }

                if (isEdit) {
                    entry.setWebsite(website);
                    entry.setSiteUsername(siteUsername);
                    entry.setSitePassword(sitePassword);
                    entry.setNotes(notes);
                    // CHANGED: dbOps.updatePassword() replaces passwordDAO.update()
                    if (dbOps.updatePassword(entry)) {
                        AlertHelper.showInfo("Success", "Password updated successfully");
                        onSave.run();
                        stage.close();
                    } else {
                        AlertHelper.showError("Error", "Failed to update password");
                    }
                } else {
                    passwords newEntry = new passwords(
                        user.getId(), website, siteUsername, sitePassword, notes);
                    // CHANGED: dbOps.addPassword() replaces passwordDAO.add()
                    if (dbOps.addPassword(newEntry)) {
                        AlertHelper.showInfo("Success", "Password saved successfully");
                        onSave.run();
                        stage.close();
                    } else {
                        AlertHelper.showError("Error", "Failed to save password");
                    }
                }
            }
        });

        Button cancelBtn = new Button("CANCEL");
        cancelBtn.setStyle(
            "-fx-background-color: #95a5a6; -fx-text-fill: white; " +
            "-fx-background-radius: 4; -fx-padding: 10 30 10 30; -fx-font-weight: bold;");
        cancelBtn.setOnAction(new EventHandler<ActionEvent>() {
            @Override
            public void handle(ActionEvent event) {
                stage.close();
            }
        });

        // ---- Layout ----
        GridPane grid = new GridPane();
        grid.setPadding(new Insets(30));
        grid.setHgap(15);
        grid.setVgap(15);

        // Fixed-width label/button columns so their text never gets squeezed
        // by the field column; the field column is the only one allowed to grow.
        ColumnConstraints labelCol = new ColumnConstraints();
        labelCol.setMinWidth(140);
        labelCol.setPrefWidth(140);

        ColumnConstraints fieldCol = new ColumnConstraints();
        fieldCol.setMinWidth(420);
        fieldCol.setPrefWidth(420);
        fieldCol.setHgrow(Priority.SOMETIMES);

        ColumnConstraints buttonCol = new ColumnConstraints();
        buttonCol.setMinWidth(210);
        buttonCol.setPrefWidth(210);

        grid.getColumnConstraints().addAll(labelCol, fieldCol, buttonCol);

        grid.add(websiteLabel,  0, 0);   grid.add(websiteField,  1, 0);
        grid.add(usernameLabel, 0, 1);   grid.add(usernameField, 1, 1);
        grid.add(passwordLabel, 0, 2);   grid.add(passwordBox,   1, 2);
                                          grid.add(generateBtn,   2, 2);
                                          grid.add(strengthLabel, 1, 3);
        grid.add(notesLabel,    0, 4);   grid.add(notesArea,     1, 4);

        HBox buttonBox = new HBox(15, saveBtn, cancelBtn);
        buttonBox.setAlignment(Pos.CENTER);
        buttonBox.setPadding(new Insets(20, 0, 0, 0));
        grid.add(buttonBox, 1, 5);

        VBox mainBox = new VBox(15, titleLabel, separator, grid);
        mainBox.setPadding(new Insets(20));
        mainBox.setStyle("-fx-background-color: #f8f9fa;");

        // Wide enough for label + field/toggle + generate button columns
        // (140 + 420 + 210 + gaps/padding) without any text truncation.
        Scene scene = new Scene(mainBox, 900, 620);
        stage.setScene(scene);

        // Always center the popup on screen, regardless of whether the
        // main window is maximized/fullscreen or where it was last positioned.
        stage.centerOnScreen();

        stage.show();
    }
}