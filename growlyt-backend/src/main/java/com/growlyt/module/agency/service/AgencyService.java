package com.growlyt.module.agency.service;

import com.growlyt.common.exception.*;
import com.growlyt.common.util.SlugUtil;
import com.growlyt.module.agency.dto.*;
import com.growlyt.module.agency.entity.*;
import com.growlyt.module.agency.repository.*;
import com.growlyt.module.auth.security.TokenHashingService;
import com.growlyt.module.auth.service.EmailService;
import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.entity.SubscriptionTier;
import com.growlyt.module.organization.repository.OrganizationRepository;
import com.growlyt.module.system.service.AuditService;
import com.growlyt.module.user.entity.User;
import com.growlyt.module.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * Service for agency management operations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AgencyService {

    private final AgencyRepository agencyRepository;
    private final AgencyClientRepository clientRepository;
    private final WhiteLabelSettingsRepository whiteLabelRepository;
    private final AgencyBillingRepository billingRepository;
    private final ClientSeatRepository seatRepository;
    private final AgencyAuditLogRepository auditLogRepository;
    private final OrganizationRepository organizationRepository;
    private final UserRepository userRepository;
    private final TokenHashingService tokenHashingService;
    private final EmailService emailService;
    private final AuditService auditService;

    private static final Map<String, BigDecimal> PLAN_PRICES = Map.of(
        "starter", new BigDecimal("299.00"),
        "professional", new BigDecimal("499.00"),
        "enterprise", new BigDecimal("999.00")
    );

    private static final BigDecimal DEFAULT_WHOLESALE_DISCOUNT = new BigDecimal("0.40");

    /**
     * Get agency for the current organization.
     */
    @Transactional(readOnly = true)
    public Agency getAgencyForOrganization(UUID organizationId) {
        return agencyRepository.findByOrganizationIdWithOrganization(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Agency", "organizationId", organizationId));
    }

    /**
     * Get agency dashboard data.
     */
    @Transactional(readOnly = true)
    public AgencyDashboardResponse getDashboard(UUID organizationId) {
        Agency agency = getAgencyForOrganization(organizationId);

        // Get client stats
        List<AgencyClient> clients = clientRepository.findByAgencyId(agency.getId());
        long activeClients = clients.stream().filter(AgencyClient::isActive).count();
        long pausedClients = clients.stream().filter(AgencyClient::isPaused).count();
        long churnedClients = clients.stream().filter(AgencyClient::isChurned).count();

        // Calculate seat usage
        int totalSeats = clients.stream()
                .filter(c -> !c.isChurned())
                .mapToInt(AgencyClient::getSeatsAllocated)
                .sum();
        int usedSeats = 0;
        for (AgencyClient client : clients) {
            if (!client.isChurned()) {
                usedSeats += seatRepository.countByClientIdAndStatus(client.getId(), "active");
            }
        }

        // Get billing stats
        LocalDate currentMonth = LocalDate.now().withDayOfMonth(1);
        LocalDate lastMonth = currentMonth.minusMonths(1);

        AgencyBilling currentBilling = billingRepository.findByAgencyIdAndBillingMonth(agency.getId(), currentMonth)
                .orElse(null);
        AgencyBilling lastBilling = billingRepository.findByAgencyIdAndBillingMonth(agency.getId(), lastMonth)
                .orElse(null);

        // Build client summaries
        List<AgencyDashboardResponse.ClientSummary> clientSummaries = clients.stream()
                .filter(c -> !c.isChurned())
                .limit(10)
                .map(c -> AgencyDashboardResponse.ClientSummary.builder()
                        .id(c.getId())
                        .name(c.getClientName())
                        .status(c.getStatus())
                        .plan(c.getPlanTier())
                        .traffic(0L) // TODO: Integrate with analytics
                        .leads(0L)
                        .healthScore(0)
                        .lastActivity(c.getLastActivityAt())
                        .build())
                .toList();

        // Build alerts
        List<AgencyDashboardResponse.AlertItem> alerts = buildAlerts(agency, clients);

        return AgencyDashboardResponse.builder()
                .agency(AgencyDashboardResponse.AgencyInfo.builder()
                        .id(agency.getId())
                        .name(agency.getAgencyName())
                        .slug(agency.getAgencySlug())
                        .maxClients(agency.getMaxClients())
                        .currentClients(agency.getCurrentClients())
                        .isVerified(agency.getIsVerified())
                        .build())
                .summary(AgencyDashboardResponse.SummaryStats.builder()
                        .totalClients(clients.size())
                        .activeClients((int) activeClients)
                        .pausedClients((int) pausedClients)
                        .churnedClients((int) churnedClients)
                        .totalSeats(totalSeats)
                        .usedSeats(usedSeats)
                        .build())
                .metrics(AgencyDashboardResponse.MetricsStats.builder()
                        .totalTraffic(0L)
                        .totalLeads(0L)
                        .totalKeywords(0L)
                        .avgHealthScore(0)
                        .build())
                .billing(AgencyDashboardResponse.BillingStats.builder()
                        .currentMonth(buildBillingPeriod(currentBilling))
                        .lastMonth(buildBillingPeriod(lastBilling))
                        .build())
                .clients(clientSummaries)
                .alerts(alerts)
                .build();
    }

    /**
     * List clients for an agency.
     */
    @Transactional(readOnly = true)
    public Page<AgencyClientResponse> listClients(UUID organizationId, String status, String search, Pageable pageable) {
        Agency agency = getAgencyForOrganization(organizationId);

        Page<AgencyClient> clients;
        if (search != null && !search.isBlank()) {
            clients = clientRepository.searchByName(agency.getId(), search.trim(), pageable);
        } else if (status != null && !status.isBlank()) {
            clients = clientRepository.findByAgencyIdAndStatus(agency.getId(), status, pageable);
        } else {
            clients = clientRepository.findByAgencyId(agency.getId(), pageable);
        }

        return clients.map(this::mapToClientResponse);
    }

    /**
     * Get client by ID.
     */
    @Transactional(readOnly = true)
    public AgencyClientResponse getClient(UUID organizationId, UUID clientId) {
        Agency agency = getAgencyForOrganization(organizationId);

        AgencyClient client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Client", "id", clientId));

        if (!client.getAgency().getId().equals(agency.getId())) {
            throw new ForbiddenException("Client does not belong to this agency");
        }

        return mapToClientResponse(client);
    }

    /**
     * Create a new client.
     */
    @Transactional
    public AgencyClientResponse createClient(UUID organizationId, UUID userId, CreateClientRequest request,
                                              String ipAddress, String userAgent) {
        Agency agency = getAgencyForOrganization(organizationId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        // Check client limit
        if (!agency.canAddClient()) {
            throw new BusinessException("CLIENT_LIMIT_REACHED",
                    "Agency has reached its client limit. Current: " + agency.getCurrentClients() +
                    ", Max: " + agency.getMaxClients());
        }

        // Generate slug if not provided
        String slug = request.getSlug();
        if (slug == null || slug.isBlank()) {
            slug = SlugUtil.slugify(request.getName());
        }

        // Ensure slug is unique
        String baseSlug = slug;
        int counter = 1;
        while (clientRepository.existsByAgencyIdAndClientSlug(agency.getId(), slug)) {
            slug = baseSlug + "-" + counter++;
        }

        // Create client organization
        Organization clientOrg = Organization.builder()
                .name(request.getName())
                .slug(generateUniqueOrgSlug(request.getName()))
                .subscriptionTier(mapPlanToTier(request.getPlan()))
                .subscriptionStatus(com.growlyt.module.organization.entity.SubscriptionStatus.ACTIVE)
                .build();
        clientOrg = organizationRepository.save(clientOrg);

        // Mark as agency-managed
        clientOrg.getSettings().put("agency_managed", true);
        clientOrg.getSettings().put("managing_agency_id", agency.getId().toString());
        organizationRepository.save(clientOrg);

        // Create agency client
        AgencyClient client = AgencyClient.builder()
                .agency(agency)
                .clientOrganization(clientOrg)
                .clientName(request.getName())
                .clientSlug(slug)
                .planTier(request.getPlan())
                .monthlyFee(request.getMonthlyFee())
                .seatsAllocated(request.getSeatsAllocated() != null ? request.getSeatsAllocated() : 1)
                .notes(request.getNotes())
                .tags(request.getTags() != null ? request.getTags() : new ArrayList<>())
                .build();
        client = clientRepository.save(client);

        // Create admin seat
        ClientSeat adminSeat = ClientSeat.builder()
                .client(client)
                .email(request.getAdminUser().getEmail().toLowerCase())
                .name(request.getAdminUser().getName())
                .role(ClientSeat.Role.CLIENT_ADMIN.getValue())
                .build();

        // Generate invitation token
        String invitationToken = tokenHashingService.generateShortToken();
        adminSeat.setInvitationTokenHash(tokenHashingService.hashToken(invitationToken));
        adminSeat.setInvitationExpiresAt(Instant.now().plus(7, ChronoUnit.DAYS));
        seatRepository.save(adminSeat);

        // Send welcome email if requested
        if (Boolean.TRUE.equals(request.getSendWelcomeEmail())) {
            emailService.sendInvitationEmail(
                request.getAdminUser().getEmail(),
                user.getFullName(),
                request.getName(),
                "Client Admin",
                invitationToken
            );
        }

        // Audit log
        auditLogRepository.save(AgencyAuditLog.clientCreated(agency, client, user, ipAddress, userAgent));

        auditService.logAsync("AgencyClient", client.getId(), "CREATE", null,
                Map.of("clientName", client.getClientName(), "plan", client.getPlanTier()));

        log.info("Client created: {} for agency: {}", client.getId(), agency.getId());

        return mapToClientResponse(client);
    }

    /**
     * Update a client.
     */
    @Transactional
    public AgencyClientResponse updateClient(UUID organizationId, UUID clientId, UpdateClientRequest request,
                                              String ipAddress, String userAgent) {
        Agency agency = getAgencyForOrganization(organizationId);

        AgencyClient client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Client", "id", clientId));

        if (!client.getAgency().getId().equals(agency.getId())) {
            throw new ForbiddenException("Client does not belong to this agency");
        }

        // Update fields
        if (request.getName() != null) {
            client.setClientName(request.getName());
        }
        if (request.getSlug() != null) {
            if (!request.getSlug().equals(client.getClientSlug()) &&
                clientRepository.existsByAgencyIdAndClientSlug(agency.getId(), request.getSlug())) {
                throw new ConflictException("Slug is already in use");
            }
            client.setClientSlug(request.getSlug());
        }
        if (request.getPlan() != null) {
            client.setPlanTier(request.getPlan());
            // Update organization tier
            Organization org = client.getClientOrganization();
            org.setSubscriptionTier(mapPlanToTier(request.getPlan()));
            organizationRepository.save(org);
        }
        if (request.getStatus() != null) {
            client.setStatus(request.getStatus());
        }
        if (request.getMonthlyFee() != null) {
            client.setMonthlyFee(request.getMonthlyFee());
        }
        if (request.getSeatsAllocated() != null) {
            client.setSeatsAllocated(request.getSeatsAllocated());
        }
        if (request.getNotes() != null) {
            client.setNotes(request.getNotes());
        }
        if (request.getTags() != null) {
            client.setTags(request.getTags());
        }

        client = clientRepository.save(client);

        auditService.logAsync("AgencyClient", client.getId(), "UPDATE", null,
                Map.of("clientName", client.getClientName()));

        return mapToClientResponse(client);
    }

    /**
     * Delete a client.
     */
    @Transactional
    public void deleteClient(UUID organizationId, UUID clientId, UUID userId, String ipAddress, String userAgent) {
        Agency agency = getAgencyForOrganization(organizationId);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        AgencyClient client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Client", "id", clientId));

        if (!client.getAgency().getId().equals(agency.getId())) {
            throw new ForbiddenException("Client does not belong to this agency");
        }

        // Soft delete - mark as churned instead of hard delete
        client.markChurned();
        clientRepository.save(client);

        // Log
        auditLogRepository.save(AgencyAuditLog.builder()
                .agency(agency)
                .client(client)
                .user(user)
                .action("CLIENT_DELETED")
                .resourceType("AgencyClient")
                .resourceId(clientId)
                .details(Map.of("clientName", client.getClientName()))
                .ipAddress(ipAddress)
                .userAgent(userAgent)
                .build());

        auditService.logAsync("AgencyClient", clientId, "DELETE", null,
                Map.of("clientName", client.getClientName()));

        log.info("Client deleted: {} from agency: {}", clientId, agency.getId());
    }

    // Helper methods

    private AgencyDashboardResponse.BillingPeriod buildBillingPeriod(AgencyBilling billing) {
        if (billing == null) {
            return AgencyDashboardResponse.BillingPeriod.builder()
                    .wholesaleAmount(BigDecimal.ZERO)
                    .retailAmount(BigDecimal.ZERO)
                    .marginAmount(BigDecimal.ZERO)
                    .marginPercent(BigDecimal.ZERO)
                    .build();
        }
        return AgencyDashboardResponse.BillingPeriod.builder()
                .wholesaleAmount(billing.getWholesaleAmount())
                .retailAmount(billing.getRetailAmount())
                .marginAmount(billing.getMarginAmount())
                .marginPercent(billing.getMarginPercentage())
                .build();
    }

    private List<AgencyDashboardResponse.AlertItem> buildAlerts(Agency agency, List<AgencyClient> clients) {
        List<AgencyDashboardResponse.AlertItem> alerts = new ArrayList<>();

        // Check client capacity
        if (agency.getRemainingSlots() <= 2) {
            alerts.add(AgencyDashboardResponse.AlertItem.builder()
                    .type("warning")
                    .message("You have only " + agency.getRemainingSlots() + " client slots remaining")
                    .createdAt(Instant.now())
                    .build());
        }

        // Check for inactive clients
        Instant thirtyDaysAgo = Instant.now().minus(30, ChronoUnit.DAYS);
        for (AgencyClient client : clients) {
            if (client.isActive() && client.getLastActivityAt() != null &&
                client.getLastActivityAt().isBefore(thirtyDaysAgo)) {
                alerts.add(AgencyDashboardResponse.AlertItem.builder()
                        .type("info")
                        .clientId(client.getId())
                        .clientName(client.getClientName())
                        .message("No activity in the last 30 days")
                        .createdAt(Instant.now())
                        .build());
            }
        }

        return alerts;
    }

    private AgencyClientResponse mapToClientResponse(AgencyClient client) {
        long usedSeats = seatRepository.countByClientIdAndStatus(client.getId(), "active");

        return AgencyClientResponse.builder()
                .id(client.getId())
                .organizationId(client.getClientOrganization().getId())
                .name(client.getClientName())
                .slug(client.getClientSlug())
                .status(client.getStatus())
                .plan(client.getPlanTier())
                .monthlyFee(client.getMonthlyFee())
                .seatsAllocated(client.getSeatsAllocated())
                .seatsUsed((int) usedSeats)
                .onboardedAt(client.getOnboardedAt())
                .lastActivityAt(client.getLastActivityAt())
                .tags(client.getTags())
                .notes(client.getNotes())
                .metrics(AgencyClientResponse.ClientMetrics.builder()
                        .traffic(0L)
                        .leads(0L)
                        .keywords(0L)
                        .healthScore(0)
                        .build())
                .createdAt(client.getCreatedAt())
                .updatedAt(client.getUpdatedAt())
                .build();
    }

    private SubscriptionTier mapPlanToTier(String plan) {
        return switch (plan.toLowerCase()) {
            case "starter" -> SubscriptionTier.STARTER;
            case "professional" -> SubscriptionTier.GROWTH;
            case "enterprise" -> SubscriptionTier.SCALE;
            default -> SubscriptionTier.STARTER;
        };
    }

    private String generateUniqueOrgSlug(String name) {
        String baseSlug = SlugUtil.slugify(name);
        String slug = baseSlug;
        int counter = 1;

        while (organizationRepository.existsBySlug(slug)) {
            slug = baseSlug + "-" + counter++;
        }

        return slug;
    }
}
