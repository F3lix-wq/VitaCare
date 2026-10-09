package com.example.vitacare_login;

import java.sql.*;

public final class Database {
    private static final String URL = "jdbc:mysql://localhost:3306/vitacare_login";
    private static final String USER = "root";
    private static final String PASSWORD = System.getenv("VITACARE_DB_PASSWORD");

    private Database() {}

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void ensureSchema() {
        try (Connection c = getConnection(); Statement s = c.createStatement()) {

            s.executeUpdate("CREATE TABLE IF NOT EXISTS users (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, " +
                    "username VARCHAR(50) NOT NULL UNIQUE, " +
                    "password VARCHAR(255) NOT NULL, " +
                    "role VARCHAR(30) NOT NULL DEFAULT 'Staff')");
            addColumnIfMissing(c, "users", "role", "VARCHAR(30) NOT NULL DEFAULT 'Staff'");
            
            s.executeUpdate("CREATE TABLE IF NOT EXISTS patients (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, patient_id VARCHAR(30) NOT NULL UNIQUE, " +
                    "first_name VARCHAR(80) NOT NULL, last_name VARCHAR(80) NOT NULL, date_of_birth DATE NOT NULL, " +
                    "gender VARCHAR(30), phone VARCHAR(30), address VARCHAR(255), " +
                    "next_of_kin_name VARCHAR(120), next_of_kin_phone VARCHAR(30), " +
                    "registration_date DATE NOT NULL DEFAULT (CURRENT_DATE), status VARCHAR(20) NOT NULL DEFAULT 'Active')");
            addColumnIfMissing(c, "patients", "next_of_kin_name", "VARCHAR(120)");
            addColumnIfMissing(c, "patients", "next_of_kin_phone", "VARCHAR(30)");
            addColumnIfMissing(c, "patients", "registration_date", "DATE NOT NULL DEFAULT (CURRENT_DATE)");

            s.executeUpdate("CREATE TABLE IF NOT EXISTS visits (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY, patient_id VARCHAR(30) NOT NULL, visit_date DATE NOT NULL, " +
                    "visit_time VARCHAR(20), reason VARCHAR(255), " +
                    "CONSTRAINT fk_visits_patient_vitacare FOREIGN KEY (patient_id) REFERENCES patients(patient_id) " +
                    "ON UPDATE CASCADE ON DELETE CASCADE)");
            s.executeUpdate("CREATE TABLE IF NOT EXISTS medical_history (" +
                    "patient_id VARCHAR(30) PRIMARY KEY, allergies TEXT, chronic_conditions TEXT, previous_surgeries TEXT, " +
                    "ongoing_treatments TEXT, CONSTRAINT fk_history_patient_vitacare FOREIGN KEY (patient_id) " +
                    "REFERENCES patients(patient_id) ON UPDATE CASCADE ON DELETE CASCADE)");
            addColumnIfMissing(c, "medical_history", "ongoing_treatments", "TEXT");
        } catch (SQLException e) {
            System.err.println("VitaCare database schema check failed: " + e.getMessage());
        }
    }

    private static void addColumnIfMissing(Connection c, String table, String column, String definition) {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA=DATABASE() AND TABLE_NAME=? AND COLUMN_NAME=?")) {
            ps.setString(1, table); ps.setString(2, column);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                if (rs.getInt(1) == 0) {
                    try (Statement s = c.createStatement()) {
                        s.executeUpdate("ALTER TABLE " + table + " ADD COLUMN " + column + " " + definition);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Could not add column " + column + ": " + e.getMessage());
        }
    }

    public static int getPatientCount() throws SQLException {
        String sql = "SELECT COUNT(*) FROM patients";
        try (Connection c = getConnection(); PreparedStatement s = c.prepareStatement(sql); ResultSet r = s.executeQuery()) {
            r.next(); return r.getInt(1);
        }
    }

    public static int getPatientCountByStatus(String status) throws SQLException {
        String sql = "SELECT COUNT(*) FROM patients WHERE status = ?";
        try (Connection c = getConnection(); PreparedStatement s = c.prepareStatement(sql)) {
            s.setString(1, status);
            try (ResultSet r = s.executeQuery()) { r.next(); return r.getInt(1); }
        }
    }

    public static boolean patientExists(String patientId) throws SQLException {
        String sql = "SELECT 1 FROM patients WHERE patient_id=? LIMIT 1";
        try (Connection c=getConnection(); PreparedStatement s=c.prepareStatement(sql)) {
            s.setString(1, patientId);
            try (ResultSet r=s.executeQuery()) { return r.next(); }
        }
    }
}
