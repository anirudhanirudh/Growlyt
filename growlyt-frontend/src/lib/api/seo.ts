/**
 * SEO Engine API client - MOD-06
 */
import api from './client';
import type { PagedResponse } from '@/types/api';
import type {
  SeoAudit,
  StartAuditRequest,
  SeoIssue,
  UpdateIssueStatusRequest,
  BulkUpdateIssuesRequest,
  SeoHealth,
  SeoHealthHistory,
  CoreWebVitals,
  MeasureVitalsRequest,
  IndexStatus,
  RequestIndexingRequest,
  GscConnection,
  GscOAuthRequest,
  GscOAuthCallbackRequest,
  SelectGscPropertyRequest,
  GscPerformance,
  GscProperty,
  Ga4Connection,
  Ga4Traffic,
  Ga4Property,
  CrawlResult,
  SeoIssueType,
  SeoIssueSeverity,
  SeoIssueStatus,
  IndexState,
  DeviceType,
} from '@/types/seo';

// ============================================
// API Endpoints
// ============================================

const SEO_ENDPOINTS = {
  // Health
  HEALTH: (orgId: string, websiteId: string) => `/organizations/${orgId}/seo/health/${websiteId}`,
  HEALTH_HISTORY: (orgId: string, websiteId: string) => `/organizations/${orgId}/seo/health/${websiteId}/history`,
  HEALTH_RECENT: (orgId: string, websiteId: string) => `/organizations/${orgId}/seo/health/${websiteId}/recent`,

  // Audits
  AUDITS: (orgId: string) => `/organizations/${orgId}/seo/audits`,
  AUDIT: (orgId: string, auditId: string) => `/organizations/${orgId}/seo/audits/${auditId}`,
  WEBSITE_AUDITS: (orgId: string, websiteId: string) => `/organizations/${orgId}/seo/audits/website/${websiteId}`,
  LATEST_AUDIT: (orgId: string, websiteId: string) => `/organizations/${orgId}/seo/audits/website/${websiteId}/latest`,
  CRAWL_RESULTS: (orgId: string, auditId: string) => `/organizations/${orgId}/seo/audits/${auditId}/crawl-results`,

  // Issues
  ISSUES: (orgId: string, websiteId: string) => `/organizations/${orgId}/seo/issues/website/${websiteId}`,
  ISSUE: (orgId: string, issueId: string) => `/organizations/${orgId}/seo/issues/${issueId}`,
  ISSUE_STATUS: (orgId: string, issueId: string) => `/organizations/${orgId}/seo/issues/${issueId}/status`,
  ISSUES_OPEN: (orgId: string, websiteId: string) => `/organizations/${orgId}/seo/issues/website/${websiteId}/open`,
  ISSUES_AUTO_FIXABLE: (orgId: string, websiteId: string) => `/organizations/${orgId}/seo/issues/website/${websiteId}/auto-fixable`,
  ISSUES_BY_PAGE: (orgId: string, pageId: string) => `/organizations/${orgId}/seo/issues/page/${pageId}`,
  ISSUES_BULK_UPDATE: (orgId: string) => `/organizations/${orgId}/seo/issues/bulk-update`,
  ISSUES_AUTO_FIX: (orgId: string, websiteId: string) => `/organizations/${orgId}/seo/issues/website/${websiteId}/auto-fix`,
  ISSUES_STATS_SEVERITY: (orgId: string, websiteId: string) => `/organizations/${orgId}/seo/issues/website/${websiteId}/stats/severity`,
  ISSUES_STATS_CATEGORY: (orgId: string, websiteId: string) => `/organizations/${orgId}/seo/issues/website/${websiteId}/stats/category`,
  ISSUE_TYPES: (orgId: string) => `/organizations/${orgId}/seo/issues/types`,

  // Core Web Vitals
  CWV_MEASURE: (orgId: string) => `/organizations/${orgId}/seo/core-web-vitals/measure`,
  CWV_LATEST: (orgId: string, websiteId: string) => `/organizations/${orgId}/seo/core-web-vitals/website/${websiteId}/latest`,
  CWV_URL: (orgId: string, websiteId: string) => `/organizations/${orgId}/seo/core-web-vitals/website/${websiteId}/url`,
  CWV_HISTORY: (orgId: string, websiteId: string) => `/organizations/${orgId}/seo/core-web-vitals/website/${websiteId}/history`,
  CWV_PAGE_HISTORY: (orgId: string, websiteId: string) => `/organizations/${orgId}/seo/core-web-vitals/website/${websiteId}/page-history`,
  CWV_ALL: (orgId: string, websiteId: string) => `/organizations/${orgId}/seo/core-web-vitals/website/${websiteId}`,
  CWV_AVERAGE: (orgId: string, websiteId: string) => `/organizations/${orgId}/seo/core-web-vitals/website/${websiteId}/average`,
  CWV_MEASURE_ALL: (orgId: string, websiteId: string) => `/organizations/${orgId}/seo/core-web-vitals/website/${websiteId}/measure-all`,

  // Index Status
  INDEX_STATUS: (orgId: string, websiteId: string) => `/organizations/${orgId}/seo/index-status/website/${websiteId}`,
  INDEX_STATUS_URL: (orgId: string, websiteId: string) => `/organizations/${orgId}/seo/index-status/website/${websiteId}/url`,
  INDEX_SUMMARY: (orgId: string, websiteId: string) => `/organizations/${orgId}/seo/index-status/website/${websiteId}/summary`,
  INDEX_SYNC: (orgId: string, websiteId: string) => `/organizations/${orgId}/seo/index-status/website/${websiteId}/sync`,
  INDEX_REQUEST: (orgId: string, websiteId: string) => `/organizations/${orgId}/seo/index-status/website/${websiteId}/request-indexing`,
  INDEX_NEEDING: (orgId: string, websiteId: string) => `/organizations/${orgId}/seo/index-status/website/${websiteId}/needing-indexing`,
  INDEX_NOT_INDEXED: (orgId: string, websiteId: string) => `/organizations/${orgId}/seo/index-status/website/${websiteId}/not-indexed`,
  INDEX_CHECK_URL: (orgId: string, websiteId: string) => `/organizations/${orgId}/seo/index-status/website/${websiteId}/check-url`,
  INDEX_INITIALIZE: (orgId: string, websiteId: string) => `/organizations/${orgId}/seo/index-status/website/${websiteId}/initialize`,

  // GSC Integration
  GSC_OAUTH_URL: (orgId: string) => `/organizations/${orgId}/integrations/gsc/oauth/url`,
  GSC_OAUTH_CALLBACK: (orgId: string) => `/organizations/${orgId}/integrations/gsc/oauth/callback`,
  GSC_CONNECTION: (orgId: string, websiteId: string) => `/organizations/${orgId}/integrations/gsc/website/${websiteId}`,
  GSC_CONNECTIONS: (orgId: string) => `/organizations/${orgId}/integrations/gsc`,
  GSC_SELECT_PROPERTY: (orgId: string, websiteId: string) => `/organizations/${orgId}/integrations/gsc/website/${websiteId}/select-property`,
  GSC_SYNC: (orgId: string, websiteId: string) => `/organizations/${orgId}/integrations/gsc/website/${websiteId}/sync`,
  GSC_PERFORMANCE: (orgId: string, websiteId: string) => `/organizations/${orgId}/integrations/gsc/website/${websiteId}/performance`,
  GSC_PROPERTIES: (orgId: string, websiteId: string) => `/organizations/${orgId}/integrations/gsc/website/${websiteId}/properties`,

  // GA4 Integration
  GA4_OAUTH_URL: (orgId: string) => `/organizations/${orgId}/integrations/ga4/oauth/url`,
  GA4_OAUTH_CALLBACK: (orgId: string) => `/organizations/${orgId}/integrations/ga4/oauth/callback`,
  GA4_CONNECTION: (orgId: string, websiteId: string) => `/organizations/${orgId}/integrations/ga4/website/${websiteId}`,
  GA4_CONNECTIONS: (orgId: string) => `/organizations/${orgId}/integrations/ga4`,
  GA4_SELECT_PROPERTY: (orgId: string, websiteId: string) => `/organizations/${orgId}/integrations/ga4/website/${websiteId}/select-property`,
  GA4_SYNC: (orgId: string, websiteId: string) => `/organizations/${orgId}/integrations/ga4/website/${websiteId}/sync`,
  GA4_TRAFFIC: (orgId: string, websiteId: string) => `/organizations/${orgId}/integrations/ga4/website/${websiteId}/traffic`,
  GA4_PROPERTIES: (orgId: string, websiteId: string) => `/organizations/${orgId}/integrations/ga4/website/${websiteId}/properties`,
};

// ============================================
// SEO Health API
// ============================================

export const seoHealthApi = {
  getHealth: (organizationId: string, websiteId: string) =>
    api.get<SeoHealth>(SEO_ENDPOINTS.HEALTH(organizationId, websiteId)),

  getHistory: (organizationId: string, websiteId: string, startDate: string, endDate: string) =>
    api.get<SeoHealthHistory[]>(SEO_ENDPOINTS.HEALTH_HISTORY(organizationId, websiteId), {
      params: { startDate, endDate },
    }),

  getRecentHistory: (organizationId: string, websiteId: string, days?: number) =>
    api.get<SeoHealthHistory[]>(SEO_ENDPOINTS.HEALTH_RECENT(organizationId, websiteId), {
      params: { days },
    }),

  getScores: (organizationId: string, websiteId: string) =>
    api.get<SeoHealth>(SEO_ENDPOINTS.HEALTH(organizationId, websiteId)),
};

// ============================================
// SEO Audit API
// ============================================

export const seoAuditApi = {
  startAudit: (organizationId: string, data: StartAuditRequest) =>
    api.post<SeoAudit>(SEO_ENDPOINTS.AUDITS(organizationId), data),

  getAudits: (organizationId: string, params?: { page?: number; size?: number }) =>
    api.get<PagedResponse<SeoAudit>>(SEO_ENDPOINTS.AUDITS(organizationId), { params }),

  getAudit: (organizationId: string, auditId: string) =>
    api.get<SeoAudit>(SEO_ENDPOINTS.AUDIT(organizationId, auditId)),

  getWebsiteAudits: (organizationId: string, websiteId: string, params?: { page?: number; size?: number }) =>
    api.get<PagedResponse<SeoAudit>>(SEO_ENDPOINTS.WEBSITE_AUDITS(organizationId, websiteId), { params }),

  getLatestAudit: (organizationId: string, websiteId: string) =>
    api.get<SeoAudit>(SEO_ENDPOINTS.LATEST_AUDIT(organizationId, websiteId)),

  getCrawlResults: (organizationId: string, auditId: string) =>
    api.get<CrawlResult[]>(SEO_ENDPOINTS.CRAWL_RESULTS(organizationId, auditId)),
};

// ============================================
// SEO Issue API
// ============================================

export const seoIssueApi = {
  getIssues: (
    organizationId: string,
    websiteId: string,
    params?: {
      page?: number;
      size?: number;
      status?: SeoIssueStatus;
      severity?: SeoIssueSeverity;
      category?: string;
    }
  ) => api.get<PagedResponse<SeoIssue>>(SEO_ENDPOINTS.ISSUES(organizationId, websiteId), { params }),

  getIssue: (organizationId: string, issueId: string) =>
    api.get<SeoIssue>(SEO_ENDPOINTS.ISSUE(organizationId, issueId)),

  getOpenIssues: (organizationId: string, websiteId: string) =>
    api.get<SeoIssue[]>(SEO_ENDPOINTS.ISSUES_OPEN(organizationId, websiteId)),

  getAutoFixableIssues: (organizationId: string, websiteId: string) =>
    api.get<SeoIssue[]>(SEO_ENDPOINTS.ISSUES_AUTO_FIXABLE(organizationId, websiteId)),

  getIssuesByPage: (organizationId: string, pageId: string) =>
    api.get<SeoIssue[]>(SEO_ENDPOINTS.ISSUES_BY_PAGE(organizationId, pageId)),

  updateStatus: (organizationId: string, issueId: string, data: UpdateIssueStatusRequest) =>
    api.patch<SeoIssue>(SEO_ENDPOINTS.ISSUE_STATUS(organizationId, issueId), data),

  bulkUpdate: (organizationId: string, data: BulkUpdateIssuesRequest) =>
    api.post<{ updated: number }>(SEO_ENDPOINTS.ISSUES_BULK_UPDATE(organizationId), data),

  autoFix: (organizationId: string, websiteId: string) =>
    api.post<SeoIssue[]>(SEO_ENDPOINTS.ISSUES_AUTO_FIX(organizationId, websiteId)),

  getStatsBySeverity: (organizationId: string, websiteId: string) =>
    api.get<Record<string, number>>(SEO_ENDPOINTS.ISSUES_STATS_SEVERITY(organizationId, websiteId)),

  getStatsByCategory: (organizationId: string, websiteId: string) =>
    api.get<Record<string, number>>(SEO_ENDPOINTS.ISSUES_STATS_CATEGORY(organizationId, websiteId)),

  getIssueTypes: (organizationId: string) =>
    api.get<SeoIssueType[]>(SEO_ENDPOINTS.ISSUE_TYPES(organizationId)),
};

// ============================================
// Core Web Vitals API
// ============================================

export const coreWebVitalsApi = {
  measure: (organizationId: string, data: MeasureVitalsRequest) =>
    api.post<CoreWebVitals>(SEO_ENDPOINTS.CWV_MEASURE(organizationId), data),

  getLatest: (organizationId: string, websiteId: string, deviceType?: DeviceType) =>
    api.get<CoreWebVitals>(SEO_ENDPOINTS.CWV_LATEST(organizationId, websiteId), {
      params: { deviceType },
    }),

  getForUrl: (organizationId: string, websiteId: string, url: string, deviceType?: DeviceType) =>
    api.get<CoreWebVitals>(SEO_ENDPOINTS.CWV_URL(organizationId, websiteId), {
      params: { url, deviceType },
    }),

  getHistory: (organizationId: string, websiteId: string, deviceType?: DeviceType, days?: number) =>
    api.get<CoreWebVitals[]>(SEO_ENDPOINTS.CWV_HISTORY(organizationId, websiteId), {
      params: { deviceType, days },
    }),

  getPageHistory: (organizationId: string, websiteId: string, url: string, days?: number) =>
    api.get<CoreWebVitals[]>(SEO_ENDPOINTS.CWV_PAGE_HISTORY(organizationId, websiteId), {
      params: { url, days },
    }),

  getAll: (organizationId: string, websiteId: string, params?: { page?: number; size?: number }) =>
    api.get<PagedResponse<CoreWebVitals>>(SEO_ENDPOINTS.CWV_ALL(organizationId, websiteId), { params }),

  getAverage: (organizationId: string, websiteId: string, deviceType?: DeviceType, days?: number) =>
    api.get<Record<string, unknown>>(SEO_ENDPOINTS.CWV_AVERAGE(organizationId, websiteId), {
      params: { deviceType, days },
    }),

  measureAll: (organizationId: string, websiteId: string) =>
    api.post<void>(SEO_ENDPOINTS.CWV_MEASURE_ALL(organizationId, websiteId)),
};

// ============================================
// Index Status API
// ============================================

export const indexStatusApi = {
  getStatuses: (organizationId: string, websiteId: string, params?: { page?: number; size?: number; state?: IndexState }) =>
    api.get<PagedResponse<IndexStatus>>(SEO_ENDPOINTS.INDEX_STATUS(organizationId, websiteId), { params }),

  getForUrl: (organizationId: string, websiteId: string, url: string) =>
    api.get<IndexStatus>(SEO_ENDPOINTS.INDEX_STATUS_URL(organizationId, websiteId), { params: { url } }),

  getSummary: (organizationId: string, websiteId: string) =>
    api.get<Record<string, unknown>>(SEO_ENDPOINTS.INDEX_SUMMARY(organizationId, websiteId)),

  sync: (organizationId: string, websiteId: string) =>
    api.post<void>(SEO_ENDPOINTS.INDEX_SYNC(organizationId, websiteId)),

  requestIndexing: (organizationId: string, websiteId: string, data: RequestIndexingRequest) =>
    api.post<{ requested: number; requestedUrls: string[]; failedUrls: string[] }>(
      SEO_ENDPOINTS.INDEX_REQUEST(organizationId, websiteId),
      data
    ),

  getNeedingIndexing: (organizationId: string, websiteId: string, limit?: number) =>
    api.get<IndexStatus[]>(SEO_ENDPOINTS.INDEX_NEEDING(organizationId, websiteId), { params: { limit } }),

  getNotIndexed: (organizationId: string, websiteId: string) =>
    api.get<IndexStatus[]>(SEO_ENDPOINTS.INDEX_NOT_INDEXED(organizationId, websiteId)),

  checkUrl: (organizationId: string, websiteId: string, url: string) =>
    api.post<IndexStatus>(SEO_ENDPOINTS.INDEX_CHECK_URL(organizationId, websiteId), null, { params: { url } }),

  initialize: (organizationId: string, websiteId: string) =>
    api.post<void>(SEO_ENDPOINTS.INDEX_INITIALIZE(organizationId, websiteId)),
};

// ============================================
// GSC Integration API
// ============================================

export const gscApi = {
  generateOAuthUrl: (organizationId: string, data: GscOAuthRequest) =>
    api.post<{ authUrl: string; state: string }>(SEO_ENDPOINTS.GSC_OAUTH_URL(organizationId), data),

  handleCallback: (organizationId: string, data: GscOAuthCallbackRequest) =>
    api.post<GscConnection>(SEO_ENDPOINTS.GSC_OAUTH_CALLBACK(organizationId), data),

  getConnection: (organizationId: string, websiteId: string) =>
    api.get<GscConnection>(SEO_ENDPOINTS.GSC_CONNECTION(organizationId, websiteId)),

  getConnections: (organizationId: string) =>
    api.get<GscConnection[]>(SEO_ENDPOINTS.GSC_CONNECTIONS(organizationId)),

  selectProperty: (organizationId: string, websiteId: string, data: SelectGscPropertyRequest) =>
    api.post<GscConnection>(SEO_ENDPOINTS.GSC_SELECT_PROPERTY(organizationId, websiteId), data),

  disconnect: (organizationId: string, websiteId: string) =>
    api.delete<void>(SEO_ENDPOINTS.GSC_CONNECTION(organizationId, websiteId)),

  sync: (organizationId: string, websiteId: string) =>
    api.post<void>(SEO_ENDPOINTS.GSC_SYNC(organizationId, websiteId)),

  getPerformance: (organizationId: string, websiteId: string, startDate: string, endDate: string) =>
    api.get<GscPerformance>(SEO_ENDPOINTS.GSC_PERFORMANCE(organizationId, websiteId), {
      params: { startDate, endDate },
    }),

  getProperties: (organizationId: string, websiteId: string) =>
    api.get<GscProperty[]>(SEO_ENDPOINTS.GSC_PROPERTIES(organizationId, websiteId)),
};

// ============================================
// GA4 Integration API
// ============================================

export const ga4Api = {
  generateOAuthUrl: (organizationId: string, data: GscOAuthRequest) =>
    api.post<{ authUrl: string; state: string }>(SEO_ENDPOINTS.GA4_OAUTH_URL(organizationId), data),

  handleCallback: (organizationId: string, data: GscOAuthCallbackRequest) =>
    api.post<Ga4Connection>(SEO_ENDPOINTS.GA4_OAUTH_CALLBACK(organizationId), data),

  getConnection: (organizationId: string, websiteId: string) =>
    api.get<Ga4Connection>(SEO_ENDPOINTS.GA4_CONNECTION(organizationId, websiteId)),

  getConnections: (organizationId: string) =>
    api.get<Ga4Connection[]>(SEO_ENDPOINTS.GA4_CONNECTIONS(organizationId)),

  selectProperty: (organizationId: string, websiteId: string, propertyId: string, propertyName?: string) =>
    api.post<Ga4Connection>(SEO_ENDPOINTS.GA4_SELECT_PROPERTY(organizationId, websiteId), null, {
      params: { propertyId, propertyName },
    }),

  disconnect: (organizationId: string, websiteId: string) =>
    api.delete<void>(SEO_ENDPOINTS.GA4_CONNECTION(organizationId, websiteId)),

  sync: (organizationId: string, websiteId: string) =>
    api.post<void>(SEO_ENDPOINTS.GA4_SYNC(organizationId, websiteId)),

  getTraffic: (organizationId: string, websiteId: string, startDate: string, endDate: string) =>
    api.get<Ga4Traffic>(SEO_ENDPOINTS.GA4_TRAFFIC(organizationId, websiteId), {
      params: { startDate, endDate },
    }),

  getProperties: (organizationId: string, websiteId: string) =>
    api.get<Ga4Property[]>(SEO_ENDPOINTS.GA4_PROPERTIES(organizationId, websiteId)),
};

// ============================================
// Export all APIs
// ============================================

export const seoApi = {
  health: seoHealthApi,
  audits: seoAuditApi,
  issues: seoIssueApi,
  coreWebVitals: coreWebVitalsApi,
  indexStatus: indexStatusApi,
  gsc: gscApi,
  ga4: ga4Api,
};

export default seoApi;
