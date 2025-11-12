package com.example.userService.UserService.repositeries;

import com.example.userService.UserService.entities.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepositories extends JpaRepository<User,String> {
}
