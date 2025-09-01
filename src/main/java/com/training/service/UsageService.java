package com.training.service;

import com.training.model.Usage;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

public interface UsageService {

    /**
     * Adds a single, specific usage record.
     */
    void addUsageRecord(String subscriptionId, LocalDateTime timestamp, double dataGb, int voiceMinutes, int smsCount, boolean isRoaming, boolean isInternational, boolean isNightTime);

    /**
     * Simulates a few random usage records for a subscription within a given month.
     */
    void simulateDefaultMonthlyUsage(String subscriptionId, YearMonth billingCycle);
    List<Usage> findUsageBySubscription(String subscriptionId);
}