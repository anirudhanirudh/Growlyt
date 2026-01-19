package com.growlyt.module.sales.service;

import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.repository.OrganizationRepository;
import com.growlyt.module.sales.dto.*;
import com.growlyt.module.sales.entity.*;
import com.growlyt.module.sales.mapper.SalesComplianceMapper;
import com.growlyt.module.sales.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;

/**
 * Service for Sales Compliance management including DNC, TCPA, and consent tracking.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SalesComplianceService {

    private final SalesComplianceRepository complianceRepository;
    private final SalesLeadRepository leadRepository;
    private final OrganizationRepository organizationRepository;
    private final SalesComplianceMapper mapper;

    // ==================== Compliance Checking ====================

    @Transactional(readOnly = true)
    public ComplianceCheckResponse checkCompliance(String phone, String email, UUID orgId) {
        log.info("Checking compliance for phone: {}, email: {}", phone, email);

        SalesCompliance phoneCompliance = null;
        SalesCompliance emailCompliance = null;

        if (phone != null) {
            phoneCompliance = complianceRepository
                    .findByOrganizationIdAndPhone(orgId, phone)
                    .orElse(null);
        }

        if (email != null) {
            emailCompliance = complianceRepository
                    .findByOrganizationIdAndEmail(orgId, email)
                    .orElse(null);
        }

        return mapper.toComplianceCheck(phone, email, phoneCompliance, emailCompliance);
    }

    @Transactional(readOnly = true)
    public ComplianceCheckResponse checkLeadCompliance(UUID leadId, UUID orgId) {
        SalesLead lead = leadRepository.findById(leadId)
                .filter(l -> l.getOrganization().getId().equals(orgId))
                .orElseThrow(() -> new IllegalArgumentException("Lead not found: " + leadId));

        return checkCompliance(lead.getPhone(), lead.getEmail(), orgId);
    }

    @Transactional(readOnly = true)
    public boolean canCall(String phone, UUID orgId) {
        if (phone == null) return false;
        return !complianceRepository.isPhoneOnDnc(orgId, phone);
    }

    @Transactional(readOnly = true)
    public boolean canEmail(String email, UUID orgId) {
        if (email == null) return false;
        return !complianceRepository.isEmailOnDnc(orgId, email);
    }

    @Transactional(readOnly = true)
    public boolean canSms(String phone, UUID orgId) {
        return canCall(phone, orgId);
    }

    // ==================== DNC Management ====================

    @Transactional
    public void addToDnc(AddToDncRequest request, UUID orgId) {
        log.info("Adding to DNC - phone: {}, email: {}", request.getPhone(), request.getEmail());

        Organization org = organizationRepository.findById(orgId)
                .orElseThrow(() -> new IllegalArgumentException("Organization not found: " + orgId));

        // Handle phone DNC
        if (request.getPhone() != null) {
            Optional<SalesCompliance> existing = complianceRepository
                    .findByOrganizationIdAndPhone(orgId, request.getPhone());

            SalesCompliance compliance;
            if (existing.isPresent()) {
                compliance = existing.get();
                compliance.addToDncPhone(request.getSource());
            } else {
                compliance = SalesCompliance.builder()
                        .organization(org)
                        .phone(request.getPhone())
                        .dncPhone(true)
                        .dncPhoneAddedAt(Instant.now())
                        .dncPhoneSource(request.getSource())
                        .build();
            }
            complianceRepository.save(compliance);

            // Update associated leads
            updateLeadComplianceStatus("PHONE", request.getPhone(), orgId, true);
        }

        // Handle email DNC
        if (request.getEmail() != null) {
            Optional<SalesCompliance> existing = complianceRepository
                    .findByOrganizationIdAndEmail(orgId, request.getEmail());

            SalesCompliance compliance;
            if (existing.isPresent()) {
                compliance = existing.get();
                compliance.addToDncEmail(request.getSource());
            } else {
                compliance = SalesCompliance.builder()
                        .organization(org)
                        .email(request.getEmail())
                        .dncEmail(true)
                        .dncEmailAddedAt(Instant.now())
                        .dncEmailSource(request.getSource())
                        .build();
            }
            complianceRepository.save(compliance);

            // Update associated leads
            updateLeadComplianceStatus("EMAIL", request.getEmail(), orgId, true);
        }

        log.info("Added to DNC successfully");
    }

    @Transactional
    public void removeFromDnc(String phone, String email, UUID orgId) {
        log.info("Removing from DNC - phone: {}, email: {}", phone, email);

        if (phone != null) {
            complianceRepository.findByOrganizationIdAndPhone(orgId, phone)
                    .ifPresent(compliance -> {
                        compliance.setDncPhone(false);
                        compliance.setDncPhoneAddedAt(null);
                        compliance.setDncPhoneSource(null);
                        complianceRepository.save(compliance);
                    });
        }

        if (email != null) {
            complianceRepository.findByOrganizationIdAndEmail(orgId, email)
                    .ifPresent(compliance -> {
                        compliance.setDncEmail(false);
                        compliance.setDncEmailAddedAt(null);
                        compliance.setDncEmailSource(null);
                        complianceRepository.save(compliance);
                    });
        }

        log.info("Removed from DNC successfully");
    }

    @Transactional(readOnly = true)
    public Page<SalesComplianceResponse> getPhoneDncList(UUID orgId, Pageable pageable) {
        Page<SalesCompliance> page = complianceRepository.findPhoneDncList(orgId, pageable);
        return page.map(mapper::toResponse);
    }

    @Transactional(readOnly = true)
    public Page<SalesComplianceResponse> getEmailDncList(UUID orgId, Pageable pageable) {
        Page<SalesCompliance> page = complianceRepository.findEmailDncList(orgId, pageable);
        return page.map(mapper::toResponse);
    }

    @Transactional
    public void bulkAddToDnc(List<AddToDncRequest> requests, UUID orgId) {
        log.info("Bulk adding {} entries to DNC", requests.size());

        for (AddToDncRequest request : requests) {
            try {
                addToDnc(request, orgId);
            } catch (Exception e) {
                log.error("Failed to add to DNC: phone={}, email={}", request.getPhone(), request.getEmail(), e);
            }
        }
    }

    // ==================== Consent Management ====================

    @Transactional
    public void recordCallConsent(String phone, boolean consent, UUID orgId) {
        log.info("Recording call consent for phone: {}, consent: {}", phone, consent);

        Organization org = organizationRepository.findById(orgId)
                .orElseThrow(() -> new IllegalArgumentException("Organization not found: " + orgId));

        SalesCompliance compliance = complianceRepository.findByOrganizationIdAndPhone(orgId, phone)
                .orElseGet(() -> SalesCompliance.builder()
                        .organization(org)
                        .phone(phone)
                        .build());

        compliance.recordCallConsent(consent);
        complianceRepository.save(compliance);
    }

    @Transactional
    public void recordSmsConsent(String phone, boolean consent, UUID orgId) {
        log.info("Recording SMS consent for phone: {}, consent: {}", phone, consent);

        Organization org = organizationRepository.findById(orgId)
                .orElseThrow(() -> new IllegalArgumentException("Organization not found: " + orgId));

        SalesCompliance compliance = complianceRepository.findByOrganizationIdAndPhone(orgId, phone)
                .orElseGet(() -> SalesCompliance.builder()
                        .organization(org)
                        .phone(phone)
                        .build());

        compliance.recordSmsConsent(consent);
        complianceRepository.save(compliance);
    }

    @Transactional
    public void recordEmailConsent(String email, boolean consent, UUID orgId) {
        log.info("Recording email consent for email: {}, consent: {}", email, consent);

        Organization org = organizationRepository.findById(orgId)
                .orElseThrow(() -> new IllegalArgumentException("Organization not found: " + orgId));

        SalesCompliance compliance = complianceRepository.findByOrganizationIdAndEmail(orgId, email)
                .orElseGet(() -> SalesCompliance.builder()
                        .organization(org)
                        .email(email)
                        .build());

        compliance.recordEmailConsent(consent);
        complianceRepository.save(compliance);
    }

    @Transactional
    public void recordTcpaConsent(String phone, boolean consent, String consentText, UUID orgId) {
        log.info("Recording TCPA consent for phone: {}, consent: {}", phone, consent);

        Organization org = organizationRepository.findById(orgId)
                .orElseThrow(() -> new IllegalArgumentException("Organization not found: " + orgId));

        SalesCompliance compliance = complianceRepository.findByOrganizationIdAndPhone(orgId, phone)
                .orElseGet(() -> SalesCompliance.builder()
                        .organization(org)
                        .phone(phone)
                        .build());

        compliance.recordTcpaConsent(consent, consentText);
        complianceRepository.save(compliance);
    }

    // ==================== Compliance Reports ====================

    @Transactional(readOnly = true)
    public Map<String, Object> getComplianceStats(UUID orgId) {
        Map<String, Object> stats = new HashMap<>();

        long phoneDnc = complianceRepository.countPhoneDnc(orgId);
        long emailDnc = complianceRepository.countEmailDnc(orgId);

        stats.put("phoneDnc", phoneDnc);
        stats.put("emailDnc", emailDnc);
        stats.put("totalDnc", phoneDnc + emailDnc);

        return stats;
    }

    // ==================== Helper Methods ====================

    private void updateLeadComplianceStatus(String contactType, String contactValue, UUID orgId, boolean restricted) {
        List<SalesLead> leads;
        if ("PHONE".equals(contactType)) {
            leads = leadRepository.findByOrganizationIdAndPhone(orgId, contactValue);
        } else if ("EMAIL".equals(contactType)) {
            leads = leadRepository.findByOrganizationIdAndEmail(orgId, contactValue);
        } else {
            return;
        }

        for (SalesLead lead : leads) {
            if (restricted) {
                lead.setStatus(SalesLeadStatus.DO_NOT_CONTACT.name());
                lead.setStatusChangedAt(Instant.now());
            }
            leadRepository.save(lead);
        }
    }
}
