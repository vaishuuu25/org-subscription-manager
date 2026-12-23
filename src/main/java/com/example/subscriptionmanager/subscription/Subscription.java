package com.example.subscriptionmanager.subscription;

import com.example.subscriptionmanager.organisation.Organisation;
import com.example.subscriptionmanager.user.User;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
public class Subscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false)
    private String vendor;

    @NotBlank
    @Column(nullable = false)
    private String planName;

    @NotNull
    @Column(nullable = false,precision = 12,scale = 2)
    private BigDecimal cost;

    @NotNull
    @Column(nullable = false)
    @Enumerated(value = EnumType.STRING)
    private BillingCycle billingCycle;

    @NotNull
    @Column(nullable = false,updatable = false)
    private LocalDate startDate;

    @NotNull
    @Column(nullable = false)
    private LocalDate renewalDate;

    @Column(nullable = false)
    private int noticePeriodDays;

    @Column(nullable = false)
    private boolean autoRenew;

    private LocalDate trialEndDate;

    @NotNull
    @Enumerated(value = EnumType.STRING)
    private SubscriptionStatus status;

    @ManyToOne(optional = false,fetch=FetchType.LAZY)
    @JoinColumn(name= "owner_id",nullable = false)
    private User owner;

    @ManyToOne(optional = false,fetch=FetchType.LAZY)
    @JoinColumn(name= "organisation_id",nullable = false)
    private Organisation organisation;

    protected Subscription(){}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getVendor() {
        return vendor;
    }

    public void setVendor(String vendor) {
        this.vendor = vendor;
    }

    public String getPlanName() {
        return planName;
    }

    public void setPlanName(String planName) {
        this.planName = planName;
    }

    public BigDecimal getCost() {
        return cost;
    }

    public void setCost(BigDecimal cost) {
        this.cost = cost;
    }

    public BillingCycle getBillingCycle() {
        return billingCycle;
    }

    public void setBillingCycle(BillingCycle billingCycle) {
        this.billingCycle = billingCycle;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getRenewalDate() {
        return renewalDate;
    }

    public void setRenewalDate(LocalDate renewalDate) {
        this.renewalDate = renewalDate;
    }

    public int getNoticePeriodDays() {
        return noticePeriodDays;
    }

    public void setNoticePeriodDays(int noticePeriodDays) {
        this.noticePeriodDays = noticePeriodDays;
    }

    public boolean isAutoRenew() {
        return autoRenew;
    }

    public void setAutoRenew(boolean autoRenew) {
        this.autoRenew = autoRenew;
    }

    public LocalDate getTrialEndDate() {
        return trialEndDate;
    }

    public void setTrialEndDate(LocalDate trialEndDate) {
        this.trialEndDate = trialEndDate;
    }

    public SubscriptionStatus getStatus() {
        return status;
    }

    public void setStatus(SubscriptionStatus status) {
        this.status = status;
    }

    public User getOwner() {
        return owner;
    }

    public void setOwner(User owner) {
        this.owner = owner;
    }

    public Organisation getOrganisation() {
        return organisation;
    }

    public void setOrganisation(Organisation organisation) {
        this.organisation = organisation;
    }
}
