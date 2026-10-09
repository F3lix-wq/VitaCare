package com.example.vitacare_login;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Dashboard extends Application {
    @Override
    public void start(Stage primaryStage) throws Exception {
        FXMLLoader fxmlLoader = new FXMLLoader(
                Dashboard.class.getResource("/com/example/vitacare_login/Dashboard.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1200, 760);
        primaryStage.setTitle("VitaCare - Dashboard");
        primaryStage.setScene(scene);
        primaryStage.setMinWidth(1100);
        primaryStage.setMinHeight(700);
        primaryStage.show();
    }
}
