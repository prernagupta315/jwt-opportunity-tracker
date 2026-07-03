package com.prerna.opportunitytracker.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class JwtServiceTest {

    // 44-char base64 = 32 raw bytes = OK for HS256
    private static final String SECRET =
            "dGVzdC1zZWNyZXQtMzItYnl0ZXMtbWluaW11bS0xMjM0NTY3ODkw";
    private static final long ACCESS_TTL_MS  = 15 * 60 * 1000L;
    private static final long REFRESH_TTL_MS = 7 * 24 * 60 * 60 * 1000L;
    private static final String ISSUER       = "opportunity-tracker-test";

    private final JwtService jwt =
            new JwtService(SECRET, ACCESS_TTL_MS, REFRESH_TTL_MS, ISSUER);

    private UserDetails user() {
        return User.withUsername("manager")
                .password("x")
                .authorities(List.of(new SimpleGrantedAuthority("ROLE_SALES_MANAGER")))
                .build();
    }

    @Test
    void access_token_round_trip() {
        String token = jwt.generateAccessToken(user());
        assertEquals("manager", jwt.extractUsername(token));
        assertTrue(jwt.isAccessToken(token));
        assertFalse(jwt.isRefreshToken(token));
        assertTrue(jwt.isValid(token, user()));
    }

    @Test
    void refresh_token_round_trip() {
        String token = jwt.generateRefreshToken(user());
        assertTrue(jwt.isRefreshToken(token));
        assertFalse(jwt.isAccessToken(token));
    }

    @Test
    void tampered_token_is_rejected() {
        String token = jwt.generateAccessToken(user());
        String tampered = token.substring(0, token.length() - 2) + "AA";
        assertFalse(jwt.isValid(tampered, user()));
    }

    @Test
    void expired_token_with_zero_ttl_is_invalid() {
        JwtService shortLived = new JwtService(SECRET, 1, 1, ISSUER);
        String token = shortLived.generateAccessToken(user());
        try { Thread.sleep(20); } catch (InterruptedException ignored) {}
        assertFalse(shortLived.isValid(token, user()));
    }
}
