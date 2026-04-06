package application;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class DoctorDashboard {

    public static void show(Stage stage) {
        Label title = new Label("Doctor Dashboard");
        title.getStyleClass().add("title-label");

        Label welcome = new Label("Welcome, Dr. " + Session.fullName);
        welcome.getStyleClass().add("subtitle-label");

        Button myAppointmentsBtn = new Button("View My Appointments");
        Button logoutBtn = new Button("Logout");

        myAppointmentsBtn.setMinWidth(220);
        logoutBtn.setMinWidth(220);

        logoutBtn.getStyleClass().add("secondary-button");

        myAppointmentsBtn.setOnAction(e -> DoctorAppointmentsPage.show(stage));
        logoutBtn.setOnAction(e -> {
            Session.clear();
            LoginPage.show(stage);
        });

        VBox box = new VBox(15);
        box.setAlignment(Pos.CENTER);
        box.setPadding(new Insets(25));
        box.getStyleClass().add("dashboard-box");
        box.getChildren().addAll(title, welcome, myAppointmentsBtn, logoutBtn);

        VBox root = new VBox();
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));
        root.getChildren().add(box);

        Scene scene = new Scene(root, 520, 380);
        scene.getStylesheets().add(DoctorDashboard.class.getResource("application.css").toExternalForm());

        stage.setTitle("Doctor Dashboard");
        stage.setScene(scene);
        stage.show();
    }
}