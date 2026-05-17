package com.clothing.repository;

import com.clothing.entity.Cart;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface CartRepository extends JpaRepository<Cart, Long> {
    // 根据用户ID查询购物车
    List<Cart> findByUserId(Long userId);
    // 根据用户ID删除购物车
    void deleteByUserId(Long userId);
}