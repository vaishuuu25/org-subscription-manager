package com.example.subscriptionmanager.organisation;


import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.Currency;
import java.util.Objects;

@Entity
@Table(name="organisation")
public class Organisation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private Currency currency;

    @Column(nullable = false,updatable = false)
    private LocalDateTime createdAt;

    public Organisation(String name,Currency currency) {
        Objects.requireNonNull(currency,"Currency cannot be null");
        this.name = name;
        this.currency=currency;
    }

    protected Organisation(){}

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Currency getCurrency() {
        return currency;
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
