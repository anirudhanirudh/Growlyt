package com.growlyt.module.sales.entity;

/**
 * Persona type for voice agents.
 */
public enum AgentPersona {
    ENERGETIC("Energetic", "High energy, enthusiastic, great for startup prospects"),
    CONSULTATIVE("Consultative", "Thoughtful, advisory, great for enterprise sales"),
    FRIENDLY("Friendly", "Warm, approachable, great for SMB prospects"),
    PROFESSIONAL("Professional", "Polished, formal, great for B2B sales");

    private final String displayName;
    private final String description;

    AgentPersona(String displayName, String description) {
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
