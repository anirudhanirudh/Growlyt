package com.growlyt.module.cro.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

/**
 * Granular form interaction event.
 */
@Entity
@Table(name = "form_events")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FormEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "organization_id", nullable = false)
    private UUID organizationId;

    @Column(name = "website_id", nullable = false)
    private UUID websiteId;

    @Column(name = "form_id", nullable = false)
    private String formId;

    @Column(name = "visitor_id", nullable = false)
    private String visitorId;

    @Column(name = "session_id")
    private String sessionId;

    @Enumerated(EnumType.STRING)
    @Column(name = "event_type", nullable = false)
    private FormEventType eventType;

    @Column(name = "field_name")
    private String fieldName;

    @Column(name = "field_type")
    private String fieldType;

    @Column(name = "time_spent")
    private Integer timeSpent;

    @Column(name = "error_message")
    private String errorMessage;

    @Column(name = "page_url")
    private String pageUrl;

    @Column(name = "created_at")
    private Instant createdAt;

    @PrePersist
    protected void onCreate() {
        createdAt = Instant.now();
    }
}
