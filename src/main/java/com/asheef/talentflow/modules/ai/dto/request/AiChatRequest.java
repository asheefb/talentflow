package com.asheef.talentflow.modules.ai.dto.request;

import jakarta.validation.constraints.NotBlank;

public record AiChatRequest(
        @NotBlank String message
) {
}
