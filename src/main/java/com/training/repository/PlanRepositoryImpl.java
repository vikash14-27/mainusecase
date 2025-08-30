package com.training.repository;

import com.training.model.Plan;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class PlanRepositoryImpl implements PlanRepository {
    private final Map<String, Plan> planStore = new ConcurrentHashMap<>();

    @Override
    public void save(Plan plan) {
        planStore.put(plan.getPlanId(), plan);
    }

    @Override
    public Plan findById(String planId) {
        return planStore.get(planId);
    }

    @Override
    public List<Plan> findAll() {
        return new ArrayList<>(planStore.values());
    }
}