package com.example.subscriptionmanager.exception;

public class OrganisationNotFoundException extends RuntimeException{
    public OrganisationNotFoundException(){
        super("Organisation not found");
    }
}
