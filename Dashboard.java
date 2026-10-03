
package com.example.vitacare_login;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class Dashboard extends Application{

    @Override
    public void start(Stage primarystage) throws Exception {
        FXMLLoader fxmlLoader = new FXMLLoader(LoginPage.class.getResource("Dashboard.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1200, 760); //Changed screen size
        primarystage.setTitle("VitaCare-Home");
        primarystage.setScene(scene);
        primaryStage.setMinWidth(1100);
        primaryStage.setMinHeight(700);

        //primarystage.setResizable(false); // For window size adjustment
        primarystage.show();
    }

}
