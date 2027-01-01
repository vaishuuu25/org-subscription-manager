package com.example.subscriptionmanager.subscription;

import java.math.BigDecimal;
import java.time.LocalDate;

public class SubscriptionResponse {
    private final Long id;
    private final String vendor;
    private final String planName;
    private final BigDecimal cost;
    private final BillingCycle billingCycle;
    private final LocalDate startDate;
    private final LocalDate renewalDate;
    private final LocalDate trialEndDate;
    private final int noticePeriodDays;
    private final boolean autoRenew;
    private final SubscriptionStatus status;
    private final Long ownerId;
    private final String ownerName;

    public SubscriptionResponse(Long id, String vendor, String planName, BigDecimal cost, BillingCycle billingCycle, LocalDate startDate, LocalDate renewalDate,int noticePeriodDays, boolean autoRenew, LocalDate trialEndDate,SubscriptionStatus status, Long ownerId, String ownerName) {
        this.id = id;
        this.vendor = vendor;
        this.planName = planName;
        this.cost = cost;
        this.billingCycle = billingCycle;
        this.startDate = startDate;
        this.renewalDate = renewalDate;
        this.noticePeriodDays = noticePeriodDays;
        this.autoRenew = autoRenew;
        this.trialEndDate=trialEndDate;
        this.status = status;
        this.ownerId = ownerId;
        this.ownerName = ownerName;
    }

    public String getVendor() {
        return vendor;
    }

    public Long getId() {
        return id;
    }

    public String getPlanName() {
        return planName;
    }

    public BigDecimal getCost() {
        return cost;
    }

    public BillingCycle getBillingCycle() {
        return billingCycle;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getRenewalDate() {
        return renewalDate;
    }

    public LocalDate getTrialEndDate() {
        return trialEndDate;
    }

    public int getNoticePeriodDays() {
        return noticePeriodDays;
    }

    public boolean isAutoRenew() {
        return autoRenew;
    }

    public SubscriptionStatus getStatus() {
        return status;
    }

    public Long getOwnerId() {
        return ownerId;
    }

    public String getOwnerName() {
        return ownerName;
    }

    public static SubscriptionResponse from(Subscription subscription) {
        return new SubscriptionResponse(
                subscription.getId(),
                subscription.getVendor(),
                subscription.getPlanName(),
                subscription.getCost(),
                subscription.getBillingCycle(),
                subscription.getStartDate(),
                subscription.getRenewalDate(),
                subscription.getNoticePeriodDays(),
                subscription.isAutoRenew(),
                subscription.getTrialEndDate(),
                subscription.getStatus(),
                subscription.getOwner().getId(),
                subscription.getOwner().getName()
        );
    }

    public LocalDate getCancelByDate() {
        return CancelByDate.calculate(renewalDate, noticePeriodDays);
    }
}
