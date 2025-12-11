package com.project.rttracking.dao;

import com.project.rttracking.config.DBConnectionManager;
import com.project.rttracking.model.DetectedObject;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DetectedObjectDAO {

    public void save(DetectedObject obj) throws SQLException {
        String sql = "INSERT INTO detected_object (session_id, object_label, confidence, x, y, width, height, detected_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, obj.getSessionId());
            ps.setString(2, obj.getObjectLabel());
            ps.setDouble(3, obj.getConfidence());
            ps.setInt(4, obj.getX());
            ps.setInt(5, obj.getY());
            ps.setInt(6, obj.getWidth());
            ps.setInt(7, obj.getHeight());
            ps.setTimestamp(8, Timestamp.valueOf(obj.getDetectedAt()));

            ps.executeUpdate();
        }
    }

    public List<DetectedObject> findBySession(Long sessionId) throws SQLException {
        String sql = "SELECT * FROM detected_object WHERE session_id = ?";
        List<DetectedObject> list = new ArrayList<>();

        try (Connection conn = DBConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setLong(1, sessionId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DetectedObject obj = new DetectedObject(
                        rs.getLong("session_id"),
                        rs.getString("object_label"),
                        rs.getDouble("confidence"),
                        rs.getInt("x"),
                        rs.getInt("y"),
                        rs.getInt("width"),
                        rs.getInt("height")
                    );
                    obj.setId(rs.getLong("id"));
                    list.add(obj);
                }
            }
        }
        return list;
    }
}
