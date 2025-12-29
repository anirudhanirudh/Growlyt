/**
 * Lead Management Types - MOD-07
 */

// ============================================
// Lead Enums
// ============================================

/**
 * Lead status enum
 */
export type LeadStatus =
  | 'NEW'
  | 'CONTACTED'
  | 'ENGAGED'
  | 'QUALIFIED'
  | 'CONVERTED'
  | 'LOST'
  | 'UNSUBSCRIBED'
  | 'WON';

/**
 * Lead source type enum
 */
export type LeadSourceType =
  | 'ORGANIC'
  | 'PAID_SEARCH'
  | 'SOCIAL_MEDIA'
  | 'REFERRAL'
  | 'EMAIL'
  | 'DIRECT'
  | 'FORM'
  | 'IMPORT'
  | 'API'
  | 'OTHER';

/**
 * Lead temperature enum - HOT >= 80, WARM >= 50, COLD < 50
 */
export type LeadTemperature = 'HOT' | 'WARM' | 'COLD';

/**
 * Nurture status enum
 */
export type NurtureStatus = 'NONE' | 'ACTIVE' | 'PAUSED' | 'COMPLETED' | 'EXITED' | 'UNSUBSCRIBED';

/**
 * Step type enum for nurture sequences
 */
export type StepType = 'EMAIL' | 'WAIT' | 'CONDITION' | 'ACTION';

/**
 * Email send status enum
 */
export type EmailSendStatus = 'PENDING' | 'SENT' | 'DELIVERED' | 'OPENED' | 'CLICKED' | 'BOUNCED' | 'FAILED' | 'UNSUBSCRIBED';

/**
 * Form type enum (purpose of the form)
 */
export type FormType = 'CONTACT' | 'NEWSLETTER' | 'LEAD_MAGNET' | 'BOOKING' | 'SURVEY' | 'CUSTOM';

/**
 * Form display type enum (how the form is rendered)
 */
export type FormDisplayType = 'INLINE' | 'POPUP' | 'SLIDE_IN' | 'FULL_PAGE' | 'EMBEDDED';

/**
 * Trigger type enum
 */
export type TriggerType = 'MANUAL' | 'FORM_SUBMISSION' | 'TAG_ADDED' | 'SCORE_REACHED' | 'STATUS_CHANGE' | 'WEBHOOK';

/**
 * Condition type enum
 */
export type ConditionType = 'EMAIL_OPENED' | 'EMAIL_CLICKED' | 'SCORE_ABOVE' | 'SCORE_BELOW' | 'TAG_EXISTS' | 'STATUS_EQUALS' | 'CUSTOM';

/**
 * Action type enum
 */
export type ActionType = 'ADD_TAG' | 'REMOVE_TAG' | 'UPDATE_SCORE' | 'UPDATE_STATUS' | 'ASSIGN_TO' | 'NOTIFY_USER' | 'WEBHOOK';

/**
 * Scoring category enum
 */
export type ScoringCategory = 'ENGAGEMENT' | 'DEMOGRAPHIC' | 'BEHAVIOR' | 'FIRMOGRAPHIC' | 'CUSTOM';

// ============================================
// Lead Models
// ============================================

/**
 * Lead model
 */
export interface Lead {
  id: string;
  organizationId: string;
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
  status: LeadStatus;
  source: LeadSourceType;
  sourceDetail?: string;
  referrerUrl?: string;
  landingPage?: string;
  utmSource?: string;
  utmMedium?: string;
  utmCampaign?: string;
  utmTerm?: string;
  utmContent?: string;
  score: number;
  temperature: LeadTemperature;
  tags: string[];
  customFields?: Record<string, unknown>;
  nurtureStatus: NurtureStatus;
  nurtureSequenceId?: string;
  nurtureStep?: number;
  nurtureNextStepAt?: string;
  assignedTo?: string;
  assignedAt?: string;
  convertedAt?: string;
  statusChangedAt?: string;
  lastActivityAt?: string;
  createdAt: string;
  updatedAt: string;
}

/**
 * Lead list item (lighter version for tables)
 */
export interface LeadListItem {
  id: string;
  email: string;
  firstName?: string;
  lastName?: string;
  fullName?: string;
  company?: string;
  status: LeadStatus;
  source: LeadSourceType;
  score: number;
  temperature: LeadTemperature;
  tags: string[];
  nurtureStatus: NurtureStatus;
  lastActivityAt?: string;
  createdAt: string;
}

/**
 * Lead activity model
 */
export interface LeadActivity {
  id: string;
  leadId: string;
  activityType: string;
  activityData?: Record<string, unknown>;
  ipAddress?: string;
  userAgent?: string;
  pageUrl?: string;
  createdAt: string;
}

/**
 * Lead note model
 */
export interface LeadNote {
  id: string;
  leadId: string;
  content: string;
  createdBy?: string;
  createdByName?: string;
  createdAt: string;
}

/**
 * Lead stats model
 */
export interface LeadStats {
  totalLeads: number;
  newLeads: number;
  hotLeads: number;
  warmLeads: number;
  coldLeads: number;
  convertedLeads: number;
  avgScore: number;
  leadsThisWeek: number;
  leadsThisMonth: number;
  conversionRate: number;
}

/**
 * Score breakdown item
 */
export interface ScoreBreakdownItem {
  ruleId: string;
  ruleName: string;
  category: ScoringCategory;
  points: number;
  reason: string;
}

/**
 * Score breakdown response
 */
export interface ScoreBreakdown {
  leadId: string;
  totalScore: number;
  temperature: LeadTemperature;
  breakdown: ScoreBreakdownItem[];
}

// ============================================
// Scoring Rule Models
// ============================================

/**
 * Lead scoring rule model
 */
export interface LeadScoringRule {
  id: string;
  organizationId: string;
  name: string;
  description?: string;
  category: ScoringCategory;
  condition: string;
  conditionConfig?: Record<string, unknown>;
  points: number;
  isActive: boolean;
  priority: number;
  createdAt: string;
  updatedAt: string;
}

// ============================================
// Capture Form Models
// ============================================

/**
 * Form field model
 */
export interface FormField {
  id: string;
  name: string;
  label: string;
  type: 'text' | 'email' | 'phone' | 'textarea' | 'select' | 'checkbox' | 'radio' | 'hidden' | 'date' | 'number' | 'url';
  placeholder?: string;
  required: boolean;
  validation?: {
    pattern?: string;
    minLength?: number;
    maxLength?: number;
    min?: number;
    max?: number;
  };
  options?: string[];
  defaultValue?: string;
  sortOrder: number;
}

/**
 * Capture form model
 */
export interface CaptureForm {
  id: string;
  organizationId: string;
  name: string;
  description?: string;
  formType: FormType;
  fields: FormField[];
  styling: Record<string, unknown>;
  settings: {
    submitButtonText?: string;
    successMessage?: string;
    redirectUrl?: string;
    doubleOptIn?: boolean;
    assignTo?: string;
    addTags?: string[];
    enrollSequence?: string;
  };
  triggerRules?: Record<string, unknown>;
  isActive: boolean;
  submissionCount: number;
  conversionRate?: number;
  createdAt: string;
  updatedAt: string;
}

/**
 * Form submission model
 */
export interface FormSubmission {
  id: string;
  formId: string;
  leadId?: string;
  data: Record<string, unknown>;
  ipAddress?: string;
  userAgent?: string;
  pageUrl?: string;
  createdAt: string;
}

// ============================================
// Nurture Sequence Models
// ============================================

/**
 * Nurture sequence model
 */
export interface NurtureSequence {
  id: string;
  organizationId: string;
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
  isActive: boolean;
  stepCount: number;
  enrolledCount: number;
  completedCount: number;
  steps?: NurtureStep[];
  createdAt: string;
  updatedAt: string;
}

/**
 * Nurture step model
 */
export interface NurtureStep {
  id: string;
  sequenceId: string;
  stepNumber: number;
  name?: string;
  stepType: StepType;
  delayDays: number;
  delayHours: number;
  delayMinutes: number;
  totalDelayHours: number;
  // Email step fields
  emailTemplateId?: string;
  emailSubject?: string;
  emailContent?: string;
  // Condition step fields
  conditionType?: ConditionType;
  conditionConfig?: Record<string, unknown>;
  trueNextStep?: number;
  falseNextStep?: number;
  // Action step fields
  actionType?: ActionType;
  actionConfig?: Record<string, unknown>;
  isActive: boolean;
  createdAt: string;
  updatedAt: string;
}

/**
 * Nurture enrollment model
 */
export interface NurtureEnrollment {
  id: string;
  sequenceId: string;
  leadId: string;
  status: 'ACTIVE' | 'PAUSED' | 'COMPLETED' | 'EXITED';
  currentStep: number;
  nextStepAt?: string;
  pausedAt?: string;
  completedAt?: string;
  exitedAt?: string;
  exitReason?: string;
  emailsSent: number;
  emailsOpened: number;
  emailsClicked: number;
  createdAt: string;
  updatedAt: string;
}

// ============================================
// Email Template Models
// ============================================

/**
 * Email template model
 */
export interface EmailTemplate {
  id: string;
  organizationId: string;
  name: string;
  description?: string;
  subject: string;
  htmlContent: string;
  textContent?: string;
  variables: string[];
  category?: string;
  isActive: boolean;
  isDefault: boolean;
  sendCount: number;
  openRate?: number;
  clickRate?: number;
  createdAt: string;
  updatedAt: string;
}

/**
 * Email preview response
 */
export interface EmailPreview {
  subject: string;
  htmlContent: string;
  textContent?: string;
}

/**
 * Email send record model
 */
export interface EmailSend {
  id: string;
  organizationId: string;
  leadId: string;
  templateId?: string;
  sequenceId?: string;
  stepId?: string;
  toEmail: string;
  subject: string;
  fromEmail?: string;
  fromName?: string;
  replyTo?: string;
  status: EmailSendStatus;
  sentAt?: string;
  deliveredAt?: string;
  openedAt?: string;
  clickedAt?: string;
  bouncedAt?: string;
  bounceReason?: string;
  unsubscribedAt?: string;
  createdAt: string;
}

// ============================================
// Embed Code Types
// ============================================

/**
 * Embed code response
 */
export interface EmbedCode {
  html: string;
  javascript: string;
  iframe: string;
}
