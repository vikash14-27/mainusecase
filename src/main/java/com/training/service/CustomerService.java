package com.training.service;

import com.training.model.Customer;
import com.training.model.Subscription;
import java.util.List;

public interface CustomerService {
    /**
     * Creates and saves a new customer.
     */
    Customer addCustomer(String name, String email, String referredById);

    /**
     * Finds a customer by their ID.
     * @throws com.training.exception.ResourceNotFoundException if customer is not found.
     */
    Customer findCustomerById(String customerId);

    /**
     * Subscribes an existing customer to a new plan.
     */
    Subscription subscribeCustomerToPlan(String customerId, String planId, String mobileNumber, String familyId);

    /**
     * Changes the plan for an existing subscription.
     * @throws com.training.exception.InvalidOperationException if plan change is not allowed.
     */
    void changePlan(String subscriptionId, String newPlanId);

    /**
     * Finds all customers who are at risk of having services blocked.
     */
    List<Customer> findCreditRiskCustomers();
}