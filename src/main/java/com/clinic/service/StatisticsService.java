package com.clinic.service;

import com.clinic.dao.DatabaseManager;

import java.sql.*;
import java.util.*;

public class StatisticsService {

    private final DatabaseManager db = DatabaseManager.getInstance();

    public int getTotalPatients() throws SQLException {
        String sql = "SELECT COUNT(*) FROM patients";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int getTotalAppointments() throws SQLException {
        String sql = "SELECT COUNT(*) FROM appointments";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public double getAvgAppointmentsPerPatient() throws SQLException {
        String sql = """
            SELECT AVG(cnt) FROM (
                SELECT COUNT(*) AS cnt FROM appointments GROUP BY patient_id
            )""";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getDouble(1) : 0.0;
        }
    }

    public List<Map<String, Object>> getTop5DoctorsByAppointments() throws SQLException {
        String sql = """
            SELECT d.first_name || ' ' || d.last_name AS doctor_name,
                   d.specialization,
                   COUNT(a.id) AS total
            FROM doctors d
            LEFT JOIN appointments a ON d.id = a.doctor_id
            GROUP BY d.id
            ORDER BY total DESC
            LIMIT 5""";
        List<Map<String, Object>> result = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("doctor", rs.getString("doctor_name"));
                row.put("specialization", rs.getString("specialization"));
                row.put("total", rs.getInt("total"));
                result.add(row);
            }
        }
        return result;
    }

    public List<Map<String, Object>> getAppointmentsPerMonth() throws SQLException {
        String sql = """
            SELECT substr(appointment_date, 1, 7) AS month, COUNT(*) AS total
            FROM appointments
            GROUP BY month
            ORDER BY month DESC
            LIMIT 12""";
        List<Map<String, Object>> result = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("month", rs.getString("month"));
                row.put("total", rs.getInt("total"));
                result.add(row);
            }
        }
        return result;
    }

    public List<Map<String, Object>> getPatientsByBloodType() throws SQLException {
        String sql = """
            SELECT COALESCE(blood_type, 'Necunoscut') AS blood_type, COUNT(*) AS total
            FROM patients
            GROUP BY blood_type
            ORDER BY total DESC""";
        List<Map<String, Object>> result = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Map<String, Object> row = new LinkedHashMap<>();
                row.put("bloodType", rs.getString("blood_type"));
                row.put("total", rs.getInt("total"));
                result.add(row);
            }
        }
        return result;
    }

    public int getTotalMedicalRecords() throws SQLException {
        String sql = "SELECT COUNT(*) FROM medical_records";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}
