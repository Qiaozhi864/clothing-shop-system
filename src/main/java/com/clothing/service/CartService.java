package com.clothing.service;

import com.clothing.entity.Cart;
import java.util.List;

public interface CartService {
    void addCart(Cart cart);
    List<Cart> findByUserId(Long userId);
    void deleteCart(Long id);
    void clearCart(Long userId);
}