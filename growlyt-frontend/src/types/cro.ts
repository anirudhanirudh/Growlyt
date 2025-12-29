/**
 * CRO Engine Types - MOD-09
 * Conversion Rate Optimization types for A/B testing, heatmaps, sessions, personalization, and form analytics
 */

// ============================================
// Enums
// ============================================

export type ExperimentStatus = 'DRAFT' | 'RUNNING' | 'PAUSED' | 'COMPLETED' | 'ARCHIVED';
export type ExperimentType = 'AB' | 'MULTIVARIATE' | 'REDIRECT';
export type HeatmapType = 'CLICK' | 'SCROLL' | 'MOVE' | 'ATTENTION';
export type DeviceType = 'DESKTOP' | 'TABLET' | 'MOBILE';
export type SessionEventType = 'CLICK' | 'SCROLL' | 'MOUSE_MOVE' | 'KEY_PRESS' | 'RESIZE' | 'NAVIGATION' | 'FORM_INTERACTION' | 'ERROR' | 'CUSTOM';
export type FormEventType = 'VIEW' | 'START' | 'FIELD_FOCUS' | 'FIELD_BLUR' | 'FIELD_ERROR' | 'FIELD_CHANGE' | 'SUBMIT' | 'SUBMIT_ERROR' | 'ABANDON';
export type SegmentType = 'CUSTOM' | 'BEHAVIOR' | 'DEMOGRAPHIC' | 'TECHNOGRAPHIC' | 'SOURCE';
export type CroRecommendationType = 'CTA' | 'LAYOUT' | 'COPY' | 'FORM' | 'NAVIGATION' | 'MOBILE' | 'SPEED' | 'TRUST' | 'OTHER';
export type RecommendationStatus = 'PENDING' | 'TESTING' | 'IMPLEMENTED' | 'DISMISSED';
export type ImpactLevel = 'LOW' | 'MEDIUM' | 'HIGH';

// ============================================
// Experiment Types
// ============================================

export interface Experiment {
  id: string;
  organizationId: string;
  websiteId: string;
  name: string;
  description?: string;
  hypothesis?: string;
  experimentType: ExperimentType;
  targetUrls: string[];
  trafficPercentage: number;
  status: ExperimentStatus;
  primaryGoal?: string;
  secondaryGoals?: string[];
  variants: ExperimentVariant[];
  startedAt?: string;
  endedAt?: string;
  createdAt: string;
  updatedAt: string;
  createdBy?: string;
  winningVariantId?: string;
}

export interface ExperimentVariant {
  id: string;
  experimentId: string;
  name: string;
  isControl: boolean;
  trafficWeight: number;
  changes?: VariantChange[];
  redirectUrl?: string;
  visitors: number;
  conversions: number;
  conversionRate: number;
  revenue?: number;
  createdAt: string;
  updatedAt: string;
}

export interface VariantChange {
  selector: string;
  changeType: 'text' | 'html' | 'attribute' | 'style' | 'remove' | 'insert';
  value: string;
  attributeName?: string;
}

export interface ExperimentResult {
  id: string;
  experimentId: string;
  variantId: string;
  variantName: string;
  isControl: boolean;
  visitors: number;
  conversions: number;
  conversionRate: number;
  revenue?: number;
  avgRevenuePerVisitor?: number;
  uplift?: number;
  confidence?: number;
  isSignificant: boolean;
  isWinner: boolean;
  chiSquared?: number;
  pValue?: number;
  createdAt: string;
}

export interface CreateExperimentRequest {
  websiteId: string;
  name: string;
  description?: string;
  hypothesis?: string;
  experimentType?: ExperimentType;
  targetPages?: string[];
  targetElement?: string;
  trafficAllocation?: number;
  primaryMetric?: string;
  secondaryMetrics?: string[];
  minSampleSize?: number;
  confidenceLevel?: number;
  autoWinner?: boolean;
  variants: CreateVariantRequest[];
}

export interface CreateVariantRequest {
  name: string;
  isControl?: boolean;
  trafficWeight?: number;
  changes?: VariantChange[];
  redirectUrl?: string;
}

export interface UpdateExperimentRequest {
  name?: string;
  description?: string;
  hypothesis?: string;
  targetUrls?: string[];
  trafficPercentage?: number;
  primaryGoal?: string;
  secondaryGoals?: string[];
}

// ============================================
// Experiment Event Types
// ============================================

export interface TrackExperimentEventRequest {
  experimentId: string;
  variantId: string;
  visitorId: string;
  sessionId: string;
  eventType: 'IMPRESSION' | 'CONVERSION' | 'REVENUE';
  pageUrl: string;
  value?: number;
  metadata?: Record<string, unknown>;
}

export interface VariantAssignmentResponse {
  experimentId: string;
  variantId: string;
  variantName: string;
  isControl: boolean;
  changes?: VariantChange[];
  redirectUrl?: string;
}

// ============================================
// Heatmap Types
// ============================================

export interface HeatmapData {
  id: string;
  websiteId: string;
  pageUrl: string;
  pageUrlHash: string;
  heatmapType: HeatmapType;
  deviceType: DeviceType;
  viewportWidth: number;
  dateBucket: string;
  dataPoints: HeatmapPoint[];
  scrollDepthData?: ScrollDepthData;
  attentionData?: AttentionData;
  totalSessions: number;
  createdAt: string;
  updatedAt: string;
}

export interface HeatmapPoint {
  x: number;
  y: number;
  value: number;
  element?: string;
}

export interface ScrollDepthData {
  depths: number[];
  percentages: number[];
  avgScrollDepth: number;
  foldLocation: number;
}

export interface AttentionData {
  sections: AttentionSection[];
  avgTimeOnPage: number;
}

export interface AttentionSection {
  yStart: number;
  yEnd: number;
  avgTime: number;
  viewPercentage: number;
}

export interface TrackHeatmapEventRequest {
  websiteId: string;
  pageUrl: string;
  visitorId: string;
  sessionId: string;
  heatmapType: HeatmapType;
  deviceType: DeviceType;
  viewportWidth: number;
  x: number;
  y: number;
  scrollDepth?: number;
  timeOnSection?: number;
  element?: string;
}

export interface HeatmapResponse {
  id: string;
  websiteId: string;
  pageUrl: string;
  heatmapType: HeatmapType;
  deviceType: DeviceType;
  viewportWidth: number;
  startDate: string;
  endDate: string;
  dataPoints: HeatmapPoint[];
  scrollDepthData?: ScrollDepthData;
  attentionData?: AttentionData;
  totalSessions: number;
  aggregatedFrom: number;
}

// ============================================
// Session Recording Types
// ============================================

export interface SessionRecording {
  id: string;
  websiteId: string;
  visitorId: string;
  sessionId: string;
  startedAt: string;
  endedAt?: string;
  durationSeconds?: number;
  pageCount: number;
  entryPage?: string;
  exitPage?: string;
  deviceType?: DeviceType;
  browser?: string;
  os?: string;
  country?: string;
  city?: string;
  converted: boolean;
  conversionValue?: number;
  frustrationScore: number;
  isStarred: boolean;
  tags?: string[];
  metadata?: Record<string, unknown>;
  eventCount: number;
}

export interface SessionEvent {
  id: string;
  recordingId: string;
  timestamp: string;
  eventType: SessionEventType;
  pageUrl?: string;
  x?: number;
  y?: number;
  scrollTop?: number;
  scrollLeft?: number;
  viewportWidth?: number;
  viewportHeight?: number;
  targetElement?: string;
  targetText?: string;
  key?: string;
  errorMessage?: string;
  errorStack?: string;
  metadata?: Record<string, unknown>;
}

export interface SessionRecordingResponse {
  id: string;
  websiteId: string;
  visitorId: string;
  sessionId: string;
  startedAt: string;
  endedAt?: string;
  durationSeconds?: number;
  pageCount: number;
  entryPage?: string;
  exitPage?: string;
  deviceType?: DeviceType;
  browser?: string;
  os?: string;
  country?: string;
  city?: string;
  converted: boolean;
  conversionValue?: number;
  frustrationScore: number;
  isStarred: boolean;
  tags?: string[];
  metadata?: Record<string, unknown>;
  eventCount: number;
  events?: SessionEvent[];
}

export interface SessionRecordingFilters {
  startDate?: string;
  endDate?: string;
  deviceType?: DeviceType;
  minDuration?: number;
  maxDuration?: number;
  minFrustration?: number;
  hasConversion?: boolean;
  entryPage?: string;
  exitPage?: string;
  country?: string;
  tags?: string[];
  isStarred?: boolean;
}

// ============================================
// Personalization Types
// ============================================

export interface PersonalizationRule {
  id: string;
  organizationId: string;
  websiteId: string;
  name: string;
  description?: string;
  isEnabled: boolean;
  priority: number;
  conditions: RuleCondition[];
  targetPages: string[];
  changes: PersonalizationChange[];
  startDate?: string;
  endDate?: string;
  impressions: number;
  conversions: number;
  conversionRate: number;
  createdAt: string;
  updatedAt: string;
  createdBy?: string;
}

export interface RuleCondition {
  type: string;
  operator: string;
  value: unknown;
}

export interface PersonalizationChange {
  changeType: 'text' | 'html' | 'attribute' | 'style' | 'visibility' | 'redirect';
  selector?: string;
  value: string;
  attributeName?: string;
}

export interface CreatePersonalizationRuleRequest {
  websiteId: string;
  name: string;
  description?: string;
  isEnabled?: boolean;
  priority?: number;
  conditions: RuleCondition[];
  targetPages?: string[];
  changes: PersonalizationChange[];
  startDate?: string;
  endDate?: string;
}

export interface PersonalizationSegment {
  id: string;
  organizationId: string;
  name: string;
  description?: string;
  segmentType: SegmentType;
  conditions: RuleCondition[];
  estimatedSize?: number;
  createdAt: string;
  updatedAt: string;
}

export interface EvaluateRulesRequest {
  websiteId: string;
  pageUrl: string;
  visitorContext: Record<string, unknown>;
}

// ============================================
// Form Analytics Types
// ============================================

export interface FormAnalytics {
  id: string;
  websiteId: string;
  formId: string;
  pageUrl?: string;
  startDate: string;
  endDate: string;
  totalViews: number;
  totalStarts: number;
  totalSubmissions: number;
  totalAbandons: number;
  startRate: number;
  conversionRate: number;
  abandonmentRate: number;
  avgTimeToComplete?: number;
  fieldAnalytics?: FieldAnalytics[];
  dropOffPoints?: DropOffPoint[];
}

export interface FieldAnalytics {
  name: string;
  type?: string;
  interactionRate: number;
  errorRate: number;
  avgTime: number;
}

export interface DropOffPoint {
  afterField: string;
  count: number;
  percentage: number;
}

export interface TrackFormEventRequest {
  websiteId: string;
  formId: string;
  visitorId: string;
  sessionId: string;
  eventType: FormEventType;
  fieldName?: string;
  fieldType?: string;
  timeSpent?: number;
  errorMessage?: string;
  pageUrl?: string;
}

export interface FormAnalyticsResponse {
  id?: string;
  websiteId: string;
  formId: string;
  pageUrl?: string;
  startDate: string;
  endDate: string;
  totalViews: number;
  totalStarts: number;
  totalSubmissions: number;
  totalAbandons: number;
  startRate: number;
  conversionRate: number;
  abandonmentRate: number;
  avgTimeToComplete?: number;
  fieldAnalytics?: FieldAnalytics[];
  dropOffPoints?: DropOffPoint[];
}

// ============================================
// CRO Recommendations Types
// ============================================

export interface CroRecommendation {
  id: string;
  websiteId: string;
  pageUrl?: string;
  recommendationType: CroRecommendationType;
  title: string;
  description: string;
  evidence?: string;
  suggestedChanges?: SuggestedChange[];
  expectedImpact: ImpactLevel;
  effortLevel: ImpactLevel;
  priority: number;
  status: RecommendationStatus;
  relatedExperimentId?: string;
  generatedAt: string;
  actionedAt?: string;
  dismissedReason?: string;
}

export interface SuggestedChange {
  element: string;
  currentValue?: string;
  suggestedValue: string;
  rationale: string;
}

export interface CroRecommendationResponse {
  id: string;
  websiteId: string;
  pageUrl?: string;
  recommendationType: CroRecommendationType;
  title: string;
  description: string;
  evidence?: string;
  suggestedChanges?: SuggestedChange[];
  expectedImpact: ImpactLevel;
  effortLevel: ImpactLevel;
  priority: number;
  status: RecommendationStatus;
  relatedExperimentId?: string;
  generatedAt: string;
  actionedAt?: string;
  dismissedReason?: string;
}

// ============================================
// CRO Dashboard Types
// ============================================

export interface CroDashboard {
  summary: CroSummaryMetrics;
  activeExperiments: Experiment[];
  recentSessions: SessionRecordingResponse[];
  topRecommendations: CroRecommendationResponse[];
  formPerformance: FormAnalyticsResponse[];
}

export interface CroSummaryMetrics {
  runningExperiments: number;
  experimentVisitors: number;
  totalSessions: number;
  avgSessionDuration: number;
  sessionConversionRate: number;
  frustratedSessions: number;
  activePersonalizationRules: number;
  pendingRecommendations: number;
  highImpactRecommendations: number;
  formConversionRate: number;
}

// ============================================
// Statistics Types
// ============================================

export interface ExperimentStats {
  experimentId: string;
  totalVisitors: number;
  totalConversions: number;
  overallConversionRate: number;
  isSignificant: boolean;
  confidence: number;
  runtime: number;
  estimatedDaysToSignificance?: number;
  variantStats: VariantStats[];
}

export interface VariantStats {
  variantId: string;
  variantName: string;
  isControl: boolean;
  visitors: number;
  conversions: number;
  conversionRate: number;
  uplift?: number;
  confidence?: number;
  isSignificant: boolean;
  isWinner: boolean;
}

export interface RecommendationStats {
  pending: number;
  testing: number;
  implemented: number;
  highImpactPending: number;
  byType: Record<CroRecommendationType, number>;
}

export interface FormPerformanceSummary {
  totalViews: number;
  totalSubmissions: number;
  overallConversionRate: number;
}
