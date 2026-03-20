package Clinic;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LoginForm {

    public void show(Stage stage) {
        stage.setTitle("Clinic Login");

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setHgap(10);
        grid.setVgap(10);

        Label userLabel = new Label("Username:");
        TextField userField = new TextField();
        Label passLabel = new Label("Password:");
        PasswordField passField = new PasswordField();
        Button loginBtn = new Button("Login");
        Label messageLabel = new Label();

        grid.add(userLabel, 0, 0);
        grid.add(userField, 1, 0);
        grid.add(passLabel, 0, 1);
        grid.add(passField, 1, 1);
        grid.add(loginBtn, 1, 2);
        grid.add(messageLabel, 0, 3, 2, 1);

        loginBtn.setOnAction(e -> {
            String username = userField.getText();
            String password = passField.getText();

            if(username.isEmpty() || password.isEmpty()) {
                messageLabel.setText("Fill all fields!");
                return;
            }

            try (Connection con = DBConnection.getConnection()) {
                String sql = "SELECT role FROM users WHERE username=? AND password=?";
                PreparedStatement ps = con.prepareStatement(sql);
                ps.setString(1, username);
                ps.setString(2, password);
                ResultSet rs = ps.executeQuery();

                if(rs.next()) {
                    String role = rs.getString("role");
                    stage.close(); // Close login window

                    switch(role.toUpperCase()) {
                        case "ADMIN":
                            new AdminDashboard(username).show();
                            break;
                        case "DOCTOR":
                            new DoctorDashboard(username).show();
                            break;
                        case "RECEPTIONIST":
                            new ReceptionDashboard(username).show();
                            break;
                        default:
                            messageLabel.setText("Unknown role!");
                    }
                } else {
                    messageLabel.setText("Invalid credentials!");
                }

            } catch (Exception ex) {
                ex.printStackTrace();
                messageLabel.setText("DB Error: " + ex.getMessage());
            }
        });

        Scene scene = new Scene(grid, 400, 250);
        stage.setScene(scene);
        stage.show();
    }
}