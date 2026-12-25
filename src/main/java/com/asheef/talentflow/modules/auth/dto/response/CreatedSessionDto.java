package com.asheef.talentflow.modules.auth.dto.response;

public record CreatedSessionDto(
        String sessionId,
        String refreshToken
) {
}