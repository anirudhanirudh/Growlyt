package com.growlyt.module.lead.service;

import com.growlyt.common.exception.ConflictException;
import com.growlyt.common.exception.ResourceNotFoundException;
import com.growlyt.module.lead.dto.*;
import com.growlyt.module.lead.entity.*;
import com.growlyt.module.lead.repository.*;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.*;

/**
 * Service for lead management operations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class LeadService {

    private final LeadRepository leadRepository;
    private final LeadActivityRepository activityRepository;
    private final LeadNoteRepository noteRepository;
    private final LeadScoringService scoringService;

    /**
     * Create a new lead.
     */
    @Transactional
    public LeadResponse createLead(CreateLeadRequest request, UUID organizationId) {
        log.info("Creating lead with email {} for org {}", request.getEmail(), organizationId);

        // Check for duplicate
        if (leadRepository.existsByOrganizationIdAndEmail(organizationId, request.getEmail().toLowerCase())) {
            throw new ConflictException("Lead with email " + request.getEmail() + " already exists");
        }

        Lead lead = Lead.builder()
                .organizationId(organizationId)
                .email(request.getEmail().toLowerCase())
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .phone(request.getPhone())
                .company(request.getCompany())
                .jobTitle(request.getJobTitle())
                .city(request.getCity())
                .state(request.getState())
                .country(request.getCountry())
                .timezone(request.getTimezone())
                .sourceType(request.getSourceType() != null ? request.getSourceType() : LeadSourceType.OTHER)
                .sourceDetail(request.getSourceDetail())
                .sourceUrl(request.getSourceUrl())
                .utmSource(request.getUtmSource())
                .utmMedium(request.getUtmMedium())
                .utmCampaign(request.getUtmCampaign())
                .utmContent(request.getUtmContent())
                .utmTerm(request.getUtmTerm())
                .referrerUrl(request.getReferrerUrl())
                .status(request.getStatus() != null ? request.getStatus() : LeadStatus.NEW)
                .assignedTo(request.getAssignedTo())
                .assignedAt(request.getAssignedTo() != null ? Instant.now() : null)
                .tags(request.getTags() != null ? request.getTags() : new ArrayList<>())
                .customFields(request.getCustomFields() != null ? request.getCustomFields() : new HashMap<>())
                .score(0)
                .temperature(LeadTemperature.COLD)
                .build();

        lead = leadRepository.save(lead);

        // Record activity
        recordActivity(lead.getId(), organizationId, LeadActivity.TYPE_STATUS_CHANGE,
                Map.of("status", LeadStatus.NEW.name()), null);

        // Enroll in nurture sequence if specified
        if (request.getNurtureSequenceId() != null) {
            // This will be handled by NurtureService
            log.info("Lead {} should be enrolled in sequence {}", lead.getId(), request.getNurtureSequenceId());
        }

        log.info("Created lead {} with email {}", lead.getId(), lead.getEmail());
        return LeadResponse.from(lead);
    }

    /**
     * Get lead by ID.
     */
    @Transactional(readOnly = true)
    public LeadResponse getLead(UUID leadId, UUID organizationId) {
        Lead lead = findLeadByIdAndOrg(leadId, organizationId);
        LeadResponse response = LeadResponse.from(lead);

        // Add stats
        long pageViews = activityRepository.countPageViews(leadId);
        long formSubmissions = activityRepository.countFormSubmissions(leadId);
        long emailsOpened = activityRepository.countEmailOpens(leadId);
        long emailsClicked = activityRepository.countEmailClicks(leadId);
        long daysAsLead = ChronoUnit.DAYS.between(lead.getCreatedAt(), Instant.now());

        response.setStats(LeadResponse.StatsDto.builder()
                .pageViews(pageViews)
                .formSubmissions(formSubmissions)
                .emailsOpened(emailsOpened)
                .emailsClicked(emailsClicked)
                .daysAsLead(daysAsLead)
                .build());

        return response;
    }

    /**
     * Update lead.
     */
    @Transactional
    public LeadResponse updateLead(UUID leadId, UpdateLeadRequest request, UUID organizationId) {
        Lead lead = findLeadByIdAndOrg(leadId, organizationId);

        // Update fields if provided
        if (request.getEmail() != null && !request.getEmail().equalsIgnoreCase(lead.getEmail())) {
            // Check for duplicate
            if (leadRepository.existsByOrganizationIdAndEmail(organizationId, request.getEmail().toLowerCase())) {
                throw new ConflictException("Lead with email " + request.getEmail() + " already exists");
            }
            lead.setEmail(request.getEmail().toLowerCase());
        }

        if (request.getFirstName() != null) lead.setFirstName(request.getFirstName());
        if (request.getLastName() != null) lead.setLastName(request.getLastName());
        if (request.getPhone() != null) lead.setPhone(request.getPhone());
        if (request.getCompany() != null) lead.setCompany(request.getCompany());
        if (request.getJobTitle() != null) lead.setJobTitle(request.getJobTitle());
        if (request.getCity() != null) lead.setCity(request.getCity());
        if (request.getState() != null) lead.setState(request.getState());
        if (request.getCountry() != null) lead.setCountry(request.getCountry());
        if (request.getTimezone() != null) lead.setTimezone(request.getTimezone());
        if (request.getTags() != null) lead.setTags(request.getTags());

        if (request.getCustomFields() != null) {
            Map<String, Object> customFields = lead.getCustomFields();
            if (customFields == null) customFields = new HashMap<>();
            customFields.putAll(request.getCustomFields());
            lead.setCustomFields(customFields);
        }

        // Handle status change
        if (request.getStatus() != null && request.getStatus() != lead.getStatus()) {
            LeadStatus oldStatus = lead.getStatus();
            lead.setStatus(request.getStatus());
            lead.setStatusChangedAt(Instant.now());

            recordActivity(leadId, organizationId, LeadActivity.TYPE_STATUS_CHANGE,
                    Map.of("oldStatus", oldStatus.name(), "newStatus", request.getStatus().name()), null);
        }

        // Handle assignment change
        if (request.getAssignedTo() != null && !request.getAssignedTo().equals(lead.getAssignedTo())) {
            lead.setAssignedTo(request.getAssignedTo());
            lead.setAssignedAt(Instant.now());

            recordActivity(leadId, organizationId, LeadActivity.TYPE_ASSIGNED,
                    Map.of("assignedTo", request.getAssignedTo().toString()), null);
        }

        lead = leadRepository.save(lead);
        log.info("Updated lead {}", leadId);
        return LeadResponse.from(lead);
    }

    /**
     * Delete lead.
     */
    @Transactional
    public void deleteLead(UUID leadId, UUID organizationId) {
        Lead lead = findLeadByIdAndOrg(leadId, organizationId);
        leadRepository.delete(lead);
        log.info("Deleted lead {}", leadId);
    }

    /**
     * List leads with filtering.
     */
    @Transactional(readOnly = true)
    public Page<LeadListResponse> listLeads(UUID organizationId, String search, LeadTemperature temperature,
                                             LeadStatus status, UUID assignedTo, String tag,
                                             Pageable pageable) {

        Specification<Lead> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            predicates.add(cb.equal(root.get("organizationId"), organizationId));

            if (search != null && !search.isBlank()) {
                String searchLower = "%" + search.toLowerCase() + "%";
                predicates.add(cb.or(
                        cb.like(cb.lower(root.get("email")), searchLower),
                        cb.like(cb.lower(root.get("firstName")), searchLower),
                        cb.like(cb.lower(root.get("lastName")), searchLower),
                        cb.like(cb.lower(root.get("company")), searchLower)
                ));
            }

            if (temperature != null) {
                predicates.add(cb.equal(root.get("temperature"), temperature));
            }

            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }

            if (assignedTo != null) {
                predicates.add(cb.equal(root.get("assignedTo"), assignedTo));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        Page<Lead> leads = leadRepository.findAll(spec, pageable);
        return leads.map(LeadListResponse::from);
    }

    /**
     * Get lead statistics.
     */
    @Transactional(readOnly = true)
    public LeadStatsResponse getLeadStats(UUID organizationId) {
        long total = leadRepository.countByOrganizationId(organizationId);
        long hot = leadRepository.countByOrganizationIdAndTemperature(organizationId, LeadTemperature.HOT);
        long warm = leadRepository.countByOrganizationIdAndTemperature(organizationId, LeadTemperature.WARM);
        long cold = leadRepository.countByOrganizationIdAndTemperature(organizationId, LeadTemperature.COLD);

        Instant weekAgo = Instant.now().minus(7, ChronoUnit.DAYS);
        long newThisWeek = leadRepository.countNewLeadsAfter(organizationId, weekAgo);

        // Count unassigned leads
        long unassigned = leadRepository.findByOrganizationIdAndAssignedToIsNull(organizationId,
                PageRequest.of(0, 1)).getTotalElements();

        return LeadStatsResponse.builder()
                .total(total)
                .hot(hot)
                .warm(warm)
                .cold(cold)
                .newThisWeek(newThisWeek)
                .unassigned(unassigned)
                .build();
    }

    /**
     * Get lead activities.
     */
    @Transactional(readOnly = true)
    public Page<LeadActivityResponse> getLeadActivities(UUID leadId, UUID organizationId, Pageable pageable) {
        // Verify lead exists
        findLeadByIdAndOrg(leadId, organizationId);

        Page<LeadActivity> activities = activityRepository.findByLeadIdOrderByCreatedAtDesc(leadId, pageable);
        return activities.map(LeadActivityResponse::from);
    }

    /**
     * Get lead notes.
     */
    @Transactional(readOnly = true)
    public List<LeadNoteResponse> getLeadNotes(UUID leadId, UUID organizationId, UUID userId) {
        // Verify lead exists
        findLeadByIdAndOrg(leadId, organizationId);

        List<LeadNote> notes = noteRepository.findVisibleByLeadAndUser(leadId, userId);
        return notes.stream().map(LeadNoteResponse::from).toList();
    }

    /**
     * Create lead note.
     */
    @Transactional
    public LeadNoteResponse createNote(UUID leadId, UUID organizationId, UUID userId, CreateLeadNoteRequest request) {
        // Verify lead exists
        findLeadByIdAndOrg(leadId, organizationId);

        LeadNote note = LeadNote.builder()
                .leadId(leadId)
                .organizationId(organizationId)
                .userId(userId)
                .content(request.getContent())
                .isPrivate(request.getIsPrivate() != null ? request.getIsPrivate() : false)
                .mentionedUserIds(request.getMentionedUserIds() != null ? request.getMentionedUserIds() : new ArrayList<>())
                .build();

        note = noteRepository.save(note);

        // Record activity
        recordActivity(leadId, organizationId, LeadActivity.TYPE_NOTE_ADDED,
                Map.of("noteId", note.getId().toString()), null);

        log.info("Created note {} for lead {}", note.getId(), leadId);
        return LeadNoteResponse.from(note);
    }

    /**
     * Add tag to lead.
     */
    @Transactional
    public LeadResponse addTag(UUID leadId, UUID organizationId, String tag) {
        Lead lead = findLeadByIdAndOrg(leadId, organizationId);
        lead.addTag(tag);
        lead = leadRepository.save(lead);

        recordActivity(leadId, organizationId, LeadActivity.TYPE_TAG_ADDED,
                Map.of("tag", tag), null);

        return LeadResponse.from(lead);
    }

    /**
     * Remove tag from lead.
     */
    @Transactional
    public LeadResponse removeTag(UUID leadId, UUID organizationId, String tag) {
        Lead lead = findLeadByIdAndOrg(leadId, organizationId);
        lead.removeTag(tag);
        lead = leadRepository.save(lead);

        recordActivity(leadId, organizationId, LeadActivity.TYPE_TAG_REMOVED,
                Map.of("tag", tag), null);

        return LeadResponse.from(lead);
    }

    /**
     * Update lead status.
     */
    @Transactional
    public LeadResponse updateStatus(UUID leadId, UUID organizationId, LeadStatus newStatus) {
        Lead lead = findLeadByIdAndOrg(leadId, organizationId);
        LeadStatus oldStatus = lead.getStatus();

        if (oldStatus != newStatus) {
            lead.setStatus(newStatus);
            lead.setStatusChangedAt(Instant.now());

            if (newStatus == LeadStatus.WON) {
                lead.setConvertedAt(Instant.now());
            }

            lead = leadRepository.save(lead);

            recordActivity(leadId, organizationId, LeadActivity.TYPE_STATUS_CHANGE,
                    Map.of("oldStatus", oldStatus.name(), "newStatus", newStatus.name()), null);
        }

        return LeadResponse.from(lead);
    }

    /**
     * Assign lead to user.
     */
    @Transactional
    public LeadResponse assignLead(UUID leadId, UUID organizationId, UUID userId) {
        Lead lead = findLeadByIdAndOrg(leadId, organizationId);

        lead.setAssignedTo(userId);
        lead.setAssignedAt(Instant.now());
        lead = leadRepository.save(lead);

        recordActivity(leadId, organizationId, LeadActivity.TYPE_ASSIGNED,
                Map.of("assignedTo", userId.toString()), null);

        return LeadResponse.from(lead);
    }

    /**
     * Find or create lead by email.
     */
    @Transactional
    public Lead findOrCreateLead(UUID organizationId, String email, Map<String, Object> data) {
        Optional<Lead> existing = leadRepository.findByOrganizationIdAndEmail(organizationId, email.toLowerCase());

        if (existing.isPresent()) {
            Lead lead = existing.get();
            // Update with new data if provided
            mergeLeadData(lead, data);
            return leadRepository.save(lead);
        }

        // Create new lead
        Lead lead = Lead.builder()
                .organizationId(organizationId)
                .email(email.toLowerCase())
                .firstName(getStringFromMap(data, "firstName", "first_name"))
                .lastName(getStringFromMap(data, "lastName", "last_name"))
                .phone(getStringFromMap(data, "phone"))
                .company(getStringFromMap(data, "company"))
                .jobTitle(getStringFromMap(data, "jobTitle", "job_title"))
                .sourceType(LeadSourceType.ORGANIC)
                .status(LeadStatus.NEW)
                .score(0)
                .temperature(LeadTemperature.COLD)
                .build();

        lead = leadRepository.save(lead);
        log.info("Created new lead {} from form submission", lead.getId());
        return lead;
    }

    /**
     * Record lead activity.
     */
    @Transactional
    public void recordActivity(UUID leadId, UUID organizationId, String activityType,
                               Map<String, Object> data, Integer scoreDelta) {
        LeadActivity activity = LeadActivity.builder()
                .leadId(leadId)
                .organizationId(organizationId)
                .activityType(activityType)
                .activityData(data != null ? data : new HashMap<>())
                .scoreDelta(scoreDelta != null ? scoreDelta : 0)
                .build();

        activityRepository.save(activity);

        // Update last activity time
        leadRepository.updateLastActivity(leadId, Instant.now());
    }

    /**
     * Get lead entity.
     */
    @Transactional(readOnly = true)
    public Lead getLeadEntity(UUID leadId, UUID organizationId) {
        return findLeadByIdAndOrg(leadId, organizationId);
    }

    // Private helper methods

    private Lead findLeadByIdAndOrg(UUID leadId, UUID organizationId) {
        return leadRepository.findById(leadId)
                .filter(l -> l.getOrganizationId().equals(organizationId))
                .orElseThrow(() -> new ResourceNotFoundException("Lead not found: " + leadId));
    }

    private void mergeLeadData(Lead lead, Map<String, Object> data) {
        if (data == null) return;

        String firstName = getStringFromMap(data, "firstName", "first_name");
        if (firstName != null && (lead.getFirstName() == null || lead.getFirstName().isBlank())) {
            lead.setFirstName(firstName);
        }

        String lastName = getStringFromMap(data, "lastName", "last_name");
        if (lastName != null && (lead.getLastName() == null || lead.getLastName().isBlank())) {
            lead.setLastName(lastName);
        }

        String phone = getStringFromMap(data, "phone");
        if (phone != null && (lead.getPhone() == null || lead.getPhone().isBlank())) {
            lead.setPhone(phone);
        }

        String company = getStringFromMap(data, "company");
        if (company != null && (lead.getCompany() == null || lead.getCompany().isBlank())) {
            lead.setCompany(company);
        }
    }

    private String getStringFromMap(Map<String, Object> data, String... keys) {
        for (String key : keys) {
            Object value = data.get(key);
            if (value != null) {
                return value.toString();
            }
        }
        return null;
    }
}
