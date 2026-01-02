package com.growlyt.module.agency.service;

import com.growlyt.common.exception.*;
import com.growlyt.module.agency.dto.*;
import com.growlyt.module.agency.entity.*;
import com.growlyt.module.agency.repository.*;
import com.growlyt.module.system.service.AuditService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;

/**
 * Service for agency billing operations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AgencyBillingService {

    private final AgencyRepository agencyRepository;
    private final AgencyClientRepository clientRepository;
    private final AgencyBillingRepository billingRepository;
    private final AuditService auditService;

    private static final Map<String, BigDecimal> WHOLESALE_PRICES = Map.of(
        "starter", new BigDecimal("180.00"),
        "professional", new BigDecimal("300.00"),
        "enterprise", new BigDecimal("600.00")
    );

    /**
     * Get billing overview for agency.
     */
    @Transactional(readOnly = true)
    public BillingOverviewResponse getBillingOverview(UUID organizationId) {
        Agency agency = getAgencyByOrganization(organizationId);

        // Get current and recent billing
        LocalDate currentMonth = LocalDate.now().withDayOfMonth(1);
        List<AgencyBilling> recentBillings = billingRepository.findLatestByAgencyId(
                agency.getId(), PageRequest.of(0, 12));

        // Calculate totals for current year
        int currentYear = LocalDate.now().getYear();
        BigDecimal yearlyWholesale = billingRepository.sumWholesaleByAgencyAndYear(agency.getId(), currentYear);
        BigDecimal yearlyRetail = billingRepository.sumRetailByAgencyAndYear(agency.getId(), currentYear);
        BigDecimal yearlyMargin = billingRepository.sumMarginByAgencyAndYear(agency.getId(), currentYear);

        // Get clients and calculate projected
        List<AgencyClient> activeClients = clientRepository.findByAgencyId(agency.getId()).stream()
                .filter(AgencyClient::isActive)
                .toList();

        BigDecimal projectedWholesale = BigDecimal.ZERO;
        BigDecimal projectedRetail = BigDecimal.ZERO;

        for (AgencyClient client : activeClients) {
            BigDecimal wholesale = WHOLESALE_PRICES.getOrDefault(client.getPlanTier(), BigDecimal.ZERO);
            projectedWholesale = projectedWholesale.add(wholesale);

            if (client.getMonthlyFee() != null) {
                projectedRetail = projectedRetail.add(client.getMonthlyFee());
            } else {
                projectedRetail = projectedRetail.add(wholesale);
            }
        }

        BigDecimal projectedMargin = projectedRetail.subtract(projectedWholesale);

        // Map recent billings to response
        List<BillingOverviewResponse.MonthlyBilling> monthlyHistory = recentBillings.stream()
                .map(b -> BillingOverviewResponse.MonthlyBilling.builder()
                        .month(b.getBillingMonth())
                        .wholesale(b.getWholesaleAmount())
                        .retail(b.getRetailAmount())
                        .margin(b.getMarginAmount())
                        .status(b.getStatus())
                        .build())
                .toList();

        return BillingOverviewResponse.builder()
                .currentMonth(BillingOverviewResponse.CurrentMonthStats.builder()
                        .projectedWholesale(projectedWholesale)
                        .projectedRetail(projectedRetail)
                        .projectedMargin(projectedMargin)
                        .activeClients(activeClients.size())
                        .build())
                .yearToDate(BillingOverviewResponse.YearToDateStats.builder()
                        .totalWholesale(yearlyWholesale != null ? yearlyWholesale : BigDecimal.ZERO)
                        .totalRetail(yearlyRetail != null ? yearlyRetail : BigDecimal.ZERO)
                        .totalMargin(yearlyMargin != null ? yearlyMargin : BigDecimal.ZERO)
                        .build())
                .monthlyHistory(monthlyHistory)
                .wholesaleDiscount(agency.getWholesaleDiscount())
                .build();
    }

    /**
     * Get billing for a specific month.
     */
    @Transactional(readOnly = true)
    public AgencyBillingResponse getBilling(UUID organizationId, LocalDate billingMonth) {
        Agency agency = getAgencyByOrganization(organizationId);

        LocalDate normalizedMonth = billingMonth.withDayOfMonth(1);
        AgencyBilling billing = billingRepository.findByAgencyIdAndBillingMonth(agency.getId(), normalizedMonth)
                .orElseThrow(() -> new ResourceNotFoundException("AgencyBilling", "month", normalizedMonth.toString()));

        return mapToResponse(billing);
    }

    /**
     * List billing history.
     */
    @Transactional(readOnly = true)
    public Page<AgencyBillingResponse> listBillings(UUID organizationId, Pageable pageable) {
        Agency agency = getAgencyByOrganization(organizationId);

        Page<AgencyBilling> billings = billingRepository.findByAgencyIdOrderByBillingMonthDesc(
                agency.getId(), pageable);

        return billings.map(this::mapToResponse);
    }

    /**
     * Update client billing configuration.
     */
    @Transactional
    public AgencyClientResponse updateClientBilling(UUID organizationId, UUID clientId,
                                                     UpdateClientBillingRequest request) {
        Agency agency = getAgencyByOrganization(organizationId);

        AgencyClient client = clientRepository.findById(clientId)
                .orElseThrow(() -> new ResourceNotFoundException("Client", "id", clientId));

        if (!client.getAgency().getId().equals(agency.getId())) {
            throw new ForbiddenException("Client does not belong to this agency");
        }

        if (request.getMonthlyFee() != null) {
            // Validate minimum margin
            BigDecimal wholesale = WHOLESALE_PRICES.getOrDefault(client.getPlanTier(), BigDecimal.ZERO);
            if (request.getMonthlyFee().compareTo(wholesale) < 0) {
                throw new ValidationException("Monthly fee cannot be less than wholesale price: " + wholesale);
            }
            client.setMonthlyFee(request.getMonthlyFee());
        }

        if (request.getPlan() != null) {
            client.setPlanTier(request.getPlan());
        }

        client = clientRepository.save(client);

        auditService.logAsync("AgencyClient", clientId, "UPDATE_BILLING", null,
                Map.of("monthlyFee", client.getMonthlyFee().toString()));

        // Return mapped response
        long usedSeats = 0; // Would calculate from seat repository
        return AgencyClientResponse.builder()
                .id(client.getId())
                .name(client.getClientName())
                .plan(client.getPlanTier())
                .monthlyFee(client.getMonthlyFee())
                .status(client.getStatus())
                .build();
    }

    /**
     * Generate billing for a specific month (for testing/manual trigger).
     */
    @Transactional
    public AgencyBillingResponse generateMonthlyBilling(UUID organizationId, LocalDate billingMonth) {
        Agency agency = getAgencyByOrganization(organizationId);

        LocalDate normalizedMonth = billingMonth.withDayOfMonth(1);

        // Check if already generated
        if (billingRepository.existsByAgencyIdAndBillingMonth(agency.getId(), normalizedMonth)) {
            throw new ConflictException("Billing for this month already exists");
        }

        AgencyBilling billing = generateBillingForAgency(agency, normalizedMonth);
        return mapToResponse(billing);
    }

    /**
     * Scheduled job to generate monthly billing.
     */
    @Scheduled(cron = "0 0 0 1 * *") // First day of each month at midnight
    @Transactional
    public void generateAllMonthlyBillings() {
        LocalDate billingMonth = LocalDate.now().minusMonths(1).withDayOfMonth(1);
        log.info("Generating monthly billing for {}", billingMonth);

        List<Agency> agencies = agencyRepository.findAllVerified();
        int generated = 0;
        int errors = 0;

        for (Agency agency : agencies) {
            try {
                if (!billingRepository.existsByAgencyIdAndBillingMonth(agency.getId(), billingMonth)) {
                    generateBillingForAgency(agency, billingMonth);
                    generated++;
                }
            } catch (Exception e) {
                log.error("Failed to generate billing for agency {}: {}", agency.getId(), e.getMessage());
                errors++;
            }
        }

        log.info("Monthly billing generation completed: {} generated, {} errors", generated, errors);
    }

    /**
     * Scheduled job to mark overdue billings.
     */
    @Scheduled(cron = "0 0 6 * * *") // Every day at 6 AM
    @Transactional
    public void markOverdueBillings() {
        List<AgencyBilling> overdue = billingRepository.findOverdue(LocalDate.now());

        for (AgencyBilling billing : overdue) {
            billing.markOverdue();
            billingRepository.save(billing);
        }

        if (!overdue.isEmpty()) {
            log.info("Marked {} billings as overdue", overdue.size());
        }
    }

    // Helper methods

    private AgencyBilling generateBillingForAgency(Agency agency, LocalDate billingMonth) {
        List<AgencyClient> clients = clientRepository.findByAgencyId(agency.getId()).stream()
                .filter(c -> !c.isChurned())
                .toList();

        BigDecimal totalWholesale = BigDecimal.ZERO;
        BigDecimal totalRetail = BigDecimal.ZERO;
        List<Map<String, Object>> clientBreakdown = new ArrayList<>();

        for (AgencyClient client : clients) {
            BigDecimal wholesale = WHOLESALE_PRICES.getOrDefault(client.getPlanTier(), BigDecimal.ZERO);
            BigDecimal retail = client.getMonthlyFee() != null ? client.getMonthlyFee() : wholesale;
            BigDecimal margin = retail.subtract(wholesale);

            totalWholesale = totalWholesale.add(wholesale);
            totalRetail = totalRetail.add(retail);

            clientBreakdown.add(Map.of(
                    "clientId", client.getId().toString(),
                    "clientName", client.getClientName(),
                    "plan", client.getPlanTier(),
                    "wholesalePrice", wholesale,
                    "retailPrice", retail,
                    "margin", margin
            ));
        }

        BigDecimal totalMargin = totalRetail.subtract(totalWholesale);

        AgencyBilling billing = AgencyBilling.builder()
                .agency(agency)
                .billingMonth(billingMonth)
                .wholesaleAmount(totalWholesale)
                .retailAmount(totalRetail)
                .marginAmount(totalMargin)
                .clientBreakdown(Map.of("clients", clientBreakdown))
                .dueDate(billingMonth.plusMonths(1).plusDays(14))
                .build();

        billing = billingRepository.save(billing);

        auditService.logAsync("AgencyBilling", billing.getId(), "CREATE", null,
                Map.of("month", billingMonth.toString(), "wholesale", totalWholesale.toString()));

        log.info("Generated billing for agency {} month {}: wholesale={}, retail={}, margin={}",
                agency.getId(), billingMonth, totalWholesale, totalRetail, totalMargin);

        return billing;
    }

    private Agency getAgencyByOrganization(UUID organizationId) {
        return agencyRepository.findByOrganizationIdWithOrganization(organizationId)
                .orElseThrow(() -> new ResourceNotFoundException("Agency", "organizationId", organizationId));
    }

    private AgencyBillingResponse mapToResponse(AgencyBilling billing) {
        List<AgencyBillingResponse.ClientBilling> clientBillings = new ArrayList<>();

        if (billing.getClientBreakdown() != null && billing.getClientBreakdown().containsKey("clients")) {
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> clients = (List<Map<String, Object>>) billing.getClientBreakdown().get("clients");
            for (Map<String, Object> client : clients) {
                clientBillings.add(AgencyBillingResponse.ClientBilling.builder()
                        .clientId(UUID.fromString((String) client.get("clientId")))
                        .clientName((String) client.get("clientName"))
                        .plan((String) client.get("plan"))
                        .wholesalePrice(new BigDecimal(client.get("wholesalePrice").toString()))
                        .retailPrice(new BigDecimal(client.get("retailPrice").toString()))
                        .margin(new BigDecimal(client.get("margin").toString()))
                        .build());
            }
        }

        return AgencyBillingResponse.builder()
                .id(billing.getId())
                .billingMonth(billing.getBillingMonth())
                .wholesaleAmount(billing.getWholesaleAmount())
                .retailAmount(billing.getRetailAmount())
                .marginAmount(billing.getMarginAmount())
                .marginPercent(billing.getMarginPercentage())
                .status(billing.getStatus())
                .dueDate(billing.getDueDate())
                .paidAt(billing.getPaidAt())
                .stripeInvoiceId(billing.getStripeInvoiceId())
                .clientBreakdown(clientBillings)
                .notes(billing.getNotes())
                .createdAt(billing.getCreatedAt())
                .build();
    }

    /**
     * Response DTO for billing overview.
     */
    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class BillingOverviewResponse {
        private CurrentMonthStats currentMonth;
        private YearToDateStats yearToDate;
        private List<MonthlyBilling> monthlyHistory;
        private BigDecimal wholesaleDiscount;

        @lombok.Data
        @lombok.Builder
        @lombok.NoArgsConstructor
        @lombok.AllArgsConstructor
        public static class CurrentMonthStats {
            private BigDecimal projectedWholesale;
            private BigDecimal projectedRetail;
            private BigDecimal projectedMargin;
            private Integer activeClients;
        }

        @lombok.Data
        @lombok.Builder
        @lombok.NoArgsConstructor
        @lombok.AllArgsConstructor
        public static class YearToDateStats {
            private BigDecimal totalWholesale;
            private BigDecimal totalRetail;
            private BigDecimal totalMargin;
        }

        @lombok.Data
        @lombok.Builder
        @lombok.NoArgsConstructor
        @lombok.AllArgsConstructor
        public static class MonthlyBilling {
            private LocalDate month;
            private BigDecimal wholesale;
            private BigDecimal retail;
            private BigDecimal margin;
            private String status;
        }
    }

    /**
     * Request DTO for updating client billing.
     */
    @lombok.Data
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class UpdateClientBillingRequest {
        private BigDecimal monthlyFee;
        private String plan;
    }
}
