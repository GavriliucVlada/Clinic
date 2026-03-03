package com.clinic.dao;

import java.sql.*;
import java.time.LocalDate;

public class DatabaseManager {

    private static DatabaseManager instance;
    private static final String DB_URL = "jdbc:sqlite:" + System.getProperty("user.dir") + "/clinic.db";

    private DatabaseManager() {}

    public static DatabaseManager getInstance() {
        if (instance == null) {
            instance = new DatabaseManager();
        }
        return instance;
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }

    public void initializeDatabase() {
        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.execute("PRAGMA foreign_keys = ON");

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS patients (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    first_name TEXT NOT NULL,
                    last_name TEXT NOT NULL,
                    birth_date TEXT,
                    cnp TEXT UNIQUE,
                    phone TEXT,
                    email TEXT,
                    address TEXT,
                    blood_type TEXT,
                    created_at TEXT DEFAULT (datetime('now'))
                )""");

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS doctors (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    first_name TEXT NOT NULL,
                    last_name TEXT NOT NULL,
                    specialization TEXT,
                    phone TEXT,
                    email TEXT
                )""");

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS appointments (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    patient_id INTEGER NOT NULL,
                    doctor_id INTEGER NOT NULL,
                    appointment_date TEXT NOT NULL,
                    appointment_time TEXT,
                    type TEXT,
                    status TEXT DEFAULT 'Programat',
                    notes TEXT,
                    FOREIGN KEY (patient_id) REFERENCES patients(id) ON DELETE CASCADE,
                    FOREIGN KEY (doctor_id) REFERENCES doctors(id) ON DELETE CASCADE
                )""");

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS medical_records (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    patient_id INTEGER NOT NULL,
                    doctor_id INTEGER NOT NULL,
                    record_date TEXT NOT NULL,
                    diagnosis TEXT,
                    treatment TEXT,
                    notes TEXT,
                    FOREIGN KEY (patient_id) REFERENCES patients(id) ON DELETE CASCADE,
                    FOREIGN KEY (doctor_id) REFERENCES doctors(id) ON DELETE CASCADE
                )""");

            stmt.execute("""
                CREATE TABLE IF NOT EXISTS report_history (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    report_type TEXT,
                    parameters TEXT,
                    file_path TEXT,
                    generated_at TEXT DEFAULT (datetime('now'))
                )""");

            seedData(conn);

        } catch (SQLException e) {
            throw new RuntimeException("Failed to initialize database", e);
        }
    }

    private void seedData(Connection conn) throws SQLException {
        try (Statement stmt = conn.createStatement()) {
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM doctors");
            if (rs.next() && rs.getInt(1) == 0) {
                String[] doctors = {
                    "INSERT INTO doctors (first_name, last_name, specialization, phone, email) VALUES ('Ion', 'Popescu', 'Cardiologie', '0722111111', 'i.popescu@clinic.md')",
                    "INSERT INTO doctors (first_name, last_name, specialization, phone, email) VALUES ('Maria', 'Ionescu', 'Pediatrie', '0722222222', 'm.ionescu@clinic.md')",
                    "INSERT INTO doctors (first_name, last_name, specialization, phone, email) VALUES ('Alexandru', 'Grigorescu', 'Neurologie', '0722333333', 'a.grigorescu@clinic.md')",
                    "INSERT INTO doctors (first_name, last_name, specialization, phone, email) VALUES ('Elena', 'Dumitrescu', 'Dermatologie', '0722444444', 'e.dumitrescu@clinic.md')",
                    "INSERT INTO doctors (first_name, last_name, specialization, phone, email) VALUES ('Andrei', 'Munteanu', 'Ortopedie', '0722555555', 'a.munteanu@clinic.md')"
                };
                for (String sql : doctors) stmt.execute(sql);
            }

            rs = stmt.executeQuery("SELECT COUNT(*) FROM patients");
            if (rs.next() && rs.getInt(1) == 0) {
                String today = LocalDate.now().toString();
                String yesterday = LocalDate.now().minusDays(1).toString();
                String[] patients = {
                    "INSERT INTO patients (first_name, last_name, birth_date, cnp, phone, email, address, blood_type) VALUES ('Vasile', 'Radu', '1985-03-15', '1850315123456', '0711001001', 'v.radu@email.com', 'Str. Ștefan cel Mare 1, Chișinău', 'A+')",
                    "INSERT INTO patients (first_name, last_name, birth_date, cnp, phone, email, address, blood_type) VALUES ('Ana', 'Mihai', '1990-07-22', '2900722234567', '0711002002', 'a.mihai@email.com', 'Bd. Dacia 5, Chișinău', 'O-')",
                    "INSERT INTO patients (first_name, last_name, birth_date, cnp, phone, email, address, blood_type) VALUES ('Gheorghe', 'Lungu', '1975-11-08', '1751108345678', '0711003003', 'g.lungu@email.com', 'Str. Albișoara 12, Chișinău', 'B+')",
                    "INSERT INTO patients (first_name, last_name, birth_date, cnp, phone, email, address, blood_type) VALUES ('Natalia', 'Cojocaru', '1995-05-30', '2950530456789', '0711004004', 'n.cojocaru@email.com', 'Str. Mihai Eminescu 8, Bălți', 'AB+')",
                    "INSERT INTO patients (first_name, last_name, birth_date, cnp, phone, email, address, blood_type) VALUES ('Dumitru', 'Popa', '1968-09-14', '1680914567890', '0711005005', 'd.popa@email.com', 'Str. Independenței 3, Cahul', 'O+')",
                    "INSERT INTO patients (first_name, last_name, birth_date, cnp, phone, email, address, blood_type) VALUES ('Irina', 'Botnaru', '2000-01-20', '2000120678901', '0711006006', 'i.botnaru@email.com', 'Bd. Moscova 22, Chișinău', 'A-')",
                    "INSERT INTO patients (first_name, last_name, birth_date, cnp, phone, email, address, blood_type) VALUES ('Mihai', 'Gherman', '1982-06-05', '1820605789012', '0711007007', 'm.gherman@email.com', 'Str. Tighina 7, Chișinău', 'B-')"
                };
                for (String sql : patients) stmt.execute(sql);

                // Seed appointments
                String[] appointments = {
                    "INSERT INTO appointments (patient_id, doctor_id, appointment_date, appointment_time, type, status, notes) VALUES (1, 1, '" + today + "', '09:00', 'Consultație', 'Programat', 'Dureri de piept')",
                    "INSERT INTO appointments (patient_id, doctor_id, appointment_date, appointment_time, type, status, notes) VALUES (2, 2, '" + today + "', '10:30', 'Control', 'Confirmat', '')",
                    "INSERT INTO appointments (patient_id, doctor_id, appointment_date, appointment_time, type, status, notes) VALUES (3, 3, '" + yesterday + "', '11:00', 'Consultație', 'Finalizat', 'Migrene recurente')",
                    "INSERT INTO appointments (patient_id, doctor_id, appointment_date, appointment_time, type, status, notes) VALUES (4, 4, '" + yesterday + "', '14:00', 'Control', 'Finalizat', '')",
                    "INSERT INTO appointments (patient_id, doctor_id, appointment_date, appointment_time, type, status, notes) VALUES (5, 5, '" + today + "', '15:30', 'Consultație', 'Programat', 'Dureri genunchi')"
                };
                for (String sql : appointments) stmt.execute(sql);

                // Seed medical records
                String[] records = {
                    "INSERT INTO medical_records (patient_id, doctor_id, record_date, diagnosis, treatment, notes) VALUES (3, 3, '" + yesterday + "', 'Migrenă cronică', 'Sumatriptan 50mg, repaus', 'Pacient cu antecedente familiale')",
                    "INSERT INTO medical_records (patient_id, doctor_id, record_date, diagnosis, treatment, notes) VALUES (4, 4, '" + yesterday + "', 'Dermatită atopică', 'Cremă hidrocortizon, antihistaminice', '')"
                };
                for (String sql : records) stmt.execute(sql);
            }
        }
    }
}
