package com.warehouse.service;

import com.warehouse.config.DatabaseConfig;
import com.warehouse.dao.*;
import com.warehouse.model.Order;
import com.warehouse.model.Part;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

public class WarehouseService {
    private static final Logger logger = Logger.getLogger(WarehouseService.class.getName());
    private PartDAO partDAO;
    private OrderDAO orderDAO;

    public WarehouseService() {
        this.partDAO = new PartDAOImpl();
        this.orderDAO = new OrderDAOImpl();
    }

    public PartDAO getPartDAO() { return partDAO; }
    public OrderDAO getOrderDAO() { return orderDAO; }

    public boolean createOrderWithTransaction(int partId, String customerName, int quantity) {
        Connection conn = null;
        try {
            conn = DatabaseConfig.getConnection();
            conn.setAutoCommit(false);

            Part part = partDAO.getPart(partId);
            if (part == null || part.getQuantity() < quantity) {
                logger.warning("Insufficient quantity for part ID: " + partId);
                conn.rollback();
                return false;
            }

            String updateSql = "UPDATE parts SET quantity = quantity - ? WHERE id = ?";
            try (var pstmt = conn.prepareStatement(updateSql)) {
                pstmt.setInt(1, quantity);
                pstmt.setInt(2, partId);
                pstmt.executeUpdate();
            }

            Order order = new Order(partId, customerName, "PENDING");
            String insertSql = "INSERT INTO orders (part_id, customer_name, status) VALUES (?, ?, ?)";
            try (var pstmt = conn.prepareStatement(insertSql)) {
                pstmt.setInt(1, order.getPartId());
                pstmt.setString(2, order.getCustomerName());
                pstmt.setString(3, order.getStatus());
                pstmt.executeUpdate();
            }

            conn.commit();
            logger.info("Transaction committed: Order created for " + customerName);
            return true;

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                    logger.log(Level.SEVERE, "Transaction rolled back", e);
                } catch (SQLException ex) {
                    logger.log(Level.SEVERE, "Error during rollback", ex);
                }
            }
            logger.log(Level.SEVERE, "Error creating order with transaction", e);
            return false;
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    logger.log(Level.SEVERE, "Error closing connection", e);
                }
            }
        }
    }

    public List<Part> searchParts(String name) {
        return partDAO.searchPartsByName(name);
    }

    public List<Order> filterOrdersByStatus(String status) {
        return orderDAO.getOrdersByStatus(status);
    }
}