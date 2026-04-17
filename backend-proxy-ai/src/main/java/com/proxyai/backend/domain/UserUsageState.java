package com.proxyai.backend.domain;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

public class UserUsageState {

    private final Deque<Instant> requestInstants = new ArrayDeque<>();
    private final Map<LocalDate, Long> dailyTokenUsage = new HashMap<>();

    private long monthlyTokensUsed;
    private LocalDateTime monthlyResetDate = YearMonth.now().plusMonths(1).atDay(1).atStartOfDay();

    public Deque<Instant> getRequestInstants() {
        return requestInstants;
    }

    public Map<LocalDate, Long> getDailyTokenUsage() {
        return dailyTokenUsage;
    }

    public long getMonthlyTokensUsed() {
        return monthlyTokensUsed;
    }

    public void addMonthlyTokensUsed(long tokens) {
        this.monthlyTokensUsed += tokens;
    }

    public void resetMonthlyTokensUsed() {
        this.monthlyTokensUsed = 0L;
    }

    public LocalDateTime getMonthlyResetDate() {
        return monthlyResetDate;
    }

    public void setMonthlyResetDate(LocalDateTime monthlyResetDate) {
        this.monthlyResetDate = monthlyResetDate;
    }
}
