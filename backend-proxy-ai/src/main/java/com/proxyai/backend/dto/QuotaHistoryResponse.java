package com.proxyai.backend.dto;

import java.util.List;

public record QuotaHistoryResponse(
        String userId,
        List<DailyUsageItem> history
) {
}
