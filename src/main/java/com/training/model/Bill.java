package com.training.model;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.UUID;

public class Bill {
    private final String billId;
    private final String subscriptionId;
    private final YearMonth billingCycle;
    // Itemized charges
    private double baseRental;
    private double dataOverageCharge;
    private double voiceOverageCharge;
    private double smsOverageCharge;
    private double roamingCharge;
    private double familyFairnessSurcharge;
    private double referralDiscount;
    private double subtotal;
    private double gst; // Goods and Services Tax
    private double totalAmount;
    // Status
    private LocalDate dueDate;
    private boolean isPaid;

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public Bill(String subscriptionId, YearMonth billingCycle) {
        this.billId = UUID.randomUUID().toString();
        this.subscriptionId = subscriptionId;
        this.billingCycle = billingCycle;
        this.dueDate = billingCycle.atEndOfMonth().plusDays(15);
        this.isPaid = false;
    }

    // --- Getters and Setters ---
    public String getBillId() {
        return billId;
    }

    public String getSubscriptionId() {
        return subscriptionId;
    }

    public YearMonth getBillingCycle() {
        return billingCycle;
    }

    public double getBaseRental() {
        return baseRental;
    }

    public void setBaseRental(double baseRental) {
        this.baseRental = baseRental;
    }

    public double getDataOverageCharge() {
        return dataOverageCharge;
    }

    public void setDataOverageCharge(double dataOverageCharge) {
        this.dataOverageCharge = dataOverageCharge;
    }

    public double getVoiceOverageCharge() {
        return voiceOverageCharge;
    }

    public void setVoiceOverageCharge(double voiceOverageCharge) {
        this.voiceOverageCharge = voiceOverageCharge;
    }

    public double getSmsOverageCharge() {
        return smsOverageCharge;
    }

    public void setSmsOverageCharge(double smsOverageCharge) {
        this.smsOverageCharge = smsOverageCharge;
    }

    public double getRoamingCharge() {
        return roamingCharge;
    }

    public void setRoamingCharge(double roamingCharge) {
        this.roamingCharge = roamingCharge;
    }

    public double getFamilyFairnessSurcharge() {
        return familyFairnessSurcharge;
    }

    public void setFamilyFairnessSurcharge(double familyFairnessSurcharge) {
        this.familyFairnessSurcharge = familyFairnessSurcharge;
    }

    public double getReferralDiscount() {
        return referralDiscount;
    }

    public void setReferralDiscount(double referralDiscount) {
        this.referralDiscount = referralDiscount;
    }

    public double getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(double subtotal) {
        this.subtotal = subtotal;
    }

    public double getGst() {
        return gst;
    }

    public void setGst(double gst) {
        this.gst = gst;
    }

    public double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(double totalAmount) {
        this.totalAmount = totalAmount;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public boolean isPaid() {
        return isPaid;
    }

    public void setPaid(boolean paid) {
        isPaid = paid;
    }

    @Override
    public String toString() {
        return String.format(
                "Bill ID: %s | Cycle: %s | Total: ₹%.2f | Base: %.2f | Overage: %.2f | Surcharge: %.2f | Discount: %.2f | GST: %.2f",
                getBillId().substring(0, 8), getBillingCycle(), getTotalAmount(), getBaseRental(),
                getDataOverageCharge() + getVoiceOverageCharge(), getFamilyFairnessSurcharge(), getReferralDiscount(), getGst()
        );

    }
}