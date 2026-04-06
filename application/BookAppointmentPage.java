package application;

import database.DBConnection;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class BookAppointmentPage {

    static class DoctorItem {
        int id;
        String name;

        DoctorItem(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    public static void show(Stage stage) {
        Label title = new Label("Book Appointment");
        title.getStyleClass().add("title-label");

        ComboBox<DoctorItem> doctorBox = new ComboBox<>();
        doctorBox.setPromptText("Select Doctor");

        DatePicker datePicker = new DatePicker();

        ComboBox<String> timeBox = new ComboBox<>();
        timeBox.getItems().addAll(
                "09:00 AM", "10:00 AM", "11:00 AM",
                "12:00 PM", "02:00 PM", "03:00 PM", "04:00 PM"
        );
        timeBox.setPromptText("Select Time");

        Button bookBtn = new Button("Book Appointment");
        Button backBtn = new Button("Back");
        backBtn.getStyleClass().add("secondary-button");

        Label message = new Label();

        loadDoctors(doctorBox);

        bookBtn.setOnAction(e -> {
            DoctorItem doctor = doctorBox.getValue();

            if (doctor == null || datePicker.getValue() == null || timeBox.getValue() == null) {
                message.getStyleClass().clear();
                message.getStyleClass().add("error-label");
                message.setText("Please fill all fields.");
                return;
            }

            try (Connection con = DBConnection.getConnection()) {
                String getPatientSql = "SELECT patient_id FROM patients WHERE username=?";
                PreparedStatement getPatientPs = con.prepareStatement(getPatientSql);
                getPatientPs.setString(1, Session.username);
                ResultSet rs = getPatientPs.executeQuery();

                if (rs.next()) {
                    int patientId = rs.getInt("patient_id");

                    String sql = "INSERT INTO appointments(patient_id, doctor_id, appointment_date, appointment_time, status, notes) VALUES(?, ?, ?, ?, 'Booked', '')";
                    PreparedStatement ps = con.prepareStatement(sql);
                    ps.setInt(1, patientId);
                    ps.setInt(2, doctor.id);
                    ps.setDate(3, java.sql.Date.valueOf(datePicker.getValue()));
                    ps.setString(4, timeBox.getValue());

                    int rows = ps.executeUpdate();

                    if (rows > 0) {
                        message.getStyleClass().clear();
                        message.getStyleClass().add("success-label");
                        message.setText("Appointment booked successfully.");

                        doctorBox.setValue(null);
                        datePicker.setValue(null);
                        timeBox.setValue(null);
                    }
                } else {
                    message.getStyleClass().clear();
                    message.getStyleClass().add("error-label");
                    message.setText("Patient record not found.");
                }

            } catch (Exception ex) {
                ex.printStackTrace();
                message.getStyleClass().clear();
                message.getStyleClass().add("error-label");
                message.setText("Error booking appointment.");
            }
        });

        backBtn.setOnAction(e -> PatientDashboard.show(stage));

        VBox box = new VBox(12);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(25));
        box.getStyleClass().add("form-box");
        box.getChildren().addAll(title, doctorBox, datePicker, timeBox, bookBtn, backBtn, message);

        VBox root = new VBox();
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));
        root.getChildren().add(box);

        Scene scene = new Scene(root, 540, 450);
        scene.getStylesheets().add(BookAppointmentPage.class.getResource("application.css").toExternalForm());

        stage.setTitle("Book Appointment");
        stage.setScene(scene);
        stage.show();
    }

    private static void loadDoctors(ComboBox<DoctorItem> doctorBox) {
        ObservableList<DoctorItem> doctors = FXCollections.observableArrayList();

        try (Connection con = DBConnection.getConnection()) {
            String sql = "SELECT doctor_id, full_name FROM doctors ORDER BY full_name";
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                doctors.add(new DoctorItem(rs.getInt("doctor_id"), rs.getString("full_name")));
            }

            doctorBox.setItems(doctors);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}