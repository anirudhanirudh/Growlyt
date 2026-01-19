package com.growlyt.module.sales.entity;

/**
 * Type of AI provider for sales operations.
 */
public enum SalesProviderType {
    TTS("Text-to-Speech", "Voice synthesis providers"),
    STT("Speech-to-Text", "Speech recognition providers"),
    CONVERSATION("Conversation AI", "LLM providers for sales conversations"),
    TELEPHONY("Telephony", "Phone call providers"),
    EMAIL("Email", "Email sending providers"),
    ENRICHMENT("Enrichment", "Lead data enrichment providers"),
    VALIDATION("Validation", "Contact validation providers");

    private final String displayName;
    private final String description;

    SalesProviderType(String displayName, String description) {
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
