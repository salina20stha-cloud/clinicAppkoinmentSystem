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
import javafx.scene.control.PasswordField;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AddPatientPage {

    public static class PatientRow {
        private final int patientId;
        private final String username;
        private final SimpleStringProperty fullName;
        private final SimpleStringProperty age;
        private final SimpleStringProperty gender;
        private final SimpleStringProperty phone;
        private final SimpleStringProperty address;

        public PatientRow(int patientId, String username, String fullName, String age, String gender, String phone, String address) {
            this.patientId = patientId;
            this.username = username;
            this.fullName = new SimpleStringProperty(fullName);
            this.age = new SimpleStringProperty(age);
            this.gender = new SimpleStringProperty(gender);
            this.phone = new SimpleStringProperty(phone);
            this.address = new SimpleStringProperty(address);
        }

        public int getPatientId() { return patientId; }
        public String getUsername() { return username; }
        public String getFullName() { return fullName.get(); }
        public String getAge() { return age.get(); }
        public String getGender() { return gender.get(); }
        public String getPhone() { return phone.get(); }
        public String getAddress() { return address.get(); }
    }

    public static void show(Stage stage) {
        Label formTitle = new Label("Patient Management");
        formTitle.getStyleClass().add("panel-title");

        TextField nameField = new TextField();
        nameField.setPromptText("Patient Full Name");

        TextField ageField = new TextField();
        ageField.setPromptText("Age");

        ComboBox<String> genderBox = new ComboBox<>();
        genderBox.getItems().addAll("Male", "Female", "Other");
        genderBox.setPromptText("Gender");

        TextField phoneField = new TextField();
        phoneField.setPromptText("Phone");

        TextField addressField = new TextField();
        addressField.setPromptText("Address");

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");

        Button addBtn = new Button("Add Patient");
        Button updateBtn = new Button("Update");
        Button deleteBtn = new Button("Delete");
        Button clearBtn = new Button("Clear");
        Button backBtn = new Button("Back");

        addBtn.getStyleClass().add("small-button");
        updateBtn.getStyleClass().addAll("secondary-button", "small-button");
        deleteBtn.getStyleClass().addAll("secondary-button", "small-button");
        clearBtn.getStyleClass().addAll("secondary-button", "small-button");
        backBtn.getStyleClass().addAll("secondary-button", "small-button");

        Label message = new Label();

        TableView<PatientRow> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPrefHeight(500);

        TableColumn<PatientRow, String> c1 = new TableColumn<>("Name");
        c1.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getFullName()));

        TableColumn<PatientRow, String> c2 = new TableColumn<>("Age");
        c2.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getAge()));

        TableColumn<PatientRow, String> c3 = new TableColumn<>("Gender");
        c3.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getGender()));

        TableColumn<PatientRow, String> c4 = new TableColumn<>("Phone");
        c4.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getPhone()));

        TableColumn<PatientRow, String> c5 = new TableColumn<>("Address");
        c5.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getAddress()));

        TableColumn<PatientRow, String> c6 = new TableColumn<>("Username");
        c6.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getUsername()));

        table.getColumns().addAll(c1, c2, c3, c4, c5, c6);

        Runnable clearForm = () -> {
            nameField.clear();
            ageField.clear();
            genderBox.setValue(null);
            phoneField.clear();
            addressField.clear();
            usernameField.clear();
            passwordField.clear();
            table.getSelectionModel().clearSelection();
        };

        Runnable loadPatients = () -> {
            ObservableList<PatientRow> list = FXCollections.observableArrayList();

            try (Connection con = DBConnection.getConnection()) {
                String sql = "SELECT patient_id, full_name, age, gender, phone, address, username FROM patients ORDER BY patient_id DESC";
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery();

                while (rs.next()) {
                    list.add(new PatientRow(
                            rs.getInt("patient_id"),
                            rs.getString("username"),
                            rs.getString("full_name"),
                            String.valueOf(rs.getInt("age")),
                            rs.getString("gender"),
                            rs.getString("phone"),
                            rs.getString("address")
                    ));
                }

                table.setItems(list);

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        };

        loadPatients.run();

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, selected) -> {
            if (selected != null) {
                nameField.setText(selected.getFullName());
                ageField.setText(selected.getAge());
                genderBox.setValue(selected.getGender());
                phoneField.setText(selected.getPhone());
                addressField.setText(selected.getAddress());
                usernameField.setText(selected.getUsername());
                passwordField.clear();
            }
        });

        addBtn.setOnAction(e -> {
            String name = nameField.getText().trim();
            String ageText = ageField.getText().trim();
            String gender = genderBox.getValue();
            String phone = phoneField.getText().trim();
            String address = addressField.getText().trim();
            String username = usernameField.getText().trim();
            String password = passwordField.getText().trim();

            if (name.isEmpty() || ageText.isEmpty() || gender == null || username.isEmpty() || password.isEmpty()) {
                message.getStyleClass().clear();
                message.getStyleClass().add("error-label");
                message.setText("Please fill all required fields.");
                return;
            }

            try (Connection con = DBConnection.getConnection()) {
                con.setAutoCommit(false);

                String userSql = "INSERT INTO users(full_name, username, password, role) VALUES (?, ?, ?, 'Patient')";
                PreparedStatement userPs = con.prepareStatement(userSql);
                userPs.setString(1, name);
                userPs.setString(2, username);
                userPs.setString(3, password);
                userPs.executeUpdate();

                String patientSql = "INSERT INTO patients(full_name, age, gender, phone, address, username) VALUES (?, ?, ?, ?, ?, ?)";
                PreparedStatement patientPs = con.prepareStatement(patientSql);
                patientPs.setString(1, name);
                patientPs.setInt(2, Integer.parseInt(ageText));
                patientPs.setString(3, gender);
                patientPs.setString(4, phone);
                patientPs.setString(5, address);
                patientPs.setString(6, username);
                patientPs.executeUpdate();

                con.commit();

                message.getStyleClass().clear();
                message.getStyleClass().add("success-label");
                message.setText("Patient added successfully.");

                clearForm.run();
                loadPatients.run();

            } catch (Exception ex) {
                ex.printStackTrace();
                message.getStyleClass().clear();
                message.getStyleClass().add("error-label");
                message.setText("Error adding patient.");
            }
        });

        updateBtn.setOnAction(e -> {
            PatientRow selected = table.getSelectionModel().getSelectedItem();

            if (selected == null) {
                message.getStyleClass().clear();
                message.getStyleClass().add("error-label");
                message.setText("Please select a patient to update.");
                return;
            }

            String name = nameField.getText().trim();
            String ageText = ageField.getText().trim();
            String gender = genderBox.getValue();
            String phone = phoneField.getText().trim();
            String address = addressField.getText().trim();

            if (name.isEmpty() || ageText.isEmpty() || gender == null) {
                message.getStyleClass().clear();
                message.getStyleClass().add("error-label");
                message.setText("Please fill all required fields.");
                return;
            }

            try (Connection con = DBConnection.getConnection()) {
                con.setAutoCommit(false);

                String userSql = "UPDATE users SET full_name=? WHERE username=?";
                PreparedStatement userPs = con.prepareStatement(userSql);
                userPs.setString(1, name);
                userPs.setString(2, selected.getUsername());
                userPs.executeUpdate();

                String patientSql = "UPDATE patients SET full_name=?, age=?, gender=?, phone=?, address=? WHERE patient_id=?";
                PreparedStatement patientPs = con.prepareStatement(patientSql);
                patientPs.setString(1, name);
                patientPs.setInt(2, Integer.parseInt(ageText));
                patientPs.setString(3, gender);
                patientPs.setString(4, phone);
                patientPs.setString(5, address);
                patientPs.setInt(6, selected.getPatientId());
                patientPs.executeUpdate();

                con.commit();

                message.getStyleClass().clear();
                message.getStyleClass().add("success-label");
                message.setText("Patient updated successfully.");

                clearForm.run();
                loadPatients.run();

            } catch (Exception ex) {
                ex.printStackTrace();
                message.getStyleClass().clear();
                message.getStyleClass().add("error-label");
                message.setText("Error updating patient.");
            }
        });

        deleteBtn.setOnAction(e -> {
            PatientRow selected = table.getSelectionModel().getSelectedItem();

            if (selected == null) {
                message.getStyleClass().clear();
                message.getStyleClass().add("error-label");
                message.setText("Please select a patient to delete.");
                return;
            }

            try (Connection con = DBConnection.getConnection()) {
                con.setAutoCommit(false);

                String deletePatientSql = "DELETE FROM patients WHERE patient_id=?";
                PreparedStatement patientPs = con.prepareStatement(deletePatientSql);
                patientPs.setInt(1, selected.getPatientId());
                patientPs.executeUpdate();

                String deleteUserSql = "DELETE FROM users WHERE username=?";
                PreparedStatement userPs = con.prepareStatement(deleteUserSql);
                userPs.setString(1, selected.getUsername());
                userPs.executeUpdate();

                con.commit();

                message.getStyleClass().clear();
                message.getStyleClass().add("success-label");
                message.setText("Patient deleted successfully.");

                clearForm.run();
                loadPatients.run();

            } catch (Exception ex) {
                ex.printStackTrace();
                message.getStyleClass().clear();
                message.getStyleClass().add("error-label");
                message.setText("Error deleting patient.");
            }
        });

        clearBtn.setOnAction(e -> {
            clearForm.run();
            message.setText("");
        });

        backBtn.setOnAction(e -> AdminDashboard.show(stage));

        VBox leftPanel = new VBox(12);
        leftPanel.getStyleClass().add("left-panel");
        leftPanel.getChildren().addAll(
                formTitle,
                nameField,
                ageField,
                genderBox,
                phoneField,
                addressField,
                usernameField,
                passwordField,
                addBtn,
                updateBtn,
                deleteBtn,
                clearBtn,
                message,
                backBtn
        );

        Label listTitle = new Label("Patient List");
        listTitle.getStyleClass().add("section-title");

        VBox rightPanel = new VBox(15);
        rightPanel.getStyleClass().add("right-panel");
        rightPanel.getChildren().addAll(listTitle, table);

        HBox mainLayout = new HBox(20);
        mainLayout.setAlignment(Pos.CENTER);
        mainLayout.setPadding(new Insets(20));
        mainLayout.getStyleClass().add("split-page");
        mainLayout.getChildren().addAll(leftPanel, rightPanel);

        Scene scene = new Scene(mainLayout, 1250, 760);
        scene.getStylesheets().add(AddPatientPage.class.getResource("application.css").toExternalForm());

        stage.setTitle("Patient Management");
        stage.setScene(scene);
        stage.show();
    }
}