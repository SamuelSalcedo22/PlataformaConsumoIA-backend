package com.proxyai.backend.dto;

import com.proxyai.backend.domain.PlanType;

public record UpgradePlanResponse(
        String userId,
        PlanType previousPlan,
        PlanType currentPlan,
        String message
) {
}
