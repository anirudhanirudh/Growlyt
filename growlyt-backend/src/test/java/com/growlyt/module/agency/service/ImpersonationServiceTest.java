package com.growlyt.module.agency.service;

import com.growlyt.module.agency.entity.Agency;
import com.growlyt.module.agency.entity.AgencyClient;
import com.growlyt.module.agency.entity.ImpersonationSession;
import com.growlyt.module.agency.repository.AgencyAuditLogRepository;
import com.growlyt.module.agency.repository.ImpersonationSessionRepository;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.user.entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
@DisplayName("ImpersonationService Unit Tests")
class ImpersonationServiceTest {

    @Mock
    private ImpersonationSessionRepository sessionRepository;

    @Mock
    private AgencyAuditLogRepository auditLogRepository;

    private Agency testAgency;
    private AgencyClient testClient;
    private User testUser;
    private Organization testOrganization;

    @BeforeEach
    void setUp() {
        testOrganization = new Organization();
        testOrganization.setId(UUID.randomUUID());
        testOrganization.setName("Test Org");

        testAgency = Agency.builder()
                .id(UUID.randomUUID())
                .organization(testOrganization)
                .agencyName("Test Agency")
                .agencySlug("test-agency")
                .maxClients(50)
                .build();

        Organization clientOrg = new Organization();
        clientOrg.setId(UUID.randomUUID());
        clientOrg.setName("Client Org");

        testClient = AgencyClient.builder()
                .id(UUID.randomUUID())
                .agency(testAgency)
                .clientOrganization(clientOrg)
                .clientName("Test Client")
                .clientSlug("test-client")
                .status("active")
                .planTier("professional")
                .build();

        testUser = new User();
        testUser.setId(UUID.randomUUID());
        testUser.setEmail("agency@test.com");
        testUser.setFirstName("Agency");
        testUser.setLastName("User");
    }

    @Nested
    @DisplayName("Session Entity Tests")
    class SessionEntityTests {

        @Test
        @DisplayName("should create session with correct expiration")
        void createSession_ShouldSetCorrectExpiration() {
            // Given
            String tokenHash = "test-token-hash";
            String ipAddress = "127.0.0.1";
            String userAgent = "Test Browser";

            // When
            ImpersonationSession session = ImpersonationSession.create(
                    testAgency, testClient, testUser, tokenHash, ipAddress, userAgent);

            // Then
            assertThat(session).isNotNull();
            assertThat(session.getAgency()).isEqualTo(testAgency);
            assertThat(session.getClient()).isEqualTo(testClient);
            assertThat(session.getAgencyUser()).isEqualTo(testUser);
            assertThat(session.getSessionTokenHash()).isEqualTo(tokenHash);
            assertThat(session.getExpiresAt()).isAfter(Instant.now());
            assertThat(session.getExpiresAt()).isBefore(Instant.now().plus(3, ChronoUnit.HOURS));
        }

        @Test
        @DisplayName("should detect active session correctly")
        void isActive_ShouldReturnCorrectly() {
            // Given - Active session
            ImpersonationSession activeSession = ImpersonationSession.builder()
                    .id(UUID.randomUUID())
                    .agency(testAgency)
                    .client(testClient)
                    .agencyUser(testUser)
                    .sessionTokenHash("test-hash")
                    .startedAt(Instant.now())
                    .expiresAt(Instant.now().plus(1, ChronoUnit.HOURS))
                    .build();

            // Then
            assertThat(activeSession.isActive()).isTrue();
            assertThat(activeSession.isExpired()).isFalse();
        }

        @Test
        @DisplayName("should detect expired session correctly")
        void isExpired_ShouldReturnCorrectly() {
            // Given - Expired session
            ImpersonationSession expiredSession = ImpersonationSession.builder()
                    .id(UUID.randomUUID())
                    .agency(testAgency)
                    .client(testClient)
                    .agencyUser(testUser)
                    .sessionTokenHash("test-hash")
                    .startedAt(Instant.now().minus(3, ChronoUnit.HOURS))
                    .expiresAt(Instant.now().minus(1, ChronoUnit.HOURS))
                    .build();

            // Then
            assertThat(expiredSession.isActive()).isFalse();
            assertThat(expiredSession.isExpired()).isTrue();
        }

        @Test
        @DisplayName("should detect ended session correctly")
        void isEnded_ShouldReturnCorrectly() {
            // Given - Ended session
            ImpersonationSession endedSession = ImpersonationSession.builder()
                    .id(UUID.randomUUID())
                    .agency(testAgency)
                    .client(testClient)
                    .agencyUser(testUser)
                    .sessionTokenHash("test-hash")
                    .startedAt(Instant.now().minus(30, ChronoUnit.MINUTES))
                    .expiresAt(Instant.now().plus(1, ChronoUnit.HOURS))
                    .endedAt(Instant.now())
                    .build();

            // Then
            assertThat(endedSession.isActive()).isFalse();
        }

        @Test
        @DisplayName("should increment action count correctly")
        void recordAction_ShouldIncrementCounter() {
            // Given
            ImpersonationSession session = ImpersonationSession.builder()
                    .id(UUID.randomUUID())
                    .agency(testAgency)
                    .client(testClient)
                    .agencyUser(testUser)
                    .sessionTokenHash("test-hash")
                    .startedAt(Instant.now())
                    .expiresAt(Instant.now().plus(2, ChronoUnit.HOURS))
                    .actionsPerformed(0)
                    .build();

            // When
            session.recordAction();
            session.recordAction();
            session.recordAction();

            // Then
            assertThat(session.getActionsPerformed()).isEqualTo(3);
        }

        @Test
        @DisplayName("should calculate remaining minutes correctly")
        void getRemainingMinutes_ShouldCalculateCorrectly() {
            // Given - Session expiring in 30 minutes
            ImpersonationSession session = ImpersonationSession.builder()
                    .id(UUID.randomUUID())
                    .agency(testAgency)
                    .client(testClient)
                    .agencyUser(testUser)
                    .sessionTokenHash("test-hash")
                    .startedAt(Instant.now())
                    .expiresAt(Instant.now().plus(30, ChronoUnit.MINUTES))
                    .build();

            // Then
            assertThat(session.getRemainingMinutes()).isBetween(29L, 31L);
        }

        @Test
        @DisplayName("should calculate session duration correctly")
        void getDurationMinutes_ShouldCalculateCorrectly() {
            // Given - Session started 45 minutes ago
            ImpersonationSession session = ImpersonationSession.builder()
                    .id(UUID.randomUUID())
                    .agency(testAgency)
                    .client(testClient)
                    .agencyUser(testUser)
                    .sessionTokenHash("test-hash")
                    .startedAt(Instant.now().minus(45, ChronoUnit.MINUTES))
                    .expiresAt(Instant.now().plus(75, ChronoUnit.MINUTES))
                    .build();

            // Then
            assertThat(session.getDurationMinutes()).isBetween(44L, 46L);
        }

        @Test
        @DisplayName("should end session correctly")
        void end_ShouldSetEndedAt() {
            // Given
            ImpersonationSession session = ImpersonationSession.builder()
                    .id(UUID.randomUUID())
                    .agency(testAgency)
                    .client(testClient)
                    .agencyUser(testUser)
                    .sessionTokenHash("test-hash")
                    .startedAt(Instant.now())
                    .expiresAt(Instant.now().plus(2, ChronoUnit.HOURS))
                    .build();

            assertThat(session.getEndedAt()).isNull();
            assertThat(session.isActive()).isTrue();

            // When
            session.end();

            // Then
            assertThat(session.getEndedAt()).isNotNull();
            assertThat(session.isActive()).isFalse();
        }
    }

    @Nested
    @DisplayName("Client State Tests")
    class ClientStateTests {

        @Test
        @DisplayName("paused client should be impersonatable-restricted")
        void pausedClient_ShouldBeRestricted() {
            // Given
            testClient.setStatus("paused");

            // Then
            assertThat(testClient.isActive()).isFalse();
            assertThat(testClient.isPaused()).isTrue();
        }

        @Test
        @DisplayName("churned client should be impersonatable-restricted")
        void churnedClient_ShouldBeRestricted() {
            // Given
            testClient.setStatus("churned");

            // Then
            assertThat(testClient.isActive()).isFalse();
            assertThat(testClient.isChurned()).isTrue();
        }
    }
}
