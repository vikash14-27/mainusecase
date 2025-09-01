package com.training.service;

import com.training.model.Customer;
import com.training.model.Subscription;

import java.util.List;

public interface CustomerService {

    Customer addCustomer(String name, String email, String referredById);

    Customer findCustomerById(String customerId);

    List<Customer> findAllCustomers();

    List<Customer> findCreditRiskCustomers();

    Subscription subscribeCustomerToPlan(String customerId, String planId, String mobileNumber, String familyId);

    void changePlan(String subscriptionId, String newPlanId);

    void updateSubscription(Subscription subscription);

    Subscription findSubscriptionById(String subscriptionId);

    List<Subscription> findAllSubscriptions();
}