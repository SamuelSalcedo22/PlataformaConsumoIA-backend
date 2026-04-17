package com.proxyai.backend.service;

import com.proxyai.backend.dto.GenerationRequest;
import com.proxyai.backend.dto.GenerationResponse;

public interface AIGenerationService {
    GenerationResponse generate(String userId, GenerationRequest request);
}
