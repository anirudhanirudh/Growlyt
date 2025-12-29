package com.growlyt.module.assistant.repository;

import com.growlyt.module.assistant.entity.AssistantPreferences;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository for AI assistant preferences.
 */
@Repository
public interface AssistantPreferencesRepository extends JpaRepository<AssistantPreferences, UUID> {

    /**
     * Find preferences by user and organization.
     */
    Optional<AssistantPreferences> findByUserIdAndOrganizationId(UUID userId, UUID organizationId);

    /**
     * Find preferences by user.
     */
    Optional<AssistantPreferences> findByUserId(UUID userId);

    /**
     * Check if preferences exist.
     */
    boolean existsByUserIdAndOrganizationId(UUID userId, UUID organizationId);

    /**
     * Delete preferences for a user.
     */
    void deleteByUserId(UUID userId);

    /**
     * Delete preferences for an organization.
     */
    void deleteByOrganizationId(UUID organizationId);
}
