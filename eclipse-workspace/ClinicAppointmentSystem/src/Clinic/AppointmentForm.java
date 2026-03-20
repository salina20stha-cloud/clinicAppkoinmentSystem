package Clinic;

import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import javafx.stage.Stage;

import java.sql.*;

public class AppointmentForm {

    public void start(Stage stage) {

        GridPane gp = new GridPane();

        TextField pid = new TextField();
        TextField did = new TextField();
        TextField date = new TextField();
        TextField time = new TextField();

        Button book = new Button("Book");

        gp.add(new Label("Patient ID"), 0, 0);
        gp.add(pid, 1, 0);
        gp.add(new Label("Doctor ID"), 0, 1);
        gp.add(did, 1, 1);
        gp.add(new Label("Date"), 0, 2);
        gp.add(date, 1, 2);
        gp.add(new Label("Time"), 0, 3);
        gp.add(time, 1, 3);
        gp.add(book, 1, 4);

        book.setOnAction(e -> {
            try {
                Connection con = DBConnection.getConnection();

                PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO appointments(patient_id, doctor_id, date, time) VALUES (?,?,?,?)"
                );

                ps.setInt(1, Integer.parseInt(pid.getText()));
                ps.setInt(2, Integer.parseInt(did.getText()));
                ps.setString(3, date.getText());
                ps.setString(4, time.getText());

                ps.executeUpdate();
                System.out.println("Appointment Booked!");

            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });

        stage.setScene(new Scene(gp, 300, 250));
    }
}