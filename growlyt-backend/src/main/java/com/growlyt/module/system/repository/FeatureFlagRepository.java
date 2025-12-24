package com.growlyt.module.system.repository;

import com.growlyt.module.system.entity.FeatureFlag;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for FeatureFlag entity operations.
 */
@Repository
public interface FeatureFlagRepository extends JpaRepository<FeatureFlag, UUID> {

    /**
     * Find a feature flag by its key.
     */
    Optional<FeatureFlag> findByFlagKey(String flagKey);

    /**
     * Check if a feature flag key exists.
     */
    boolean existsByFlagKey(String flagKey);

    /**
     * Find all enabled feature flags.
     */
    List<FeatureFlag> findByIsEnabledTrue();

    /**
     * Find all disabled feature flags.
     */
    List<FeatureFlag> findByIsEnabledFalse();

    /**
     * Find feature flags by key pattern.
     */
    List<FeatureFlag> findByFlagKeyStartingWith(String prefix);

    /**
     * Delete a feature flag by key.
     */
    void deleteByFlagKey(String flagKey);
}
