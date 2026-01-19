/**
 * Competitor Intelligence React Query Hooks - MOD-08
 */
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { toast } from 'sonner';
import { useAuthStore } from '@/stores/authStore';
import {
  competitorApi,
  competitorAnalysisApi,
  contentGapApi,
  recommendationApi,
  overtakePlanApi,
  competitorAlertApi,
  marketPositionApi,
} from '@/lib/api/competitor';
import type {
  CompetitorRequest,
  ContentGapActionRequest,
  ContentGapStatus,
  RecommendationActionRequest,
  RecommendationType,
  RecommendationStatus,
  ImpactLevel,
  OvertakePlanProgressRequest,
  AlertConfigRequest,
  CompetitorStatus,
  CompetitorContentType,
} from '@/types/competitor';

// ============================================
// Query Keys
// ============================================

export const competitorQueryKeys = {
  // Competitors
  competitors: {
    all: (orgId: string) => ['competitors', orgId] as const,
    list: (orgId: string, filters?: Record<string, unknown>) =>
      ['competitors', orgId, 'list', filters] as const,
    detail: (orgId: string, competitorId: string) =>
      ['competitors', orgId, competitorId] as const,
    limits: (orgId: string) => ['competitors', orgId, 'limits'] as const,
    dashboard: (orgId: string) => ['competitors', orgId, 'dashboard'] as const,
  },
  // Analysis
  analysis: {
    metrics: (orgId: string, competitorId: string, filters?: Record<string, unknown>) =>
      ['competitor-metrics', orgId, competitorId, filters] as const,
    content: (orgId: string, competitorId: string, filters?: Record<string, unknown>) =>
      ['competitor-content', orgId, competitorId, filters] as const,
    keywords: (orgId: string, competitorId: string, filters?: Record<string, unknown>) =>
      ['competitor-keywords', orgId, competitorId, filters] as const,
    backlinks: (orgId: string, competitorId: string, filters?: Record<string, unknown>) =>
      ['competitor-backlinks', orgId, competitorId, filters] as const,
  },
  // Content Gaps
  contentGaps: {
    all: (orgId: string) => ['content-gaps', orgId] as const,
    list: (orgId: string, filters?: Record<string, unknown>) =>
      ['content-gaps', orgId, 'list', filters] as const,
    top: (orgId: string) => ['content-gaps', orgId, 'top'] as const,
  },
  // Recommendations
  recommendations: {
    all: (orgId: string) => ['recommendations', orgId] as const,
    list: (orgId: string, filters?: Record<string, unknown>) =>
      ['recommendations', orgId, 'list', filters] as const,
    highImpact: (orgId: string) => ['recommendations', orgId, 'high-impact'] as const,
  },
  // Overtake Plans
  overtakePlans: {
    all: (orgId: string) => ['overtake-plans', orgId] as const,
    forCompetitor: (orgId: string, competitorId: string) =>
      ['overtake-plans', orgId, competitorId] as const,
    detail: (orgId: string, planId: string) => ['overtake-plans', orgId, 'detail', planId] as const,
    active: (orgId: string) => ['overtake-plans', orgId, 'active'] as const,
  },
  // Alerts
  alerts: {
    all: (orgId: string) => ['competitor-alerts', orgId] as const,
    configs: (orgId: string) => ['competitor-alerts', orgId, 'configs'] as const,
    history: (orgId: string, page?: number) => ['competitor-alerts', orgId, 'history', page] as const,
    recent: (orgId: string) => ['competitor-alerts', orgId, 'recent'] as const,
    unread: (orgId: string) => ['competitor-alerts', orgId, 'unread'] as const,
    unreadCount: (orgId: string) => ['competitor-alerts', orgId, 'unread-count'] as const,
  },
  // Market Position
  marketPosition: {
    all: (orgId: string) => ['market-position', orgId] as const,
    current: (orgId: string) => ['market-position', orgId, 'current'] as const,
    history: (orgId: string, dateRange?: { start: string; end: string }) =>
      ['market-position', orgId, 'history', dateRange] as const,
    comparison: (orgId: string, competitorId: string) =>
      ['market-position', orgId, 'comparison', competitorId] as const,
  },
};

// ============================================
// Competitor CRUD Hooks
// ============================================

export function useCompetitors(params?: {
  status?: CompetitorStatus;
  search?: string;
  page?: number;
  size?: number;
}) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: competitorQueryKeys.competitors.list(orgId, params),
    queryFn: () => competitorApi.list(orgId, params),
    enabled: !!orgId,
    // Auto-refresh every 10 seconds - we need this for crawl status updates
    // A more targeted approach would check if any competitor has isInProgress,
    // but that creates a circular dependency. 10s is reasonable for the list view.
    refetchInterval: (data) => {
      const hasInProgressCrawl = data?.content?.some(
        (c) => c.crawlStatus?.isInProgress
      );
      return hasInProgressCrawl ? 10000 : false;
    },
  });
}

export function useCompetitor(competitorId: string) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: competitorQueryKeys.competitors.detail(orgId, competitorId),
    queryFn: () => competitorApi.get(orgId, competitorId),
    enabled: !!orgId && !!competitorId,
  });
}

export function useCompetitorLimits() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: competitorQueryKeys.competitors.limits(orgId),
    queryFn: () => competitorApi.getLimits(orgId),
    enabled: !!orgId,
  });
}

export function useCompetitorDashboard() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: competitorQueryKeys.competitors.dashboard(orgId),
    queryFn: () => competitorApi.getDashboard(orgId),
    enabled: !!orgId,
    refetchInterval: 60000, // Refresh every minute
  });
}

export function useCreateCompetitor() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (data: CompetitorRequest) => competitorApi.create(orgId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: competitorQueryKeys.competitors.all(orgId) });
      toast.success('Competitor added successfully');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to add competitor');
    },
  });
}

export function useUpdateCompetitor() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ competitorId, data }: { competitorId: string; data: CompetitorRequest }) =>
      competitorApi.update(orgId, competitorId, data),
    onSuccess: (_, { competitorId }) => {
      queryClient.invalidateQueries({ queryKey: competitorQueryKeys.competitors.all(orgId) });
      queryClient.invalidateQueries({
        queryKey: competitorQueryKeys.competitors.detail(orgId, competitorId),
      });
      toast.success('Competitor updated successfully');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to update competitor');
    },
  });
}

export function useArchiveCompetitor() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (competitorId: string) => competitorApi.archive(orgId, competitorId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: competitorQueryKeys.competitors.all(orgId) });
      toast.success('Competitor archived');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to archive competitor');
    },
  });
}

export function useRestoreCompetitor() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (competitorId: string) => competitorApi.restore(orgId, competitorId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: competitorQueryKeys.competitors.all(orgId) });
      toast.success('Competitor restored');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to restore competitor');
    },
  });
}

export function useDeleteCompetitor() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (competitorId: string) => competitorApi.delete(orgId, competitorId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: competitorQueryKeys.competitors.all(orgId) });
      toast.success('Competitor deleted');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to delete competitor');
    },
  });
}

export function useTriggerCompetitorAnalysis() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (competitorId: string) => competitorAnalysisApi.analyzeCompetitor(orgId, competitorId),
    onSuccess: (_, competitorId) => {
      queryClient.invalidateQueries({
        queryKey: competitorQueryKeys.competitors.detail(orgId, competitorId),
      });
      toast.success('Analysis started');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to trigger analysis');
    },
  });
}

// ============================================
// Competitor Analysis Hooks
// ============================================

export function useAnalyzeCompetitor() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (competitorId: string) => competitorAnalysisApi.analyzeCompetitor(orgId, competitorId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: competitorQueryKeys.competitors.all(orgId) });
      toast.success('Analysis started');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to start analysis');
    },
  });
}

export function useAnalyzeAllCompetitors() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: () => competitorAnalysisApi.analyzeAll(orgId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: competitorQueryKeys.competitors.all(orgId) });
      toast.success('Analysis started for all competitors');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to start analysis');
    },
  });
}

export function useCompetitorMetrics(
  competitorId: string,
  params?: { startDate?: string; endDate?: string; page?: number; size?: number }
) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: competitorQueryKeys.analysis.metrics(orgId, competitorId, params),
    queryFn: () => competitorAnalysisApi.getMetrics(orgId, competitorId, params),
    enabled: !!orgId && !!competitorId,
  });
}

export function useCompetitorContent(
  competitorId: string,
  params?: { contentType?: CompetitorContentType; page?: number; size?: number }
) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: competitorQueryKeys.analysis.content(orgId, competitorId, params),
    queryFn: () => competitorAnalysisApi.getContent(orgId, competitorId, params),
    enabled: !!orgId && !!competitorId,
  });
}

export function useCompetitorKeywords(
  competitorId: string,
  params?: { search?: string; page?: number; size?: number }
) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: competitorQueryKeys.analysis.keywords(orgId, competitorId, params),
    queryFn: () => competitorAnalysisApi.getKeywords(orgId, competitorId, params),
    enabled: !!orgId && !!competitorId,
  });
}

export function useCompetitorBacklinks(
  competitorId: string,
  params?: { dofollow?: boolean; page?: number; size?: number }
) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: competitorQueryKeys.analysis.backlinks(orgId, competitorId, params),
    queryFn: () => competitorAnalysisApi.getBacklinks(orgId, competitorId, params),
    enabled: !!orgId && !!competitorId,
  });
}

// ============================================
// Content Gap Hooks
// ============================================

export function useContentGaps(params?: {
  status?: ContentGapStatus;
  minOpportunityScore?: number;
  page?: number;
  size?: number;
}) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: competitorQueryKeys.contentGaps.list(orgId, params),
    queryFn: () => contentGapApi.list(orgId, params),
    enabled: !!orgId,
  });
}

export function useTopContentOpportunities(limit = 10) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: competitorQueryKeys.contentGaps.top(orgId),
    queryFn: () => contentGapApi.getTopOpportunities(orgId, limit),
    enabled: !!orgId,
  });
}

export function useContentGapAction() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ gapId, data }: { gapId: string; data: ContentGapActionRequest }) =>
      contentGapApi.takeAction(orgId, gapId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: competitorQueryKeys.contentGaps.all(orgId) });
      toast.success('Content gap updated');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to update content gap');
    },
  });
}

export function useRefreshContentGaps() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: () => contentGapApi.refresh(orgId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: competitorQueryKeys.contentGaps.all(orgId) });
      toast.success('Content gap analysis started');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to refresh content gaps');
    },
  });
}

// ============================================
// Recommendation Hooks
// ============================================

export function useRecommendations(params?: {
  type?: RecommendationType;
  status?: RecommendationStatus;
  impact?: ImpactLevel;
  page?: number;
  size?: number;
}) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: competitorQueryKeys.recommendations.list(orgId, params),
    queryFn: () => recommendationApi.list(orgId, params),
    enabled: !!orgId,
  });
}

export function useHighImpactRecommendations(limit = 5) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: competitorQueryKeys.recommendations.highImpact(orgId),
    queryFn: () => recommendationApi.getHighImpact(orgId, limit),
    enabled: !!orgId,
  });
}

export function useRecommendationAction() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ recommendationId, data }: { recommendationId: string; data: RecommendationActionRequest }) =>
      recommendationApi.takeAction(orgId, recommendationId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: competitorQueryKeys.recommendations.all(orgId) });
      toast.success('Recommendation updated');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to update recommendation');
    },
  });
}

export function useRefreshRecommendations() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: () => recommendationApi.refresh(orgId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: competitorQueryKeys.recommendations.all(orgId) });
      toast.success('Recommendations refresh started');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to refresh recommendations');
    },
  });
}

// ============================================
// Overtake Plan Hooks
// ============================================

export function useOvertakePlan(competitorId: string) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: competitorQueryKeys.overtakePlans.forCompetitor(orgId, competitorId),
    queryFn: () => overtakePlanApi.getForCompetitor(orgId, competitorId),
    enabled: !!orgId && !!competitorId,
    retry: false,
  });
}

export function useOvertakePlanById(planId: string) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: competitorQueryKeys.overtakePlans.detail(orgId, planId),
    queryFn: () => overtakePlanApi.get(orgId, planId),
    enabled: !!orgId && !!planId,
  });
}

export function useActiveOvertakePlans() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: competitorQueryKeys.overtakePlans.active(orgId),
    queryFn: () => overtakePlanApi.getActive(orgId),
    enabled: !!orgId,
  });
}

export function useGenerateOvertakePlan() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (competitorId: string) => overtakePlanApi.generate(orgId, competitorId),
    onSuccess: (_, competitorId) => {
      queryClient.invalidateQueries({
        queryKey: competitorQueryKeys.overtakePlans.forCompetitor(orgId, competitorId),
      });
      toast.success('Overtake plan generated');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to generate overtake plan');
    },
  });
}

export function useActivateOvertakePlan() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (planId: string) => overtakePlanApi.activate(orgId, planId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: competitorQueryKeys.overtakePlans.all(orgId) });
      toast.success('Overtake plan activated');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to activate plan');
    },
  });
}

export function usePauseOvertakePlan() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (planId: string) => overtakePlanApi.pause(orgId, planId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: competitorQueryKeys.overtakePlans.all(orgId) });
      toast.success('Overtake plan paused');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to pause plan');
    },
  });
}

export function useUpdateOvertakePlanProgress() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ planId, data }: { planId: string; data: OvertakePlanProgressRequest }) =>
      overtakePlanApi.updateProgress(orgId, planId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: competitorQueryKeys.overtakePlans.all(orgId) });
      toast.success('Progress updated');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to update progress');
    },
  });
}

// ============================================
// Alert Hooks
// ============================================

export function useAlertConfigs() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: competitorQueryKeys.alerts.configs(orgId),
    queryFn: () => competitorAlertApi.getConfigs(orgId),
    enabled: !!orgId,
  });
}

export function useAlertHistory(params?: {
  alertType?: string;
  page?: number;
  size?: number;
}) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: competitorQueryKeys.alerts.history(orgId, params?.page),
    queryFn: () => competitorAlertApi.getHistory(orgId, params),
    enabled: !!orgId,
  });
}

export function useRecentAlerts(limit = 10) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: competitorQueryKeys.alerts.recent(orgId),
    queryFn: () => competitorAlertApi.getRecent(orgId, limit),
    enabled: !!orgId,
    refetchInterval: 30000, // Refresh every 30 seconds
  });
}

export function useUnreadAlerts() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: competitorQueryKeys.alerts.unread(orgId),
    queryFn: () => competitorAlertApi.getUnread(orgId),
    enabled: !!orgId,
    refetchInterval: 30000,
  });
}

export function useUnreadAlertCount() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: competitorQueryKeys.alerts.unreadCount(orgId),
    queryFn: () => competitorAlertApi.countUnread(orgId),
    enabled: !!orgId,
    refetchInterval: 30000,
  });
}

export function useCreateAlertConfig() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (data: AlertConfigRequest) => competitorAlertApi.createConfig(orgId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: competitorQueryKeys.alerts.configs(orgId) });
      toast.success('Alert configured');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to create alert');
    },
  });
}

export function useUpdateAlertConfig() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ alertId, data }: { alertId: string; data: AlertConfigRequest }) =>
      competitorAlertApi.updateConfig(orgId, alertId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: competitorQueryKeys.alerts.configs(orgId) });
      toast.success('Alert updated');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to update alert');
    },
  });
}

export function useDeleteAlertConfig() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (alertId: string) => competitorAlertApi.deleteConfig(orgId, alertId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: competitorQueryKeys.alerts.configs(orgId) });
      toast.success('Alert deleted');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to delete alert');
    },
  });
}

export function useMarkAlertAsRead() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (historyId: string) => competitorAlertApi.markAsRead(orgId, historyId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: competitorQueryKeys.alerts.all(orgId) });
    },
  });
}

// Alias for component compatibility
export const useMarkAlertRead = useMarkAlertAsRead;

export function useMarkAllAlertsAsRead() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: () => competitorAlertApi.markAllAsRead(orgId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: competitorQueryKeys.alerts.all(orgId) });
      toast.success('All alerts marked as read');
    },
  });
}

// Alias for component compatibility
export const useMarkAllAlertsRead = useMarkAllAlertsAsRead;

// ============================================
// Market Position Hooks
// ============================================

export function useMarketPosition() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: competitorQueryKeys.marketPosition.current(orgId),
    queryFn: () => marketPositionApi.getCurrent(orgId),
    enabled: !!orgId,
    retry: false,
  });
}

export function useMarketPositionHistory(startDate: string, endDate: string) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: competitorQueryKeys.marketPosition.history(orgId, { start: startDate, end: endDate }),
    queryFn: () => marketPositionApi.getHistory(orgId, startDate, endDate),
    enabled: !!orgId && !!startDate && !!endDate,
  });
}

export function useCompetitorComparison(competitorId: string) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: competitorQueryKeys.marketPosition.comparison(orgId, competitorId),
    queryFn: () => marketPositionApi.getComparison(orgId, competitorId),
    enabled: !!orgId && !!competitorId,
  });
}

export function useRefreshMarketPosition() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: () => marketPositionApi.refresh(orgId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: competitorQueryKeys.marketPosition.all(orgId) });
      toast.success('Market position refresh started');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to refresh market position');
    },
  });
}

export function useCompareMultipleCompetitors() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useMutation({
    mutationFn: (competitorIds: string[]) => marketPositionApi.compareMultiple(orgId, competitorIds),
  });
}
