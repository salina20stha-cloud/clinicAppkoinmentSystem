package application;

import database.DBConnection;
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

public class AdminBookAppointmentPage {

    // ===== INNER CLASS FOR COMBO ITEMS =====
    static class Item {
        int id;
        String name;

        Item(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    // ===== MAIN UI METHOD =====
    public static void show(Stage stage) {

        // ===== TITLE =====
        Label title = new Label("Schedule Appointment");
        title.getStyleClass().add("title-label");

        // ===== INPUT FIELDS =====
        ComboBox<Item> patientBox = new ComboBox<>();
        patientBox.setPromptText("Select Patient");

        ComboBox<Item> doctorBox = new ComboBox<>();
        doctorBox.setPromptText("Select Doctor");

        DatePicker datePicker = new DatePicker();
        datePicker.setPromptText("Select Date");

        ComboBox<String> timeBox = new ComboBox<>();
        timeBox.getItems().addAll(
                "09:00 AM",
                "10:00 AM",
                "11:00 AM",
                "02:00 PM",
                "03:00 PM",
                "04:00 PM"
        );
        timeBox.setPromptText("Select Time");

        // ===== BUTTONS =====
        Button scheduleBtn = new Button("Schedule Appointment");
        Button backBtn = new Button("Back");

        backBtn.getStyleClass().add("secondary-button");

        // ===== MESSAGE LABEL =====
        Label message = new Label();

        // ===== LOAD DATA =====
        loadPatients(patientBox);
        loadDoctors(doctorBox);

        // ===== SCHEDULE ACTION =====
        scheduleBtn.setOnAction(e -> {

            if (patientBox.getValue() == null ||
                doctorBox.getValue() == null ||
                datePicker.getValue() == null ||
                timeBox.getValue() == null) {

                message.getStyleClass().clear();
                message.getStyleClass().add("error-label");
                message.setText("Please fill all fields.");
                return;
            }

            try (Connection con = DBConnection.getConnection()) {

                String sql = "INSERT INTO appointments(patient_id, doctor_id, appointment_date, appointment_time, status, notes) VALUES (?, ?, ?, ?, 'Booked', '')";
                PreparedStatement ps = con.prepareStatement(sql);

                ps.setInt(1, patientBox.getValue().id);
                ps.setInt(2, doctorBox.getValue().id);
                ps.setDate(3, java.sql.Date.valueOf(datePicker.getValue()));
                ps.setString(4, timeBox.getValue());

                ps.executeUpdate();

                message.getStyleClass().clear();
                message.getStyleClass().add("success-label");
                message.setText("Appointment scheduled successfully!");

                // Clear fields
                patientBox.setValue(null);
                doctorBox.setValue(null);
                datePicker.setValue(null);
                timeBox.setValue(null);

            } catch (Exception ex) {
                ex.printStackTrace();

                message.getStyleClass().clear();
                message.getStyleClass().add("error-label");
                message.setText("Error scheduling appointment.");
            }
        });

        // ===== BACK BUTTON =====
        backBtn.setOnAction(e -> AdminDashboard.show(stage));

        // ===== FORM BOX =====
        VBox formBox = new VBox(15);
        formBox.setAlignment(Pos.CENTER);
        formBox.setPadding(new Insets(25));
        formBox.getStyleClass().add("form-box");

        formBox.getChildren().addAll(
                title,
                patientBox,
                doctorBox,
                datePicker,
                timeBox,
                scheduleBtn,
                backBtn,
                message
        );

        // ===== ROOT =====
        VBox root = new VBox();
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));
        root.getChildren().add(formBox);

        // ===== SCENE =====
        Scene scene = new Scene(root, 520, 500);
        scene.getStylesheets().add(
                AdminBookAppointmentPage.class.getResource("application.css").toExternalForm()
        );

        stage.setTitle("Admin - Schedule Appointment");
        stage.setScene(scene);
        stage.show();
    }

    // ===== LOAD PATIENTS =====
    private static void loadPatients(ComboBox<Item> box) {
        ObservableList<Item> list = FXCollections.observableArrayList();

        try (Connection con = DBConnection.getConnection()) {
            String sql = "SELECT patient_id, full_name FROM patients ORDER BY full_name";
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(new Item(
                        rs.getInt("patient_id"),
                        rs.getString("full_name")
                ));
            }

            box.setItems(list);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ===== LOAD DOCTORS =====
    private static void loadDoctors(ComboBox<Item> box) {
        ObservableList<Item> list = FXCollections.observableArrayList();

        try (Connection con = DBConnection.getConnection()) {
            String sql = "SELECT doctor_id, full_name FROM doctors ORDER BY full_name";
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                list.add(new Item(
                        rs.getInt("doctor_id"),
                        rs.getString("full_name")
                ));
            }

            box.setItems(list);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}