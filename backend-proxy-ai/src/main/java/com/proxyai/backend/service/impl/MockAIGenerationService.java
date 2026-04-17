package com.proxyai.backend.service.impl;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.stereotype.Service;

import com.proxyai.backend.domain.PlanType;
import com.proxyai.backend.dto.GenerationRequest;
import com.proxyai.backend.dto.GenerationResponse;
import com.proxyai.backend.service.AIGenerationService;

@Service("mockAIGenerationService")
public class MockAIGenerationService implements AIGenerationService {

    private static final List<String> RESPONSES = List.of(
            "Aquí tienes una propuesta inicial basada en tu prompt, con una estructura clara y lista para seguir refinando.",
            "He generado una respuesta simulada priorizando claridad, utilidad y un tono profesional orientado a producto.",
            "Esta es una versión resumida del contenido solicitado. Puedes extenderla, cambiar el tono o pedir un formato distinto.",
            "Respuesta simulada del servicio de IA: se analizó el prompt y se generó una salida breve con enfoque práctico.",
            "Resultado generado de forma simulada: incluye idea principal, contexto y una recomendación accionable para continuar."
    );

    @Override
    public GenerationResponse generate(String userId, GenerationRequest request) {
        try {
            Thread.sleep(1200);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }

        String generatedText = RESPONSES.get(ThreadLocalRandom.current().nextInt(RESPONSES.size()));
        return new GenerationResponse(
                userId,
                request.prompt(),
                generatedText,
                0,
                -1,
                PlanType.FREE,
                -1,
                OffsetDateTime.now()
        );
    }
}
