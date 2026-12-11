package com.asheef.talentflow.modules.auth.dto;

public record CreatedSessionDto(
        String sessionId,
        String refreshToken
) {
}