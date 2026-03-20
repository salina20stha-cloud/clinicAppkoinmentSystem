package Clinic;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class BookAppointmentForm {

    public void show() {
        Stage stage = new Stage();
        stage.setTitle("Book Appointment");

        GridPane grid = new GridPane();
        grid.setPadding(new Insets(20));
        grid.setHgap(10);
        grid.setVgap(10);

        Label patientLabel = new Label("Patient ID:");
        TextField patientField = new TextField();
        Label doctorLabel = new Label("Doctor ID:");
        ComboBox<String> doctorCombo = new ComboBox<>();
        Label dateLabel = new Label("Date (YYYY-MM-DD):");
        TextField dateField = new TextField();
        Label timeLabel = new Label("Time (HH:MM:SS):");
        TextField timeField = new TextField();

        Button bookBtn = new Button("Book Appointment");
        Label messageLabel = new Label();

        grid.add(patientLabel, 0, 0);
        grid.add(patientField, 1, 0);
        grid.add(doctorLabel, 0, 1);
        grid.add(doctorCombo, 1, 1);
        grid.add(dateLabel, 0, 2);
        grid.add(dateField, 1, 2);
        grid.add(timeLabel, 0, 3);
        grid.add(timeField, 1, 3);
        grid.add(bookBtn, 0, 4);
        grid.add(messageLabel, 0, 5, 2, 1);

        // Load doctors from DB
        try (Connection con = DBConnection.getConnection()) {
            if (con != null) {
                PreparedStatement ps = con.prepareStatement("SELECT username FROM users WHERE role='DOCTOR'");
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    doctorCombo.getItems().add(rs.getString("username"));
                }
                if (!doctorCombo.getItems().isEmpty()) doctorCombo.setValue(doctorCombo.getItems().get(0));
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        bookBtn.setOnAction(e -> {
            String patientIdText = patientField.getText();
            String doctorId = doctorCombo.getValue();
            String date = dateField.getText();
            String time = timeField.getText();

            if (patientIdText.isEmpty() || doctorId == null || date.isEmpty() || time.isEmpty()) {
                messageLabel.setText("Fill all fields!");
                return;
            }

            try (Connection con = DBConnection.getConnection()) {
                if (con == null) {
                    messageLabel.setText("Database connection failed!");
                    return;
                }
                int patientId = Integer.parseInt(patientIdText);
                String sql = "INSERT INTO appointments(patient_id, doctor_id, appointment_date, appointment_time) VALUES(?,?,?,?)";
                PreparedStatement ps = con.prepareStatement(sql);
                ps.setInt(1, patientId);
                ps.setString(2, doctorId);
                ps.setString(3, date);
                ps.setString(4, time);
                ps.executeUpdate();
                messageLabel.setText("Appointment booked successfully!");
                patientField.clear();
                dateField.clear();
                timeField.clear();
            } catch (NumberFormatException ex) {
                messageLabel.setText("Patient ID must be a number!");
            } catch (Exception ex) {
                ex.printStackTrace();
                messageLabel.setText("DB Error: " + ex.getMessage());
            }
        });

        Scene scene = new Scene(grid, 450, 300);
        stage.setScene(scene);
        stage.show();
    }
}