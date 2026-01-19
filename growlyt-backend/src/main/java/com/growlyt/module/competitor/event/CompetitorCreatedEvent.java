package com.growlyt.module.competitor.event;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

/**
 * Event published when a new competitor is created.
 * Used to trigger async operations after the transaction commits.
 */
@Getter
@AllArgsConstructor
public class CompetitorCreatedEvent {
    private final UUID competitorId;
    private final UUID organizationId;
    private final String domain;
}
