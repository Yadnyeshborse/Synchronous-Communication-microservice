package com.example.userService.UserService.Service;

import com.example.userService.UserService.entities.User;

import java.util.List;

public interface UserService {

    //user operation
    //create
    User saveUser(User user);
    List<User> getAllUser();

    User getUser(String userId);
}
