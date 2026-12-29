package com.example.subscriptionmanager.exception;

public class ForbiddenException extends RuntimeException{
    public ForbiddenException(){
        super("You are not allowed to do this");
    }
}
