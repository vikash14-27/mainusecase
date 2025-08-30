package com.training.model;

import java.util.UUID;

public class Plan {
    private final String planId;
    private String planName;
    private double monthlyRental;
    // Allowances
    private double dataAllowanceGb;
    private int voiceAllowanceMinutes;
    private int smsAllowance;
    // Overage Rates
    private double overageRateData; // per GB
    private double overageRateVoice; // per Minute
    private double overageRateSms; // per SMS
    // Special Rules
    private double domesticRoamingDataUpliftPercent;
    private double internationalRoamingChargeFlat;
    private boolean hasWeekendFreeMinutes;
    private double familyShareCapPercent; // e.g., 0.60 for 60%

    public Plan(String planName, double monthlyRental, double dataAllowanceGb, int voiceAllowanceMinutes, int smsAllowance, double overageRateData, double overageRateVoice, double overageRateSms, double domesticRoamingDataUpliftPercent, double internationalRoamingChargeFlat, boolean hasWeekendFreeMinutes, double familyShareCapPercent) {
        this.planId = UUID.randomUUID().toString();
        this.planName = planName;
        this.monthlyRental = monthlyRental;
        this.dataAllowanceGb = dataAllowanceGb;
        this.voiceAllowanceMinutes = voiceAllowanceMinutes;
        this.smsAllowance = smsAllowance;
        this.overageRateData = overageRateData;
        this.overageRateVoice = overageRateVoice;
        this.overageRateSms = overageRateSms;
        this.domesticRoamingDataUpliftPercent = domesticRoamingDataUpliftPercent;
        this.internationalRoamingChargeFlat = internationalRoamingChargeFlat;
        this.hasWeekendFreeMinutes = hasWeekendFreeMinutes;
        this.familyShareCapPercent = familyShareCapPercent;
    }

    // --- Getters and Setters for all fields ---
    // (Generated for brevity)
    public String getPlanId() { return planId; }
    public String getPlanName() { return planName; }
    public void setPlanName(String planName) { this.planName = planName; }
    public double getMonthlyRental() { return monthlyRental; }
    public void setMonthlyRental(double monthlyRental) { this.monthlyRental = monthlyRental; }
    public double getDataAllowanceGb() { return dataAllowanceGb; }
    public int getVoiceAllowanceMinutes() { return voiceAllowanceMinutes; }
    public int getSmsAllowance() { return smsAllowance; }
    public double getOverageRateData() { return overageRateData; }
    public double getOverageRateVoice() { return overageRateVoice; }
    public double getOverageRateSms() { return overageRateSms; }
    public double getDomesticRoamingDataUpliftPercent() { return domesticRoamingDataUpliftPercent; }
    public double getInternationalRoamingChargeFlat() { return internationalRoamingChargeFlat; }
    public boolean hasWeekendFreeMinutes() { return hasWeekendFreeMinutes; }
    public double getFamilyShareCapPercent() { return familyShareCapPercent; }
}