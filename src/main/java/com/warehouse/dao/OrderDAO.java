package com.warehouse.dao;

import com.warehouse.model.Order;
import java.util.List;

public interface OrderDAO {
    void addOrder(Order order);
    Order getOrder(int id);
    List<Order> getAllOrders();
    List<Order> getOrdersByStatus(String status);
    void updateOrderStatus(int id, String status);
}