package Clinic;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class AdminDashboard {
    private String username;

    public AdminDashboard(String username) {
        this.username = username;
    }

    public void show() {
        Stage stage = new Stage();
        stage.setTitle("Admin Dashboard");

        BorderPane root = new BorderPane();

       
        VBox sidebar = new VBox(20);
        sidebar.setPadding(new Insets(20));
        sidebar.setStyle("-fx-background-color: #f0f4f8;");
        sidebar.setPrefWidth(220);

        Label appName = new Label("MediCare");
        appName.setFont(new Font(20));

        // Functional buttons only
        Button dashboardBtn = new Button("Dashboard");
        Button patientsBtn = new Button("Patients");
        Button doctorsBtn = new Button("Doctors");
        Button appointmentsBtn = new Button("Appointments");
        Button billingBtn = new Button("Billing");
        Button logoutBtn = new Button("Logout");

        for (Button btn : new Button[]{dashboardBtn, patientsBtn, doctorsBtn, appointmentsBtn,
                billingBtn, logoutBtn}) {
            btn.setMaxWidth(Double.MAX_VALUE);
        }

        VBox.setVgrow(logoutBtn, Priority.ALWAYS);

        sidebar.getChildren().addAll(appName, dashboardBtn, patientsBtn, doctorsBtn,
                appointmentsBtn, billingBtn, logoutBtn);

        root.setLeft(sidebar);

        HBox topBar = new HBox(10);
        topBar.setPadding(new Insets(10));
        TextField searchField = new TextField();
        searchField.setPromptText("Search patients, appointments...");
        topBar.getChildren().addAll(searchField);
        root.setTop(topBar);

        VBox mainContent = new VBox(20);
        mainContent.setPadding(new Insets(20));

        Label welcomeLabel = new Label("Welcome Admin: " + username);
        welcomeLabel.setFont(new Font(18));

      
        HBox metricsBox = new HBox(15);
        VBox card1 = createCard("Today's Appointments", "6");
        VBox card2 = createCard("Pending Reviews", "12");
        VBox card3 = createCard("Total Patients", "342");
        VBox card4 = createCard("Avg. Consultation Time", "28 min");
        metricsBox.getChildren().addAll(card1, card2, card3, card4);

        mainContent.getChildren().addAll(welcomeLabel, metricsBox);
        root.setCenter(mainContent);

        Scene scene = new Scene(root, 1000, 600);
        stage.setScene(scene);
        stage.show();

        dashboardBtn.setOnAction(e -> {
            // dashboard logic
        });
        patientsBtn.setOnAction(e -> new ViewPatientsForm().show());
        appointmentsBtn.setOnAction(e -> new ViewAppointmentsForm().show());
        doctorsBtn.setOnAction(e -> new ViewDoctorsForm().show());
        billingBtn.setOnAction(e -> {
            try { new BillingForm().start(new Stage()); } catch (Exception ex) { ex.printStackTrace(); }
        });
        logoutBtn.setOnAction(e -> new LoginForm().show(stage));
    }

    private VBox createCard(String title, String value) {
        VBox card = new VBox(5);
        card.setPadding(new Insets(15));
        card.setStyle("-fx-background-color: white; -fx-border-color: #ddd; -fx-border-radius: 5; -fx-background-radius: 5;");
        Label titleLabel = new Label(title);
        titleLabel.setFont(new Font(14));
        Label valueLabel = new Label(value);
        valueLabel.setFont(new Font(18));
        card.getChildren().addAll(titleLabel, valueLabel);
        return card;
    }
}