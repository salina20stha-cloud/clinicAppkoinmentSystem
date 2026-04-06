package application;

import database.DBConnection;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class PatientAppointmentsPage {

    public static class AppointmentRow {
        private final SimpleStringProperty id;
        private final SimpleStringProperty doctor;
        private final SimpleStringProperty date;
        private final SimpleStringProperty time;
        private final SimpleStringProperty status;
        private final SimpleStringProperty notes;

        public AppointmentRow(String id, String doctor, String date, String time, String status, String notes) {
            this.id = new SimpleStringProperty(id);
            this.doctor = new SimpleStringProperty(doctor);
            this.date = new SimpleStringProperty(date);
            this.time = new SimpleStringProperty(time);
            this.status = new SimpleStringProperty(status);
            this.notes = new SimpleStringProperty(notes);
        }

        public String getId() { return id.get(); }
        public String getDoctor() { return doctor.get(); }
        public String getDate() { return date.get(); }
        public String getTime() { return time.get(); }
        public String getStatus() { return status.get(); }
        public String getNotes() { return notes.get(); }
    }

    public static void show(Stage stage) {

        Label title = new Label("My Appointments");
        title.getStyleClass().add("title-label");

        TableView<AppointmentRow> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPrefHeight(350);

        TableColumn<AppointmentRow, String> c1 = new TableColumn<>("ID");
        c1.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getId()));

        TableColumn<AppointmentRow, String> c2 = new TableColumn<>("Doctor");
        c2.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDoctor()));

        TableColumn<AppointmentRow, String> c3 = new TableColumn<>("Date");
        c3.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDate()));

        TableColumn<AppointmentRow, String> c4 = new TableColumn<>("Time");
        c4.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTime()));

        TableColumn<AppointmentRow, String> c5 = new TableColumn<>("Status");
        c5.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStatus()));

        TableColumn<AppointmentRow, String> c6 = new TableColumn<>("Notes");
        c6.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNotes()));

        table.getColumns().addAll(c1, c2, c3, c4, c5, c6);

        Label message = new Label();

        // 🔥 LOAD DATA METHOD
        Runnable loadTable = () -> {
            ObservableList<AppointmentRow> list = FXCollections.observableArrayList();

            try (Connection con = DBConnection.getConnection()) {

                String sql = "SELECT a.appointment_id, d.full_name AS doctor_name, " +
                        "a.appointment_date, a.appointment_time, a.status, a.notes " +
                        "FROM appointments a " +
                        "JOIN patients p ON a.patient_id = p.patient_id " +
                        "JOIN doctors d ON a.doctor_id = d.doctor_id " +
                        "WHERE p.username = ? " +
                        "ORDER BY a.appointment_date, a.appointment_time";

                PreparedStatement ps = con.prepareStatement(sql);
                ps.setString(1, Session.username);

                ResultSet rs = ps.executeQuery();

                while (rs.next()) {
                    list.add(new AppointmentRow(
                            rs.getString("appointment_id"),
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

        // 🔥 CANCEL BUTTON
        Button cancelBtn = new Button("Cancel Appointment");

        cancelBtn.setOnAction(e -> {
            AppointmentRow selected = table.getSelectionModel().getSelectedItem();

            if (selected == null) {
                message.getStyleClass().clear();
                message.getStyleClass().add("error-label");
                message.setText("Please select an appointment.");
                return;
            }

            try (Connection con = DBConnection.getConnection()) {

                String sql = "UPDATE appointments SET status='Cancelled' WHERE appointment_id=?";
                PreparedStatement ps = con.prepareStatement(sql);
                ps.setInt(1, Integer.parseInt(selected.getId()));

                ps.executeUpdate();

                message.getStyleClass().clear();
                message.getStyleClass().add("success-label");
                message.setText("Appointment cancelled successfully.");

                loadTable.run(); // refresh table

            } catch (Exception ex) {
                ex.printStackTrace();
                message.getStyleClass().clear();
                message.getStyleClass().add("error-label");
                message.setText("Error cancelling appointment.");
            }
        });

        Button backBtn = new Button("Back");
        backBtn.getStyleClass().add("secondary-button");
        backBtn.setOnAction(e -> PatientDashboard.show(stage));

        VBox box = new VBox(15);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(25));
        box.getStyleClass().add("table-page-box");

        box.getChildren().addAll(title, table, cancelBtn, message, backBtn);

        VBox root = new VBox();
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(20));
        root.getChildren().add(box);

        Scene scene = new Scene(root, 950, 550);
        scene.getStylesheets().add(
                PatientAppointmentsPage.class.getResource("application.css").toExternalForm()
        );

        stage.setTitle("My Appointments");
        stage.setScene(scene);
        stage.show();
    }
}