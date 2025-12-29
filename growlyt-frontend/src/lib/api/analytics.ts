/**
 * Analytics & Reporting API client - MOD-12
 */
import api from './client';
import type { PagedResponse } from '@/types/api';
import type {
  DashboardResponse,
  TrafficAnalyticsResponse,
  AnalyticsSnapshot,
  AiInsight,
  Goal,
  GoalRequest,
  GoalProgressPoint,
  GoalStatus,
  Report,
  ReportRequest,
  GenerateReportRequest,
  ReportDelivery,
  ScheduledReport,
  ScheduledReportRequest,
  TransparencyLog,
  TransparencyLogRequest,
  UpdateOutcomeRequest,
  TransparencySummary,
  ActionType,
  OutcomeStatus,
  RevenueAttribution,
  RevenueOverview,
  AttributionModel,
} from '@/types/analytics';

// ============================================
// API Endpoints
// ============================================

const ANALYTICS_ENDPOINTS = {
  // Dashboard
  DASHBOARD: (orgId: string) => `/organizations/${orgId}/analytics/dashboard`,
  DASHBOARD_QUICK: (orgId: string) => `/organizations/${orgId}/analytics/dashboard/quick`,
  DASHBOARD_REFRESH: (orgId: string) => `/organizations/${orgId}/analytics/dashboard/refresh`,

  // Traffic
  TRAFFIC: (orgId: string) => `/organizations/${orgId}/analytics/traffic`,

  // Snapshots
  SNAPSHOTS: (orgId: string) => `/organizations/${orgId}/analytics/snapshots`,
  SNAPSHOTS_LATEST: (orgId: string) => `/organizations/${orgId}/analytics/snapshots/latest`,

  // Insights
  INSIGHTS: (orgId: string) => `/organizations/${orgId}/analytics/insights`,
  INSIGHTS_REFRESH: (orgId: string) => `/organizations/${orgId}/analytics/insights/refresh`,
  INSIGHTS_DISMISS: (orgId: string, insightId: string) => `/organizations/${orgId}/analytics/insights/${insightId}/dismiss`,
  INSIGHTS_ACTION: (orgId: string, insightId: string) => `/organizations/${orgId}/analytics/insights/${insightId}/action`,

  // Health Score
  HEALTH_SCORE: (orgId: string) => `/organizations/${orgId}/analytics/health-score`,
  HEALTH_SCORE_HISTORY: (orgId: string) => `/organizations/${orgId}/analytics/health-score/history`,

  // Goals
  GOALS: (orgId: string) => `/organizations/${orgId}/goals`,
  GOAL: (orgId: string, goalId: string) => `/organizations/${orgId}/goals/${goalId}`,
  GOALS_ACTIVE: (orgId: string) => `/organizations/${orgId}/goals/active`,
  GOALS_AT_RISK: (orgId: string) => `/organizations/${orgId}/goals/at-risk`,
  GOALS_BY_STATUS: (orgId: string) => `/organizations/${orgId}/goals/by-status`,
  GOAL_PROGRESS: (orgId: string, goalId: string) => `/organizations/${orgId}/goals/${goalId}/progress`,
  GOAL_PAUSE: (orgId: string, goalId: string) => `/organizations/${orgId}/goals/${goalId}/pause`,
  GOAL_RESUME: (orgId: string, goalId: string) => `/organizations/${orgId}/goals/${goalId}/resume`,

  // Reports
  REPORTS: (orgId: string) => `/organizations/${orgId}/reports`,
  REPORT: (orgId: string, reportId: string) => `/organizations/${orgId}/reports/${reportId}`,
  REPORTS_TEMPLATES: (orgId: string) => `/organizations/${orgId}/reports/templates`,
  REPORTS_GENERATE: (orgId: string) => `/organizations/${orgId}/reports/generate`,
  REPORTS_DELIVERIES: (orgId: string) => `/organizations/${orgId}/reports/deliveries`,
  REPORTS_DELIVERY: (orgId: string, deliveryId: string) => `/organizations/${orgId}/reports/deliveries/${deliveryId}`,

  // Scheduled Reports
  SCHEDULED_REPORTS: (orgId: string) => `/organizations/${orgId}/scheduled-reports`,
  SCHEDULED_REPORT: (orgId: string, scheduleId: string) => `/organizations/${orgId}/scheduled-reports/${scheduleId}`,
  SCHEDULED_REPORTS_ACTIVE: (orgId: string) => `/organizations/${orgId}/scheduled-reports/active`,
  SCHEDULED_REPORT_PAUSE: (orgId: string, scheduleId: string) => `/organizations/${orgId}/scheduled-reports/${scheduleId}/pause`,
  SCHEDULED_REPORT_RESUME: (orgId: string, scheduleId: string) => `/organizations/${orgId}/scheduled-reports/${scheduleId}/resume`,

  // Transparency Log
  TRANSPARENCY_LOG: (orgId: string) => `/organizations/${orgId}/transparency-log`,
  TRANSPARENCY_LOG_ENTRY: (orgId: string, logId: string) => `/organizations/${orgId}/transparency-log/${logId}`,
  TRANSPARENCY_LOG_BY_ACTION_TYPE: (orgId: string) => `/organizations/${orgId}/transparency-log/by-action-type`,
  TRANSPARENCY_LOG_BY_OUTCOME: (orgId: string) => `/organizations/${orgId}/transparency-log/by-outcome-status`,
  TRANSPARENCY_LOG_BY_DATE: (orgId: string) => `/organizations/${orgId}/transparency-log/by-date-range`,
  TRANSPARENCY_LOG_BY_ENTITY: (orgId: string) => `/organizations/${orgId}/transparency-log/by-entity`,
  TRANSPARENCY_LOG_OUTCOME: (orgId: string, logId: string) => `/organizations/${orgId}/transparency-log/${logId}/outcome`,
  TRANSPARENCY_LOG_PENDING: (orgId: string) => `/organizations/${orgId}/transparency-log/pending-outcomes`,
  TRANSPARENCY_LOG_SUMMARY: (orgId: string) => `/organizations/${orgId}/transparency-log/summary`,
  TRANSPARENCY_LOG_CLEANUP: (orgId: string) => `/organizations/${orgId}/transparency-log/cleanup`,

  // Revenue Attribution
  REVENUE_ATTRIBUTION: (orgId: string) => `/organizations/${orgId}/revenue-attribution`,
  REVENUE_ATTRIBUTION_DETAIL: (orgId: string, attributionId: string) => `/organizations/${orgId}/revenue-attribution/${attributionId}`,
  REVENUE_ATTRIBUTION_BY_LEAD: (orgId: string, leadId: string) => `/organizations/${orgId}/revenue-attribution/by-lead/${leadId}`,
  REVENUE_ATTRIBUTION_BY_CONTENT: (orgId: string, contentId: string) => `/organizations/${orgId}/revenue-attribution/by-content/${contentId}`,
  REVENUE_ATTRIBUTION_OVERVIEW: (orgId: string) => `/organizations/${orgId}/revenue-attribution/overview`,
  REVENUE_ATTRIBUTION_RECALCULATE: (orgId: string, attributionId: string) => `/organizations/${orgId}/revenue-attribution/${attributionId}/recalculate`,
};

// ============================================
// Dashboard API
// ============================================

export const dashboardApi = {
  getDashboard: (organizationId: string, startDate: string, endDate: string) =>
    api.get<DashboardResponse>(ANALYTICS_ENDPOINTS.DASHBOARD(organizationId), {
      params: { startDate, endDate },
    }),

  getQuickDashboard: (organizationId: string) =>
    api.get<DashboardResponse>(ANALYTICS_ENDPOINTS.DASHBOARD_QUICK(organizationId)),

  refreshDashboard: (organizationId: string, startDate: string, endDate: string) =>
    api.post<DashboardResponse>(ANALYTICS_ENDPOINTS.DASHBOARD_REFRESH(organizationId), null, {
      params: { startDate, endDate },
    }),
};

// ============================================
// Traffic API
// ============================================

export const trafficApi = {
  getTrafficAnalytics: (organizationId: string, startDate: string, endDate: string) =>
    api.get<TrafficAnalyticsResponse>(ANALYTICS_ENDPOINTS.TRAFFIC(organizationId), {
      params: { startDate, endDate },
    }),
};

// ============================================
// Snapshots API
// ============================================

export const snapshotsApi = {
  getSnapshots: (organizationId: string, startDate: string, endDate: string) =>
    api.get<AnalyticsSnapshot[]>(ANALYTICS_ENDPOINTS.SNAPSHOTS(organizationId), {
      params: { startDate, endDate },
    }),

  getLatestSnapshot: (organizationId: string) =>
    api.get<AnalyticsSnapshot>(ANALYTICS_ENDPOINTS.SNAPSHOTS_LATEST(organizationId)),
};

// ============================================
// Insights API
// ============================================

export const insightsApi = {
  getInsights: (organizationId: string) =>
    api.get<AiInsight[]>(ANALYTICS_ENDPOINTS.INSIGHTS(organizationId)),

  refreshInsights: (organizationId: string) =>
    api.post<AiInsight[]>(ANALYTICS_ENDPOINTS.INSIGHTS_REFRESH(organizationId)),

  dismissInsight: (organizationId: string, insightId: string) =>
    api.post<void>(ANALYTICS_ENDPOINTS.INSIGHTS_DISMISS(organizationId, insightId)),

  actionInsight: (organizationId: string, insightId: string) =>
    api.post<void>(ANALYTICS_ENDPOINTS.INSIGHTS_ACTION(organizationId, insightId)),
};

// ============================================
// Health Score API
// ============================================

export const healthScoreApi = {
  getHealthScore: (organizationId: string) =>
    api.get<number>(ANALYTICS_ENDPOINTS.HEALTH_SCORE(organizationId)),

  getHealthScoreHistory: (organizationId: string, days?: number) =>
    api.get<AnalyticsSnapshot[]>(ANALYTICS_ENDPOINTS.HEALTH_SCORE_HISTORY(organizationId), {
      params: { days },
    }),
};

// ============================================
// Goals API
// ============================================

export const goalsApi = {
  getGoals: (organizationId: string, params?: { page?: number; size?: number }) =>
    api.get<PagedResponse<Goal>>(ANALYTICS_ENDPOINTS.GOALS(organizationId), { params }),

  getGoal: (organizationId: string, goalId: string, includeHistory?: boolean) =>
    api.get<Goal>(ANALYTICS_ENDPOINTS.GOAL(organizationId, goalId), {
      params: { includeHistory },
    }),

  createGoal: (organizationId: string, data: GoalRequest) =>
    api.post<Goal>(ANALYTICS_ENDPOINTS.GOALS(organizationId), data),

  updateGoal: (organizationId: string, goalId: string, data: GoalRequest) =>
    api.put<Goal>(ANALYTICS_ENDPOINTS.GOAL(organizationId, goalId), data),

  deleteGoal: (organizationId: string, goalId: string) =>
    api.delete<void>(ANALYTICS_ENDPOINTS.GOAL(organizationId, goalId)),

  getActiveGoals: (organizationId: string) =>
    api.get<Goal[]>(ANALYTICS_ENDPOINTS.GOALS_ACTIVE(organizationId)),

  getAtRiskGoals: (organizationId: string) =>
    api.get<Goal[]>(ANALYTICS_ENDPOINTS.GOALS_AT_RISK(organizationId)),

  getGoalsByStatus: (organizationId: string, statuses: GoalStatus[], params?: { page?: number; size?: number }) =>
    api.get<PagedResponse<Goal>>(ANALYTICS_ENDPOINTS.GOALS_BY_STATUS(organizationId), {
      params: { statuses: statuses.join(','), ...params },
    }),

  updateProgress: (organizationId: string, goalId: string, value: number, notes?: string) =>
    api.post<Goal>(ANALYTICS_ENDPOINTS.GOAL_PROGRESS(organizationId, goalId), null, {
      params: { value, notes },
    }),

  getProgressHistory: (organizationId: string, goalId: string) =>
    api.get<GoalProgressPoint[]>(ANALYTICS_ENDPOINTS.GOAL_PROGRESS(organizationId, goalId)),

  pauseGoal: (organizationId: string, goalId: string) =>
    api.post<Goal>(ANALYTICS_ENDPOINTS.GOAL_PAUSE(organizationId, goalId)),

  resumeGoal: (organizationId: string, goalId: string) =>
    api.post<Goal>(ANALYTICS_ENDPOINTS.GOAL_RESUME(organizationId, goalId)),
};

// ============================================
// Reports API
// ============================================

export const reportsApi = {
  getReports: (organizationId: string, params?: { page?: number; size?: number }) =>
    api.get<PagedResponse<Report>>(ANALYTICS_ENDPOINTS.REPORTS(organizationId), { params }),

  getReport: (organizationId: string, reportId: string) =>
    api.get<Report>(ANALYTICS_ENDPOINTS.REPORT(organizationId, reportId)),

  createReport: (organizationId: string, data: ReportRequest) =>
    api.post<Report>(ANALYTICS_ENDPOINTS.REPORTS(organizationId), data),

  updateReport: (organizationId: string, reportId: string, data: ReportRequest) =>
    api.put<Report>(ANALYTICS_ENDPOINTS.REPORT(organizationId, reportId), data),

  deleteReport: (organizationId: string, reportId: string) =>
    api.delete<void>(ANALYTICS_ENDPOINTS.REPORT(organizationId, reportId)),

  getTemplates: (organizationId: string) =>
    api.get<Report[]>(ANALYTICS_ENDPOINTS.REPORTS_TEMPLATES(organizationId)),

  generateReport: (organizationId: string, data: GenerateReportRequest) =>
    api.post<ReportDelivery>(ANALYTICS_ENDPOINTS.REPORTS_GENERATE(organizationId), data),

  getDeliveries: (organizationId: string, params?: { page?: number; size?: number }) =>
    api.get<PagedResponse<ReportDelivery>>(ANALYTICS_ENDPOINTS.REPORTS_DELIVERIES(organizationId), { params }),

  getDelivery: (organizationId: string, deliveryId: string) =>
    api.get<ReportDelivery>(ANALYTICS_ENDPOINTS.REPORTS_DELIVERY(organizationId, deliveryId)),
};

// ============================================
// Scheduled Reports API
// ============================================

export const scheduledReportsApi = {
  getScheduledReports: (organizationId: string, params?: { page?: number; size?: number }) =>
    api.get<PagedResponse<ScheduledReport>>(ANALYTICS_ENDPOINTS.SCHEDULED_REPORTS(organizationId), { params }),

  getScheduledReport: (organizationId: string, scheduleId: string) =>
    api.get<ScheduledReport>(ANALYTICS_ENDPOINTS.SCHEDULED_REPORT(organizationId, scheduleId)),

  createScheduledReport: (organizationId: string, data: ScheduledReportRequest) =>
    api.post<ScheduledReport>(ANALYTICS_ENDPOINTS.SCHEDULED_REPORTS(organizationId), data),

  updateScheduledReport: (organizationId: string, scheduleId: string, data: ScheduledReportRequest) =>
    api.put<ScheduledReport>(ANALYTICS_ENDPOINTS.SCHEDULED_REPORT(organizationId, scheduleId), data),

  deleteScheduledReport: (organizationId: string, scheduleId: string) =>
    api.delete<void>(ANALYTICS_ENDPOINTS.SCHEDULED_REPORT(organizationId, scheduleId)),

  getActiveScheduledReports: (organizationId: string) =>
    api.get<ScheduledReport[]>(ANALYTICS_ENDPOINTS.SCHEDULED_REPORTS_ACTIVE(organizationId)),

  pauseScheduledReport: (organizationId: string, scheduleId: string) =>
    api.post<ScheduledReport>(ANALYTICS_ENDPOINTS.SCHEDULED_REPORT_PAUSE(organizationId, scheduleId)),

  resumeScheduledReport: (organizationId: string, scheduleId: string) =>
    api.post<ScheduledReport>(ANALYTICS_ENDPOINTS.SCHEDULED_REPORT_RESUME(organizationId, scheduleId)),
};

// ============================================
// Transparency Log API
// ============================================

export const transparencyLogApi = {
  getLogs: (organizationId: string, params?: { page?: number; size?: number }) =>
    api.get<PagedResponse<TransparencyLog>>(ANALYTICS_ENDPOINTS.TRANSPARENCY_LOG(organizationId), { params }),

  getLogEntry: (organizationId: string, logId: string) =>
    api.get<TransparencyLog>(ANALYTICS_ENDPOINTS.TRANSPARENCY_LOG_ENTRY(organizationId, logId)),

  logAction: (organizationId: string, data: TransparencyLogRequest) =>
    api.post<TransparencyLog>(ANALYTICS_ENDPOINTS.TRANSPARENCY_LOG(organizationId), data),

  getLogsByActionType: (organizationId: string, actionType: ActionType, params?: { page?: number; size?: number }) =>
    api.get<PagedResponse<TransparencyLog>>(ANALYTICS_ENDPOINTS.TRANSPARENCY_LOG_BY_ACTION_TYPE(organizationId), {
      params: { actionType, ...params },
    }),

  getLogsByOutcomeStatus: (organizationId: string, status: OutcomeStatus, params?: { page?: number; size?: number }) =>
    api.get<PagedResponse<TransparencyLog>>(ANALYTICS_ENDPOINTS.TRANSPARENCY_LOG_BY_OUTCOME(organizationId), {
      params: { status, ...params },
    }),

  getLogsByDateRange: (organizationId: string, startDate: string, endDate: string, params?: { page?: number; size?: number }) =>
    api.get<PagedResponse<TransparencyLog>>(ANALYTICS_ENDPOINTS.TRANSPARENCY_LOG_BY_DATE(organizationId), {
      params: { startDate, endDate, ...params },
    }),

  getLogsByEntity: (organizationId: string, entityType: string, entityId: string) =>
    api.get<TransparencyLog[]>(ANALYTICS_ENDPOINTS.TRANSPARENCY_LOG_BY_ENTITY(organizationId), {
      params: { entityType, entityId },
    }),

  updateOutcome: (organizationId: string, logId: string, data: UpdateOutcomeRequest) =>
    api.put<TransparencyLog>(ANALYTICS_ENDPOINTS.TRANSPARENCY_LOG_OUTCOME(organizationId, logId), data),

  getPendingOutcomes: (organizationId: string, olderThanDays?: number) =>
    api.get<TransparencyLog[]>(ANALYTICS_ENDPOINTS.TRANSPARENCY_LOG_PENDING(organizationId), {
      params: { olderThanDays },
    }),

  getSummary: (organizationId: string, days?: number) =>
    api.get<TransparencySummary>(ANALYTICS_ENDPOINTS.TRANSPARENCY_LOG_SUMMARY(organizationId), {
      params: { days },
    }),

  deleteOldLogs: (organizationId: string, olderThanDays?: number) =>
    api.delete<void>(ANALYTICS_ENDPOINTS.TRANSPARENCY_LOG_CLEANUP(organizationId), {
      params: { olderThanDays },
    }),
};

// ============================================
// Revenue Attribution API
// ============================================

export const revenueAttributionApi = {
  getAttributions: (organizationId: string, params?: { page?: number; size?: number }) =>
    api.get<PagedResponse<RevenueAttribution>>(ANALYTICS_ENDPOINTS.REVENUE_ATTRIBUTION(organizationId), { params }),

  getAttribution: (organizationId: string, attributionId: string) =>
    api.get<RevenueAttribution>(ANALYTICS_ENDPOINTS.REVENUE_ATTRIBUTION_DETAIL(organizationId, attributionId)),

  recordAttribution: (
    organizationId: string,
    leadId: string,
    dealId: string,
    dealValue: number,
    touchpoints: Record<string, unknown>[],
    model?: AttributionModel,
    dealClosedAt?: string
  ) =>
    api.post<RevenueAttribution>(ANALYTICS_ENDPOINTS.REVENUE_ATTRIBUTION(organizationId), touchpoints, {
      params: { leadId, dealId, dealValue, model, dealClosedAt },
    }),

  getAttributionsForLead: (organizationId: string, leadId: string) =>
    api.get<RevenueAttribution[]>(ANALYTICS_ENDPOINTS.REVENUE_ATTRIBUTION_BY_LEAD(organizationId, leadId)),

  getAttributionsForContent: (organizationId: string, contentId: string) =>
    api.get<RevenueAttribution[]>(ANALYTICS_ENDPOINTS.REVENUE_ATTRIBUTION_BY_CONTENT(organizationId, contentId)),

  getRevenueOverview: (organizationId: string, startDate: string, endDate: string) =>
    api.get<RevenueOverview>(ANALYTICS_ENDPOINTS.REVENUE_ATTRIBUTION_OVERVIEW(organizationId), {
      params: { startDate, endDate },
    }),

  recalculateAttribution: (organizationId: string, attributionId: string, model: AttributionModel) =>
    api.post<RevenueAttribution>(ANALYTICS_ENDPOINTS.REVENUE_ATTRIBUTION_RECALCULATE(organizationId, attributionId), null, {
      params: { model },
    }),
};

// ============================================
// Export all APIs
// ============================================

export const analyticsApi = {
  dashboard: dashboardApi,
  traffic: trafficApi,
  snapshots: snapshotsApi,
  insights: insightsApi,
  healthScore: healthScoreApi,
  goals: goalsApi,
  reports: reportsApi,
  scheduledReports: scheduledReportsApi,
  transparencyLog: transparencyLogApi,
  revenueAttribution: revenueAttributionApi,
};

export default analyticsApi;
