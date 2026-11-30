package com.asheef.talentflow.common.api;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.Instant;

/**
 * The one response shape every endpoint returns, so the frontend handles success and
 * failure uniformly. A generic record: T is the type of the payload.
 */
@JsonInclude(JsonInclude.Include.ALWAYS)
public record ApiResponse<T>(boolean success, T data, ApiError error, Instant timestamp) {

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<>(Boolean.TRUE, data, null, Instant.now());
    }

    public static <T> ApiResponse<T> failure(ApiError error) {
        return new ApiResponse<>(Boolean.FALSE, null, error, Instant.now());
    }
}
