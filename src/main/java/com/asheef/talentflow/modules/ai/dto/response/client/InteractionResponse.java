package com.asheef.talentflow.modules.ai.dto.response.client;

import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.annotation.JsonNaming;

import java.time.Instant;
import java.util.List;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record InteractionResponse(
        String id,
        String status,
        InteractionUsage usage,
        List<InteractionStep> steps,
        Instant created,
        Instant updated,
        String serviceTier,
        String object,
        String model
) {
}