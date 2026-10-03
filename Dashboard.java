
package com.example.vitacare_login;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Dashboard extends Application{

    @Override
    public void start(Stage primarystage) throws Exception {
        FXMLLoader fxmlLoader = new FXMLLoader(LoginPage.class.getResource("Dashboard.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 876, 547);
        primarystage.setTitle("Home Page");
        primarystage.setScene(scene);

        primarystage.setResizable(false); // disable window resizing
        primarystage.show();
    }

}
