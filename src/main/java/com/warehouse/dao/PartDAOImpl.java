package com.warehouse.dao;

import com.warehouse.config.DatabaseConfig;
import com.warehouse.model.Part;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class PartDAOImpl implements PartDAO {
    private static final Logger logger = Logger.getLogger(PartDAOImpl.class.getName());

    @Override
    public void addPart(Part part) {
        String sql = "INSERT INTO parts (name, quantity, price) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, part.getName());
            pstmt.setInt(2, part.getQuantity());
            pstmt.setDouble(3, part.getPrice());
            pstmt.executeUpdate();
            logger.info("Part added: " + part.getName());
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error adding part", e);
        }
    }

    @Override
    public Part getPart(int id) {
        String sql = "SELECT * FROM parts WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                Part part = new Part();
                part.setId(rs.getInt("id"));
                part.setName(rs.getString("name"));
                part.setQuantity(rs.getInt("quantity"));
                part.setPrice(rs.getDouble("price"));
                return part;
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error getting part", e);
        }
        return null;
    }

    @Override
    public List<Part> getAllParts() {
        List<Part> parts = new ArrayList<>();
        String sql = "SELECT * FROM parts";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                Part part = new Part();
                part.setId(rs.getInt("id"));
                part.setName(rs.getString("name"));
                part.setQuantity(rs.getInt("quantity"));
                part.setPrice(rs.getDouble("price"));
                parts.add(part);
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error getting all parts", e);
        }
        return parts;
    }

    @Override
    public List<Part> searchPartsByName(String name) {
        List<Part> parts = new ArrayList<>();
        String sql = "SELECT * FROM parts WHERE name LIKE ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, "%" + name + "%");
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                Part part = new Part();
                part.setId(rs.getInt("id"));
                part.setName(rs.getString("name"));
                part.setQuantity(rs.getInt("quantity"));
                part.setPrice(rs.getDouble("price"));
                parts.add(part);
            }
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error searching parts", e);
        }
        return parts;
    }

    @Override
    public void updatePart(Part part) {
        String sql = "UPDATE parts SET name = ?, quantity = ?, price = ? WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, part.getName());
            pstmt.setInt(2, part.getQuantity());
            pstmt.setDouble(3, part.getPrice());
            pstmt.setInt(4, part.getId());
            pstmt.executeUpdate();
            logger.info("Part updated: " + part.getId());
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error updating part", e);
        }
    }

    @Override
    public void deletePart(int id) {
        String sql = "DELETE FROM parts WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
            logger.info("Part deleted: " + id);
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error deleting part", e);
        }
    }

    @Override
    public boolean updateQuantity(int id, int quantity) {
        String sql = "UPDATE parts SET quantity = quantity - ? WHERE id = ? AND quantity >= ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, quantity);
            pstmt.setInt(2, id);
            pstmt.setInt(3, quantity);
            int affected = pstmt.executeUpdate();
            return affected > 0;
        } catch (SQLException e) {
            logger.log(Level.SEVERE, "Error updating quantity", e);
            return false;
        }
    }
}