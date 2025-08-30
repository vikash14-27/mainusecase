package com.training.repository;

import com.training.model.Customer;
import java.util.List;

public interface CustomerRepository {
    void save(Customer customer);
    Customer findById(String customerId);
    List<Customer> findAll();
}