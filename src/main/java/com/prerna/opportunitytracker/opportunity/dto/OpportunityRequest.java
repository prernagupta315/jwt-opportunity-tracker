package com.prerna.opportunitytracker.opportunity.dto;

import com.prerna.opportunitytracker.opportunity.OpportunityStage;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public record OpportunityRequest(
        @NotBlank String name,
        @NotBlank String accountName,
        @NotNull  OpportunityStage stage,
        @PositiveOrZero BigDecimal amount
) {}
