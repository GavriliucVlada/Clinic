package com.clinic.dao;

import com.clinic.model.Appointment;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class AppointmentDAO {

    private final DatabaseManager db = DatabaseManager.getInstance();

    public List<Appointment> findAll() throws SQLException {
        String sql = """
            SELECT a.*, p.first_name || ' ' || p.last_name AS patient_name,
                   'Dr. ' || d.first_name || ' ' || d.last_name AS doctor_name
            FROM appointments a
            JOIN patients p ON a.patient_id = p.id
            JOIN doctors d ON a.doctor_id = d.id
            ORDER BY a.appointment_date DESC, a.appointment_time""";
        return query(sql);
    }

    public List<Appointment> findByPatient(int patientId) throws SQLException {
        String sql = """
            SELECT a.*, p.first_name || ' ' || p.last_name AS patient_name,
                   'Dr. ' || d.first_name || ' ' || d.last_name AS doctor_name
            FROM appointments a
            JOIN patients p ON a.patient_id = p.id
            JOIN doctors d ON a.doctor_id = d.id
            WHERE a.patient_id = ? ORDER BY a.appointment_date DESC""";
        List<Appointment> list = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, patientId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Appointment> findByDoctor(int doctorId) throws SQLException {
        String sql = """
            SELECT a.*, p.first_name || ' ' || p.last_name AS patient_name,
                   'Dr. ' || d.first_name || ' ' || d.last_name AS doctor_name
            FROM appointments a
            JOIN patients p ON a.patient_id = p.id
            JOIN doctors d ON a.doctor_id = d.id
            WHERE a.doctor_id = ? ORDER BY a.appointment_date DESC""";
        List<Appointment> list = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, doctorId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Appointment> findByDateRange(LocalDate from, LocalDate to) throws SQLException {
        String sql = """
            SELECT a.*, p.first_name || ' ' || p.last_name AS patient_name,
                   'Dr. ' || d.first_name || ' ' || d.last_name AS doctor_name
            FROM appointments a
            JOIN patients p ON a.patient_id = p.id
            JOIN doctors d ON a.doctor_id = d.id
            WHERE a.appointment_date BETWEEN ? AND ?
            ORDER BY a.appointment_date, a.appointment_time""";
        List<Appointment> list = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, from.toString());
            ps.setString(2, to.toString());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    public void save(Appointment a) throws SQLException {
        String sql = """
            INSERT INTO appointments (patient_id, doctor_id, appointment_date, appointment_time, type, status, notes)
            VALUES (?, ?, ?, ?, ?, ?, ?)""";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, a.getPatientId());
            ps.setInt(2, a.getDoctorId());
            ps.setString(3, a.getAppointmentDate() != null ? a.getAppointmentDate().toString() : null);
            ps.setString(4, a.getAppointmentTime() != null ? a.getAppointmentTime().toString() : null);
            ps.setString(5, a.getType());
            ps.setString(6, a.getStatus());
            ps.setString(7, a.getNotes());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) a.setId(keys.getInt(1));
            }
        }
    }

    public void update(Appointment a) throws SQLException {
        String sql = """
            UPDATE appointments SET patient_id=?, doctor_id=?, appointment_date=?,
            appointment_time=?, type=?, status=?, notes=? WHERE id=?""";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, a.getPatientId());
            ps.setInt(2, a.getDoctorId());
            ps.setString(3, a.getAppointmentDate() != null ? a.getAppointmentDate().toString() : null);
            ps.setString(4, a.getAppointmentTime() != null ? a.getAppointmentTime().toString() : null);
            ps.setString(5, a.getType());
            ps.setString(6, a.getStatus());
            ps.setString(7, a.getNotes());
            ps.setInt(8, a.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM appointments WHERE id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private List<Appointment> query(String sql) throws SQLException {
        List<Appointment> list = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    private Appointment mapRow(ResultSet rs) throws SQLException {
        Appointment a = new Appointment();
        a.setId(rs.getInt("id"));
        a.setPatientId(rs.getInt("patient_id"));
        a.setDoctorId(rs.getInt("doctor_id"));
        String date = rs.getString("appointment_date");
        if (date != null && !date.isBlank()) a.setAppointmentDate(LocalDate.parse(date));
        String time = rs.getString("appointment_time");
        if (time != null && !time.isBlank()) {
            try { a.setAppointmentTime(LocalTime.parse(time)); } catch (Exception ignored) {}
        }
        a.setType(rs.getString("type"));
        a.setStatus(rs.getString("status"));
        a.setNotes(rs.getString("notes"));
        try { a.setPatientName(rs.getString("patient_name")); } catch (Exception ignored) {}
        try { a.setDoctorName(rs.getString("doctor_name")); } catch (Exception ignored) {}
        return a;
    }
}
