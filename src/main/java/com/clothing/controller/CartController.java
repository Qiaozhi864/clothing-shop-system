package com.clothing.controller;

import com.clothing.common.Result;
import com.clothing.entity.Cart;
import com.clothing.service.CartService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/cart")
@CrossOrigin
public class CartController {

    @Autowired
    private CartService cartService;

    // 添加购物车
    @PostMapping
    public Result addCart(@RequestBody Cart cart) {
        cartService.addCart(cart);
        return Result.success("加入购物车成功");
    }

    // 根据用户ID查询购物车
    @GetMapping("/{userId}")
    public Result<List<Cart>> findByUserId(@PathVariable Long userId) {
        return Result.success(cartService.findByUserId(userId));
    }

    // 删除购物车项
    @DeleteMapping("/{id}")
    public Result deleteCart(@PathVariable Long id) {
        cartService.deleteCart(id);
        return Result.success("删除成功");
    }

    // 清空购物车
    @DeleteMapping("/clear/{userId}")
    public Result clearCart(@PathVariable Long userId) {
        cartService.clearCart(userId);
        return Result.success("清空购物车成功");
    }
}