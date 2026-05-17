package com.clothing.repository;

import com.clothing.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    // 根据用户ID查询订单
    List<Order> findByUserId(Long userId);
    // 根据订单状态查询
    List<Order> findByStatus(String status);

}