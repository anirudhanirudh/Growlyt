package com.growlyt.module.content.repository;

import com.growlyt.module.content.entity.KeywordResearchTask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface KeywordResearchTaskRepository extends JpaRepository<KeywordResearchTask, UUID> {

    Optional<KeywordResearchTask> findByIdAndOrganizationId(UUID id, UUID organizationId);

    List<KeywordResearchTask> findByOrganizationIdOrderByCreatedAtDesc(UUID organizationId);

    List<KeywordResearchTask> findByOrganizationIdAndStatusOrderByCreatedAtDesc(UUID organizationId, String status);

    List<KeywordResearchTask> findByStatus(String status);

    long countByOrganizationId(UUID organizationId);

    long countByOrganizationIdAndStatus(UUID organizationId, String status);
}
