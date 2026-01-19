/**
 * Sales Engine React Query Hooks - MOD-21
 * Hooks for AI Sales Engine module
 */
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { toast } from 'sonner';
import {
  salesLeadApi,
  voiceAgentApi,
  salesScriptApi,
  voiceCallApi,
  emailOutreachApi,
  salesMeetingApi,
  salesComplianceApi,
  salesAnalyticsApi,
  salesProviderApi,
  type CreateSalesLeadRequest,
  type ImportLeadsRequest,
  type CreateVoiceAgentRequest,
  type VoicePreviewRequest,
  type CreateSalesScriptRequest,
  type GenerateScriptRequest,
  type InitiateCallRequest,
  type AddToQueueRequest,
  type CreateEmailSequenceRequest,
  type SendEmailRequest,
  type GenerateEmailRequest,
  type CreateMeetingRequest,
  type RescheduleMeetingRequest,
  type CancelMeetingRequest,
  type AddToDncRequest,
  type RecordConsentRequest,
  type ConfigureProviderRequest,
} from '@/lib/api/sales';

// ============================================
// Query Keys
// ============================================

export const salesQueryKeys = {
  leads: {
    all: () => ['sales', 'leads'] as const,
    list: (filters?: Record<string, unknown>) => ['sales', 'leads', 'list', filters] as const,
    detail: (id: number) => ['sales', 'leads', id] as const,
    hot: () => ['sales', 'leads', 'hot'] as const,
    pending: () => ['sales', 'leads', 'pending-validation'] as const,
  },
  agents: {
    all: () => ['sales', 'agents'] as const,
    list: (filters?: Record<string, unknown>) => ['sales', 'agents', 'list', filters] as const,
    detail: (id: number) => ['sales', 'agents', id] as const,
    voices: (filters?: Record<string, unknown>) => ['sales', 'agents', 'voices', filters] as const,
    topPerformers: () => ['sales', 'agents', 'top-performers'] as const,
  },
  scripts: {
    all: () => ['sales', 'scripts'] as const,
    list: (filters?: Record<string, unknown>) => ['sales', 'scripts', 'list', filters] as const,
    detail: (id: number) => ['sales', 'scripts', id] as const,
    templates: (filters?: Record<string, unknown>) => ['sales', 'scripts', 'templates', filters] as const,
    topPerformers: (filters?: Record<string, unknown>) => ['sales', 'scripts', 'top-performers', filters] as const,
  },
  calls: {
    all: () => ['sales', 'calls'] as const,
    list: (filters?: Record<string, unknown>) => ['sales', 'calls', 'list', filters] as const,
    detail: (id: number) => ['sales', 'calls', id] as const,
    active: () => ['sales', 'calls', 'active'] as const,
    transcript: (id: number) => ['sales', 'calls', id, 'transcript'] as const,
    queue: (filters?: Record<string, unknown>) => ['sales', 'calls', 'queue', filters] as const,
  },
  emails: {
    sequences: () => ['sales', 'emails', 'sequences'] as const,
    sequenceList: (filters?: Record<string, unknown>) => ['sales', 'emails', 'sequences', 'list', filters] as const,
    sequenceDetail: (id: number) => ['sales', 'emails', 'sequences', id] as const,
  },
  meetings: {
    all: () => ['sales', 'meetings'] as const,
    list: (filters?: Record<string, unknown>) => ['sales', 'meetings', 'list', filters] as const,
    detail: (id: number) => ['sales', 'meetings', id] as const,
    upcoming: () => ['sales', 'meetings', 'upcoming'] as const,
    today: () => ['sales', 'meetings', 'today'] as const,
    availability: (date: string) => ['sales', 'meetings', 'availability', date] as const,
  },
  compliance: {
    all: () => ['sales', 'compliance'] as const,
    check: (phone?: string, email?: string) => ['sales', 'compliance', 'check', phone, email] as const,
    checkLead: (leadId: number) => ['sales', 'compliance', 'check', 'lead', leadId] as const,
    dnc: (filters?: Record<string, unknown>) => ['sales', 'compliance', 'dnc', filters] as const,
    stats: () => ['sales', 'compliance', 'stats'] as const,
  },
  analytics: {
    dashboard: (period?: string) => ['sales', 'analytics', 'dashboard', period] as const,
    funnel: (period?: string) => ['sales', 'analytics', 'funnel', period] as const,
    detailed: (period?: string, groupBy?: string) => ['sales', 'analytics', 'detailed', period, groupBy] as const,
  },
  providers: {
    all: () => ['sales', 'providers'] as const,
    detail: (id: number) => ['sales', 'providers', id] as const,
  },
};

// ============================================
// Lead Hooks
// ============================================

export function useSalesLeads(params?: {
  status?: string;
  priority?: string;
  search?: string;
  page?: number;
  size?: number;
}) {
  return useQuery({
    queryKey: salesQueryKeys.leads.list(params),
    queryFn: () => salesLeadApi.list(params),
  });
}

export function useSalesLead(id: number) {
  return useQuery({
    queryKey: salesQueryKeys.leads.detail(id),
    queryFn: () => salesLeadApi.get(id),
    enabled: !!id,
  });
}

export function useHotLeads(limit?: number) {
  return useQuery({
    queryKey: salesQueryKeys.leads.hot(),
    queryFn: () => salesLeadApi.getHotLeads(limit),
  });
}

export function usePendingValidationLeads() {
  return useQuery({
    queryKey: salesQueryKeys.leads.pending(),
    queryFn: () => salesLeadApi.getPendingValidation(),
  });
}

export function useCreateSalesLead() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (data: CreateSalesLeadRequest) => salesLeadApi.create(data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: salesQueryKeys.leads.all() });
      toast.success('Lead created successfully');
    },
    onError: () => {
      toast.error('Failed to create lead');
    },
  });
}

export function useUpdateSalesLead() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ id, data }: { id: number; data: CreateSalesLeadRequest }) =>
      salesLeadApi.update(id, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: salesQueryKeys.leads.all() });
      toast.success('Lead updated');
    },
    onError: () => {
      toast.error('Failed to update lead');
    },
  });
}

export function useDeleteSalesLead() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (id: number) => salesLeadApi.delete(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: salesQueryKeys.leads.all() });
      toast.success('Lead deleted');
    },
    onError: () => {
      toast.error('Failed to delete lead');
    },
  });
}

export function useImportLeads() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (data: ImportLeadsRequest) => salesLeadApi.import(data),
    onSuccess: (result) => {
      queryClient.invalidateQueries({ queryKey: salesQueryKeys.leads.all() });
      toast.success(`Imported ${result.importedRecords} leads`);
    },
    onError: () => {
      toast.error('Failed to import leads');
    },
  });
}

export function useValidateLead() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (id: number) => salesLeadApi.validate(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: salesQueryKeys.leads.all() });
      toast.success('Lead validated');
    },
    onError: () => {
      toast.error('Failed to validate lead');
    },
  });
}

export function useEnrichLead() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (id: number) => salesLeadApi.enrich(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: salesQueryKeys.leads.all() });
      toast.success('Lead enriched');
    },
    onError: () => {
      toast.error('Failed to enrich lead');
    },
  });
}

export function useScoreLead() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (id: number) => salesLeadApi.score(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: salesQueryKeys.leads.all() });
      toast.success('Lead scored');
    },
    onError: () => {
      toast.error('Failed to score lead');
    },
  });
}

// ============================================
// Voice Agent Hooks
// ============================================

export function useVoiceAgents(params?: { activeOnly?: boolean; page?: number; size?: number }) {
  return useQuery({
    queryKey: salesQueryKeys.agents.list(params),
    queryFn: () => voiceAgentApi.list(params),
  });
}

export function useVoiceAgent(id: number) {
  return useQuery({
    queryKey: salesQueryKeys.agents.detail(id),
    queryFn: () => voiceAgentApi.get(id),
    enabled: !!id,
  });
}

export function useAvailableVoices(params?: { provider?: string; language?: string }) {
  return useQuery({
    queryKey: salesQueryKeys.agents.voices(params),
    queryFn: () => voiceAgentApi.listVoices(params),
  });
}

export function useTopPerformingAgents(limit?: number) {
  return useQuery({
    queryKey: salesQueryKeys.agents.topPerformers(),
    queryFn: () => voiceAgentApi.getTopPerformers(limit),
  });
}

export function useCreateVoiceAgent() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (data: CreateVoiceAgentRequest) => voiceAgentApi.create(data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: salesQueryKeys.agents.all() });
      toast.success('Voice agent created');
    },
    onError: () => {
      toast.error('Failed to create voice agent');
    },
  });
}

export function useUpdateVoiceAgent() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ id, data }: { id: number; data: CreateVoiceAgentRequest }) =>
      voiceAgentApi.update(id, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: salesQueryKeys.agents.all() });
      toast.success('Voice agent updated');
    },
    onError: () => {
      toast.error('Failed to update voice agent');
    },
  });
}

export function useDeleteVoiceAgent() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (id: number) => voiceAgentApi.delete(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: salesQueryKeys.agents.all() });
      toast.success('Voice agent deleted');
    },
    onError: () => {
      toast.error('Failed to delete voice agent');
    },
  });
}

export function usePreviewVoice() {
  return useMutation({
    mutationFn: (data: VoicePreviewRequest) => voiceAgentApi.previewVoice(data),
    onError: () => {
      toast.error('Failed to preview voice');
    },
  });
}

export function useCloneVoice() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ id, audioUrl }: { id: number; audioUrl: string }) =>
      voiceAgentApi.cloneVoice(id, audioUrl),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: salesQueryKeys.agents.all() });
      toast.success('Voice cloned successfully');
    },
    onError: () => {
      toast.error('Failed to clone voice');
    },
  });
}

// ============================================
// Sales Script Hooks
// ============================================

export function useSalesScripts(params?: {
  type?: string;
  includeTemplates?: boolean;
  page?: number;
  size?: number;
}) {
  return useQuery({
    queryKey: salesQueryKeys.scripts.list(params),
    queryFn: () => salesScriptApi.list(params),
  });
}

export function useSalesScript(id: number) {
  return useQuery({
    queryKey: salesQueryKeys.scripts.detail(id),
    queryFn: () => salesScriptApi.get(id),
    enabled: !!id,
  });
}

export function useScriptTemplates(params?: { type?: string; industry?: string }) {
  return useQuery({
    queryKey: salesQueryKeys.scripts.templates(params),
    queryFn: () => salesScriptApi.listTemplates(params),
  });
}

export function useTopPerformingScripts(params?: { type?: string; limit?: number }) {
  return useQuery({
    queryKey: salesQueryKeys.scripts.topPerformers(params),
    queryFn: () => salesScriptApi.getTopPerformers(params),
  });
}

export function useCreateSalesScript() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (data: CreateSalesScriptRequest) => salesScriptApi.create(data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: salesQueryKeys.scripts.all() });
      toast.success('Script created');
    },
    onError: () => {
      toast.error('Failed to create script');
    },
  });
}

export function useGenerateScript() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (data: GenerateScriptRequest) => salesScriptApi.generate(data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: salesQueryKeys.scripts.all() });
      toast.success('Script generated');
    },
    onError: () => {
      toast.error('Failed to generate script');
    },
  });
}

export function useUpdateSalesScript() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ id, data }: { id: number; data: CreateSalesScriptRequest }) =>
      salesScriptApi.update(id, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: salesQueryKeys.scripts.all() });
      toast.success('Script updated');
    },
    onError: () => {
      toast.error('Failed to update script');
    },
  });
}

export function useDeleteSalesScript() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (id: number) => salesScriptApi.delete(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: salesQueryKeys.scripts.all() });
      toast.success('Script deleted');
    },
    onError: () => {
      toast.error('Failed to delete script');
    },
  });
}

// ============================================
// Voice Call Hooks
// ============================================

export function useVoiceCalls(params?: {
  leadId?: number;
  agentId?: number;
  status?: string;
  from?: string;
  to?: string;
  page?: number;
  size?: number;
}) {
  return useQuery({
    queryKey: salesQueryKeys.calls.list(params),
    queryFn: () => voiceCallApi.list(params),
  });
}

export function useVoiceCall(id: number) {
  return useQuery({
    queryKey: salesQueryKeys.calls.detail(id),
    queryFn: () => voiceCallApi.get(id),
    enabled: !!id,
  });
}

export function useActiveCalls() {
  return useQuery({
    queryKey: salesQueryKeys.calls.active(),
    queryFn: () => voiceCallApi.getActiveCalls(),
    refetchInterval: 5000, // Refresh every 5 seconds
  });
}

export function useCallTranscript(id: number) {
  return useQuery({
    queryKey: salesQueryKeys.calls.transcript(id),
    queryFn: () => voiceCallApi.getTranscript(id),
    enabled: !!id,
  });
}

export function useCallQueue(params?: {
  status?: string;
  priority?: string;
  page?: number;
  size?: number;
}) {
  return useQuery({
    queryKey: salesQueryKeys.calls.queue(params),
    queryFn: () => voiceCallApi.getQueue(params),
  });
}

export function useInitiateCall() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (data: InitiateCallRequest) => voiceCallApi.initiate(data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: salesQueryKeys.calls.all() });
      toast.success('Call initiated');
    },
    onError: () => {
      toast.error('Failed to initiate call');
    },
  });
}

export function useEndCall() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ id, outcome, outcomeDetails }: { id: number; outcome?: string; outcomeDetails?: string }) =>
      voiceCallApi.endCall(id, outcome, outcomeDetails),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: salesQueryKeys.calls.all() });
      toast.success('Call ended');
    },
    onError: () => {
      toast.error('Failed to end call');
    },
  });
}

export function useTranscribeCall() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (id: number) => voiceCallApi.transcribe(id),
    onSuccess: (_, id) => {
      queryClient.invalidateQueries({ queryKey: salesQueryKeys.calls.transcript(id) });
      toast.success('Transcription started');
    },
    onError: () => {
      toast.error('Failed to start transcription');
    },
  });
}

export function useAnalyzeCall() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (id: number) => voiceCallApi.analyze(id),
    onSuccess: (_, id) => {
      queryClient.invalidateQueries({ queryKey: salesQueryKeys.calls.detail(id) });
      toast.success('Analysis started');
    },
    onError: () => {
      toast.error('Failed to start analysis');
    },
  });
}

export function useAddToCallQueue() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (data: AddToQueueRequest) => voiceCallApi.addToQueue(data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: salesQueryKeys.calls.queue() });
      toast.success('Added to queue');
    },
    onError: () => {
      toast.error('Failed to add to queue');
    },
  });
}

export function useRemoveFromCallQueue() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (queueId: number) => voiceCallApi.removeFromQueue(queueId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: salesQueryKeys.calls.queue() });
      toast.success('Removed from queue');
    },
    onError: () => {
      toast.error('Failed to remove from queue');
    },
  });
}

// ============================================
// Email Outreach Hooks
// ============================================

export function useEmailSequences(params?: { activeOnly?: boolean; page?: number; size?: number }) {
  return useQuery({
    queryKey: salesQueryKeys.emails.sequenceList(params),
    queryFn: () => emailOutreachApi.listSequences(params),
  });
}

export function useEmailSequence(id: number) {
  return useQuery({
    queryKey: salesQueryKeys.emails.sequenceDetail(id),
    queryFn: () => emailOutreachApi.getSequence(id),
    enabled: !!id,
  });
}

export function useCreateEmailSequence() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (data: CreateEmailSequenceRequest) => emailOutreachApi.createSequence(data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: salesQueryKeys.emails.sequences() });
      toast.success('Sequence created');
    },
    onError: () => {
      toast.error('Failed to create sequence');
    },
  });
}

export function useUpdateEmailSequence() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ id, data }: { id: number; data: CreateEmailSequenceRequest }) =>
      emailOutreachApi.updateSequence(id, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: salesQueryKeys.emails.sequences() });
      toast.success('Sequence updated');
    },
    onError: () => {
      toast.error('Failed to update sequence');
    },
  });
}

export function useDeleteEmailSequence() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (id: number) => emailOutreachApi.deleteSequence(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: salesQueryKeys.emails.sequences() });
      toast.success('Sequence deleted');
    },
    onError: () => {
      toast.error('Failed to delete sequence');
    },
  });
}

export function useSendEmail() {
  return useMutation({
    mutationFn: (data: SendEmailRequest) => emailOutreachApi.sendEmail(data),
    onSuccess: () => {
      toast.success('Email sent');
    },
    onError: () => {
      toast.error('Failed to send email');
    },
  });
}

export function useGenerateEmail() {
  return useMutation({
    mutationFn: (data: GenerateEmailRequest) => emailOutreachApi.generateEmail(data),
    onError: () => {
      toast.error('Failed to generate email');
    },
  });
}

export function useEnrollInSequence() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ sequenceId, leadId }: { sequenceId: number; leadId: number }) =>
      emailOutreachApi.enrollInSequence(sequenceId, leadId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: salesQueryKeys.leads.all() });
      toast.success('Lead enrolled in sequence');
    },
    onError: () => {
      toast.error('Failed to enroll in sequence');
    },
  });
}

// ============================================
// Meeting Hooks
// ============================================

export function useSalesMeetings(params?: {
  leadId?: number;
  status?: string;
  from?: string;
  to?: string;
  page?: number;
  size?: number;
}) {
  return useQuery({
    queryKey: salesQueryKeys.meetings.list(params),
    queryFn: () => salesMeetingApi.list(params),
  });
}

export function useSalesMeeting(id: number) {
  return useQuery({
    queryKey: salesQueryKeys.meetings.detail(id),
    queryFn: () => salesMeetingApi.get(id),
    enabled: !!id,
  });
}

export function useUpcomingMeetings(days?: number) {
  return useQuery({
    queryKey: salesQueryKeys.meetings.upcoming(),
    queryFn: () => salesMeetingApi.getUpcoming(days),
  });
}

export function useTodaysMeetings() {
  return useQuery({
    queryKey: salesQueryKeys.meetings.today(),
    queryFn: () => salesMeetingApi.getToday(),
  });
}

export function useMeetingAvailability(date: string, durationMinutes?: number, timezone?: string) {
  return useQuery({
    queryKey: salesQueryKeys.meetings.availability(date),
    queryFn: () => salesMeetingApi.getAvailability({ date, durationMinutes, timezone }),
    enabled: !!date,
  });
}

export function useCreateMeeting() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (data: CreateMeetingRequest) => salesMeetingApi.create(data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: salesQueryKeys.meetings.all() });
      toast.success('Meeting scheduled');
    },
    onError: () => {
      toast.error('Failed to schedule meeting');
    },
  });
}

export function useCreateMeetingFromCall() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ callId, data }: { callId: number; data: CreateMeetingRequest }) =>
      salesMeetingApi.createFromCall(callId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: salesQueryKeys.meetings.all() });
      queryClient.invalidateQueries({ queryKey: salesQueryKeys.calls.all() });
      toast.success('Meeting booked from call');
    },
    onError: () => {
      toast.error('Failed to book meeting');
    },
  });
}

export function useRescheduleMeeting() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ id, data }: { id: number; data: RescheduleMeetingRequest }) =>
      salesMeetingApi.reschedule(id, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: salesQueryKeys.meetings.all() });
      toast.success('Meeting rescheduled');
    },
    onError: () => {
      toast.error('Failed to reschedule meeting');
    },
  });
}

export function useCancelMeeting() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ id, data }: { id: number; data?: CancelMeetingRequest }) =>
      salesMeetingApi.cancel(id, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: salesQueryKeys.meetings.all() });
      toast.success('Meeting cancelled');
    },
    onError: () => {
      toast.error('Failed to cancel meeting');
    },
  });
}

export function useCompleteMeeting() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ id, outcome, notes, nextSteps }: { id: number; outcome?: string; notes?: string; nextSteps?: string }) =>
      salesMeetingApi.complete(id, { outcome, notes, nextSteps }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: salesQueryKeys.meetings.all() });
      toast.success('Meeting completed');
    },
    onError: () => {
      toast.error('Failed to complete meeting');
    },
  });
}

// ============================================
// Compliance Hooks
// ============================================

export function useComplianceCheck(phone?: string, email?: string) {
  return useQuery({
    queryKey: salesQueryKeys.compliance.check(phone, email),
    queryFn: () => salesComplianceApi.check({ phone, email }),
    enabled: !!(phone || email),
  });
}

export function useLeadComplianceCheck(leadId: number) {
  return useQuery({
    queryKey: salesQueryKeys.compliance.checkLead(leadId),
    queryFn: () => salesComplianceApi.checkLead(leadId),
    enabled: !!leadId,
  });
}

export function useDncList(params?: { type?: string; page?: number; size?: number }) {
  return useQuery({
    queryKey: salesQueryKeys.compliance.dnc(params),
    queryFn: () => salesComplianceApi.getDncList(params),
  });
}

export function useComplianceStats() {
  return useQuery({
    queryKey: salesQueryKeys.compliance.stats(),
    queryFn: () => salesComplianceApi.getStats(),
  });
}

export function useAddToDnc() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (data: AddToDncRequest) => salesComplianceApi.addToDnc(data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: salesQueryKeys.compliance.all() });
      toast.success('Added to DNC list');
    },
    onError: () => {
      toast.error('Failed to add to DNC list');
    },
  });
}

export function useRemoveFromDnc() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ type, value }: { type: string; value: string }) =>
      salesComplianceApi.removeFromDnc(type, value),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: salesQueryKeys.compliance.all() });
      toast.success('Removed from DNC list');
    },
    onError: () => {
      toast.error('Failed to remove from DNC list');
    },
  });
}

export function useRecordConsent() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (data: RecordConsentRequest) => salesComplianceApi.recordConsent(data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: salesQueryKeys.compliance.all() });
      toast.success('Consent recorded');
    },
    onError: () => {
      toast.error('Failed to record consent');
    },
  });
}

// ============================================
// Analytics Hooks
// ============================================

export function useSalesDashboard(period?: string) {
  return useQuery({
    queryKey: salesQueryKeys.analytics.dashboard(period),
    queryFn: () => salesAnalyticsApi.getDashboard(period),
  });
}

export function useSalesFunnel(period?: string) {
  return useQuery({
    queryKey: salesQueryKeys.analytics.funnel(period),
    queryFn: () => salesAnalyticsApi.getFunnel(period),
  });
}

export function useSalesAnalytics(period?: string, groupBy?: string) {
  return useQuery({
    queryKey: salesQueryKeys.analytics.detailed(period, groupBy),
    queryFn: () => salesAnalyticsApi.getAnalytics({ period, groupBy }),
  });
}

// ============================================
// Provider Hooks
// ============================================

export function useSalesProviders() {
  return useQuery({
    queryKey: salesQueryKeys.providers.all(),
    queryFn: () => salesProviderApi.list(),
  });
}

export function useConfigureSalesProvider() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (data: ConfigureProviderRequest) => salesProviderApi.configure(data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: salesQueryKeys.providers.all() });
      toast.success('Provider configured');
    },
    onError: () => {
      toast.error('Failed to configure provider');
    },
  });
}

export function useTestSalesProvider() {
  return useMutation({
    mutationFn: (id: number) => salesProviderApi.test(id),
    onSuccess: (result) => {
      if (result.success) {
        toast.success('Provider test successful');
      } else {
        toast.error(result.message || 'Provider test failed');
      }
    },
    onError: () => {
      toast.error('Failed to test provider');
    },
  });
}
