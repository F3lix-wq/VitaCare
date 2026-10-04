package com.example.vitacare_login.model;

import java.time.LocalDate;

public class Patient {
    private int id;
    private String patientId, firstName, lastName, gender, phone, address;
    private String nextOfKinName, nextOfKinPhone;
    private LocalDate dateOfBirth, registrationDate;
    private String status;

    public Patient() {}

    public Patient(String patientId, String firstName, String lastName, LocalDate dob,
                   String gender, String phone, String address,
                   String nextOfKinName, String nextOfKinPhone,
                   LocalDate registrationDate, String status) {
        this.patientId = patientId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.dateOfBirth = dob;
        this.gender = gender;
        this.phone = phone;
        this.address = address;
        this.nextOfKinName = nextOfKinName;
        this.nextOfKinPhone = nextOfKinPhone;
        this.registrationDate = registrationDate;
        this.status = status;
    }

    public int getId(){return id;} public void setId(int v){id=v;}
    public String getPatientId(){return patientId;} public void setPatientId(String v){patientId=v;}
    public String getFirstName(){return firstName;} public void setFirstName(String v){firstName=v;}
    public String getLastName(){return lastName;} public void setLastName(String v){lastName=v;}
    public LocalDate getDateOfBirth(){return dateOfBirth;} public void setDateOfBirth(LocalDate v){dateOfBirth=v;}
    public String getGender(){return gender;} public void setGender(String v){gender=v;}
    public String getPhone(){return phone;} public void setPhone(String v){phone=v;}
    public String getAddress(){return address;} public void setAddress(String v){address=v;}
    public String getNextOfKinName(){return nextOfKinName;} public void setNextOfKinName(String v){nextOfKinName=v;}
    public String getNextOfKinPhone(){return nextOfKinPhone;} public void setNextOfKinPhone(String v){nextOfKinPhone=v;}
    public LocalDate getRegistrationDate(){return registrationDate;} public void setRegistrationDate(LocalDate v){registrationDate=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}

    public int getAge() {
        if (dateOfBirth == null) return 0;
        return java.time.Period.between(dateOfBirth, LocalDate.now()).getYears();
    }
}
