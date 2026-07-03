package com.prerna.opportunitytracker.auth;

import com.prerna.opportunitytracker.auth.dto.AuthResponse;
import com.prerna.opportunitytracker.auth.dto.LoginRequest;
import com.prerna.opportunitytracker.auth.dto.RefreshRequest;
import com.prerna.opportunitytracker.auth.dto.RegisterRequest;
import com.prerna.opportunitytracker.exception.InvalidTokenException;
import com.prerna.opportunitytracker.security.CustomUserDetailsService;
import com.prerna.opportunitytracker.security.JwtService;
import com.prerna.opportunitytracker.user.Role;
import com.prerna.opportunitytracker.user.User;
import com.prerna.opportunitytracker.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;

    @Value("${app.security.jwt.access-token-expiration-ms}")
    private long accessTtlMs;

    @Transactional
    public AuthResponse register(RegisterRequest req) {
        if (userRepository.existsByUsername(req.username())) {
            throw new IllegalArgumentException("Username already taken");
        }
        if (userRepository.existsByEmail(req.email())) {
            throw new IllegalArgumentException("Email already registered");
        }

        User saved = userRepository.save(User.builder()
                .username(req.username())
                .email(req.email())
                .password(passwordEncoder.encode(req.password()))
                .role(Role.SALES_REP)      // register defaults to SALES_REP
                .enabled(true)
                .build());

        UserDetails details = userDetailsService.loadUserByUsername(saved.getUsername());
        return AuthResponse.of(
                jwtService.generateAccessToken(details),
                jwtService.generateRefreshToken(details),
                accessTtlMs);
    }

    public AuthResponse login(LoginRequest req) {
        // Throws AuthenticationException on bad credentials — handled by GlobalExceptionHandler.
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(req.username(), req.password()));

        UserDetails details = userDetailsService.loadUserByUsername(req.username());
        return AuthResponse.of(
                jwtService.generateAccessToken(details),
                jwtService.generateRefreshToken(details),
                accessTtlMs);
    }

    public AuthResponse refresh(RefreshRequest req) {
        String token = req.refreshToken();
        if (!jwtService.isRefreshToken(token)) {
            throw new InvalidTokenException("Not a refresh token");
        }
        String username = jwtService.extractUsername(token);
        UserDetails details = userDetailsService.loadUserByUsername(username);

        if (!jwtService.isValid(token, details)) {
            throw new InvalidTokenException("Refresh token invalid or expired");
        }

        // NB: for production, rotate the refresh token here (issue a new one,
        //     revoke the old one via a persisted allow-list).
        return AuthResponse.of(
                jwtService.generateAccessToken(details),
                token,
                accessTtlMs);
    }
}
