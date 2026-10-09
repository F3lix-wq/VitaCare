CREATE DATABASE IF NOT EXISTS vitacare_login;
USE vitacare_login;

CREATE TABLE IF NOT EXISTS patients (
    id INT AUTO_INCREMENT PRIMARY KEY,
    patient_id VARCHAR(30) NOT NULL UNIQUE,
    first_name VARCHAR(80) NOT NULL,
    last_name VARCHAR(80) NOT NULL,
    date_of_birth DATE NOT NULL,
    gender VARCHAR(30),
    phone VARCHAR(30),
    address VARCHAR(255),
    next_of_kin_name VARCHAR(120),
    next_of_kin_phone VARCHAR(30),
    registration_date DATE NOT NULL DEFAULT (CURRENT_DATE),
    status VARCHAR(20) NOT NULL DEFAULT 'Active'
);

CREATE TABLE IF NOT EXISTS visits (
    id INT AUTO_INCREMENT PRIMARY KEY,
    patient_id VARCHAR(30) NOT NULL,
    visit_date DATE NOT NULL,
    visit_time VARCHAR(20),
    reason VARCHAR(255),
    CONSTRAINT fk_visits_patient FOREIGN KEY (patient_id)
        REFERENCES patients(patient_id) ON UPDATE CASCADE ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS medical_history (
    patient_id VARCHAR(30) PRIMARY KEY,
    allergies TEXT,
    chronic_conditions TEXT,
    previous_surgeries TEXT,
    ongoing_treatments TEXT,
    CONSTRAINT fk_history_patient FOREIGN KEY (patient_id)
        REFERENCES patients(patient_id) ON UPDATE CASCADE ON DELETE CASCADE
);

SELECT * FROM patients;
