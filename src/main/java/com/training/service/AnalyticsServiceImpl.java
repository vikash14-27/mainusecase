package com.training.service;

import com.training.model.Bill;
import com.training.model.Plan;
import com.training.model.Subscription;
import com.training.model.Usage;
import com.training.repository.*;

import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class AnalyticsServiceImpl implements AnalyticsService {
    private final UsageRepository usageRepository;
    private final BillRepository billRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final PlanRepository planRepository;

    public AnalyticsServiceImpl(UsageRepository usageRepository, BillRepository billRepository, SubscriptionRepository subscriptionRepository, PlanRepository planRepository) {
        this.usageRepository = usageRepository;
        this.billRepository = billRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.planRepository = planRepository;
    }

    @Override
    public List<String> topNDataUsers(int n, YearMonth billingCycle) {
        return usageRepository.findByCycle(billingCycle).stream()
                .collect(Collectors.groupingBy(Usage::getSubscriptionId, Collectors.summingDouble(Usage::getDataGb)))
                .entrySet().stream()
                .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
                .limit(n)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    @Override
    public Map<String, Double> arpuByPlan(YearMonth billingCycle) {
        // Create a map of Subscription ID -> Plan ID
        Map<String, String> subToPlanMap = subscriptionRepository.findAll().stream()
                .collect(Collectors.toMap(Subscription::getSubscriptionId, Subscription::getPlanId));

        // Group bills by plan and calculate average revenue
        return billRepository.findByCycle(billingCycle).stream()
                .collect(Collectors.groupingBy(
                        bill -> subToPlanMap.getOrDefault(bill.getSubscriptionId(), "Unknown Plan"),
                        Collectors.averagingDouble(Bill::getTotalAmount)
                ));
    }

    @Override
    public Map<String, String> recommendPlanUpgrades() {
        Map<String, Double> customerOverageTotals = billRepository.findAll().stream()
                .filter(b -> b.getDataOverageCharge() > 500) // High overage threshold
                .collect(Collectors.groupingBy(
                        b -> subscriptionRepository.findById(b.getSubscriptionId()).getCustomerId(),
                        Collectors.summingDouble(Bill::getDataOverageCharge)
                ));

        List<Plan> allPlans = planRepository.findAll();

        return customerOverageTotals.entrySet().stream()
                .collect(Collectors.toMap(
                        Map.Entry::getKey, // Customer ID
                        entry -> "Consider upgrading to a plan with more data." // Simplified recommendation
                ));
    }

    @Override
    public Map<String, java.util.DoubleSummaryStatistics> overageDistributionByPlan(YearMonth billingCycle) {
        Map<String, String> subToPlanMap = subscriptionRepository.findAll().stream()
                .collect(Collectors.toMap(Subscription::getSubscriptionId, Subscription::getPlanId));

        return billRepository.findByCycle(billingCycle).stream()
                .filter(b -> (b.getDataOverageCharge() + b.getVoiceOverageCharge() + b.getSmsOverageCharge()) > 0)
                .collect(Collectors.groupingBy(
                        bill -> subToPlanMap.getOrDefault(bill.getSubscriptionId(), "Unknown Plan"),
                        Collectors.summarizingDouble(b -> b.getDataOverageCharge() + b.getVoiceOverageCharge() + b.getSmsOverageCharge())
                ));
    }
}