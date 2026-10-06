package com.example.vitacare_login;

import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.StackPane;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.util.Duration;
import javafx.beans.value.ChangeListener;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static com.example.vitacare_login.SessionManager.getRole;

public class DashboardHomeController {
    @FXML private Label welcomeLabel;
    @FXML private Label totalPatientsLabel;
    @FXML private Label activePatientsLabel;
    @FXML private Label inactivePatientsLabel;
    @FXML private Label currentDateLabel;
    @FXML private Label currentTimeLabel;

    private Timeline clock;

    private String user;

    @FXML
    public void initialize() {
        refreshStats();
        updateClock();
        clock = new Timeline(new KeyFrame(Duration.seconds(1), e -> updateClock()));
        clock.setCycleCount(Timeline.INDEFINITE);
        clock.play();
    }

    public void setUser(String user) {
        this.user = user;
        String role = getRole();
        welcomeLabel.setText(user == null || user.trim().isEmpty()
                ? "Welcome back."
                : "Welcome back, " + role +" " + user + ".");
    }


    private void updateClock() {
        LocalDateTime now = LocalDateTime.now();
        currentDateLabel.setText(now.format(DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy")));
        currentTimeLabel.setText(now.format(DateTimeFormatter.ofPattern("HH:mm:ss")));
    }

    private void refreshStats() {
        try {
            totalPatientsLabel.setText(String.valueOf(Database.getPatientCount()));
            activePatientsLabel.setText(String.valueOf(Database.getPatientCountByStatus("Active")));
            inactivePatientsLabel.setText(String.valueOf(Database.getPatientCountByStatus("Inactive")));
        } catch (Exception e) {
            totalPatientsLabel.setText("—");
            activePatientsLabel.setText("—");
            inactivePatientsLabel.setText("—");
        }
    }

    @FXML
    public void addPatient() {
        openFromDashboard("Patients.fxml");
    }

    @FXML
    public void searchPatients() {
        openFromDashboard("Patients.fxml");
    }

    @FXML
    public void addVisit() {
        openFromDashboard("Visits.fxml");
    }

    @FXML
    public void recentVisits() {
        openFromDashboard("Visits.fxml");
    }

    private void openFromDashboard(String file) {
        try {
            Parent page = FXMLLoader.load(getClass().getResource("/com/example/vitacare_login/" + file));
            StackPane area = (StackPane) welcomeLabel.getScene().lookup("#contentArea");
            if (area != null) area.getChildren().setAll(page);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
