package com.asheef.talentflow.modules.ai.dto.response.client;

import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.annotation.JsonNaming;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record InputTokensByModality(
        String modality,
        Integer tokens
) {
}