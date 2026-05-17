package com.clothing.service.impl;

import com.clothing.entity.Order;
import com.clothing.entity.OrderItem;
import com.clothing.repository.OrderItemRepository;
import com.clothing.repository.OrderRepository;
import com.clothing.repository.ProductRepository;
import com.clothing.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class OrderServiceImpl implements OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;
    @Autowired
    private ProductRepository productRepository;
    @Override
    @Transactional(rollbackFor = Exception.class) // 事务：订单状态+库存扣减原子操作
    public void confirmReceive(Long orderId) {
        // 1. 校验订单
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("订单不存在"));
        if (!"paid".equals(order.getStatus())) {
            throw new RuntimeException("仅已支付订单可确认收货");
        }

        // 2. 查询订单明细（修复：查不到也不报错！）
        List<OrderItem> orderItems = orderItemRepository.findByOrderId(orderId);

        // 3. 如果有明细，才扣库存；没有明细，直接改状态（兼容老数据）
        if (orderItems != null && !orderItems.isEmpty()) {
            Map<Long, Integer> productQuantityMap = new HashMap<>();
            for (OrderItem item : orderItems) {
                Long productId = item.getProductId();
                int quantity = item.getQuantity();
                productQuantityMap.put(productId, productQuantityMap.getOrDefault(productId, 0) + quantity);
            }

            // 扣减库存
            for (Map.Entry<Long, Integer> entry : productQuantityMap.entrySet()) {
                Long productId = entry.getKey();
                int totalBuyQuantity = entry.getValue();
                int updatedRows = productRepository.decreaseStock(productId);
                if (updatedRows == 0) {
                    throw new RuntimeException("商品库存不足，扣减失败");
                }
            }
        }

        // 4. 无论有没有明细，都更新订单状态为已收货
        order.setStatus("received");
        orderRepository.save(order);
    }

    @Override
    public void createOrder(Order order) {
        order.setOrderNo(UUID.randomUUID().toString().replace("-", "")); // 生成订单编号
        order.setCreateTime(LocalDateTime.now());
        orderRepository.save(order);
    }

    @Override
    public List<Order> findByUserId(Long userId) {
        return orderRepository.findByUserId(userId);
    }
    @Override
    public List<Order> findAllOrders() {
        return orderRepository.findAll();
    }
    @Override
    public Order findById(Long id) {
        return orderRepository.findById(id).orElse(null);
    }
    @Override
    public void updateOrder(Order order) {
        orderRepository.save(order);
    }
    @Override
    public void deleteOrder(Long id) {
        // 删除订单项
        orderItemRepository.deleteByOrderId(id);
        // 删除订单
        orderRepository.deleteById(id);
    }

}