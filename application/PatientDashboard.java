package application;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class PatientDashboard {

    public static void show(Stage stage) {
        Label title = new Label("Patient Dashboard");
        title.getStyleClass().add("title-label");

        Label welcome = new Label("Welcome, " + Session.fullName);
        welcome.getStyleClass().add("subtitle-label");

        Button bookAppointmentBtn = new Button("Book Appointment");
        Button myAppointmentsBtn = new Button("My Appointments");
        Button logoutBtn = new Button("Logout");

        bookAppointmentBtn.setMinWidth(220);
        myAppointmentsBtn.setMinWidth(220);
        logoutBtn.setMinWidth(220);

        logoutBtn.getStyleClass().add("secondary-button");

        bookAppointmentBtn.setOnAction(e -> BookAppointmentPage.show(stage));
        myAppointmentsBtn.setOnAction(e -> PatientAppointmentsPage.show(stage));
        logoutBtn.setOnAction(e -> {
            Session.clear();
            LoginPage.show(stage);
        });

        VBox box = new VBox(15);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(25));
        box.getStyleClass().add("dashboard-box");
        box.getChildren().addAll(title, welcome, bookAppointmentBtn, myAppointmentsBtn, logoutBtn);

        VBox root = new VBox();
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));
        root.getChildren().add(box);

        Scene scene = new Scene(root, 520, 410);
        scene.getStylesheets().add(PatientDashboard.class.getResource("application.css").toExternalForm());

        stage.setTitle("Patient Dashboard");
        stage.setScene(scene);
        stage.show();
    }
}