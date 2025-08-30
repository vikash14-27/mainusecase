package com.training.service;

import com.training.model.Customer;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

public interface AnalyticsService {
    /**
     * Finds the top N data users for a given billing cycle.
     */
    List<String> topNDataUsers(int n, YearMonth billingCycle);

    /**
     * Calculates the Average Revenue Per User (ARPU) grouped by plan.
     */
    Map<String, Double> arpuByPlan(YearMonth billingCycle);

    /**
     * Recommends plan upgrades for customers with high overage charges.
     */
    Map<String, String> recommendPlanUpgrades();
    Map<String, java.util.DoubleSummaryStatistics> overageDistributionByPlan(YearMonth billingCycle);
}