package com.clothing.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "product")
public class Product {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name; // 商品名称

    @Column(nullable = false)
    private BigDecimal price; // 商品价格

    @Column(nullable = false)
    private Long categoryId; // 分类ID

    private String color; // 颜色（多个用逗号分隔）

    private String size; // 尺码（多个用逗号分隔）

    private String imageUrl; // 商品图片地址

    private String description; // 商品描述

    private Integer stock; // 库存

    private LocalDateTime createTime;
}