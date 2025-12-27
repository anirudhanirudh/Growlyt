package com.growlyt.module.competitor.entity;

/**
 * Estimated size of a competitor company.
 * Maps to PostgreSQL enum type 'company_size_estimate'.
 */
public enum CompanySizeEstimate {
    STARTUP,
    SMALL,
    MEDIUM,
    LARGE,
    ENTERPRISE
}
