package com.asheef.talentflow.modules.ai.dto.response.client;

import java.util.List;

import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.annotation.JsonNaming;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record InteractionStep(
        String signature,
        String type,
        List<InteractionContent> content
) {
}