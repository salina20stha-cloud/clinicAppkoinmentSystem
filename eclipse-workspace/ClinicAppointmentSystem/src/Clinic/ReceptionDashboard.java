package Clinic;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class ReceptionDashboard {
    private String username;

    public ReceptionDashboard(String username) {
        this.username = username;
    }

    public void show() {
        Stage stage = new Stage();
        stage.setTitle("Reception Dashboard");

        BorderPane root = new BorderPane();

        VBox sidebar = new VBox(15);
        sidebar.setPadding(new Insets(20));
        sidebar.setStyle("-fx-background-color: #f0f4f8;");
        sidebar.setPrefWidth(220);

        Label appName = new Label("MediCare");
        appName.setFont(new Font(20));

        Button dashboardBtn = new Button("Dashboard");
        Button addPatientBtn = new Button("Add Patient");
        Button viewPatientsBtn = new Button("View Patients");
        Button bookAppointmentBtn = new Button("Book Appointment");
        Button viewAppointmentsBtn = new Button("View Appointments");
        Button paymentBtn = new Button("Payment");
        Button logoutBtn = new Button("Logout");

        for (Button btn : new Button[]{
                dashboardBtn, addPatientBtn, viewPatientsBtn,
                bookAppointmentBtn, viewAppointmentsBtn,
                paymentBtn, logoutBtn}) {
            btn.setMaxWidth(Double.MAX_VALUE);
        }

        VBox.setVgrow(logoutBtn, Priority.ALWAYS);

        sidebar.getChildren().addAll(
                appName, dashboardBtn,
                addPatientBtn, viewPatientsBtn,
                bookAppointmentBtn, viewAppointmentsBtn,
                paymentBtn, logoutBtn
        );

        root.setLeft(sidebar);

        HBox topBar = new HBox(10);
        topBar.setPadding(new Insets(10));
        TextField searchField = new TextField();
        searchField.setPromptText("Search...");
        topBar.getChildren().add(searchField);
        root.setTop(topBar);

        VBox mainContent = new VBox(20);
        mainContent.setPadding(new Insets(20));

        Label welcomeLabel = new Label("Welcome " + username);
        welcomeLabel.setFont(new Font(18));

        mainContent.getChildren().add(welcomeLabel);
        root.setCenter(mainContent);

        addPatientBtn.setOnAction(e -> new AddPatientForm().show());

        viewPatientsBtn.setOnAction(e -> new ViewPatientsForm().show());

        bookAppointmentBtn.setOnAction(e -> new BookAppointmentForm().show());

        viewAppointmentsBtn.setOnAction(e -> new ViewAppointmentsForm().show());

        paymentBtn.setOnAction(e -> new PaymentForm().show());

        logoutBtn.setOnAction(e -> {
            stage.close();
            new LoginForm().show(new Stage());
        });

        Scene scene = new Scene(root, 900, 600);
        stage.setScene(scene);
        stage.show();
    }
}