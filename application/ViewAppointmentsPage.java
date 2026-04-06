package application;

import database.DBConnection;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ViewAppointmentsPage {

    public static class AppointmentRow {
        private final SimpleStringProperty id;
        private final SimpleStringProperty patient;
        private final SimpleStringProperty doctor;
        private final SimpleStringProperty date;
        private final SimpleStringProperty time;
        private final SimpleStringProperty status;
        private final SimpleStringProperty notes;

        public AppointmentRow(String id, String patient, String doctor, String date, String time, String status, String notes) {
            this.id = new SimpleStringProperty(id);
            this.patient = new SimpleStringProperty(patient);
            this.doctor = new SimpleStringProperty(doctor);
            this.date = new SimpleStringProperty(date);
            this.time = new SimpleStringProperty(time);
            this.status = new SimpleStringProperty(status);
            this.notes = new SimpleStringProperty(notes);
        }

        public String getId() { return id.get(); }
        public String getPatient() { return patient.get(); }
        public String getDoctor() { return doctor.get(); }
        public String getDate() { return date.get(); }
        public String getTime() { return time.get(); }
        public String getStatus() { return status.get(); }
        public String getNotes() { return notes.get(); }
    }

    public static void show(Stage stage) {

        Label title = new Label("All Appointments");
        title.getStyleClass().add("title-label");

        TableView<AppointmentRow> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPrefHeight(350);

        TableColumn<AppointmentRow, String> c1 = new TableColumn<>("ID");
        c1.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getId()));

        TableColumn<AppointmentRow, String> c2 = new TableColumn<>("Patient");
        c2.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getPatient()));

        TableColumn<AppointmentRow, String> c3 = new TableColumn<>("Doctor");
        c3.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDoctor()));

        TableColumn<AppointmentRow, String> c4 = new TableColumn<>("Date");
        c4.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getDate()));

        TableColumn<AppointmentRow, String> c5 = new TableColumn<>("Time");
        c5.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getTime()));

        TableColumn<AppointmentRow, String> c6 = new TableColumn<>("Status");
        c6.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getStatus()));

        TableColumn<AppointmentRow, String> c7 = new TableColumn<>("Notes");
        c7.setCellValueFactory(d -> new SimpleStringProperty(d.getValue().getNotes()));

        table.getColumns().addAll(c1, c2, c3, c4, c5, c6, c7);

        DatePicker newDate = new DatePicker();
        newDate.setPromptText("New Date");

        ComboBox<String> newTime = new ComboBox<>();
        newTime.getItems().addAll("09:00 AM", "10:00 AM", "11:00 AM", "02:00 PM");
        newTime.setPromptText("New Time");

        Button rescheduleBtn = new Button("Reschedule");
        Button cancelBtn = new Button("Cancel Appointment");
        Button refreshBtn = new Button("Refresh");
        Button backBtn = new Button("Back");

        refreshBtn.getStyleClass().add("secondary-button");
        backBtn.getStyleClass().add("secondary-button");

        Label message = new Label();

        Runnable loadTable = () -> {
            ObservableList<AppointmentRow> list = FXCollections.observableArrayList();

            try (Connection con = DBConnection.getConnection()) {
                String sql = "SELECT a.appointment_id, p.full_name AS patient_name, d.full_name AS doctor_name, " +
                        "a.appointment_date, a.appointment_time, a.status, a.notes " +
                        "FROM appointments a " +
                        "JOIN patients p ON a.patient_id = p.patient_id " +
                        "JOIN doctors d ON a.doctor_id = d.doctor_id " +
                        "ORDER BY a.appointment_date, a.appointment_time";

                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery();

                while (rs.next()) {
                    list.add(new AppointmentRow(
                            rs.getString("appointment_id"),
                            rs.getString("patient_name"),
                            rs.getString("doctor_name"),
                            rs.getString("appointment_date"),
                            rs.getString("appointment_time"),
                            rs.getString("status"),
                            rs.getString("notes")
                    ));
                }

                table.setItems(list);

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        };

        loadTable.run();

        rescheduleBtn.setOnAction(e -> {
            AppointmentRow selected = table.getSelectionModel().getSelectedItem();

            if (selected == null || newDate.getValue() == null || newTime.getValue() == null) {
                message.setText("Select appointment, date, and time.");
                return;
            }

            try (Connection con = DBConnection.getConnection()) {
                String sql = "UPDATE appointments SET appointment_date=?, appointment_time=? WHERE appointment_id=?";
                PreparedStatement ps = con.prepareStatement(sql);

                ps.setDate(1, java.sql.Date.valueOf(newDate.getValue()));
                ps.setString(2, newTime.getValue());
                ps.setInt(3, Integer.parseInt(selected.getId()));

                ps.executeUpdate();

                message.setText("Rescheduled successfully.");
                loadTable.run();

            } catch (Exception ex) {
                ex.printStackTrace();
                message.setText("Error rescheduling.");
            }
        });

        cancelBtn.setOnAction(e -> {
            AppointmentRow selected = table.getSelectionModel().getSelectedItem();

            if (selected == null) {
                message.setText("Select appointment first.");
                return;
            }

            try (Connection con = DBConnection.getConnection()) {
                String sql = "UPDATE appointments SET status='Cancelled' WHERE appointment_id=?";
                PreparedStatement ps = con.prepareStatement(sql);

                ps.setInt(1, Integer.parseInt(selected.getId()));
                ps.executeUpdate();

                message.setText("Appointment cancelled.");
                loadTable.run();

            } catch (Exception ex) {
                ex.printStackTrace();
                message.setText("Error cancelling.");
            }
        });

        refreshBtn.setOnAction(e -> loadTable.run());
        backBtn.setOnAction(e -> AdminDashboard.show(stage));

        VBox box = new VBox(12);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(20));

        box.getChildren().addAll(
                title,
                table,
                newDate,
                newTime,
                rescheduleBtn,
                cancelBtn,
                refreshBtn,
                backBtn,
                message
        );

        Scene scene = new Scene(box, 1000, 650);
        scene.getStylesheets().add(ViewAppointmentsPage.class.getResource("application.css").toExternalForm());

        stage.setTitle("All Appointments");
        stage.setScene(scene);
        stage.show();
    }
}