package com.growlyt.module.enterprise.service;

import com.growlyt.common.dto.PagedResponse;
import com.growlyt.common.exception.ForbiddenException;
import com.growlyt.module.enterprise.dto.AuditLogFilterRequest;
import com.growlyt.module.enterprise.dto.AuditLogResponse;
import com.growlyt.module.enterprise.entity.EnterpriseAuditLog;
import com.growlyt.module.enterprise.repository.EnterpriseAuditLogRepository;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.entity.OrganizationMember;
import com.growlyt.module.organization.entity.Role;
import com.growlyt.module.organization.repository.OrganizationMemberRepository;
import com.growlyt.module.organization.repository.OrganizationRepository;
import com.growlyt.module.user.entity.User;
import com.growlyt.module.user.repository.UserRepository;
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
import org.springframework.data.jpa.domain.Specification;

import java.time.Instant;
import java.time.LocalDate;
import java.util.*;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("EnterpriseAuditService Unit Tests")
@org.mockito.junit.jupiter.MockitoSettings(strictness = org.mockito.quality.Strictness.LENIENT)
class EnterpriseAuditServiceTest {

    @Mock
    private EnterpriseAuditLogRepository auditLogRepository;

    @Mock
    private OrganizationRepository organizationRepository;

    @Mock
    private OrganizationMemberRepository memberRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private EnterpriseAuditService auditService;

    private Organization testOrganization;
    private User testUser;
    private Role adminRole;
    private OrganizationMember adminMember;

    @BeforeEach
    void setUp() {
        testOrganization = new Organization();
        testOrganization.setId(UUID.randomUUID());
        testOrganization.setName("Test Organization");

        testUser = User.builder()
                .id(UUID.randomUUID())
                .email("admin@test.com")
                .firstName("Admin")
                .lastName("User")
                .build();

        adminRole = Role.builder()
                .id(UUID.randomUUID())
                .name("ADMIN")
                .isSystem(true)
                .permissions(List.of("*"))
                .build();

        adminMember = OrganizationMember.builder()
                .id(UUID.randomUUID())
                .organization(testOrganization)
                .user(testUser)
                .role(adminRole)
                .acceptedAt(Instant.now())
                .build();
    }

    @Nested
    @DisplayName("Log Action Tests")
    class LogActionTests {

        @Test
        @DisplayName("should log action successfully")
        void logAction_ShouldSucceed() {
            // Given
            when(auditLogRepository.save(any(EnterpriseAuditLog.class)))
                    .thenAnswer(inv -> {
                        EnterpriseAuditLog log = inv.getArgument(0);
                        log.setId(UUID.randomUUID());
                        return log;
                    });

            // When
            auditService.logAction(testOrganization, testUser, "content.create",
                    "Article", UUID.randomUUID(), "Test Article", null);

            // Then
            verify(auditLogRepository).save(argThat(log ->
                    log.getAction().equals("content.create") &&
                    log.getResourceType().equals("Article") &&
                    log.getSuccess()
            ));
        }

        @Test
        @DisplayName("should log action with changes")
        void logAction_ShouldLogWithChanges() {
            // Given
            Map<String, Object> changes = Map.of(
                    "title", Map.of("old", "Old Title", "new", "New Title")
            );

            when(auditLogRepository.save(any(EnterpriseAuditLog.class)))
                    .thenAnswer(inv -> {
                        EnterpriseAuditLog log = inv.getArgument(0);
                        log.setId(UUID.randomUUID());
                        return log;
                    });

            // When
            auditService.logAction(testOrganization, testUser, "content.update",
                    "Article", UUID.randomUUID(), "Test Article", changes);

            // Then
            verify(auditLogRepository).save(argThat(log ->
                    log.getChanges() != null &&
                    log.getChanges().containsKey("title")
            ));
        }
    }

    @Nested
    @DisplayName("Log Failure Tests")
    class LogFailureTests {

        @Test
        @DisplayName("should log failure with reason")
        void logFailure_ShouldLogWithReason() {
            // Given
            when(auditLogRepository.save(any(EnterpriseAuditLog.class)))
                    .thenAnswer(inv -> inv.getArgument(0));

            // When
            auditService.logFailure(testOrganization, testUser, "auth.login",
                    "Session", "Invalid credentials", "192.168.1.1");

            // Then
            verify(auditLogRepository).save(argThat(log ->
                    !log.getSuccess() &&
                    log.getFailureReason().equals("Invalid credentials") &&
                    log.getIpAddress().equals("192.168.1.1")
            ));
        }
    }

    @Nested
    @DisplayName("Log Denied Access Tests")
    class LogDeniedAccessTests {

        @Test
        @DisplayName("should log denied access attempt")
        void logDeniedAccess_ShouldLogAttempt() {
            // Given
            when(userRepository.findById(testUser.getId()))
                    .thenReturn(Optional.of(testUser));
            when(auditLogRepository.save(any(EnterpriseAuditLog.class)))
                    .thenAnswer(inv -> inv.getArgument(0));

            // When
            auditService.logDeniedAccess(testOrganization, testUser.getId(), testUser.getEmail(),
                    "TeamController.removeMember", "[team.manage]",
                    "Missing required permissions", "192.168.1.1", "Mozilla/5.0");

            // Then
            verify(auditLogRepository).save(argThat(log ->
                    log.getAction().equals("access.denied") &&
                    log.getResourceType().equals("Permission") &&
                    !log.getSuccess() &&
                    log.getMetadata().containsKey("requiredPermissions")
            ));
        }
    }

    @Nested
    @DisplayName("Get Audit Logs Tests")
    class GetAuditLogsTests {

        @Test
        @DisplayName("should return paginated audit logs")
        void getAuditLogs_ShouldReturnPaginatedResults() {
            // Given
            EnterpriseAuditLog logEntry = EnterpriseAuditLog.builder()
                    .id(UUID.randomUUID())
                    .organization(testOrganization)
                    .user(testUser)
                    .userEmail(testUser.getEmail())
                    .action("content.create")
                    .resourceType("Article")
                    .resourceName("Test Article")
                    .success(true)
                    .createdAt(Instant.now())
                    .build();

            Page<EnterpriseAuditLog> page = new PageImpl<>(
                    List.of(logEntry),
                    PageRequest.of(0, 20),
                    1
            );

            when(organizationRepository.findById(testOrganization.getId()))
                    .thenReturn(Optional.of(testOrganization));
            when(memberRepository.findByOrganization_IdAndUser_Id(testOrganization.getId(), testUser.getId()))
                    .thenReturn(Optional.of(adminMember));
            when(auditLogRepository.findAll(any(Specification.class), any(Pageable.class)))
                    .thenReturn(page);

            // When
            PagedResponse<AuditLogResponse> response = auditService.getAuditLogs(
                    testOrganization.getId(), testUser.getId(),
                    null, PageRequest.of(0, 20));

            // Then
            assertThat(response).isNotNull();
            assertThat(response.getContent()).hasSize(1);
            assertThat(response.getContent().get(0).getAction()).isEqualTo("content.create");
        }

        @Test
        @DisplayName("should filter audit logs by action")
        void getAuditLogs_ShouldFilterByAction() {
            // Given
            AuditLogFilterRequest filters = new AuditLogFilterRequest();
            filters.setAction("content.create");

            Page<EnterpriseAuditLog> emptyPage = new PageImpl<>(Collections.emptyList());

            when(organizationRepository.findById(testOrganization.getId()))
                    .thenReturn(Optional.of(testOrganization));
            when(memberRepository.findByOrganization_IdAndUser_Id(testOrganization.getId(), testUser.getId()))
                    .thenReturn(Optional.of(adminMember));
            when(auditLogRepository.findAll(any(Specification.class), any(Pageable.class)))
                    .thenReturn(emptyPage);

            // When
            PagedResponse<AuditLogResponse> response = auditService.getAuditLogs(
                    testOrganization.getId(), testUser.getId(),
                    filters, PageRequest.of(0, 20));

            // Then
            assertThat(response).isNotNull();
            verify(auditLogRepository).findAll(any(Specification.class), any(Pageable.class));
        }

        @Test
        @DisplayName("should throw forbidden when user lacks permission")
        void getAuditLogs_ShouldThrowForbidden() {
            // Given - viewer role without compliance.view permission
            Role viewerRole = Role.builder()
                    .id(UUID.randomUUID())
                    .name("VIEWER")
                    .isSystem(true)
                    .build();

            OrganizationMember viewerMember = OrganizationMember.builder()
                    .id(UUID.randomUUID())
                    .organization(testOrganization)
                    .user(testUser)
                    .role(viewerRole)
                    .acceptedAt(Instant.now())
                    .build();

            when(organizationRepository.findById(testOrganization.getId()))
                    .thenReturn(Optional.of(testOrganization));
            when(memberRepository.findByOrganization_IdAndUser_Id(testOrganization.getId(), testUser.getId()))
                    .thenReturn(Optional.of(viewerMember));

            // When/Then
            assertThatThrownBy(() -> auditService.getAuditLogs(
                    testOrganization.getId(), testUser.getId(),
                    null, PageRequest.of(0, 20)))
                    .isInstanceOf(ForbiddenException.class);
        }
    }

    @Nested
    @DisplayName("Get Filter Options Tests")
    class GetFilterOptionsTests {

        @Test
        @DisplayName("should return distinct actions and resource types")
        void getAuditLogFilters_ShouldReturnOptions() {
            // Given
            when(organizationRepository.findById(testOrganization.getId()))
                    .thenReturn(Optional.of(testOrganization));
            when(memberRepository.findByOrganization_IdAndUser_Id(testOrganization.getId(), testUser.getId()))
                    .thenReturn(Optional.of(adminMember));
            when(auditLogRepository.findDistinctActionsByOrganizationId(testOrganization.getId()))
                    .thenReturn(List.of("content.create", "content.update", "auth.login"));
            when(auditLogRepository.findDistinctResourceTypesByOrganizationId(testOrganization.getId()))
                    .thenReturn(List.of("Article", "User", "Session"));

            // When
            Map<String, List<String>> filters = auditService.getAuditLogFilters(
                    testOrganization.getId(), testUser.getId());

            // Then
            assertThat(filters).containsKeys("actions", "resourceTypes");
            assertThat(filters.get("actions")).hasSize(3);
            assertThat(filters.get("resourceTypes")).hasSize(3);
        }
    }
}
