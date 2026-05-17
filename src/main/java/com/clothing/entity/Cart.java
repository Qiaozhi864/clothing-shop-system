package com.clothing.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "cart",
        uniqueConstraints = @UniqueConstraint(
                columnNames = {"user_id", "product_id", "size", "color"}
        )
)
public class Cart {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private Long productId;

    @Column(nullable = false, length = 20)
    private String size;

    @Column(nullable = false, length = 20)
    private String color;

    private Integer quantity;

    private LocalDateTime createTime;


}