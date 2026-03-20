package Clinic;

import javafx.application.Application;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.stage.Stage;

public class BillingForm extends Application {

    @Override
    public void start(Stage stage) {
        stage.setTitle("Billing & Payments");

        BorderPane root = new BorderPane();

        VBox sidebar = new VBox(20);
        sidebar.setPadding(new Insets(20));
        sidebar.setStyle("-fx-background-color: #f0f4f8;");
        sidebar.setPrefWidth(220);

        Label appName = new Label("MediCare");
        appName.setFont(new Font(20));

        Button dashboardBtn = new Button("Dashboard");
        Button patientsBtn = new Button("Patients");
        Button doctorsBtn = new Button("Doctors");
        Button appointmentsBtn = new Button("Appointments");
        Button reportsBtn = new Button("Reports");
        Button billingBtn = new Button("Billing");
        Button messagesBtn = new Button("Messages");
        Button settingsBtn = new Button("Settings");
        Button logoutBtn = new Button("Logout");

        for (Button btn : new Button[]{dashboardBtn, patientsBtn, doctorsBtn, appointmentsBtn,
                reportsBtn, billingBtn, messagesBtn, settingsBtn, logoutBtn}) {
            btn.setMaxWidth(Double.MAX_VALUE);
        }

        VBox.setVgrow(logoutBtn, Priority.ALWAYS);
        sidebar.getChildren().addAll(appName, dashboardBtn, patientsBtn, doctorsBtn, appointmentsBtn,
                reportsBtn, billingBtn, messagesBtn, settingsBtn, logoutBtn);

        root.setLeft(sidebar);

        HBox topBar = new HBox(10);
        topBar.setPadding(new Insets(10));
        TextField searchField = new TextField();
        searchField.setPromptText("Search invoices or patients...");
        Button notifBtn = new Button("🔔");
        topBar.getChildren().addAll(searchField, notifBtn);
        root.setTop(topBar);

        VBox mainContent = new VBox(20);
        mainContent.setPadding(new Insets(20));

        Label title = new Label("Billing & Payments");
        title.setFont(new Font(24));

        HBox metricsBox = new HBox(15);
        metricsBox.setPadding(new Insets(10));

        VBox card1 = createCard("Total Revenue", "NPR 45,780");
        VBox card2 = createCard("This Month", "NPR 8,450");
        VBox card3 = createCard("Pending", "NPR 3,420");
        VBox card4 = createCard("Overdue", "NPR 1,250");

        metricsBox.getChildren().addAll(card1, card2, card3, card4);

        Button createInvoiceBtn = new Button("Create Invoice");
        createInvoiceBtn.setStyle("-fx-background-color: #007bff; -fx-text-fill: white;");
        createInvoiceBtn.setOnAction(e -> showMessage("Create Invoice Clicked"));

        HBox topRow = new HBox();
        topRow.getChildren().addAll(title, createInvoiceBtn);
        topRow.setSpacing(20);

        TableView<Invoice> table = new TableView<>();
        table.setPrefHeight(300);

        TableColumn<Invoice, String> idCol = new TableColumn<>("Invoice ID");
        idCol.setCellValueFactory(data -> data.getValue().idProperty());

        TableColumn<Invoice, String> patientCol = new TableColumn<>("Patient");
        patientCol.setCellValueFactory(data -> data.getValue().patientProperty());

        TableColumn<Invoice, String> doctorCol = new TableColumn<>("Doctor");
        doctorCol.setCellValueFactory(data -> data.getValue().doctorProperty());

        TableColumn<Invoice, String> serviceCol = new TableColumn<>("Service");
        serviceCol.setCellValueFactory(data -> data.getValue().serviceProperty());

        TableColumn<Invoice, String> dateCol = new TableColumn<>("Date");
        dateCol.setCellValueFactory(data -> data.getValue().dateProperty());

        TableColumn<Invoice, String> amountCol = new TableColumn<>("Amount");
        amountCol.setCellValueFactory(data -> data.getValue().amountProperty());

        TableColumn<Invoice, String> statusCol = new TableColumn<>("Status");
        statusCol.setCellValueFactory(data -> data.getValue().statusProperty());

        table.getColumns().addAll(idCol, patientCol, doctorCol, serviceCol, dateCol, amountCol, statusCol);

        ObservableList<Invoice> data = FXCollections.observableArrayList(
                new Invoice("INV-001", "John Doe", "Dr. Sarah Johnson", "Consultation", "20/02/2026", "$250", "Paid"),
                new Invoice("INV-002", "Jane Smith", "Dr. Alan Brown", "Checkup", "21/02/2026", "$150", "Pending")
        );
        table.setItems(data);

        mainContent.getChildren().addAll(topRow, metricsBox, table);
        root.setCenter(mainContent);

        Scene scene = new Scene(root, 1100, 600);
        stage.setScene(scene);
        stage.show();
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

    private void showMessage(String msg) {
        Stage popup = new Stage();
        popup.setTitle("Info");
        Label label = new Label(msg);
        label.setPadding(new Insets(20));
        Scene scene = new Scene(new StackPane(label), 300, 150);
        popup.setScene(scene);
        popup.show();
    }

    public static class Invoice {
        private final javafx.beans.property.SimpleStringProperty id, patient, doctor, service, date, amount, status;

        public Invoice(String id, String patient, String doctor, String service,
                       String date, String amount, String status) {
            this.id = new javafx.beans.property.SimpleStringProperty(id);
            this.patient = new javafx.beans.property.SimpleStringProperty(patient);
            this.doctor = new javafx.beans.property.SimpleStringProperty(doctor);
            this.service = new javafx.beans.property.SimpleStringProperty(service);
            this.date = new javafx.beans.property.SimpleStringProperty(date);
            this.amount = new javafx.beans.property.SimpleStringProperty(amount);
            this.status = new javafx.beans.property.SimpleStringProperty(status);
        }

        public javafx.beans.property.SimpleStringProperty idProperty() { return id; }
        public javafx.beans.property.SimpleStringProperty patientProperty() { return patient; }
        public javafx.beans.property.SimpleStringProperty doctorProperty() { return doctor; }
        public javafx.beans.property.SimpleStringProperty serviceProperty() { return service; }
        public javafx.beans.property.SimpleStringProperty dateProperty() { return date; }
        public javafx.beans.property.SimpleStringProperty amountProperty() { return amount; }
        public javafx.beans.property.SimpleStringProperty statusProperty() { return status; }
    }

    public static void main(String[] args) {
        launch(args);
    }
}