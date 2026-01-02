package com.growlyt.module.differentiation.service;

import com.growlyt.common.exception.BusinessException;
import com.growlyt.common.exception.ConflictException;
import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.differentiation.dto.*;
import com.growlyt.module.differentiation.entity.*;
import com.growlyt.module.differentiation.repository.*;
import com.growlyt.module.organization.entity.Organization;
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
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Service for agency partner program management.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AgencyPartnerService {

    private final AgencyPartnerRepository agencyPartnerRepository;
    private final AgencyPartnerClientRepository agencyPartnerClientRepository;
    private final AgencyPartnerCommissionRepository agencyPartnerCommissionRepository;
    private final AgencyWhiteLabelConfigRepository whiteLabelConfigRepository;
    private final OrganizationRepository organizationRepository;
    private final UserRepository userRepository;
    private final AuditService auditService;

    /**
     * Submit agency partner application.
     */
    @Transactional
    public AgencyPartnerResponse submitApplication(AgencyPartnerApplicationRequest request) {
        // Check for duplicate
        if (agencyPartnerRepository.existsByEmail(request.getEmail())) {
            throw new ConflictException("An application with this email already exists");
        }

        AgencyPartner partner = AgencyPartner.builder()
                .companyName(request.getCompanyName())
                .contactName(request.getContactName())
                .email(request.getEmail().toLowerCase())
                .phone(request.getPhone())
                .website(request.getWebsite())
                .addressLine1(request.getAddressLine1())
                .addressLine2(request.getAddressLine2())
                .city(request.getCity())
                .state(request.getState())
                .country(request.getCountry())
                .postalCode(request.getPostalCode())
                .status(AgencyPartner.Status.PENDING)
                .build();

        partner = agencyPartnerRepository.save(partner);

        auditService.logAsync("AgencyPartner", partner.getId(), "APPLICATION_SUBMITTED", null,
                Map.of("email", partner.getEmail()));

        log.info("Agency partner application submitted: {}", partner.getId());

        return mapToPartnerResponse(partner);
    }

    /**
     * Get agency dashboard.
     */
    @Transactional(readOnly = true)
    public AgencyPartnerDashboardResponse getDashboard(UUID userId) {
        AgencyPartner partner = agencyPartnerRepository.findByUser_Id(userId)
                .orElseThrow(() -> new ResourceNotFoundException("AgencyPartner", "userId", userId));

        // Get stats
        long activeClients = agencyPartnerClientRepository.countActiveByAgencyPartner(partner.getId());
        BigDecimal monthlyRevenue = agencyPartnerClientRepository.sumMonthlyRevenueByAgencyPartner(partner.getId());
        BigDecimal pendingCommission = agencyPartnerCommissionRepository.sumPendingByAgencyPartner(partner.getId());
        BigDecimal totalPaid = agencyPartnerCommissionRepository.sumPaidByAgencyPartner(partner.getId());

        // Get recent clients
        List<AgencyPartnerClient> recentClients = agencyPartnerClientRepository
                .findByAgencyPartner_IdAndStatus(partner.getId(), AgencyPartnerClient.Status.ACTIVE);

        // Get recent commissions
        List<AgencyPartnerCommission> recentCommissions = agencyPartnerCommissionRepository
                .findByAgencyPartner_IdOrderByPeriodStartDesc(partner.getId())
                .stream()
                .limit(5)
                .collect(Collectors.toList());

        return AgencyPartnerDashboardResponse.builder()
                .partner(mapToPartnerResponse(partner))
                .stats(AgencyPartnerDashboardResponse.DashboardStats.builder()
                        .totalClients(partner.getTotalClients())
                        .activeClients((int) activeClients)
                        .monthlyRecurringRevenue(monthlyRevenue != null ? monthlyRevenue : BigDecimal.ZERO)
                        .pendingCommission(pendingCommission != null ? pendingCommission : BigDecimal.ZERO)
                        .totalEarned(totalPaid != null ? totalPaid : BigDecimal.ZERO)
                        .clientsAtCapacity(partner.getTotalClients())
                        .maxClients(partner.getMaxClients())
                        .build())
                .recentClients(recentClients.stream().map(this::mapToClientResponse).collect(Collectors.toList()))
                .recentCommissions(recentCommissions.stream().map(this::mapToCommissionResponse).collect(Collectors.toList()))
                .build();
    }

    /**
     * List clients.
     */
    @Transactional(readOnly = true)
    public Page<AgencyPartnerClientResponse> listClients(UUID userId, Pageable pageable) {
        AgencyPartner partner = agencyPartnerRepository.findByUser_Id(userId)
                .orElseThrow(() -> new ResourceNotFoundException("AgencyPartner", "userId", userId));

        Page<AgencyPartnerClient> clients = agencyPartnerClientRepository
                .findByAgencyPartner_Id(partner.getId(), pageable);

        return clients.map(this::mapToClientResponse);
    }

    /**
     * Create client.
     */
    @Transactional
    public AgencyPartnerClientResponse createClient(UUID userId, CreateAgencyClientRequest request) {
        AgencyPartner partner = agencyPartnerRepository.findByUser_Id(userId)
                .orElseThrow(() -> new ResourceNotFoundException("AgencyPartner", "userId", userId));

        // Check capacity
        if (partner.getTotalClients() >= partner.getMaxClients()) {
            throw new BusinessException("MAX_CLIENTS_REACHED", "You have reached your maximum client limit");
        }

        // Create organization for client
        Organization organization = Organization.builder()
                .name(request.getOrganizationName())
                .slug(generateSlug(request.getOrganizationName()))
                .build();
        organization = organizationRepository.save(organization);

        // Create client relationship
        AgencyPartnerClient client = AgencyPartnerClient.builder()
                .agencyPartner(partner)
                .organization(organization)
                .planOverride(request.getPlanOverride())
                .monthlyRevenue(request.getMonthlyRevenue() != null ? request.getMonthlyRevenue() : BigDecimal.ZERO)
                .commissionRateOverride(request.getCommissionRateOverride())
                .build();

        client = agencyPartnerClientRepository.save(client);

        // Update partner stats
        partner.setTotalClients(partner.getTotalClients() + 1);
        agencyPartnerRepository.save(partner);

        auditService.logAsync("AgencyPartnerClient", client.getId(), "CREATE", userId.toString(),
                Map.of("organizationName", request.getOrganizationName()));

        log.info("Agency client {} created for partner {}", client.getId(), partner.getId());

        return mapToClientResponse(client);
    }

    /**
     * Update client.
     */
    @Transactional
    public AgencyPartnerClientResponse updateClient(UUID userId, UUID clientId, UpdateAgencyClientRequest request) {
        AgencyPartner partner = agencyPartnerRepository.findByUser_Id(userId)
                .orElseThrow(() -> new ResourceNotFoundException("AgencyPartner", "userId", userId));

        AgencyPartnerClient client = agencyPartnerClientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("AgencyPartnerClient", "id", clientId));

        if (!client.getAgencyPartner().getId().equals(partner.getId())) {
            throw new ResourceNotFoundException("AgencyPartnerClient", "id", clientId);
        }

        if (request.getPlanOverride() != null) {
            client.setPlanOverride(request.getPlanOverride());
        }
        if (request.getMonthlyRevenue() != null) {
            client.setMonthlyRevenue(request.getMonthlyRevenue());
        }
        if (request.getCommissionRateOverride() != null) {
            client.setCommissionRateOverride(request.getCommissionRateOverride());
        }
        if (request.getStatus() != null) {
            AgencyPartnerClient.Status newStatus = AgencyPartnerClient.Status.valueOf(request.getStatus());
            if (newStatus == AgencyPartnerClient.Status.CHURNED && client.getStatus() != AgencyPartnerClient.Status.CHURNED) {
                client.markChurned(request.getChurnReason());
            } else {
                client.setStatus(newStatus);
            }
        }

        client = agencyPartnerClientRepository.save(client);

        auditService.logAsync("AgencyPartnerClient", client.getId(), "UPDATE", userId.toString(), Map.of());

        return mapToClientResponse(client);
    }

    /**
     * Delete client.
     */
    @Transactional
    public void deleteClient(UUID userId, UUID clientId) {
        AgencyPartner partner = agencyPartnerRepository.findByUser_Id(userId)
                .orElseThrow(() -> new ResourceNotFoundException("AgencyPartner", "userId", userId));

        AgencyPartnerClient client = agencyPartnerClientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("AgencyPartnerClient", "id", clientId));

        if (!client.getAgencyPartner().getId().equals(partner.getId())) {
            throw new ResourceNotFoundException("AgencyPartnerClient", "id", clientId);
        }

        agencyPartnerClientRepository.delete(client);

        // Update partner stats
        partner.setTotalClients(Math.max(0, partner.getTotalClients() - 1));
        agencyPartnerRepository.save(partner);

        auditService.logAsync("AgencyPartnerClient", clientId, "DELETE", userId.toString(), Map.of());

        log.info("Agency client {} deleted for partner {}", clientId, partner.getId());
    }

    /**
     * Get commission history.
     */
    @Transactional(readOnly = true)
    public Page<AgencyPartnerCommissionResponse> getCommissions(UUID userId, Pageable pageable) {
        AgencyPartner partner = agencyPartnerRepository.findByUser_Id(userId)
                .orElseThrow(() -> new ResourceNotFoundException("AgencyPartner", "userId", userId));

        Page<AgencyPartnerCommission> commissions = agencyPartnerCommissionRepository
                .findByAgencyPartner_IdOrderByPeriodStartDesc(partner.getId(), pageable);

        return commissions.map(this::mapToCommissionResponse);
    }

    // Helper methods

    private String generateSlug(String name) {
        return name.toLowerCase()
                .replaceAll("[^a-z0-9]+", "-")
                .replaceAll("^-|-$", "")
                + "-" + UUID.randomUUID().toString().substring(0, 8);
    }

    private AgencyPartnerResponse mapToPartnerResponse(AgencyPartner partner) {
        return AgencyPartnerResponse.builder()
                .id(partner.getId())
                .companyName(partner.getCompanyName())
                .contactName(partner.getContactName())
                .email(partner.getEmail())
                .phone(partner.getPhone())
                .website(partner.getWebsite())
                .addressLine1(partner.getAddressLine1())
                .addressLine2(partner.getAddressLine2())
                .city(partner.getCity())
                .state(partner.getState())
                .country(partner.getCountry())
                .postalCode(partner.getPostalCode())
                .tier(partner.getTier().name())
                .commissionType(partner.getCommissionType().name())
                .commissionRate(partner.getCommissionRate())
                .whiteLabelEnabled(partner.getWhiteLabelEnabled())
                .whiteLabelConfigId(partner.getWhiteLabelConfigId())
                .maxClients(partner.getMaxClients())
                .totalClients(partner.getTotalClients())
                .totalRevenueGenerated(partner.getTotalRevenueGenerated())
                .totalCommissionEarned(partner.getTotalCommissionEarned())
                .totalCommissionPaid(partner.getTotalCommissionPaid())
                .pendingCommission(partner.getPendingCommission())
                .status(partner.getStatus().name())
                .approvedAt(partner.getApprovedAt())
                .approvedById(partner.getApprovedBy() != null ? partner.getApprovedBy().getId() : null)
                .approvedByName(partner.getApprovedBy() != null ? partner.getApprovedBy().getFullName() : null)
                .createdAt(partner.getCreatedAt())
                .updatedAt(partner.getUpdatedAt())
                .build();
    }

    private AgencyPartnerClientResponse mapToClientResponse(AgencyPartnerClient client) {
        return AgencyPartnerClientResponse.builder()
                .id(client.getId())
                .agencyPartnerId(client.getAgencyPartner().getId())
                .organizationId(client.getOrganization().getId())
                .organizationName(client.getOrganization().getName())
                .organizationSlug(client.getOrganization().getSlug())
                .addedAt(client.getAddedAt())
                .addedById(client.getAddedBy() != null ? client.getAddedBy().getId() : null)
                .addedByName(client.getAddedBy() != null ? client.getAddedBy().getFullName() : null)
                .planOverride(client.getPlanOverride())
                .monthlyRevenue(client.getMonthlyRevenue())
                .totalRevenue(client.getTotalRevenue())
                .commissionRateOverride(client.getCommissionRateOverride())
                .effectiveCommissionRate(client.getEffectiveCommissionRate())
                .status(client.getStatus().name())
                .churnedAt(client.getChurnedAt())
                .churnReason(client.getChurnReason())
                .createdAt(client.getCreatedAt())
                .build();
    }

    private AgencyPartnerCommissionResponse mapToCommissionResponse(AgencyPartnerCommission commission) {
        return AgencyPartnerCommissionResponse.builder()
                .id(commission.getId())
                .agencyPartnerId(commission.getAgencyPartner().getId())
                .periodStart(commission.getPeriodStart())
                .periodEnd(commission.getPeriodEnd())
                .grossRevenue(commission.getGrossRevenue())
                .commissionRate(commission.getCommissionRate())
                .commissionAmount(commission.getCommissionAmount())
                .adjustments(commission.getAdjustments())
                .netPayout(commission.getNetPayout())
                .status(commission.getStatus().name())
                .paidAt(commission.getPaidAt())
                .paymentReference(commission.getPaymentReference())
                .paymentMethod(commission.getPaymentMethod())
                .clientBreakdown(commission.getClientBreakdown())
                .createdAt(commission.getCreatedAt())
                .build();
    }
}
