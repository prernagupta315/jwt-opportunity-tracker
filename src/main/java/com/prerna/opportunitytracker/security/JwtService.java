package com.prerna.opportunitytracker.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.Map;
import java.util.function.Function;

/**
 * Generates and validates JWTs. Uses HS256 (HMAC-SHA-256) with a shared
 * secret loaded from configuration. Access tokens are short-lived
 * (default 15 min); refresh tokens are long-lived (default 7 days) and
 * carry the {@code type=refresh} claim so they can be distinguished
 * server-side.
 *
 * <p>For a production system you would typically also:
 * <ul>
 *   <li>Persist refresh tokens (hash) so you can revoke them.</li>
 *   <li>Rotate refresh tokens on every use.</li>
 *   <li>Move the secret to a vault (AWS Secrets Manager, Azure Key Vault).</li>
 *   <li>Switch to RS256 with a real key pair when you need multi-service verify.</li>
 * </ul>
 */
@Service
public class JwtService {

    private static final String CLAIM_TYPE  = "type";
    private static final String TYPE_ACCESS  = "access";
    private static final String TYPE_REFRESH = "refresh";
    private static final String CLAIM_ROLE  = "role";

    private final SecretKey signingKey;
    private final long accessTtlMs;
    private final long refreshTtlMs;
    private final String issuer;

    public JwtService(
            @Value("${app.security.jwt.secret}") String base64Secret,
            @Value("${app.security.jwt.access-token-expiration-ms}") long accessTtlMs,
            @Value("${app.security.jwt.refresh-token-expiration-ms}") long refreshTtlMs,
            @Value("${app.security.jwt.issuer}") String issuer) {
        this.signingKey   = Keys.hmacShaKeyFor(Decoders.BASE64.decode(base64Secret));
        this.accessTtlMs  = accessTtlMs;
        this.refreshTtlMs = refreshTtlMs;
        this.issuer       = issuer;
    }

    // ---------------------------- generation ----------------------------

    public String generateAccessToken(UserDetails user) {
        String role = user.getAuthorities().stream().findFirst()
                .map(Object::toString).orElse("");
        return buildToken(user.getUsername(), Map.of(
                CLAIM_TYPE, TYPE_ACCESS,
                CLAIM_ROLE, role
        ), accessTtlMs);
    }

    public String generateRefreshToken(UserDetails user) {
        return buildToken(user.getUsername(), Map.of(
                CLAIM_TYPE, TYPE_REFRESH
        ), refreshTtlMs);
    }

    private String buildToken(String subject, Map<String, Object> claims, long ttlMs) {
        Date now    = new Date();
        Date expiry = new Date(now.getTime() + ttlMs);
        return Jwts.builder()
                .claims(claims)
                .subject(subject)
                .issuer(issuer)
                .issuedAt(now)
                .expiration(expiry)
                .signWith(signingKey, Jwts.SIG.HS256)
                .compact();
    }

    // ---------------------------- inspection ----------------------------

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public boolean isAccessToken(String token) {
        return TYPE_ACCESS.equals(extractClaim(token, c -> (String) c.get(CLAIM_TYPE)));
    }

    public boolean isRefreshToken(String token) {
        return TYPE_REFRESH.equals(extractClaim(token, c -> (String) c.get(CLAIM_TYPE)));
    }

    public boolean isValid(String token, UserDetails user) {
        try {
            String username = extractUsername(token);
            return username != null
                    && username.equals(user.getUsername())
                    && !isExpired(token);
        } catch (JwtException ex) {
            return false;
        }
    }

    private boolean isExpired(String token) {
        return extractClaim(token, Claims::getExpiration).before(new Date());
    }

    private <T> T extractClaim(String token, Function<Claims, T> resolver) {
        Claims claims = Jwts.parser()
                .verifyWith(signingKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
        return resolver.apply(claims);
    }
}
