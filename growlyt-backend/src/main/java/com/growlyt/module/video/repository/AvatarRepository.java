package com.growlyt.module.video.repository;

import com.growlyt.module.video.entity.Avatar;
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
public interface AvatarRepository extends JpaRepository<Avatar, UUID> {

    /**
     * Find all avatars for an organization (including stock avatars).
     */
    @Query("SELECT a FROM Avatar a WHERE (a.organization.id = :orgId OR a.isStock = true) " +
            "AND a.isActive = true ORDER BY a.isStock ASC, a.createdAt DESC")
    List<Avatar> findByOrganizationIdOrStock(@Param("orgId") UUID organizationId);

    /**
     * Find avatars for organization with pagination.
     */
    @Query("SELECT a FROM Avatar a WHERE (a.organization.id = :orgId OR a.isStock = true) " +
            "AND a.isActive = true")
    Page<Avatar> findByOrganizationIdOrStockPaged(@Param("orgId") UUID organizationId, Pageable pageable);

    /**
     * Find only stock avatars.
     */
    @Query("SELECT a FROM Avatar a WHERE a.isStock = true AND a.isActive = true ORDER BY a.useCount DESC")
    List<Avatar> findStockAvatars();

    /**
     * Find custom avatars for organization.
     */
    @Query("SELECT a FROM Avatar a WHERE a.organization.id = :orgId AND a.isStock = false " +
            "AND a.isActive = true ORDER BY a.createdAt DESC")
    List<Avatar> findCustomByOrganizationId(@Param("orgId") UUID organizationId);

    /**
     * Find avatar by ID for organization (respecting access).
     */
    @Query("SELECT a FROM Avatar a WHERE a.id = :id AND (a.organization.id = :orgId OR a.isStock = true)")
    Optional<Avatar> findByIdForOrganization(@Param("id") UUID id, @Param("orgId") UUID organizationId);

    /**
     * Find avatars by type.
     */
    @Query("SELECT a FROM Avatar a WHERE a.avatarType = :type " +
            "AND (a.organization.id = :orgId OR a.isStock = true) AND a.isActive = true")
    List<Avatar> findByTypeForOrganization(
            @Param("type") String avatarType,
            @Param("orgId") UUID organizationId);

    /**
     * Find ready avatars for use.
     */
    @Query("SELECT a FROM Avatar a WHERE a.generationStatus = 'READY' " +
            "AND (a.organization.id = :orgId OR a.isStock = true) AND a.isActive = true")
    List<Avatar> findReadyForOrganization(@Param("orgId") UUID organizationId);

    /**
     * Find avatars by provider.
     */
    @Query("SELECT a FROM Avatar a WHERE a.providerCode = :providerCode " +
            "AND (a.organization.id = :orgId OR a.isStock = true) AND a.isActive = true")
    List<Avatar> findByProviderCodeForOrganization(
            @Param("providerCode") String providerCode,
            @Param("orgId") UUID organizationId);

    /**
     * Count custom avatars for organization.
     */
    @Query("SELECT COUNT(a) FROM Avatar a WHERE a.organization.id = :orgId AND a.isStock = false")
    long countCustomByOrganizationId(@Param("orgId") UUID organizationId);

    /**
     * Search avatars by name.
     */
    @Query("SELECT a FROM Avatar a WHERE LOWER(a.name) LIKE LOWER(CONCAT('%', :search, '%')) " +
            "AND (a.organization.id = :orgId OR a.isStock = true) AND a.isActive = true")
    List<Avatar> searchByName(@Param("search") String search, @Param("orgId") UUID organizationId);

    /**
     * Find avatars with filters.
     */
    @Query("SELECT a FROM Avatar a WHERE (a.organization.id = :orgId OR a.isStock = true) " +
            "AND a.isActive = true " +
            "AND (:type IS NULL OR a.avatarType = :type) " +
            "AND (:gender IS NULL OR a.gender = :gender) " +
            "AND (:style IS NULL OR a.style = :style)")
    Page<Avatar> findWithFilters(
            @Param("orgId") UUID organizationId,
            @Param("type") String avatarType,
            @Param("gender") String gender,
            @Param("style") String style,
            Pageable pageable);
}
