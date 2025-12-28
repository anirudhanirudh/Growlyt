package com.growlyt.module.distribution.repository;

import com.growlyt.module.distribution.entity.RepurposedContent;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for RepurposedContent entity.
 */
@Repository
public interface RepurposedContentRepository extends JpaRepository<RepurposedContent, UUID> {

    List<RepurposedContent> findBySourceArticleId(UUID articleId);

    Page<RepurposedContent> findByOrganizationId(UUID organizationId, Pageable pageable);

    Optional<RepurposedContent> findByOrganizationIdAndId(UUID organizationId, UUID id);

    Page<RepurposedContent> findByOrganizationIdAndStatus(UUID organizationId, String status, Pageable pageable);

    List<RepurposedContent> findByOrganizationIdAndSourceArticleIdAndStatus(
            UUID organizationId, UUID articleId, String status);

    @Query("SELECT rc FROM RepurposedContent rc WHERE rc.organizationId = :orgId AND rc.status = 'suggested' ORDER BY rc.generatedAt DESC")
    List<RepurposedContent> findPendingSuggestions(@Param("orgId") UUID organizationId, Pageable pageable);

    @Query("SELECT rc.sourceArticleId, COUNT(rc) FROM RepurposedContent rc WHERE rc.organizationId = :orgId AND rc.status = 'suggested' GROUP BY rc.sourceArticleId")
    List<Object[]> countSuggestionsByArticle(@Param("orgId") UUID organizationId);

    @Query("SELECT COUNT(rc) FROM RepurposedContent rc WHERE rc.organizationId = :orgId AND rc.status = 'suggested'")
    long countPendingSuggestions(@Param("orgId") UUID organizationId);

    @Query("SELECT rc.contentType, COUNT(rc) FROM RepurposedContent rc WHERE rc.organizationId = :orgId GROUP BY rc.contentType")
    List<Object[]> countByContentType(@Param("orgId") UUID organizationId);

    List<RepurposedContent> findByOrganizationIdAndPlatformAndStatus(
            UUID organizationId, String platform, String status);

    void deleteByOrganizationIdAndId(UUID organizationId, UUID id);
}
