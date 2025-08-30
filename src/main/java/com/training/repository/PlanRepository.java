package com.training.repository;

import com.training.model.Plan;
import java.util.List;

public interface PlanRepository {
    void save(Plan plan);
    Plan findById(String planId);
    List<Plan> findAll();
}