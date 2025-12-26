package com.growlyt.module.content.service;

import com.growlyt.module.content.dto.*;
import com.growlyt.module.content.entity.*;
import com.growlyt.module.content.mapper.KeywordMapper;
import com.growlyt.module.content.repository.*;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.repository.OrganizationRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class KeywordService {

    private final KeywordRepository keywordRepository;
    private final KeywordClusterRepository clusterRepository;
    private final OrganizationRepository organizationRepository;
    private final KeywordMapper keywordMapper;

    @Transactional(readOnly = true)
    public Page<KeywordResponse> getKeywords(UUID organizationId, UUID clusterId, String search,
                                              SearchIntent intent, KeywordPriority priority,
                                              Pageable pageable) {
        Page<Keyword> keywords;

        if (clusterId != null) {
            keywords = keywordRepository.findByClusterId(clusterId, pageable);
        } else if (search != null && !search.isBlank()) {
            keywords = keywordRepository.searchByKeyword(organizationId, search.toLowerCase(), pageable);
        } else if (intent != null) {
            keywords = keywordRepository.findByOrganizationIdAndSearchIntent(organizationId, intent, pageable);
        } else if (priority != null) {
            keywords = keywordRepository.findByOrganizationIdAndPriority(organizationId, priority, pageable);
        } else {
            keywords = keywordRepository.findByOrganizationIdOrderBySearchVolumeDesc(organizationId, pageable);
        }

        return keywords.map(keywordMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public KeywordResponse getKeyword(UUID keywordId) {
        Keyword keyword = keywordRepository.findById(keywordId)
                .orElseThrow(() -> new EntityNotFoundException("Keyword not found: " + keywordId));
        return keywordMapper.toResponse(keyword);
    }

    @Transactional(readOnly = true)
    public List<KeywordResponse> getQuickWins(UUID organizationId) {
        List<Keyword> quickWins = keywordRepository.findQuickWins(organizationId);
        return keywordMapper.toResponseList(quickWins);
    }

    @Transactional
    public KeywordResponse updateKeyword(UUID keywordId, UpdateKeywordRequest request) {
        Keyword keyword = keywordRepository.findById(keywordId)
                .orElseThrow(() -> new EntityNotFoundException("Keyword not found: " + keywordId));

        if (request.getPriority() != null) {
            keyword.setPriority(request.getPriority());
        }
        if (request.getClusterId() != null) {
            KeywordCluster cluster = clusterRepository.findById(request.getClusterId())
                    .orElseThrow(() -> new EntityNotFoundException("Cluster not found: " + request.getClusterId()));
            keyword.setCluster(cluster);
        }
        if (request.getIsPrimary() != null) {
            keyword.setIsPrimary(request.getIsPrimary());
        }

        keyword = keywordRepository.save(keyword);
        return keywordMapper.toResponse(keyword);
    }

    @Transactional
    public void deleteKeyword(UUID keywordId) {
        if (!keywordRepository.existsById(keywordId)) {
            throw new EntityNotFoundException("Keyword not found: " + keywordId);
        }
        keywordRepository.deleteById(keywordId);
    }

    @Transactional
    public void updateKeywordPosition(UUID keywordId, Integer newPosition) {
        Keyword keyword = keywordRepository.findById(keywordId)
                .orElseThrow(() -> new EntityNotFoundException("Keyword not found: " + keywordId));
        keyword.updatePosition(newPosition);
        keywordRepository.save(keyword);
    }

    @Transactional
    public KeywordResponse createKeyword(UUID organizationId, String keywordText, Integer searchVolume,
                                          Integer difficulty, SearchIntent intent) {
        Organization org = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new EntityNotFoundException("Organization not found: " + organizationId));

        if (keywordRepository.existsByOrganizationIdAndKeyword(organizationId, keywordText)) {
            throw new IllegalArgumentException("Keyword already exists: " + keywordText);
        }

        Keyword keyword = Keyword.builder()
                .organization(org)
                .keyword(keywordText)
                .searchVolume(searchVolume)
                .keywordDifficulty(difficulty)
                .searchIntent(intent)
                .priority(classifyPriority(searchVolume, difficulty))
                .build();

        keyword = keywordRepository.save(keyword);
        return keywordMapper.toResponse(keyword);
    }

    private KeywordPriority classifyPriority(Integer volume, Integer difficulty) {
        if (volume == null || difficulty == null) return KeywordPriority.MONITOR;
        if (difficulty < 30 && volume > 500) return KeywordPriority.QUICK_WIN;
        if (difficulty < 50 && volume > 1000) return KeywordPriority.AUTHORITY_BUILDER;
        if (difficulty >= 70) return KeywordPriority.LONG_TERM;
        return KeywordPriority.MONITOR;
    }

    @Transactional(readOnly = true)
    public List<KeywordResponse> getUnclusteredKeywords(UUID organizationId) {
        List<Keyword> unclustered = keywordRepository.findUnclusteredKeywords(organizationId);
        return keywordMapper.toResponseList(unclustered);
    }

    @Transactional(readOnly = true)
    public List<KeywordResponse> getTrackedKeywords(UUID organizationId) {
        List<Keyword> tracked = keywordRepository.findByOrganizationIdAndIsTrackedTrueOrderBySearchVolumeDesc(organizationId);
        return keywordMapper.toResponseList(tracked);
    }
}
