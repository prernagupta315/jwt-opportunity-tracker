package com.prerna.opportunitytracker.opportunity;

/**
 * Sales pipeline stages — kept intentionally small so the demo focuses
 * on the security story, not the domain complexity.
 */
public enum OpportunityStage {
    PROSPECT,
    QUALIFICATION,
    PROPOSAL,
    NEGOTIATION,
    CLOSED_WON,
    CLOSED_LOST
}
