package com.example.vitacare_login;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.sql.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import javafx.scene.control.DateCell;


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

        visitDatePicker.setDayCellFactory(picker -> new DateCell() {
            @Override
            public void updateItem(LocalDate date, boolean empty) {
                super.updateItem(date, empty);

                if (date.isBefore(LocalDate.now())) {
                    setDisable(true);
                    setStyle("-fx-background-color: #eeeeee;"); //past days are faded out
                }
            }
        });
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
        LocalDate visitDate = visitDatePicker.getValue();
        String visitTimeText = visitTimeField.getText().trim();
        String reasonText = reasonField.getText().trim();

        if(patientId.isEmpty() || visitDatePicker.getValue()==null || visitTimeText.isEmpty() || reasonText.isEmpty()){
            messageLabel.setText("Patient ID, visit date, visit time and reason are required.");
            return;
        }

        // Check if the date is in the past
        if (visitDate.isBefore(LocalDate.now())) {
            messageLabel.setText("You cannot book a visit for a past date.");
            return;
        }

        // Convert the entered time into a LocalTime
        LocalTime visitTime;

        try {
            visitTime = LocalTime.parse(visitTimeText,
                    DateTimeFormatter.ofPattern("HH:mm"));
        } catch (DateTimeParseException e) {
            messageLabel.setText("Please enter the time in HH:mm format, e.g. 14:30.");
            return;
        }

        // If the visit is today, make sure the time is not in the past
        if (visitDate.equals(LocalDate.now()) &&
                !visitTime.isAfter(LocalTime.now())) {

            messageLabel.setText("You cannot book a visit for a past time.");
            return;
        }

        try {
            if (!Database.patientExists(patientId)) {
                messageLabel.setText("This patient does not exist. Register the patient before adding a visit.");
                return;
            }
            String sql="INSERT INTO visits(patient_id,visit_date,visit_time,reason) VALUES(?,?,?,?)";
            try(Connection c=Database.getConnection(); PreparedStatement s=c.prepareStatement(sql)){
                s.setString(1,patientId);
                s.setDate(2,Date.valueOf(visitDate));
                s.setString(3,visitTimeText);
                s.setString(4,reasonField.getText().trim());

                s.executeUpdate();
            }
            messageLabel.setText("Visit recorded successfully.");

            visitDatePicker.setValue(LocalDate.now());
            visitDatePicker.setValue(java.time.LocalDate.now());
            visitTimeField.clear();
            reasonField.clear();

            loadRecent();
        }catch(Exception e){messageLabel.setText("Could not save visit. Please check the database.");e.printStackTrace();}
    }

    private void loadRecent(){
        try{
            String sql="SELECT id, patient_id,visit_date,visit_time,reason FROM visits ORDER BY visit_date DESC, id DESC LIMIT 20";
            javafx.collections.ObservableList<VisitRow> rows=FXCollections.observableArrayList();
            try(Connection c=Database.getConnection();PreparedStatement s=c.prepareStatement(sql);ResultSet r=s.executeQuery()){
                while(r.next()) rows.add(new VisitRow(r.getInt(1),r.getString(2),String.valueOf(r.getDate(3)),r.getString(4),r.getString(5)));
            }
            visitTable.setItems(rows);
        }catch(Exception e){e.printStackTrace();}
    }
    private static class VisitRow {
        final int id;
        final String patient, date, time, reason;
        VisitRow(int id, String patient, String date, String time, String reason) { this.id = id; this.patient=patient; this.date=date; this.time=time; this.reason=reason; }
    }
    @FXML
    public void deleteVisit() {

        VisitRow selected = visitTable.getSelectionModel().getSelectedItem();

        if (selected == null) {
            messageLabel.setText("Please select a visit to delete.");
            return;
        }

        Alert confirm = new Alert(
                Alert.AlertType.CONFIRMATION,
                "Are you sure you want to delete this visit?",
                ButtonType.YES,
                ButtonType.NO
        );

        confirm.setTitle("Delete Visit");
        confirm.setHeaderText("Confirm Visit Deletion");

        if (confirm.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) {
            return;
        }

        try {
            String sql = "DELETE FROM visits WHERE id = ?";

            try (Connection c = Database.getConnection();
                 PreparedStatement s = c.prepareStatement(sql)) {

                s.setInt(1, selected.id);
                s.executeUpdate();
            }

            messageLabel.setText("Visit deleted successfully.");
            loadRecent();

        } catch (Exception e) {
            messageLabel.setText("Could not delete visit.");
            e.printStackTrace();
        }
    }

}
