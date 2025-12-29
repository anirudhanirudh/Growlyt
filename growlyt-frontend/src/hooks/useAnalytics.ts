/**
 * Analytics & Reporting React Query Hooks - MOD-12
 */
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { toast } from 'sonner';
import { useAuthStore } from '@/stores/authStore';
import { useAnalyticsStore } from '@/stores/analyticsStore';
import {
  dashboardApi,
  trafficApi,
  snapshotsApi,
  insightsApi,
  healthScoreApi,
  goalsApi,
  reportsApi,
  scheduledReportsApi,
  transparencyLogApi,
  revenueAttributionApi,
} from '@/lib/api/analytics';
import type {
  GoalRequest,
  GoalStatus,
  ReportRequest,
  GenerateReportRequest,
  ScheduledReportRequest,
  TransparencyLogRequest,
  UpdateOutcomeRequest,
  ActionType,
  OutcomeStatus,
  AttributionModel,
} from '@/types/analytics';

// ============================================
// Query Keys
// ============================================

export const analyticsQueryKeys = {
  dashboard: {
    all: (orgId: string) => ['analytics-dashboard', orgId] as const,
    data: (orgId: string, startDate: string, endDate: string) =>
      ['analytics-dashboard', orgId, startDate, endDate] as const,
    quick: (orgId: string) => ['analytics-dashboard', orgId, 'quick'] as const,
  },
  traffic: {
    all: (orgId: string) => ['analytics-traffic', orgId] as const,
    data: (orgId: string, startDate: string, endDate: string) =>
      ['analytics-traffic', orgId, startDate, endDate] as const,
  },
  snapshots: {
    all: (orgId: string) => ['analytics-snapshots', orgId] as const,
    list: (orgId: string, startDate: string, endDate: string) =>
      ['analytics-snapshots', orgId, startDate, endDate] as const,
    latest: (orgId: string) => ['analytics-snapshots', orgId, 'latest'] as const,
  },
  insights: {
    all: (orgId: string) => ['analytics-insights', orgId] as const,
  },
  healthScore: {
    all: (orgId: string) => ['health-score', orgId] as const,
    current: (orgId: string) => ['health-score', orgId, 'current'] as const,
    history: (orgId: string, days: number) => ['health-score', orgId, 'history', days] as const,
  },
  goals: {
    all: (orgId: string) => ['goals', orgId] as const,
    list: (orgId: string, params?: Record<string, unknown>) => ['goals', orgId, 'list', params] as const,
    detail: (orgId: string, goalId: string) => ['goals', orgId, goalId] as const,
    active: (orgId: string) => ['goals', orgId, 'active'] as const,
    atRisk: (orgId: string) => ['goals', orgId, 'at-risk'] as const,
    byStatus: (orgId: string, statuses: GoalStatus[]) => ['goals', orgId, 'by-status', statuses] as const,
    progress: (orgId: string, goalId: string) => ['goals', orgId, goalId, 'progress'] as const,
  },
  reports: {
    all: (orgId: string) => ['reports', orgId] as const,
    list: (orgId: string, params?: Record<string, unknown>) => ['reports', orgId, 'list', params] as const,
    detail: (orgId: string, reportId: string) => ['reports', orgId, reportId] as const,
    templates: (orgId: string) => ['reports', orgId, 'templates'] as const,
    deliveries: (orgId: string, params?: Record<string, unknown>) => ['reports', orgId, 'deliveries', params] as const,
    delivery: (orgId: string, deliveryId: string) => ['reports', orgId, 'deliveries', deliveryId] as const,
  },
  scheduledReports: {
    all: (orgId: string) => ['scheduled-reports', orgId] as const,
    list: (orgId: string, params?: Record<string, unknown>) => ['scheduled-reports', orgId, 'list', params] as const,
    detail: (orgId: string, scheduleId: string) => ['scheduled-reports', orgId, scheduleId] as const,
    active: (orgId: string) => ['scheduled-reports', orgId, 'active'] as const,
  },
  transparencyLog: {
    all: (orgId: string) => ['transparency-log', orgId] as const,
    list: (orgId: string, params?: Record<string, unknown>) => ['transparency-log', orgId, 'list', params] as const,
    detail: (orgId: string, logId: string) => ['transparency-log', orgId, logId] as const,
    byActionType: (orgId: string, actionType: ActionType) =>
      ['transparency-log', orgId, 'by-action-type', actionType] as const,
    byOutcome: (orgId: string, status: OutcomeStatus) => ['transparency-log', orgId, 'by-outcome', status] as const,
    summary: (orgId: string, days: number) => ['transparency-log', orgId, 'summary', days] as const,
    pending: (orgId: string, days: number) => ['transparency-log', orgId, 'pending', days] as const,
  },
  revenueAttribution: {
    all: (orgId: string) => ['revenue-attribution', orgId] as const,
    list: (orgId: string, params?: Record<string, unknown>) =>
      ['revenue-attribution', orgId, 'list', params] as const,
    detail: (orgId: string, attributionId: string) => ['revenue-attribution', orgId, attributionId] as const,
    byLead: (orgId: string, leadId: string) => ['revenue-attribution', orgId, 'by-lead', leadId] as const,
    byContent: (orgId: string, contentId: string) => ['revenue-attribution', orgId, 'by-content', contentId] as const,
    overview: (orgId: string, startDate: string, endDate: string) =>
      ['revenue-attribution', orgId, 'overview', startDate, endDate] as const,
  },
};

// ============================================
// Dashboard Hooks
// ============================================

export function useDashboard(startDate: string, endDate: string) {
  const organization = useAuthStore((s) => s.organization);
  const setDashboard = useAnalyticsStore((s) => s.setDashboard);
  const setDashboardLoading = useAnalyticsStore((s) => s.setDashboardLoading);
  const setDashboardError = useAnalyticsStore((s) => s.setDashboardError);

  return useQuery({
    queryKey: analyticsQueryKeys.dashboard.data(organization?.id || '', startDate, endDate),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      setDashboardLoading(true);
      setDashboardError(null);
      try {
        const dashboard = await dashboardApi.getDashboard(organization.id, startDate, endDate);
        setDashboard(dashboard);
        return dashboard;
      } catch (error) {
        setDashboardError('Failed to load dashboard');
        throw error;
      } finally {
        setDashboardLoading(false);
      }
    },
    enabled: !!organization?.id && !!startDate && !!endDate,
    staleTime: 300000, // 5 minutes
  });
}

export function useQuickDashboard() {
  const organization = useAuthStore((s) => s.organization);
  const setDashboard = useAnalyticsStore((s) => s.setDashboard);
  const setDashboardLoading = useAnalyticsStore((s) => s.setDashboardLoading);

  return useQuery({
    queryKey: analyticsQueryKeys.dashboard.quick(organization?.id || ''),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      setDashboardLoading(true);
      try {
        const dashboard = await dashboardApi.getQuickDashboard(organization.id);
        setDashboard(dashboard);
        return dashboard;
      } finally {
        setDashboardLoading(false);
      }
    },
    enabled: !!organization?.id,
    staleTime: 300000,
  });
}

export function useRefreshDashboard() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const setDashboard = useAnalyticsStore((s) => s.setDashboard);

  return useMutation({
    mutationFn: async ({ startDate, endDate }: { startDate: string; endDate: string }) => {
      if (!organization?.id) throw new Error('No organization');
      return dashboardApi.refreshDashboard(organization.id, startDate, endDate);
    },
    onSuccess: (dashboard) => {
      setDashboard(dashboard);
      queryClient.invalidateQueries({ queryKey: analyticsQueryKeys.dashboard.all(organization?.id || '') });
      toast.success('Dashboard refreshed');
    },
    onError: () => {
      toast.error('Failed to refresh dashboard');
    },
  });
}

// ============================================
// Traffic Hooks
// ============================================

export function useTrafficAnalytics(startDate: string, endDate: string) {
  const organization = useAuthStore((s) => s.organization);
  const setTrafficAnalytics = useAnalyticsStore((s) => s.setTrafficAnalytics);
  const setTrafficLoading = useAnalyticsStore((s) => s.setTrafficLoading);
  const setTrafficError = useAnalyticsStore((s) => s.setTrafficError);

  return useQuery({
    queryKey: analyticsQueryKeys.traffic.data(organization?.id || '', startDate, endDate),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      setTrafficLoading(true);
      setTrafficError(null);
      try {
        const traffic = await trafficApi.getTrafficAnalytics(organization.id, startDate, endDate);
        setTrafficAnalytics(traffic);
        return traffic;
      } catch (error) {
        setTrafficError('Failed to load traffic analytics');
        throw error;
      } finally {
        setTrafficLoading(false);
      }
    },
    enabled: !!organization?.id && !!startDate && !!endDate,
    staleTime: 300000,
  });
}

// ============================================
// Snapshots Hooks
// ============================================

export function useSnapshots(startDate: string, endDate: string) {
  const organization = useAuthStore((s) => s.organization);
  const setSnapshots = useAnalyticsStore((s) => s.setSnapshots);
  const setSnapshotsLoading = useAnalyticsStore((s) => s.setSnapshotsLoading);

  return useQuery({
    queryKey: analyticsQueryKeys.snapshots.list(organization?.id || '', startDate, endDate),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      setSnapshotsLoading(true);
      try {
        const snapshots = await snapshotsApi.getSnapshots(organization.id, startDate, endDate);
        setSnapshots(snapshots);
        return snapshots;
      } finally {
        setSnapshotsLoading(false);
      }
    },
    enabled: !!organization?.id && !!startDate && !!endDate,
    staleTime: 300000,
  });
}

export function useLatestSnapshot() {
  const organization = useAuthStore((s) => s.organization);
  const setLatestSnapshot = useAnalyticsStore((s) => s.setLatestSnapshot);

  return useQuery({
    queryKey: analyticsQueryKeys.snapshots.latest(organization?.id || ''),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      const snapshot = await snapshotsApi.getLatestSnapshot(organization.id);
      setLatestSnapshot(snapshot);
      return snapshot;
    },
    enabled: !!organization?.id,
    staleTime: 300000,
  });
}

// ============================================
// Insights Hooks
// ============================================

export function useInsights() {
  const organization = useAuthStore((s) => s.organization);
  const setInsights = useAnalyticsStore((s) => s.setInsights);
  const setInsightsLoading = useAnalyticsStore((s) => s.setInsightsLoading);

  return useQuery({
    queryKey: analyticsQueryKeys.insights.all(organization?.id || ''),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      setInsightsLoading(true);
      try {
        const insights = await insightsApi.getInsights(organization.id);
        setInsights(insights);
        return insights;
      } finally {
        setInsightsLoading(false);
      }
    },
    enabled: !!organization?.id,
    staleTime: 600000, // 10 minutes
  });
}

export function useRefreshInsights() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const setInsights = useAnalyticsStore((s) => s.setInsights);
  const setInsightsRefreshing = useAnalyticsStore((s) => s.setInsightsRefreshing);

  return useMutation({
    mutationFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      setInsightsRefreshing(true);
      return insightsApi.refreshInsights(organization.id);
    },
    onSuccess: (insights) => {
      setInsights(insights);
      setInsightsRefreshing(false);
      queryClient.invalidateQueries({ queryKey: analyticsQueryKeys.insights.all(organization?.id || '') });
      toast.success('AI insights refreshed');
    },
    onError: () => {
      setInsightsRefreshing(false);
      toast.error('Failed to refresh insights');
    },
  });
}

export function useDismissInsight() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const dismissInsight = useAnalyticsStore((s) => s.dismissInsight);

  return useMutation({
    mutationFn: async (insightId: string) => {
      if (!organization?.id) throw new Error('No organization');
      return insightsApi.dismissInsight(organization.id, insightId);
    },
    onSuccess: (_, insightId) => {
      dismissInsight(insightId);
      queryClient.invalidateQueries({ queryKey: analyticsQueryKeys.insights.all(organization?.id || '') });
    },
    onError: () => {
      toast.error('Failed to dismiss insight');
    },
  });
}

export function useActionInsight() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const actionInsight = useAnalyticsStore((s) => s.actionInsight);

  return useMutation({
    mutationFn: async (insightId: string) => {
      if (!organization?.id) throw new Error('No organization');
      return insightsApi.actionInsight(organization.id, insightId);
    },
    onSuccess: (_, insightId) => {
      actionInsight(insightId);
      queryClient.invalidateQueries({ queryKey: analyticsQueryKeys.insights.all(organization?.id || '') });
      toast.success('Insight marked as actioned');
    },
    onError: () => {
      toast.error('Failed to mark insight as actioned');
    },
  });
}

// ============================================
// Goals Hooks
// ============================================

export function useGoals(params?: { page?: number; size?: number }) {
  const organization = useAuthStore((s) => s.organization);
  const setGoals = useAnalyticsStore((s) => s.setGoals);
  const setGoalsTotalCount = useAnalyticsStore((s) => s.setGoalsTotalCount);
  const setGoalsLoading = useAnalyticsStore((s) => s.setGoalsLoading);

  return useQuery({
    queryKey: analyticsQueryKeys.goals.list(organization?.id || '', params),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      setGoalsLoading(true);
      try {
        const result = await goalsApi.getGoals(organization.id, params);
        setGoals(result.content);
        setGoalsTotalCount(result.totalElements);
        return result;
      } finally {
        setGoalsLoading(false);
      }
    },
    enabled: !!organization?.id,
  });
}

export function useGoal(goalId: string, includeHistory?: boolean) {
  const organization = useAuthStore((s) => s.organization);
  const setSelectedGoal = useAnalyticsStore((s) => s.setSelectedGoal);
  const setGoalProgressHistory = useAnalyticsStore((s) => s.setGoalProgressHistory);

  return useQuery({
    queryKey: analyticsQueryKeys.goals.detail(organization?.id || '', goalId),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      const goal = await goalsApi.getGoal(organization.id, goalId, includeHistory);
      setSelectedGoal(goal);
      if (goal.progressHistory) {
        setGoalProgressHistory(goal.progressHistory);
      }
      return goal;
    },
    enabled: !!organization?.id && !!goalId,
  });
}

export function useActiveGoals() {
  const organization = useAuthStore((s) => s.organization);
  const setActiveGoals = useAnalyticsStore((s) => s.setActiveGoals);

  return useQuery({
    queryKey: analyticsQueryKeys.goals.active(organization?.id || ''),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      const goals = await goalsApi.getActiveGoals(organization.id);
      setActiveGoals(goals);
      return goals;
    },
    enabled: !!organization?.id,
  });
}

export function useAtRiskGoals() {
  const organization = useAuthStore((s) => s.organization);
  const setAtRiskGoals = useAnalyticsStore((s) => s.setAtRiskGoals);

  return useQuery({
    queryKey: analyticsQueryKeys.goals.atRisk(organization?.id || ''),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      const goals = await goalsApi.getAtRiskGoals(organization.id);
      setAtRiskGoals(goals);
      return goals;
    },
    enabled: !!organization?.id,
  });
}

export function useCreateGoal() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const addGoal = useAnalyticsStore((s) => s.addGoal);

  return useMutation({
    mutationFn: async (data: GoalRequest) => {
      if (!organization?.id) throw new Error('No organization');
      return goalsApi.createGoal(organization.id, data);
    },
    onSuccess: (goal) => {
      addGoal(goal);
      queryClient.invalidateQueries({ queryKey: analyticsQueryKeys.goals.all(organization?.id || '') });
      toast.success('Goal created');
    },
    onError: () => {
      toast.error('Failed to create goal');
    },
  });
}

export function useUpdateGoal() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const updateGoalState = useAnalyticsStore((s) => s.updateGoal);

  return useMutation({
    mutationFn: async ({ goalId, data }: { goalId: string; data: GoalRequest }) => {
      if (!organization?.id) throw new Error('No organization');
      return goalsApi.updateGoal(organization.id, goalId, data);
    },
    onSuccess: (goal) => {
      updateGoalState(goal);
      queryClient.invalidateQueries({ queryKey: analyticsQueryKeys.goals.all(organization?.id || '') });
      toast.success('Goal updated');
    },
    onError: () => {
      toast.error('Failed to update goal');
    },
  });
}

export function useDeleteGoal() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const removeGoal = useAnalyticsStore((s) => s.removeGoal);

  return useMutation({
    mutationFn: async (goalId: string) => {
      if (!organization?.id) throw new Error('No organization');
      return goalsApi.deleteGoal(organization.id, goalId);
    },
    onSuccess: (_, goalId) => {
      removeGoal(goalId);
      queryClient.invalidateQueries({ queryKey: analyticsQueryKeys.goals.all(organization?.id || '') });
      toast.success('Goal deleted');
    },
    onError: () => {
      toast.error('Failed to delete goal');
    },
  });
}

export function useUpdateGoalProgress() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const updateGoalState = useAnalyticsStore((s) => s.updateGoal);

  return useMutation({
    mutationFn: async ({ goalId, value, notes }: { goalId: string; value: number; notes?: string }) => {
      if (!organization?.id) throw new Error('No organization');
      return goalsApi.updateProgress(organization.id, goalId, value, notes);
    },
    onSuccess: (goal) => {
      updateGoalState(goal);
      queryClient.invalidateQueries({ queryKey: analyticsQueryKeys.goals.all(organization?.id || '') });
      toast.success('Progress updated');
    },
    onError: () => {
      toast.error('Failed to update progress');
    },
  });
}

export function usePauseGoal() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const updateGoalState = useAnalyticsStore((s) => s.updateGoal);

  return useMutation({
    mutationFn: async (goalId: string) => {
      if (!organization?.id) throw new Error('No organization');
      return goalsApi.pauseGoal(organization.id, goalId);
    },
    onSuccess: (goal) => {
      updateGoalState(goal);
      queryClient.invalidateQueries({ queryKey: analyticsQueryKeys.goals.all(organization?.id || '') });
      toast.success('Goal paused');
    },
    onError: () => {
      toast.error('Failed to pause goal');
    },
  });
}

export function useResumeGoal() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const updateGoalState = useAnalyticsStore((s) => s.updateGoal);

  return useMutation({
    mutationFn: async (goalId: string) => {
      if (!organization?.id) throw new Error('No organization');
      return goalsApi.resumeGoal(organization.id, goalId);
    },
    onSuccess: (goal) => {
      updateGoalState(goal);
      queryClient.invalidateQueries({ queryKey: analyticsQueryKeys.goals.all(organization?.id || '') });
      toast.success('Goal resumed');
    },
    onError: () => {
      toast.error('Failed to resume goal');
    },
  });
}

// ============================================
// Reports Hooks
// ============================================

export function useReports(params?: { page?: number; size?: number }) {
  const organization = useAuthStore((s) => s.organization);
  const setReports = useAnalyticsStore((s) => s.setReports);
  const setReportsTotalCount = useAnalyticsStore((s) => s.setReportsTotalCount);
  const setReportsLoading = useAnalyticsStore((s) => s.setReportsLoading);

  return useQuery({
    queryKey: analyticsQueryKeys.reports.list(organization?.id || '', params),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      setReportsLoading(true);
      try {
        const result = await reportsApi.getReports(organization.id, params);
        setReports(result.content);
        setReportsTotalCount(result.totalElements);
        return result;
      } finally {
        setReportsLoading(false);
      }
    },
    enabled: !!organization?.id,
  });
}

export function useReport(reportId: string) {
  const organization = useAuthStore((s) => s.organization);
  const setSelectedReport = useAnalyticsStore((s) => s.setSelectedReport);

  return useQuery({
    queryKey: analyticsQueryKeys.reports.detail(organization?.id || '', reportId),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      const report = await reportsApi.getReport(organization.id, reportId);
      setSelectedReport(report);
      return report;
    },
    enabled: !!organization?.id && !!reportId,
  });
}

export function useReportTemplates() {
  const organization = useAuthStore((s) => s.organization);
  const setReportTemplates = useAnalyticsStore((s) => s.setReportTemplates);

  return useQuery({
    queryKey: analyticsQueryKeys.reports.templates(organization?.id || ''),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      const templates = await reportsApi.getTemplates(organization.id);
      setReportTemplates(templates);
      return templates;
    },
    enabled: !!organization?.id,
    staleTime: 3600000, // 1 hour
  });
}

export function useCreateReport() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const addReport = useAnalyticsStore((s) => s.addReport);

  return useMutation({
    mutationFn: async (data: ReportRequest) => {
      if (!organization?.id) throw new Error('No organization');
      return reportsApi.createReport(organization.id, data);
    },
    onSuccess: (report) => {
      addReport(report);
      queryClient.invalidateQueries({ queryKey: analyticsQueryKeys.reports.all(organization?.id || '') });
      toast.success('Report created');
    },
    onError: () => {
      toast.error('Failed to create report');
    },
  });
}

export function useGenerateReport() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const addDelivery = useAnalyticsStore((s) => s.addDelivery);

  return useMutation({
    mutationFn: async (data: GenerateReportRequest) => {
      if (!organization?.id) throw new Error('No organization');
      return reportsApi.generateReport(organization.id, data);
    },
    onSuccess: (delivery) => {
      addDelivery(delivery);
      queryClient.invalidateQueries({ queryKey: analyticsQueryKeys.reports.deliveries(organization?.id || '') });
      toast.success('Report generated');
    },
    onError: () => {
      toast.error('Failed to generate report');
    },
  });
}

export function useReportDeliveries(params?: { page?: number; size?: number }) {
  const organization = useAuthStore((s) => s.organization);
  const setReportDeliveries = useAnalyticsStore((s) => s.setReportDeliveries);
  const setDeliveriesTotalCount = useAnalyticsStore((s) => s.setDeliveriesTotalCount);
  const setDeliveriesLoading = useAnalyticsStore((s) => s.setDeliveriesLoading);

  return useQuery({
    queryKey: analyticsQueryKeys.reports.deliveries(organization?.id || '', params),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      setDeliveriesLoading(true);
      try {
        const result = await reportsApi.getDeliveries(organization.id, params);
        setReportDeliveries(result.content);
        setDeliveriesTotalCount(result.totalElements);
        return result;
      } finally {
        setDeliveriesLoading(false);
      }
    },
    enabled: !!organization?.id,
  });
}

// ============================================
// Scheduled Reports Hooks
// ============================================

export function useScheduledReports(params?: { page?: number; size?: number }) {
  const organization = useAuthStore((s) => s.organization);
  const setScheduledReports = useAnalyticsStore((s) => s.setScheduledReports);
  const setScheduledReportsTotalCount = useAnalyticsStore((s) => s.setScheduledReportsTotalCount);
  const setScheduledReportsLoading = useAnalyticsStore((s) => s.setScheduledReportsLoading);

  return useQuery({
    queryKey: analyticsQueryKeys.scheduledReports.list(organization?.id || '', params),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      setScheduledReportsLoading(true);
      try {
        const result = await scheduledReportsApi.getScheduledReports(organization.id, params);
        setScheduledReports(result.content);
        setScheduledReportsTotalCount(result.totalElements);
        return result;
      } finally {
        setScheduledReportsLoading(false);
      }
    },
    enabled: !!organization?.id,
  });
}

export function useCreateScheduledReport() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const addScheduledReport = useAnalyticsStore((s) => s.addScheduledReport);

  return useMutation({
    mutationFn: async (data: ScheduledReportRequest) => {
      if (!organization?.id) throw new Error('No organization');
      return scheduledReportsApi.createScheduledReport(organization.id, data);
    },
    onSuccess: (schedule) => {
      addScheduledReport(schedule);
      queryClient.invalidateQueries({ queryKey: analyticsQueryKeys.scheduledReports.all(organization?.id || '') });
      toast.success('Scheduled report created');
    },
    onError: () => {
      toast.error('Failed to create scheduled report');
    },
  });
}

export function usePauseScheduledReport() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const updateScheduledReport = useAnalyticsStore((s) => s.updateScheduledReport);

  return useMutation({
    mutationFn: async (scheduleId: string) => {
      if (!organization?.id) throw new Error('No organization');
      return scheduledReportsApi.pauseScheduledReport(organization.id, scheduleId);
    },
    onSuccess: (schedule) => {
      updateScheduledReport(schedule);
      queryClient.invalidateQueries({ queryKey: analyticsQueryKeys.scheduledReports.all(organization?.id || '') });
      toast.success('Scheduled report paused');
    },
    onError: () => {
      toast.error('Failed to pause scheduled report');
    },
  });
}

export function useResumeScheduledReport() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const updateScheduledReport = useAnalyticsStore((s) => s.updateScheduledReport);

  return useMutation({
    mutationFn: async (scheduleId: string) => {
      if (!organization?.id) throw new Error('No organization');
      return scheduledReportsApi.resumeScheduledReport(organization.id, scheduleId);
    },
    onSuccess: (schedule) => {
      updateScheduledReport(schedule);
      queryClient.invalidateQueries({ queryKey: analyticsQueryKeys.scheduledReports.all(organization?.id || '') });
      toast.success('Scheduled report resumed');
    },
    onError: () => {
      toast.error('Failed to resume scheduled report');
    },
  });
}

// ============================================
// Transparency Log Hooks
// ============================================

export function useTransparencyLogs(params?: { page?: number; size?: number }) {
  const organization = useAuthStore((s) => s.organization);
  const setTransparencyLogs = useAnalyticsStore((s) => s.setTransparencyLogs);
  const setTransparencyLogsTotalCount = useAnalyticsStore((s) => s.setTransparencyLogsTotalCount);
  const setTransparencyLogsLoading = useAnalyticsStore((s) => s.setTransparencyLogsLoading);

  return useQuery({
    queryKey: analyticsQueryKeys.transparencyLog.list(organization?.id || '', params),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      setTransparencyLogsLoading(true);
      try {
        const result = await transparencyLogApi.getLogs(organization.id, params);
        setTransparencyLogs(result.content);
        setTransparencyLogsTotalCount(result.totalElements);
        return result;
      } finally {
        setTransparencyLogsLoading(false);
      }
    },
    enabled: !!organization?.id,
  });
}

export function useTransparencySummary(days: number = 30) {
  const organization = useAuthStore((s) => s.organization);
  const setTransparencySummary = useAnalyticsStore((s) => s.setTransparencySummary);

  return useQuery({
    queryKey: analyticsQueryKeys.transparencyLog.summary(organization?.id || '', days),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      const summary = await transparencyLogApi.getSummary(organization.id, days);
      setTransparencySummary(summary);
      return summary;
    },
    enabled: !!organization?.id,
    staleTime: 300000,
  });
}

export function useLogAction() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const addLogEntry = useAnalyticsStore((s) => s.addLogEntry);

  return useMutation({
    mutationFn: async (data: TransparencyLogRequest) => {
      if (!organization?.id) throw new Error('No organization');
      return transparencyLogApi.logAction(organization.id, data);
    },
    onSuccess: (entry) => {
      addLogEntry(entry);
      queryClient.invalidateQueries({ queryKey: analyticsQueryKeys.transparencyLog.all(organization?.id || '') });
    },
    onError: () => {
      toast.error('Failed to log action');
    },
  });
}

export function useUpdateOutcome() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const updateLogEntry = useAnalyticsStore((s) => s.updateLogEntry);

  return useMutation({
    mutationFn: async ({ logId, data }: { logId: string; data: UpdateOutcomeRequest }) => {
      if (!organization?.id) throw new Error('No organization');
      return transparencyLogApi.updateOutcome(organization.id, logId, data);
    },
    onSuccess: (entry) => {
      updateLogEntry(entry);
      queryClient.invalidateQueries({ queryKey: analyticsQueryKeys.transparencyLog.all(organization?.id || '') });
      toast.success('Outcome updated');
    },
    onError: () => {
      toast.error('Failed to update outcome');
    },
  });
}

// ============================================
// Revenue Attribution Hooks
// ============================================

export function useRevenueAttributions(params?: { page?: number; size?: number }) {
  const organization = useAuthStore((s) => s.organization);
  const setRevenueAttributions = useAnalyticsStore((s) => s.setRevenueAttributions);
  const setAttributionsTotalCount = useAnalyticsStore((s) => s.setAttributionsTotalCount);
  const setAttributionsLoading = useAnalyticsStore((s) => s.setAttributionsLoading);

  return useQuery({
    queryKey: analyticsQueryKeys.revenueAttribution.list(organization?.id || '', params),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      setAttributionsLoading(true);
      try {
        const result = await revenueAttributionApi.getAttributions(organization.id, params);
        setRevenueAttributions(result.content);
        setAttributionsTotalCount(result.totalElements);
        return result;
      } finally {
        setAttributionsLoading(false);
      }
    },
    enabled: !!organization?.id,
  });
}

export function useRevenueOverview(startDate: string, endDate: string) {
  const organization = useAuthStore((s) => s.organization);
  const setRevenueOverview = useAnalyticsStore((s) => s.setRevenueOverview);
  const setRevenueOverviewLoading = useAnalyticsStore((s) => s.setRevenueOverviewLoading);

  return useQuery({
    queryKey: analyticsQueryKeys.revenueAttribution.overview(organization?.id || '', startDate, endDate),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      setRevenueOverviewLoading(true);
      try {
        const overview = await revenueAttributionApi.getRevenueOverview(organization.id, startDate, endDate);
        setRevenueOverview(overview);
        return overview;
      } finally {
        setRevenueOverviewLoading(false);
      }
    },
    enabled: !!organization?.id && !!startDate && !!endDate,
    staleTime: 300000,
  });
}

export function useRecalculateAttribution() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const updateAttribution = useAnalyticsStore((s) => s.updateAttribution);

  return useMutation({
    mutationFn: async ({ attributionId, model }: { attributionId: string; model: AttributionModel }) => {
      if (!organization?.id) throw new Error('No organization');
      return revenueAttributionApi.recalculateAttribution(organization.id, attributionId, model);
    },
    onSuccess: (attribution) => {
      updateAttribution(attribution);
      queryClient.invalidateQueries({ queryKey: analyticsQueryKeys.revenueAttribution.all(organization?.id || '') });
      toast.success('Attribution recalculated');
    },
    onError: () => {
      toast.error('Failed to recalculate attribution');
    },
  });
}
