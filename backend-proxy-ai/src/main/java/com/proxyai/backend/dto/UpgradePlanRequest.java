package com.proxyai.backend.dto;

import com.proxyai.backend.domain.PlanType;

public record UpgradePlanRequest(
        PlanType targetPlan
) {
}
