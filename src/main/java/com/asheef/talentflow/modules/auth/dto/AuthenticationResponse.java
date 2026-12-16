package com.asheef.talentflow.modules.auth.dto;

public record AuthenticationResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        Long expiresIn
) {
}