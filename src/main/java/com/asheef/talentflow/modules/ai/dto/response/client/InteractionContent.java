package com.asheef.talentflow.modules.ai.dto.response.client;


import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.annotation.JsonNaming;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record InteractionContent(
        String text,
        String type
) {
}