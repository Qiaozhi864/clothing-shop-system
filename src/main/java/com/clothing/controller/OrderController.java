package com.clothing.controller;

import com.clothing.common.Result;
import com.clothing.entity.Order;
import com.clothing.service.OrderService;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/order")
@CrossOrigin
public class OrderController {
    @Resource
    private OrderService orderService;
    // 创建订单
    @PostMapping
    public Result createOrder(@RequestBody Order order) {
        orderService.createOrder(order);
        return Result.success("订单创建成功");
    }

    // 根据用户ID查询订单
    @GetMapping("/{userId}")
    public Result<List<Order>> findByUserId(@PathVariable Long userId) {
        return Result.success(orderService.findByUserId(userId));
    }

    // 管理员查询所有订单
    @GetMapping("/all")
    public Result<List<Order>> findAll() {
        return Result.success(orderService.findAllOrders());
    }

    // 根据ID查询订单
    @GetMapping("/detail/{id}")
    public Result<Order> findById(@PathVariable Long id) {
        return Result.success(orderService.findById(id));
    }

    // 管理员修改订单
    // 修改订单（兼容管理员修改、用户端确认收货，彻底解决orderNo非空报错）
    @PutMapping
    public Result updateOrder(@RequestBody Order orderParam) {
        try {
            // 1. 根据前端传的订单ID，查询数据库里的完整原订单（包含orderNo等所有非空字段）
            Order existOrder = orderService.findById(orderParam.getId());
            if (existOrder == null) {
                return Result.error("订单不存在");
            }

            // 2. 仅更新前端传的状态字段，其他所有字段（orderNo、userId、总价等）完全保持数据库原值
            existOrder.setStatus(orderParam.getStatus());

            // 3. 用补全了所有非空字段的原订单执行更新，彻底解决非空约束报错
            orderService.updateOrder(existOrder);

            return Result.success("订单修改成功");
        } catch (Exception e) {
            e.printStackTrace(); // 方便排查问题，可保留/删除
            return Result.error("操作失败");
        }
    }

    // 管理员删除订单
    @DeleteMapping("/{id}")
    public Result deleteOrder(@PathVariable Long id) {
        orderService.deleteOrder(id);
        return Result.success("订单删除成功");
    }
    @PostMapping("/confirmReceive/{orderId}")
    public void confirmReceive(@PathVariable Long orderId) {
        orderService.confirmReceive(orderId);
    }
}