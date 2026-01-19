package com.growlyt.module.sales.service;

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
    private final VoiceCallMapper callMapper;
    private final CallQueueMapper queueMapper;
    private final VoiceAgentService voiceAgentService;
    private final SalesScriptService scriptService;
    private final List<TelephonyProvider> telephonyProviders;
    private final List<STTProvider> sttProviders;
    private final List<ConversationProvider> conversationProviders;

    // ==================== Call Initiation ====================

    @Transactional
    public VoiceCallResponse initiateCall(InitiateCallRequest request, Long orgId) {
        log.info("Initiating call for lead: {} with agent: {}", request.getLeadId(), request.getAgentId());

        // Get lead
        SalesLead lead = salesLeadRepository.findById(request.getLeadId())
                .filter(l -> l.getOrganizationId().equals(orgId))
                .orElseThrow(() -> new IllegalArgumentException("Lead not found: " + request.getLeadId()));

        // Check compliance
        checkCompliance(lead.getPhone(), orgId);

        // Get agent
        VoiceAgent agent = voiceAgentRepository.findById(request.getAgentId())
                .filter(a -> a.getOrganizationId().equals(orgId))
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
        TelephonyProvider.CallInitResult result = telephony.initiateCall(
                new TelephonyProvider.CallInitRequest(
                        request.getFromNumber(),
                        lead.getPhone(),
                        request.getRecordCall() != null ? request.getRecordCall() : true,
                        request.getCallbackUrl(),
                        request.getMetadata()
                )
        );

        // Create voice call record
        VoiceCall voiceCall = VoiceCall.builder()
                .organizationId(orgId)
                .salesLead(lead)
                .agent(agent)
                .script(script)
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

    private void checkCompliance(String phone, Long orgId) {
        Optional<SalesCompliance> compliance = complianceRepository
                .findByOrganizationIdAndContactTypeAndContactValue(orgId, "PHONE", phone);

        if (compliance.isPresent() && Boolean.TRUE.equals(compliance.get().getDncListed())) {
            throw new IllegalStateException("Cannot call number on DNC list: " + phone);
        }
    }

    // ==================== Call Status Management ====================

    @Transactional
    public VoiceCallResponse updateCallStatus(Long callId, String status, Map<String, Object> metadata, Long orgId) {
        VoiceCall call = voiceCallRepository.findById(callId)
                .filter(c -> c.getOrganizationId().equals(orgId))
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
                if (call.getAnsweredAt() != null) {
                    call.setTalkTimeSeconds((int) java.time.Duration.between(
                            call.getAnsweredAt(), call.getEndedAt()).getSeconds());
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
    public void endCall(Long callId, String outcome, String outcomeDetails, Long orgId) {
        VoiceCall call = voiceCallRepository.findById(callId)
                .filter(c -> c.getOrganizationId().equals(orgId))
                .orElseThrow(() -> new IllegalArgumentException("Call not found: " + callId));

        // End the call via provider
        TelephonyProvider telephony = findTelephonyProvider(call.getProvider());
        telephony.endCall(call.getProviderCallId());

        // Update call record
        call.setStatus(CallStatus.COMPLETED.name());
        call.setEndedAt(Instant.now());
        call.setOutcome(outcome);
        call.setOutcomeDetails(outcomeDetails);

        if (call.getStartedAt() != null) {
            call.setDurationSeconds((int) java.time.Duration.between(
                    call.getStartedAt(), call.getEndedAt()).getSeconds());
        }

        VoiceCall saved = voiceCallRepository.save(call);

        // Update agent performance
        boolean meetingBooked = CallOutcome.MEETING_BOOKED.name().equals(outcome);
        voiceAgentService.updateAgentPerformance(call.getAgent().getId(), meetingBooked);

        // Update script performance
        if (call.getScript() != null) {
            scriptService.updateScriptPerformance(
                    call.getScript().getId(),
                    meetingBooked || CallOutcome.INTERESTED.name().equals(outcome),
                    call.getTalkTimeSeconds()
            );
        }

        log.info("Call ended: {} with outcome: {}", callId, outcome);
    }

    // ==================== Call Recording & Transcription ====================

    @Transactional(readOnly = true)
    public String getRecordingUrl(Long callId, Long orgId) {
        VoiceCall call = voiceCallRepository.findById(callId)
                .filter(c -> c.getOrganizationId().equals(orgId))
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
    public CompletableFuture<CallTranscriptResponse> transcribeCall(Long callId, Long orgId) {
        log.info("Transcribing call: {}", callId);

        VoiceCall call = voiceCallRepository.findById(callId)
                .filter(c -> c.getOrganizationId().equals(orgId))
                .orElseThrow(() -> new IllegalArgumentException("Call not found: " + callId));

        String recordingUrl = getRecordingUrl(callId, orgId);
        if (recordingUrl == null) {
            throw new IllegalStateException("No recording available for call: " + callId);
        }

        // Find STT provider
        STTProvider stt = findSTTProvider();

        // Transcribe
        STTProvider.TranscriptionResult result = stt.transcribe(
                new STTProvider.TranscriptionRequest(
                        recordingUrl,
                        "en-US",
                        true, // with timestamps
                        true  // with speaker diarization
                )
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
    public CallTranscriptResponse getTranscript(Long callId, Long orgId) {
        VoiceCall call = voiceCallRepository.findById(callId)
                .filter(c -> c.getOrganizationId().equals(orgId))
                .orElseThrow(() -> new IllegalArgumentException("Call not found: " + callId));

        if (call.getTranscript() == null) {
            throw new IllegalStateException("No transcript available for call: " + callId);
        }

        return callMapper.toTranscriptResponse(call);
    }

    // ==================== Call Analysis ====================

    @Async
    @Transactional
    public CompletableFuture<VoiceCallResponse> analyzeCall(Long callId, Long orgId) {
        log.info("Analyzing call: {}", callId);

        VoiceCall call = voiceCallRepository.findById(callId)
                .filter(c -> c.getOrganizationId().equals(orgId))
                .orElseThrow(() -> new IllegalArgumentException("Call not found: " + callId));

        if (call.getTranscript() == null) {
            // Transcribe first
            transcribeCall(callId, orgId).join();
            call = voiceCallRepository.findById(callId).orElseThrow();
        }

        // Find conversation provider for analysis
        ConversationProvider conversation = findConversationProvider();

        // Analyze
        ConversationProvider.CallAnalysisResponse analysis = conversation.analyzeCall(
                new ConversationProvider.CallAnalysisRequest(
                        call.getTranscript(),
                        call.getScript() != null ? call.getScript().getId().toString() : null
                )
        );

        // Update call with analysis
        call.setSentimentScore(BigDecimal.valueOf(analysis.sentimentOverall()));
        call.setTalkRatio(BigDecimal.valueOf(analysis.talkRatio()));
        call.setObjectionsRaised(analysis.objectionsRaised());
        call.setQualificationScore(analysis.qualificationScore());

        call.setKeyMoments(analysis.keyMoments().stream()
                .map(moment -> Map.<String, Object>of(
                        "time", moment.time(),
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
    public CallQueueResponse addToQueue(AddToQueueRequest request, Long orgId) {
        log.info("Adding lead {} to call queue", request.getLeadId());

        SalesLead lead = salesLeadRepository.findById(request.getLeadId())
                .filter(l -> l.getOrganizationId().equals(orgId))
                .orElseThrow(() -> new IllegalArgumentException("Lead not found: " + request.getLeadId()));

        VoiceAgent agent = null;
        if (request.getAgentId() != null) {
            agent = voiceAgentRepository.findById(request.getAgentId())
                    .filter(a -> a.getOrganizationId().equals(orgId))
                    .orElse(null);
        }

        SalesScript script = null;
        if (request.getScriptId() != null) {
            script = salesScriptRepository.findById(request.getScriptId()).orElse(null);
        }

        CallQueue queueItem = CallQueue.builder()
                .organizationId(orgId)
                .salesLead(lead)
                .agent(agent)
                .script(script)
                .priority(request.getPriority() != null ? request.getPriority() : lead.getPriority())
                .status(QueueStatus.PENDING.name())
                .scheduledAt(request.getScheduledAt())
                .maxRetries(request.getMaxRetries() != null ? request.getMaxRetries() : 3)
                .retryCount(0)
                .callContext(request.getContext())
                .build();

        CallQueue saved = callQueueRepository.save(queueItem);
        log.info("Added to queue: {} for lead: {}", saved.getId(), lead.getId());

        return queueMapper.toResponse(saved);
    }

    @Transactional(readOnly = true)
    public Page<CallQueueResponse> getQueue(Long orgId, String status, String priority, Pageable pageable) {
        Page<CallQueue> page = callQueueRepository.findByOrganizationIdAndFilters(
                orgId, status, priority, pageable);
        return page.map(queueMapper::toResponse);
    }

    @Transactional
    public void removeFromQueue(Long queueId, Long orgId) {
        CallQueue item = callQueueRepository.findById(queueId)
                .filter(q -> q.getOrganizationId().equals(orgId))
                .orElseThrow(() -> new IllegalArgumentException("Queue item not found: " + queueId));

        callQueueRepository.delete(item);
        log.info("Removed from queue: {}", queueId);
    }

    @Transactional
    public CallQueueResponse processNextInQueue(Long orgId, Long agentId) {
        // Find next item to process
        Optional<CallQueue> nextItem = callQueueRepository.findNextReadyToProcess(orgId, Instant.now())
                .stream().findFirst();

        if (nextItem.isEmpty()) {
            return null;
        }

        CallQueue item = nextItem.get();
        item.setStatus(QueueStatus.IN_PROGRESS.name());
        item.setStartedAt(Instant.now());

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
    public VoiceCallResponse getCall(Long id, Long orgId) {
        VoiceCall call = voiceCallRepository.findById(id)
                .filter(c -> c.getOrganizationId().equals(orgId))
                .orElseThrow(() -> new IllegalArgumentException("Call not found: " + id));
        return callMapper.toResponse(call);
    }

    @Transactional(readOnly = true)
    public Page<VoiceCallResponse> listCalls(Long orgId, Long leadId, Long agentId,
                                              String status, Instant from, Instant to,
                                              Pageable pageable) {
        Page<VoiceCall> page = voiceCallRepository.findByFilters(
                orgId, leadId, agentId, status, from, to, pageable);
        return page.map(callMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public List<VoiceCallResponse> getActiveCalls(Long orgId) {
        List<VoiceCall> calls = voiceCallRepository.findActiveCalls(orgId);
        return callMapper.toResponseList(calls);
    }

    // ==================== Helper Methods ====================

    private TelephonyProvider findTelephonyProvider() {
        return telephonyProviders.stream()
                .filter(p -> "TWILIO".equals(p.getProviderCode()))
                .findFirst()
                .orElse(telephonyProviders.get(0));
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
                .orElse(sttProviders.get(0));
    }

    private ConversationProvider findConversationProvider() {
        return conversationProviders.stream()
                .filter(p -> "GROQ".equals(p.getProviderCode()))
                .findFirst()
                .orElse(conversationProviders.get(0));
    }
}
