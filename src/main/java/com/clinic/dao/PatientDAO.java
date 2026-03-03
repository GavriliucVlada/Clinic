package com.clinic.dao;

import com.clinic.model.Patient;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class PatientDAO {

    private final DatabaseManager db = DatabaseManager.getInstance();

    public List<Patient> findAll() throws SQLException {
        List<Patient> list = new ArrayList<>();
        String sql = "SELECT * FROM patients ORDER BY last_name, first_name";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        }
        return list;
    }

    public Patient findById(int id) throws SQLException {
        String sql = "SELECT * FROM patients WHERE id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        }
        return null;
    }

    public void save(Patient p) throws SQLException {
        String sql = """
            INSERT INTO patients (first_name, last_name, birth_date, cnp, phone, email, address, blood_type)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?)""";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, p.getFirstName());
            ps.setString(2, p.getLastName());
            ps.setString(3, p.getBirthDate() != null ? p.getBirthDate().toString() : null);
            ps.setString(4, p.getCnp());
            ps.setString(5, p.getPhone());
            ps.setString(6, p.getEmail());
            ps.setString(7, p.getAddress());
            ps.setString(8, p.getBloodType());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) p.setId(keys.getInt(1));
            }
        }
    }

    public void update(Patient p) throws SQLException {
        String sql = """
            UPDATE patients SET first_name=?, last_name=?, birth_date=?, cnp=?,
            phone=?, email=?, address=?, blood_type=? WHERE id=?""";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getFirstName());
            ps.setString(2, p.getLastName());
            ps.setString(3, p.getBirthDate() != null ? p.getBirthDate().toString() : null);
            ps.setString(4, p.getCnp());
            ps.setString(5, p.getPhone());
            ps.setString(6, p.getEmail());
            ps.setString(7, p.getAddress());
            ps.setString(8, p.getBloodType());
            ps.setInt(9, p.getId());
            ps.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM patients WHERE id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public List<Patient> search(String name, String cnp, String bloodType,
                                 LocalDate fromDate, LocalDate toDate) throws SQLException {
        StringBuilder sql = new StringBuilder("SELECT * FROM patients WHERE 1=1");
        List<Object> params = new ArrayList<>();

        if (name != null && !name.isBlank()) {
            sql.append(" AND (lower(first_name) LIKE ? OR lower(last_name) LIKE ? OR lower(first_name || ' ' || last_name) LIKE ?)");
            String like = "%" + name.toLowerCase() + "%";
            params.add(like); params.add(like); params.add(like);
        }
        if (cnp != null && !cnp.isBlank()) {
            sql.append(" AND cnp LIKE ?");
            params.add("%" + cnp + "%");
        }
        if (bloodType != null && !bloodType.isBlank() && !bloodType.equals("Toate")) {
            sql.append(" AND blood_type = ?");
            params.add(bloodType);
        }
        if (fromDate != null) {
            sql.append(" AND birth_date >= ?");
            params.add(fromDate.toString());
        }
        if (toDate != null) {
            sql.append(" AND birth_date <= ?");
            params.add(toDate.toString());
        }
        sql.append(" ORDER BY last_name, first_name");

        List<Patient> list = new ArrayList<>();
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) ps.setObject(i + 1, params.get(i));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        }
        return list;
    }

    private Patient mapRow(ResultSet rs) throws SQLException {
        Patient p = new Patient();
        p.setId(rs.getInt("id"));
        p.setFirstName(rs.getString("first_name"));
        p.setLastName(rs.getString("last_name"));
        String bd = rs.getString("birth_date");
        if (bd != null && !bd.isBlank()) p.setBirthDate(LocalDate.parse(bd));
        p.setCnp(rs.getString("cnp"));
        p.setPhone(rs.getString("phone"));
        p.setEmail(rs.getString("email"));
        p.setAddress(rs.getString("address"));
        p.setBloodType(rs.getString("blood_type"));
        String ca = rs.getString("created_at");
        if (ca != null && !ca.isBlank()) {
            try { p.setCreatedAt(LocalDateTime.parse(ca.replace(" ", "T"))); } catch (Exception ignored) {}
        }
        return p;
    }
}
