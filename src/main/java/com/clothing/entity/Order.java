package com.clothing.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "`order`") // order是关键字，需转义
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId; // 用户ID

    @Column(nullable = false, unique = true,length = 50)
    private String orderNo; // 订单编号

    @Column(nullable = false)
    private BigDecimal totalPrice; // 总价

    @Column(nullable = false)
    private String status; // cart:购物车, paid:已付款, received:已到货

    private LocalDateTime createTime;
}