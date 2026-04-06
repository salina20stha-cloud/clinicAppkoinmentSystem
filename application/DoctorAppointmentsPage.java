package application;

import database.DBConnection;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class DoctorAppointmentsPage {

    public static class AppointmentRow {
        private final SimpleStringProperty id;
        private final SimpleStringProperty patient;
        private final SimpleStringProperty date;
        private final SimpleStringProperty time;
        private final SimpleStringProperty status;
        private final SimpleStringProperty notes;

        public AppointmentRow(String id, String patient, String date, String time, String status, String notes) {
            this.id = new SimpleStringProperty(id);
            this.patient = new SimpleStringProperty(patient);
            this.date = new SimpleStringProperty(date);
            this.time = new SimpleStringProperty(time);
            this.status = new SimpleStringProperty(status);
            this.notes = new SimpleStringProperty(notes);
        }

        public String getId() { return id.get(); }
        public String getPatient() { return patient.get(); }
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
        table.setPrefHeight(320);
        table.setMaxWidth(Double.MAX_VALUE);

        TableColumn<AppointmentRow, String> c1 = new TableColumn<>("ID");
        c1.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getId()));

        TableColumn<AppointmentRow, String> c2 = new TableColumn<>("Patient");
        c2.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getPatient()));

        TableColumn<AppointmentRow, String> c3 = new TableColumn<>("Date");
        c3.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getDate()));

        TableColumn<AppointmentRow, String> c4 = new TableColumn<>("Time");
        c4.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getTime()));

        TableColumn<AppointmentRow, String> c5 = new TableColumn<>("Status");
        c5.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getStatus()));

        TableColumn<AppointmentRow, String> c6 = new TableColumn<>("Notes");
        c6.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getNotes()));

        table.getColumns().addAll(c1, c2, c3, c4, c5, c6);

        ComboBox<String> statusBox = new ComboBox<>();
        statusBox.getItems().addAll("Booked", "Completed", "Cancelled");
        statusBox.setPromptText("Select Status");

        TextField notesField = new TextField();
        notesField.setPromptText("Doctor Notes");

        Button updateBtn = new Button("Update Selected Appointment");
        Button refreshBtn = new Button("Refresh");
        Button backBtn = new Button("Back");

        refreshBtn.getStyleClass().add("secondary-button");
        backBtn.getStyleClass().add("secondary-button");

        Label message = new Label();

        Runnable loadTable = () -> {
            ObservableList<AppointmentRow> list = FXCollections.observableArrayList();

            try (Connection con = DBConnection.getConnection()) {
                String sql = "SELECT a.appointment_id, p.full_name AS patient_name, a.appointment_date, " +
                        "a.appointment_time, a.status, a.notes " +
                        "FROM appointments a " +
                        "JOIN patients p ON a.patient_id = p.patient_id " +
                        "JOIN doctors d ON a.doctor_id = d.doctor_id " +
                        "WHERE d.username = ? " +
                        "ORDER BY a.appointment_date, a.appointment_time";

                PreparedStatement ps = con.prepareStatement(sql);
                ps.setString(1, Session.username);
                ResultSet rs = ps.executeQuery();

                while (rs.next()) {
                    list.add(new AppointmentRow(
                            rs.getString("appointment_id"),
                            rs.getString("patient_name"),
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

        updateBtn.setOnAction(e -> {
            AppointmentRow selected = table.getSelectionModel().getSelectedItem();

            if (selected == null) {
                message.getStyleClass().clear();
                message.getStyleClass().add("error-label");
                message.setText("Please select an appointment.");
                return;
            }

            String status = statusBox.getValue();
            String notes = notesField.getText().trim();

            if (status == null) {
                message.getStyleClass().clear();
                message.getStyleClass().add("error-label");
                message.setText("Please select status.");
                return;
            }

            try (Connection con = DBConnection.getConnection()) {
                String sql = "UPDATE appointments SET status=?, notes=? WHERE appointment_id=?";
                PreparedStatement ps = con.prepareStatement(sql);
                ps.setString(1, status);
                ps.setString(2, notes);
                ps.setInt(3, Integer.parseInt(selected.getId()));

                int rows = ps.executeUpdate();

                if (rows > 0) {
                    message.getStyleClass().clear();
                    message.getStyleClass().add("success-label");
                    message.setText("Appointment updated successfully.");
                    statusBox.setValue(null);
                    notesField.clear();
                    loadTable.run();
                }

            } catch (Exception ex) {
                ex.printStackTrace();
                message.getStyleClass().clear();
                message.getStyleClass().add("error-label");
                message.setText("Error updating appointment.");
            }
        });

        refreshBtn.setOnAction(e -> loadTable.run());
        backBtn.setOnAction(e -> DoctorDashboard.show(stage));

        VBox box = new VBox(12);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(25));
        box.getStyleClass().add("table-page-box");
        box.getChildren().addAll(title, table, statusBox, notesField, updateBtn, refreshBtn, backBtn, message);

        VBox root = new VBox();
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(20));
        root.getChildren().add(box);

        Scene scene = new Scene(root, 900, 620);
        scene.getStylesheets().add(DoctorAppointmentsPage.class.getResource("application.css").toExternalForm());

        stage.setTitle("Doctor Appointments");
        stage.setScene(scene);
        stage.show();
    }
}