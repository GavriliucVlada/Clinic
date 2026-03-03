package com.clinic.dao;

import com.clinic.model.MedicalRecord;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MedicalRecordDAO {

    private final DatabaseManager db = DatabaseManager.getInstance();

    public List<MedicalRecord> findAll() throws SQLException {
        String sql = """
            SELECT mr.*, p.first_name || ' ' || p.last_name AS patient_name,
                   'Dr. ' || d.first_name || ' ' || d.last_name AS doctor_name
            FROM medical_records mr
            JOIN patients p ON mr.patient_id = p.id
            JOIN doctors d ON mr.doctor_id = d.id
            ORDER BY mr.record_date DESC""";
        List<MedicalRecord> list = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public List<MedicalRecord> findByPatient(int patientId) throws SQLException {
        String sql = """
            SELECT mr.*, p.first_name || ' ' || p.last_name AS patient_name,
                   'Dr. ' || d.first_name || ' ' || d.last_name AS doctor_name
            FROM medical_records mr
            JOIN patients p ON mr.patient_id = p.id
            JOIN doctors d ON mr.doctor_id = d.id
            WHERE mr.patient_id = ? ORDER BY mr.record_date DESC""";
        List<MedicalRecord> list = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, patientId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    public void save(MedicalRecord mr) throws SQLException {
        String sql = """
            INSERT INTO medical_records (patient_id, doctor_id, record_date, diagnosis, treatment, notes)
            VALUES (?, ?, ?, ?, ?, ?)""";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, mr.getPatientId());
            ps.setInt(2, mr.getDoctorId());
            ps.setString(3, mr.getRecordDate() != null ? mr.getRecordDate().toString() : null);
            ps.setString(4, mr.getDiagnosis());
            ps.setString(5, mr.getTreatment());
            ps.setString(6, mr.getNotes());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) mr.setId(keys.getInt(1));
            }
        }
    }

    public void update(MedicalRecord mr) throws SQLException {
        String sql = """
            UPDATE medical_records SET patient_id=?, doctor_id=?, record_date=?,
            diagnosis=?, treatment=?, notes=? WHERE id=?""";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, mr.getPatientId());
            ps.setInt(2, mr.getDoctorId());
            ps.setString(3, mr.getRecordDate() != null ? mr.getRecordDate().toString() : null);
            ps.setString(4, mr.getDiagnosis());
            ps.setString(5, mr.getTreatment());
            ps.setString(6, mr.getNotes());
            ps.setInt(7, mr.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM medical_records WHERE id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private MedicalRecord mapRow(ResultSet rs) throws SQLException {
        MedicalRecord mr = new MedicalRecord();
        mr.setId(rs.getInt("id"));
        mr.setPatientId(rs.getInt("patient_id"));
        mr.setDoctorId(rs.getInt("doctor_id"));
        String date = rs.getString("record_date");
        if (date != null && !date.isBlank()) mr.setRecordDate(LocalDate.parse(date));
        mr.setDiagnosis(rs.getString("diagnosis"));
        mr.setTreatment(rs.getString("treatment"));
        mr.setNotes(rs.getString("notes"));
        try { mr.setPatientName(rs.getString("patient_name")); } catch (Exception ignored) {}
        try { mr.setDoctorName(rs.getString("doctor_name")); } catch (Exception ignored) {}
        return mr;
    }
}
