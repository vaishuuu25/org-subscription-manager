package com.example.subscriptionmanager.subscription;

import jakarta.persistence.*;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;

@Entity
public class PriceHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(optional = false,fetch = FetchType.LAZY)
    @JoinColumn(name = "subscription_id",nullable = false)
    private Subscription subscription;

    @NotNull
    @Column(nullable = false,precision = 12,scale = 2)
    private BigDecimal oldCost;

    @NotNull
    @Column(nullable = false,precision = 12,scale = 2)
    private BigDecimal newCost;

    @NotNull
    @Column(nullable = false)
    private LocalDate effectiveDate;

    @NotNull
    @Column(nullable = false,updatable = false)
    private LocalDateTime recordedAt;

    public PriceHistory(Subscription subscription, BigDecimal oldCost, BigDecimal newCost, LocalDate effectiveDate) {
        this.subscription = Objects.requireNonNull(subscription,"Subscription must not be null");
        this.oldCost = Objects.requireNonNull(oldCost,"Old cost must not be null");
        this.newCost = Objects.requireNonNull(newCost,"New cost must not be null");
        this.effectiveDate = Objects.requireNonNull(effectiveDate,"Effective date cannot be null");
    }

    protected PriceHistory(){}

    public Long getId() {
        return id;
    }

    public Subscription getSubscription() {
        return subscription;
    }

    public BigDecimal getOldCost() {
        return oldCost;
    }

    public BigDecimal getNewCost() {
        return newCost;
    }

    public LocalDate getEffectiveDate() {
        return effectiveDate;
    }

    public LocalDateTime getRecordedAt() {
        return recordedAt;
    }

    @PrePersist
    public void prePersist(){
        this.recordedAt=LocalDateTime.now();
    }
}
