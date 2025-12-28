package com.growlyt.unit.cro;

import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.cro.dto.SessionEventResponse;
import com.growlyt.module.cro.dto.SessionRecordingResponse;
import com.growlyt.module.cro.entity.*;
import com.growlyt.module.cro.repository.*;
import com.growlyt.module.cro.service.SessionRecordingService;
import com.growlyt.module.cro.service.SessionRecordingService.SessionRecordingRequest;
import com.growlyt.module.cro.service.SessionRecordingService.SessionEventRequest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for SessionRecordingService.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("SessionRecordingService Tests")
class SessionRecordingServiceTest {

    @Mock
    private SessionRecordingRepository recordingRepository;
    @Mock
    private SessionEventRepository eventRepository;

    @InjectMocks
    private SessionRecordingService sessionRecordingService;

    private UUID organizationId;
    private UUID websiteId;
    private UUID recordingId;
    private String visitorId;
    private String sessionId;
    private SessionRecording testRecording;

    @BeforeEach
    void setUp() {
        organizationId = UUID.randomUUID();
        websiteId = UUID.randomUUID();
        recordingId = UUID.randomUUID();
        visitorId = "visitor-123";
        sessionId = "session-456";

        testRecording = SessionRecording.builder()
                .id(recordingId)
                .organizationId(organizationId)
                .websiteId(websiteId)
                .visitorId(visitorId)
                .sessionId(sessionId)
                .startedAt(Instant.now().minusSeconds(300))
                .endedAt(Instant.now())
                .durationSeconds(300)
                .pageCount(5)
                .entryPage("/home")
                .exitPage("/checkout")
                .deviceType(DeviceType.DESKTOP)
                .browser("Chrome")
                .os("macOS")
                .country("US")
                .city("San Francisco")
                .converted(true)
                .conversionValue(new BigDecimal("99.99"))
                .frustrationScore(25)
                .isStarred(false)
                .tags(new ArrayList<>())
                .events(new ArrayList<>())
                .build();
    }

    @Nested
    @DisplayName("getRecordings Tests")
    class GetRecordingsTests {

        @Test
        @DisplayName("Should return paginated recordings")
        void shouldReturnPaginatedRecordings() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<SessionRecording> recordingPage = new PageImpl<>(List.of(testRecording));

            when(recordingRepository.findByFilters(
                    eq(websiteId), isNull(), isNull(), isNull(), isNull(), isNull(), isNull(), eq(pageable)))
                    .thenReturn(recordingPage);

            Page<SessionRecordingResponse> result = sessionRecordingService.getRecordings(
                    organizationId, websiteId, null, null, null, null, null, null, pageable);

            assertThat(result).isNotNull();
            assertThat(result.getContent()).hasSize(1);
            assertThat(result.getContent().get(0).getSessionId()).isEqualTo(sessionId);
        }

        @Test
        @DisplayName("Should filter by converted")
        void shouldFilterByConverted() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<SessionRecording> recordingPage = new PageImpl<>(List.of(testRecording));

            when(recordingRepository.findByFilters(
                    eq(websiteId), eq(true), isNull(), isNull(), isNull(), isNull(), isNull(), eq(pageable)))
                    .thenReturn(recordingPage);

            Page<SessionRecordingResponse> result = sessionRecordingService.getRecordings(
                    organizationId, websiteId, true, null, null, null, null, null, pageable);

            assertThat(result).isNotNull();
            assertThat(result.getContent().get(0).getConverted()).isTrue();
        }

        @Test
        @DisplayName("Should filter by device type")
        void shouldFilterByDeviceType() {
            Pageable pageable = PageRequest.of(0, 10);
            Page<SessionRecording> recordingPage = new PageImpl<>(List.of(testRecording));

            when(recordingRepository.findByFilters(
                    eq(websiteId), isNull(), isNull(), isNull(), eq(DeviceType.DESKTOP), isNull(), isNull(), eq(pageable)))
                    .thenReturn(recordingPage);

            Page<SessionRecordingResponse> result = sessionRecordingService.getRecordings(
                    organizationId, websiteId, null, null, null, DeviceType.DESKTOP, null, null, pageable);

            assertThat(result).isNotNull();
            assertThat(result.getContent().get(0).getDeviceType()).isEqualTo(DeviceType.DESKTOP);
        }
    }

    @Nested
    @DisplayName("getRecording Tests")
    class GetRecordingTests {

        @Test
        @DisplayName("Should return recording by ID")
        void shouldReturnRecordingById() {
            when(recordingRepository.findByIdAndOrganizationId(recordingId, organizationId))
                    .thenReturn(Optional.of(testRecording));

            SessionRecordingResponse result = sessionRecordingService.getRecording(organizationId, recordingId);

            assertThat(result).isNotNull();
            assertThat(result.getId()).isEqualTo(recordingId);
            assertThat(result.getDurationSeconds()).isEqualTo(300);
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException for non-existent recording")
        void shouldThrowExceptionForNonExistentRecording() {
            when(recordingRepository.findByIdAndOrganizationId(recordingId, organizationId))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> sessionRecordingService.getRecording(organizationId, recordingId))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Recording not found");
        }
    }

    @Nested
    @DisplayName("getRecordingEvents Tests")
    class GetRecordingEventsTests {

        @Test
        @DisplayName("Should return recording events")
        void shouldReturnRecordingEvents() {
            SessionEvent event = SessionEvent.builder()
                    .id(UUID.randomUUID())
                    .recording(testRecording)
                    .sequenceNumber(1)
                    .timestampOffset(1000)
                    .eventType(SessionEventType.CLICK)
                    .eventData(Map.of("x", 100, "y", 200))
                    .build();

            when(recordingRepository.findByIdAndOrganizationId(recordingId, organizationId))
                    .thenReturn(Optional.of(testRecording));
            when(eventRepository.findByRecordingIdOrderBySequenceNumberAsc(recordingId))
                    .thenReturn(List.of(event));

            List<SessionEventResponse> result = sessionRecordingService.getRecordingEvents(organizationId, recordingId);

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getSequenceNumber()).isEqualTo(1);
            assertThat(result.get(0).getEventType()).isEqualTo(SessionEventType.CLICK);
        }
    }

    @Nested
    @DisplayName("startOrUpdateSession Tests")
    class StartOrUpdateSessionTests {

        @Test
        @DisplayName("Should start new session")
        void shouldStartNewSession() {
            SessionRecordingRequest request = SessionRecordingRequest.builder()
                    .entryPage("/home")
                    .deviceType(DeviceType.DESKTOP)
                    .browser("Chrome")
                    .os("macOS")
                    .country("US")
                    .city("San Francisco")
                    .build();

            when(recordingRepository.findBySessionId(sessionId)).thenReturn(Optional.empty());
            when(recordingRepository.save(any(SessionRecording.class))).thenAnswer(inv -> {
                SessionRecording rec = inv.getArgument(0);
                rec.setId(UUID.randomUUID());
                return rec;
            });

            SessionRecordingResponse result = sessionRecordingService.startOrUpdateSession(
                    organizationId, websiteId, visitorId, sessionId, request);

            assertThat(result).isNotNull();
            assertThat(result.getEntryPage()).isEqualTo("/home");
            verify(recordingRepository).save(any(SessionRecording.class));
        }

        @Test
        @DisplayName("Should update existing session")
        void shouldUpdateExistingSession() {
            SessionRecordingRequest request = SessionRecordingRequest.builder()
                    .exitPage("/checkout")
                    .durationSeconds(600)
                    .pageCount(10)
                    .converted(true)
                    .conversionValue(new BigDecimal("149.99"))
                    .build();

            when(recordingRepository.findBySessionId(sessionId)).thenReturn(Optional.of(testRecording));
            when(recordingRepository.save(any(SessionRecording.class))).thenReturn(testRecording);

            SessionRecordingResponse result = sessionRecordingService.startOrUpdateSession(
                    organizationId, websiteId, visitorId, sessionId, request);

            assertThat(result).isNotNull();
            verify(recordingRepository).save(argThat(rec ->
                    rec.getExitPage().equals("/checkout") &&
                    rec.getDurationSeconds() == 600 &&
                    rec.getPageCount() == 10 &&
                    rec.getConverted() == true
            ));
        }
    }

    @Nested
    @DisplayName("addEvents Tests")
    class AddEventsTests {

        @Test
        @DisplayName("Should add events to session")
        void shouldAddEventsToSession() {
            List<SessionEventRequest> requests = List.of(
                    SessionEventRequest.builder()
                            .timestampOffset(1000)
                            .eventType(SessionEventType.CLICK)
                            .eventData(Map.of("x", 100, "y", 200))
                            .build(),
                    SessionEventRequest.builder()
                            .timestampOffset(2000)
                            .eventType(SessionEventType.SCROLL)
                            .eventData(Map.of("scrollTop", 500))
                            .build()
            );

            when(recordingRepository.findBySessionId(sessionId)).thenReturn(Optional.of(testRecording));
            when(eventRepository.countByRecordingId(recordingId)).thenReturn(0L);

            sessionRecordingService.addEvents(sessionId, requests);

            verify(eventRepository).saveAll(argThat(events ->
                    ((List<?>) events).size() == 2
            ));
        }

        @Test
        @DisplayName("Should mask sensitive data in events")
        void shouldMaskSensitiveData() {
            List<SessionEventRequest> requests = List.of(
                    SessionEventRequest.builder()
                            .timestampOffset(1000)
                            .eventType(SessionEventType.INPUT)
                            .eventData(new HashMap<>(Map.of("selector", "input[type=password]", "value", "secretpassword")))
                            .build()
            );

            when(recordingRepository.findBySessionId(sessionId)).thenReturn(Optional.of(testRecording));
            when(eventRepository.countByRecordingId(recordingId)).thenReturn(0L);

            sessionRecordingService.addEvents(sessionId, requests);

            verify(eventRepository).saveAll(argThat(events -> {
                List<SessionEvent> eventList = (List<SessionEvent>) events;
                SessionEvent event = eventList.get(0);
                return event.getEventData().get("value").equals("********");
            }));
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException for non-existent session")
        void shouldThrowExceptionForNonExistentSession() {
            when(recordingRepository.findBySessionId(sessionId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> sessionRecordingService.addEvents(sessionId, new ArrayList<>()))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Recording not found");
        }
    }

    @Nested
    @DisplayName("toggleStar Tests")
    class ToggleStarTests {

        @Test
        @DisplayName("Should toggle star status from false to true")
        void shouldToggleStarFromFalseToTrue() {
            when(recordingRepository.findByIdAndOrganizationId(recordingId, organizationId))
                    .thenReturn(Optional.of(testRecording));
            when(recordingRepository.save(any(SessionRecording.class))).thenAnswer(inv -> inv.getArgument(0));

            SessionRecordingResponse result = sessionRecordingService.toggleStar(organizationId, recordingId);

            assertThat(result).isNotNull();
            verify(recordingRepository).save(argThat(rec -> rec.getIsStarred() == true));
        }

        @Test
        @DisplayName("Should toggle star status from true to false")
        void shouldToggleStarFromTrueToFalse() {
            testRecording.setIsStarred(true);

            when(recordingRepository.findByIdAndOrganizationId(recordingId, organizationId))
                    .thenReturn(Optional.of(testRecording));
            when(recordingRepository.save(any(SessionRecording.class))).thenAnswer(inv -> inv.getArgument(0));

            SessionRecordingResponse result = sessionRecordingService.toggleStar(organizationId, recordingId);

            assertThat(result).isNotNull();
            verify(recordingRepository).save(argThat(rec -> rec.getIsStarred() == false));
        }
    }

    @Nested
    @DisplayName("addTag Tests")
    class AddTagTests {

        @Test
        @DisplayName("Should add tag to recording")
        void shouldAddTagToRecording() {
            when(recordingRepository.findByIdAndOrganizationId(recordingId, organizationId))
                    .thenReturn(Optional.of(testRecording));
            when(recordingRepository.save(any(SessionRecording.class))).thenReturn(testRecording);

            SessionRecordingResponse result = sessionRecordingService.addTag(organizationId, recordingId, "high-value");

            assertThat(result).isNotNull();
            verify(recordingRepository).save(any(SessionRecording.class));
        }
    }

    @Nested
    @DisplayName("removeTag Tests")
    class RemoveTagTests {

        @Test
        @DisplayName("Should remove tag from recording")
        void shouldRemoveTagFromRecording() {
            testRecording.setTags(new ArrayList<>(List.of("high-value", "vip")));

            when(recordingRepository.findByIdAndOrganizationId(recordingId, organizationId))
                    .thenReturn(Optional.of(testRecording));
            when(recordingRepository.save(any(SessionRecording.class))).thenReturn(testRecording);

            SessionRecordingResponse result = sessionRecordingService.removeTag(organizationId, recordingId, "high-value");

            assertThat(result).isNotNull();
            verify(recordingRepository).save(any(SessionRecording.class));
        }
    }

    @Nested
    @DisplayName("deleteRecording Tests")
    class DeleteRecordingTests {

        @Test
        @DisplayName("Should delete recording")
        void shouldDeleteRecording() {
            when(recordingRepository.findByIdAndOrganizationId(recordingId, organizationId))
                    .thenReturn(Optional.of(testRecording));

            sessionRecordingService.deleteRecording(organizationId, recordingId);

            verify(recordingRepository).delete(testRecording);
        }

        @Test
        @DisplayName("Should throw ResourceNotFoundException for non-existent recording")
        void shouldThrowExceptionForNonExistentRecording() {
            when(recordingRepository.findByIdAndOrganizationId(recordingId, organizationId))
                    .thenReturn(Optional.empty());

            assertThatThrownBy(() -> sessionRecordingService.deleteRecording(organizationId, recordingId))
                    .isInstanceOf(ResourceNotFoundException.class)
                    .hasMessageContaining("Recording not found");
        }
    }

    @Nested
    @DisplayName("getStarredRecordings Tests")
    class GetStarredRecordingsTests {

        @Test
        @DisplayName("Should return starred recordings")
        void shouldReturnStarredRecordings() {
            testRecording.setIsStarred(true);

            when(recordingRepository.findByWebsiteIdAndIsStarredTrue(websiteId))
                    .thenReturn(List.of(testRecording));

            List<SessionRecordingResponse> result = sessionRecordingService.getStarredRecordings(websiteId);

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getIsStarred()).isTrue();
        }
    }

    @Nested
    @DisplayName("getSessionStats Tests")
    class GetSessionStatsTests {

        @Test
        @DisplayName("Should return session statistics")
        void shouldReturnSessionStatistics() {
            Instant since = Instant.now().minusSeconds(86400);

            when(recordingRepository.avgDurationSince(websiteId, since)).thenReturn(180.5);
            when(recordingRepository.countConvertedSince(websiteId, since)).thenReturn(50L);
            when(recordingRepository.countFrustratedSince(websiteId, since, 50)).thenReturn(10L);

            Map<String, Object> result = sessionRecordingService.getSessionStats(websiteId, since);

            assertThat(result).isNotNull();
            assertThat(result.get("avgDuration")).isEqualTo(180.5);
            assertThat(result.get("convertedSessions")).isEqualTo(50L);
            assertThat(result.get("frustratedSessions")).isEqualTo(10L);
        }

        @Test
        @DisplayName("Should handle null average duration")
        void shouldHandleNullAvgDuration() {
            Instant since = Instant.now().minusSeconds(86400);

            when(recordingRepository.avgDurationSince(websiteId, since)).thenReturn(null);
            when(recordingRepository.countConvertedSince(websiteId, since)).thenReturn(0L);
            when(recordingRepository.countFrustratedSince(websiteId, since, 50)).thenReturn(0L);

            Map<String, Object> result = sessionRecordingService.getSessionStats(websiteId, since);

            assertThat(result).isNotNull();
            assertThat(result.get("avgDuration")).isEqualTo(0);
        }
    }

    @Nested
    @DisplayName("cleanupOldRecordings Tests")
    class CleanupOldRecordingsTests {

        @Test
        @DisplayName("Should cleanup old recordings")
        void shouldCleanupOldRecordings() {
            sessionRecordingService.cleanupOldRecordings();

            verify(recordingRepository).deleteByStartedAtBefore(any(Instant.class));
        }
    }
}
