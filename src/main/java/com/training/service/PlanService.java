package com.training.service;

import com.training.model.Plan;

import java.util.List;

public interface PlanService {
    void createPlan(Plan plan);
    Plan findPlanById(String planId);
    List<Plan> findAllPlans();
}