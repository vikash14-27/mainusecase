package com.training.repository;

import com.training.model.Bill;
import com.training.model.Subscription;

import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class BillRepositoryImpl implements BillRepository {
    private final Map<String, Bill> billStore = new ConcurrentHashMap<>();

    // In a real app, this would be a database join. Here, we need a reference.
    private final SubscriptionRepository subscriptionRepository;

    public BillRepositoryImpl(SubscriptionRepository subscriptionRepository) {
        this.subscriptionRepository = subscriptionRepository;
    }

    @Override
    public void save(Bill bill) {
        billStore.put(bill.getBillId(), bill);
    }

    @Override
    public Bill findById(String billId) {
        return billStore.get(billId);
    }

    @Override
    public List<Bill> findAll() {
        return new ArrayList<>(billStore.values());
    }

    @Override
    public List<Bill> findByCycle(YearMonth billingCycle) {
        return billStore.values().stream()
                .filter(bill -> bill.getBillingCycle().equals(billingCycle))
                .collect(Collectors.toList());
    }

    @Override
    public List<Bill> findByCustomerId(String customerId) {
        List<String> subscriptionIds = subscriptionRepository.findAll().stream()
                .filter(sub -> sub.getCustomerId().equals(customerId))
                .map(Subscription::getSubscriptionId)
                .collect(Collectors.toList());

        return billStore.values().stream()
                .filter(bill -> subscriptionIds.contains(bill.getSubscriptionId()))
                .collect(Collectors.toList());
    }
}