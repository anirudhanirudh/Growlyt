package com.growlyt.module.sales.service;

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
 * Service for Sales Compliance management including DNC, TCPA, GDPR, and CAN-SPAM compliance.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SalesComplianceService {

    private final SalesComplianceRepository complianceRepository;
    private final SalesLeadRepository leadRepository;
    private final SalesComplianceMapper mapper;

    // ==================== Compliance Checking ====================

    @Transactional(readOnly = true)
    public ComplianceCheckResponse checkCompliance(String phone, String email, Long orgId) {
        log.info("Checking compliance for phone: {}, email: {}", phone, email);

        SalesCompliance phoneCompliance = null;
        SalesCompliance emailCompliance = null;

        if (phone != null) {
            phoneCompliance = complianceRepository
                    .findByOrganizationIdAndContactTypeAndContactValue(orgId, "PHONE", phone)
                    .orElse(null);
        }

        if (email != null) {
            emailCompliance = complianceRepository
                    .findByOrganizationIdAndContactTypeAndContactValue(orgId, "EMAIL", email)
                    .orElse(null);
        }

        return mapper.toComplianceCheck(phone, email, phoneCompliance, emailCompliance);
    }

    @Transactional(readOnly = true)
    public ComplianceCheckResponse checkLeadCompliance(Long leadId, Long orgId) {
        SalesLead lead = leadRepository.findById(leadId)
                .filter(l -> l.getOrganizationId().equals(orgId))
                .orElseThrow(() -> new IllegalArgumentException("Lead not found: " + leadId));

        return checkCompliance(lead.getPhone(), lead.getEmail(), orgId);
    }

    @Transactional(readOnly = true)
    public boolean canCall(String phone, Long orgId) {
        if (phone == null) return false;

        Optional<SalesCompliance> compliance = complianceRepository
                .findByOrganizationIdAndContactTypeAndContactValue(orgId, "PHONE", phone);

        if (compliance.isEmpty()) return true;

        SalesCompliance record = compliance.get();
        return !Boolean.TRUE.equals(record.getDncListed()) &&
               !Boolean.TRUE.equals(record.getOptedOut()) &&
               Boolean.TRUE.equals(record.getTcpaCompliant());
    }

    @Transactional(readOnly = true)
    public boolean canEmail(String email, Long orgId) {
        if (email == null) return false;

        Optional<SalesCompliance> compliance = complianceRepository
                .findByOrganizationIdAndContactTypeAndContactValue(orgId, "EMAIL", email);

        if (compliance.isEmpty()) return true;

        SalesCompliance record = compliance.get();
        return !Boolean.TRUE.equals(record.getDncListed()) &&
               !Boolean.TRUE.equals(record.getOptedOut()) &&
               Boolean.TRUE.equals(record.getCanSpamCompliant()) &&
               Boolean.TRUE.equals(record.getGdprCompliant());
    }

    @Transactional(readOnly = true)
    public boolean canSms(String phone, Long orgId) {
        // SMS follows same rules as calls
        return canCall(phone, orgId);
    }

    // ==================== DNC Management ====================

    @Transactional
    public void addToDnc(AddToDncRequest request, Long orgId) {
        log.info("Adding to DNC: {} = {}", request.getType(), request.getValue());

        // Check if already exists
        Optional<SalesCompliance> existing = complianceRepository
                .findByOrganizationIdAndContactTypeAndContactValue(orgId, request.getType(), request.getValue());

        SalesCompliance compliance;
        if (existing.isPresent()) {
            compliance = existing.get();
            compliance.setDncListed(true);
            compliance.setDncAddedAt(Instant.now());
            compliance.setDncReason(request.getReason());
            compliance.setDncSource(request.getSource());
        } else {
            compliance = SalesCompliance.builder()
                    .organizationId(orgId)
                    .contactType(request.getType())
                    .contactValue(request.getValue())
                    .dncListed(true)
                    .dncAddedAt(Instant.now())
                    .dncReason(request.getReason())
                    .dncSource(request.getSource())
                    .tcpaCompliant(true)
                    .canSpamCompliant(true)
                    .gdprCompliant(true)
                    .build();
        }

        complianceRepository.save(compliance);

        // Update associated lead if any
        updateLeadComplianceStatus(request.getType(), request.getValue(), orgId, true);

        log.info("Added to DNC: {} = {}", request.getType(), request.getValue());
    }

    @Transactional
    public void removeFromDnc(String type, String value, Long orgId) {
        log.info("Removing from DNC: {} = {}", type, value);

        complianceRepository.findByOrganizationIdAndContactTypeAndContactValue(orgId, type, value)
                .ifPresent(compliance -> {
                    compliance.setDncListed(false);
                    compliance.setDncAddedAt(null);
                    compliance.setDncReason(null);
                    complianceRepository.save(compliance);
                });

        // Update associated lead if any
        updateLeadComplianceStatus(type, value, orgId, false);

        log.info("Removed from DNC: {} = {}", type, value);
    }

    @Transactional(readOnly = true)
    public Page<SalesComplianceMapper.SalesComplianceResponse> getDncList(Long orgId, String type, Pageable pageable) {
        Page<SalesCompliance> page;
        if (type != null) {
            page = complianceRepository.findDncByType(orgId, type, pageable);
        } else {
            page = complianceRepository.findAllDnc(orgId, pageable);
        }
        return page.map(mapper::toResponse);
    }

    @Transactional
    public void bulkAddToDnc(List<AddToDncRequest> requests, Long orgId) {
        log.info("Bulk adding {} entries to DNC", requests.size());

        for (AddToDncRequest request : requests) {
            try {
                addToDnc(request, orgId);
            } catch (Exception e) {
                log.error("Failed to add to DNC: {} = {}", request.getType(), request.getValue(), e);
            }
        }
    }

    // ==================== Consent Management ====================

    @Transactional
    public void recordConsent(RecordConsentRequest request, Long orgId) {
        log.info("Recording consent for: {} = {}", request.getContactType(), request.getContactValue());

        Optional<SalesCompliance> existing = complianceRepository
                .findByOrganizationIdAndContactTypeAndContactValue(
                        orgId, request.getContactType(), request.getContactValue());

        SalesCompliance compliance;
        if (existing.isPresent()) {
            compliance = existing.get();
        } else {
            compliance = SalesCompliance.builder()
                    .organizationId(orgId)
                    .contactType(request.getContactType())
                    .contactValue(request.getContactValue())
                    .build();
        }

        compliance.setConsentGiven(request.getConsentGiven());
        compliance.setConsentType(request.getConsentType());
        compliance.setConsentTimestamp(Instant.now());
        compliance.setConsentSource(request.getConsentSource());
        compliance.setConsentText(request.getConsentText());
        compliance.setConsentIpAddress(request.getIpAddress());

        // Update regulatory compliance flags based on consent
        if (Boolean.TRUE.equals(request.getConsentGiven())) {
            if ("PHONE".equals(request.getContactType())) {
                compliance.setTcpaCompliant(true);
            }
            if ("EMAIL".equals(request.getContactType())) {
                compliance.setCanSpamCompliant(true);
                compliance.setGdprCompliant(true);
            }
        }

        complianceRepository.save(compliance);

        // Link to lead if provided
        if (request.getLeadId() != null) {
            leadRepository.findById(request.getLeadId()).ifPresent(lead -> {
                compliance.setSalesLead(lead);
                complianceRepository.save(compliance);
            });
        }

        log.info("Consent recorded for: {} = {}", request.getContactType(), request.getContactValue());
    }

    @Transactional
    public void revokeConsent(String contactType, String contactValue, String channel, Long orgId) {
        log.info("Revoking consent for: {} = {}", contactType, contactValue);

        complianceRepository.findByOrganizationIdAndContactTypeAndContactValue(orgId, contactType, contactValue)
                .ifPresent(compliance -> {
                    compliance.setConsentGiven(false);
                    compliance.setOptedOut(true);
                    compliance.setOptOutAt(Instant.now());
                    compliance.setOptOutChannel(channel);
                    complianceRepository.save(compliance);
                });

        updateLeadComplianceStatus(contactType, contactValue, orgId, true);

        log.info("Consent revoked for: {} = {}", contactType, contactValue);
    }

    // ==================== Regulatory Compliance ====================

    @Transactional
    public void markTcpaCompliant(String phone, boolean compliant, Long orgId) {
        complianceRepository.findByOrganizationIdAndContactTypeAndContactValue(orgId, "PHONE", phone)
                .ifPresentOrElse(
                        compliance -> {
                            compliance.setTcpaCompliant(compliant);
                            complianceRepository.save(compliance);
                        },
                        () -> {
                            SalesCompliance newCompliance = SalesCompliance.builder()
                                    .organizationId(orgId)
                                    .contactType("PHONE")
                                    .contactValue(phone)
                                    .tcpaCompliant(compliant)
                                    .build();
                            complianceRepository.save(newCompliance);
                        }
                );
    }

    @Transactional
    public void markGdprCompliant(String email, boolean compliant, Long orgId) {
        complianceRepository.findByOrganizationIdAndContactTypeAndContactValue(orgId, "EMAIL", email)
                .ifPresentOrElse(
                        compliance -> {
                            compliance.setGdprCompliant(compliant);
                            complianceRepository.save(compliance);
                        },
                        () -> {
                            SalesCompliance newCompliance = SalesCompliance.builder()
                                    .organizationId(orgId)
                                    .contactType("EMAIL")
                                    .contactValue(email)
                                    .gdprCompliant(compliant)
                                    .build();
                            complianceRepository.save(newCompliance);
                        }
                );
    }

    // ==================== Contact Attempt Tracking ====================

    @Transactional
    public void recordContactAttempt(String contactType, String contactValue, Long orgId) {
        complianceRepository.findByOrganizationIdAndContactTypeAndContactValue(orgId, contactType, contactValue)
                .ifPresentOrElse(
                        compliance -> {
                            compliance.setLastContactAttempt(Instant.now());
                            compliance.setContactAttemptCount(
                                    compliance.getContactAttemptCount() != null ?
                                            compliance.getContactAttemptCount() + 1 : 1);
                            complianceRepository.save(compliance);
                        },
                        () -> {
                            SalesCompliance newCompliance = SalesCompliance.builder()
                                    .organizationId(orgId)
                                    .contactType(contactType)
                                    .contactValue(contactValue)
                                    .lastContactAttempt(Instant.now())
                                    .contactAttemptCount(1)
                                    .tcpaCompliant(true)
                                    .canSpamCompliant(true)
                                    .gdprCompliant(true)
                                    .build();
                            complianceRepository.save(newCompliance);
                        }
                );
    }

    // ==================== Compliance Reports ====================

    @Transactional(readOnly = true)
    public Map<String, Object> getComplianceStats(Long orgId) {
        Map<String, Object> stats = new HashMap<>();

        long totalDnc = complianceRepository.countDnc(orgId);
        long phoneDnc = complianceRepository.countDncByType(orgId, "PHONE");
        long emailDnc = complianceRepository.countDncByType(orgId, "EMAIL");
        long totalOptOuts = complianceRepository.countOptOuts(orgId);
        long totalWithConsent = complianceRepository.countWithConsent(orgId);

        stats.put("totalDnc", totalDnc);
        stats.put("phoneDnc", phoneDnc);
        stats.put("emailSuppression", emailDnc);
        stats.put("totalOptOuts", totalOptOuts);
        stats.put("totalWithConsent", totalWithConsent);

        return stats;
    }

    // ==================== Helper Methods ====================

    private void updateLeadComplianceStatus(String contactType, String contactValue, Long orgId, boolean restricted) {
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
