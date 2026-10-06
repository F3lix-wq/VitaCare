module com.example.vitacare_login {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires java.sql;

    opens com.example.vitacare_login to javafx.fxml;
    opens com.example.vitacare_login.model to javafx.base;
    exports com.example.vitacare_login;
    exports com.example.vitacare_login.model;
    exports com.example.vitacare_login.dao;

    exports Login;
    opens Login to javafx.fxml;
}
