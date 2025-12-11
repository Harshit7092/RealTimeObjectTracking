package com.project.rttracking.dao;

import com.project.rttracking.config.DBConnectionManager;
import com.project.rttracking.model.DetectionSession;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DetectionSessionDAO {

    public Long save(DetectionSession session) throws SQLException {
        String sql = "INSERT INTO detection_session (session_name, start_time, end_time) VALUES (?, ?, ?)";

        try (Connection conn = DBConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, session.getSessionName());
            ps.setTimestamp(2, Timestamp.valueOf(session.getStartTime()));
            if (session.getEndTime() != null)
                ps.setTimestamp(3, Timestamp.valueOf(session.getEndTime()));
            else
                ps.setNull(3, Types.TIMESTAMP);

            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    session.setId(rs.getLong(1));
                    return rs.getLong(1);
                }
            }
        }
        return null;
    }

    public List<DetectionSession> findAll() throws SQLException {
        String sql = "SELECT * FROM detection_session";
        List<DetectionSession> list = new ArrayList<>();

        try (Connection conn = DBConnectionManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                DetectionSession s = new DetectionSession(rs.getString("session_name"));
                s.setId(rs.getLong("id"));
                list.add(s);
            }
        }
        return list;
    }
}
