package application;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class AdminDashboard {

    public static void show(Stage stage) {

        Label title = new Label("Admin Dashboard");
        title.getStyleClass().add("title-label");

        Label welcome = new Label("Welcome, " + Session.fullName);
        welcome.getStyleClass().add("subtitle-label");

        Button doctorManagementBtn = new Button("Doctor Management");
        Button patientManagementBtn = new Button("Patient Management");
        Button scheduleBtn = new Button("Schedule Appointment");   // ✅ NEW
        Button viewAppointmentsBtn = new Button("View All Appointments");
        Button logoutBtn = new Button("Logout");

        doctorManagementBtn.setMinWidth(220);
        patientManagementBtn.setMinWidth(220);
        scheduleBtn.setMinWidth(220);
        viewAppointmentsBtn.setMinWidth(220);
        logoutBtn.setMinWidth(220);

        logoutBtn.getStyleClass().add("secondary-button");

        // Navigation
        doctorManagementBtn.setOnAction(e -> AddDoctorPage.show(stage));
        patientManagementBtn.setOnAction(e -> AddPatientPage.show(stage));
        scheduleBtn.setOnAction(e -> AdminBookAppointmentPage.show(stage)); // ✅ NEW
        viewAppointmentsBtn.setOnAction(e -> ViewAppointmentsPage.show(stage));

        logoutBtn.setOnAction(e -> {
            Session.clear();
            LoginPage.show(stage);
        });

        VBox box = new VBox(15);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(25));
        box.getStyleClass().add("dashboard-box");

        box.getChildren().addAll(
                title,
                welcome,
                doctorManagementBtn,
                patientManagementBtn,
                scheduleBtn,          // ✅ NEW ADDED
                viewAppointmentsBtn,
                logoutBtn
        );

        VBox root = new VBox();
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));
        root.getChildren().add(box);

        Scene scene = new Scene(root, 520, 480);
        scene.getStylesheets().add(AdminDashboard.class.getResource("application.css").toExternalForm());

        stage.setTitle("Admin Dashboard");
        stage.setScene(scene);
        stage.show();
    }
}