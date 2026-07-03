package com.prerna.opportunitytracker.auth.dto;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        long   expiresInSeconds
) {
    public static AuthResponse of(String access, String refresh, long ttlMs) {
        return new AuthResponse(access, refresh, "Bearer", ttlMs / 1000);
    }
}
