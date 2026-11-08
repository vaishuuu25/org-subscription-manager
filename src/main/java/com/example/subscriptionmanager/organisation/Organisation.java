package com.example.subscriptionmanager.organisation;


import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name="organisation")
public class Organisation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;


    @Column(nullable = false,updatable = false)
    private LocalDateTime createdAt;

    public Organisation(String name) {
        this.name = name;
    }

    protected Organisation(){}

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }


    public void setName(String name) {
        this.name = name;
    }


    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    @PrePersist
    public void prePersist(){
        this.createdAt=LocalDateTime.now();
    }

}
