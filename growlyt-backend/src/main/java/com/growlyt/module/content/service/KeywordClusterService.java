package com.growlyt.module.content.service;

import com.growlyt.module.content.dto.*;
import com.growlyt.module.content.entity.*;
import com.growlyt.module.content.mapper.KeywordClusterMapper;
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
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class KeywordClusterService {

    private final KeywordClusterRepository clusterRepository;
    private final KeywordRepository keywordRepository;
    private final OrganizationRepository organizationRepository;
    private final KeywordClusterMapper clusterMapper;

    @Transactional(readOnly = true)
    public Page<KeywordClusterResponse> getClusters(UUID organizationId, Pageable pageable) {
        Page<KeywordCluster> clusters = clusterRepository.findByOrganizationIdOrderByTotalSearchVolumeDesc(organizationId, pageable);
        return clusters.map(clusterMapper::toSummaryResponse);
    }

    @Transactional(readOnly = true)
    public KeywordClusterResponse getCluster(UUID clusterId) {
        KeywordCluster cluster = clusterRepository.findById(clusterId)
                .orElseThrow(() -> new EntityNotFoundException("Cluster not found: " + clusterId));
        return clusterMapper.toResponse(cluster);
    }

    @Transactional
    public KeywordClusterResponse createCluster(UUID organizationId, CreateKeywordClusterRequest request) {
        Organization org = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new EntityNotFoundException("Organization not found: " + organizationId));

        String slug = generateSlug(request.getName());

        KeywordCluster cluster = KeywordCluster.builder()
                .organization(org)
                .name(request.getName())
                .slug(slug)
                .description(request.getDescription())
                .build();

        cluster = clusterRepository.save(cluster);

        // Add keywords if provided
        if (request.getKeywordIds() != null && !request.getKeywordIds().isEmpty()) {
            for (UUID keywordId : request.getKeywordIds()) {
                Keyword keyword = keywordRepository.findById(keywordId).orElse(null);
                if (keyword != null && keyword.getOrganization().getId().equals(organizationId)) {
                    keyword.setCluster(cluster);
                    keywordRepository.save(keyword);
                }
            }
            cluster.recalculateMetrics();
            cluster = clusterRepository.save(cluster);
        }

        return clusterMapper.toResponse(cluster);
    }

    @Transactional
    public KeywordClusterResponse updateCluster(UUID clusterId, CreateKeywordClusterRequest request) {
        KeywordCluster cluster = clusterRepository.findById(clusterId)
                .orElseThrow(() -> new EntityNotFoundException("Cluster not found: " + clusterId));

        if (request.getName() != null) {
            cluster.setName(request.getName());
            cluster.setSlug(generateSlug(request.getName()));
        }
        if (request.getDescription() != null) {
            cluster.setDescription(request.getDescription());
        }

        cluster = clusterRepository.save(cluster);
        return clusterMapper.toResponse(cluster);
    }

    @Transactional
    public void deleteCluster(UUID clusterId) {
        KeywordCluster cluster = clusterRepository.findById(clusterId)
                .orElseThrow(() -> new EntityNotFoundException("Cluster not found: " + clusterId));

        // Remove cluster association from keywords (don't delete keywords)
        for (Keyword keyword : cluster.getKeywords()) {
            keyword.setCluster(null);
            keywordRepository.save(keyword);
        }

        clusterRepository.delete(cluster);
    }

    @Transactional
    public KeywordClusterResponse addKeywordsToCluster(UUID clusterId, List<UUID> keywordIds) {
        KeywordCluster cluster = clusterRepository.findById(clusterId)
                .orElseThrow(() -> new EntityNotFoundException("Cluster not found: " + clusterId));

        keywordRepository.updateCluster(clusterId, keywordIds);

        // Reload and recalculate
        cluster = clusterRepository.findById(clusterId).orElseThrow();
        cluster.recalculateMetrics();
        cluster = clusterRepository.save(cluster);

        return clusterMapper.toResponse(cluster);
    }

    @Transactional
    public KeywordClusterResponse removeKeywordsFromCluster(UUID clusterId, List<UUID> keywordIds) {
        KeywordCluster cluster = clusterRepository.findById(clusterId)
                .orElseThrow(() -> new EntityNotFoundException("Cluster not found: " + clusterId));

        for (UUID keywordId : keywordIds) {
            Keyword keyword = keywordRepository.findById(keywordId).orElse(null);
            if (keyword != null && keyword.getCluster() != null && keyword.getCluster().getId().equals(clusterId)) {
                keyword.setCluster(null);
                keywordRepository.save(keyword);
            }
        }

        cluster.recalculateMetrics();
        cluster = clusterRepository.save(cluster);

        return clusterMapper.toResponse(cluster);
    }

    @Transactional
    public List<KeywordClusterResponse> autoClusterKeywords(UUID organizationId) {
        Organization org = organizationRepository.findById(organizationId)
                .orElseThrow(() -> new EntityNotFoundException("Organization not found: " + organizationId));

        // Get unclustered keywords
        List<Keyword> unclustered = keywordRepository.findUnclusteredKeywords(organizationId);

        if (unclustered.isEmpty()) {
            return Collections.emptyList();
        }

        // Simple clustering by common word stems
        Map<String, List<Keyword>> clusters = new HashMap<>();

        for (Keyword keyword : unclustered) {
            String[] words = keyword.getKeyword().toLowerCase().split("\\s+");
            String primaryWord = words.length > 0 ? words[0] : "general";

            // Skip common words
            if (isCommonWord(primaryWord) && words.length > 1) {
                primaryWord = words[1];
            }

            clusters.computeIfAbsent(primaryWord, k -> new ArrayList<>()).add(keyword);
        }

        List<KeywordCluster> createdClusters = new ArrayList<>();

        for (Map.Entry<String, List<Keyword>> entry : clusters.entrySet()) {
            if (entry.getValue().size() >= 3) { // Only create cluster with 3+ keywords
                String clusterName = capitalizeFirst(entry.getKey()) + " Topics";
                String slug = generateSlug(clusterName);

                KeywordCluster cluster = KeywordCluster.builder()
                        .organization(org)
                        .name(clusterName)
                        .slug(slug)
                        .build();

                cluster = clusterRepository.save(cluster);

                for (Keyword keyword : entry.getValue()) {
                    keyword.setCluster(cluster);
                    keywordRepository.save(keyword);
                }

                cluster.recalculateMetrics();
                cluster = clusterRepository.save(cluster);
                createdClusters.add(cluster);
            }
        }

        log.info("Auto-clustering created {} clusters for organization {}", createdClusters.size(), organizationId);

        return createdClusters.stream()
                .map(clusterMapper::toSummaryResponse)
                .collect(Collectors.toList());
    }

    private boolean isCommonWord(String word) {
        Set<String> commonWords = Set.of("the", "a", "an", "is", "are", "was", "were", "be", "been",
                "being", "have", "has", "had", "do", "does", "did", "will", "would", "could", "should",
                "may", "might", "must", "shall", "can", "need", "dare", "ought", "used", "to", "of",
                "in", "for", "on", "with", "at", "by", "from", "up", "about", "into", "over", "after",
                "how", "what", "why", "when", "where", "which", "who", "whom", "best", "top");
        return commonWords.contains(word.toLowerCase());
    }

    private String capitalizeFirst(String str) {
        if (str == null || str.isEmpty()) return str;
        return str.substring(0, 1).toUpperCase() + str.substring(1);
    }

    private String generateSlug(String name) {
        if (name == null) return "";
        return name.toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-")
                .replaceAll("^-|-$", "");
    }

    @Transactional(readOnly = true)
    public List<KeywordClusterResponse> getTopClusters(UUID organizationId, int limit) {
        Page<KeywordCluster> clusters = clusterRepository.findByOrganizationIdOrderByTotalSearchVolumeDesc(
                organizationId, Pageable.ofSize(limit));
        return clusters.stream()
                .map(clusterMapper::toSummaryResponse)
                .collect(Collectors.toList());
    }
}
