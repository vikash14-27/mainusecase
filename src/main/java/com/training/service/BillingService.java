package com.training.service;

import com.training.model.Bill;
import java.time.YearMonth;

public interface BillingService {
    /**
     * Generates a detailed, itemized invoice for a subscription for a specific month.
     * @param subscriptionId The ID of the subscription to bill.
     * @param billingCycle The year and month for the billing cycle.
     * @return The generated Bill object.
     * @throws com.training.exception.BillingException if invoice generation fails.
     */
    Bill generateInvoice(String subscriptionId, YearMonth billingCycle);
}