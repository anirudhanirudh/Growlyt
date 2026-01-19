/**
 * Competitor Intelligence Types - MOD-08
 */

// ============================================
// Enums
// ============================================

export type CompetitorStatus = 'ACTIVE' | 'PAUSED' | 'ARCHIVED';
export type CompanySizeEstimate = 'STARTUP' | 'SMALL' | 'MEDIUM' | 'LARGE' | 'ENTERPRISE';
export type AlertType = 'CONTENT_PUBLISHED' | 'RANKING_CHANGE' | 'TRAFFIC_CHANGE' | 'BACKLINK_ACQUIRED' | 'NEW_COMPETITOR';
export type AlertSeverity = 'LOW' | 'MEDIUM' | 'HIGH' | 'CRITICAL';
export type ThresholdOperator = 'EQ' | 'GT' | 'GTE' | 'LT' | 'LTE' | 'PCT_CHANGE';
export type ContentGapStatus = 'IDENTIFIED' | 'PLANNED' | 'TARGETED' | 'IN_PROGRESS' | 'COMPLETED' | 'DISMISSED';
export type RecommendationType = 'CONTENT' | 'SEO' | 'BACKLINK' | 'TECHNICAL' | 'STRATEGY';
export type RecommendationStatus = 'PENDING' | 'ACCEPTED' | 'DISMISSED' | 'IN_PROGRESS' | 'COMPLETED' | 'EXPIRED';
export type ImpactLevel = 'LOW' | 'MEDIUM' | 'HIGH';
export type OvertakePlanStatus = 'DRAFT' | 'ACTIVE' | 'PAUSED' | 'COMPLETED' | 'ABANDONED';
export type CompetitorContentType = 'BLOG' | 'LANDING_PAGE' | 'PRODUCT' | 'CATEGORY' | 'DOCUMENTATION' | 'RESOURCE' | 'OTHER';
export type CrawlJobStatus = 'PENDING' | 'DISCOVERING' | 'CRAWLING' | 'ANALYZING' | 'COMPLETED' | 'FAILED' | 'CANCELLED' | 'NEVER_CRAWLED';

// ============================================
// Crawl Status Types
// ============================================

export interface CrawlStatusInfo {
  status: CrawlJobStatus;
  statusMessage: string;
  urlsDiscovered?: number;
  urlsCrawled?: number;
  progressPercent?: number;
  isInProgress: boolean;
  startedAt?: string;
  completedAt?: string;
  errorMessage?: string;
}

// ============================================
// Core Competitor Types
// ============================================

export interface Competitor {
  id: string;
  name: string;
  domain: string;
  logoUrl?: string;
  description?: string;
  industry?: string;
  estimatedSize?: CompanySizeEstimate;
  isPrimary: boolean;
  status: CompetitorStatus;
  lastAnalyzedAt?: string;
  nextAnalysisAt?: string;
  createdAt: string;
  updatedAt: string;
  // NOTE: Backend returns 'metrics', keep 'metricsSummary' for backward compat with other components
  metricsSummary?: CompetitorMetricsSummary;
  // Backend returns 'metrics' field - this is the actual field name
  metrics?: CompetitorMetricsSummary;
  crawlStatus?: CrawlStatusInfo;
}

export interface CompetitorMetricsSummary {
  estimatedMonthlyTraffic?: number;
  trafficChangePercent?: number;
  trafficTrend?: string;
  domainAuthority?: number;
  domainAuthorityChange?: number;
  totalKeywords?: number;
  top10Keywords?: number;
  top3Keywords?: number;
  keywordsGained?: number;
  keywordsLost?: number;
  totalBacklinks?: number;
  referringDomains?: number;
  contentCount?: number;
  contentPublishedThisWeek?: number;
  publishingFrequency?: number;
  snapshotDate?: string;
}

export interface CompetitorRequest {
  domain: string;
  name?: string;
  description?: string;
  industry?: string;
  estimatedSize?: CompanySizeEstimate;
  isPrimary?: boolean;
}

// ============================================
// Competitor Metrics Types
// ============================================

export interface CompetitorMetrics {
  id: string;
  competitorId: string;
  snapshotDate: string;
  estimatedMonthlyTraffic?: number;
  trafficChangePercent?: number;
  trafficTrend?: string;
  domainAuthority?: number;
  domainAuthorityChange?: number;
  totalKeywords?: number;
  top10Keywords?: number;
  top3Keywords?: number;
  keywordsGained?: number;
  keywordsLost?: number;
  totalBacklinks?: number;
  referringDomains?: number;
  contentCount?: number;
  contentPublishedThisWeek?: number;
  publishingFrequency?: number;
}

// ============================================
// Competitor Content Types
// ============================================

export interface CompetitorContent {
  id: string;
  competitorId: string;
  competitorName: string;
  url: string;
  title?: string;
  metaDescription?: string;
  contentType?: CompetitorContentType;
  wordCount?: number;
  estimatedTraffic?: number;
  keywordsRanking?: number;
  backlinksCount?: number;
  publishedAt?: string;
  discoveredAt: string;
  lastCrawledAt?: string;
}

// ============================================
// Competitor Keyword Types
// ============================================

export interface CompetitorKeyword {
  id: string;
  competitorId: string;
  competitorName: string;
  keyword: string;
  searchVolume?: number;
  keywordDifficulty?: number;
  currentPosition?: number;
  previousPosition?: number;
  positionChange?: number;
  positionTrend?: string;
  rankingUrl?: string;
  firstRankedAt?: string;
  lastUpdatedAt: string;
}

// ============================================
// Competitor Backlink Types
// ============================================

export interface CompetitorBacklink {
  id: string;
  competitorId: string;
  competitorName: string;
  sourceUrl: string;
  sourceDomain: string;
  targetUrl: string;
  anchorText?: string;
  domainRating?: number;
  pageAuthority?: number;
  isDofollow: boolean;
  opportunityScore?: number;
  firstSeenAt: string;
  lastCheckedAt?: string;
}

// ============================================
// Content Gap Types
// ============================================

export interface ContentGap {
  id: string;
  keyword: string;
  searchVolume?: number;
  keywordDifficulty?: number;
  searchIntent?: string;
  opportunityScore: number;
  opportunityReason?: string;
  estimatedTrafficPotential?: number;
  topCompetitorId?: string;
  topCompetitorName?: string;
  topCompetitorPosition?: number;
  competitorRankings?: CompetitorRanking[];
  competitorCount: number;
  status: ContentGapStatus;
  identifiedAt: string;
  updatedAt: string;
}

export interface CompetitorRanking {
  competitorId: string;
  competitorName: string;
  position: number;
}

export interface ContentGapActionRequest {
  action: ContentGapStatus;
  generateBrief?: boolean;
}

// ============================================
// Strategy Recommendation Types
// ============================================

export interface StrategyRecommendation {
  id: string;
  competitorId?: string;
  competitorName?: string;
  recommendationType: RecommendationType;
  title: string;
  description: string;
  reasoning?: string;
  expectedImpact: ImpactLevel;
  effortLevel: ImpactLevel;
  priority: number;
  estimatedTrafficGain?: number;
  estimatedTimeWeeks?: number;
  actionItems?: string[];
  relatedKeywords?: string[];
  status: RecommendationStatus;
  expiresAt?: string;
  acceptedAt?: string;
  completedAt?: string;
  dismissedReason?: string;
  generatedAt: string;
}

export interface RecommendationActionRequest {
  action: string; // 'accept', 'dismiss', 'start', 'complete'
  dismissReason?: string;
}

// ============================================
// Overtake Plan Types
// ============================================

export interface OvertakePlan {
  id: string;
  competitorId: string;
  competitorName?: string;
  title: string;
  description?: string;
  currentComparison?: Record<string, unknown>;
  targetMetrics?: Record<string, unknown>;
  estimatedTimelineWeeks: number;
  milestones?: OvertakeMilestone[];
  actionPlan?: OvertakePhase[];
  status: OvertakePlanStatus;
  progressPercentage: number;
  currentMilestone: number;
  activatedAt?: string;
  activatedByName?: string;
  completedAt?: string;
  generatedAt: string;
}

export interface OvertakeMilestone {
  week: number;
  goal: string;
  metrics?: Record<string, unknown>;
  completed: boolean;
}

export interface OvertakePhase {
  phase: number;
  title: string;
  duration: string;
  actions: string[];
}

export interface OvertakePlanProgressRequest {
  progressPercentage?: number;
  completeMilestone?: boolean;
}

// ============================================
// Alert Types
// ============================================

export interface CompetitorAlert {
  id: string;
  competitorId?: string;
  competitorName?: string;
  alertType: AlertType;
  thresholdValue?: number;
  thresholdOperator?: ThresholdOperator;
  isEnabled: boolean;
  notifyEmail: boolean;
  notifyInApp: boolean;
  notifySlack: boolean;
  slackWebhookUrl?: string;
  createdAt: string;
  updatedAt: string;
}

export interface AlertHistory {
  id: string;
  alertType: AlertType;
  competitorId?: string;
  competitorName?: string;
  title: string;
  description?: string;
  severity: AlertSeverity;
  data?: Record<string, unknown>;
  isRead: boolean;
  triggeredAt: string;
  readAt?: string;
}

export interface AlertConfigRequest {
  alertType?: AlertType;
  competitorId?: string;
  thresholdValue?: number;
  thresholdOperator?: ThresholdOperator;
  isEnabled?: boolean;
  notifyEmail?: boolean;
  notifyInApp?: boolean;
  notifySlack?: boolean;
  slackWebhookUrl?: string;
}

// ============================================
// Market Position Types
// ============================================

export interface MarketPosition {
  id: string;
  summaryDate: string;
  shareOfVoicePercent?: number;
  shareOfVoiceKeywords?: number;
  shareOfVoiceRank?: number;
  ourPostsPerWeek?: number;
  avgCompetitorPostsPerWeek?: number;
  contentVelocityRank?: number;
  ourAuthority?: number;
  industryAvgAuthority?: number;
  authorityRank?: number;
  ourTraffic?: number;
  totalMarketTraffic?: number;
  trafficRank?: number;
  competitorCount: number;
  overallRank?: number;
  competitorRankings?: CompetitorShareRanking[];
}

export interface CompetitorShareRanking {
  competitorId: string;
  name: string;
  shareOfVoice: number;
  rank: number;
}

export interface CompetitorComparison {
  id: string;
  competitorId: string;
  competitorName: string;
  snapshotDate: string;
  ourTraffic?: number;
  theirTraffic?: number;
  trafficDiff?: number;
  trafficDiffPercent?: number;
  ourKeywords?: number;
  theirKeywords?: number;
  keywordsDiff?: number;
  ourTop10Keywords?: number;
  theirTop10Keywords?: number;
  ourDomainAuthority?: number;
  theirDomainAuthority?: number;
  authorityDiff?: number;
  ourContentCount?: number;
  theirContentCount?: number;
  contentDiff?: number;
  ourBacklinks?: number;
  theirBacklinks?: number;
  backlinksDiff?: number;
  overallPosition: 'AHEAD' | 'BEHIND' | 'TIED';
}

// ============================================
// Dashboard Types
// ============================================

export interface CompetitorDashboard {
  totalCompetitors: number;
  activeCompetitors: number;
  primaryCompetitor?: Competitor;
  openContentGaps: number;
  targetedContentGaps: number;
  topContentGaps: ContentGap[];
  pendingRecommendations: number;
  inProgressRecommendations: number;
  unreadAlerts: number;
  competitorLimit: {
    current: number;
    limit: number;
    canAdd: boolean;
  };
}

export interface CompetitorLimits {
  currentCount: number;
  limit: number;
  canAdd: boolean;
  tier: string;
  isUnlimited: boolean;
}
