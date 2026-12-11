package com.example.subscriptionmanager.user;

import com.example.subscriptionmanager.organisation.Organisation;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name="users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false,unique = true)
    private String email;

    @Column(nullable = false)
    private String passwordHash;

    @ManyToOne(optional = false)
    @JoinColumn(name="organisation_id",nullable = false)
    private Organisation organisation;

    @Column(nullable = false)
    @Enumerated(value = EnumType.STRING)
    private Role role;

    @Column(nullable = false)
    private boolean active=true;

    @Column(nullable = false,updatable = false)
    private LocalDateTime createdAt;

    public User(String name,String email,String passwordHash,Organisation organisation){
        this.organisation= Objects.requireNonNull(organisation,"Organisation must not be null");
        this.name=name;
        this.email=email;
        this.passwordHash=passwordHash;
        this.role=Role.MEMBER;

    }

    protected User(){}   // JPA needs a no-argument constructor


    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public Role getRole() {
        return role;
    }

    public Organisation getOrganisation() {
        return organisation;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public boolean isActive() {
        return active;
    }

    public void deactivate() {
        if(!this.active){
            throw new IllegalStateException("User "+this.id+" is already deactivated");
        }
        this.active = false;
    }

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }

    public void makeAdmin(){
        if(this.role==Role.ADMIN){
            throw new IllegalStateException("User "+this.name+" is already an admin");
        }
        this.role=Role.ADMIN;
    }

    public void changeRole(Role role){
        Objects.requireNonNull(role,"Role must not be null");
        this.role=role;
    }
}
