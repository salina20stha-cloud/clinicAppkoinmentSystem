package application;

import database.DBConnection;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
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

public class AddDoctorPage {

    public static class DoctorRow {
        private final int doctorId;
        private final String username;
        private final SimpleStringProperty fullName;
        private final SimpleStringProperty specialization;
        private final SimpleStringProperty phone;
        private final SimpleStringProperty availableDays;

        public DoctorRow(int doctorId, String username, String fullName, String specialization, String phone, String availableDays) {
            this.doctorId = doctorId;
            this.username = username;
            this.fullName = new SimpleStringProperty(fullName);
            this.specialization = new SimpleStringProperty(specialization);
            this.phone = new SimpleStringProperty(phone);
            this.availableDays = new SimpleStringProperty(availableDays);
        }

        public int getDoctorId() { return doctorId; }
        public String getUsername() { return username; }
        public String getFullName() { return fullName.get(); }
        public String getSpecialization() { return specialization.get(); }
        public String getPhone() { return phone.get(); }
        public String getAvailableDays() { return availableDays.get(); }
    }

    public static void show(Stage stage) {
        Label formTitle = new Label("Doctor Management");
        formTitle.getStyleClass().add("panel-title");

        TextField fullNameField = new TextField();
        fullNameField.setPromptText("Doctor Full Name");

        TextField specializationField = new TextField();
        specializationField.setPromptText("Specialization");

        TextField phoneField = new TextField();
        phoneField.setPromptText("Phone");

        TextField daysField = new TextField();
        daysField.setPromptText("Available Days");

        TextField usernameField = new TextField();
        usernameField.setPromptText("Username");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Password");

        Button addBtn = new Button("Add Doctor");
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

        TableView<DoctorRow> table = new TableView<>();
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        table.setPrefHeight(500);

        TableColumn<DoctorRow, String> c1 = new TableColumn<>("Name");
        c1.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getFullName()));

        TableColumn<DoctorRow, String> c2 = new TableColumn<>("Specialization");
        c2.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getSpecialization()));

        TableColumn<DoctorRow, String> c3 = new TableColumn<>("Phone");
        c3.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getPhone()));

        TableColumn<DoctorRow, String> c4 = new TableColumn<>("Days");
        c4.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getAvailableDays()));

        TableColumn<DoctorRow, String> c5 = new TableColumn<>("Username");
        c5.setCellValueFactory(data -> new SimpleStringProperty(data.getValue().getUsername()));

        table.getColumns().addAll(c1, c2, c3, c4, c5);

        Runnable clearForm = () -> {
            fullNameField.clear();
            specializationField.clear();
            phoneField.clear();
            daysField.clear();
            usernameField.clear();
            passwordField.clear();
            table.getSelectionModel().clearSelection();
        };

        Runnable loadDoctors = () -> {
            ObservableList<DoctorRow> list = FXCollections.observableArrayList();

            try (Connection con = DBConnection.getConnection()) {
                String sql = "SELECT doctor_id, full_name, specialization, phone, available_days, username FROM doctors ORDER BY doctor_id DESC";
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery();

                while (rs.next()) {
                    list.add(new DoctorRow(
                            rs.getInt("doctor_id"),
                            rs.getString("username"),
                            rs.getString("full_name"),
                            rs.getString("specialization"),
                            rs.getString("phone"),
                            rs.getString("available_days")
                    ));
                }

                table.setItems(list);

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        };

        loadDoctors.run();

        table.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, selected) -> {
            if (selected != null) {
                fullNameField.setText(selected.getFullName());
                specializationField.setText(selected.getSpecialization());
                phoneField.setText(selected.getPhone());
                daysField.setText(selected.getAvailableDays());
                usernameField.setText(selected.getUsername());
                passwordField.clear();
            }
        });

        addBtn.setOnAction(e -> {
            String fullName = fullNameField.getText().trim();
            String specialization = specializationField.getText().trim();
            String phone = phoneField.getText().trim();
            String days = daysField.getText().trim();
            String username = usernameField.getText().trim();
            String password = passwordField.getText().trim();

            if (fullName.isEmpty() || specialization.isEmpty() || username.isEmpty() || password.isEmpty()) {
                message.getStyleClass().clear();
                message.getStyleClass().add("error-label");
                message.setText("Please fill all required fields.");
                return;
            }

            try (Connection con = DBConnection.getConnection()) {
                con.setAutoCommit(false);

                String userSql = "INSERT INTO users(full_name, username, password, role) VALUES (?, ?, ?, 'Doctor')";
                PreparedStatement userPs = con.prepareStatement(userSql);
                userPs.setString(1, fullName);
                userPs.setString(2, username);
                userPs.setString(3, password);
                userPs.executeUpdate();

                String doctorSql = "INSERT INTO doctors(full_name, specialization, phone, available_days, username) VALUES (?, ?, ?, ?, ?)";
                PreparedStatement doctorPs = con.prepareStatement(doctorSql);
                doctorPs.setString(1, fullName);
                doctorPs.setString(2, specialization);
                doctorPs.setString(3, phone);
                doctorPs.setString(4, days);
                doctorPs.setString(5, username);
                doctorPs.executeUpdate();

                con.commit();

                message.getStyleClass().clear();
                message.getStyleClass().add("success-label");
                message.setText("Doctor added successfully.");

                clearForm.run();
                loadDoctors.run();

            } catch (Exception ex) {
                ex.printStackTrace();
                message.getStyleClass().clear();
                message.getStyleClass().add("error-label");
                message.setText("Error adding doctor.");
            }
        });

        updateBtn.setOnAction(e -> {
            DoctorRow selected = table.getSelectionModel().getSelectedItem();

            if (selected == null) {
                message.getStyleClass().clear();
                message.getStyleClass().add("error-label");
                message.setText("Please select a doctor to update.");
                return;
            }

            String fullName = fullNameField.getText().trim();
            String specialization = specializationField.getText().trim();
            String phone = phoneField.getText().trim();
            String days = daysField.getText().trim();

            if (fullName.isEmpty() || specialization.isEmpty()) {
                message.getStyleClass().clear();
                message.getStyleClass().add("error-label");
                message.setText("Name and specialization are required.");
                return;
            }

            try (Connection con = DBConnection.getConnection()) {
                con.setAutoCommit(false);

                String userSql = "UPDATE users SET full_name=? WHERE username=?";
                PreparedStatement userPs = con.prepareStatement(userSql);
                userPs.setString(1, fullName);
                userPs.setString(2, selected.getUsername());
                userPs.executeUpdate();

                String doctorSql = "UPDATE doctors SET full_name=?, specialization=?, phone=?, available_days=? WHERE doctor_id=?";
                PreparedStatement doctorPs = con.prepareStatement(doctorSql);
                doctorPs.setString(1, fullName);
                doctorPs.setString(2, specialization);
                doctorPs.setString(3, phone);
                doctorPs.setString(4, days);
                doctorPs.setInt(5, selected.getDoctorId());
                doctorPs.executeUpdate();

                con.commit();

                message.getStyleClass().clear();
                message.getStyleClass().add("success-label");
                message.setText("Doctor updated successfully.");

                clearForm.run();
                loadDoctors.run();

            } catch (Exception ex) {
                ex.printStackTrace();
                message.getStyleClass().clear();
                message.getStyleClass().add("error-label");
                message.setText("Error updating doctor.");
            }
        });

        deleteBtn.setOnAction(e -> {
            DoctorRow selected = table.getSelectionModel().getSelectedItem();

            if (selected == null) {
                message.getStyleClass().clear();
                message.getStyleClass().add("error-label");
                message.setText("Please select a doctor to delete.");
                return;
            }

            try (Connection con = DBConnection.getConnection()) {
                con.setAutoCommit(false);

                String deleteDoctorSql = "DELETE FROM doctors WHERE doctor_id=?";
                PreparedStatement doctorPs = con.prepareStatement(deleteDoctorSql);
                doctorPs.setInt(1, selected.getDoctorId());
                doctorPs.executeUpdate();

                String deleteUserSql = "DELETE FROM users WHERE username=?";
                PreparedStatement userPs = con.prepareStatement(deleteUserSql);
                userPs.setString(1, selected.getUsername());
                userPs.executeUpdate();

                con.commit();

                message.getStyleClass().clear();
                message.getStyleClass().add("success-label");
                message.setText("Doctor deleted successfully.");

                clearForm.run();
                loadDoctors.run();

            } catch (Exception ex) {
                ex.printStackTrace();
                message.getStyleClass().clear();
                message.getStyleClass().add("error-label");
                message.setText("Error deleting doctor.");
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
                fullNameField,
                specializationField,
                phoneField,
                daysField,
                usernameField,
                passwordField,
                addBtn,
                updateBtn,
                deleteBtn,
                clearBtn,
                message,
                backBtn
        );

        Label listTitle = new Label("Doctor List");
        listTitle.getStyleClass().add("section-title");

        VBox rightPanel = new VBox(15);
        rightPanel.getStyleClass().add("right-panel");
        rightPanel.getChildren().addAll(listTitle, table);

        HBox mainLayout = new HBox(20);
        mainLayout.setAlignment(Pos.CENTER);
        mainLayout.setPadding(new Insets(20));
        mainLayout.getStyleClass().add("split-page");
        mainLayout.getChildren().addAll(leftPanel, rightPanel);

        Scene scene = new Scene(mainLayout, 1200, 700);
        scene.getStylesheets().add(AddDoctorPage.class.getResource("application.css").toExternalForm());

        stage.setTitle("Doctor Management");
        stage.setScene(scene);
        stage.show();
    }
}