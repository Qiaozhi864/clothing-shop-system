package com.clothing.service;

import com.clothing.entity.User;
import java.util.List;

public interface UserService {
    User login(String username, String password, String role);
    boolean register(User user);
    List<User> findAllUsers();
    User findById(Long id);
    void deleteById(Long id);
    User updateUser(User user);
}