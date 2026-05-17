package com.clothing.controller;

import com.clothing.common.Result;
import com.clothing.entity.User;
import com.clothing.service.UserService;
import com.clothing.vo.LoginRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/user")
@CrossOrigin
public class UserController {

    @Autowired
    private UserService userService;

    // 登录
    @PostMapping("/login")
    public Result<User> login(@RequestBody LoginRequest request) {
        User user = userService.login(request.getUsername(), request.getPassword(), request.getRole());
        if (user != null) {
            return Result.success(user);
        } else {
            return Result.error("用户名或密码错误，请重新尝试");
        }
    }

    // 注册
    @PostMapping("/register")
    public Result register(@RequestBody User user) {
        boolean success = userService.register(user);
        if (success) {
            return Result.success("注册成功");
        } else {
            return Result.error("用户名已存在");
        }
    }

    // 管理员查询所有用户
    @GetMapping("/all")
    public Result<List<User>> findAll() {
        return Result.success(userService.findAllUsers());
    }

    // 管理员根据ID查询用户
    @GetMapping("/{id}")
    public Result<User> findById(@PathVariable Long id) {
        return Result.success(userService.findById(id));
    }

    // 管理员删除用户
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        userService.deleteById(id);
        return Result.success("删除成功");
    }

    // 管理员修改用户
    @PutMapping
    public Result update(@RequestBody User user) {
        userService.updateUser(user);
        return Result.success("修改成功");
    }
}