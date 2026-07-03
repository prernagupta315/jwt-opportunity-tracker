package com.prerna.opportunitytracker;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Opportunity Tracker — Spring Boot 3 + Spring Security 6 + JWT demo.
 *
 * <p>Endpoints:
 * <ul>
 *   <li>{@code POST /auth/register}  — create a new user (SALES_REP by default)</li>
 *   <li>{@code POST /auth/login}     — exchange credentials for access + refresh tokens</li>
 *   <li>{@code POST /auth/refresh}   — exchange a refresh token for a new access token</li>
 *   <li>{@code GET  /opportunities}  — list opportunities (any authenticated user)</li>
 *   <li>{@code POST /opportunities}  — create opportunity (SALES_MANAGER only)</li>
 *   <li>{@code DELETE /opportunities/{id}} — delete opportunity (SALES_MANAGER only)</li>
 * </ul>
 */
@SpringBootApplication
public class OpportunityTrackerApplication {

    public static void main(String[] args) {
        SpringApplication.run(OpportunityTrackerApplication.class, args);
    }
}
