package com.example.subscriptionmanager.security;

import org.springframework.security.core.context.SecurityContextHolder;

public final class CurrentUser {
    private CurrentUser(){

    }
    public static AuthenticatedUser get(){
        AuthenticatedUser principal=(AuthenticatedUser)(SecurityContextHolder.getContext().getAuthentication().getPrincipal());
        return principal;
    }
}
