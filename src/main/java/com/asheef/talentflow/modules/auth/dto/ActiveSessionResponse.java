package com.asheef.talentflow.modules.auth.dto;

import java.time.LocalDateTime;

public record ActiveSessionResponse(
        String sessionId,
        String deviceInfo,
        LocalDateTime createdAt,
        LocalDateTime lastUsedAt
) {
}