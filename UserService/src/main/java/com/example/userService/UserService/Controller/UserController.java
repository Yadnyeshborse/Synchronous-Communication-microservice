package com.example.userService.UserService.Controller;

import com.example.userService.UserService.Service.UserService;
import com.example.userService.UserService.entities.User;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    @Autowired
    private UserService userService;

    @PostMapping
    public ResponseEntity<User> createUser(@RequestBody User user) {
        User user1 = userService.saveUser(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(user1);
    }

    @GetMapping("/{userID}")
   // @CircuitBreaker(name = "ratingHotelBreaker", fallbackMethod = "ratingHotelFallback")
    public ResponseEntity<User> getSingleUser(@PathVariable String userID) {
        User user = userService.getUser(userID);
        return ResponseEntity.ok(user);
    }

    @GetMapping
    public ResponseEntity<List<User>> getAllUser() {
        List<User> allUser = userService.getAllUser();
        return ResponseEntity.ok(allUser);
    }

    // fallback method (NOT a @GetMapping)
//    public ResponseEntity<User> ratingHotelFallback(String userID, Exception ex) {
//        logger.info("Fallback is executed because service is down: {}", ex.getMessage());
//
//        User user = User.builder()
//                .email("rajpatil@gmail.com")
//                .name("Dummy User")
//                .about("This user is created as a dummy because the real service is down.")
//                .userId("1237")
//                .build();
//        return new ResponseEntity<>(user, HttpStatus.OK);
//    }
}
