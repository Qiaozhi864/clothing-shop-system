package com.clothing.service.impl;

import com.clothing.entity.Cart;
import com.clothing.repository.CartRepository;
import com.clothing.repository.ProductRepository;
import com.clothing.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class CartServiceImpl implements CartService {

    @Autowired
    private CartRepository cartRepository;
    @Autowired
    private ProductRepository productRepository;

    @Override
    public void addCart(Cart cart) {
        cart.setCreateTime(LocalDateTime.now());
        cart.setQuantity(1); // 默认数量1
        cartRepository.save(cart);
    }

    @Override
    public List<Cart> findByUserId(Long userId) {
        return cartRepository.findByUserId(userId);
    }

    @Override
    public void deleteCart(Long id) {
        productRepository.decreaseStock(cartRepository.findById(id).get().getProductId());
        cartRepository.deleteById(id);
    }

    @Override
    public void clearCart(Long userId) {
        cartRepository.deleteByUserId(userId);
    }
}