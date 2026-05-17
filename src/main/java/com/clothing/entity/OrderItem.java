package com.clothing.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Entity
@Table(name = "order_item")
public class OrderItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long orderId; // 订单ID

    @Column(nullable = false)
    private Long productId; // 商品ID

    @Column(nullable = false)
    private String size; // 尺码

    @Column(nullable = false)
    private String color; // 颜色

    @Column(nullable = false)
    private Integer quantity; // 数量

    @Column(nullable = false)
    private BigDecimal price; // 单价
}