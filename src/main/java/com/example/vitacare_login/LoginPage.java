package com.example.vitacare_login;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class LoginPage extends Application {

    @Override
    public void start(Stage primarystage) throws Exception {
        Database.ensureSchema();
        FXMLLoader fxmlLoader = new FXMLLoader(LoginPage.class.getResource("Login.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 600, 400);
        primarystage.setTitle("Login Authentication");
        primarystage.setScene(scene);

        primarystage.setResizable(false);// window resizing enabled
        primarystage.show();
    }

}
