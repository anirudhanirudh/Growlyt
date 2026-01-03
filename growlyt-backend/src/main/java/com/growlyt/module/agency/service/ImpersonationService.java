package com.growlyt.module.agency.service;

import com.growlyt.common.exception.*;
import com.growlyt.module.agency.dto.ImpersonationResponse;
import com.growlyt.module.agency.entity.*;
import com.growlyt.module.agency.repository.*;
import com.growlyt.module.auth.security.TokenHashingService;
import com.growlyt.module.system.service.AuditService;
import com.growlyt.module.user.entity.User;
import com.growlyt.module.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/**
 * Service for client impersonation functionality.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ImpersonationService {

    private final AgencyRepository agencyRepository;
    private final AgencyClientRepository clientRepository;
    private final ImpersonationSessionRepository sessionRepository;
    private final AgencyAuditLogRepository auditLogRepository;
    private final UserRepository userRepository;
    private final TokenHashingService tokenHashingService;
    private final AuditService auditService;

    private static final int MAX_SESSION_HOURS = 2;
    private static final int MAX_ACTIVE_SESSIONS_PER_AGENCY = 10;

    /**
     * Start impersonation session for a client.
     */
    @Transactional
    public ImpersonationResponse startImpersonation(UUID organizationId, UUID clientId, UUID userId,
                                                     String ipAddress, String userAgent) {
        Agency agency = agencyRepository.findByOrganizationIdWithOrganization(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Agency", "organizationId", organizationId));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        AgencyClient client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Client", "id", clientId));

        // Verify client belongs to agency
        if (!client.getAgency().getId().equals(agency.getId())) {
            throw new ForbiddenException("Client does not belong to this agency");
        }

        // Check if client is active
        if (!client.isActive()) {
            throw new BusinessException("CLIENT_NOT_ACTIVE",
                    "Cannot impersonate a " + client.getStatus() + " client");
        }

        // Check for existing active session
        Optional<ImpersonationSession> existingSession = sessionRepository.findActiveByUserId(userId, Instant.now());
        if (existingSession.isPresent()) {
            throw new ConflictException("You already have an active impersonation session. Please exit it first.");
        }

        // Check agency session limit
        long activeSessions = sessionRepository.countActiveByAgencyId(agency.getId(), Instant.now());
        if (activeSessions >= MAX_ACTIVE_SESSIONS_PER_AGENCY) {
            throw new BusinessException("SESSION_LIMIT_REACHED",
                    "Maximum number of concurrent impersonation sessions reached");
        }

        // Generate session token
        String sessionToken = tokenHashingService.generateToken();
        String tokenHash = tokenHashingService.hashToken(sessionToken);

        // Create session
        ImpersonationSession session = ImpersonationSession.create(
                agency, client, user, tokenHash, ipAddress, userAgent);
        session = sessionRepository.save(session);

        // Audit log
        auditLogRepository.save(AgencyAuditLog.impersonationStarted(agency, client, user, ipAddress, userAgent));

        auditService.logAsync("ImpersonationSession", session.getId(), "CREATE", null,
                Map.of("clientId", clientId.toString(), "clientName", client.getClientName()));

        log.info("Impersonation started: user {} impersonating client {} in agency {}",
                userId, clientId, agency.getId());

        return ImpersonationResponse.builder()
                .sessionId(session.getId())
                .impersonationToken(sessionToken)
                .client(ImpersonationResponse.ClientInfo.builder()
                        .id(client.getId())
                        .organizationId(client.getClientOrganization().getId())
                        .name(client.getClientName())
                        .plan(client.getPlanTier())
                        .build())
                .expiresIn(session.getRemainingMinutes() * 60)
                .expiresAt(session.getExpiresAt())
                .build();
    }

    /**
     * Exit impersonation session.
     */
    @Transactional
    public void exitImpersonation(UUID userId, String ipAddress, String userAgent) {
        Optional<ImpersonationSession> sessionOpt = sessionRepository.findActiveByUserId(userId, Instant.now());

        if (sessionOpt.isEmpty()) {
            throw new BusinessException("NO_ACTIVE_SESSION", "No active impersonation session found");
        }

        ImpersonationSession session = sessionOpt.get();
        session.end();
        sessionRepository.save(session);

        // Update client last activity
        AgencyClient client = session.getClient();
        client.recordActivity();
        clientRepository.save(client);

        // Audit log
        auditLogRepository.save(AgencyAuditLog.impersonationEnded(
                session.getAgency(), client, session.getAgencyUser(),
                session.getActionsPerformed(), ipAddress, userAgent));

        auditService.logAsync("ImpersonationSession", session.getId(), "END", null,
                Map.of("actionsPerformed", session.getActionsPerformed()));

        log.info("Impersonation ended: user {} session {}, actions performed: {}",
                userId, session.getId(), session.getActionsPerformed());
    }

    /**
     * Get active impersonation session for user.
     */
    @Transactional(readOnly = true)
    public Optional<ImpersonationSession> getActiveSession(UUID userId) {
        return sessionRepository.findActiveByUserId(userId, Instant.now());
    }

    /**
     * Get impersonation session by token.
     */
    @Transactional(readOnly = true)
    public Optional<ImpersonationSession> getSessionByToken(String token) {
        String tokenHash = tokenHashingService.hashToken(token);
        return sessionRepository.findBySessionTokenHashWithDetails(tokenHash);
    }

    /**
     * Validate and get active session by token.
     */
    @Transactional(readOnly = true)
    public ImpersonationSession validateSession(String token) {
        String tokenHash = tokenHashingService.hashToken(token);
        ImpersonationSession session = sessionRepository.findBySessionTokenHashWithDetails(tokenHash)
                .orElseThrow(() -> new BusinessException("INVALID_SESSION", "Invalid impersonation session"));

        if (!session.isActive()) {
            throw new BusinessException("SESSION_EXPIRED", "Impersonation session has expired");
        }

        return session;
    }

    /**
     * Record an action in the current impersonation session.
     */
    @Transactional
    public void recordAction(UUID userId, String action, Map<String, Object> details,
                             String ipAddress, String userAgent) {
        Optional<ImpersonationSession> sessionOpt = sessionRepository.findActiveByUserId(userId, Instant.now());

        if (sessionOpt.isPresent()) {
            ImpersonationSession session = sessionOpt.get();
            session.recordAction();
            sessionRepository.save(session);

            // Log the action with impersonation context
            AgencyAuditLog log = AgencyAuditLog.builder()
                    .agency(session.getAgency())
                    .client(session.getClient())
                    .user(session.getAgencyUser())
                    .action(action)
                    .details(details)
                    .ipAddress(ipAddress)
                    .userAgent(userAgent)
                    .impersonationContext(Map.of(
                            "sessionId", session.getId().toString(),
                            "clientId", session.getClient().getId().toString(),
                            "clientName", session.getClient().getClientName()
                    ))
                    .build();
            auditLogRepository.save(log);
        }
    }

    /**
     * Force end all sessions for a client (e.g., when client is paused/deleted).
     */
    @Transactional
    public int endAllSessionsForClient(UUID clientId) {
        var sessions = sessionRepository.findActiveByClientId(clientId, Instant.now());
        Instant now = Instant.now();

        for (ImpersonationSession session : sessions) {
            session.end();
            sessionRepository.save(session);
        }

        return sessions.size();
    }

    /**
     * Scheduled task to expire old sessions.
     */
    @Scheduled(fixedRate = 300000) // Every 5 minutes
    @Transactional
    public void expireOldSessions() {
        int expired = sessionRepository.endExpiredSessions(Instant.now());
        if (expired > 0) {
            log.info("Expired {} impersonation sessions", expired);
        }
    }

    /**
     * Check if user is currently impersonating.
     */
    @Transactional(readOnly = true)
    public boolean isImpersonating(UUID userId) {
        return sessionRepository.findActiveByUserId(userId, Instant.now()).isPresent();
    }

    /**
     * Get impersonation info for display.
     */
    @Transactional(readOnly = true)
    public Map<String, Object> getImpersonationInfo(UUID userId) {
        Optional<ImpersonationSession> sessionOpt = sessionRepository.findActiveByUserId(userId, Instant.now());

        if (sessionOpt.isEmpty()) {
            return Map.of("isImpersonating", false);
        }

        ImpersonationSession session = sessionOpt.get();
        return Map.of(
                "isImpersonating", true,
                "sessionId", session.getId(),
                "clientId", session.getClient().getId(),
                "clientName", session.getClient().getClientName(),
                "organizationId", session.getClient().getClientOrganization().getId(),
                "expiresAt", session.getExpiresAt(),
                "remainingMinutes", session.getRemainingMinutes(),
                "actionsPerformed", session.getActionsPerformed()
        );
    }
}
