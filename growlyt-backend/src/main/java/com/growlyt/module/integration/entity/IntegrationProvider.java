package com.growlyt.module.integration.entity;

/**
 * Supported integration providers.
 */
public enum IntegrationProvider {
    // CRM Providers
    HUBSPOT,
    SALESFORCE,
    PIPEDRIVE,
    ZOHO,
    CLOSE,

    // Email Providers
    MAILCHIMP,
    CONVERTKIT,
    ACTIVECAMPAIGN,
    KLAVIYO,

    // Payment Providers
    STRIPE,
    PAYPAL,
    SQUARE,

    // Scheduling Providers
    CALENDLY,
    ACUITY,
    CAL_COM,

    // Analytics Providers
    GOOGLE_ANALYTICS,
    GOOGLE_SEARCH_CONSOLE,
    MIXPANEL,

    // Social Providers
    LINKEDIN,
    TWITTER,
    FACEBOOK,
    INSTAGRAM,

    // Communication Providers
    SLACK,
    INTERCOM,
    ZENDESK,
    WHATSAPP
}
