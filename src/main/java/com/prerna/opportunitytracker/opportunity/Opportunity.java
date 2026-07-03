package com.prerna.opportunitytracker.opportunity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Sales opportunity — the single business entity in the demo. Modelled
 * loosely after the "Opportunity Management" module in the Aspire CRM
 * project referenced in the resume, without reproducing any real
 * customer data or fields.
 */
@Entity
@Table(name = "opportunities")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Opportunity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(nullable = false, length = 120)
    private String name;

    @NotBlank
    @Column(name = "account_name", nullable = false, length = 120)
    private String accountName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private OpportunityStage stage;

    @Column(precision = 14, scale = 2)
    private BigDecimal amount;

    /** Denormalized username to keep the demo simple (no join table). */
    @Column(name = "owner_username", length = 60)
    private String ownerUsername;

    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }
}
