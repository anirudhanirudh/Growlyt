/**
 * Analytics & Reporting Types - MOD-12 Reporting & Analytics Command Center
 */

// ============================================
// Enums
// ============================================

export type GoalType = 'TRAFFIC' | 'KEYWORDS' | 'LEADS' | 'REVENUE' | 'CONTENT' | 'ENGAGEMENT';

export type GoalStatus = 'ACTIVE' | 'ACHIEVED' | 'MISSED' | 'PAUSED';

export type ReportType = 'PERFORMANCE' | 'SEO' | 'CONTENT' | 'LEADS' | 'EXECUTIVE' | 'CUSTOM';

export type ScheduleType = 'DAILY' | 'WEEKLY' | 'MONTHLY' | 'QUARTERLY';

export type DeliveryFormat = 'PDF' | 'CSV' | 'HTML' | 'JSON';

export type DeliveryStatus = 'GENERATED' | 'SENDING' | 'SENT' | 'FAILED';

export type OutcomeStatus = 'PENDING' | 'SUCCESS' | 'PARTIAL' | 'FAILED';

export type ActionType =
  | 'SEO_FIX'
  | 'CONTENT_GENERATION'
  | 'LEAD_SCORING'
  | 'EXPERIMENT_STARTED'
  | 'EXPERIMENT_ENDED'
  | 'DISTRIBUTION_TRIGGERED'
  | 'ALERT_SENT'
  | 'REPORT_GENERATED';

export type AttributionModel = 'FIRST_TOUCH' | 'LAST_TOUCH' | 'LINEAR' | 'TIME_DECAY';

export type InsightType = 'OPPORTUNITY' | 'RISK' | 'TREND' | 'RECOMMENDATION' | 'ALERT';

export type InsightCategory = 'TRAFFIC' | 'SEO' | 'CONTENT' | 'LEADS' | 'REVENUE' | 'GENERAL';

export type DateRangeType = 'LAST_7_DAYS' | 'LAST_30_DAYS' | 'LAST_90_DAYS' | 'LAST_QUARTER' | 'CUSTOM';

// ============================================
// Dashboard Response Models
// ============================================

export interface DashboardResponse {
  healthScore: number;
  healthScoreChange: number;
  trafficSummary: TrafficSummary | null;
  seoSummary: SeoSummary | null;
  contentSummary: ContentSummary | null;
  leadSummary: LeadSummary | null;
  goalSummary: GoalSummary | null;
  topContent: TopContentItem[];
  insights: AiInsight[];
  timeSeriesData: TimeSeriesPoint[];
  trafficBySource: TrafficSourceItem[];
  generatedAt: string;
}

export interface TrafficSummary {
  totalVisitors: number;
  uniqueVisitors: number;
  pageViews: number;
  avgSessionDuration: number;
  bounceRate: number;
  visitorTrend: 'up' | 'down' | 'stable';
  visitorChange: number;
}

export interface SeoSummary {
  healthScore: number;
  totalKeywords: number;
  top3Keywords: number;
  top10Keywords: number;
  avgPosition: number;
  positionChange: number;
  indexedPages: number;
  totalPages: number;
}

export interface ContentSummary {
  totalArticles: number;
  publishedThisPeriod: number;
  avgReadTime: number;
  totalEngagements: number;
  topPerformingCount: number;
}

export interface LeadSummary {
  totalLeads: number;
  newLeadsThisPeriod: number;
  conversionRate: number;
  conversionRateChange: number;
  qualifiedLeads: number;
}

export interface GoalSummary {
  activeGoals: number;
  onTrackGoals: number;
  atRiskGoals: number;
  achievedThisPeriod: number;
  avgProgress: number;
}

export interface TopContentItem {
  articleId: string;
  title: string;
  views: number;
  engagement: number;
  conversionRate: number;
}

export interface TimeSeriesPoint {
  date: string;
  visitors: number;
  pageViews: number;
  conversions: number;
}

export interface TrafficSourceItem {
  source: string;
  visitors: number;
  percentage: number;
}

// ============================================
// AI Insight Models
// ============================================

export interface AiInsight {
  id: string;
  insightType: InsightType;
  category: InsightCategory;
  title: string;
  description: string;
  recommendation: string;
  impact: 'HIGH' | 'MEDIUM' | 'LOW';
  confidence: number;
  relatedEntityType?: string;
  relatedEntityId?: string;
  dataPoints: Record<string, unknown>;
  isDismissed: boolean;
  isActioned: boolean;
  expiresAt?: string;
  createdAt: string;
}

// ============================================
// Analytics Snapshot Models
// ============================================

export interface AnalyticsSnapshot {
  id: string;
  organizationId: string;
  snapshotDate: string;
  healthScore: number;
  totalVisitors: number;
  uniqueVisitors: number;
  pageViews: number;
  avgSessionDurationSeconds: number;
  bounceRate: number;
  totalKeywords: number;
  top3Keywords: number;
  top10Keywords: number;
  avgKeywordPosition: number;
  totalArticles: number;
  publishedArticles: number;
  totalLeads: number;
  newLeads: number;
  leadConversionRate: number;
  socialEngagements: number;
  trafficBySource: Record<string, number>;
  topContent: TopContentItem[];
  createdAt: string;
}

// ============================================
// Traffic Analytics Models
// ============================================

export interface TrafficAnalyticsResponse {
  summary: TrafficSummary;
  dailyTrend: DailyTrafficPoint[];
  bySource: TrafficSourceItem[];
  byDevice: DeviceBreakdown[];
  byCountry: CountryBreakdown[];
  topPages: PageTrafficItem[];
  referrers: ReferrerItem[];
}

export interface DailyTrafficPoint {
  date: string;
  visitors: number;
  uniqueVisitors: number;
  pageViews: number;
  bounceRate: number;
  avgSessionDuration: number;
}

export interface DeviceBreakdown {
  device: 'desktop' | 'mobile' | 'tablet';
  visitors: number;
  percentage: number;
}

export interface CountryBreakdown {
  country: string;
  countryCode: string;
  visitors: number;
  percentage: number;
}

export interface PageTrafficItem {
  url: string;
  title: string;
  views: number;
  uniqueViews: number;
  avgTimeOnPage: number;
  bounceRate: number;
}

export interface ReferrerItem {
  referrer: string;
  visitors: number;
  conversions: number;
}

// ============================================
// Goal Models
// ============================================

export interface Goal {
  id: string;
  organizationId: string;
  name: string;
  description?: string;
  goalType: GoalType;
  metric: string;
  targetValue: number;
  baselineValue: number;
  currentValue: number;
  progressPercentage: number;
  startDate: string;
  endDate: string;
  status: GoalStatus;
  isOnTrack: boolean;
  projectedCompletionDate?: string;
  achievedAt?: string;
  createdBy?: string;
  createdAt: string;
  updatedAt: string;
  progressHistory?: GoalProgressPoint[];
}

export interface GoalProgressPoint {
  date: string;
  value: number;
  progressPercentage: number;
  isOnTrack: boolean;
  notes?: string;
}

export interface GoalRequest {
  name: string;
  description?: string;
  goalType: GoalType;
  metric: string;
  targetValue: number;
  baselineValue?: number;
  startDate: string;
  endDate: string;
}

// ============================================
// Report Models
// ============================================

export interface Report {
  id: string;
  organizationId: string;
  name: string;
  description?: string;
  reportType: ReportType;
  dateRangeType: DateRangeType;
  customStartDate?: string;
  customEndDate?: string;
  sections: ReportSection[];
  branding: ReportBranding;
  isTemplate: boolean;
  includeAiInsights: boolean;
  includeRecommendations: boolean;
  createdBy?: string;
  createdAt: string;
  updatedAt: string;
}

export interface ReportSection {
  type: string;
  title?: string;
  config?: Record<string, unknown>;
  order: number;
}

export interface ReportBranding {
  logoUrl?: string;
  primaryColor?: string;
  secondaryColor?: string;
  headerText?: string;
  footerText?: string;
}

export interface ReportRequest {
  name: string;
  description?: string;
  reportType: ReportType;
  dateRangeType: DateRangeType;
  customStartDate?: string;
  customEndDate?: string;
  sections: ReportSection[];
  branding?: ReportBranding;
  includeAiInsights?: boolean;
  includeRecommendations?: boolean;
}

export interface GenerateReportRequest {
  reportId: string;
  startDate?: string;
  endDate?: string;
  sendToEmails?: string[];
  includeComparison?: boolean;
}

// ============================================
// Scheduled Report Models
// ============================================

export interface ScheduledReport {
  id: string;
  organizationId: string;
  reportId: string;
  reportName?: string;
  scheduleType: ScheduleType;
  scheduleDay?: number;
  scheduleTime: string;
  timezone: string;
  recipients: ReportRecipient[];
  deliveryFormat: DeliveryFormat;
  isActive: boolean;
  lastSentAt?: string;
  nextSendAt?: string;
  retryCount: number;
  maxRetries: number;
  createdAt: string;
  updatedAt: string;
}

export interface ReportRecipient {
  email: string;
  name?: string;
}

export interface ScheduledReportRequest {
  reportId: string;
  scheduleType: ScheduleType;
  scheduleDay?: number;
  scheduleTime: string;
  timezone: string;
  recipients: ReportRecipient[];
  deliveryFormat?: DeliveryFormat;
}

// ============================================
// Report Delivery Models
// ============================================

export interface ReportDelivery {
  id: string;
  reportId: string;
  reportName?: string;
  organizationId: string;
  dateRangeStart: string;
  dateRangeEnd: string;
  fileUrl?: string;
  fileSize?: number;
  deliveryStatus: DeliveryStatus;
  sentAt?: string;
  errorMessage?: string;
  metadata: Record<string, unknown>;
  createdAt: string;
}

// ============================================
// Transparency Log Models
// ============================================

export interface TransparencyLog {
  id: string;
  organizationId: string;
  actionType: ActionType;
  actionTitle: string;
  actionDescription?: string;
  reasoning: string;
  expectedOutcome?: string;
  actualOutcome?: string;
  outcomeStatus: OutcomeStatus;
  outcomeMeasuredAt?: string;
  relatedEntityType?: string;
  relatedEntityId?: string;
  dataPoints: Record<string, unknown>;
  performedAt: string;
  createdBy: string;
  createdAt: string;
}

export interface TransparencyLogRequest {
  actionType: ActionType;
  actionTitle: string;
  actionDescription?: string;
  reasoning: string;
  expectedOutcome?: string;
  relatedEntityType?: string;
  relatedEntityId?: string;
  dataPoints?: Record<string, unknown>;
}

export interface UpdateOutcomeRequest {
  outcomeStatus: OutcomeStatus;
  actualOutcome?: string;
}

export interface TransparencySummary {
  totalActions: number;
  successfulOutcomes: number;
  partialOutcomes: number;
  failedOutcomes: number;
  pendingOutcomes: number;
  successRate: number;
  actionsByType: Record<string, number>;
  actionsByStatus: Record<string, number>;
  recentHighlights: TransparencyLog[];
}

// ============================================
// Revenue Attribution Models
// ============================================

export interface RevenueAttribution {
  id: string;
  organizationId: string;
  leadId: string;
  dealId: string;
  dealValue: number;
  dealClosedAt: string;
  attributionModel: AttributionModel;
  firstTouchContentId?: string;
  lastTouchContentId?: string;
  touchpoints: TouchpointData[];
  attributedContent: ContentAttributionItem[];
  createdAt: string;
}

export interface TouchpointData {
  type: string;
  entityId?: string;
  entityTitle?: string;
  timestamp?: string;
  weight?: number;
}

export interface ContentAttributionItem {
  articleId: string;
  articleTitle?: string;
  weight: number;
  attributedRevenue: number;
}

export interface RevenueOverview {
  totalRevenue: number;
  revenueChange: number;
  changePercentage: number;
  dealsCount: number;
  avgDealValue: number;
  topContentByRevenue: ContentRevenueItem[];
  revenueTimeline: RevenueTimePoint[];
}

export interface ContentRevenueItem {
  articleId: string;
  articleTitle?: string;
  revenue: number;
  deals?: number;
}

export interface RevenueTimePoint {
  date: string;
  revenue: number;
  deals: number;
}

// ============================================
// Filter Types
// ============================================

export interface DateRange {
  startDate: string;
  endDate: string;
}

export interface AnalyticsFilters {
  dateRange: DateRange;
  compareWithPrevious?: boolean;
}

export interface GoalFilters {
  status?: GoalStatus[];
  goalType?: GoalType[];
  isOnTrack?: boolean;
}

export interface TransparencyLogFilters {
  actionType?: ActionType;
  outcomeStatus?: OutcomeStatus;
  dateRange?: DateRange;
  entityType?: string;
  entityId?: string;
}
