package Clinic;

import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {

    @Override
    public void start(Stage primaryStage) {
        new LoginForm().show(primaryStage);
    }

    public static void main(String[] args) {
        launch(args);
    }
}