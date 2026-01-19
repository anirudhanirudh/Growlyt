package com.growlyt.module.sales.repository;

import com.growlyt.module.sales.entity.EmailSequence;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for EmailSequence entity.
 */
@Repository
public interface EmailSequenceRepository extends JpaRepository<EmailSequence, UUID> {

    Page<EmailSequence> findByOrganizationId(UUID organizationId, Pageable pageable);

    List<EmailSequence> findByOrganizationIdAndIsActiveTrue(UUID organizationId);

    Optional<EmailSequence> findByIdAndOrganizationId(UUID id, UUID organizationId);

    List<EmailSequence> findByOrganizationIdAndSequenceType(UUID organizationId, String sequenceType);
}
