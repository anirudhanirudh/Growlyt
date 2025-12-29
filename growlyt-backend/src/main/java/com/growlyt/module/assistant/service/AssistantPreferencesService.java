package com.growlyt.module.assistant.service;

import com.growlyt.module.assistant.dto.*;
import com.growlyt.module.assistant.entity.AssistantPreferences;
import com.growlyt.module.assistant.repository.AssistantPreferencesRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

/**
 * Service for managing AI assistant preferences.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AssistantPreferencesService {

    private final AssistantPreferencesRepository preferencesRepository;
    private final AssistantMapper mapper;

    /**
     * Get preferences for a user.
     */
    public PreferencesResponse getPreferences(UUID userId, UUID organizationId) {
        AssistantPreferences preferences = preferencesRepository
                .findByUserIdAndOrganizationId(userId, organizationId)
                .orElseGet(() -> createDefaultPreferences(userId, organizationId));

        return mapper.toPreferencesResponse(preferences);
    }

    /**
     * Update preferences for a user.
     */
    @Transactional
    public PreferencesResponse updatePreferences(UUID userId, UUID organizationId, PreferencesRequest request) {
        AssistantPreferences preferences = preferencesRepository
                .findByUserIdAndOrganizationId(userId, organizationId)
                .orElseGet(() -> createDefaultPreferences(userId, organizationId));

        // Apply updates
        mapper.updatePreferencesFromRequest(request, preferences);

        preferences = preferencesRepository.save(preferences);
        log.info("Updated preferences for user: {}", userId);

        return mapper.toPreferencesResponse(preferences);
    }

    /**
     * Reset preferences to defaults.
     */
    @Transactional
    public PreferencesResponse resetPreferences(UUID userId, UUID organizationId) {
        preferencesRepository.findByUserIdAndOrganizationId(userId, organizationId)
                .ifPresent(preferencesRepository::delete);

        AssistantPreferences preferences = createDefaultPreferences(userId, organizationId);
        return mapper.toPreferencesResponse(preferences);
    }

    /**
     * Create default preferences for a user.
     */
    private AssistantPreferences createDefaultPreferences(UUID userId, UUID organizationId) {
        AssistantPreferences preferences = AssistantPreferences.createDefault(userId, organizationId);
        return preferencesRepository.save(preferences);
    }
}
