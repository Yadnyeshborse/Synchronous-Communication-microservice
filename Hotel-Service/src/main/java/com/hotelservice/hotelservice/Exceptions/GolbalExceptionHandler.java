package com.hotelservice.hotelservice.Exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GolbalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, Object>> notFoundHandler(ResourceNotFoundException exception) {
        Map<String, Object> map = new HashMap<>();
        map.put("message", exception.getMessage());
        map.put("status", false);  // You might want to keep this as 'false' to indicate failure
        map.put("error", HttpStatus.NOT_FOUND);  // Changed key to 'error' for better clarity
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(map);
    }
}
