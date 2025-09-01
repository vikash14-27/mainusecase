package com.training.service;

import com.training.exceptions.*;

import com.training.model.Bill;
import com.training.model.Customer;
import com.training.model.Subscription;
import com.training.repository.*;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.stream.Collectors;

public class CustomerServiceImpl implements CustomerService {

    private final CustomerRepository customerRepository;
    private final SubscriptionRepository subscriptionRepository;
    private final PlanRepository planRepository;
    private final BillRepository billRepository;

    private static long nextCustomerId = 1;
    private static long nextSubscriptionId = 1;

    public CustomerServiceImpl(CustomerRepository customerRepository, SubscriptionRepository subscriptionRepository, PlanRepository planRepository, BillRepository billRepository) {
        this.customerRepository = customerRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.planRepository = planRepository;
        this.billRepository = billRepository;
    }

    @Override
    public Customer addCustomer(String name, String email, String referredById) {
        Customer newCustomer = new Customer(name, email, referredById);
        newCustomer.setCustomerId(String.valueOf(nextCustomerId++)); // Assign sequential ID
        customerRepository.save(newCustomer);
        return newCustomer;
    }

    @Override
    public Customer findCustomerById(String customerId) {
        Customer customer = customerRepository.findById(customerId);
        if (customer == null) {
            throw new ResourceNotFoundException("Customer with ID '" + customerId + "' not found.");
        }
        return customer;
    }

    @Override
    public List<Customer> findAllCustomers() {
        return customerRepository.findAll();
    }

    @Override
    public List<Customer> findCreditRiskCustomers() {
        List<String> riskySubscriptionIds = billRepository.findAll().stream()
                .filter(bill -> !bill.isPaid() && ChronoUnit.DAYS.between(bill.getDueDate(), LocalDate.now()) > 60)
                .map(Bill::getSubscriptionId)
                .distinct()
                .collect(Collectors.toList());

        return riskySubscriptionIds.stream()
                .map(subscriptionRepository::findById)
                .map(sub -> customerRepository.findById(sub.getCustomerId()))
                .distinct()
                .collect(Collectors.toList());
    }

    @Override
    public Subscription subscribeCustomerToPlan(String customerId, String planId, String mobileNumber, String familyId) {
        if (customerRepository.findById(customerId) == null) {
            throw new ResourceNotFoundException("Cannot create subscription. Customer with ID '" + customerId + "' not found.");
        }
        if (planRepository.findById(planId) == null) {
            throw new ResourceNotFoundException("Cannot create subscription. Plan with ID '" + planId + "' not found.");
        }
        Subscription subscription = new Subscription(customerId, planId, mobileNumber, familyId);
        subscription.setSubscriptionId(String.valueOf(nextSubscriptionId++)); // Assign sequential ID
        subscriptionRepository.save(subscription);
        return subscription;
    }

    @Override
    public void changePlan(String subscriptionId, String newPlanId) {
        Subscription subscription = findSubscriptionById(subscriptionId); // Reuse finder method
        if (planRepository.findById(newPlanId) == null) {
            throw new ResourceNotFoundException("Cannot change plan. New plan with ID '" + newPlanId + "' not found.");
        }
        if (subscription.isMnpPending()) {
            throw new InvalidOperationException("Cannot change plan. Mobile Number Portability (MNP) is pending for this subscription.");
        }
        subscription.setPlanId(newPlanId);
        subscriptionRepository.save(subscription);
    }

    @Override
    public void updateSubscription(Subscription subscription) {
        subscriptionRepository.save(subscription);
    }

    @Override
    public Subscription findSubscriptionById(String subscriptionId) {
        Subscription sub = subscriptionRepository.findById(subscriptionId);
        if (sub == null) {
            throw new ResourceNotFoundException("Subscription with ID '" + subscriptionId + "' not found.");
        }
        return sub;
    }

    @Override
    public List<Subscription> findAllSubscriptions() {
        return subscriptionRepository.findAll();
    }
}