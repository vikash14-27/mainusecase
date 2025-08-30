package com.training.service;

import com.training.exceptions.InvalidOperationException;
import com.training.exceptions.ResourceNotFoundException;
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

    public CustomerServiceImpl(CustomerRepository customerRepository, SubscriptionRepository subscriptionRepository, PlanRepository planRepository, BillRepository billRepository) {
        this.customerRepository = customerRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.planRepository = planRepository;
        this.billRepository = billRepository;
    }

    @Override
    public Customer addCustomer(String name, String email, String referredById) {
        Customer newCustomer = new Customer(name, email, referredById);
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
    public Subscription subscribeCustomerToPlan(String customerId, String planId, String mobileNumber, String familyId) {
        if (customerRepository.findById(customerId) == null) {
            throw new ResourceNotFoundException("Cannot create subscription. Customer with ID '" + customerId + "' not found.");
        }
        if (planRepository.findById(planId) == null) {
            throw new ResourceNotFoundException("Cannot create subscription. Plan with ID '" + planId + "' not found.");
        }
        Subscription subscription = new Subscription(customerId, planId, mobileNumber, familyId);
        subscriptionRepository.save(subscription);
        return subscription;
    }

    @Override
    public void changePlan(String subscriptionId, String newPlanId) {
        Subscription subscription = subscriptionRepository.findById(subscriptionId);
        if (subscription == null) {
            throw new ResourceNotFoundException("Subscription with ID '" + subscriptionId + "' not found.");
        }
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
    public List<Customer> findCreditRiskCustomers() {
        // Find all unpaid bills
        List<Bill> unpaidBills = billRepository.findAll().stream()
                .filter(bill -> !bill.isPaid())
                .collect(Collectors.toList());

        // Find subscriptions with bills unpaid for more than 60 days
        List<String> riskySubscriptionIds = unpaidBills.stream()
                .filter(bill -> ChronoUnit.DAYS.between(bill.getDueDate(), LocalDate.now()) > 60)
                .map(Bill::getSubscriptionId)
                .distinct()
                .collect(Collectors.toList());

        // Find the customers associated with those subscriptions
        return riskySubscriptionIds.stream()
                .map(subscriptionRepository::findById)
                .map(sub -> customerRepository.findById(sub.getCustomerId()))
                .distinct()
                .collect(Collectors.toList());
    }
}