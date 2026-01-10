package com.growlyt.module.external.repository;

import com.growlyt.module.external.entity.EmbedForm;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for EmbedForm entity.
 */
@Repository
public interface EmbedFormRepository extends JpaRepository<EmbedForm, UUID> {

    List<EmbedForm> findByOrganizationId(UUID organizationId);

    Page<EmbedForm> findByOrganizationId(UUID organizationId, Pageable pageable);

    Optional<EmbedForm> findByOrganizationIdAndId(UUID organizationId, UUID id);

    List<EmbedForm> findByOrganizationIdAndIsActiveTrue(UUID organizationId);

    List<EmbedForm> findByOrganizationIdAndExternalSiteId(UUID organizationId, UUID externalSiteId);

    List<EmbedForm> findByExternalSiteId(UUID externalSiteId);

    List<EmbedForm> findByOrganizationIdAndFormType(UUID organizationId, String formType);

    @Query("SELECT ef FROM EmbedForm ef WHERE ef.organizationId = :organizationId " +
            "AND ef.isActive = true ORDER BY ef.submissionCount DESC")
    List<EmbedForm> findTopPerformingForms(@Param("organizationId") UUID organizationId, Pageable pageable);

    @Query("SELECT COUNT(ef) FROM EmbedForm ef WHERE ef.organizationId = :organizationId AND ef.isActive = true")
    int countActiveByOrganizationId(@Param("organizationId") UUID organizationId);

    @Query("SELECT SUM(ef.submissionCount) FROM EmbedForm ef WHERE ef.organizationId = :organizationId")
    Long getTotalSubmissions(@Param("organizationId") UUID organizationId);

    @Modifying
    @Query("UPDATE EmbedForm ef SET ef.viewCount = ef.viewCount + 1 WHERE ef.id = :formId")
    void incrementViewCount(@Param("formId") UUID formId);

    @Modifying
    @Query("UPDATE EmbedForm ef SET ef.submissionCount = ef.submissionCount + 1 WHERE ef.id = :formId")
    void incrementSubmissionCount(@Param("formId") UUID formId);
}
