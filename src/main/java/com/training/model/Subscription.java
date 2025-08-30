package com.training.model;

import java.time.LocalDate;
import java.util.UUID;

public class Subscription {
    private final String subscriptionId;
    private String customerId;
    private String planId;
    private String mobileNumber;
    private LocalDate startDate;
    private LocalDate endDate;
    private boolean isMnpPending; // Mobile Number Portability
    private String familyId; // To group subscriptions in a family plan
    private double lastMonthRolloverDataGb;

    public Subscription(String customerId, String planId, String mobileNumber, String familyId) {
        this.subscriptionId = UUID.randomUUID().toString();
        this.customerId = customerId;
        this.planId = planId;
        this.mobileNumber = mobileNumber;
        this.startDate = LocalDate.now();
        this.isMnpPending = false;
        this.familyId = familyId;
        this.lastMonthRolloverDataGb = 0.0;
    }

    // --- Getters and Setters ---
    public String getSubscriptionId() { return subscriptionId; }
    public String getCustomerId() { return customerId; }
    public String getPlanId() { return planId; }
    public void setPlanId(String planId) { this.planId = planId; }
    public String getMobileNumber() { return mobileNumber; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }
    public boolean isMnpPending() { return isMnpPending; }
    public void setMnpPending(boolean mnpPending) { this.isMnpPending = mnpPending; }
    public String getFamilyId() { return familyId; }
    public double getLastMonthRolloverDataGb() { return lastMonthRolloverDataGb; }
    public void setLastMonthRolloverDataGb(double lastMonthRolloverDataGb) { this.lastMonthRolloverDataGb = lastMonthRolloverDataGb; }
}