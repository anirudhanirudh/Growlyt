package com.growlyt.module.video.repository;

import com.growlyt.module.video.entity.VoiceProfile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface VoiceProfileRepository extends JpaRepository<VoiceProfile, UUID> {

    /**
     * Find all voices for organization (including stock voices).
     */
    @Query("SELECT v FROM VoiceProfile v WHERE (v.organization.id = :orgId OR v.isStock = true) " +
            "AND v.isActive = true ORDER BY v.isStock ASC, v.useCount DESC")
    List<VoiceProfile> findByOrganizationIdOrStock(@Param("orgId") UUID organizationId);

    /**
     * Find voices with pagination.
     */
    @Query("SELECT v FROM VoiceProfile v WHERE (v.organization.id = :orgId OR v.isStock = true) " +
            "AND v.isActive = true")
    Page<VoiceProfile> findByOrganizationIdOrStockPaged(@Param("orgId") UUID organizationId, Pageable pageable);

    /**
     * Find stock voices only.
     */
    @Query("SELECT v FROM VoiceProfile v WHERE v.isStock = true AND v.isActive = true ORDER BY v.useCount DESC")
    List<VoiceProfile> findStockVoices();

    /**
     * Find custom voices for organization.
     */
    @Query("SELECT v FROM VoiceProfile v WHERE v.organization.id = :orgId AND v.isStock = false " +
            "AND v.isActive = true ORDER BY v.createdAt DESC")
    List<VoiceProfile> findCustomByOrganizationId(@Param("orgId") UUID organizationId);

    /**
     * Find voice by ID for organization.
     */
    @Query("SELECT v FROM VoiceProfile v WHERE v.id = :id AND (v.organization.id = :orgId OR v.isStock = true)")
    Optional<VoiceProfile> findByIdForOrganization(@Param("id") UUID id, @Param("orgId") UUID organizationId);

    /**
     * Find voices by language.
     */
    @Query("SELECT v FROM VoiceProfile v WHERE v.language = :language " +
            "AND (v.organization.id = :orgId OR v.isStock = true) AND v.isActive = true")
    List<VoiceProfile> findByLanguageForOrganization(
            @Param("language") String language,
            @Param("orgId") UUID organizationId);

    /**
     * Find voices by provider.
     */
    @Query("SELECT v FROM VoiceProfile v WHERE v.providerCode = :providerCode " +
            "AND (v.organization.id = :orgId OR v.isStock = true) AND v.isActive = true")
    List<VoiceProfile> findByProviderCodeForOrganization(
            @Param("providerCode") String providerCode,
            @Param("orgId") UUID organizationId);

    /**
     * Find cloned voices.
     */
    @Query("SELECT v FROM VoiceProfile v WHERE v.isCloned = true AND v.organization.id = :orgId " +
            "AND v.isActive = true ORDER BY v.createdAt DESC")
    List<VoiceProfile> findClonedByOrganizationId(@Param("orgId") UUID organizationId);

    /**
     * Find voices by gender.
     */
    @Query("SELECT v FROM VoiceProfile v WHERE v.gender = :gender " +
            "AND (v.organization.id = :orgId OR v.isStock = true) AND v.isActive = true")
    List<VoiceProfile> findByGenderForOrganization(
            @Param("gender") String gender,
            @Param("orgId") UUID organizationId);

    /**
     * Search voices by name.
     */
    @Query("SELECT v FROM VoiceProfile v WHERE LOWER(v.name) LIKE LOWER(CONCAT('%', :search, '%')) " +
            "AND (v.organization.id = :orgId OR v.isStock = true) AND v.isActive = true")
    List<VoiceProfile> searchByName(@Param("search") String search, @Param("orgId") UUID organizationId);

    /**
     * Find voices with filters.
     */
    @Query("SELECT v FROM VoiceProfile v WHERE (v.organization.id = :orgId OR v.isStock = true) " +
            "AND v.isActive = true " +
            "AND (:language IS NULL OR v.language = :language) " +
            "AND (:gender IS NULL OR v.gender = :gender) " +
            "AND (:providerCode IS NULL OR v.providerCode = :providerCode)")
    Page<VoiceProfile> findWithFilters(
            @Param("orgId") UUID organizationId,
            @Param("language") String language,
            @Param("gender") String gender,
            @Param("providerCode") String providerCode,
            Pageable pageable);

    /**
     * Count custom voices for organization.
     */
    @Query("SELECT COUNT(v) FROM VoiceProfile v WHERE v.organization.id = :orgId AND v.isStock = false")
    long countCustomByOrganizationId(@Param("orgId") UUID organizationId);
}
