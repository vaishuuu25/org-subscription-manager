package com.example.subscriptionmanager.user;

public class CreateUserResponse {
    private final Long id;
    private final String name;
    private final String email;
    private final Role role;
    private final Long organisationId;

    public CreateUserResponse(Long id, String name, String email, Role role, Long organisationId) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.role = role;
        this.organisationId = organisationId;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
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
}
