package com.training.repository;

import com.training.model.Usage;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class UsageRepositoryImpl implements UsageRepository {
    private final Map<String, Usage> usageStore = new ConcurrentHashMap<>();

    @Override
    public void save(Usage usage) {
        usageStore.put(usage.getUsageId(), usage);
    }

    @Override
    public List<Usage> findAll() {
        return new ArrayList<>(usageStore.values());
    }

    @Override
    public List<Usage> findBySubscriptionAndCycle(String subscriptionId, YearMonth billingCycle) {
        return usageStore.values().stream()
                .filter(usage -> usage.getSubscriptionId().equals(subscriptionId))
                .filter(usage -> YearMonth.from(usage.getTimestamp()).equals(billingCycle))
                .collect(Collectors.toList());
    }

    @Override
    public List<Usage> findByCycle(YearMonth billingCycle) {
        return usageStore.values().stream()
                .filter(usage -> YearMonth.from(usage.getTimestamp()).equals(billingCycle))
                .collect(Collectors.toList());
    }
    @Override
    public List<Usage> findBySubscriptionId(String subscriptionId) {
        return usageStore.values().stream()
                .filter(usage -> usage.getSubscriptionId().equals(subscriptionId))
                .collect(Collectors.toList());
    }
}