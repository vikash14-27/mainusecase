package com.training.model;

import java.util.UUID;

public class Customer {
    private  String customerId;
    private String name;
    private String email;
    private String referredById; // ID of the customer who referred this one
    private boolean isCreditBlocked;

    public Customer(String name, String email, String referredById) {

        this.name = name;
        this.email = email;
        this.referredById = referredById;
        this.isCreditBlocked = false; // New customers are not blocked
    }

    // --- Getters and Setters ---
    public String getCustomerId() {
        return customerId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getReferredById() {
        return referredById;
    }

    public void setReferredById(String referredById) {
        this.referredById = referredById;
    }

    public boolean isCreditBlocked() {
        return isCreditBlocked;
    }

    public void setCreditBlocked(boolean creditBlocked) {
        isCreditBlocked = creditBlocked;
    }
    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }
}