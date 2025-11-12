package com.example.userService.UserService.Exceptions;

public class ResouceNotFoundException extends RuntimeException{

    //extra properties
    public ResouceNotFoundException(){
        super("Resource not found on server!");

    }
    public ResouceNotFoundException(String message){
        super(message);
    }
}
