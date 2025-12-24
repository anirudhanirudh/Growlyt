package com.growlyt.module.system.entity;

import io.hypersistence.utils.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Type;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.Instant;
import java.util.UUID;

/**
 * Entity representing a system configuration entry.
 * Stores system-wide configuration settings.
 */
@Entity
@Table(name = "system_configs", indexes = {
        @Index(name = "idx_system_configs_key", columnList = "config_key", unique = true)
})
@EntityListeners(AuditingEntityListener.class)
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SystemConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "config_key", nullable = false, unique = true)
    private String configKey;

    @Type(JsonType.class)
    @Column(name = "config_value", nullable = false, columnDefinition = "jsonb")
    private Object configValue;

    @Column(name = "description")
    private String description;

    @Column(name = "is_public")
    @Builder.Default
    private Boolean isPublic = false;

    @CreatedDate
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @LastModifiedDate
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    /**
     * Get config value as a specific type.
     */
    @SuppressWarnings("unchecked")
    public <T> T getValueAs(Class<T> type) {
        if (configValue == null) {
            return null;
        }
        if (type.isInstance(configValue)) {
            return (T) configValue;
        }
        throw new ClassCastException("Cannot cast config value to " + type.getName());
    }

    /**
     * Get config value as String.
     */
    public String getStringValue() {
        return configValue != null ? configValue.toString() : null;
    }

    /**
     * Get config value as Boolean.
     */
    public Boolean getBooleanValue() {
        if (configValue == null) {
            return null;
        }
        if (configValue instanceof Boolean) {
            return (Boolean) configValue;
        }
        return Boolean.parseBoolean(configValue.toString());
    }

    /**
     * Get config value as Integer.
     */
    public Integer getIntegerValue() {
        if (configValue == null) {
            return null;
        }
        if (configValue instanceof Number) {
            return ((Number) configValue).intValue();
        }
        return Integer.parseInt(configValue.toString());
    }
}
