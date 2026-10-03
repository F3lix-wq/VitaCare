package com.example.vitacare_login.dao;

import com.example.vitacare_login.Database;
import com.example.vitacare_login.model.Patient;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class PatientDAO {
    public List<Patient> search(String term) throws SQLException {
        List<Patient> result = new ArrayList<>();
        String sql = "SELECT id, patient_id, first_name, last_name, date_of_birth, gender, " +
                "phone, address, next_of_kin_name, next_of_kin_phone, registration_date, status FROM patients " +
                "WHERE patient_id LIKE ? OR first_name LIKE ? OR last_name LIKE ? " +
                "ORDER BY registration_date DESC";
        try (Connection c = Database.getConnection(); PreparedStatement s = c.prepareStatement(sql)) {
            String q = "%" + term + "%";
            s.setString(1, q); s.setString(2, q); s.setString(3, q);
            try (ResultSet r = s.executeQuery()) {
                while (r.next()) result.add(read(r));
            }
        }
        return result;
    }

    public boolean exists(String patientId) throws SQLException {
        String sql = "SELECT 1 FROM patients WHERE patient_id = ? LIMIT 1";
        try (Connection c = Database.getConnection(); PreparedStatement s = c.prepareStatement(sql)) {
            s.setString(1, patientId);
            try (ResultSet r = s.executeQuery()) { return r.next(); }
        }
    }

    public boolean duplicateExists(String firstName, String lastName, LocalDate dob, String excludePatientId) throws SQLException {
        String sql = "SELECT 1 FROM patients WHERE LOWER(first_name)=LOWER(?) AND LOWER(last_name)=LOWER(?) AND date_of_birth=? " +
                "AND (? IS NULL OR patient_id <> ?) LIMIT 1";
        try (Connection c = Database.getConnection(); PreparedStatement s = c.prepareStatement(sql)) {
            s.setString(1, firstName);
            s.setString(2, lastName);
            s.setDate(3, Date.valueOf(dob));
            s.setString(4, excludePatientId);
            s.setString(5, excludePatientId);
            try (ResultSet r = s.executeQuery()) { return r.next(); }
        }
    }

    public String generatePatientId() throws SQLException {
        String id;
        do {
            id = "Pat-" + (10000 + (int)(Math.random() * 90000));
        } while (exists(id));
        return id;
    }

    public void insert(Patient p) throws SQLException {
        String sql = "INSERT INTO patients(patient_id,first_name,last_name,date_of_birth,gender,phone,address," +
                "next_of_kin_name,next_of_kin_phone,registration_date,status) VALUES(?,?,?,?,?,?,?,?,?,?,?)"; // Num columns updated from 12 to 11 
        try (Connection c=Database.getConnection(); PreparedStatement s=c.prepareStatement(sql)) {
            s.setString(1,p.getPatientId()); s.setString(2,p.getFirstName()); s.setString(3,p.getLastName());
            s.setDate(4,Date.valueOf(p.getDateOfBirth())); s.setString(5,p.getGender());
            s.setString(6,p.getPhone()); s.setString(7,p.getAddress()); s.setString(8,p.getNextOfKinName());
            s.setString(9,p.getNextOfKinPhone()); s.setDate(10,Date.valueOf(p.getRegistrationDate()));
            s.setString(11,p.getStatus()); s.executeUpdate();
        }
    }

    public void update(Patient p) throws SQLException {
        String sql = "UPDATE patients SET first_name=?, last_name=?, date_of_birth=?, gender=?, phone=?, address=?, " +
                "next_of_kin_name=?, next_of_kin_phone=?, status=? WHERE patient_id=?";
        try (Connection c=Database.getConnection(); PreparedStatement s=c.prepareStatement(sql)) {
            s.setString(1,p.getFirstName()); s.setString(2,p.getLastName()); s.setDate(3,Date.valueOf(p.getDateOfBirth()));
            s.setString(4,p.getGender()); s.setString(5,p.getPhone()); s.setString(6,p.getAddress());
            s.setString(7,p.getNextOfKinName()); s.setString(8,p.getNextOfKinPhone()); s.setString(9,p.getStatus());
            s.setString(10,p.getPatientId()); s.executeUpdate();
        }
    }

    public void delete(String patientId) throws SQLException {
        String sql = "DELETE FROM patients WHERE patient_id=?";
        try (Connection c=Database.getConnection(); PreparedStatement s=c.prepareStatement(sql)) {
            s.setString(1, patientId); s.executeUpdate();
        }
    }

    public List<Patient> all() throws SQLException { return search(""); }

    private Patient read(ResultSet r)throws SQLException{
        Patient p=new Patient();
        p.setId(r.getInt("id")); p.setPatientId(r.getString("patient_id"));
        p.setFirstName(r.getString("first_name")); p.setLastName(r.getString("last_name"));
        Date d=r.getDate("date_of_birth"); if(d!=null)p.setDateOfBirth(d.toLocalDate());
        p.setGender(r.getString("gender")); p.setPhone(r.getString("phone")); p.setAddress(r.getString("address"));
        p.setNextOfKinName(r.getString("next_of_kin_name")); p.setNextOfKinPhone(r.getString("next_of_kin_phone"));
        Date rd=r.getDate("registration_date"); if(rd!=null)p.setRegistrationDate(rd.toLocalDate());
        p.setStatus(r.getString("status")); return p;
    }
}
