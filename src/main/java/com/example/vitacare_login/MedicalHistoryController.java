package com.example.vitacare_login;

import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.sql.*;

public class MedicalHistoryController {
    @FXML private TextField patientIdField;
    @FXML private TextArea allergiesArea, conditionsArea, surgeriesArea, treatmentsArea;
    @FXML private Label messageLabel;
    @FXML private Button saveButton;

    @FXML
    public void initialize() {
        String role = SessionManager.getRole();
        boolean canEdit = "Doctor".equalsIgnoreCase(role) || "Nurse".equalsIgnoreCase(role);

        allergiesArea.setEditable(canEdit);
        conditionsArea.setEditable(canEdit);
        surgeriesArea.setEditable(canEdit);
        treatmentsArea.setEditable(canEdit);

        if (saveButton != null) {
            saveButton.setDisable(!canEdit);
        }
    }

    @FXML public void goBack(){
        try {
            javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/com/example/vitacare_login/DashboardHome.fxml"));
            javafx.scene.Parent page = loader.load();
            javafx.scene.layout.StackPane area = (javafx.scene.layout.StackPane) patientIdField.getScene().lookup("#contentArea");
            if(area != null) area.getChildren().setAll(page);
        } catch(Exception e){ e.printStackTrace(); }
    }

    @FXML public void loadHistory() {
        String patientId=patientIdField.getText().trim();
        if(patientId.isEmpty()){ messageLabel.setText("Enter a Patient ID first."); return; }
        try {
            if (!Database.patientExists(patientId)) {
                messageLabel.setText("This patient does not exist. Register the patient before adding medical history.");
                clearAreas(); return;
            }
            String sql="SELECT allergies,chronic_conditions,previous_surgeries,ongoing_treatments FROM medical_history WHERE patient_id=?";
            try(Connection c=Database.getConnection();PreparedStatement s=c.prepareStatement(sql)){
                s.setString(1,patientId);
                try(ResultSet r=s.executeQuery()){
                    if(r.next()){
                        allergiesArea.setText(r.getString(1)); conditionsArea.setText(r.getString(2));
                        surgeriesArea.setText(r.getString(3)); treatmentsArea.setText(r.getString(4));
                        messageLabel.setText("History loaded.");
                    } else {
                        clearAreas(); messageLabel.setText("No history found for this patient. You can create it.");
                    }
                }
            }
        }catch(Exception e){messageLabel.setText("Could not load history.");e.printStackTrace();}
    }

    @FXML public void saveHistory() {
        String role = SessionManager.getRole();
        if (!"Doctor".equalsIgnoreCase(role) && !"Nurse".equalsIgnoreCase(role)) {
            messageLabel.setText("Only medical practitioners can edit medical history.");
            return;
        }

        String patientId=patientIdField.getText().trim();
        if(patientId.isEmpty()){ messageLabel.setText("Enter a Patient ID first."); return; }
        try {
            if (!Database.patientExists(patientId)) {
                messageLabel.setText("This patient does not exist. Register the patient before adding medical history.");
                return;
            }
            String sql = "INSERT INTO medical_history(patient_id,allergies,chronic_conditions,previous_surgeries,ongoing_treatments) " +
                    "VALUES(?,?,?,?,?) ON DUPLICATE KEY UPDATE allergies=VALUES(allergies), " +
                    "chronic_conditions=VALUES(chronic_conditions), previous_surgeries=VALUES(previous_surgeries), " +
                    "ongoing_treatments=VALUES(ongoing_treatments)";
            try(Connection c=Database.getConnection();PreparedStatement s=c.prepareStatement(sql)){
                s.setString(1,patientId); s.setString(2,allergiesArea.getText().trim()); s.setString(3,conditionsArea.getText().trim());
                s.setString(4,surgeriesArea.getText().trim()); s.setString(5,treatmentsArea.getText().trim()); s.executeUpdate();
            }
            messageLabel.setText("Medical history saved successfully.");
        }catch(Exception e){messageLabel.setText("Could not save medical history.");e.printStackTrace();}
    }

    private void clearAreas(){ allergiesArea.clear(); conditionsArea.clear(); surgeriesArea.clear(); treatmentsArea.clear(); }
}
