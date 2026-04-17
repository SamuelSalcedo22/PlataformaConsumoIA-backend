package com.proxyai.backend.controller;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.proxyai.backend.dto.GenerationRequest;
import com.proxyai.backend.dto.GenerationResponse;
import com.proxyai.backend.dto.QuotaHistoryResponse;
import com.proxyai.backend.dto.QuotaStatusResponse;
import com.proxyai.backend.dto.UpgradePlanRequest;
import com.proxyai.backend.dto.UpgradePlanResponse;
import com.proxyai.backend.domain.PlanType;
import com.proxyai.backend.service.AIGenerationService;
import com.proxyai.backend.service.UsageStateService;
import com.proxyai.backend.service.UserPlanService;

@RestController
@RequestMapping("/api")
public class AIController {

    private final AIGenerationService generationService;
    private final UsageStateService usageStateService;
    private final UserPlanService userPlanService;

    public AIController(
            @Qualifier("rateLimitProxyService") AIGenerationService generationService,
            UsageStateService usageStateService,
            UserPlanService userPlanService
    ) {
        this.generationService = generationService;
        this.usageStateService = usageStateService;
        this.userPlanService = userPlanService;
    }

    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Proxy AI backend is running");
    }

    @PostMapping("/ai/generate")
    public ResponseEntity<GenerationResponse> generate(
            @RequestHeader(name = "X-User-Id", defaultValue = "demo-free") String userId,
            @Valid @RequestBody GenerationRequest request
    ) {
        return ResponseEntity.ok(generationService.generate(userId, request));
    }

    @GetMapping("/quota/status")
    public ResponseEntity<QuotaStatusResponse> status(
            @RequestHeader(name = "X-User-Id", defaultValue = "demo-free") String userId
    ) {
        PlanType plan = userPlanService.getPlan(userId);
        return ResponseEntity.ok(usageStateService.buildQuotaStatus(userId, plan));
    }

    @GetMapping("/quota/history")
    public ResponseEntity<QuotaHistoryResponse> history(
            @RequestHeader(name = "X-User-Id", defaultValue = "demo-free") String userId
    ) {
        return ResponseEntity.ok(usageStateService.buildHistory(userId));
    }

    @PostMapping("/quota/upgrade")
    public ResponseEntity<UpgradePlanResponse> upgradePlan(
            @RequestHeader(name = "X-User-Id", defaultValue = "demo-free") String userId,
            @RequestBody(required = false) UpgradePlanRequest request
    ) {
        PlanType previousPlan = userPlanService.getPlan(userId);
        PlanType currentPlan = userPlanService.upgradeToPro(userId);

        String message = previousPlan == PlanType.FREE
                ? "Pago simulado exitoso. Tu cuenta fue actualizada a PRO."
                : "Tu cuenta ya tiene un plan superior o igual a PRO.";

        return ResponseEntity.ok(new UpgradePlanResponse(userId, previousPlan, currentPlan, message));
    }
}
