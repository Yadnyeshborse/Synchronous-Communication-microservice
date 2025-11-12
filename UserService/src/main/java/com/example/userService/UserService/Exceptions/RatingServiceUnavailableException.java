package com.example.userService.UserService.Exceptions;

public class RatingServiceUnavailableException extends RuntimeException {
    public RatingServiceUnavailableException(String message) {
        super(message);
    }
}
