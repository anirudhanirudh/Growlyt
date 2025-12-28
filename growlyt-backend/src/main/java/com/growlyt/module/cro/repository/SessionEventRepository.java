package com.growlyt.module.cro.repository;

import com.growlyt.module.cro.entity.SessionEvent;
import com.growlyt.module.cro.entity.SessionEventType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

/**
 * Repository for SessionEvent entities.
 */
@Repository
public interface SessionEventRepository extends JpaRepository<SessionEvent, UUID> {

    List<SessionEvent> findByRecordingIdOrderBySequenceNumberAsc(UUID recordingId);

    List<SessionEvent> findByRecordingIdAndEventType(UUID recordingId, SessionEventType eventType);

    long countByRecordingId(UUID recordingId);

    void deleteByRecordingId(UUID recordingId);
}
