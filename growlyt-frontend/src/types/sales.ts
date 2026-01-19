/**
 * Sales Engine Types - MOD-21
 * TypeScript types for AI Sales Engine module
 */

// ============================================
// Enums
// ============================================

export type SalesLeadStatus =
  | 'NEW'
  | 'VALIDATING'
  | 'VALIDATED'
  | 'ENRICHED'
  | 'SCORED'
  | 'CONTACTED'
  | 'QUALIFIED'
  | 'MEETING_SCHEDULED'
  | 'NEGOTIATION'
  | 'CONVERTED'
  | 'CLOSED_LOST'
  | 'DO_NOT_CONTACT'
  | 'NURTURE';

export type ValidationStatus = 'PENDING' | 'VALID' | 'INVALID' | 'UNKNOWN';

export type CallStatus =
  | 'QUEUED'
  | 'DIALING'
  | 'RINGING'
  | 'IN_PROGRESS'
  | 'ON_HOLD'
  | 'TRANSFERRING'
  | 'COMPLETED'
  | 'VOICEMAIL'
  | 'NO_ANSWER'
  | 'BUSY'
  | 'FAILED'
  | 'CANCELLED';

export type CallOutcome =
  | 'MEETING_BOOKED'
  | 'CALLBACK_REQUESTED'
  | 'INTERESTED'
  | 'NOT_INTERESTED'
  | 'WRONG_NUMBER'
  | 'VOICEMAIL_LEFT'
  | 'DNC_REQUESTED'
  | 'GATEKEEPER'
  | 'BUSY'
  | 'NO_ANSWER'
  | 'DISCONNECTED';

export type EmailStatus =
  | 'QUEUED'
  | 'SENT'
  | 'DELIVERED'
  | 'OPENED'
  | 'CLICKED'
  | 'REPLIED'
  | 'BOUNCED'
  | 'UNSUBSCRIBED'
  | 'SPAM'
  | 'FAILED'
  | 'CANCELLED';

export type MeetingStatus =
  | 'SCHEDULED'
  | 'CONFIRMED'
  | 'RESCHEDULED'
  | 'CANCELLED'
  | 'NO_SHOW'
  | 'COMPLETED';

export type LeadPriority = 'HOT' | 'WARM' | 'COLD' | 'UNSCORED';

export type AgentPersona = 'ENERGETIC' | 'CONSULTATIVE' | 'FRIENDLY' | 'PROFESSIONAL';

export type ScriptType =
  | 'COLD_CALL'
  | 'FOLLOW_UP'
  | 'QUALIFICATION'
  | 'DEMO'
  | 'CLOSING'
  | 'VOICEMAIL'
  | 'OBJECTION_HANDLER';

export type MeetingType =
  | 'DISCOVERY'
  | 'DEMO'
  | 'CONSULTATION'
  | 'FOLLOW_UP'
  | 'CLOSING'
  | 'ONBOARDING';

export type QueueStatus = 'PENDING' | 'IN_PROGRESS' | 'COMPLETED' | 'FAILED' | 'SKIPPED';

// ============================================
// Sales Lead Types
// ============================================

export interface SalesLead {
  id: number;
  email: string | null;
  phone: string | null;
  firstName: string | null;
  lastName: string | null;
  fullName: string | null;
  company: string | null;
  jobTitle: string | null;
  emailValidation: ValidationInfo;
  phoneValidation: ValidationInfo;
  enrichmentStatus: string | null;
  enrichment: EnrichmentData | null;
  scoring: ScoringInfo;
  status: SalesLeadStatus;
  statusDisplayName: string;
  statusChangedAt: string | null;
  outreach: OutreachInfo;
  assignedAgentId: number | null;
  assignedUserId: number | null;
  assignedUserName: string | null;
  source: string | null;
  sourceDetails: Record<string, unknown> | null;
  customFields: Record<string, unknown> | null;
  tags: string[];
  createdAt: string;
  updatedAt: string;
  // Convenience fields for frontend
  priority: LeadPriority;
  leadScore: number | null;
  emailValid?: boolean;
  phoneValid?: boolean;
  enrichedData?: {
    industry?: string;
    companySize?: string;
    revenue?: number;
    technologies?: string[];
  };
}

export interface ValidationInfo {
  status: string;
  deliverable?: boolean;
  format?: string;
  mxRecords?: boolean;
  disposable?: boolean;
  role?: boolean;
  catchAll?: boolean;
  provider?: string;
  type?: string;
  carrier?: string;
  lineType?: string;
  countryCode?: string;
  formatted?: string;
}

export interface EnrichmentData {
  person: PersonInfo | null;
  company: CompanyInfo | null;
}

export interface PersonInfo {
  fullName: string | null;
  linkedinUrl: string | null;
  title: string | null;
  seniority: string | null;
  department: string | null;
}

export interface CompanyInfo {
  name: string | null;
  industry: string | null;
  size: string | null;
  revenue: string | null;
  website?: string | null;
  linkedinUrl?: string | null;
  technologies?: string[];
}

export interface ScoringInfo {
  fitScore: number | null;
  intentScore: number | null;
  timingScore: number | null;
  totalScore: number | null;
  priority: LeadPriority | null;
  conversionProbability: number | null;
  predictedDealValue: number | null;
  bestContactTime: string | null;
  bestChannel: string | null;
}

export interface OutreachInfo {
  callAttempts: number;
  emailAttempts: number;
  smsAttempts: number;
  lastContactedAt: string | null;
  nextContactAt: string | null;
}

// ============================================
// Voice Agent Types
// ============================================

export interface VoiceAgent {
  id: number;
  name: string;
  description: string | null;
  persona: AgentPersona | null;
  voice: VoiceSettings;
  speechSettings: SpeechSettings;
  behavior: BehaviorSettings;
  performance: PerformanceMetrics;
  defaultScriptId: number | null;
  isActive: boolean;
  createdAt: string;
  updatedAt: string;
  // Convenience fields for frontend
  active?: boolean;
  ttsProvider?: string;
  voiceId?: string;
  language?: string;
  voiceSettings?: {
    speed: number;
    pitch: number;
    volume: number;
    stability: number;
    clarity: number;
  };
  defaultScript?: {
    id: number;
    name: string;
  };
  performanceMetrics?: {
    totalCalls: number;
    successRate: number;
    avgSentimentScore: number;
  };
}

export interface VoiceSettings {
  provider: string | null;
  voiceId: string | null;
  name: string | null;
  gender: string | null;
  language: string | null;
  accent: string | null;
}

export interface SpeechSettings {
  rate: number | null;
  pitch: number | null;
  emotion: string | null;
}

export interface BehaviorSettings {
  interruptionSensitivity: number | null;
  responseDelayMs: number | null;
  fillerWordsEnabled: boolean;
  backchannelEnabled: boolean;
  naturalFillersEnabled: boolean;
  emotionControlEnabled: boolean;
}

export interface PerformanceMetrics {
  callsMade: number;
  meetingsBooked: number;
  conversionRate: number | null;
}

export interface VoiceOption {
  voiceId: string;
  name: string;
  gender: string;
  language: string;
  accent: string;
  previewUrl: string | null;
}

// ============================================
// Sales Script Types
// ============================================

export interface SalesScript {
  id: number;
  name: string;
  description: string | null;
  type: ScriptType;
  typeDisplayName: string;
  industry: string | null;
  targetPersona: string | null;
  content: ScriptContent;
  variables: string[];
  performance: ScriptPerformance;
  isActive: boolean;
  isTemplate: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface ScriptContent {
  openingLines: string[];
  discoveryQuestions: string[];
  valuePropositions: Array<Record<string, unknown>>;
  objectionHandlers: Record<string, string[]>;
  closingLines: string[];
  voicemailScript: string | null;
}

export interface ScriptPerformance {
  timesUsed: number;
  successRate: number | null;
  avgCallDuration: number | null;
}

// ============================================
// Voice Call Types
// ============================================

export interface VoiceCall {
  id: number;
  lead: LeadSummary | null;
  agent: AgentSummary | null;
  timing: TimingInfo;
  status: CallStatus;
  statusDisplayName: string;
  outcome: CallOutcome | null;
  outcomeDisplayName: string | null;
  outcomeDetails: string | null;
  recording: RecordingInfo | null;
  analysis: AnalysisInfo | null;
  provider: string | null;
  providerCallId: string | null;
  providerCost: number | null;
  recordingConsentGiven: boolean;
  dncRequested: boolean;
  createdAt: string;
  // Convenience fields for frontend
  phoneNumber?: string;
  voiceAgent?: AgentSummary;
  durationSeconds?: number;
  startedAt?: string;
  transcriptPreview?: string;
  analysisInfo?: {
    sentimentScore: number;
    conversionProbability: number;
    summary?: string;
    keyMoments?: KeyMoment[];
  };
}

export interface LeadSummary {
  id: number;
  name: string | null;
  company: string | null;
  phone: string | null;
  email?: string | null;
  priority?: LeadPriority | null;
  // Convenience fields for frontend
  firstName?: string;
  lastName?: string;
}

export interface AgentSummary {
  id: number;
  name: string;
}

export interface ScriptSummary {
  id: number;
  name: string;
}

export interface TimingInfo {
  scheduledAt: string | null;
  startedAt: string | null;
  answeredAt: string | null;
  endedAt: string | null;
  durationSeconds: number | null;
  talkTimeSeconds: number | null;
}

export interface RecordingInfo {
  url: string;
  durationSeconds: number | null;
}

export interface AnalysisInfo {
  sentimentOverall: number | null;
  talkRatio: number | null;
  objectionsRaised: string[];
  objectionsHandled: boolean;
  keyMoments: KeyMoment[];
  qualificationScore: number | null;
  nextBestAction: string | null;
}

export interface KeyMoment {
  time: number;
  type: string;
  text: string;
}

export interface CallTranscript {
  callId: number;
  transcript: TranscriptData;
  summary: string | null;
  // Convenience fields for frontend
  entries?: TranscriptEntry[];
}

export interface TranscriptEntry {
  speaker: 'AGENT' | 'LEAD';
  text: string;
  timestamp?: string;
}

export interface TranscriptData {
  fullText: string | null;
  segments: TranscriptSegment[];
}

export interface TranscriptSegment {
  speaker: string;
  text: string;
  startTime: number | null;
  endTime: number | null;
  sentiment: number | null;
}

export interface CallQueue {
  id: number;
  lead: LeadSummary | null;
  agent: AgentSummary | null;
  script: ScriptSummary | null;
  priority: LeadPriority | null;
  priorityDisplayName: string | null;
  status: QueueStatus;
  statusDisplayName: string;
  scheduling: QueueSchedulingInfo;
  context: Record<string, unknown> | null;
  resultCallId: number | null;
  failureReason: string | null;
  createdAt: string;
  // Convenience fields for frontend
  leadId?: number;
  agentId?: number;
}

// Alias for frontend usage
export type CallQueueItem = CallQueue;

export interface QueueSchedulingInfo {
  scheduledAt: string | null;
  startedAt: string | null;
  completedAt: string | null;
  retryCount: number;
  maxRetries: number;
  nextRetryAt: string | null;
}

// ============================================
// Email Outreach Types
// ============================================

export interface EmailSequence {
  id: number;
  name: string;
  description: string | null;
  purpose: string | null;
  steps: SequenceStep[];
  settings: SequenceSettings;
  personalization: PersonalizationSettings;
  performance: EmailPerformanceMetrics;
  isActive: boolean;
  createdAt: string;
  updatedAt: string;
  // Convenience fields for frontend
  active?: boolean;
  performanceMetrics?: {
    totalEnrolled: number;
    totalSent: number;
    openRate: number;
    clickRate: number;
    replyRate: number;
  };
}

export interface SequenceStep {
  order: number;
  delayDays: number;
  delayHours: number;
  subject: string | null;
  body: string | null;
  type: string | null;
  conditions: string[] | null;
  // Convenience field for frontend
  stepNumber?: number;
}

export interface SequenceSettings {
  sendingWindow: SendingWindow;
  trackOpens: boolean;
  trackClicks: boolean;
  unsubscribeLink: boolean;
}

export interface SendingWindow {
  startHour: number | null;
  endHour: number | null;
  timezone: string | null;
  excludeWeekends: boolean;
}

export interface PersonalizationSettings {
  useAiPersonalization: boolean;
  fallbackValues: Record<string, string> | null;
}

export interface EmailPerformanceMetrics {
  totalSent: number;
  totalOpened: number;
  totalClicked: number;
  totalReplied: number;
  totalUnsubscribed: number;
  openRate: number | null;
  clickRate: number | null;
  replyRate: number | null;
}

export interface EmailOutreach {
  id: number;
  leadId: number | null;
  leadName: string | null;
  sequenceId: number | null;
  sequenceStep: number | null;
  subject: string | null;
  body: string | null;
  status: EmailStatus;
  statusDisplayName: string;
  tracking: EmailTrackingInfo;
  personalization: Record<string, unknown> | null;
  aiGenerated: boolean;
  scheduledAt: string | null;
  sentAt: string | null;
  createdAt: string;
}

export interface EmailTrackingInfo {
  openedAt: string | null;
  openCount: number | null;
  clickedAt: string | null;
  clickCount: number | null;
  repliedAt: string | null;
  bouncedAt: string | null;
  bounceType: string | null;
  unsubscribedAt: string | null;
}

export interface GeneratedEmail {
  subject: string;
  body: string;
  variables: string[];
  tone: string | null;
}

// ============================================
// Sales Meeting Types
// ============================================

export interface SalesMeeting {
  id: number;
  lead: LeadSummary | null;
  type: MeetingType;
  typeDisplayName: string;
  title: string | null;
  description: string | null;
  scheduling: SchedulingInfo;
  location: LocationInfo;
  status: MeetingStatus;
  statusDisplayName: string;
  attendees: Array<Record<string, unknown>>;
  calendar: CalendarInfo;
  reminders: ReminderInfo;
  outcome: OutcomeInfo;
  bookedByCallId: number | null;
  createdAt: string;
  updatedAt: string;
  // Convenience fields for frontend
  meetingType?: MeetingType | string;
  scheduledAt?: string;
  durationMinutes?: number;
  meetingUrl?: string | null;
}

export interface SchedulingInfo {
  startTime: string;
  endTime: string;
  timezone: string | null;
  durationMinutes: number | null;
}

export interface LocationInfo {
  type: string | null;
  address: string | null;
  meetingUrl: string | null;
  conferenceProvider: string | null;
  conferenceId: string | null;
}

export interface CalendarInfo {
  provider: string | null;
  eventId: string | null;
  calendarId: string | null;
}

export interface ReminderInfo {
  reminderSent: boolean;
  reminderSentAt: string | null;
  followUpSent: boolean;
  followUpSentAt: string | null;
}

export interface OutcomeInfo {
  notes: string | null;
  outcome: string | null;
  nextSteps: string | null;
}

export interface Availability {
  date: string;
  timezone: string;
  durationMinutes: number;
  slots: TimeSlot[];
}

export interface TimeSlot {
  startTime: string;
  endTime: string;
  available: boolean;
}

// ============================================
// Compliance Types
// ============================================

export interface ComplianceCheck {
  phone: string | null;
  email: string | null;
  phoneStatus: PhoneComplianceStatus;
  emailStatus: EmailComplianceStatus;
  consent: ConsentInfo;
  allowed: AllowedActions;
  // Convenience fields for frontend
  canCall?: boolean;
  canEmail?: boolean;
  isOnDnc?: boolean;
  tcpaCompliant?: boolean;
  hasConsent?: boolean;
  gdprCompliant?: boolean;
  isUnsubscribed?: boolean;
  hasEmailConsent?: boolean;
  restrictions?: string[];
}

export interface PhoneComplianceStatus {
  onDnc: boolean;
  dncAddedAt: string | null;
  dncReason: string | null;
  tcpaCompliant: boolean;
  lastCallAttempt: string | null;
}

export interface EmailComplianceStatus {
  onSuppression: boolean;
  suppressionAddedAt: string | null;
  suppressionReason: string | null;
  canSpamCompliant: boolean;
  gdprCompliant: boolean;
  lastEmailSent: string | null;
}

export interface ConsentInfo {
  call: ConsentStatus;
  email: ConsentStatus;
  sms: ConsentStatus;
}

export interface ConsentStatus {
  given: boolean;
  type: string | null;
  timestamp: string | null;
  source: string | null;
}

export interface AllowedActions {
  canCall: boolean;
  canEmail: boolean;
  canSms: boolean;
  restrictions: string[];
}

export interface SalesComplianceRecord {
  id: number;
  leadId: number | null;
  contactType: string;
  contactValue: string;
  dncListed: boolean;
  dncAddedAt: string | null;
  dncReason: string | null;
  dncSource: string | null;
  optedOut: boolean;
  optOutAt: string | null;
  optOutChannel: string | null;
  consentGiven: boolean;
  consentType: string | null;
  consentTimestamp: string | null;
  consentSource: string | null;
  consentText: string | null;
  consentIpAddress: string | null;
  tcpaCompliant: boolean;
  canSpamCompliant: boolean;
  gdprCompliant: boolean;
  lastContactAttempt: string | null;
  contactAttemptCount: number | null;
  createdAt: string;
  updatedAt: string;
  // Convenience fields for frontend
  type?: string;
  value?: string;
  reason?: string;
  source?: string;
}

export interface ComplianceStats {
  totalDnc: number;
  phoneDnc: number;
  emailSuppression: number;
  totalOptOuts: number;
  totalWithConsent: number;
  // Convenience fields for frontend
  totalCompliant?: number;
  totalPhoneDnc?: number;
  totalEmailDnc?: number;
  totalConsentRecords?: number;
}

// ============================================
// Analytics Types
// ============================================

export interface SalesDashboard {
  period: string;
  from: string;
  to: string;
  leads: LeadMetrics;
  calls: CallMetrics;
  emails: EmailMetrics;
  meetings: MeetingMetrics;
  dailyTrend: DailyMetric[];
  topAgents: TopPerformer[];
  topScripts: TopPerformer[];
  // Convenience fields for frontend dashboard
  totalLeads?: number;
  hotLeads?: number;
  totalCalls?: number;
  meetingsBooked?: number;
  dealsWon?: number;
}

export interface LeadMetrics {
  total: number;
  qualified: number;
  converted: number;
  conversionRate: number;
  hotLeads: number;
  byStatus: Record<string, number>;
}

export interface CallMetrics {
  total: number;
  connected: number;
  meetingsBooked: number;
  connectRate: number;
  bookingRate: number;
  totalMinutes: number;
  avgDurationSeconds: number;
}

export interface EmailMetrics {
  totalSent: number;
  opened: number;
  clicked: number;
  replied: number;
  bounced: number;
  openRate: number;
  clickRate: number;
  replyRate: number;
}

export interface MeetingMetrics {
  scheduled: number;
  completed: number;
  noShow: number;
  cancelled: number;
  showRate: number;
}

export interface DailyMetric {
  date: string;
  leads: number;
  calls: number;
  meetings: number;
  conversions: number;
}

export interface TopPerformer {
  id: number;
  name: string;
  metric: number;
  metricName: string;
}

export interface FunnelAnalytics {
  period: string;
  from: string;
  to: string;
  stages: FunnelStage[];
  overallConversionRate: number;
}

export interface FunnelStage {
  name: string;
  count: number;
  rate: number;
  // Convenience fields for frontend
  stage?: string;
  conversionRate?: number;
}

export interface SalesAnalytics {
  period: string;
  from: string;
  to: string;
  groupBy: string;
  summary: SummaryMetrics;
  dataPoints: AnalyticsDataPoint[];
}

export interface SummaryMetrics {
  totalLeads: number;
  totalCalls: number;
  totalEmails: number;
  totalMeetings: number;
  totalConverted: number;
  avgConnectRate: number;
  avgBookingRate: number;
}

export interface AnalyticsDataPoint {
  date: string;
  leads: number;
  calls: number;
  emails: number;
  meetings: number;
  conversions: number;
}

// ============================================
// Import/Export Types
// ============================================

export interface ImportLeadsResult {
  importId: number;
  totalRecords: number;
  importedRecords: number;
  duplicateRecords: number;
  errorRecords: number;
  errors: ImportError[];
}

export interface ImportError {
  row: number;
  field: string | null;
  message: string;
}

export interface ValidateLeadResult {
  leadId: number;
  emailValidation: EmailValidationResult | null;
  phoneValidation: PhoneValidationResult | null;
  overallStatus: string;
}

export interface EmailValidationResult {
  status: string;
  deliverable: boolean;
  format: string;
  mxRecords: boolean;
  disposable: boolean;
  role: boolean;
  catchAll: boolean;
  provider: string | null;
}

export interface PhoneValidationResult {
  status: string;
  type: string | null;
  carrier: string | null;
  lineType: string | null;
  countryCode: string | null;
  formatted: string | null;
}

export interface EnrichLeadResult {
  leadId: number;
  status: string;
  person: PersonData | null;
  company: CompanyData | null;
}

export interface PersonData {
  fullName: string | null;
  linkedinUrl: string | null;
  title: string | null;
  seniority: string | null;
  department: string | null;
}

export interface CompanyData {
  name: string | null;
  industry: string | null;
  size: string | null;
  revenue: string | null;
  website: string | null;
  linkedinUrl: string | null;
  technologies: string[] | null;
}

// ============================================
// Provider Types
// ============================================

export interface SalesAiProvider {
  id: number;
  providerCode: string;
  providerName: string;
  type: string;
  tier: string;
  qualityScore: number | null;
  latencyMs: number | null;
  costPerUnit: number | null;
  freeCredits: number | null;
  usedCredits: number | null;
  isEnabled: boolean;
  isDefault: boolean;
  healthStatus: string | null;
  lastHealthCheck: string | null;
  createdAt: string;
  updatedAt: string;
}
