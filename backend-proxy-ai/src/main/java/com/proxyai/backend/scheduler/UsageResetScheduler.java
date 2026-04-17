package com.proxyai.backend.scheduler;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.proxyai.backend.service.UsageStateService;

@Component
public class UsageResetScheduler {

    private final UsageStateService usageStateService;

    public UsageResetScheduler(UsageStateService usageStateService) {
        this.usageStateService = usageStateService;
    }

    @Scheduled(fixedRate = 60_000)
    public void cleanupRateLimitsEveryMinute() {
        usageStateService.cleanupExpiredRateWindows();
    }

    @Scheduled(cron = "0 0 0 1 * *")
    public void resetMonthlyQuotaOnFirstDay() {
        usageStateService.resetMonthlyQuotas();
    }
}
