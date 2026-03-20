package Clinic;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class DoctorDashboard {
    private String doctorName;

    public DoctorDashboard(String doctorName) {
        this.doctorName = doctorName;
    }

    public void show() {
        Stage stage = new Stage();
        stage.setTitle("Doctor Dashboard");

        BorderPane root = new BorderPane();

        VBox sidebar = new VBox(20);
        sidebar.setPadding(new Insets(20));
        sidebar.setStyle("-fx-background-color: #f0f4f8;");
        sidebar.setPrefWidth(220);

        Label appName = new Label("MediCare");
        appName.setFont(new Font(20));

        Button dashboardBtn = new Button("Dashboard");
        Button patientsBtn = new Button("Patients");
        Button appointmentsBtn = new Button("Appointments");
        Button logoutBtn = new Button("Logout");

        for (Button btn : new Button[]{dashboardBtn, patientsBtn, appointmentsBtn, logoutBtn}) {
            btn.setMaxWidth(Double.MAX_VALUE);
        }

        VBox.setVgrow(logoutBtn, Priority.ALWAYS);
        sidebar.getChildren().addAll(appName, dashboardBtn, patientsBtn, appointmentsBtn, logoutBtn);
        root.setLeft(sidebar);

        HBox topBar = new HBox(10);
        topBar.setPadding(new Insets(10));
        TextField searchField = new TextField();
        searchField.setPromptText("Search patients...");
        topBar.getChildren().addAll(searchField);
        root.setTop(topBar);

        VBox mainContent = new VBox(20);
        mainContent.setPadding(new Insets(20));
        Label welcomeLabel = new Label("Welcome Dr. " + doctorName);
        welcomeLabel.setFont(new Font(18));
        mainContent.getChildren().add(welcomeLabel);
        root.setCenter(mainContent);

        Scene scene = new Scene(root, 900, 600);
        stage.setScene(scene);
        stage.show();

        dashboardBtn.setOnAction(e -> {
        });
        patientsBtn.setOnAction(e -> new ViewPatientsForm().show());
        appointmentsBtn.setOnAction(e -> new ViewAppointmentsForm().show());
        logoutBtn.setOnAction(e -> new LoginForm().show(stage));
    }
}