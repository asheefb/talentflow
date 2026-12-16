package com.asheef.talentflow.modules.auth.dto;

public record LoginUserResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        Long expiresIn
) {
}