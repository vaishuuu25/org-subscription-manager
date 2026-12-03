package com.example.subscriptionmanager.exception;

public class InvalidEmailOrPasswordException extends RuntimeException{
    public InvalidEmailOrPasswordException(){
        super("Invalid email or password");
    }
}
