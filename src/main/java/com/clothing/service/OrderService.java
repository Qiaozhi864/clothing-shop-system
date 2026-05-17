package com.clothing.service;

import com.clothing.entity.Order;
import java.util.List;

public interface OrderService {
    void createOrder(Order order);
    List<Order> findByUserId(Long userId);
    List<Order> findAllOrders();
    Order findById(Long id);
    void updateOrder(Order order);
    void deleteOrder(Long id);
    void confirmReceive(Long orderId);
}