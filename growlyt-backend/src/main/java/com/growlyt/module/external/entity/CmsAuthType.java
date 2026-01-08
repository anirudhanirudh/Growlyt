package com.growlyt.module.external.entity;

/**
 * Enum representing CMS authentication types.
 */
public enum CmsAuthType {
    OAUTH2("OAuth 2.0", "Authorize via OAuth flow"),
    API_KEY("API Key", "Authenticate using an API key"),
    APPLICATION_PASSWORD("Application Password", "WordPress Application Passwords"),
    WEBHOOK("Webhook", "Receive content via webhook");

    private final String displayName;
    private final String description;

    CmsAuthType(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }
}
