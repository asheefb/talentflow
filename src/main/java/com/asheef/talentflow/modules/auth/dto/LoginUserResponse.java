package com.asheef.talentflow.modules.auth.dto;

public record LoginUserResponse(String accessToken, String tokenType, Long expiresIn) {
}
