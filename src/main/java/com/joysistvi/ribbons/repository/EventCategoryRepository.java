package com.joysistvi.ribbons.repository;

import com.joysistvi.ribbons.model.EventCategory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EventCategoryRepository {

    public void add(EventCategory ec) throws SQLException {
        String sql = "INSERT INTO event_categories (event_id, category_id, gender) VALUES (?, ?, ?)";
        try (Connection con = DBConnection.getConnection();   // TODO: use your team's DB class
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, ec.getEventId());
            ps.setInt(2, ec.getCategoryId());
            ps.setString(3, ec.getGender().name());
            ps.executeUpdate();
        }
    }

    public boolean delete(int eventId, int categoryId, String gender) throws SQLException {
        String sql = "DELETE FROM event_categories WHERE event_id = ? AND category_id = ? AND gender = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, eventId);
            ps.setInt(2, categoryId);
            ps.setString(3, gender);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean exists(int eventId, int categoryId, String gender) throws SQLException {
        String sql = "SELECT 1 FROM event_categories WHERE event_id = ? AND category_id = ? AND gender = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, eventId);
            ps.setInt(2, categoryId);
            ps.setString(3, gender);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public List<String> findDisplayByEventId(int eventId) throws SQLException {
        String sql = "SELECT c.id, c.code, c.name, ec.gender " +
                "FROM event_categories ec JOIN categories c ON c.id = ec.category_id " +
                "WHERE ec.event_id = ? AND c.is_archived = false ORDER BY ec.gender, c.name";
        List<String> rows = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, eventId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    rows.add(String.format("[%d] %s - %s (%s)",
                            rs.getInt("id"), rs.getString("code"),
                            rs.getString("name"), rs.getString("gender")));
                }
            }
        }
        return rows;
    }
}