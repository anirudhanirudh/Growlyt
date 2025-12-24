package com.growlyt.module.website.entity;

/**
 * Type of domain configuration.
 */
public enum DomainType {
    /**
     * Subdomain on growlyt.site (e.g., acme.growlyt.site).
     */
    SUBDOMAIN,

    /**
     * Custom user-owned domain (e.g., acme.com).
     */
    CUSTOM,

    /**
     * Additional alias domain pointing to the same site.
     */
    ALIAS
}
