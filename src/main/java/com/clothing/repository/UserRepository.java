package com.clothing.repository;

import com.clothing.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    // 根据用户名+密码+角色查询
    Optional<User> findByUsernameAndPasswordAndRole(String username, String password, String role);
    // 根据用户名查询
    Optional<User> findByUsername(String username);
}