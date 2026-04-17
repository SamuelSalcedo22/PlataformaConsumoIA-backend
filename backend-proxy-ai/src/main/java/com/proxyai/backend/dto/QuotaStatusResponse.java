package com.proxyai.backend.dto;

import com.proxyai.backend.domain.PlanType;

public record QuotaStatusResponse(
        String userId,
        PlanType currentPlan,
        long tokensUsed,
        long tokensRemaining,
        long monthlyTokenLimit,
        String resetDate,
        int requestsUsedThisMinute,
        int requestsRemainingThisMinute,
        int rateLimitPerMinute,
        int rateLimitResetInSeconds
) {
}
