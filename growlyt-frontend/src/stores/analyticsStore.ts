/**
 * Analytics & Reporting Store - MOD-12
 */
import { create } from 'zustand';
import type {
  DashboardResponse,
  TrafficAnalyticsResponse,
  AnalyticsSnapshot,
  AiInsight,
  Goal,
  GoalProgressPoint,
  Report,
  ReportDelivery,
  ScheduledReport,
  TransparencyLog,
  TransparencySummary,
  RevenueAttribution,
  RevenueOverview,
  DateRange,
} from '@/types/analytics';

interface AnalyticsState {
  // ============================================
  // Dashboard State
  // ============================================
  dashboard: DashboardResponse | null;
  dashboardLoading: boolean;
  dashboardError: string | null;
  dateRange: DateRange;

  // ============================================
  // Traffic State
  // ============================================
  trafficAnalytics: TrafficAnalyticsResponse | null;
  trafficLoading: boolean;
  trafficError: string | null;

  // ============================================
  // Snapshots State
  // ============================================
  snapshots: AnalyticsSnapshot[];
  latestSnapshot: AnalyticsSnapshot | null;
  snapshotsLoading: boolean;

  // ============================================
  // Insights State
  // ============================================
  insights: AiInsight[];
  insightsLoading: boolean;
  insightsRefreshing: boolean;

  // ============================================
  // Goals State
  // ============================================
  goals: Goal[];
  goalsTotalCount: number;
  goalsLoading: boolean;
  goalsError: string | null;
  selectedGoal: Goal | null;
  goalProgressHistory: GoalProgressPoint[];
  activeGoals: Goal[];
  atRiskGoals: Goal[];

  // ============================================
  // Reports State
  // ============================================
  reports: Report[];
  reportsTotalCount: number;
  reportsLoading: boolean;
  reportsError: string | null;
  selectedReport: Report | null;
  reportTemplates: Report[];
  reportDeliveries: ReportDelivery[];
  deliveriesTotalCount: number;
  deliveriesLoading: boolean;
  selectedDelivery: ReportDelivery | null;

  // ============================================
  // Scheduled Reports State
  // ============================================
  scheduledReports: ScheduledReport[];
  scheduledReportsTotalCount: number;
  scheduledReportsLoading: boolean;
  selectedScheduledReport: ScheduledReport | null;
  activeScheduledReports: ScheduledReport[];

  // ============================================
  // Transparency Log State
  // ============================================
  transparencyLogs: TransparencyLog[];
  transparencyLogsTotalCount: number;
  transparencyLogsLoading: boolean;
  selectedLogEntry: TransparencyLog | null;
  transparencySummary: TransparencySummary | null;
  pendingOutcomes: TransparencyLog[];

  // ============================================
  // Revenue Attribution State
  // ============================================
  revenueAttributions: RevenueAttribution[];
  attributionsTotalCount: number;
  attributionsLoading: boolean;
  selectedAttribution: RevenueAttribution | null;
  revenueOverview: RevenueOverview | null;
  revenueOverviewLoading: boolean;

  // ============================================
  // Dashboard Actions
  // ============================================
  setDashboard: (dashboard: DashboardResponse | null) => void;
  setDashboardLoading: (loading: boolean) => void;
  setDashboardError: (error: string | null) => void;
  setDateRange: (dateRange: DateRange) => void;

  // ============================================
  // Traffic Actions
  // ============================================
  setTrafficAnalytics: (traffic: TrafficAnalyticsResponse | null) => void;
  setTrafficLoading: (loading: boolean) => void;
  setTrafficError: (error: string | null) => void;

  // ============================================
  // Snapshots Actions
  // ============================================
  setSnapshots: (snapshots: AnalyticsSnapshot[]) => void;
  setLatestSnapshot: (snapshot: AnalyticsSnapshot | null) => void;
  setSnapshotsLoading: (loading: boolean) => void;

  // ============================================
  // Insights Actions
  // ============================================
  setInsights: (insights: AiInsight[]) => void;
  setInsightsLoading: (loading: boolean) => void;
  setInsightsRefreshing: (refreshing: boolean) => void;
  dismissInsight: (insightId: string) => void;
  actionInsight: (insightId: string) => void;

  // ============================================
  // Goals Actions
  // ============================================
  setGoals: (goals: Goal[]) => void;
  setGoalsTotalCount: (count: number) => void;
  setGoalsLoading: (loading: boolean) => void;
  setGoalsError: (error: string | null) => void;
  setSelectedGoal: (goal: Goal | null) => void;
  setGoalProgressHistory: (history: GoalProgressPoint[]) => void;
  setActiveGoals: (goals: Goal[]) => void;
  setAtRiskGoals: (goals: Goal[]) => void;
  addGoal: (goal: Goal) => void;
  updateGoal: (goal: Goal) => void;
  removeGoal: (goalId: string) => void;

  // ============================================
  // Reports Actions
  // ============================================
  setReports: (reports: Report[]) => void;
  setReportsTotalCount: (count: number) => void;
  setReportsLoading: (loading: boolean) => void;
  setReportsError: (error: string | null) => void;
  setSelectedReport: (report: Report | null) => void;
  setReportTemplates: (templates: Report[]) => void;
  setReportDeliveries: (deliveries: ReportDelivery[]) => void;
  setDeliveriesTotalCount: (count: number) => void;
  setDeliveriesLoading: (loading: boolean) => void;
  setSelectedDelivery: (delivery: ReportDelivery | null) => void;
  addReport: (report: Report) => void;
  updateReport: (report: Report) => void;
  removeReport: (reportId: string) => void;
  addDelivery: (delivery: ReportDelivery) => void;

  // ============================================
  // Scheduled Reports Actions
  // ============================================
  setScheduledReports: (reports: ScheduledReport[]) => void;
  setScheduledReportsTotalCount: (count: number) => void;
  setScheduledReportsLoading: (loading: boolean) => void;
  setSelectedScheduledReport: (report: ScheduledReport | null) => void;
  setActiveScheduledReports: (reports: ScheduledReport[]) => void;
  addScheduledReport: (report: ScheduledReport) => void;
  updateScheduledReport: (report: ScheduledReport) => void;
  removeScheduledReport: (reportId: string) => void;

  // ============================================
  // Transparency Log Actions
  // ============================================
  setTransparencyLogs: (logs: TransparencyLog[]) => void;
  setTransparencyLogsTotalCount: (count: number) => void;
  setTransparencyLogsLoading: (loading: boolean) => void;
  setSelectedLogEntry: (entry: TransparencyLog | null) => void;
  setTransparencySummary: (summary: TransparencySummary | null) => void;
  setPendingOutcomes: (outcomes: TransparencyLog[]) => void;
  addLogEntry: (entry: TransparencyLog) => void;
  updateLogEntry: (entry: TransparencyLog) => void;

  // ============================================
  // Revenue Attribution Actions
  // ============================================
  setRevenueAttributions: (attributions: RevenueAttribution[]) => void;
  setAttributionsTotalCount: (count: number) => void;
  setAttributionsLoading: (loading: boolean) => void;
  setSelectedAttribution: (attribution: RevenueAttribution | null) => void;
  setRevenueOverview: (overview: RevenueOverview | null) => void;
  setRevenueOverviewLoading: (loading: boolean) => void;
  addAttribution: (attribution: RevenueAttribution) => void;
  updateAttribution: (attribution: RevenueAttribution) => void;

  // ============================================
  // Reset Actions
  // ============================================
  resetAnalyticsState: () => void;
}

// Default date range (last 30 days)
const getDefaultDateRange = (): DateRange => {
  const endDate = new Date();
  endDate.setDate(endDate.getDate() - 1);
  const startDate = new Date(endDate);
  startDate.setDate(startDate.getDate() - 29);
  return {
    startDate: startDate.toISOString().split('T')[0],
    endDate: endDate.toISOString().split('T')[0],
  };
};

const initialState = {
  // Dashboard
  dashboard: null,
  dashboardLoading: false,
  dashboardError: null,
  dateRange: getDefaultDateRange(),

  // Traffic
  trafficAnalytics: null,
  trafficLoading: false,
  trafficError: null,

  // Snapshots
  snapshots: [],
  latestSnapshot: null,
  snapshotsLoading: false,

  // Insights
  insights: [],
  insightsLoading: false,
  insightsRefreshing: false,

  // Goals
  goals: [],
  goalsTotalCount: 0,
  goalsLoading: false,
  goalsError: null,
  selectedGoal: null,
  goalProgressHistory: [],
  activeGoals: [],
  atRiskGoals: [],

  // Reports
  reports: [],
  reportsTotalCount: 0,
  reportsLoading: false,
  reportsError: null,
  selectedReport: null,
  reportTemplates: [],
  reportDeliveries: [],
  deliveriesTotalCount: 0,
  deliveriesLoading: false,
  selectedDelivery: null,

  // Scheduled Reports
  scheduledReports: [],
  scheduledReportsTotalCount: 0,
  scheduledReportsLoading: false,
  selectedScheduledReport: null,
  activeScheduledReports: [],

  // Transparency Log
  transparencyLogs: [],
  transparencyLogsTotalCount: 0,
  transparencyLogsLoading: false,
  selectedLogEntry: null,
  transparencySummary: null,
  pendingOutcomes: [],

  // Revenue Attribution
  revenueAttributions: [],
  attributionsTotalCount: 0,
  attributionsLoading: false,
  selectedAttribution: null,
  revenueOverview: null,
  revenueOverviewLoading: false,
};

export const useAnalyticsStore = create<AnalyticsState>()((set) => ({
  ...initialState,

  // ============================================
  // Dashboard Actions
  // ============================================
  setDashboard: (dashboard) => set({ dashboard }),
  setDashboardLoading: (dashboardLoading) => set({ dashboardLoading }),
  setDashboardError: (dashboardError) => set({ dashboardError }),
  setDateRange: (dateRange) => set({ dateRange }),

  // ============================================
  // Traffic Actions
  // ============================================
  setTrafficAnalytics: (trafficAnalytics) => set({ trafficAnalytics }),
  setTrafficLoading: (trafficLoading) => set({ trafficLoading }),
  setTrafficError: (trafficError) => set({ trafficError }),

  // ============================================
  // Snapshots Actions
  // ============================================
  setSnapshots: (snapshots) => set({ snapshots }),
  setLatestSnapshot: (latestSnapshot) => set({ latestSnapshot }),
  setSnapshotsLoading: (snapshotsLoading) => set({ snapshotsLoading }),

  // ============================================
  // Insights Actions
  // ============================================
  setInsights: (insights) => set({ insights }),
  setInsightsLoading: (insightsLoading) => set({ insightsLoading }),
  setInsightsRefreshing: (insightsRefreshing) => set({ insightsRefreshing }),
  dismissInsight: (insightId) =>
    set((state) => ({
      insights: state.insights.map((i) =>
        i.id === insightId ? { ...i, isDismissed: true } : i
      ),
    })),
  actionInsight: (insightId) =>
    set((state) => ({
      insights: state.insights.map((i) =>
        i.id === insightId ? { ...i, isActioned: true } : i
      ),
    })),

  // ============================================
  // Goals Actions
  // ============================================
  setGoals: (goals) => set({ goals }),
  setGoalsTotalCount: (goalsTotalCount) => set({ goalsTotalCount }),
  setGoalsLoading: (goalsLoading) => set({ goalsLoading }),
  setGoalsError: (goalsError) => set({ goalsError }),
  setSelectedGoal: (selectedGoal) => set({ selectedGoal }),
  setGoalProgressHistory: (goalProgressHistory) => set({ goalProgressHistory }),
  setActiveGoals: (activeGoals) => set({ activeGoals }),
  setAtRiskGoals: (atRiskGoals) => set({ atRiskGoals }),
  addGoal: (goal) =>
    set((state) => ({
      goals: [goal, ...state.goals],
      goalsTotalCount: state.goalsTotalCount + 1,
    })),
  updateGoal: (goal) =>
    set((state) => ({
      goals: state.goals.map((g) => (g.id === goal.id ? goal : g)),
      selectedGoal: state.selectedGoal?.id === goal.id ? goal : state.selectedGoal,
      activeGoals: state.activeGoals.map((g) => (g.id === goal.id ? goal : g)),
      atRiskGoals: state.atRiskGoals.map((g) => (g.id === goal.id ? goal : g)),
    })),
  removeGoal: (goalId) =>
    set((state) => ({
      goals: state.goals.filter((g) => g.id !== goalId),
      goalsTotalCount: state.goalsTotalCount - 1,
      selectedGoal: state.selectedGoal?.id === goalId ? null : state.selectedGoal,
      activeGoals: state.activeGoals.filter((g) => g.id !== goalId),
      atRiskGoals: state.atRiskGoals.filter((g) => g.id !== goalId),
    })),

  // ============================================
  // Reports Actions
  // ============================================
  setReports: (reports) => set({ reports }),
  setReportsTotalCount: (reportsTotalCount) => set({ reportsTotalCount }),
  setReportsLoading: (reportsLoading) => set({ reportsLoading }),
  setReportsError: (reportsError) => set({ reportsError }),
  setSelectedReport: (selectedReport) => set({ selectedReport }),
  setReportTemplates: (reportTemplates) => set({ reportTemplates }),
  setReportDeliveries: (reportDeliveries) => set({ reportDeliveries }),
  setDeliveriesTotalCount: (deliveriesTotalCount) => set({ deliveriesTotalCount }),
  setDeliveriesLoading: (deliveriesLoading) => set({ deliveriesLoading }),
  setSelectedDelivery: (selectedDelivery) => set({ selectedDelivery }),
  addReport: (report) =>
    set((state) => ({
      reports: [report, ...state.reports],
      reportsTotalCount: state.reportsTotalCount + 1,
    })),
  updateReport: (report) =>
    set((state) => ({
      reports: state.reports.map((r) => (r.id === report.id ? report : r)),
      selectedReport: state.selectedReport?.id === report.id ? report : state.selectedReport,
    })),
  removeReport: (reportId) =>
    set((state) => ({
      reports: state.reports.filter((r) => r.id !== reportId),
      reportsTotalCount: state.reportsTotalCount - 1,
      selectedReport: state.selectedReport?.id === reportId ? null : state.selectedReport,
    })),
  addDelivery: (delivery) =>
    set((state) => ({
      reportDeliveries: [delivery, ...state.reportDeliveries],
      deliveriesTotalCount: state.deliveriesTotalCount + 1,
    })),

  // ============================================
  // Scheduled Reports Actions
  // ============================================
  setScheduledReports: (scheduledReports) => set({ scheduledReports }),
  setScheduledReportsTotalCount: (scheduledReportsTotalCount) => set({ scheduledReportsTotalCount }),
  setScheduledReportsLoading: (scheduledReportsLoading) => set({ scheduledReportsLoading }),
  setSelectedScheduledReport: (selectedScheduledReport) => set({ selectedScheduledReport }),
  setActiveScheduledReports: (activeScheduledReports) => set({ activeScheduledReports }),
  addScheduledReport: (report) =>
    set((state) => ({
      scheduledReports: [report, ...state.scheduledReports],
      scheduledReportsTotalCount: state.scheduledReportsTotalCount + 1,
    })),
  updateScheduledReport: (report) =>
    set((state) => ({
      scheduledReports: state.scheduledReports.map((r) => (r.id === report.id ? report : r)),
      selectedScheduledReport:
        state.selectedScheduledReport?.id === report.id ? report : state.selectedScheduledReport,
      activeScheduledReports: state.activeScheduledReports.map((r) => (r.id === report.id ? report : r)),
    })),
  removeScheduledReport: (reportId) =>
    set((state) => ({
      scheduledReports: state.scheduledReports.filter((r) => r.id !== reportId),
      scheduledReportsTotalCount: state.scheduledReportsTotalCount - 1,
      selectedScheduledReport:
        state.selectedScheduledReport?.id === reportId ? null : state.selectedScheduledReport,
      activeScheduledReports: state.activeScheduledReports.filter((r) => r.id !== reportId),
    })),

  // ============================================
  // Transparency Log Actions
  // ============================================
  setTransparencyLogs: (transparencyLogs) => set({ transparencyLogs }),
  setTransparencyLogsTotalCount: (transparencyLogsTotalCount) => set({ transparencyLogsTotalCount }),
  setTransparencyLogsLoading: (transparencyLogsLoading) => set({ transparencyLogsLoading }),
  setSelectedLogEntry: (selectedLogEntry) => set({ selectedLogEntry }),
  setTransparencySummary: (transparencySummary) => set({ transparencySummary }),
  setPendingOutcomes: (pendingOutcomes) => set({ pendingOutcomes }),
  addLogEntry: (entry) =>
    set((state) => ({
      transparencyLogs: [entry, ...state.transparencyLogs],
      transparencyLogsTotalCount: state.transparencyLogsTotalCount + 1,
    })),
  updateLogEntry: (entry) =>
    set((state) => ({
      transparencyLogs: state.transparencyLogs.map((l) => (l.id === entry.id ? entry : l)),
      selectedLogEntry: state.selectedLogEntry?.id === entry.id ? entry : state.selectedLogEntry,
      pendingOutcomes: state.pendingOutcomes.map((l) => (l.id === entry.id ? entry : l)),
    })),

  // ============================================
  // Revenue Attribution Actions
  // ============================================
  setRevenueAttributions: (revenueAttributions) => set({ revenueAttributions }),
  setAttributionsTotalCount: (attributionsTotalCount) => set({ attributionsTotalCount }),
  setAttributionsLoading: (attributionsLoading) => set({ attributionsLoading }),
  setSelectedAttribution: (selectedAttribution) => set({ selectedAttribution }),
  setRevenueOverview: (revenueOverview) => set({ revenueOverview }),
  setRevenueOverviewLoading: (revenueOverviewLoading) => set({ revenueOverviewLoading }),
  addAttribution: (attribution) =>
    set((state) => ({
      revenueAttributions: [attribution, ...state.revenueAttributions],
      attributionsTotalCount: state.attributionsTotalCount + 1,
    })),
  updateAttribution: (attribution) =>
    set((state) => ({
      revenueAttributions: state.revenueAttributions.map((a) =>
        a.id === attribution.id ? attribution : a
      ),
      selectedAttribution:
        state.selectedAttribution?.id === attribution.id ? attribution : state.selectedAttribution,
    })),

  // ============================================
  // Reset Actions
  // ============================================
  resetAnalyticsState: () => set(initialState),
}));

// ============================================
// Selectors
// ============================================

export const selectDashboard = (state: AnalyticsState) => state.dashboard;
export const selectDashboardLoading = (state: AnalyticsState) => state.dashboardLoading;
export const selectDateRange = (state: AnalyticsState) => state.dateRange;
export const selectHealthScore = (state: AnalyticsState) => state.dashboard?.healthScore ?? 0;
export const selectTrafficSummary = (state: AnalyticsState) => state.dashboard?.trafficSummary;
export const selectSeoSummary = (state: AnalyticsState) => state.dashboard?.seoSummary;
export const selectContentSummary = (state: AnalyticsState) => state.dashboard?.contentSummary;
export const selectLeadSummary = (state: AnalyticsState) => state.dashboard?.leadSummary;
export const selectGoalSummary = (state: AnalyticsState) => state.dashboard?.goalSummary;
export const selectInsights = (state: AnalyticsState) => state.insights.filter((i) => !i.isDismissed);
export const selectActiveGoals = (state: AnalyticsState) => state.activeGoals;
export const selectAtRiskGoals = (state: AnalyticsState) => state.atRiskGoals;
export const selectRevenueOverview = (state: AnalyticsState) => state.revenueOverview;
export const selectTransparencySummary = (state: AnalyticsState) => state.transparencySummary;
