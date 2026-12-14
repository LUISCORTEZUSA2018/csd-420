// Luis Leonardo Cortez Velez
// CSD420 - Advanced Java Programming
// Module 10.2 - Java Database Programming Part II
// December 13, 2026
// Description: Displays and updates fan information using JavaFX and JDBC.
// Development assistance: OpenAI ChatGPT.

package com.luiscortez.cortezstoredata;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * Provides a graphical interface for viewing and updating
 * fan records stored in a MySQL database.
 */
public class CortezStoreData extends Application {

    // Database connection settings required by the assignment.
    private static final String DB_URL =
            "jdbc:mysql://localhost:3306/databasedb";
    private static final String DB_USER = "student1";
    private static final String DB_PASSWORD = "pass";

    // SQL statements for retrieving and updating existing records.
    private static final String SELECT_SQL =
            "SELECT firstname, lastname, favoriteteam "
            + "FROM fans WHERE ID = ?";

    private static final String UPDATE_SQL =
            "UPDATE fans SET firstname = ?, lastname = ?, "
            + "favoriteteam = ? WHERE ID = ?";

    private final TextField idField = new TextField();
    private final TextField firstNameField = new TextField();
    private final TextField lastNameField = new TextField();
    private final TextField favoriteTeamField = new TextField();

    private final Label statusLabel = new Label();
    private Integer loadedId;

    /**
     * Entry point of the application.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        storeData();
    }

    /**
     * Launches the fan information management application.
     */
    public static void storeData() {
        launch(CortezStoreData.class);
    }

    /**
     * Creates and displays the JavaFX user interface.
     *
     * @param primaryStage the main application window
     */
    @Override
    public void start(Stage primaryStage) {

        Label titleLabel = new Label("Fan Information Management");
        titleLabel.setStyle(
                "-fx-font-size: 22px; -fx-font-weight: bold; "
                + "-fx-text-fill: #24364b;");

        idField.setPromptText("Enter fan ID");

        Button displayButton = new Button("Display");
        Button updateButton = new Button("Update");

        displayButton.setPrefWidth(110);
        updateButton.setPrefWidth(110);

        String buttonStyle = "-fx-background-color: #285b91; "
                + "-fx-text-fill: white; -fx-font-weight: bold;";

        displayButton.setStyle(buttonStyle);
        updateButton.setStyle(buttonStyle);

        // Connect each button to its corresponding operation.
        displayButton.setOnAction(event -> displayRecord());
        updateButton.setOnAction(event -> updateRecord());

        GridPane form = new GridPane();
        form.setAlignment(Pos.CENTER);
        form.setHgap(12);
        form.setVgap(15);

        form.add(new Label("Fan ID:"), 0, 0);
        form.add(idField, 1, 0);

        form.add(new Label("First Name:"), 0, 1);
        form.add(firstNameField, 1, 1);

        form.add(new Label("Last Name:"), 0, 2);
        form.add(lastNameField, 1, 2);

        form.add(new Label("Favorite Team:"), 0, 3);
        form.add(favoriteTeamField, 1, 3);

        HBox buttonBox = new HBox(15, displayButton, updateButton);
        buttonBox.setAlignment(Pos.CENTER);

        statusLabel.setWrapText(true);
        statusLabel.setMaxWidth(380);

        showStatus("Enter a fan ID and click Display.", false);

        VBox root = new VBox(
                20, titleLabel, form, buttonBox, statusLabel);

        root.setPadding(new Insets(25));
        root.setAlignment(Pos.CENTER);
        root.setStyle("-fx-background-color: #f4f6f8;");

        Scene scene = new Scene(root, 460, 360);

        primaryStage.setTitle("Cortez - Fan Information");
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    /**
     * Establishes a connection to the MySQL database.
     *
     * @return an active database connection
     * @throws SQLException if the connection fails
     */
    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                DB_URL, DB_USER, DB_PASSWORD);
    }

    /**
     * Retrieves an existing fan record using the entered ID.
     */
    private void displayRecord() {

        loadedId = null;
        clearFields();

        try {
            int id = validateId();

            try (Connection connection = getConnection();
                 PreparedStatement statement =
                         connection.prepareStatement(SELECT_SQL)) {

                statement.setInt(1, id);

                try (ResultSet result = statement.executeQuery()) {

                    if (result.next()) {
                        firstNameField.setText(
                                result.getString("firstname"));

                        lastNameField.setText(
                                result.getString("lastname"));

                        favoriteTeamField.setText(
                                result.getString("favoriteteam"));

                        loadedId = id;

                        showStatus(
                                "Record retrieved successfully.", false);
                    } else {
                        showStatus(
                                "No fan record found for ID " + id + ".",
                                true);
                    }
                }
            }

        } catch (IllegalArgumentException | SQLException exception) {
            handleError("Unable to display record", exception);
        }
    }

    /**
     * Updates an existing fan record with the edited values.
     */
    private void updateRecord() {

        try {
            int id = validateId();

            if (loadedId == null || loadedId != id) {
                throw new IllegalArgumentException(
                        "Display the requested fan record before updating.");
            }

            String firstName = validateText(
                    firstNameField, "First name");

            String lastName = validateText(
                    lastNameField, "Last name");

            String favoriteTeam = validateText(
                    favoriteTeamField, "Favorite team");

            try (Connection connection = getConnection();
                 PreparedStatement statement =
                         connection.prepareStatement(UPDATE_SQL)) {

                statement.setString(1, firstName);
                statement.setString(2, lastName);
                statement.setString(3, favoriteTeam);
                statement.setInt(4, id);

                int rowsUpdated = statement.executeUpdate();

                if (rowsUpdated > 0) {
                    showStatus(
                            "Record updated successfully.", false);
                } else {
                    loadedId = null;
                    showStatus(
                            "No record was updated. Display the record again.",
                            true);
                }
            }

        } catch (IllegalArgumentException | SQLException exception) {
            handleError("Unable to update record", exception);
        }
    }

    /**
     * Validates the fan ID entered by the user.
     *
     * @return the integer fan ID
     */
    private int validateId() {

        String input = idField.getText().trim();

        if (input.isEmpty()) {
            throw new IllegalArgumentException(
                    "Please enter a fan ID.");
        }

        try {
            return Integer.parseInt(input);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    "Fan ID must be a valid integer.", exception);
        }
    }

    /**
     * Validates a text field against the database column length.
     *
     * @param field the text field being validated
     * @param fieldName the descriptive field name
     * @return the validated text
     */
    private String validateText(TextField field, String fieldName) {

        String value = field.getText().trim();

        if (value.isEmpty()) {
            throw new IllegalArgumentException(
                    fieldName + " cannot be empty.");
        }

        if (value.codePointCount(0, value.length()) > 25) {
            throw new IllegalArgumentException(
                    fieldName + " cannot exceed 25 characters.");
        }

        return value;
    }

    /**
     * Clears previously displayed fan information.
     */
    private void clearFields() {
        firstNameField.clear();
        lastNameField.clear();
        favoriteTeamField.clear();
    }

    /**
     * Displays a success, informational, or error message.
     *
     * @param message the message displayed to the user
     * @param error indicates whether the message is an error
     */
    private void showStatus(String message, boolean error) {

        statusLabel.setText(message);

        statusLabel.setStyle(error
                ? "-fx-text-fill: #b91c1c;"
                : "-fx-text-fill: #166534;");
    }

    /**
     * Reports caught exceptions to the console and interface.
     *
     * @param message description of the failed operation
     * @param exception the caught exception
     */
    private void handleError(String message, Exception exception) {

        System.err.println(message + ": " + exception.getMessage());
        exception.printStackTrace(System.err);

        showStatus(message + ": " + exception.getMessage(), true);
    }
}