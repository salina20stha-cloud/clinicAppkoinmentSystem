package application;

import database.DBConnection;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;

public class RegisterPage {

    public static void show(Stage stage) {

        Label title = new Label("Patient Registration");
        title.getStyleClass().add("title-label");

        TextField nameField = new TextField();
        nameField.setPromptText("Full Name");

        TextField ageField = new TextField();
        ageField.setPromptText("Age");

        ComboBox<String> genderBox = new ComboBox<>();
        genderBox.getItems().addAll("Male", "Female", "Other");
        genderBox.setPromptText("Gender");

        TextField phoneField = new TextField();
        phoneField.setPromptText("Phone");

        TextField addressField = new TextField();
        addressField.setPromptText("Address");

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");

        Button registerBtn = new Button("Register");
        Button backBtn = new Button("Back");

        backBtn.getStyleClass().add("secondary-button");

        Label message = new Label();

        registerBtn.setOnAction(e -> {

            String name = nameField.getText().trim();
            String age = ageField.getText().trim();
            String gender = genderBox.getValue();
            String phone = phoneField.getText().trim();
            String address = addressField.getText().trim();
            String username = usernameField.getText().trim();
            String password = passwordField.getText().trim();

            if (name.isEmpty() || age.isEmpty() || gender == null || username.isEmpty() || password.isEmpty()) {
                message.getStyleClass().clear();
                message.getStyleClass().add("error-label");
                message.setText("Please fill all required fields.");
                return;
            }

            try (Connection con = DBConnection.getConnection()) {

                con.setAutoCommit(false);

                // 🔥 Insert into users
                String userSql = "INSERT INTO users(full_name, username, password, role) VALUES (?, ?, ?, 'Patient')";
                PreparedStatement userPs = con.prepareStatement(userSql);
                userPs.setString(1, name);
                userPs.setString(2, username);
                userPs.setString(3, password);
                userPs.executeUpdate();

                // 🔥 Insert into patients
                String patientSql = "INSERT INTO patients(full_name, age, gender, phone, address, username) VALUES (?, ?, ?, ?, ?, ?)";
                PreparedStatement patientPs = con.prepareStatement(patientSql);
                patientPs.setString(1, name);
                patientPs.setInt(2, Integer.parseInt(age));
                patientPs.setString(3, gender);
                patientPs.setString(4, phone);
                patientPs.setString(5, address);
                patientPs.setString(6, username);
                patientPs.executeUpdate();

                con.commit();

                message.getStyleClass().clear();
                message.getStyleClass().add("success-label");
                message.setText("Registration successful!");

                // Clear fields
                nameField.clear();
                ageField.clear();
                genderBox.setValue(null);
                phoneField.clear();
                addressField.clear();
                usernameField.clear();
                passwordField.clear();

            } catch (Exception ex) {
                ex.printStackTrace();

                message.getStyleClass().clear();
                message.getStyleClass().add("error-label");
                message.setText("Username already exists or error.");
            }
        });

        backBtn.setOnAction(e -> LoginPage.show(stage));

        VBox box = new VBox(12);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(25));
        box.getStyleClass().add("form-box");

        box.getChildren().addAll(
                title,
                nameField,
                ageField,
                genderBox,
                phoneField,
                addressField,
                usernameField,
                passwordField,
                registerBtn,
                backBtn,
                message
        );

        VBox root = new VBox();
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));
        root.getChildren().add(box);

        Scene scene = new Scene(root, 500, 550);
        scene.getStylesheets().add(RegisterPage.class.getResource("application.css").toExternalForm());

        stage.setTitle("Register");
        stage.setScene(scene);
        stage.show();
    }
}