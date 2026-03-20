package Clinic;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class AddPatientForm {

    public void show() {
        Stage stage = new Stage();
        stage.setTitle("Add Patient");

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setHgap(10);
        grid.setVgap(10);

        Label firstNameLabel = new Label("First Name:");
        TextField firstNameField = new TextField();
        Label lastNameLabel = new Label("Last Name:");
        TextField lastNameField = new TextField();
        Label contactLabel = new Label("Contact Number:");
        TextField contactField = new TextField();
        Label ageLabel = new Label("Age:");
        TextField ageField = new TextField();

        Button saveBtn = new Button("Save");
        Button clearBtn = new Button("Clear");
        Label messageLabel = new Label();

        grid.add(firstNameLabel, 0, 0);
        grid.add(firstNameField, 1, 0);
        grid.add(lastNameLabel, 0, 1);
        grid.add(lastNameField, 1, 1);
        grid.add(contactLabel, 0, 2);
        grid.add(contactField, 1, 2);
        grid.add(ageLabel, 0, 3);
        grid.add(ageField, 1, 3);
        grid.add(saveBtn, 0, 4);
        grid.add(clearBtn, 1, 4);
        grid.add(messageLabel, 0, 5, 2, 1);

        saveBtn.setOnAction(e -> {
            String firstName = firstNameField.getText();
            String lastName = lastNameField.getText();
            String contact = contactField.getText();
            String ageText = ageField.getText();

            if (firstName.isEmpty() || lastName.isEmpty() || contact.isEmpty() || ageText.isEmpty()) {
                messageLabel.setText("Please fill all fields!");
                return;
            }

            try {
                int age = Integer.parseInt(ageText);
                try (Connection con = DBConnection.getConnection()) {
                    if (con == null) {
                        messageLabel.setText("Database connection failed!");
                        return;
                    }
                    String sql = "INSERT INTO patients(first_name,last_name,contact_number,age) VALUES(?,?,?,?)";
                    PreparedStatement ps = con.prepareStatement(sql);
                    ps.setString(1, firstName);
                    ps.setString(2, lastName);
                    ps.setString(3, contact);
                    ps.setInt(4, age);
                    ps.executeUpdate();
                    messageLabel.setText("Patient added successfully!");
                    firstNameField.clear();
                    lastNameField.clear();
                    contactField.clear();
                    ageField.clear();
                }
            } catch (NumberFormatException ex) {
                messageLabel.setText("Age must be a number!");
            } catch (SQLException ex) {
                ex.printStackTrace();
                messageLabel.setText("Database error: " + ex.getMessage());
            }
        });

        clearBtn.setOnAction(e -> {
            firstNameField.clear();
            lastNameField.clear();
            contactField.clear();
            ageField.clear();
            messageLabel.setText("");
        });

        Scene scene = new Scene(grid, 400, 300);
        stage.setScene(scene);
        stage.show();
    }
}