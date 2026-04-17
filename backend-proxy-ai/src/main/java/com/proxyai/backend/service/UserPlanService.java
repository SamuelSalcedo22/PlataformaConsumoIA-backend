package com.proxyai.backend.service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

import com.proxyai.backend.domain.PlanType;

@Service
public class UserPlanService {

    private final Map<String, PlanType> userPlans = new ConcurrentHashMap<>();

    public PlanType getPlan(String userId) {
        return userPlans.computeIfAbsent(userId, this::inferDefaultPlan);
    }

    public PlanType upgradeToPro(String userId) {
        PlanType currentPlan = getPlan(userId);

        if (currentPlan == PlanType.FREE) {
            userPlans.put(userId, PlanType.PRO);
            return PlanType.PRO;
        }

        return currentPlan;
    }

    private PlanType inferDefaultPlan(String userId) {
        String normalized = userId == null ? "" : userId.trim().toLowerCase();

        if (normalized.contains("enterprise")) {
            return PlanType.ENTERPRISE;
        }

        if (normalized.contains("pro")) {
            return PlanType.PRO;
        }

        return PlanType.FREE;
    }
}
