package Clinic;

import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;

public class RegisterPatientForm {
    public void show() {
        Stage stage = new Stage();
        stage.setTitle("Register Patient");
        Label label = new Label("Feature not implemented yet!");
        Scene scene = new Scene(new StackPane(label), 300, 150);
        stage.setScene(scene);
        stage.show();
    }
}