package com.example.subscriptionmanager.security;

import com.example.subscriptionmanager.user.Role;

public class AuthenticatedUser {
    private final Long userId;
    private final Long organisationId;
    private final Role role;

    public AuthenticatedUser(Long userId, Long organisationId, Role role) {
        this.userId = userId;
        this.organisationId = organisationId;
        this.role = role;
    }

    public Long getUserId() {
        return userId;
    }

    public Long getOrganisationId() {
        return organisationId;
    }

    public Role getRole() {
        return role;
    }
}
