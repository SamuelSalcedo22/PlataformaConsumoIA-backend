package com.proxyai.backend.service.proxy;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import com.proxyai.backend.domain.PlanType;
import com.proxyai.backend.dto.GenerationRequest;
import com.proxyai.backend.dto.GenerationResponse;
import com.proxyai.backend.exception.PaymentRequiredException;
import com.proxyai.backend.service.AIGenerationService;
import com.proxyai.backend.service.TokenEstimatorService;
import com.proxyai.backend.service.UsageStateService;
import com.proxyai.backend.service.UserPlanService;

@Service("quotaProxyService")
public class QuotaProxyService implements AIGenerationService {

    private final AIGenerationService delegate;
    private final UserPlanService userPlanService;
    private final UsageStateService usageStateService;
    private final TokenEstimatorService tokenEstimatorService;

    public QuotaProxyService(
            @Qualifier("mockAIGenerationService") AIGenerationService delegate,
            UserPlanService userPlanService,
            UsageStateService usageStateService,
            TokenEstimatorService tokenEstimatorService
    ) {
        this.delegate = delegate;
        this.userPlanService = userPlanService;
        this.usageStateService = usageStateService;
        this.tokenEstimatorService = tokenEstimatorService;
    }

    @Override
    public GenerationResponse generate(String userId, GenerationRequest request) {
        PlanType plan = userPlanService.getPlan(userId);
        int estimatedTokens = tokenEstimatorService.estimate(request);

        if (!plan.isUnlimitedQuota()) {
            long usedTokens = usageStateService.getMonthlyTokensUsed(userId);
            long projectedTotal = usedTokens + estimatedTokens;

            if (projectedTotal > plan.getMonthlyTokenLimit()) {
                throw new PaymentRequiredException("Has agotado tu cuota mensual. Debes actualizar tu plan.");
            }
        }

        GenerationResponse realResponse = delegate.generate(userId, request);
        usageStateService.registerTokenConsumption(userId, estimatedTokens);

        PlanType currentPlan = userPlanService.getPlan(userId);
        var status = usageStateService.buildQuotaStatus(userId, currentPlan);

        return new GenerationResponse(
                userId,
                request.prompt(),
                realResponse.generatedText(),
                estimatedTokens,
                status.tokensRemaining(),
                currentPlan,
                status.requestsRemainingThisMinute(),
                realResponse.generatedAt()
        );
    }
}
