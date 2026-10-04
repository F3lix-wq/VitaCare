package com.example.vitacare_login;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.sql.*;

public class VisitsController {
    @FXML private TextField patientIdField, visitTimeField, reasonField;
    @FXML private DatePicker visitDatePicker;
    @FXML private Label messageLabel;
    @FXML private TableView<VisitRow> visitTable;
    @FXML private TableColumn<VisitRow,String> patientColumn, dateColumn, timeColumn, reasonColumn;

    @FXML public void initialize() {
        patientColumn.setCellValueFactory(c->new SimpleStringProperty(c.getValue().patient));
        dateColumn.setCellValueFactory(c->new SimpleStringProperty(c.getValue().date));
        timeColumn.setCellValueFactory(c->new SimpleStringProperty(c.getValue().time));
        reasonColumn.setCellValueFactory(c->new SimpleStringProperty(c.getValue().reason));
        visitDatePicker.setValue(java.time.LocalDate.now());
        loadRecent();
    }

    @FXML public void goBack(){
        javafx.fxml.FXMLLoader loader = new javafx.fxml.FXMLLoader(getClass().getResource("/com/example/vitacare_login/DashboardHome.fxml"));
        try {
            javafx.scene.Parent page = loader.load();
            javafx.scene.layout.StackPane area = (javafx.scene.layout.StackPane) visitTable.getScene().lookup("#contentArea");
            if(area != null) area.getChildren().setAll(page);
        } catch(Exception e){ e.printStackTrace(); }
    }

    @FXML public void saveVisit() {
        String patientId = patientIdField.getText().trim();
        if(patientId.isEmpty() || visitDatePicker.getValue()==null){
            messageLabel.setText("Patient ID and visit date are required."); return;
        }
        try {
            if (!Database.patientExists(patientId)) {
                messageLabel.setText("This patient does not exist. Register the patient before adding a visit.");
                return;
            }
            String sql="INSERT INTO visits(patient_id,visit_date,visit_time,reason) VALUES(?,?,?,?)";
            try(Connection c=Database.getConnection(); PreparedStatement s=c.prepareStatement(sql)){
                s.setString(1,patientId);
                s.setDate(2,Date.valueOf(visitDatePicker.getValue()));
                s.setString(3,visitTimeField.getText().trim());
                s.setString(4,reasonField.getText().trim());
                s.executeUpdate();
            }
            messageLabel.setText("Visit recorded successfully.");
            visitDatePicker.setValue(java.time.LocalDate.now()); visitTimeField.clear(); reasonField.clear();
            loadRecent();
        }catch(Exception e){messageLabel.setText("Could not save visit. Please check the database.");e.printStackTrace();}
    }

    private void loadRecent(){
        try{
            String sql="SELECT patient_id,visit_date,visit_time,reason FROM visits ORDER BY visit_date DESC, id DESC LIMIT 20";
            javafx.collections.ObservableList<VisitRow> rows=FXCollections.observableArrayList();
            try(Connection c=Database.getConnection();PreparedStatement s=c.prepareStatement(sql);ResultSet r=s.executeQuery()){
                while(r.next()) rows.add(new VisitRow(r.getString(1),String.valueOf(r.getDate(2)),r.getString(3),r.getString(4)));
            }
            visitTable.setItems(rows);
        }catch(Exception e){e.printStackTrace();}
    }
    private static class VisitRow {
        final String patient, date, time, reason;
        VisitRow(String patient, String date, String time, String reason) { this.patient=patient; this.date=date; this.time=time; this.reason=reason; }
    }
}
