package com.example.vitacare_login;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import javafx.scene.Scene;

public class DashboardController {
    @FXML private StackPane contentArea;
    @FXML private Button dashboardButton;
    @FXML private Button patientsButton;
    @FXML private Button visitsButton;
    @FXML private Button historyButton;

    private String loggedInUser;

    @FXML
    public void initialize() {

    }

    public void setLoggedInUser(String username) {
        setLoggedInUser(username, SessionManager.getRole());
    }

    public void setLoggedInUser(String username, String role) {
        this.loggedInUser = username;
        if (contentArea != null) {
            showDashboard();
        }
    }

    @FXML
    public void showDashboard() {
        loadPage("DashboardHome.fxml");
        activate(dashboardButton);
    }

    @FXML
    public void showPatients() {
        loadPage("Patients.fxml");
        activate(patientsButton);
    }

    @FXML
    public void showVisits() {
        loadPage("Visits.fxml");
        activate(visitsButton);
    }

    @FXML
    public void showMedicalHistory() {
        loadPage("MedicalHistory.fxml");
        activate(historyButton);
    }

    private void loadPage(String fxml) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/vitacare_login/" + fxml));
            Parent page = loader.load();
            if (loader.getController() instanceof DashboardHomeController) {
                ((DashboardHomeController) loader.getController()).setUser(loggedInUser);
            }
            contentArea.getChildren().setAll(page);
        } catch (Exception e) {
            e.printStackTrace();
            contentArea.getChildren().setAll(new Label("Unable to load this page."));
        }
    }

    private void activate(Button selected) {
        dashboardButton.getStyleClass().remove("nav-button-active");
        patientsButton.getStyleClass().remove("nav-button-active");
        visitsButton.getStyleClass().remove("nav-button-active");
        historyButton.getStyleClass().remove("nav-button-active");
        if (!selected.getStyleClass().contains("nav-button-active")) {
            selected.getStyleClass().add("nav-button-active");
        }
    }

    @FXML
    public void logout() {
        SessionManager.manualLogout();
    }
}
