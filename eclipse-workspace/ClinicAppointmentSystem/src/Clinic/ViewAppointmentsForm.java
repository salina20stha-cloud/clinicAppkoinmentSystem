package Clinic;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.Scene;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ViewAppointmentsForm {

    private String username;
    private String role; 

    public ViewAppointmentsForm() {
        this.username = null;
        this.role = null;
    }

    public ViewAppointmentsForm(String username, String role) {
        this.username = username;
        this.role = role;
    }

    public void show() {
        Stage stage = new Stage();
        stage.setTitle("View Appointments");

        TableView<Appointment> table = new TableView<>();
        ObservableList<Appointment> list = FXCollections.observableArrayList();

        TableColumn<Appointment, Integer> idCol = new TableColumn<>("ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("appointmentId"));
        TableColumn<Appointment, Integer> patientCol = new TableColumn<>("Patient ID");
        patientCol.setCellValueFactory(new PropertyValueFactory<>("patientId"));
        TableColumn<Appointment, String> doctorCol = new TableColumn<>("Doctor ID");
        doctorCol.setCellValueFactory(new PropertyValueFactory<>("doctorId"));
        TableColumn<Appointment, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("appointmentDate"));
        TableColumn<Appointment, String> timeCol = new TableColumn<>("Time");
        timeCol.setCellValueFactory(new PropertyValueFactory<>("appointmentTime"));

        table.getColumns().addAll(idCol, patientCol, doctorCol, dateCol, timeCol);

        try (Connection con = DBConnection.getConnection()) {
            String sql;
            if ("DOCTOR".equals(role)) {
                sql = "SELECT * FROM appointments WHERE doctor_id=?";
                PreparedStatement ps = con.prepareStatement(sql);
                ps.setString(1, username);
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    list.add(new Appointment(
                            rs.getInt("appointment_id"),
                            rs.getInt("patient_id"),
                            rs.getString("doctor_id"),
                            rs.getString("appointment_date"),
                            rs.getString("appointment_time")
                    ));
                }
            } else {
                sql = "SELECT * FROM appointments";
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    list.add(new Appointment(
                            rs.getInt("appointment_id"),
                            rs.getInt("patient_id"),
                            rs.getString("doctor_id"),
                            rs.getString("appointment_date"),
                            rs.getString("appointment_time")
                    ));
                }
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }

        table.setItems(list);

        VBox vbox = new VBox(table);
        Scene scene = new Scene(vbox, 600, 400);
        stage.setScene(scene);
        stage.show();
    }

    public static class Appointment {
        private final int appointmentId;
        private final int patientId;
        private final String doctorId;
        private final String appointmentDate;
        private final String appointmentTime;

        public Appointment(int appointmentId, int patientId, String doctorId, String appointmentDate, String appointmentTime) {
            this.appointmentId = appointmentId;
            this.patientId = patientId;
            this.doctorId = doctorId;
            this.appointmentDate = appointmentDate;
            this.appointmentTime = appointmentTime;
        }

        public int getAppointmentId() { return appointmentId; }
        public int getPatientId() { return patientId; }
        public String getDoctorId() { return doctorId; }
        public String getAppointmentDate() { return appointmentDate; }
        public String getAppointmentTime() { return appointmentTime; }
    }
}