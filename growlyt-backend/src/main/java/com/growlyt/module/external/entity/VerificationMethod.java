package com.growlyt.module.external.entity;

/**
 * Enum representing site ownership verification methods.
 */
public enum VerificationMethod {
    META_TAG("Meta Tag", "Add a meta tag to your site's <head>"),
    DNS_TXT("DNS TXT Record", "Add a TXT record to your domain's DNS"),
    HTML_FILE("HTML File", "Upload an HTML file to your site's root");

    private final String displayName;
    private final String description;

    VerificationMethod(String displayName, String description) {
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
