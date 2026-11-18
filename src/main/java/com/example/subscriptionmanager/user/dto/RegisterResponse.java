package com.example.subscriptionmanager.user.dto;

import com.example.subscriptionmanager.user.Role;

import java.util.Currency;

public class RegisterResponse {

    private final Long userId;
    private final String userName;
    private final String email;
    private final Role role;
    private final Long organisationId;
    private final String organisationName;
    private final Currency currency;

    public RegisterResponse(Long userId, String userName, String email,Role role,Long organisationId,String organisationName, Currency currency) {
        this.userId = userId;
        this.userName = userName;
        this.email = email;
        this.role=role;
        this.organisationId=organisationId;
        this.organisationName=organisationName;
        this.currency=currency;
    }

    public Long getUserId() {
        return userId;
    }

    public String getUserName() {
        return userName;
    }

    public String getEmail() {
        return email;
    }

    public Role getRole() {
        return role;
    }

    public Long getOrganisationId() {
        return organisationId;
    }
    public String getOrganisationName() {
        return organisationName;
    }

    public Currency getCurrency() {
        return currency;
    }
}
