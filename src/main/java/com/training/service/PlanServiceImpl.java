package com.training.service;

import com.training.exceptions.*;
import com.training.model.Plan;
import com.training.repository.PlanRepository;

import java.util.List;

public class PlanServiceImpl implements PlanService {
    private final PlanRepository planRepository;
    private static long nextPlanId = 1;

    public PlanServiceImpl(PlanRepository planRepository) {
        this.planRepository = planRepository;
    }

    @Override
    public void createPlan(Plan plan) {
        plan.setPlanId(String.valueOf(nextPlanId++)); // Assign sequential ID
        planRepository.save(plan);
    }

    @Override
    public Plan findPlanById(String planId) {
        Plan plan = planRepository.findById(planId);
        if (plan == null) {
            throw new ResourceNotFoundException("Plan with ID '" + planId + "' not found.");
        }
        return plan;
    }

    @Override
    public List<Plan> findAllPlans() {
        return planRepository.findAll();
    }
}