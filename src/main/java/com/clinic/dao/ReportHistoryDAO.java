package com.clinic.dao;

import com.clinic.model.ReportHistory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ReportHistoryDAO {

    private final DatabaseManager db = DatabaseManager.getInstance();

    public void save(ReportHistory rh) throws SQLException {
        String sql = "INSERT INTO report_history (report_type, parameters, file_path) VALUES (?, ?, ?)";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, rh.getReportType());
            ps.setString(2, rh.getParameters());
            ps.setString(3, rh.getFilePath());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) rh.setId(keys.getInt(1));
            }
        }
    }

    public List<ReportHistory> findAll() throws SQLException {
        List<ReportHistory> list = new ArrayList<>();
        String sql = "SELECT * FROM report_history ORDER BY generated_at DESC";
        try (Connection conn = db.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ReportHistory rh = new ReportHistory();
                rh.setId(rs.getInt("id"));
                rh.setReportType(rs.getString("report_type"));
                rh.setParameters(rs.getString("parameters"));
                rh.setFilePath(rs.getString("file_path"));
                String ga = rs.getString("generated_at");
                if (ga != null && !ga.isBlank()) {
                    try { rh.setGeneratedAt(LocalDateTime.parse(ga.replace(" ", "T"))); } catch (Exception ignored) {}
                }
                list.add(rh);
            }
        }
        return list;
    }
}
