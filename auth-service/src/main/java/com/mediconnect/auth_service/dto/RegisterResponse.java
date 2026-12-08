package com.mediconnect.auth_service.dto;

public record RegisterResponse(
        UserResponse user,
        String accessToken
) {}