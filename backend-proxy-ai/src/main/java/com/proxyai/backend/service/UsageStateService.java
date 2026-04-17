package com.proxyai.backend.service;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

import com.proxyai.backend.domain.PlanType;
import com.proxyai.backend.domain.UserUsageState;
import com.proxyai.backend.dto.DailyUsageItem;
import com.proxyai.backend.dto.QuotaHistoryResponse;
import com.proxyai.backend.dto.QuotaStatusResponse;

@Service
public class UsageStateService {

    private final Map<String, UserUsageState> usageByUser = new ConcurrentHashMap<>();

    public UserUsageState getState(String userId) {
        return usageByUser.computeIfAbsent(userId, ignored -> new UserUsageState());
    }

    public synchronized void registerRequest(String userId) {
        getState(userId).getRequestInstants().addLast(Instant.now());
    }

    public synchronized void registerTokenConsumption(String userId, long tokensUsed) {
        UserUsageState state = getState(userId);
        state.addMonthlyTokensUsed(tokensUsed);

        LocalDate today = LocalDate.now();
        state.getDailyTokenUsage().merge(today, tokensUsed, Long::sum);
    }

    public synchronized int getRequestsUsedThisMinute(String userId) {
        UserUsageState state = getState(userId);
        cleanupExpiredRequests(state);
        return state.getRequestInstants().size();
    }

    public synchronized int getRetryAfterSeconds(String userId) {
        UserUsageState state = getState(userId);
        cleanupExpiredRequests(state);

        Instant oldest = state.getRequestInstants().peekFirst();
        if (oldest == null) {
            return 0;
        }

        long elapsed = Duration.between(oldest, Instant.now()).getSeconds();
        long remaining = Math.max(0, 60 - elapsed);
        return (int) remaining;
    }

    public synchronized long getMonthlyTokensUsed(String userId) {
        return getState(userId).getMonthlyTokensUsed();
    }

    public synchronized LocalDateTime getMonthlyResetDate(String userId) {
        return getState(userId).getMonthlyResetDate();
    }

    public synchronized void cleanupExpiredRateWindows() {
        usageByUser.values().forEach(this::cleanupExpiredRequests);
    }

    public synchronized void resetMonthlyQuotas() {
        LocalDateTime nextResetDate = YearMonth.now().plusMonths(1).atDay(1).atStartOfDay();

        usageByUser.values().forEach(state -> {
            state.resetMonthlyTokensUsed();
            state.setMonthlyResetDate(nextResetDate);
        });
    }

    public synchronized QuotaStatusResponse buildQuotaStatus(String userId, PlanType plan) {
        UserUsageState state = getState(userId);
        cleanupExpiredRequests(state);

        long tokensUsed = state.getMonthlyTokensUsed();
        long monthlyLimit = plan.isUnlimitedQuota() ? -1L : plan.getMonthlyTokenLimit();
        long tokensRemaining = plan.isUnlimitedQuota() ? -1L : Math.max(0L, monthlyLimit - tokensUsed);

        int requestsUsed = state.getRequestInstants().size();
        int rateLimitPerMinute = plan.isUnlimitedRateLimit() ? -1 : plan.getRequestsPerMinute();
        int requestsRemaining = plan.isUnlimitedRateLimit() ? -1 : Math.max(0, rateLimitPerMinute - requestsUsed);
        int resetInSeconds = requestsUsed == 0 ? 0 : getRetryAfterSeconds(userId);

        return new QuotaStatusResponse(
                userId,
                plan,
                tokensUsed,
                tokensRemaining,
                monthlyLimit,
                state.getMonthlyResetDate().toString(),
                requestsUsed,
                requestsRemaining,
                rateLimitPerMinute,
                resetInSeconds
        );
    }

    public synchronized QuotaHistoryResponse buildHistory(String userId) {
        UserUsageState state = getState(userId);
        List<DailyUsageItem> history = new ArrayList<>();

        for (int i = 6; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            long tokens = state.getDailyTokenUsage().getOrDefault(date, 0L);
            history.add(new DailyUsageItem(date.toString(), tokens));
        }

        return new QuotaHistoryResponse(userId, history);
    }

    private void cleanupExpiredRequests(UserUsageState state) {
        Instant threshold = Instant.now().minusSeconds(60);

        while (!state.getRequestInstants().isEmpty() && !state.getRequestInstants().peekFirst().isAfter(threshold)) {
            state.getRequestInstants().removeFirst();
        }
    }
}
