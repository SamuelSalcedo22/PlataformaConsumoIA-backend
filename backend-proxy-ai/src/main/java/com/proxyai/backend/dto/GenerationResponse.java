package com.proxyai.backend.dto;

import java.time.OffsetDateTime;

import com.proxyai.backend.domain.PlanType;

public record GenerationResponse(
        String userId,
        String prompt,
        String generatedText,
        int tokensConsumed,
        long tokensRemaining,
        PlanType currentPlan,
        int requestsRemainingThisMinute,
        OffsetDateTime generatedAt
) {
}
