package com.proxyai.backend.domain;

public enum PlanType {
    FREE(10, 50_000L),
    PRO(60, 500_000L),
    ENTERPRISE(-1, -1L);

    private final int requestsPerMinute;
    private final long monthlyTokenLimit;

    PlanType(int requestsPerMinute, long monthlyTokenLimit) {
        this.requestsPerMinute = requestsPerMinute;
        this.monthlyTokenLimit = monthlyTokenLimit;
    }

    public int getRequestsPerMinute() {
        return requestsPerMinute;
    }

    public long getMonthlyTokenLimit() {
        return monthlyTokenLimit;
    }

    public boolean isUnlimitedRateLimit() {
        return requestsPerMinute < 0;
    }

    public boolean isUnlimitedQuota() {
        return monthlyTokenLimit < 0;
    }
}
