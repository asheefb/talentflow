package com.asheef.talentflow.modules.auth.dto.response;

import java.time.LocalDateTime;

public record SessionDto(
        String sessionId, Long userId,
        String refreshTokenHash,
        String deviceInfo,
        LocalDateTime createdAt,
        LocalDateTime lastUsedAt
) {
}
