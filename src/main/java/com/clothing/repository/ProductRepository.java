package com.clothing.repository;

import com.clothing.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    // 按分类分页查询商品
    Page<Product> findByCategoryId(Long categoryId, Pageable pageable);

    // 按名称模糊分页查询
    Page<Product> findByNameContaining(String name, Pageable pageable);

    // 按分类+名称模糊分页查询
    Page<Product> findByCategoryIdAndNameContaining(Long categoryId, String name, Pageable pageable);

    // 根据商品ID 库存固定减 1
    @Modifying
    @Transactional
    @Query("UPDATE Product p SET p.stock = p.stock - 1 WHERE p.id = :productId AND p.stock >= 1")
    int decreaseStock(@Param("productId") Long productId);

}