/**
 * SEO Engine Types - MOD-06 Technical SEO Automation
 */

// ============================================
// Enums
// ============================================

export type SeoIssueSeverity = 'CRITICAL' | 'HIGH' | 'MEDIUM' | 'LOW' | 'INFO';

export type SeoIssueStatus = 'OPEN' | 'IN_PROGRESS' | 'FIXED' | 'IGNORED' | 'WONT_FIX';

export type CrawlStatus = 'PENDING' | 'IN_PROGRESS' | 'COMPLETED' | 'FAILED';

export type WebVitalsRating = 'GOOD' | 'NEEDS_IMPROVEMENT' | 'POOR';

export type IndexState = 'INDEXED' | 'DISCOVERED' | 'CRAWLED' | 'NOT_INDEXED' | 'PENDING' | 'EXCLUDED';

export type DeviceType = 'DESKTOP' | 'MOBILE';

// ============================================
// SEO Audit Models
// ============================================

export interface SeoAudit {
  id: string;
  websiteId: string;
  auditType: string;
  triggerType: string;
  overallScore: number | null;
  technicalScore: number | null;
  contentScore: number | null;
  performanceScore: number | null;
  mobileScore: number | null;
  securityScore: number | null;
  pagesCrawled: number;
  pagesWithIssues: number;
  totalIssues: number;
  criticalIssues: number;
  highIssues: number;
  mediumIssues: number;
  lowIssues: number;
  summary: {
    strengths?: string[];
    weaknesses?: string[];
    recommendations?: string[];
  };
  status: CrawlStatus;
  startedAt?: string;
  completedAt?: string;
  errorMessage?: string;
  processingTimeMs?: number;
  createdAt: string;
}

export interface StartAuditRequest {
  websiteId: string;
  auditType?: 'FULL' | 'QUICK';
  maxPages?: number;
  includeScreenshots?: boolean;
  checkExternalLinks?: boolean;
}

// ============================================
// SEO Issue Models
// ============================================

export interface SeoIssue {
  id: string;
  websiteId: string;
  auditId?: string;
  pageId?: string;
  issueType: string;
  category: string;
  severity: SeoIssueSeverity;
  title: string;
  description?: string;
  affectedUrl?: string;
  affectedElement?: string;
  recommendation?: string;
  autoFixable: boolean;
  fixEffort?: string;
  fixImpact?: string;
  status: SeoIssueStatus;
  fixedAt?: string;
  fixedByName?: string;
  fixNotes?: string;
  firstDetectedAt: string;
  lastDetectedAt: string;
  occurrences: number;
  createdAt: string;
  updatedAt: string;
}

export interface UpdateIssueStatusRequest {
  status: SeoIssueStatus;
  notes?: string;
}

export interface BulkUpdateIssuesRequest {
  issueIds: string[];
  status: SeoIssueStatus;
  notes?: string;
}

// ============================================
// SEO Health Models
// ============================================

export interface SeoHealth {
  websiteId: string;
  overallScore: number | null;
  technicalScore: number | null;
  contentScore: number | null;
  performanceScore: number | null;
  mobileScore: number | null;
  securityScore: number | null;
  overallScoreChange: number | null;
  technicalScoreChange: number | null;
  contentScoreChange: number | null;
  performanceScoreChange: number | null;
  mobileScoreChange: number | null;
  securityScoreChange: number | null;
  issueSummary: IssueSummary;
  categoryBreakdown: CategoryScore[];
  topIssues: SeoIssue[];
  coreWebVitals: CoreWebVitalsSummary | null;
  indexStatus: IndexSummary | null;
  lastAuditAt?: string;
  lastAuditStatus?: string;
}

export interface IssueSummary {
  total: number;
  critical: number;
  high: number;
  medium: number;
  low: number;
  fixed: number;
  autoFixable: number;
}

export interface CategoryScore {
  category: string;
  score: number;
  issueCount: number;
}

export interface CoreWebVitalsSummary {
  overallRating?: string;
  lcpRating?: string;
  fidRating?: string;
  clsRating?: string;
  inpRating?: string;
}

export interface IndexSummary {
  totalPages: number;
  indexedPages: number;
  notIndexedPages: number;
  indexRate: number;
}

export interface SeoHealthHistory {
  id: string;
  websiteId: string;
  recordedDate: string;
  overallScore: number | null;
  technicalScore: number | null;
  contentScore: number | null;
  performanceScore: number | null;
  mobileScore: number | null;
  securityScore: number | null;
  criticalIssues: number;
  highIssues: number;
  mediumIssues: number;
  lowIssues: number;
  totalPages: number;
  indexedPages: number;
}

// ============================================
// Core Web Vitals Models
// ============================================

export interface CoreWebVitals {
  id: string;
  websiteId: string;
  pageId?: string;
  url: string;
  deviceType: DeviceType;
  lcpValue: number | null;
  lcpRating: WebVitalsRating | null;
  fidValue: number | null;
  fidRating: WebVitalsRating | null;
  clsValue: number | null;
  clsRating: WebVitalsRating | null;
  inpValue: number | null;
  inpRating: WebVitalsRating | null;
  ttfbValue: number | null;
  ttfbRating: WebVitalsRating | null;
  overallRating: WebVitalsRating | null;
  source: string;
  measuredAt: string;
}

export interface MeasureVitalsRequest {
  websiteId: string;
  url?: string;
  deviceType?: DeviceType;
}

// ============================================
// Index Status Models
// ============================================

export interface IndexStatus {
  id: string;
  websiteId: string;
  pageId?: string;
  url: string;
  isIndexed: boolean | null;
  indexState: IndexState;
  coverageState?: string;
  lastCrawlTime?: string;
  crawlAllowed: boolean | null;
  indexingAllowed: boolean | null;
  robotsTxtState?: string;
  canonicalUrl?: string;
  indexingIssues: string[];
  lastIndexingRequestAt?: string;
  indexingRequestStatus?: string;
  checkedAt: string;
  createdAt: string;
}

export interface RequestIndexingRequest {
  urls: string[];
}

// ============================================
// GSC Integration Models
// ============================================

export interface GscConnection {
  id: string;
  websiteId: string;
  propertyUrl: string;
  propertyType?: string;
  googleAccountEmail?: string;
  isConnected: boolean;
  lastSyncAt?: string;
  syncError?: string;
  autoSyncEnabled: boolean;
  syncFrequencyHours: number;
  scopes: string[];
  createdAt: string;
  updatedAt: string;
}

export interface GscOAuthRequest {
  websiteId: string;
  redirectUri: string;
}

export interface GscOAuthCallbackRequest {
  code: string;
  state: string;
}

export interface SelectGscPropertyRequest {
  propertyUrl: string;
  propertyType?: string;
}

export interface GscPerformance {
  totalClicks: number;
  totalImpressions: number;
  averageCtr: number;
  averagePosition: number;
  dailyTrend: GscDailyMetrics[];
  topQueries: GscQueryMetrics[];
  topPages: GscPageMetrics[];
  byCountry: GscCountryMetrics[];
  byDevice: GscDeviceMetrics[];
}

export interface GscDailyMetrics {
  date: string;
  clicks: number;
  impressions: number;
  position: number | null;
}

export interface GscQueryMetrics {
  query: string;
  clicks: number;
  impressions: number;
  ctr: number;
  position: number;
}

export interface GscPageMetrics {
  page: string;
  clicks: number;
  impressions: number;
  ctr: number;
  position: number;
}

export interface GscCountryMetrics {
  country: string;
  clicks: number;
  impressions: number;
}

export interface GscDeviceMetrics {
  device: string;
  clicks: number;
  impressions: number;
}

export interface GscProperty {
  siteUrl: string;
  permissionLevel: string;
  type: string;
}

// ============================================
// GA4 Integration Models
// ============================================

export interface Ga4Connection {
  id: string;
  websiteId: string;
  propertyId: string;
  propertyName?: string;
  measurementId?: string;
  streamId?: string;
  googleAccountEmail?: string;
  isConnected: boolean;
  lastSyncAt?: string;
  syncError?: string;
  autoSyncEnabled: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface Ga4Traffic {
  totalSessions: number;
  totalUsers: number;
  totalNewUsers: number;
  totalPageviews: number;
  avgSessionDuration: number;
  bounceRate: number;
  pagesPerSession: number;
  dailyTrend: Ga4DailyMetrics[];
  bySource: Ga4SourceMetrics[];
  topPages: Ga4PageMetrics[];
  byCountry: Ga4CountryMetrics[];
  byDevice: Ga4DeviceMetrics[];
}

export interface Ga4DailyMetrics {
  date: string;
  sessions: number;
  users: number;
  pageviews: number;
}

export interface Ga4SourceMetrics {
  source: string;
  medium: string;
  sessions: number;
  users: number;
}

export interface Ga4PageMetrics {
  pagePath: string;
  pageviews: number;
  avgSessionDuration: number | null;
  bounceRate: number | null;
}

export interface Ga4CountryMetrics {
  country: string;
  sessions: number;
  users: number;
}

export interface Ga4DeviceMetrics {
  device: string;
  sessions: number;
  users: number;
}

export interface Ga4Property {
  propertyId: string;
  displayName: string;
  type: string;
}

// ============================================
// Crawl Result Models
// ============================================

export interface CrawlResult {
  id: string;
  auditId: string;
  pageId?: string;
  url: string;
  statusCode: number | null;
  contentType?: string;
  title?: string;
  metaDescription?: string;
  canonicalUrl?: string;
  robotsDirectives: string[];
  wordCount: number | null;
  headingStructure: Record<string, unknown>;
  internalLinks: number;
  externalLinks: number;
  imagesCount: number;
  imagesWithoutAlt: number;
  pageSizeBytes: number | null;
  loadTimeMs: number | null;
  isMobileFriendly: boolean | null;
  hasStructuredData: boolean | null;
  structuredDataTypes: string[];
  inboundInternalLinks: number;
  outboundInternalLinks: number;
  outboundExternalLinks: number;
  brokenLinks: Record<string, unknown>[];
  hasHttps: boolean | null;
  hasMixedContent: boolean | null;
  issues: Record<string, unknown>[];
  crawledAt: string;
}

// ============================================
// SEO Issue Type
// ============================================

export interface SeoIssueType {
  id: string;
  issueCode: string;
  category: string;
  defaultSeverity: SeoIssueSeverity;
  title: string;
  description?: string;
  recommendation?: string;
  autoFixable: boolean;
  fixEffort?: string;
  fixImpact?: string;
  isActive: boolean;
}
