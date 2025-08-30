package com.training.repository;

import com.training.model.Bill;
import java.time.YearMonth;
import java.util.List;

public interface BillRepository {
    void save(Bill bill);
    Bill findById(String billId);
    List<Bill> findAll();
    List<Bill> findByCycle(YearMonth billingCycle);
    List<Bill> findByCustomerId(String customerId);
}