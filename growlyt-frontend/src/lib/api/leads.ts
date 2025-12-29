/**
 * Lead Management API client - MOD-07
 */
import api from './client';
import type { PagedResponse } from '@/types/api';
import type {
  Lead,
  LeadListItem,
  LeadActivity,
  LeadNote,
  LeadStats,
  ScoreBreakdown,
  LeadScoringRule,
  CaptureForm,
  FormSubmission,
  NurtureSequence,
  NurtureStep,
  NurtureEnrollment,
  EmailTemplate,
  EmailPreview,
  EmbedCode,
  LeadStatus,
  LeadSourceType,
  LeadTemperature,
  ScoringCategory,
  FormType,
  StepType,
  TriggerType,
  ConditionType,
  ActionType,
  FormField,
} from '@/types/lead';

// ============================================
// Request Types
// ============================================

export interface CreateLeadRequest {
  email: string;
  firstName?: string;
  lastName?: string;
  phone?: string;
  company?: string;
  jobTitle?: string;
  website?: string;
  address?: string;
  city?: string;
  state?: string;
  country?: string;
  postalCode?: string;
  source?: LeadSourceType;
  sourceDetail?: string;
  tags?: string[];
  customFields?: Record<string, unknown>;
}

export interface UpdateLeadRequest {
  firstName?: string;
  lastName?: string;
  phone?: string;
  company?: string;
  jobTitle?: string;
  website?: string;
  address?: string;
  city?: string;
  state?: string;
  country?: string;
  postalCode?: string;
  status?: LeadStatus;
  tags?: string[];
  customFields?: Record<string, unknown>;
  assignedTo?: string;
}

export interface LeadCaptureRequest {
  formId: string;
  email: string;
  data?: Record<string, unknown>;
  pageUrl?: string;
  referrerUrl?: string;
  utmSource?: string;
  utmMedium?: string;
  utmCampaign?: string;
  utmTerm?: string;
  utmContent?: string;
}

export interface CreateLeadNoteRequest {
  content: string;
}

export interface LeadFilterParams {
  page?: number;
  size?: number;
  status?: LeadStatus;
  source?: LeadSourceType;
  temperature?: LeadTemperature;
  tag?: string;
  search?: string;
  assignedTo?: string;
  nurtureStatus?: string;
  dateFrom?: string;
  dateTo?: string;
  sort?: string;
  direction?: 'asc' | 'desc';
}

export interface CreateScoringRuleRequest {
  name: string;
  description?: string;
  category: ScoringCategory;
  condition: string;
  conditionConfig?: Record<string, unknown>;
  points: number;
  isActive?: boolean;
  priority?: number;
}

export interface CreateCaptureFormRequest {
  name: string;
  description?: string;
  formType: FormType;
  fields: FormField[] | Record<string, unknown>[];
  styling?: Record<string, unknown>;
  settings?: Record<string, unknown>;
  submitButtonText?: string;
  leadMagnetUrl?: string;
  autoAssignTo?: string;
  nurtureSequenceId?: string;
  tagsToAdd?: string[];
  notifyEmails?: string[];
  notifySlackWebhook?: string;
  websiteId?: string;
}

export interface CreateNurtureSequenceRequest {
  name: string;
  description?: string;
  triggerType: TriggerType;
  triggerConfig?: Record<string, unknown>;
  entryConditions?: Record<string, unknown>[];
  exitConditions?: Record<string, unknown>[];
  sendWindow?: {
    days?: string[];
    hours?: {
      start?: number;
      end?: number;
    };
  };
  timezone?: string;
  fromEmail?: string;
  fromName?: string;
  replyToEmail?: string;
  isActive?: boolean;
  steps?: CreateNurtureStepRequest[];
}

export interface CreateNurtureStepRequest {
  stepNumber?: number;
  name?: string;
  stepType: StepType;
  delayDays?: number;
  delayHours?: number;
  delayMinutes?: number;
  emailTemplateId?: string;
  emailSubject?: string;
  emailContent?: string;
  conditionType?: ConditionType;
  conditionConfig?: Record<string, unknown>;
  trueNextStep?: number;
  falseNextStep?: number;
  actionType?: ActionType;
  actionConfig?: Record<string, unknown>;
  isActive?: boolean;
}

export interface CreateEmailTemplateRequest {
  name: string;
  description?: string;
  subject: string;
  htmlContent: string;
  textContent?: string;
  category?: string;
  isActive?: boolean;
  isDefault?: boolean;
}

export interface EmailPreviewRequest {
  leadId?: string;
  sampleData?: Record<string, string>;
}

export interface SendTestEmailRequest {
  email: string;
  sampleData?: Record<string, string>;
}

// ============================================
// API Endpoints
// ============================================

const LEAD_ENDPOINTS = {
  // Leads
  LEADS: (orgId: string) => `/organizations/${orgId}/leads`,
  LEAD: (orgId: string, id: string) => `/organizations/${orgId}/leads/${id}`,
  LEAD_STATS: (orgId: string) => `/organizations/${orgId}/leads/stats`,
  LEAD_TAGS: (orgId: string, id: string) => `/organizations/${orgId}/leads/${id}/tags`,
  LEAD_STATUS: (orgId: string, id: string) => `/organizations/${orgId}/leads/${id}/status`,
  LEAD_ASSIGN: (orgId: string, id: string) => `/organizations/${orgId}/leads/${id}/assign`,
  LEAD_SCORE: (orgId: string, id: string) => `/organizations/${orgId}/leads/${id}/score`,
  LEAD_ACTIVITIES: (orgId: string, id: string) => `/organizations/${orgId}/leads/${id}/activities`,
  LEAD_NOTES: (orgId: string, id: string) => `/organizations/${orgId}/leads/${id}/notes`,
  LEAD_CAPTURE: '/leads/capture',

  // Scoring Rules
  SCORING_RULES: (orgId: string) => `/organizations/${orgId}/scoring-rules`,
  SCORING_RULE: (orgId: string, id: string) => `/organizations/${orgId}/scoring-rules/${id}`,
  SCORING_RULES_ACTIVE: (orgId: string) => `/organizations/${orgId}/scoring-rules/active`,
  SCORING_RULE_TOGGLE: (orgId: string, id: string) => `/organizations/${orgId}/scoring-rules/${id}/toggle`,
  RECALCULATE_SCORES: (orgId: string) => `/organizations/${orgId}/scoring-rules/recalculate`,

  // Capture Forms
  FORMS: (orgId: string) => `/organizations/${orgId}/forms`,
  FORM: (orgId: string, id: string) => `/organizations/${orgId}/forms/${id}`,
  FORMS_ACTIVE: (orgId: string) => `/organizations/${orgId}/forms/active`,
  FORM_TOGGLE: (orgId: string, id: string) => `/organizations/${orgId}/forms/${id}/toggle`,
  FORM_EMBED: (orgId: string, id: string) => `/organizations/${orgId}/forms/${id}/embed`,

  // Nurture Sequences
  SEQUENCES: (orgId: string) => `/organizations/${orgId}/sequences`,
  SEQUENCE: (orgId: string, id: string) => `/organizations/${orgId}/sequences/${id}`,
  SEQUENCES_ACTIVE: (orgId: string) => `/organizations/${orgId}/sequences/active`,
  SEQUENCE_ACTIVATE: (orgId: string, id: string) => `/organizations/${orgId}/sequences/${id}/activate`,
  SEQUENCE_DEACTIVATE: (orgId: string, id: string) => `/organizations/${orgId}/sequences/${id}/deactivate`,
  SEQUENCE_STEPS: (orgId: string, id: string) => `/organizations/${orgId}/sequences/${id}/steps`,
  SEQUENCE_STEP: (orgId: string, seqId: string, stepId: string) => `/organizations/${orgId}/sequences/${seqId}/steps/${stepId}`,
  SEQUENCE_ENROLL: (orgId: string, seqId: string, leadId: string) => `/organizations/${orgId}/sequences/${seqId}/enroll/${leadId}`,
  SEQUENCE_UNENROLL: (orgId: string, seqId: string, leadId: string) => `/organizations/${orgId}/sequences/${seqId}/unenroll/${leadId}`,

  // Email Templates
  TEMPLATES: (orgId: string) => `/organizations/${orgId}/email-templates`,
  TEMPLATE: (orgId: string, id: string) => `/organizations/${orgId}/email-templates/${id}`,
  TEMPLATES_ACTIVE: (orgId: string) => `/organizations/${orgId}/email-templates/active`,
  TEMPLATE_PREVIEW: (orgId: string, id: string) => `/organizations/${orgId}/email-templates/${id}/preview`,
  TEMPLATE_TEST: (orgId: string, id: string) => `/organizations/${orgId}/email-templates/${id}/test`,
};

// ============================================
// Lead API Functions
// ============================================

export const leadApi = {
  // List leads with filters
  list: (organizationId: string, params?: LeadFilterParams) =>
    api.get<PagedResponse<LeadListItem>>(LEAD_ENDPOINTS.LEADS(organizationId), { params }),

  // Get lead by ID
  get: (organizationId: string, leadId: string) =>
    api.get<Lead>(LEAD_ENDPOINTS.LEAD(organizationId, leadId)),

  // Get lead stats
  getStats: (organizationId: string) =>
    api.get<LeadStats>(LEAD_ENDPOINTS.LEAD_STATS(organizationId)),

  // Create lead
  create: (organizationId: string, data: CreateLeadRequest) =>
    api.post<Lead>(LEAD_ENDPOINTS.LEADS(organizationId), data),

  // Update lead
  update: (organizationId: string, leadId: string, data: UpdateLeadRequest) =>
    api.put<Lead>(LEAD_ENDPOINTS.LEAD(organizationId, leadId), data),

  // Delete lead
  delete: (organizationId: string, leadId: string) =>
    api.delete<void>(LEAD_ENDPOINTS.LEAD(organizationId, leadId)),

  // Add tag
  addTag: (organizationId: string, leadId: string, tag: string) =>
    api.post<Lead>(LEAD_ENDPOINTS.LEAD_TAGS(organizationId, leadId), null, { params: { tag } }),

  // Remove tag
  removeTag: (organizationId: string, leadId: string, tag: string) =>
    api.delete<Lead>(`${LEAD_ENDPOINTS.LEAD_TAGS(organizationId, leadId)}?tag=${encodeURIComponent(tag)}`),

  // Update status
  updateStatus: (organizationId: string, leadId: string, status: LeadStatus) =>
    api.post<Lead>(LEAD_ENDPOINTS.LEAD_STATUS(organizationId, leadId), null, { params: { status } }),

  // Assign lead
  assign: (organizationId: string, leadId: string, userId?: string) =>
    api.post<Lead>(LEAD_ENDPOINTS.LEAD_ASSIGN(organizationId, leadId), null, { params: { userId } }),

  // Get score breakdown
  getScoreBreakdown: (organizationId: string, leadId: string) =>
    api.get<ScoreBreakdown>(LEAD_ENDPOINTS.LEAD_SCORE(organizationId, leadId)),

  // Get activities
  getActivities: (organizationId: string, leadId: string, params?: { page?: number; size?: number }) =>
    api.get<PagedResponse<LeadActivity>>(LEAD_ENDPOINTS.LEAD_ACTIVITIES(organizationId, leadId), { params }),

  // Get notes
  getNotes: (organizationId: string, leadId: string, params?: { page?: number; size?: number }) =>
    api.get<PagedResponse<LeadNote>>(LEAD_ENDPOINTS.LEAD_NOTES(organizationId, leadId), { params }),

  // Add note
  addNote: (organizationId: string, leadId: string, data: CreateLeadNoteRequest) =>
    api.post<LeadNote>(LEAD_ENDPOINTS.LEAD_NOTES(organizationId, leadId), data),

  // Public capture endpoint (no auth required)
  capture: (data: LeadCaptureRequest) =>
    api.post<{ leadId: string; message: string }>(LEAD_ENDPOINTS.LEAD_CAPTURE, data),
};

// ============================================
// Scoring Rule API Functions
// ============================================

export const scoringRuleApi = {
  // List all rules
  list: (organizationId: string, params?: { page?: number; size?: number }) =>
    api.get<PagedResponse<LeadScoringRule>>(LEAD_ENDPOINTS.SCORING_RULES(organizationId), { params }),

  // Get active rules
  getActive: (organizationId: string) =>
    api.get<LeadScoringRule[]>(LEAD_ENDPOINTS.SCORING_RULES_ACTIVE(organizationId)),

  // Get rule by ID
  get: (organizationId: string, ruleId: string) =>
    api.get<LeadScoringRule>(LEAD_ENDPOINTS.SCORING_RULE(organizationId, ruleId)),

  // Create rule
  create: (organizationId: string, data: CreateScoringRuleRequest) =>
    api.post<LeadScoringRule>(LEAD_ENDPOINTS.SCORING_RULES(organizationId), data),

  // Update rule
  update: (organizationId: string, ruleId: string, data: CreateScoringRuleRequest) =>
    api.put<LeadScoringRule>(LEAD_ENDPOINTS.SCORING_RULE(organizationId, ruleId), data),

  // Delete rule
  delete: (organizationId: string, ruleId: string) =>
    api.delete<void>(LEAD_ENDPOINTS.SCORING_RULE(organizationId, ruleId)),

  // Toggle rule active status
  toggle: (organizationId: string, ruleId: string) =>
    api.post<LeadScoringRule>(LEAD_ENDPOINTS.SCORING_RULE_TOGGLE(organizationId, ruleId)),

  // Recalculate all lead scores
  recalculateAll: (organizationId: string) =>
    api.post<{ message: string; leadsUpdated: number }>(LEAD_ENDPOINTS.RECALCULATE_SCORES(organizationId)),
};

// ============================================
// Capture Form API Functions
// ============================================

export const captureFormApi = {
  // List all forms
  list: (organizationId: string, params?: { page?: number; size?: number }) =>
    api.get<PagedResponse<CaptureForm>>(LEAD_ENDPOINTS.FORMS(organizationId), { params }),

  // Get active forms
  getActive: (organizationId: string) =>
    api.get<CaptureForm[]>(LEAD_ENDPOINTS.FORMS_ACTIVE(organizationId)),

  // Get form by ID
  get: (organizationId: string, formId: string) =>
    api.get<CaptureForm>(LEAD_ENDPOINTS.FORM(organizationId, formId)),

  // Create form
  create: (organizationId: string, data: CreateCaptureFormRequest) =>
    api.post<CaptureForm>(LEAD_ENDPOINTS.FORMS(organizationId), data),

  // Update form
  update: (organizationId: string, formId: string, data: CreateCaptureFormRequest) =>
    api.put<CaptureForm>(LEAD_ENDPOINTS.FORM(organizationId, formId), data),

  // Delete form
  delete: (organizationId: string, formId: string) =>
    api.delete<void>(LEAD_ENDPOINTS.FORM(organizationId, formId)),

  // Toggle form active status
  toggle: (organizationId: string, formId: string) =>
    api.post<CaptureForm>(LEAD_ENDPOINTS.FORM_TOGGLE(organizationId, formId)),

  // Get embed code
  getEmbedCode: (organizationId: string, formId: string) =>
    api.get<EmbedCode>(LEAD_ENDPOINTS.FORM_EMBED(organizationId, formId)),
};

// ============================================
// Nurture Sequence API Functions
// ============================================

export const nurtureSequenceApi = {
  // List all sequences
  list: (organizationId: string, params?: { page?: number; size?: number }) =>
    api.get<PagedResponse<NurtureSequence>>(LEAD_ENDPOINTS.SEQUENCES(organizationId), { params }),

  // Get active sequences
  getActive: (organizationId: string) =>
    api.get<NurtureSequence[]>(LEAD_ENDPOINTS.SEQUENCES_ACTIVE(organizationId)),

  // Get sequence by ID (with steps)
  get: (organizationId: string, sequenceId: string) =>
    api.get<NurtureSequence>(LEAD_ENDPOINTS.SEQUENCE(organizationId, sequenceId)),

  // Create sequence
  create: (organizationId: string, data: CreateNurtureSequenceRequest) =>
    api.post<NurtureSequence>(LEAD_ENDPOINTS.SEQUENCES(organizationId), data),

  // Update sequence
  update: (organizationId: string, sequenceId: string, data: CreateNurtureSequenceRequest) =>
    api.put<NurtureSequence>(LEAD_ENDPOINTS.SEQUENCE(organizationId, sequenceId), data),

  // Delete sequence
  delete: (organizationId: string, sequenceId: string) =>
    api.delete<void>(LEAD_ENDPOINTS.SEQUENCE(organizationId, sequenceId)),

  // Activate sequence
  activate: (organizationId: string, sequenceId: string) =>
    api.post<NurtureSequence>(LEAD_ENDPOINTS.SEQUENCE_ACTIVATE(organizationId, sequenceId)),

  // Deactivate sequence
  deactivate: (organizationId: string, sequenceId: string) =>
    api.post<NurtureSequence>(LEAD_ENDPOINTS.SEQUENCE_DEACTIVATE(organizationId, sequenceId)),

  // Create step
  createStep: (organizationId: string, sequenceId: string, data: CreateNurtureStepRequest) =>
    api.post<NurtureStep>(LEAD_ENDPOINTS.SEQUENCE_STEPS(organizationId, sequenceId), data),

  // Update step
  updateStep: (organizationId: string, sequenceId: string, stepId: string, data: CreateNurtureStepRequest) =>
    api.put<NurtureStep>(LEAD_ENDPOINTS.SEQUENCE_STEP(organizationId, sequenceId, stepId), data),

  // Delete step
  deleteStep: (organizationId: string, sequenceId: string, stepId: string) =>
    api.delete<void>(LEAD_ENDPOINTS.SEQUENCE_STEP(organizationId, sequenceId, stepId)),

  // Enroll lead
  enrollLead: (organizationId: string, sequenceId: string, leadId: string) =>
    api.post<void>(LEAD_ENDPOINTS.SEQUENCE_ENROLL(organizationId, sequenceId, leadId)),

  // Unenroll lead
  unenrollLead: (organizationId: string, sequenceId: string, leadId: string, reason?: string) =>
    api.post<void>(LEAD_ENDPOINTS.SEQUENCE_UNENROLL(organizationId, sequenceId, leadId), null, { params: { reason } }),
};

// ============================================
// Email Template API Functions
// ============================================

export const emailTemplateApi = {
  // List all templates
  list: (organizationId: string, params?: { page?: number; size?: number }) =>
    api.get<PagedResponse<EmailTemplate>>(LEAD_ENDPOINTS.TEMPLATES(organizationId), { params }),

  // Get active templates
  getActive: (organizationId: string) =>
    api.get<EmailTemplate[]>(LEAD_ENDPOINTS.TEMPLATES_ACTIVE(organizationId)),

  // Get template by ID
  get: (organizationId: string, templateId: string) =>
    api.get<EmailTemplate>(LEAD_ENDPOINTS.TEMPLATE(organizationId, templateId)),

  // Create template
  create: (organizationId: string, data: CreateEmailTemplateRequest) =>
    api.post<EmailTemplate>(LEAD_ENDPOINTS.TEMPLATES(organizationId), data),

  // Update template
  update: (organizationId: string, templateId: string, data: CreateEmailTemplateRequest) =>
    api.put<EmailTemplate>(LEAD_ENDPOINTS.TEMPLATE(organizationId, templateId), data),

  // Delete template
  delete: (organizationId: string, templateId: string) =>
    api.delete<void>(LEAD_ENDPOINTS.TEMPLATE(organizationId, templateId)),

  // Preview template
  preview: (organizationId: string, templateId: string, data?: EmailPreviewRequest) =>
    api.post<EmailPreview>(LEAD_ENDPOINTS.TEMPLATE_PREVIEW(organizationId, templateId), data),

  // Send test email
  sendTest: (organizationId: string, templateId: string, data: SendTestEmailRequest) =>
    api.post<void>(LEAD_ENDPOINTS.TEMPLATE_TEST(organizationId, templateId), data),
};

// ============================================
// Export All APIs
// ============================================

export const leadsApi = {
  leads: leadApi,
  scoringRules: scoringRuleApi,
  captureForms: captureFormApi,
  nurtureSequences: nurtureSequenceApi,
  emailTemplates: emailTemplateApi,
};

export default leadsApi;
