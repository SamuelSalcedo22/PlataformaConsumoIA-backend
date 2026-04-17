package com.proxyai.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

public record GenerationRequest(
        @NotBlank(message = "El prompt es obligatorio")
        String prompt,

        @Positive(message = "requestedTokens debe ser mayor que cero")
        Integer requestedTokens
) {
}
