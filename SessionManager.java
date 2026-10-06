package com.example.vitacare_login;

import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.input.InputEvent;
import javafx.stage.Stage;
import javafx.util.Duration;

public final class SessionManager {
    private static final long TIMEOUT_MILLIS = 30L * 60L * 1000L;
    private static long lastActivity;
    private static Timeline timer;
    private static Stage stage;
    private static boolean loggingOut;
    private static String username;
    private static String role;

    private SessionManager() {}

    public static void setUser(String loggedInUsername, String loggedInRole) {
        username = loggedInUsername;
        role = (loggedInRole == null || loggedInRole.trim().isEmpty()) ? "Staff" : loggedInRole.trim();
    }

    public static String getUsername() {
        return username;
    }

    public static String getRole() {
        return role;
    } // New added user defaults to a staff role

    public static void start(Stage dashboardStage) {
        stop();
        stage = dashboardStage;
        loggingOut = false;
        touch();
        Scene scene = stage.getScene();
        scene.addEventFilter(InputEvent.ANY, e -> {
            if (!loggingOut) touch();
        });
        timer = new Timeline(new KeyFrame(Duration.seconds(1), e -> checkTimeout()));
        timer.setCycleCount(Timeline.INDEFINITE);
        timer.play();
    }

    private static void touch() { lastActivity = System.currentTimeMillis(); }

    private static void checkTimeout() {
        if (stage == null || stage.getScene() == null || loggingOut) return;
        if (System.currentTimeMillis() - lastActivity >= TIMEOUT_MILLIS) logout(true);
    }

    public static void stop() {
        if (timer != null) { timer.stop(); timer = null; }
        stage = null;
        loggingOut = false;
    }

    public static void manualLogout() { logout(false); }

    public static void logout() { logout(true); }

    private static void logout(boolean timedOut) {
        if (loggingOut || stage == null) return;
        loggingOut = true;
        if (timer != null) timer.stop();
        try {
            FXMLLoader loader = new FXMLLoader(SessionManager.class.getResource("/com/example/vitacare_login/Login.fxml"));
            Parent root = loader.load();
            Scene loginScene = new Scene(root, 600, 400);
            stage.setScene(loginScene);
            stage.setTitle("VitaCare - Login");
            stage.setResizable(false);
            stage.centerOnScreen();
            if (timedOut) {
                javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.INFORMATION,
                        "You have been logged out because there was no activity for 30 minutes.");
                alert.setTitle("Session Expired"); alert.setHeaderText("Session Timeout"); alert.showAndWait();
            }
        } catch (Exception e) { e.printStackTrace(); }
        finally { 
            stop();
            username = null;
            role = null;
        }
    }
}
