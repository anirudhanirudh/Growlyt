package com.growlyt.module.differentiation.repository;

import com.growlyt.module.differentiation.entity.AutopilotConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for AutopilotConfig entity.
 */
@Repository
public interface AutopilotConfigRepository extends JpaRepository<AutopilotConfig, UUID> {

    Optional<AutopilotConfig> findByOrganization_Id(UUID organizationId);

    boolean existsByOrganization_Id(UUID organizationId);

    @Query("SELECT ac FROM AutopilotConfig ac WHERE ac.isEnabled = true")
    List<AutopilotConfig> findAllEnabled();

    @Query("SELECT ac FROM AutopilotConfig ac WHERE ac.isEnabled = true " +
           "AND (ac.monthlyBudgetTokens IS NULL OR ac.tokensUsed < ac.monthlyBudgetTokens)")
    List<AutopilotConfig> findEligibleForExecution();
}
