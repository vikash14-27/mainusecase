package com.training.repository;

import com.training.model.Subscription;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class SubscriptionRepositoryImpl implements SubscriptionRepository {
    private final Map<String, Subscription> subscriptionStore = new ConcurrentHashMap<>();

    @Override
    public void save(Subscription subscription) {
        subscriptionStore.put(subscription.getSubscriptionId(), subscription);
    }

    @Override
    public Subscription findById(String subscriptionId) {
        return subscriptionStore.get(subscriptionId);
    }

    @Override
    public List<Subscription> findAll() {
        return new ArrayList<>(subscriptionStore.values());
    }
}