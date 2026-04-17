package com.proxyai.backend.service;

import org.springframework.stereotype.Service;

import com.proxyai.backend.dto.GenerationRequest;

@Service
public class TokenEstimatorService {

    public int estimate(GenerationRequest request) {
        if (request.requestedTokens() != null && request.requestedTokens() > 0) {
            return request.requestedTokens();
        }

        int promptLength = request.prompt() == null ? 0 : request.prompt().trim().length();
        return Math.max(30, (int) Math.ceil(promptLength / 4.0) + 25);
    }
}
