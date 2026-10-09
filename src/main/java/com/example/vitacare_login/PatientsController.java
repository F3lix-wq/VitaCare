package com.example.vitacare_login;

import com.example.vitacare_login.dao.PatientDAO;
import com.example.vitacare_login.model.Patient;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.scene.Parent;


import java.time.LocalDate;

public class PatientsController {
    @FXML private TextField searchField, firstNameField, lastNameField, phoneField, addressField;
    @FXML private TextField nextOfKinField, nextOfKinPhoneField;
    @FXML private TextField profilePatientIdField, profileAgeField, profileRegistrationDateField, ageField;
    @FXML private DatePicker dobPicker, registrationDatePicker, profileDobPicker;
    @FXML private ComboBox<String> genderBox, profileGenderBox, profileStatusBox;
    @FXML private VBox formBox, profileBox;
    @FXML private Label formMessage, profileMessage;
    @FXML private TableView<Patient> patientTable;
    @FXML private TableColumn<Patient,String> patientIdColumn, firstNameColumn, lastNameColumn, genderColumn, phoneColumn, statusColumn;
    @FXML private TableColumn<Patient,LocalDate> dobColumn;

    private final PatientDAO dao = new PatientDAO();
    private Patient selectedPatient;

    @FXML public void initialize() {
        genderBox.setItems(FXCollections.observableArrayList("Male","Female"));
        profileGenderBox.setItems(FXCollections.observableArrayList("Male","Female"));
        profileStatusBox.setItems(FXCollections.observableArrayList("Active","Inactive"));

        patientIdColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPatientId()));
        firstNameColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFirstName()));
        lastNameColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getLastName()));
        dobColumn.setCellValueFactory(c -> new SimpleObjectProperty<>(c.getValue().getDateOfBirth()));
        genderColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getGender()));
        phoneColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPhone()));
        statusColumn.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus()));

        patientTable.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue != null) showProfile(newValue);
        });

        searchField.textProperty().addListener((obs, oldValue, newValue) -> load(newValue.trim()));
        registrationDatePicker.setValue(LocalDate.now());
        ageField.setEditable(false);
        hideAddForm();
        hideProfile();
        refresh();
    }

    @FXML public void showAddForm(){
        clearForm();
        registrationDatePicker.setValue(LocalDate.now());
        formBox.setManaged(true); formBox.setVisible(true); formMessage.setText("");
        hideProfile();
    }

    @FXML public void hideAddForm(){ formBox.setManaged(false); formBox.setVisible(false); }

    @FXML public void goBack(){
        // if add form or profile is currently open
        // close it first
        if(formBox.isVisible() || profileBox.isVisible()){
            hideAddForm();
            hideProfile();

            if (patientTable != null) {
                patientTable.getSelectionModel().clearSelection();
            }
            return;
        }

        // Takes back to main dash
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/example/vitacare_login/Dashboard.fxml"));
            Parent root = loader.load();
            DashboardController dashboard = loader.getController();
            dashboard.setLoggedInUser(SessionManager.getUsername(), SessionManager.getRole());
            patientTable.getScene().setRoot(root);
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    @FXML public void search(){ load(searchField.getText().trim()); }
    @FXML public void refresh(){ load(searchField.getText().trim()); }

    private void load(String term) {
        try { patientTable.setItems(FXCollections.observableArrayList(dao.search(term))); }
        catch(Exception e){ showError(); e.printStackTrace(); }
    }

    @FXML public void savePatient() {
        if(firstNameField.getText().trim().isEmpty() || lastNameField.getText().trim().isEmpty() || dobPicker.getValue()==null){
            formMessage.setText("First name, last name and date of birth are required."); return;
        }
        if (dobPicker.getValue().isAfter(LocalDate.now())) {
            formMessage.setText("Date of birth cannot be in the future."); return;
        }
        try {
            if (dao.duplicateExists(firstNameField.getText().trim(), lastNameField.getText().trim(), dobPicker.getValue(), null)) {
                formMessage.setText("This patient already exists. A duplicate patient cannot be added.");
                return;
            }
            String patientId = dao.generatePatientId();
            Patient p = new Patient(patientId, firstNameField.getText().trim(), lastNameField.getText().trim(),
                    dobPicker.getValue(), genderBox.getValue(), phoneField.getText().trim(), addressField.getText().trim(),
                    nextOfKinField.getText().trim(), nextOfKinPhoneField.getText().trim(),
                    registrationDatePicker.getValue() == null ? LocalDate.now() : registrationDatePicker.getValue(), "Active");
            dao.insert(p);
            formMessage.setText("Patient saved successfully: " + patientId);
            clearForm(); refresh();
        } catch(Exception e) {
            formMessage.setText("Could not save patient. Please check the database."); e.printStackTrace();
        }
    }

    private void showProfile(Patient p) {
        selectedPatient = p;
        profileBox.setManaged(true); profileBox.setVisible(true);
        profilePatientIdField.setText(p.getPatientId());
        profileRegistrationDateField.setText(p.getRegistrationDate() == null ? "" : p.getRegistrationDate().toString());
        firstNameProfile().setText(p.getFirstName());
        lastNameProfile().setText(p.getLastName());
        profileDobPicker.setValue(p.getDateOfBirth());
        profileAgeField.setText(String.valueOf(p.getAge()));
        profileGenderBox.setValue(p.getGender());
        phoneProfile().setText(p.getPhone());
        addressProfile().setText(p.getAddress());
        kinProfile().setText(p.getNextOfKinName());
        kinPhoneProfile().setText(p.getNextOfKinPhone());
        profileStatusBox.setValue(p.getStatus());
        profileMessage.setText("");
    }

    @FXML public void updatePatient() {
        if (selectedPatient == null) { profileMessage.setText("Select a patient first."); return; }
        if (firstNameProfile().getText().trim().isEmpty() || lastNameProfile().getText().trim().isEmpty() || profileDobPicker.getValue() == null) {
            profileMessage.setText("First name, last name and date of birth are required."); return;
        }
        try {
            if (dao.duplicateExists(firstNameProfile().getText().trim(), lastNameProfile().getText().trim(), profileDobPicker.getValue(), selectedPatient.getPatientId())) {
                profileMessage.setText("Another patient with these details already exists."); return;
            }
            selectedPatient.setFirstName(firstNameProfile().getText().trim());
            selectedPatient.setLastName(lastNameProfile().getText().trim());
            selectedPatient.setDateOfBirth(profileDobPicker.getValue());
            selectedPatient.setGender(profileGenderBox.getValue());
            selectedPatient.setPhone(phoneProfile().getText().trim());
            selectedPatient.setAddress(addressProfile().getText().trim());
            selectedPatient.setNextOfKinName(kinProfile().getText().trim());
            selectedPatient.setNextOfKinPhone(kinPhoneProfile().getText().trim());
            selectedPatient.setStatus(profileStatusBox.getValue());
            dao.update(selectedPatient);
            profileAgeField.setText(String.valueOf(selectedPatient.getAge()));
            profileMessage.setText("Patient information updated successfully.");
            load(searchField.getText().trim());
        } catch (Exception e) { profileMessage.setText("Could not update patient."); e.printStackTrace(); }
    }

    @FXML public void deletePatient() {
        if (selectedPatient == null) { profileMessage.setText("Select a patient first."); return; }
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION,
                "Delete " + selectedPatient.getFirstName() + " " + selectedPatient.getLastName() + "?\nTheir visits and medical history will also be removed.",
                ButtonType.YES, ButtonType.NO);
        confirm.setTitle("Confirm Patient Deletion"); confirm.setHeaderText("Delete Patient");
        if (confirm.showAndWait().orElse(ButtonType.NO) != ButtonType.YES) return;
        try {
            dao.delete(selectedPatient.getPatientId());
            selectedPatient = null; profileBox.setVisible(false); profileBox.setManaged(false);
            profileMessage.setText("Patient deleted."); refresh();
        } catch (Exception e) { profileMessage.setText("Could not delete patient."); e.printStackTrace(); }
    }

    @FXML public void recalculateAge(){
        if(dobPicker != null && dobPicker.getValue()!=null) ageField.setText(String.valueOf(java.time.Period.between(dobPicker.getValue(), LocalDate.now()).getYears()));
        if(profileDobPicker != null && profileDobPicker.getValue()!=null) profileAgeField.setText(String.valueOf(java.time.Period.between(profileDobPicker.getValue(), LocalDate.now()).getYears()));
    }

    private void clearForm(){
        firstNameField.clear(); lastNameField.clear(); phoneField.clear(); addressField.clear();
        nextOfKinField.clear(); nextOfKinPhoneField.clear(); dobPicker.setValue(null); ageField.clear(); genderBox.getSelectionModel().clearSelection();
        registrationDatePicker.setValue(LocalDate.now());
    }
    private void hideProfile(){ profileBox.setManaged(false); profileBox.setVisible(false); selectedPatient=null; }
    private TextField firstNameProfile(){ return (TextField) profileBox.lookup("#profileFirstNameField"); }
    private TextField lastNameProfile(){ return (TextField) profileBox.lookup("#profileLastNameField"); }
    private TextField phoneProfile(){ return (TextField) profileBox.lookup("#profilePhoneField"); }
    private TextField addressProfile(){ return (TextField) profileBox.lookup("#profileAddressField"); }
    private TextField kinProfile(){ return (TextField) profileBox.lookup("#profileNextOfKinField"); }
    private TextField kinPhoneProfile(){ return (TextField) profileBox.lookup("#profileNextOfKinPhoneField"); }
    private void showError(){ new Alert(Alert.AlertType.ERROR, "Could not load patients. Check your MySQL database and schema.").showAndWait(); }
}
