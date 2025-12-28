package com.growlyt.module.distribution.repository;

import com.growlyt.module.distribution.entity.SyndicationChannel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository for SyndicationChannel entity.
 */
@Repository
public interface SyndicationChannelRepository extends JpaRepository<SyndicationChannel, UUID> {

    List<SyndicationChannel> findByIsActiveTrue();

    List<SyndicationChannel> findByChannelTypeAndIsActiveTrue(String channelType);

    Optional<SyndicationChannel> findByDomain(String domain);

    List<SyndicationChannel> findBySubmissionMethodAndIsActiveTrue(String submissionMethod);
}
