package com.proxyai.backend.dto;

public record DailyUsageItem(
        String date,
        long tokensUsed
) {
}
