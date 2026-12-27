package com.asheef.talentflow.modules.ai.dto.response;

import com.asheef.talentflow.modules.ai.enums.AiMessageRole;

public record AiChatResponse(
        AiMessageRole role,
        String text
) {
}