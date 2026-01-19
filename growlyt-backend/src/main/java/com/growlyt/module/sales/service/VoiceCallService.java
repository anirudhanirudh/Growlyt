package com.growlyt.module.sales.service;

import com.growlyt.module.organization.entity.Organization;
import com.growlyt.module.organization.repository.OrganizationRepository;
import com.growlyt.module.sales.dto.*;
import com.growlyt.module.sales.entity.*;
import com.growlyt.module.sales.mapper.CallQueueMapper;
import com.growlyt.module.sales.mapper.VoiceCallMapper;
import com.growlyt.module.sales.provider.*;
import com.growlyt.module.sales.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.CompletableFuture;

/**
 * Service for Voice Call management including call initiation, recording, and analysis.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class VoiceCallService {

    private final VoiceCallRepository voiceCallRepository;
    private final CallQueueRepository callQueueRepository;
    private final SalesLeadRepository salesLeadRepository;
    private final VoiceAgentRepository voiceAgentRepository;
    private final SalesScriptRepository salesScriptRepository;
    private final SalesComplianceRepository complianceRepository;
    private final OrganizationRepository organizationRepository;
    private final VoiceCallMapper callMapper;
    private final CallQueueMapper queueMapper;
    private final VoiceAgentService voiceAgentService;
    private final SalesScriptService scriptService;
    private final List<TelephonyProvider> telephonyProviders;
    private final List<STTProvider> sttProviders;
    private final List<ConversationProvider> conversationProviders;

    // ==================== Call Initiation ====================

    @Transactional
    public VoiceCallResponse initiateCall(InitiateCallRequest request, UUID orgId) {
        log.info("Initiating call for lead: {} with agent: {}", request.getLeadId(), request.getAgentId());

        Organization org = organizationRepository.findById(orgId)
                .orElseThrow(() -> new IllegalArgumentException("Organization not found: " + orgId));

        // Get lead
        SalesLead lead = salesLeadRepository.findById(request.getLeadId())
                .filter(l -> l.getOrganization().getId().equals(orgId))
                .orElseThrow(() -> new IllegalArgumentException("Lead not found: " + request.getLeadId()));

        // Check compliance
        checkCompliance(lead.getPhone(), orgId);

        // Get agent
        VoiceAgent agent = voiceAgentRepository.findById(request.getAgentId())
                .filter(a -> a.getOrganization().getId().equals(orgId))
                .orElseThrow(() -> new IllegalArgumentException("Agent not found: " + request.getAgentId()));

        // Get script
        SalesScript script = null;
        if (request.getScriptId() != null) {
            script = salesScriptRepository.findById(request.getScriptId())
                    .orElse(null);
        } else if (agent.getDefaultScriptId() != null) {
            script = salesScriptRepository.findById(agent.getDefaultScriptId())
                    .orElse(null);
        }

        // Find telephony provider
        TelephonyProvider telephony = findTelephonyProvider();

        // Initiate the call
        boolean recordCall = request.getRecordCall() != null ? request.getRecordCall() : true;
        TelephonyProvider.CallInitResult result = telephony.initiateCall(
                new TelephonyProvider.CallInitRequest(
                        request.getFromNumber(),
                        lead.getPhone(),
                        request.getCallbackUrl(),
                        300, // 5 minutes max
                        recordCall,
                        request.getMetadata() != null ? request.getMetadata() : Map.of()
                )
        );

        // Create voice call record
        VoiceCall voiceCall = VoiceCall.builder()
                .organization(org)
                .salesLead(lead)
                .agent(agent)
                .script(script)
                .fromNumber(request.getFromNumber())
                .toNumber(lead.getPhone())
                .provider(telephony.getProviderCode())
                .providerCallId(result.callId())
                .status(CallStatus.DIALING.name())
                .scheduledAt(Instant.now())
                .startedAt(Instant.now())
                .build();

        VoiceCall saved = voiceCallRepository.save(voiceCall);

        // Update lead outreach tracking
        lead.setCallAttempts(lead.getCallAttempts() != null ? lead.getCallAttempts() + 1 : 1);
        lead.setLastContactedAt(Instant.now());
        salesLeadRepository.save(lead);

        // Increment script usage
        if (script != null) {
            scriptService.incrementUsage(script.getId());
        }

        log.info("Call initiated: {} for lead: {}", saved.getId(), lead.getId());
        return callMapper.toResponse(saved);
    }

    private void checkCompliance(String phone, UUID orgId) {
        if (complianceRepository.isPhoneOnDnc(orgId, phone)) {
            throw new IllegalStateException("Cannot call number on DNC list: " + phone);
        }
    }

    // ==================== Call Status Management ====================

    @Transactional
    public VoiceCallResponse updateCallStatus(UUID callId, String status, Map<String, Object> metadata, UUID orgId) {
        VoiceCall call = voiceCallRepository.findByIdAndOrganizationId(callId, orgId)
                .orElseThrow(() -> new IllegalArgumentException("Call not found: " + callId));

        CallStatus newStatus = CallStatus.valueOf(status);
        call.setStatus(newStatus.name());

        switch (newStatus) {
            case RINGING -> {}
            case IN_PROGRESS -> {
                call.setAnsweredAt(Instant.now());
            }
            case COMPLETED, VOICEMAIL, NO_ANSWER, BUSY, FAILED -> {
                call.setEndedAt(Instant.now());
                if (call.getStartedAt() != null) {
                    call.setDurationSeconds((int) java.time.Duration.between(
                            call.getStartedAt(), call.getEndedAt()).getSeconds());
                }
            }
        }

        // Process metadata
        if (metadata != null) {
            if (metadata.containsKey("recordingUrl")) {
                call.setRecordingUrl((String) metadata.get("recordingUrl"));
            }
            if (metadata.containsKey("recordingDuration")) {
                call.setRecordingDurationSeconds(((Number) metadata.get("recordingDuration")).intValue());
            }
            if (metadata.containsKey("outcome")) {
                call.setOutcome((String) metadata.get("outcome"));
            }
        }

        VoiceCall saved = voiceCallRepository.save(call);
        return callMapper.toResponse(saved);
    }

    @Transactional
    public void endCall(UUID callId, String outcome, String outcomeDetails, UUID orgId) {
        VoiceCall call = voiceCallRepository.findByIdAndOrganizationId(callId, orgId)
                .orElseThrow(() -> new IllegalArgumentException("Call not found: " + callId));

        // End the call via provider
        TelephonyProvider telephony = findTelephonyProvider(call.getProvider());
        telephony.endCall(call.getProviderCallId());

        // Update call record
        call.setStatus(CallStatus.COMPLETED.name());
        call.setEndedAt(Instant.now());
        call.setOutcome(outcome);

        if (call.getStartedAt() != null) {
            call.setDurationSeconds((int) java.time.Duration.between(
                    call.getStartedAt(), call.getEndedAt()).getSeconds());
        }

        voiceCallRepository.save(call);

        // Update agent performance
        boolean meetingBooked = CallOutcome.MEETING_BOOKED.name().equals(outcome);
        voiceAgentService.updateAgentPerformance(call.getAgent().getId(), meetingBooked);

        // Update script performance
        if (call.getScript() != null) {
            scriptService.updateScriptPerformance(
                    call.getScript().getId(),
                    meetingBooked || CallOutcome.INTERESTED.name().equals(outcome),
                    call.getDurationSeconds()
            );
        }

        log.info("Call ended: {} with outcome: {}", callId, outcome);
    }

    // ==================== Call Recording & Transcription ====================

    @Transactional(readOnly = true)
    public String getRecordingUrl(UUID callId, UUID orgId) {
        VoiceCall call = voiceCallRepository.findByIdAndOrganizationId(callId, orgId)
                .orElseThrow(() -> new IllegalArgumentException("Call not found: " + callId));

        if (call.getRecordingUrl() != null) {
            return call.getRecordingUrl();
        }

        // Fetch from provider
        TelephonyProvider telephony = findTelephonyProvider(call.getProvider());
        return telephony.getRecordingUrl(call.getProviderCallId());
    }

    @Async
    @Transactional
    public CompletableFuture<CallTranscriptResponse> transcribeCall(UUID callId, UUID orgId) {
        log.info("Transcribing call: {}", callId);

        VoiceCall call = voiceCallRepository.findByIdAndOrganizationId(callId, orgId)
                .orElseThrow(() -> new IllegalArgumentException("Call not found: " + callId));

        String recordingUrl = getRecordingUrl(callId, orgId);
        if (recordingUrl == null) {
            throw new IllegalStateException("No recording available for call: " + callId);
        }

        // Find STT provider
        STTProvider stt = findSTTProvider();

        // Transcribe using the audioUrl constructor
        STTProvider.TranscriptionResult result = stt.transcribe(
                new STTProvider.TranscriptionRequest(recordingUrl)
        );

        // Update call with transcript
        call.setTranscript(result.text());
        call.setTranscriptSegments(result.segments().stream()
                .map(seg -> Map.<String, Object>of(
                        "speaker", seg.speaker(),
                        "text", seg.text(),
                        "startTime", seg.startTime(),
                        "endTime", seg.endTime()
                ))
                .toList()
        );

        voiceCallRepository.save(call);

        return CompletableFuture.completedFuture(callMapper.toTranscriptResponse(call));
    }

    @Transactional(readOnly = true)
    public CallTranscriptResponse getTranscript(UUID callId, UUID orgId) {
        VoiceCall call = voiceCallRepository.findByIdAndOrganizationId(callId, orgId)
                .orElseThrow(() -> new IllegalArgumentException("Call not found: " + callId));

        if (call.getTranscript() == null) {
            throw new IllegalStateException("No transcript available for call: " + callId);
        }

        return callMapper.toTranscriptResponse(call);
    }

    // ==================== Call Analysis ====================

    @Async
    @Transactional
    public CompletableFuture<VoiceCallResponse> analyzeCall(UUID callId, UUID orgId) {
        log.info("Analyzing call: {}", callId);

        VoiceCall call = voiceCallRepository.findByIdAndOrganizationId(callId, orgId)
                .orElseThrow(() -> new IllegalArgumentException("Call not found: " + callId));

        if (call.getTranscript() == null) {
            // Transcribe first
            transcribeCall(callId, orgId).join();
            call = voiceCallRepository.findById(callId).orElseThrow();
        }

        // Find conversation provider for analysis
        ConversationProvider conversation = findConversationProvider();

        // Convert transcript segments for analysis
        List<ConversationProvider.TranscriptSegment> segments = List.of();
        if (call.getTranscriptSegments() != null) {
            segments = call.getTranscriptSegments().stream()
                    .map(seg -> new ConversationProvider.TranscriptSegment(
                            (String) seg.getOrDefault("speaker", "unknown"),
                            (String) seg.getOrDefault("text", ""),
                            ((Number) seg.getOrDefault("startTime", 0.0)).doubleValue(),
                            ((Number) seg.getOrDefault("endTime", 0.0)).doubleValue()
                    ))
                    .toList();
        }

        // Analyze
        ConversationProvider.CallAnalysisResponse analysis = conversation.analyzeCall(
                new ConversationProvider.CallAnalysisRequest(
                        call.getTranscript(),
                        segments,
                        call.getScript() != null ? call.getScript().getId().toString() : null
                )
        );

        // Update call with analysis
        call.setSentimentScore(BigDecimal.valueOf(analysis.sentimentScore()));
        call.setTalkRatio(BigDecimal.valueOf(analysis.talkRatio()));
        call.setObjectionsRaised(analysis.objectionsRaised());
        call.setQualificationScore(analysis.qualificationScore());

        call.setKeyMoments(analysis.keyMoments().stream()
                .map(moment -> Map.<String, Object>of(
                        "timestamp", moment.timeSeconds(),
                        "type", moment.type(),
                        "text", moment.text()
                ))
                .toList()
        );

        VoiceCall saved = voiceCallRepository.save(call);
        log.info("Call analyzed: {}", callId);

        return CompletableFuture.completedFuture(callMapper.toResponse(saved));
    }

    // ==================== Call Queue Management ====================

    @Transactional
    public List<CallQueueResponse> addToQueue(AddToQueueRequest request, UUID orgId) {
        log.info("Adding {} leads to call queue", request.getSalesLeadIds().size());

        Organization org = organizationRepository.findById(orgId)
                .orElseThrow(() -> new IllegalArgumentException("Organization not found: " + orgId));

        VoiceAgent agent = null;
        if (request.getAgentId() != null) {
            agent = voiceAgentRepository.findById(request.getAgentId())
                    .filter(a -> a.getOrganization().getId().equals(orgId))
                    .orElse(null);
        }

        SalesScript script = null;
        if (request.getScriptId() != null) {
            script = salesScriptRepository.findById(request.getScriptId()).orElse(null);
        }

        List<CallQueue> queueItems = new ArrayList<>();
        for (UUID leadId : request.getSalesLeadIds()) {
            SalesLead lead = salesLeadRepository.findById(leadId)
                    .filter(l -> l.getOrganization().getId().equals(orgId))
                    .orElse(null);

            if (lead == null) continue;

            CallQueue queueItem = CallQueue.builder()
                    .organization(org)
                    .salesLead(lead)
                    .agent(agent)
                    .script(script)
                    .priority(request.getPriority() != null ? request.getPriority() : 0)
                    .status(QueueStatus.PENDING.name())
                    .scheduledAt(request.getScheduledAt())
                    .maxAttempts(request.getMaxAttempts() != null ? request.getMaxAttempts() : 3)
                    .attemptNumber(0)
                    .build();

            queueItems.add(queueItem);
        }

        List<CallQueue> saved = callQueueRepository.saveAll(queueItems);
        log.info("Added {} items to queue", saved.size());

        return queueMapper.toResponseList(saved);
    }

    @Transactional(readOnly = true)
    public Page<CallQueueResponse> getQueue(UUID orgId, String status, Pageable pageable) {
        Page<CallQueue> page;
        if (status != null) {
            page = callQueueRepository.findByOrganizationIdAndStatus(orgId, status, pageable);
        } else {
            page = callQueueRepository.findByOrganizationId(orgId, pageable);
        }
        return page.map(queueMapper::toResponse);
    }

    @Transactional
    public void removeFromQueue(UUID queueId, UUID orgId) {
        CallQueue item = callQueueRepository.findById(queueId)
                .filter(q -> q.getOrganization().getId().equals(orgId))
                .orElseThrow(() -> new IllegalArgumentException("Queue item not found: " + queueId));

        callQueueRepository.delete(item);
        log.info("Removed from queue: {}", queueId);
    }

    @Transactional
    public CallQueueResponse processNextInQueue(UUID orgId, UUID agentId) {
        // Find next item to process
        List<CallQueue> pendingItems = callQueueRepository.findPendingByOrganizationId(orgId);

        Optional<CallQueue> nextItem = pendingItems.stream()
                .filter(CallQueue::isReadyToProcess)
                .findFirst();

        if (nextItem.isEmpty()) {
            return null;
        }

        CallQueue item = nextItem.get();
        item.incrementAttempt();

        // Assign agent if not already assigned
        if (item.getAgent() == null && agentId != null) {
            VoiceAgent agent = voiceAgentRepository.findById(agentId).orElse(null);
            item.setAgent(agent);
        }

        CallQueue saved = callQueueRepository.save(item);
        return queueMapper.toResponse(saved);
    }

    // ==================== Call Listing ====================

    @Transactional(readOnly = true)
    public VoiceCallResponse getCall(UUID id, UUID orgId) {
        VoiceCall call = voiceCallRepository.findByIdAndOrganizationId(id, orgId)
                .orElseThrow(() -> new IllegalArgumentException("Call not found: " + id));
        return callMapper.toResponse(call);
    }

    @Transactional(readOnly = true)
    public Page<VoiceCallResponse> listCalls(UUID orgId, UUID leadId, UUID agentId,
                                              String status, Instant from, Instant to,
                                              Pageable pageable) {
        Page<VoiceCall> page = voiceCallRepository.findByOrganizationId(orgId, pageable);
        return page.map(callMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public List<VoiceCallResponse> getActiveCalls(UUID orgId) {
        List<VoiceCall> calls = voiceCallRepository.findActiveCalls(orgId);
        return callMapper.toResponseList(calls);
    }

    // ==================== Helper Methods ====================

    private TelephonyProvider findTelephonyProvider() {
        return telephonyProviders.stream()
                .filter(p -> "TWILIO".equals(p.getProviderCode()))
                .findFirst()
                .orElse(telephonyProviders.isEmpty() ? null : telephonyProviders.get(0));
    }

    private TelephonyProvider findTelephonyProvider(String providerCode) {
        return telephonyProviders.stream()
                .filter(p -> p.getProviderCode().equals(providerCode))
                .findFirst()
                .orElseGet(this::findTelephonyProvider);
    }

    private STTProvider findSTTProvider() {
        return sttProviders.stream()
                .filter(p -> "WHISPER_MLX".equals(p.getProviderCode()))
                .findFirst()
                .orElse(sttProviders.isEmpty() ? null : sttProviders.get(0));
    }

    private ConversationProvider findConversationProvider() {
        return conversationProviders.stream()
                .filter(p -> "GROQ".equals(p.getProviderCode()))
                .findFirst()
                .orElse(conversationProviders.isEmpty() ? null : conversationProviders.get(0));
    }
}
