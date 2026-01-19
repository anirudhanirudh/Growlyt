/**
 * Sales Engine API Client - MOD-21
 * API methods for AI Sales Engine module
 */
import { api } from './client';
import type {
  SalesLead,
  VoiceAgent,
  SalesScript,
  VoiceCall,
  CallTranscript,
  CallQueue,
  EmailSequence,
  EmailOutreach,
  GeneratedEmail,
  SalesMeeting,
  Availability,
  ComplianceCheck,
  SalesComplianceRecord,
  ComplianceStats,
  SalesDashboard,
  FunnelAnalytics,
  SalesAnalytics,
  ImportLeadsResult,
  ValidateLeadResult,
  EnrichLeadResult,
  VoiceOption,
  SalesAiProvider,
} from '@/types/sales';
import type { PagedResponse } from '@/types/api';

// ============================================
// Sales Lead API
// ============================================

export const salesLeadApi = {
  create: (data: CreateSalesLeadRequest) =>
    api.post<SalesLead>('/sales/leads', data),

  get: (id: number) =>
    api.get<SalesLead>(`/sales/leads/${id}`),

  list: (params?: {
    status?: string;
    priority?: string;
    search?: string;
    page?: number;
    size?: number;
  }) =>
    api.get<PagedResponse<SalesLead>>('/sales/leads', { params }),

  update: (id: number, data: CreateSalesLeadRequest) =>
    api.put<SalesLead>(`/sales/leads/${id}`, data),

  delete: (id: number) =>
    api.delete<void>(`/sales/leads/${id}`),

  import: (data: ImportLeadsRequest) =>
    api.post<ImportLeadsResult>('/sales/leads/import', data),

  validate: (id: number) =>
    api.post<ValidateLeadResult>(`/sales/leads/${id}/validate`),

  batchValidate: () =>
    api.post<void>('/sales/leads/batch-validate'),

  enrich: (id: number) =>
    api.post<EnrichLeadResult>(`/sales/leads/${id}/enrich`),

  batchEnrich: () =>
    api.post<void>('/sales/leads/batch-enrich'),

  score: (id: number) =>
    api.post<SalesLead>(`/sales/leads/${id}/score`),

  getHotLeads: (limit?: number) =>
    api.get<SalesLead[]>('/sales/leads/hot', { params: { limit: limit || 10 } }),

  getPendingValidation: () =>
    api.get<SalesLead[]>('/sales/leads/pending-validation'),
};

// ============================================
// Voice Agent API
// ============================================

export const voiceAgentApi = {
  create: (data: CreateVoiceAgentRequest) =>
    api.post<VoiceAgent>('/sales/agents', data),

  get: (id: number) =>
    api.get<VoiceAgent>(`/sales/agents/${id}`),

  list: (params?: { activeOnly?: boolean; page?: number; size?: number }) =>
    api.get<PagedResponse<VoiceAgent>>('/sales/agents', { params }),

  update: (id: number, data: CreateVoiceAgentRequest) =>
    api.put<VoiceAgent>(`/sales/agents/${id}`, data),

  delete: (id: number) =>
    api.delete<void>(`/sales/agents/${id}`),

  previewVoice: (data: VoicePreviewRequest) =>
    api.post<VoicePreviewResponse>('/sales/agents/preview-voice', data),

  listVoices: (params?: { provider?: string; language?: string }) =>
    api.get<VoiceOption[]>('/sales/agents/voices', { params }),

  cloneVoice: (id: number, audioUrl: string) =>
    api.post<VoiceAgent>(`/sales/agents/${id}/clone-voice`, null, {
      params: { audioUrl },
    }),

  configureBehavior: (id: number, settings: Record<string, unknown>) =>
    api.put<VoiceAgent>(`/sales/agents/${id}/behavior`, settings),

  setDefaultScript: (id: number, scriptId: number) =>
    api.put<VoiceAgent>(`/sales/agents/${id}/default-script`, null, {
      params: { scriptId },
    }),

  getTopPerformers: (limit?: number) =>
    api.get<VoiceAgent[]>('/sales/agents/top-performers', {
      params: { limit: limit || 5 },
    }),
};

// ============================================
// Sales Script API
// ============================================

export const salesScriptApi = {
  create: (data: CreateSalesScriptRequest) =>
    api.post<SalesScript>('/sales/scripts', data),

  get: (id: number) =>
    api.get<SalesScript>(`/sales/scripts/${id}`),

  list: (params?: {
    type?: string;
    includeTemplates?: boolean;
    page?: number;
    size?: number;
  }) =>
    api.get<PagedResponse<SalesScript>>('/sales/scripts', { params }),

  update: (id: number, data: CreateSalesScriptRequest) =>
    api.put<SalesScript>(`/sales/scripts/${id}`, data),

  delete: (id: number) =>
    api.delete<void>(`/sales/scripts/${id}`),

  generate: (data: GenerateScriptRequest) =>
    api.post<SalesScript>('/sales/scripts/generate', data),

  listTemplates: (params?: { type?: string; industry?: string }) =>
    api.get<SalesScript[]>('/sales/scripts/templates', { params }),

  createFromTemplate: (templateId: number, name?: string) =>
    api.post<SalesScript>(`/sales/scripts/templates/${templateId}/create`, null, {
      params: name ? { name } : undefined,
    }),

  saveAsTemplate: (id: number) =>
    api.post<SalesScript>(`/sales/scripts/${id}/save-as-template`),

  getTopPerformers: (params?: { type?: string; limit?: number }) =>
    api.get<SalesScript[]>('/sales/scripts/top-performers', { params }),
};

// ============================================
// Voice Call API
// ============================================

export const voiceCallApi = {
  initiate: (data: InitiateCallRequest) =>
    api.post<VoiceCall>('/sales/calls', data),

  get: (id: number) =>
    api.get<VoiceCall>(`/sales/calls/${id}`),

  list: (params?: {
    leadId?: number;
    agentId?: number;
    status?: string;
    from?: string;
    to?: string;
    page?: number;
    size?: number;
  }) =>
    api.get<PagedResponse<VoiceCall>>('/sales/calls', { params }),

  updateStatus: (id: number, status: string, metadata?: Record<string, unknown>) =>
    api.put<VoiceCall>(`/sales/calls/${id}/status`, metadata, { params: { status } }),

  endCall: (id: number, outcome?: string, outcomeDetails?: string) =>
    api.post<void>(`/sales/calls/${id}/end`, null, {
      params: { outcome, outcomeDetails },
    }),

  getActiveCalls: () =>
    api.get<VoiceCall[]>('/sales/calls/active'),

  getRecording: (id: number) =>
    api.get<{ url: string }>(`/sales/calls/${id}/recording`),

  transcribe: (id: number) =>
    api.post<void>(`/sales/calls/${id}/transcribe`),

  getTranscript: (id: number) =>
    api.get<CallTranscript>(`/sales/calls/${id}/transcript`),

  analyze: (id: number) =>
    api.post<void>(`/sales/calls/${id}/analyze`),

  // Queue operations
  addToQueue: (data: AddToQueueRequest) =>
    api.post<CallQueue>('/sales/calls/queue', data),

  getQueue: (params?: {
    status?: string;
    priority?: string;
    page?: number;
    size?: number;
  }) =>
    api.get<PagedResponse<CallQueue>>('/sales/calls/queue', { params }),

  removeFromQueue: (queueId: number) =>
    api.delete<void>(`/sales/calls/queue/${queueId}`),

  processNextInQueue: (agentId?: number) =>
    api.post<CallQueue | null>('/sales/calls/queue/process-next', null, {
      params: agentId ? { agentId } : undefined,
    }),
};

// ============================================
// Email Outreach API
// ============================================

export const emailOutreachApi = {
  // Sequences
  createSequence: (data: CreateEmailSequenceRequest) =>
    api.post<EmailSequence>('/sales/emails/sequences', data),

  getSequence: (id: number) =>
    api.get<EmailSequence>(`/sales/emails/sequences/${id}`),

  listSequences: (params?: { activeOnly?: boolean; page?: number; size?: number }) =>
    api.get<PagedResponse<EmailSequence>>('/sales/emails/sequences', { params }),

  updateSequence: (id: number, data: CreateEmailSequenceRequest) =>
    api.put<EmailSequence>(`/sales/emails/sequences/${id}`, data),

  deleteSequence: (id: number) =>
    api.delete<void>(`/sales/emails/sequences/${id}`),

  // Sending
  sendEmail: (data: SendEmailRequest) =>
    api.post<EmailOutreach>('/sales/emails/send', data),

  generateEmail: (data: GenerateEmailRequest) =>
    api.post<GeneratedEmail>('/sales/emails/generate', data),

  // Enrollment
  enrollInSequence: (sequenceId: number, leadId: number) =>
    api.post<void>(`/sales/emails/sequences/${sequenceId}/enroll/${leadId}`),

  unenrollFromSequence: (sequenceId: number, leadId: number) =>
    api.post<void>(`/sales/emails/sequences/${sequenceId}/unenroll/${leadId}`),

  // Tracking
  trackOpen: (emailId: number) =>
    api.post<void>(`/sales/emails/track/open/${emailId}`),

  trackClick: (emailId: number, link?: string) =>
    api.post<void>(`/sales/emails/track/click/${emailId}`, null, {
      params: link ? { link } : undefined,
    }),

  trackReply: (emailId: number) =>
    api.post<void>(`/sales/emails/track/reply/${emailId}`),

  trackBounce: (emailId: number, bounceType: string) =>
    api.post<void>(`/sales/emails/track/bounce/${emailId}`, null, {
      params: { bounceType },
    }),

  trackUnsubscribe: (emailId: number) =>
    api.post<void>(`/sales/emails/track/unsubscribe/${emailId}`),
};

// ============================================
// Sales Meeting API
// ============================================

export const salesMeetingApi = {
  create: (data: CreateMeetingRequest) =>
    api.post<SalesMeeting>('/sales/meetings', data),

  createFromCall: (callId: number, data: CreateMeetingRequest) =>
    api.post<SalesMeeting>(`/sales/meetings/from-call/${callId}`, data),

  get: (id: number) =>
    api.get<SalesMeeting>(`/sales/meetings/${id}`),

  list: (params?: {
    leadId?: number;
    status?: string;
    from?: string;
    to?: string;
    page?: number;
    size?: number;
  }) =>
    api.get<PagedResponse<SalesMeeting>>('/sales/meetings', { params }),

  update: (id: number, data: CreateMeetingRequest) =>
    api.put<SalesMeeting>(`/sales/meetings/${id}`, data),

  reschedule: (id: number, data: RescheduleMeetingRequest) =>
    api.post<SalesMeeting>(`/sales/meetings/${id}/reschedule`, data),

  cancel: (id: number, data?: CancelMeetingRequest) =>
    api.post<SalesMeeting>(`/sales/meetings/${id}/cancel`, data || {}),

  confirm: (id: number) =>
    api.post<SalesMeeting>(`/sales/meetings/${id}/confirm`),

  complete: (id: number, params?: { outcome?: string; notes?: string; nextSteps?: string }) =>
    api.post<SalesMeeting>(`/sales/meetings/${id}/complete`, null, { params }),

  markNoShow: (id: number) =>
    api.post<SalesMeeting>(`/sales/meetings/${id}/no-show`),

  getAvailability: (params: { date: string; durationMinutes?: number; timezone?: string }) =>
    api.get<Availability>('/sales/meetings/availability', { params }),

  getUpcoming: (days?: number) =>
    api.get<SalesMeeting[]>('/sales/meetings/upcoming', {
      params: { days: days || 7 },
    }),

  getToday: () =>
    api.get<SalesMeeting[]>('/sales/meetings/today'),
};

// ============================================
// Compliance API
// ============================================

export const salesComplianceApi = {
  check: (params: { phone?: string; email?: string }) =>
    api.get<ComplianceCheck>('/sales/compliance/check', { params }),

  checkLead: (leadId: number) =>
    api.get<ComplianceCheck>(`/sales/compliance/check/lead/${leadId}`),

  canCall: (phone: string) =>
    api.get<{ canCall: boolean }>('/sales/compliance/can-call', { params: { phone } }),

  canEmail: (email: string) =>
    api.get<{ canEmail: boolean }>('/sales/compliance/can-email', { params: { email } }),

  addToDnc: (data: AddToDncRequest) =>
    api.post<void>('/sales/compliance/dnc', data),

  removeFromDnc: (type: string, value: string) =>
    api.delete<void>('/sales/compliance/dnc', { params: { type, value } }),

  getDncList: (params?: { type?: string; page?: number; size?: number }) =>
    api.get<PagedResponse<SalesComplianceRecord>>('/sales/compliance/dnc', { params }),

  bulkAddToDnc: (data: AddToDncRequest[]) =>
    api.post<void>('/sales/compliance/dnc/bulk', data),

  recordConsent: (data: RecordConsentRequest) =>
    api.post<void>('/sales/compliance/consent', data),

  revokeConsent: (params: { contactType: string; contactValue: string; channel?: string }) =>
    api.post<void>('/sales/compliance/consent/revoke', null, { params }),

  markTcpaCompliant: (phone: string, compliant: boolean) =>
    api.post<void>(`/sales/compliance/tcpa/${encodeURIComponent(phone)}`, null, {
      params: { compliant },
    }),

  markGdprCompliant: (email: string, compliant: boolean) =>
    api.post<void>(`/sales/compliance/gdpr/${encodeURIComponent(email)}`, null, {
      params: { compliant },
    }),

  getStats: () =>
    api.get<ComplianceStats>('/sales/compliance/stats'),
};

// ============================================
// Sales Analytics API
// ============================================

export const salesAnalyticsApi = {
  getDashboard: (period?: string) =>
    api.get<SalesDashboard>('/sales/analytics/dashboard', {
      params: { period: period || '7d' },
    }),

  getFunnel: (period?: string) =>
    api.get<FunnelAnalytics>('/sales/analytics/funnel', {
      params: { period: period || '30d' },
    }),

  getAnalytics: (params?: { period?: string; groupBy?: string }) =>
    api.get<SalesAnalytics>('/sales/analytics', {
      params: {
        period: params?.period || '7d',
        groupBy: params?.groupBy || 'day',
      },
    }),
};

// ============================================
// Provider API
// ============================================

export const salesProviderApi = {
  list: () =>
    api.get<SalesAiProvider[]>('/sales/providers'),

  get: (id: number) =>
    api.get<SalesAiProvider>(`/sales/providers/${id}`),

  configure: (data: ConfigureProviderRequest) =>
    api.post<SalesAiProvider>('/sales/providers', data),

  test: (id: number) =>
    api.post<{ success: boolean; message: string; latencyMs?: number }>(
      `/sales/providers/${id}/test`
    ),

  delete: (id: number) =>
    api.delete<void>(`/sales/providers/${id}`),
};

// ============================================
// Request Types
// ============================================

export interface CreateSalesLeadRequest {
  email?: string | null;
  phone?: string | null;
  firstName?: string | null;
  lastName?: string | null;
  company?: string | null;
  jobTitle?: string | null;
  source?: string | null;
  sourceDetails?: Record<string, unknown> | null;
  customFields?: Record<string, unknown> | null;
  tags?: string[] | null;
  assignedAgentId?: number | null;
}

export interface ImportLeadsRequest {
  leads?: CreateSalesLeadRequest[];
  source: string;
  skipDuplicates?: boolean;
  // Convenience fields for frontend (CSV data import)
  data?: string;
  fieldMapping?: Record<string, string>;
}

export interface CreateVoiceAgentRequest {
  name: string;
  description?: string | null;
  persona?: string | null;
  voiceSettings?: {
    provider?: string;
    voiceId?: string;
    language?: string | null;
    accent?: string | null;
    // Frontend voice settings
    speed?: number;
    pitch?: number;
    volume?: number;
    stability?: number;
    clarity?: number;
  };
  speechSettings?: {
    rate?: number | null;
    pitch?: number | null;
    emotion?: string | null;
    // Frontend speech settings
    pauseBetweenSentences?: number;
    emphasisLevel?: string;
    fillerWordsEnabled?: boolean;
    naturalPausesEnabled?: boolean;
  } | null;
  behavior?: {
    interruptionSensitivity?: number | null;
    responseDelayMs?: number | null;
    fillerWordsEnabled?: boolean | null;
    backchannelEnabled?: boolean | null;
    naturalFillersEnabled?: boolean | null;
    emotionControlEnabled?: boolean | null;
  } | null;
  behaviorSettings?: {
    interruptionSensitivity?: number | null;
    responseDelayMs?: number | null;
    fillerWordsEnabled?: boolean | null;
    backchannelEnabled?: boolean | null;
    naturalFillersEnabled?: boolean | null;
    emotionControlEnabled?: boolean | null;
    interruptionHandling?: string | null;
    // Frontend behavior settings
    silenceThresholdSeconds?: number;
    maxCallDurationMinutes?: number;
    transferToHumanEnabled?: boolean;
    transferTriggers?: string[];
  } | null;
  defaultScriptId?: number | null;
  // Convenience fields for frontend
  voiceId?: string;
  ttsProvider?: string;
  language?: string;
  active?: boolean;
}

export interface VoicePreviewRequest {
  text: string;
  provider?: string | null;
  voiceId?: string;
  rate?: number | null;
  pitch?: number | null;
  emotion?: string | null;
  settings?: {
    speed?: number;
    pitch?: number;
    volume?: number;
    stability?: number;
    clarity?: number;
  };
}

export interface VoicePreviewResponse {
  audioUrl: string;
  audioDurationSeconds: number;
  provider: string;
  voiceId: string;
}

export interface CreateSalesScriptRequest {
  name: string;
  description?: string | null;
  type: string;
  industry?: string | null;
  targetPersona?: string | null;
  content?: {
    openingLines?: string[] | null;
    discoveryQuestions?: string[] | null;
    valuePropositions?: Array<Record<string, unknown>> | null;
    objectionHandlers?: Record<string, string[]> | null;
    closingLines?: string[] | null;
    voicemailScript?: string | null;
  } | null;
  variables?: string[] | null;
}

export interface GenerateScriptRequest {
  type: string;
  industry?: string | null;
  targetPersona?: string | null;
  productDescription?: string | null;
  valuePropositions?: string[] | null;
  commonObjections?: string[] | null;
  tone?: string | null;
}

export interface InitiateCallRequest {
  leadId?: number;
  agentId?: number;
  scriptId?: number | null;
  fromNumber?: string | null;
  recordCall?: boolean | null;
  callbackUrl?: string | null;
  metadata?: Record<string, unknown> | null;
  // Convenience fields for frontend
  phoneNumber?: string;
}

export interface AddToQueueRequest {
  leadId: number;
  agentId?: number | null;
  scriptId?: number | null;
  priority?: string | null;
  scheduledAt?: string | null;
  maxRetries?: number | null;
  context?: Record<string, unknown> | null;
}

export interface CreateEmailSequenceRequest {
  name: string;
  description?: string | null;
  purpose?: string | null;
  steps: Array<Record<string, unknown>>;
  settings?: {
    sendingWindow?: {
      startHour?: number | null;
      endHour?: number | null;
      timezone?: string | null;
      excludeWeekends?: boolean | null;
    } | null;
    trackOpens?: boolean | null;
    trackClicks?: boolean | null;
    unsubscribeLink?: boolean | null;
  } | null;
  personalization?: {
    useAiPersonalization?: boolean | null;
    fallbackValues?: Record<string, string> | null;
  } | null;
  // Convenience fields for frontend
  active?: boolean;
}

export interface SendEmailRequest {
  leadId?: number;
  subject: string;
  body: string;
  sequenceId?: number | null;
  sequenceStep?: number | null;
  personalizationData?: Record<string, unknown> | null;
  scheduledAt?: string | null;
  // Convenience fields for frontend
  fromName?: string;
  fromEmail?: string;
}

export interface GenerateEmailRequest {
  leadId?: number | null;
  purpose: string;
  previousInteraction?: string | null;
  tone?: string | null;
  personalizationData?: Record<string, unknown> | null;
}

export interface CreateMeetingRequest {
  leadId?: number;
  type?: string;
  meetingType?: string;
  title?: string | null;
  description?: string | null;
  startTime?: string;
  scheduledAt?: string;
  endTime?: string | null;
  timezone?: string | null;
  durationMinutes?: number | null;
  location?: string | {
    type?: string | null;
    address?: string | null;
    meetingUrl?: string | null;
    conferenceProvider?: string | null;
  } | null;
  attendees?: Array<Record<string, unknown>> | null;
  // Convenience fields for frontend
  meetingUrl?: string;
  sendReminders?: boolean;
  reminderMinutes?: number[];
  notes?: string;
}

export interface RescheduleMeetingRequest {
  newStartTime: string;
  newEndTime?: string | null;
  reason?: string | null;
  // Convenience fields for frontend
  newScheduledAt?: string;
  notifyLead?: boolean;
}

export interface CancelMeetingRequest {
  reason?: string | null;
}

export interface AddToDncRequest {
  type: string;
  value: string;
  reason?: string | null;
  source?: string | null;
}

export interface RecordConsentRequest {
  leadId?: number | null;
  contactType: string;
  contactValue: string;
  consentGiven: boolean;
  consentType?: string | null;
  consentSource?: string | null;
  consentText?: string | null;
  ipAddress?: string | null;
}

export interface ConfigureProviderRequest {
  providerCode: string;
  apiKey?: string | null;
  apiEndpoint?: string | null;
  webhookUrl?: string | null;
  isSelfHosted?: boolean | null;
  selfHostedEndpoint?: string | null;
  costPerUnit?: number | null;
  freeCredits?: number | null;
  priority?: number | null;
  isEnabled?: boolean | null;
  isDefault?: boolean | null;
  additionalConfig?: Record<string, unknown> | null;
}
