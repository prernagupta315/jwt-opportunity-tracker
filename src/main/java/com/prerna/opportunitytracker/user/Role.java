package com.prerna.opportunitytracker.user;

/**
 * Roles used by Spring Security. Stored as an enum in the DB (mapped
 * to VARCHAR by JPA). Names are used verbatim in
 * {@code @PreAuthorize("hasRole('SALES_MANAGER')")}.
 */
public enum Role {
    SALES_MANAGER,
    SALES_REP
}
