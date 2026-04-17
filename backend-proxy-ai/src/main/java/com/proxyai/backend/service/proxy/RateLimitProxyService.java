package com.proxyai.backend.service.proxy;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.proxyai.backend.domain.PlanType;
import com.proxyai.backend.dto.GenerationRequest;
import com.proxyai.backend.dto.GenerationResponse;
import com.proxyai.backend.exception.RateLimitExceededException;
import com.proxyai.backend.service.AIGenerationService;
import com.proxyai.backend.service.UsageStateService;
import com.proxyai.backend.service.UserPlanService;

@Service("rateLimitProxyService")
public class RateLimitProxyService implements AIGenerationService {

    private final AIGenerationService delegate;
    private final UserPlanService userPlanService;
    private final UsageStateService usageStateService;

    public RateLimitProxyService(
            @Qualifier("quotaProxyService") AIGenerationService delegate,
            UserPlanService userPlanService,
            UsageStateService usageStateService
    ) {
        this.delegate = delegate;
        this.userPlanService = userPlanService;
        this.usageStateService = usageStateService;
    }

    @Override
    public GenerationResponse generate(String userId, GenerationRequest request) {
        PlanType plan = userPlanService.getPlan(userId);

        if (!plan.isUnlimitedRateLimit()) {
            int used = usageStateService.getRequestsUsedThisMinute(userId);
            if (used >= plan.getRequestsPerMinute()) {
                int retryAfterSeconds = usageStateService.getRetryAfterSeconds(userId);
                throw new RateLimitExceededException(
                        "Has alcanzado el límite de requests por minuto para tu plan actual.",
                        retryAfterSeconds
                );
            }
        }

        usageStateService.registerRequest(userId);
        return delegate.generate(userId, request);
    }
}
