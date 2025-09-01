package com.training.repository;

import com.training.model.Usage;
import java.time.YearMonth;
import java.util.List;

public interface UsageRepository {
    void save(Usage usage);
    List<Usage> findAll();
    List<Usage> findBySubscriptionAndCycle(String subscriptionId, YearMonth billingCycle);
    List<Usage> findByCycle(YearMonth billingCycle);
    List<Usage> findBySubscriptionId(String subscriptionId);
}