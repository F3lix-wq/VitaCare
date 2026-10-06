package Login;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.PasswordField;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import com.example.vitacare_login.DashBoardController;

import java.util.Objects;
import java.sql.*;
import java.net.URL;

public class Controller {
    @FXML
    private TextField usernameTextField;
    @FXML
    private PasswordField passwordField;
    @FXML
    private TextField passwordTextField;
    @FXML
    private Button loginButton;
    @FXML
    private Label LoginMessageLabel;
    @FXML
    private Button togglePasswordButton;
    @FXML
    private ImageView eyeIcon;

    private int failedAttempts = 0;
    private boolean passwordVisible = false;

    private String validateLogin(String username, String password) {
        String url = "jdbc:mysql://localhost:3306/vitacare_login";
        String dbUser = "root";          
        String dbPassword = System.getenv("VITACARE_DB_PASSWORD");  

        String query = "SELECT role FROM users WHERE BINARY username = ? AND BINARY password = ? LIMIT 1";

        try (Connection conn = DriverManager.getConnection(url, dbUser, dbPassword);
             PreparedStatement stmt = conn.prepareStatement(query)) {

            stmt.setString(1, username);
            stmt.setString(2, password);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    String role = rs.getString("role");
                    return role == null || role.trim().isEmpty() ? "Staff" : role.trim();
                }
            }

         } catch (SQLException e) {
            LoginMessageLabel.setText("Database connection error.");
            LoginMessageLabel.setStyle("-fx-text-fill: red;");
            e.printStackTrace();
        }
        return null;
    }

    @FXML

    public void initialize() {
        // Make the login button the default button
        loginButton.setDefaultButton(true);

        // Optional: still allow Enter in text fields to trigger login
        usernameTextField.setOnKeyPressed(event -> {
            if (event.getCode() == javafx.scene.input.KeyCode.ENTER) {
                loginButtonOnAction();
            }
        });

        passwordField.setOnKeyPressed(event -> {
            if (event.getCode() == javafx.scene.input.KeyCode.ENTER) {
                loginButtonOnAction();
            }
        });

        passwordTextField.setOnKeyPressed(event -> {
            if (event.getCode() == javafx.scene.input.KeyCode.ENTER) {
                loginButtonOnAction();
            }
        });
    }

    public void togglePasswordVisibility() {
        if (passwordVisible) {
            // Hide password
            passwordField.setText(passwordTextField.getText());
            passwordField.setVisible(true);
            passwordTextField.setVisible(false);
            eyeIcon.setImage(new Image(Objects.requireNonNull(getClass().getResourceAsStream("/icons/eye_closed.png"))));
            passwordVisible = false;
        } else {
            // Show password
            passwordTextField.setText(passwordField.getText());
            passwordTextField.setVisible(true);
            passwordField.setVisible(false);
            eyeIcon.setImage(new Image(Objects.requireNonNull(getClass().getResourceAsStream("/icons/eye_open.png"))));
            passwordVisible = true;
        }
    }

    public void loginButtonOnAction() {
        String username = usernameTextField.getText();
        String password = passwordVisible ? passwordTextField.getText() : passwordField.getText();

        if (username == null || username.trim().isEmpty() ||
                password == null || password.trim().isEmpty()) {
            LoginMessageLabel.setText("Please enter relevant credentials.");
            LoginMessageLabel.setStyle("-fx-text-fill: red;");
            return;
            } 
        String role = validateLogin(username.trim(), password);

        if (role != null) {
            com.example.vitacare_login.Database.ensureSchema();
            failedAttempts = 0;
            com.example.vitacare_login.SessionManager.setUser(username.trim(), role);
            openDashboard(username.trim(), role);
        } else {
            if (failedAttempts >= 3) {
                LoginMessageLabel.setText("Login assistance required. Please contact an administrator.");
                LoginMessageLabel.setStyle("-fx-text-fill: red;");
                failedAttempts = 0;
            } else {
                LoginMessageLabel.setText("Invalid username or password.");
                LoginMessageLabel.setStyle("-fx-text-fill: red;");
                failedAttempts++;
            }
    }

    private void openDashboard(String username, String role) {
        try {
            // Load the FXML
            URL dashboardUrl = getClass().getResource("/com/example/vitacare_login/Dashboard.fxml");
            if (dashboardUrl == null) {
                throw new IllegalStateException("Dashboard.fxml was not found in the application resources.");
            }

            FXMLLoader loader = new FXMLLoader(dashboardUrl);
            Parent root = loader.load();

            // Get controller and pass username
            DashboardController controller = loader.getController();
            if (controller == null) {
                throw new IllegalStateException("DashboardController could not be created.");
            }
            controller.setLoggedInUser(username, role);

            Stage stage = (Stage) loginButton.getScene().getWindow();

            // Set up the new scene
            Scene dashboardScene = new Scene(root, 1200, 760);
            stage.setScene(dashboardScene);
            stage.setMaximized(true);
            stage.setTitle("VitaCare - Dashboard");
            stage.setMinWidth(1100);
            stage.setMinHeight(700);
            stage.setWidth(1200);
            stage.setHeight(760);
            stage.centerOnScreen();
            stage.show();

            // Start session manager
            com.example.vitacare_login.SessionManager.start(stage);

        } catch (Exception e) {
            e.printStackTrace();
            LoginMessageLabel.setText("Unable to open dashboard.");
            LoginMessageLabel.setStyle("-fx-text-fill: red;");
        }
    }
}
