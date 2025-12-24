package com.growlyt.module.onboarding.service;

import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.common.exception.ValidationException;
import com.growlyt.module.onboarding.dto.*;
import com.growlyt.module.onboarding.entity.BusinessProfile;
import com.growlyt.module.onboarding.entity.TargetPersona;
import com.growlyt.module.onboarding.mapper.TargetPersonaMapper;
import com.growlyt.module.onboarding.repository.BusinessProfileRepository;
import com.growlyt.module.onboarding.repository.TargetPersonaRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

/**
 * Service for managing target personas.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class TargetPersonaService {

    private static final int MAX_PERSONAS_PER_PROFILE = 10;

    private final TargetPersonaRepository personaRepository;
    private final BusinessProfileRepository profileRepository;
    private final TargetPersonaMapper personaMapper;

    /**
     * Get all personas for the organization's business profile.
     */
    @Transactional(readOnly = true)
    public List<TargetPersonaResponse> getPersonas(UUID organizationId, boolean includeInactive) {
        BusinessProfile profile = getActiveProfile(organizationId);

        List<TargetPersona> personas = includeInactive
                ? personaRepository.findByProfileId(profile.getId())
                : personaRepository.findActiveByProfileId(profile.getId());

        return personaMapper.toResponseList(personas);
    }

    /**
     * Get a specific persona by ID.
     */
    @Transactional(readOnly = true)
    public TargetPersonaResponse getPersona(UUID personaId, UUID organizationId) {
        BusinessProfile profile = getActiveProfile(organizationId);
        TargetPersona persona = personaRepository.findByIdAndProfileId(personaId, profile.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Persona not found"));

        return personaMapper.toResponse(persona);
    }

    /**
     * Create a new persona.
     */
    @Transactional
    public TargetPersonaResponse createPersona(CreatePersonaRequest request, UUID organizationId) {
        BusinessProfile profile = getActiveProfile(organizationId);

        // Check maximum personas limit
        long currentCount = personaRepository.countActiveByProfileId(profile.getId());
        if (currentCount >= MAX_PERSONAS_PER_PROFILE) {
            throw new ValidationException("Maximum " + MAX_PERSONAS_PER_PROFILE + " personas allowed per profile");
        }

        // Check for duplicate name
        if (personaRepository.existsByProfileIdAndName(profile.getId(), request.getName())) {
            throw new ValidationException("A persona with this name already exists");
        }

        TargetPersona persona = personaMapper.toEntity(request);
        persona.setBusinessProfile(profile);

        // Auto-assign priority if not provided
        if (persona.getPriority() == null) {
            persona.setPriority((int) currentCount + 1);
        }

        persona = personaRepository.save(persona);
        log.info("Created persona {} for profile {}", persona.getId(), profile.getId());

        return personaMapper.toResponse(persona);
    }

    /**
     * Update an existing persona.
     */
    @Transactional
    public TargetPersonaResponse updatePersona(UUID personaId, UpdatePersonaRequest request, UUID organizationId) {
        BusinessProfile profile = getActiveProfile(organizationId);
        TargetPersona persona = personaRepository.findByIdAndProfileId(personaId, profile.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Persona not found"));

        // Check for duplicate name if name is being changed
        if (request.getName() != null && !request.getName().equals(persona.getName())) {
            if (personaRepository.existsByProfileIdAndName(profile.getId(), request.getName())) {
                throw new ValidationException("A persona with this name already exists");
            }
        }

        personaMapper.updateEntity(request, persona);
        persona = personaRepository.save(persona);
        log.info("Updated persona {} for profile {}", persona.getId(), profile.getId());

        return personaMapper.toResponse(persona);
    }

    /**
     * Delete a persona.
     */
    @Transactional
    public void deletePersona(UUID personaId, UUID organizationId) {
        BusinessProfile profile = getActiveProfile(organizationId);
        TargetPersona persona = personaRepository.findByIdAndProfileId(personaId, profile.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Persona not found"));

        personaRepository.delete(persona);
        log.info("Deleted persona {} from profile {}", personaId, profile.getId());
    }

    /**
     * Update persona priority (reorder).
     */
    @Transactional
    public void updatePersonaPriority(UUID personaId, int newPriority, UUID organizationId) {
        BusinessProfile profile = getActiveProfile(organizationId);
        TargetPersona persona = personaRepository.findByIdAndProfileId(personaId, profile.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Persona not found"));

        if (newPriority < 1 || newPriority > MAX_PERSONAS_PER_PROFILE) {
            throw new ValidationException("Priority must be between 1 and " + MAX_PERSONAS_PER_PROFILE);
        }

        personaRepository.updatePriority(personaId, newPriority);
        log.info("Updated priority for persona {} to {}", personaId, newPriority);
    }

    /**
     * Reorder all personas.
     */
    @Transactional
    public List<TargetPersonaResponse> reorderPersonas(List<UUID> personaIds, UUID organizationId) {
        BusinessProfile profile = getActiveProfile(organizationId);

        for (int i = 0; i < personaIds.size(); i++) {
            UUID personaId = personaIds.get(i);
            // Verify persona belongs to profile
            if (personaRepository.findByIdAndProfileId(personaId, profile.getId()).isEmpty()) {
                throw new ResourceNotFoundException("Persona " + personaId + " not found");
            }
            personaRepository.updatePriority(personaId, i + 1);
        }

        return getPersonas(organizationId, false);
    }

    /**
     * Deactivate a persona (soft delete).
     */
    @Transactional
    public void deactivatePersona(UUID personaId, UUID organizationId) {
        BusinessProfile profile = getActiveProfile(organizationId);
        TargetPersona persona = personaRepository.findByIdAndProfileId(personaId, profile.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Persona not found"));

        persona.deactivate();
        personaRepository.save(persona);
        log.info("Deactivated persona {}", personaId);
    }

    /**
     * Activate a persona.
     */
    @Transactional
    public void activatePersona(UUID personaId, UUID organizationId) {
        BusinessProfile profile = getActiveProfile(organizationId);
        TargetPersona persona = personaRepository.findByIdAndProfileId(personaId, profile.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Persona not found"));

        // Check maximum personas limit
        long currentCount = personaRepository.countActiveByProfileId(profile.getId());
        if (currentCount >= MAX_PERSONAS_PER_PROFILE) {
            throw new ValidationException("Maximum " + MAX_PERSONAS_PER_PROFILE + " active personas allowed");
        }

        persona.activate();
        personaRepository.save(persona);
        log.info("Activated persona {}", personaId);
    }

    /**
     * Get the primary persona for the profile.
     */
    @Transactional(readOnly = true)
    public TargetPersonaResponse getPrimaryPersona(UUID organizationId) {
        BusinessProfile profile = getActiveProfile(organizationId);
        TargetPersona persona = personaRepository.findPrimaryByProfileId(profile.getId())
                .orElseThrow(() -> new ResourceNotFoundException("No primary persona found"));

        return personaMapper.toResponse(persona);
    }

    private BusinessProfile getActiveProfile(UUID organizationId) {
        return profileRepository.findActiveByOrganizationId(organizationId)
                .or(() -> profileRepository.findLatestByOrganizationId(organizationId))
                .orElseThrow(() -> new ResourceNotFoundException("Business profile not found"));
    }
}
