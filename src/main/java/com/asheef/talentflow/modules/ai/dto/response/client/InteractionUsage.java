package com.asheef.talentflow.modules.ai.dto.response.client;

import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.annotation.JsonNaming;

import java.util.List;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record InteractionUsage(
        Integer totalTokens,
        Integer totalInputTokens,
        List<InputTokensByModality> inputTokensByModality,
        Integer totalCachedTokens,
        Integer totalOutputTokens,
        Integer totalToolUseTokens,
        Integer totalThoughtTokens,
        Integer initialInputTokens
) {
}