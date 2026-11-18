package com.example.subscriptionmanager.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.Currency;

public class RegisterRequest {

    @NotBlank
    @Size(max = 100)
    private String userName;

    @Email
    @NotBlank
    @Size(max=254)
    private String email;

    @NotBlank
    @Size(min = 8, max=72)
    private String password;

    @NotBlank
    @Size(max = 100)
    private String organisationName;

    @NotNull
    private Currency currency;

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getOrganisationName() {
        return organisationName;
    }

    public void setOrganisationName(String organisationName) {
        this.organisationName = organisationName;
    }

    public Currency getCurrency() {
        return currency;
    }

    public void setCurrency(Currency currency) {
        this.currency = currency;
    }
}
