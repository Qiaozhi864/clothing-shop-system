package com.clothing.service.impl;

import com.clothing.entity.User;
import com.clothing.repository.UserRepository;
import com.clothing.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;


@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public User login(String username, String password, String role) {
        return userRepository.findByUsernameAndPasswordAndRole(username, password, role).orElse(null);
    }

    @Override
    public boolean register(User user) {
        if (userRepository.findByUsername(user.getUsername()).isPresent()) {
            return false; // 用户名已存在
        }
        user.setRole("user");
        user.setCreateTime(LocalDateTime.now());
        userRepository.save(user);
        return true;
    }

    @Override
    public List<User> findAllUsers() {
        return userRepository.findAll();
    }

    @Override
    public User findById(Long id) {
        return userRepository.findById(id).orElse(null);
    }

    @Override
    public void deleteById(Long id) {
        userRepository.deleteById(id);
    }

    @Override
    public User updateUser(User user) {
        return userRepository.save(user);
    }
}