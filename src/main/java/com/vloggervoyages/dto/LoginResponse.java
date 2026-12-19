package com.vloggervoyages.dto;

public record LoginResponse(
        String accessToken,
        String tokenType,
        long expiresInSeconds,
        StaffProfile user
) {}
