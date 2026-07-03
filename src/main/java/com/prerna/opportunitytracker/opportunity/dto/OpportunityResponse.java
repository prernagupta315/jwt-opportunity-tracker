package com.prerna.opportunitytracker.opportunity.dto;

import com.prerna.opportunitytracker.opportunity.Opportunity;
import com.prerna.opportunitytracker.opportunity.OpportunityStage;

import java.math.BigDecimal;
import java.time.Instant;

public record OpportunityResponse(
        Long id,
        String name,
        String accountName,
        OpportunityStage stage,
        BigDecimal amount,
        String ownerUsername,
        Instant createdAt
) {
    public static OpportunityResponse from(Opportunity o) {
        return new OpportunityResponse(
                o.getId(),
                o.getName(),
                o.getAccountName(),
                o.getStage(),
                o.getAmount(),
                o.getOwnerUsername(),
                o.getCreatedAt());
    }
}
