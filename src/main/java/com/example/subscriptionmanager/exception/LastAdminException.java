package com.example.subscriptionmanager.exception;

public class LastAdminException extends RuntimeException{
    public LastAdminException(){
        super("The last admin of an organisation cannot be removed or demoted");
    }
}
