package com.growlyt.module.website.entity;

/**
 * Status of SSL certificate for a domain.
 */
public enum SslStatus {
    /**
     * SSL certificate not yet provisioned.
     */
    PENDING,

    /**
     * SSL certificate is being provisioned.
     */
    PROVISIONING,

    /**
     * SSL certificate is active and valid.
     */
    ACTIVE,

    /**
     * SSL certificate has expired.
     */
    EXPIRED,

    /**
     * SSL certificate provisioning failed.
     */
    FAILED
}
