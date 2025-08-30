package com.training.repository;

import com.training.model.Subscription;
import java.util.List;

public interface SubscriptionRepository {
    void save(Subscription subscription);
    Subscription findById(String subscriptionId);
    List<Subscription> findAll();
}