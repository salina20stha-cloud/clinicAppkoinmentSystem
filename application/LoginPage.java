package application;

import database.DBConnection;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.text.TextAlignment;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LoginPage {

    public static void show(Stage stage) {

        // ===== TITLE =====
        Label title = new Label("Clinic Management System");
        title.getStyleClass().add("title-label");
        title.setWrapText(true);
        title.setMaxWidth(Double.MAX_VALUE);
        title.setAlignment(Pos.CENTER);
        title.setTextAlignment(TextAlignment.CENTER);

        // ===== SUBTITLE =====
        Label subtitle = new Label("Manage appointments easily and efficiently");
        subtitle.getStyleClass().add("subtitle-label");

        // ===== ROLE =====
        ComboBox<String> roleBox = new ComboBox<>();
        roleBox.getItems().addAll("Admin", "Doctor", "Patient");
        roleBox.setPromptText("Select Role");

        // ===== INPUTS =====
        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");

        // ===== BUTTONS =====
        Button loginBtn = new Button("Login");
        Button registerBtn = new Button("Register");

        loginBtn.setMinWidth(240);
        registerBtn.setMinWidth(240);
        registerBtn.getStyleClass().add("secondary-button");

        Label message = new Label();

        // ===== LOGIN LOGIC =====
        loginBtn.setOnAction(e -> {
            String role = roleBox.getValue();
            String username = usernameField.getText().trim();
            String password = passwordField.getText().trim();

            if (role == null || username.isEmpty() || password.isEmpty()) {
                message.getStyleClass().setAll("error-label");
                message.setText("Please fill all fields.");
                return;
            }

            try (Connection con = DBConnection.getConnection()) {

                String sql = "SELECT * FROM users WHERE username=? AND password=? AND role=?";
                PreparedStatement ps = con.prepareStatement(sql);

                ps.setString(1, username);
                ps.setString(2, password);
                ps.setString(3, role);

                ResultSet rs = ps.executeQuery();

                if (rs.next()) {

                    Session.username = rs.getString("username");
                    Session.role = rs.getString("role");
                    Session.fullName = rs.getString("full_name");

                    if ("Admin".equals(role)) {
                        AdminDashboard.show(stage);
                    } else if ("Doctor".equals(role)) {
                        DoctorDashboard.show(stage);
                    } else {
                        PatientDashboard.show(stage);
                    }

                } else {
                    message.getStyleClass().setAll("error-label");
                    message.setText("Invalid login details.");
                }

            } catch (Exception ex) {
                ex.printStackTrace();
                message.getStyleClass().setAll("error-label");
                message.setText("Error during login.");
            }
        });

        // ===== REGISTER =====
        registerBtn.setOnAction(e -> RegisterPage.show(stage));

        // ===== FORM BOX (FIXED SPACING) =====
        VBox box = new VBox(20);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(40, 50, 40, 50));
        box.getStyleClass().add("form-box");

        // 🔥 PERFECT TITLE SPACING
        VBox.setMargin(title, new Insets(10, 0, 0, 0));
        VBox.setMargin(subtitle, new Insets(0, 0, 15, 0));

        box.getChildren().addAll(
                title,
                subtitle,
                roleBox,
                usernameField,
                passwordField,
                loginBtn,
                registerBtn,
                message
        );

        // ===== ROOT (PERFECT CENTERING) =====
        VBox root = new VBox();
        root.setAlignment(Pos.CENTER);

        // 🔥 THIS FIXES VERTICAL ALIGNMENT
        root.setPrefHeight(600);

        root.getChildren().add(box);

        Scene scene = new Scene(root, 650, 520);
        scene.getStylesheets().add(
                LoginPage.class.getResource("application.css").toExternalForm()
        );

        stage.setTitle("Login");
        stage.setScene(scene);
        stage.show();
    }
}