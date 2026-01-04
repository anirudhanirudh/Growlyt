package com.growlyt.module.onboarding.service;

import com.growlyt.module.onboarding.dto.IndustryResponse;
import com.growlyt.module.onboarding.entity.Industry;
import com.growlyt.module.onboarding.mapper.IndustryMapper;
import com.growlyt.module.onboarding.repository.IndustryRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Service for industry data during onboarding.
 */
@Service("onboardingIndustryService")
@RequiredArgsConstructor
@Slf4j
public class IndustryService {

    private final IndustryRepository industryRepository;
    private final IndustryMapper industryMapper;

    /**
     * Get all top-level industries with their children.
     */
    @Transactional(readOnly = true)
    @Cacheable(value = "industries", key = "'all'")
    public List<IndustryResponse> getAllIndustries() {
        List<Industry> industries = industryRepository.findAllWithChildren();
        return industryMapper.toResponseList(industries);
    }

    /**
     * Get top-level industries only.
     */
    @Transactional(readOnly = true)
    @Cacheable(value = "industries", key = "'top-level'")
    public List<IndustryResponse> getTopLevelIndustries() {
        List<Industry> industries = industryRepository.findAllTopLevel();
        return industries.stream()
                .map(industryMapper::toResponseWithoutChildren)
                .toList();
    }

    /**
     * Get sub-industries for a parent.
     */
    @Transactional(readOnly = true)
    public List<IndustryResponse> getSubIndustries(UUID parentId) {
        List<Industry> industries = industryRepository.findByParentId(parentId);
        return industries.stream()
                .map(industryMapper::toResponseWithoutChildren)
                .toList();
    }

    /**
     * Get industry by ID.
     */
    @Transactional(readOnly = true)
    public Optional<IndustryResponse> getIndustryById(UUID id) {
        return industryRepository.findById(id)
                .map(industryMapper::toResponse);
    }

    /**
     * Get industry by slug.
     */
    @Transactional(readOnly = true)
    public Optional<IndustryResponse> getIndustryBySlug(String slug) {
        return industryRepository.findBySlug(slug)
                .map(industryMapper::toResponse);
    }

    /**
     * Search industries by name.
     */
    @Transactional(readOnly = true)
    public List<IndustryResponse> searchIndustries(String query) {
        List<Industry> industries = industryRepository.searchByName(query);
        return industries.stream()
                .map(industryMapper::toResponseWithoutChildren)
                .toList();
    }
}
