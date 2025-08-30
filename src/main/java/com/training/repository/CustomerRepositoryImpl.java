package com.training.repository;

import com.training.model.Customer;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class CustomerRepositoryImpl implements CustomerRepository {
    private final Map<String, Customer> customerStore = new ConcurrentHashMap<>();

    @Override
    public void save(Customer customer) {
        customerStore.put(customer.getCustomerId(), customer);
    }

    @Override
    public Customer findById(String customerId) {
        return customerStore.get(customerId);
    }

    @Override
    public List<Customer> findAll() {
        return new ArrayList<>(customerStore.values());
    }
}