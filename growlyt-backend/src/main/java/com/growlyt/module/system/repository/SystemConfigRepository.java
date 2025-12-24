package com.growlyt.module.system.repository;

import com.growlyt.module.system.entity.SystemConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for SystemConfig entity operations.
 */
@Repository
public interface SystemConfigRepository extends JpaRepository<SystemConfig, UUID> {

    /**
     * Find a system config by its key.
     */
    Optional<SystemConfig> findByConfigKey(String configKey);

    /**
     * Check if a config key exists.
     */
    boolean existsByConfigKey(String configKey);

    /**
     * Find all public configurations.
     */
    List<SystemConfig> findByIsPublicTrue();

    /**
     * Find all configs matching a key pattern.
     */
    List<SystemConfig> findByConfigKeyStartingWith(String prefix);

    /**
     * Delete a config by key.
     */
    void deleteByConfigKey(String configKey);
}
