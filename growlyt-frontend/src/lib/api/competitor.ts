/**
 * Competitor Intelligence API client - MOD-08
 */
import api from './client';
import type { PagedResponse } from '@/types/api';
import type {
  Competitor,
  CompetitorRequest,
  CompetitorMetrics,
  CompetitorContent,
  CompetitorKeyword,
  CompetitorBacklink,
  ContentGap,
  ContentGapActionRequest,
  ContentGapStatus,
  StrategyRecommendation,
  RecommendationActionRequest,
  RecommendationType,
  RecommendationStatus,
  ImpactLevel,
  OvertakePlan,
  OvertakePlanProgressRequest,
  CompetitorAlert,
  AlertHistory,
  AlertConfigRequest,
  MarketPosition,
  CompetitorComparison,
  CompetitorDashboard,
  CompetitorLimits,
  CompetitorStatus,
  CompetitorContentType,
} from '@/types/competitor';

// ============================================
// API Endpoints
// ============================================

const COMPETITOR_ENDPOINTS = {
  // Competitors CRUD
  COMPETITORS: (orgId: string) => `/organizations/${orgId}/competitors`,
  COMPETITOR: (orgId: string, competitorId: string) => `/organizations/${orgId}/competitors/${competitorId}`,
  COMPETITOR_RESTORE: (orgId: string, competitorId: string) => `/organizations/${orgId}/competitors/${competitorId}/restore`,
  COMPETITOR_LIMITS: (orgId: string) => `/organizations/${orgId}/competitors/limits`,
  COMPETITOR_DASHBOARD: (orgId: string) => `/organizations/${orgId}/competitors/dashboard`,

  // Competitor Analysis
  COMPETITOR_ANALYZE: (orgId: string, competitorId: string) => `/organizations/${orgId}/competitors/${competitorId}/analyze`,
  COMPETITORS_ANALYZE_ALL: (orgId: string) => `/organizations/${orgId}/competitors/analyze-all`,
  COMPETITOR_METRICS: (orgId: string, competitorId: string) => `/organizations/${orgId}/competitors/${competitorId}/metrics`,
  COMPETITOR_CONTENT: (orgId: string, competitorId: string) => `/organizations/${orgId}/competitors/${competitorId}/content`,
  COMPETITOR_KEYWORDS: (orgId: string, competitorId: string) => `/organizations/${orgId}/competitors/${competitorId}/keywords`,
  COMPETITOR_BACKLINKS: (orgId: string, competitorId: string) => `/organizations/${orgId}/competitors/${competitorId}/backlinks`,

  // Content Gaps
  CONTENT_GAPS: (orgId: string) => `/organizations/${orgId}/competitors/content-gaps`,
  CONTENT_GAPS_TOP: (orgId: string) => `/organizations/${orgId}/competitors/content-gaps/top-opportunities`,
  CONTENT_GAP_ACTION: (orgId: string, gapId: string) => `/organizations/${orgId}/competitors/content-gaps/${gapId}/action`,
  CONTENT_GAPS_REFRESH: (orgId: string) => `/organizations/${orgId}/competitors/content-gaps/refresh`,

  // Recommendations
  RECOMMENDATIONS: (orgId: string) => `/organizations/${orgId}/competitors/recommendations`,
  RECOMMENDATIONS_HIGH_IMPACT: (orgId: string) => `/organizations/${orgId}/competitors/recommendations/high-impact`,
  RECOMMENDATION_ACTION: (orgId: string, recId: string) => `/organizations/${orgId}/competitors/recommendations/${recId}/action`,
  RECOMMENDATIONS_REFRESH: (orgId: string) => `/organizations/${orgId}/competitors/recommendations/refresh`,

  // Overtake Plans
  OVERTAKE_PLAN_GENERATE: (orgId: string, competitorId: string) => `/organizations/${orgId}/competitors/${competitorId}/overtake-plan`,
  OVERTAKE_PLAN_GET: (orgId: string, competitorId: string) => `/organizations/${orgId}/competitors/${competitorId}/overtake-plan`,
  OVERTAKE_PLAN_BY_ID: (orgId: string, planId: string) => `/organizations/${orgId}/competitors/overtake-plans/${planId}`,
  OVERTAKE_PLAN_ACTIVATE: (orgId: string, planId: string) => `/organizations/${orgId}/competitors/overtake-plans/${planId}/activate`,
  OVERTAKE_PLAN_PAUSE: (orgId: string, planId: string) => `/organizations/${orgId}/competitors/overtake-plans/${planId}/pause`,
  OVERTAKE_PLAN_PROGRESS: (orgId: string, planId: string) => `/organizations/${orgId}/competitors/overtake-plans/${planId}/progress`,
  OVERTAKE_PLANS_ACTIVE: (orgId: string) => `/organizations/${orgId}/competitors/overtake-plans/active`,

  // Alerts
  ALERTS_CONFIG: (orgId: string) => `/organizations/${orgId}/competitors/alerts/config`,
  ALERT_CONFIG: (orgId: string, alertId: string) => `/organizations/${orgId}/competitors/alerts/config/${alertId}`,
  ALERTS_HISTORY: (orgId: string) => `/organizations/${orgId}/competitors/alerts/history`,
  ALERTS_RECENT: (orgId: string) => `/organizations/${orgId}/competitors/alerts/recent`,
  ALERTS_UNREAD: (orgId: string) => `/organizations/${orgId}/competitors/alerts/unread`,
  ALERTS_UNREAD_COUNT: (orgId: string) => `/organizations/${orgId}/competitors/alerts/unread/count`,
  ALERT_MARK_READ: (orgId: string, historyId: string) => `/organizations/${orgId}/competitors/alerts/history/${historyId}/read`,
  ALERTS_MARK_ALL_READ: (orgId: string) => `/organizations/${orgId}/competitors/alerts/history/read-all`,

  // Market Position
  MARKET_POSITION: (orgId: string) => `/organizations/${orgId}/competitors/market-position`,
  MARKET_POSITION_HISTORY: (orgId: string) => `/organizations/${orgId}/competitors/market-position/history`,
  MARKET_POSITION_REFRESH: (orgId: string) => `/organizations/${orgId}/competitors/market-position/refresh`,
  COMPETITOR_COMPARE: (orgId: string, competitorId: string) => `/organizations/${orgId}/competitors/compare/${competitorId}`,
  COMPETITOR_COMPARE_HISTORY: (orgId: string, competitorId: string) => `/organizations/${orgId}/competitors/compare/${competitorId}/history`,
  COMPETITORS_COMPARE_MULTIPLE: (orgId: string) => `/organizations/${orgId}/competitors/compare`,
};

// ============================================
// Competitor CRUD API
// ============================================

export const competitorApi = {
  // List competitors
  list: (
    orgId: string,
    params?: {
      status?: CompetitorStatus;
      search?: string;
      page?: number;
      size?: number;
    }
  ) =>
    api.get<PagedResponse<Competitor>>(COMPETITOR_ENDPOINTS.COMPETITORS(orgId), { params }),

  // Get single competitor
  get: (orgId: string, competitorId: string) =>
    api.get<Competitor>(COMPETITOR_ENDPOINTS.COMPETITOR(orgId, competitorId)),

  // Create competitor
  create: (orgId: string, data: CompetitorRequest) =>
    api.post<Competitor>(COMPETITOR_ENDPOINTS.COMPETITORS(orgId), data),

  // Update competitor
  update: (orgId: string, competitorId: string, data: CompetitorRequest) =>
    api.put<Competitor>(COMPETITOR_ENDPOINTS.COMPETITOR(orgId, competitorId), data),

  // Archive competitor (soft delete)
  archive: (orgId: string, competitorId: string) =>
    api.delete<void>(COMPETITOR_ENDPOINTS.COMPETITOR(orgId, competitorId)),

  // Delete competitor permanently
  delete: (orgId: string, competitorId: string) =>
    api.delete<void>(COMPETITOR_ENDPOINTS.COMPETITOR(orgId, competitorId) + '?permanent=true'),

  // Restore competitor
  restore: (orgId: string, competitorId: string) =>
    api.post<Competitor>(COMPETITOR_ENDPOINTS.COMPETITOR_RESTORE(orgId, competitorId)),

  // Get limits
  getLimits: (orgId: string) =>
    api.get<CompetitorLimits>(COMPETITOR_ENDPOINTS.COMPETITOR_LIMITS(orgId)),

  // Get dashboard data
  getDashboard: (orgId: string) =>
    api.get<CompetitorDashboard>(COMPETITOR_ENDPOINTS.COMPETITOR_DASHBOARD(orgId)),
};

// ============================================
// Competitor Analysis API
// ============================================

export const competitorAnalysisApi = {
  // Trigger analysis
  analyzeCompetitor: (orgId: string, competitorId: string) =>
    api.post<void>(COMPETITOR_ENDPOINTS.COMPETITOR_ANALYZE(orgId, competitorId)),

  // Analyze all
  analyzeAll: (orgId: string) =>
    api.post<void>(COMPETITOR_ENDPOINTS.COMPETITORS_ANALYZE_ALL(orgId)),

  // Get metrics
  getMetrics: (
    orgId: string,
    competitorId: string,
    params?: {
      startDate?: string;
      endDate?: string;
      page?: number;
      size?: number;
    }
  ) =>
    api.get<PagedResponse<CompetitorMetrics>>(
      COMPETITOR_ENDPOINTS.COMPETITOR_METRICS(orgId, competitorId),
      { params }
    ),

  // Get content
  getContent: (
    orgId: string,
    competitorId: string,
    params?: {
      contentType?: CompetitorContentType;
      page?: number;
      size?: number;
    }
  ) =>
    api.get<PagedResponse<CompetitorContent>>(
      COMPETITOR_ENDPOINTS.COMPETITOR_CONTENT(orgId, competitorId),
      { params }
    ),

  // Get keywords
  getKeywords: (
    orgId: string,
    competitorId: string,
    params?: {
      search?: string;
      page?: number;
      size?: number;
    }
  ) =>
    api.get<PagedResponse<CompetitorKeyword>>(
      COMPETITOR_ENDPOINTS.COMPETITOR_KEYWORDS(orgId, competitorId),
      { params }
    ),

  // Get backlinks
  getBacklinks: (
    orgId: string,
    competitorId: string,
    params?: {
      dofollow?: boolean;
      page?: number;
      size?: number;
    }
  ) =>
    api.get<PagedResponse<CompetitorBacklink>>(
      COMPETITOR_ENDPOINTS.COMPETITOR_BACKLINKS(orgId, competitorId),
      { params }
    ),
};

// ============================================
// Content Gap API
// ============================================

export const contentGapApi = {
  // List content gaps
  list: (
    orgId: string,
    params?: {
      status?: ContentGapStatus;
      minOpportunityScore?: number;
      page?: number;
      size?: number;
    }
  ) =>
    api.get<PagedResponse<ContentGap>>(COMPETITOR_ENDPOINTS.CONTENT_GAPS(orgId), { params }),

  // Get top opportunities
  getTopOpportunities: (orgId: string, limit = 10) =>
    api.get<ContentGap[]>(COMPETITOR_ENDPOINTS.CONTENT_GAPS_TOP(orgId), { params: { limit } }),

  // Take action on gap
  takeAction: (orgId: string, gapId: string, data: ContentGapActionRequest) =>
    api.post<ContentGap>(COMPETITOR_ENDPOINTS.CONTENT_GAP_ACTION(orgId, gapId), data),

  // Refresh gaps
  refresh: (orgId: string) =>
    api.post<void>(COMPETITOR_ENDPOINTS.CONTENT_GAPS_REFRESH(orgId)),
};

// ============================================
// Strategy Recommendation API
// ============================================

export const recommendationApi = {
  // List recommendations
  list: (
    orgId: string,
    params?: {
      type?: RecommendationType;
      status?: RecommendationStatus;
      impact?: ImpactLevel;
      page?: number;
      size?: number;
    }
  ) =>
    api.get<PagedResponse<StrategyRecommendation>>(
      COMPETITOR_ENDPOINTS.RECOMMENDATIONS(orgId),
      { params }
    ),

  // Get high impact recommendations
  getHighImpact: (orgId: string, limit = 5) =>
    api.get<StrategyRecommendation[]>(
      COMPETITOR_ENDPOINTS.RECOMMENDATIONS_HIGH_IMPACT(orgId),
      { params: { limit } }
    ),

  // Take action
  takeAction: (orgId: string, recommendationId: string, data: RecommendationActionRequest) =>
    api.post<StrategyRecommendation>(
      COMPETITOR_ENDPOINTS.RECOMMENDATION_ACTION(orgId, recommendationId),
      data
    ),

  // Refresh recommendations
  refresh: (orgId: string) =>
    api.post<void>(COMPETITOR_ENDPOINTS.RECOMMENDATIONS_REFRESH(orgId)),
};

// ============================================
// Overtake Plan API
// ============================================

export const overtakePlanApi = {
  // Generate plan
  generate: (orgId: string, competitorId: string) =>
    api.post<OvertakePlan>(COMPETITOR_ENDPOINTS.OVERTAKE_PLAN_GENERATE(orgId, competitorId)),

  // Get plan for competitor
  getForCompetitor: (orgId: string, competitorId: string) =>
    api.get<OvertakePlan>(COMPETITOR_ENDPOINTS.OVERTAKE_PLAN_GET(orgId, competitorId)),

  // Get plan by ID
  get: (orgId: string, planId: string) =>
    api.get<OvertakePlan>(COMPETITOR_ENDPOINTS.OVERTAKE_PLAN_BY_ID(orgId, planId)),

  // Activate plan
  activate: (orgId: string, planId: string) =>
    api.post<OvertakePlan>(COMPETITOR_ENDPOINTS.OVERTAKE_PLAN_ACTIVATE(orgId, planId)),

  // Pause plan
  pause: (orgId: string, planId: string) =>
    api.post<OvertakePlan>(COMPETITOR_ENDPOINTS.OVERTAKE_PLAN_PAUSE(orgId, planId)),

  // Update progress
  updateProgress: (orgId: string, planId: string, data: OvertakePlanProgressRequest) =>
    api.post<OvertakePlan>(COMPETITOR_ENDPOINTS.OVERTAKE_PLAN_PROGRESS(orgId, planId), data),

  // Get active plans
  getActive: (orgId: string) =>
    api.get<OvertakePlan[]>(COMPETITOR_ENDPOINTS.OVERTAKE_PLANS_ACTIVE(orgId)),
};

// ============================================
// Alert API
// ============================================

export const competitorAlertApi = {
  // Get alert configs
  getConfigs: (orgId: string) =>
    api.get<PagedResponse<CompetitorAlert>>(COMPETITOR_ENDPOINTS.ALERTS_CONFIG(orgId)),

  // Create alert config
  createConfig: (orgId: string, data: AlertConfigRequest) =>
    api.post<CompetitorAlert>(COMPETITOR_ENDPOINTS.ALERTS_CONFIG(orgId), data),

  // Update alert config
  updateConfig: (orgId: string, alertId: string, data: AlertConfigRequest) =>
    api.put<CompetitorAlert>(COMPETITOR_ENDPOINTS.ALERT_CONFIG(orgId, alertId), data),

  // Delete alert config
  deleteConfig: (orgId: string, alertId: string) =>
    api.delete<void>(COMPETITOR_ENDPOINTS.ALERT_CONFIG(orgId, alertId)),

  // Get alert history
  getHistory: (orgId: string, params?: { page?: number; size?: number }) =>
    api.get<PagedResponse<AlertHistory>>(COMPETITOR_ENDPOINTS.ALERTS_HISTORY(orgId), { params }),

  // Get recent alerts
  getRecent: (orgId: string, limit = 10) =>
    api.get<AlertHistory[]>(COMPETITOR_ENDPOINTS.ALERTS_RECENT(orgId), { params: { limit } }),

  // Get unread alerts
  getUnread: (orgId: string) =>
    api.get<AlertHistory[]>(COMPETITOR_ENDPOINTS.ALERTS_UNREAD(orgId)),

  // Count unread
  countUnread: (orgId: string) =>
    api.get<{ count: number }>(COMPETITOR_ENDPOINTS.ALERTS_UNREAD_COUNT(orgId)),

  // Mark as read
  markAsRead: (orgId: string, historyId: string) =>
    api.post<void>(COMPETITOR_ENDPOINTS.ALERT_MARK_READ(orgId, historyId)),

  // Mark all as read
  markAllAsRead: (orgId: string) =>
    api.post<void>(COMPETITOR_ENDPOINTS.ALERTS_MARK_ALL_READ(orgId)),
};

// ============================================
// Market Position API
// ============================================

export const marketPositionApi = {
  // Get current position
  getCurrent: (orgId: string) =>
    api.get<MarketPosition>(COMPETITOR_ENDPOINTS.MARKET_POSITION(orgId)),

  // Get position history
  getHistory: (orgId: string, startDate: string, endDate: string) =>
    api.get<MarketPosition[]>(COMPETITOR_ENDPOINTS.MARKET_POSITION_HISTORY(orgId), {
      params: { startDate, endDate },
    }),

  // Refresh position
  refresh: (orgId: string) =>
    api.post<void>(COMPETITOR_ENDPOINTS.MARKET_POSITION_REFRESH(orgId)),

  // Get comparison with competitor
  getComparison: (orgId: string, competitorId: string) =>
    api.get<CompetitorComparison>(COMPETITOR_ENDPOINTS.COMPETITOR_COMPARE(orgId, competitorId)),

  // Get comparison history
  getComparisonHistory: (
    orgId: string,
    competitorId: string,
    startDate: string,
    endDate: string
  ) =>
    api.get<CompetitorComparison[]>(
      COMPETITOR_ENDPOINTS.COMPETITOR_COMPARE_HISTORY(orgId, competitorId),
      { params: { startDate, endDate } }
    ),

  // Compare multiple competitors
  compareMultiple: (orgId: string, competitorIds: string[]) =>
    api.post<CompetitorComparison[]>(
      COMPETITOR_ENDPOINTS.COMPETITORS_COMPARE_MULTIPLE(orgId),
      competitorIds
    ),
};

export default {
  competitor: competitorApi,
  analysis: competitorAnalysisApi,
  contentGaps: contentGapApi,
  recommendations: recommendationApi,
  overtakePlan: overtakePlanApi,
  alerts: competitorAlertApi,
  marketPosition: marketPositionApi,
};
