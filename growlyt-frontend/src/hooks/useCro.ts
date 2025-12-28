/**
 * CRO Engine React Query Hooks - MOD-09
 * Hooks for A/B testing, heatmaps, sessions, personalization, and form analytics
 */
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { toast } from 'sonner';
import { useAuthStore } from '@/stores/authStore';
import {
  experimentApi,
  experimentEventApi,
  heatmapApi,
  sessionRecordingApi,
  personalizationApi,
  formAnalyticsApi,
  recommendationsApi,
  croDashboardApi,
} from '@/lib/api/cro';
import type {
  CreateExperimentRequest,
  UpdateExperimentRequest,
  ExperimentStatus,
  TrackExperimentEventRequest,
  HeatmapType,
  DeviceType,
  TrackHeatmapEventRequest,
  SessionRecordingFilters,
  CreatePersonalizationRuleRequest,
  SegmentType,
  EvaluateRulesRequest,
  TrackFormEventRequest,
  RecommendationStatus,
} from '@/types/cro';

// ============================================
// Query Keys
// ============================================

export const croQueryKeys = {
  // Experiments
  experiments: {
    all: (orgId: string) => ['experiments', orgId] as const,
    list: (orgId: string, filters?: Record<string, unknown>) =>
      ['experiments', orgId, 'list', filters] as const,
    detail: (orgId: string, experimentId: string) =>
      ['experiments', orgId, experimentId] as const,
    results: (orgId: string, experimentId: string) =>
      ['experiments', orgId, experimentId, 'results'] as const,
    running: (orgId: string, websiteId: string) =>
      ['experiments', orgId, 'running', websiteId] as const,
  },
  // Heatmaps
  heatmaps: {
    all: (orgId: string) => ['heatmaps', orgId] as const,
    data: (orgId: string, websiteId: string, filters?: Record<string, unknown>) =>
      ['heatmaps', orgId, websiteId, filters] as const,
    pages: (orgId: string, websiteId: string) =>
      ['heatmaps', orgId, websiteId, 'pages'] as const,
  },
  // Sessions
  sessions: {
    all: (orgId: string) => ['sessions', orgId] as const,
    list: (orgId: string, websiteId: string, filters?: Record<string, unknown>) =>
      ['sessions', orgId, websiteId, 'list', filters] as const,
    detail: (orgId: string, sessionId: string) =>
      ['sessions', orgId, sessionId] as const,
    events: (orgId: string, sessionId: string) =>
      ['sessions', orgId, sessionId, 'events'] as const,
    starred: (orgId: string, websiteId: string) =>
      ['sessions', orgId, websiteId, 'starred'] as const,
    frustrated: (orgId: string, websiteId: string) =>
      ['sessions', orgId, websiteId, 'frustrated'] as const,
  },
  // Personalization
  personalization: {
    all: (orgId: string) => ['personalization', orgId] as const,
    rules: (orgId: string, filters?: Record<string, unknown>) =>
      ['personalization', orgId, 'rules', filters] as const,
    rule: (orgId: string, ruleId: string) =>
      ['personalization', orgId, 'rules', ruleId] as const,
    segments: (orgId: string, filters?: Record<string, unknown>) =>
      ['personalization', orgId, 'segments', filters] as const,
  },
  // Forms
  forms: {
    all: (orgId: string) => ['forms', orgId] as const,
    list: (orgId: string, websiteId: string, filters?: Record<string, unknown>) =>
      ['forms', orgId, websiteId, 'list', filters] as const,
    detail: (orgId: string, websiteId: string, formId: string) =>
      ['forms', orgId, websiteId, formId] as const,
    summary: (orgId: string, websiteId: string, filters?: Record<string, unknown>) =>
      ['forms', orgId, websiteId, 'summary', filters] as const,
    available: (orgId: string, websiteId: string) =>
      ['forms', orgId, websiteId, 'available'] as const,
  },
  // Recommendations
  recommendations: {
    all: (orgId: string) => ['cro-recommendations', orgId] as const,
    list: (orgId: string, websiteId: string, filters?: Record<string, unknown>) =>
      ['cro-recommendations', orgId, websiteId, 'list', filters] as const,
    detail: (orgId: string, recommendationId: string) =>
      ['cro-recommendations', orgId, recommendationId] as const,
    stats: (orgId: string, websiteId: string) =>
      ['cro-recommendations', orgId, websiteId, 'stats'] as const,
    top: (orgId: string, websiteId: string) =>
      ['cro-recommendations', orgId, websiteId, 'top'] as const,
  },
  // Dashboard
  dashboard: {
    data: (orgId: string, websiteId: string) =>
      ['cro-dashboard', orgId, websiteId] as const,
  },
};

// ============================================
// Experiment Hooks
// ============================================

export function useExperiments(params?: {
  websiteId?: string;
  status?: ExperimentStatus;
  page?: number;
  size?: number;
}) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: croQueryKeys.experiments.list(orgId, params),
    queryFn: () => experimentApi.list(orgId, params),
    enabled: !!orgId,
  });
}

export function useExperiment(experimentId: string) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: croQueryKeys.experiments.detail(orgId, experimentId),
    queryFn: () => experimentApi.get(orgId, experimentId),
    enabled: !!orgId && !!experimentId,
  });
}

export function useExperimentResults(experimentId: string) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: croQueryKeys.experiments.results(orgId, experimentId),
    queryFn: () => experimentApi.getResults(orgId, experimentId),
    enabled: !!orgId && !!experimentId,
  });
}

export function useRunningExperiments(websiteId: string) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: croQueryKeys.experiments.running(orgId, websiteId),
    queryFn: () => experimentApi.getRunning(orgId, websiteId),
    enabled: !!orgId && !!websiteId,
  });
}

export function useCreateExperiment() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (data: CreateExperimentRequest) => experimentApi.create(orgId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: croQueryKeys.experiments.all(orgId) });
      toast.success('Experiment created successfully');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to create experiment');
    },
  });
}

export function useUpdateExperiment() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ experimentId, data }: { experimentId: string; data: UpdateExperimentRequest }) =>
      experimentApi.update(orgId, experimentId, data),
    onSuccess: (_, { experimentId }) => {
      queryClient.invalidateQueries({ queryKey: croQueryKeys.experiments.all(orgId) });
      queryClient.invalidateQueries({
        queryKey: croQueryKeys.experiments.detail(orgId, experimentId),
      });
      toast.success('Experiment updated successfully');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to update experiment');
    },
  });
}

export function useDeleteExperiment() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (experimentId: string) => experimentApi.delete(orgId, experimentId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: croQueryKeys.experiments.all(orgId) });
      toast.success('Experiment deleted');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to delete experiment');
    },
  });
}

export function useStartExperiment() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (experimentId: string) => experimentApi.start(orgId, experimentId),
    onSuccess: (_, experimentId) => {
      queryClient.invalidateQueries({ queryKey: croQueryKeys.experiments.all(orgId) });
      queryClient.invalidateQueries({
        queryKey: croQueryKeys.experiments.detail(orgId, experimentId),
      });
      toast.success('Experiment started');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to start experiment');
    },
  });
}

export function useStopExperiment() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (experimentId: string) => experimentApi.stop(orgId, experimentId),
    onSuccess: (_, experimentId) => {
      queryClient.invalidateQueries({ queryKey: croQueryKeys.experiments.all(orgId) });
      queryClient.invalidateQueries({
        queryKey: croQueryKeys.experiments.detail(orgId, experimentId),
      });
      toast.success('Experiment stopped');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to stop experiment');
    },
  });
}

export function usePauseExperiment() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (experimentId: string) => experimentApi.pause(orgId, experimentId),
    onSuccess: (_, experimentId) => {
      queryClient.invalidateQueries({ queryKey: croQueryKeys.experiments.all(orgId) });
      queryClient.invalidateQueries({
        queryKey: croQueryKeys.experiments.detail(orgId, experimentId),
      });
      toast.success('Experiment paused');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to pause experiment');
    },
  });
}

export function useResumeExperiment() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (experimentId: string) => experimentApi.resume(orgId, experimentId),
    onSuccess: (_, experimentId) => {
      queryClient.invalidateQueries({ queryKey: croQueryKeys.experiments.all(orgId) });
      queryClient.invalidateQueries({
        queryKey: croQueryKeys.experiments.detail(orgId, experimentId),
      });
      toast.success('Experiment resumed');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to resume experiment');
    },
  });
}

export function useDeclareWinner() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ experimentId, variantId }: { experimentId: string; variantId: string }) =>
      experimentApi.declareWinner(orgId, experimentId, variantId),
    onSuccess: (_, { experimentId }) => {
      queryClient.invalidateQueries({ queryKey: croQueryKeys.experiments.all(orgId) });
      queryClient.invalidateQueries({
        queryKey: croQueryKeys.experiments.detail(orgId, experimentId),
      });
      toast.success('Winner declared successfully');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to declare winner');
    },
  });
}

// ============================================
// Experiment Event Hooks
// ============================================

export function useTrackExperimentEvent() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useMutation({
    mutationFn: (data: TrackExperimentEventRequest) => experimentEventApi.track(orgId, data),
  });
}

export function useTrackExperimentEventsBatch() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useMutation({
    mutationFn: (events: TrackExperimentEventRequest[]) =>
      experimentEventApi.trackBatch(orgId, events),
  });
}

export function useGetVariantAssignment(experimentId: string, visitorId: string) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: ['variant-assignment', orgId, experimentId, visitorId],
    queryFn: () => experimentEventApi.getAssignment(orgId, { experimentId, visitorId }),
    enabled: !!orgId && !!experimentId && !!visitorId,
    staleTime: Infinity,
  });
}

// ============================================
// Heatmap Hooks
// ============================================

export function useHeatmapData(
  websiteId: string,
  params: {
    pageUrl: string;
    heatmapType: HeatmapType;
    deviceType?: DeviceType;
    startDate: string;
    endDate: string;
  }
) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: croQueryKeys.heatmaps.data(orgId, websiteId, params),
    queryFn: () => heatmapApi.get(orgId, websiteId, params),
    enabled: !!orgId && !!websiteId && !!params.pageUrl,
  });
}

export function useHeatmapPages(websiteId: string) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: croQueryKeys.heatmaps.pages(orgId, websiteId),
    queryFn: () => heatmapApi.getPages(orgId, websiteId),
    enabled: !!orgId && !!websiteId,
  });
}

export function useTrackHeatmapEvent() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useMutation({
    mutationFn: (data: TrackHeatmapEventRequest) => heatmapApi.track(orgId, data),
  });
}

export function useTrackHeatmapEventsBatch() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useMutation({
    mutationFn: (events: TrackHeatmapEventRequest[]) => heatmapApi.trackBatch(orgId, events),
  });
}

// ============================================
// Session Recording Hooks
// ============================================

export function useSessionRecordings(
  websiteId: string,
  params?: SessionRecordingFilters & { page?: number; size?: number }
) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: croQueryKeys.sessions.list(orgId, websiteId, params),
    queryFn: () => sessionRecordingApi.list(orgId, websiteId, params),
    enabled: !!orgId && !!websiteId,
  });
}

export function useSessionRecording(sessionId: string) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: croQueryKeys.sessions.detail(orgId, sessionId),
    queryFn: () => sessionRecordingApi.get(orgId, sessionId),
    enabled: !!orgId && !!sessionId,
  });
}

export function useSessionEvents(sessionId: string) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: croQueryKeys.sessions.events(orgId, sessionId),
    queryFn: () => sessionRecordingApi.getEvents(orgId, sessionId),
    enabled: !!orgId && !!sessionId,
  });
}

export function useStarredSessions(websiteId: string) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: croQueryKeys.sessions.starred(orgId, websiteId),
    queryFn: () => sessionRecordingApi.getStarred(orgId, websiteId),
    enabled: !!orgId && !!websiteId,
  });
}

export function useFrustratedSessions(
  websiteId: string,
  params?: { minFrustration?: number; limit?: number }
) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: croQueryKeys.sessions.frustrated(orgId, websiteId),
    queryFn: () => sessionRecordingApi.getFrustrated(orgId, websiteId, params),
    enabled: !!orgId && !!websiteId,
  });
}

export function useToggleSessionStar() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (sessionId: string) => sessionRecordingApi.toggleStar(orgId, sessionId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: croQueryKeys.sessions.all(orgId) });
    },
  });
}

export function useUpdateSessionTags() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ sessionId, tags }: { sessionId: string; tags: string[] }) =>
      sessionRecordingApi.updateTags(orgId, sessionId, tags),
    onSuccess: (_, { sessionId }) => {
      queryClient.invalidateQueries({
        queryKey: croQueryKeys.sessions.detail(orgId, sessionId),
      });
    },
  });
}

// ============================================
// Personalization Hooks
// ============================================

export function usePersonalizationRules(params?: { page?: number; size?: number }) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: croQueryKeys.personalization.rules(orgId, params),
    queryFn: () => personalizationApi.listRules(orgId, params),
    enabled: !!orgId,
  });
}

export function usePersonalizationRule(ruleId: string) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: croQueryKeys.personalization.rule(orgId, ruleId),
    queryFn: () => personalizationApi.getRule(orgId, ruleId),
    enabled: !!orgId && !!ruleId,
  });
}

export function useCreatePersonalizationRule() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (data: CreatePersonalizationRuleRequest) =>
      personalizationApi.createRule(orgId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: croQueryKeys.personalization.all(orgId) });
      toast.success('Personalization rule created');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to create rule');
    },
  });
}

export function useUpdatePersonalizationRule() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ ruleId, data }: { ruleId: string; data: CreatePersonalizationRuleRequest }) =>
      personalizationApi.updateRule(orgId, ruleId, data),
    onSuccess: (_, { ruleId }) => {
      queryClient.invalidateQueries({ queryKey: croQueryKeys.personalization.all(orgId) });
      queryClient.invalidateQueries({
        queryKey: croQueryKeys.personalization.rule(orgId, ruleId),
      });
      toast.success('Rule updated');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to update rule');
    },
  });
}

export function useDeletePersonalizationRule() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (ruleId: string) => personalizationApi.deleteRule(orgId, ruleId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: croQueryKeys.personalization.all(orgId) });
      toast.success('Rule deleted');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to delete rule');
    },
  });
}

export function useTogglePersonalizationRule() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (ruleId: string) => personalizationApi.toggleRule(orgId, ruleId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: croQueryKeys.personalization.all(orgId) });
    },
  });
}

export function useReorderPersonalizationRules() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (ruleIds: string[]) => personalizationApi.reorderRules(orgId, ruleIds),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: croQueryKeys.personalization.all(orgId) });
      toast.success('Rules reordered');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to reorder rules');
    },
  });
}

export function useEvaluatePersonalizationRules() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useMutation({
    mutationFn: (data: EvaluateRulesRequest) => personalizationApi.evaluate(orgId, data),
  });
}

export function usePersonalizationSegments(params?: { page?: number; size?: number }) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: croQueryKeys.personalization.segments(orgId, params),
    queryFn: () => personalizationApi.listSegments(orgId, params),
    enabled: !!orgId,
  });
}

export function useCreatePersonalizationSegment() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (data: { name: string; description?: string; type: SegmentType; conditions: unknown[] }) =>
      personalizationApi.createSegment(orgId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: croQueryKeys.personalization.all(orgId) });
      toast.success('Segment created');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to create segment');
    },
  });
}

export function useDeletePersonalizationSegment() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (segmentId: string) => personalizationApi.deleteSegment(orgId, segmentId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: croQueryKeys.personalization.all(orgId) });
      toast.success('Segment deleted');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to delete segment');
    },
  });
}

// ============================================
// Form Analytics Hooks
// ============================================

export function useFormAnalytics(
  websiteId: string,
  params?: { startDate?: string; endDate?: string }
) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: croQueryKeys.forms.list(orgId, websiteId, params),
    queryFn: () => formAnalyticsApi.list(orgId, websiteId, params),
    enabled: !!orgId && !!websiteId,
  });
}

export function useFormAnalyticsDetail(
  websiteId: string,
  formId: string,
  params?: { startDate?: string; endDate?: string }
) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: croQueryKeys.forms.detail(orgId, websiteId, formId),
    queryFn: () => formAnalyticsApi.get(orgId, websiteId, formId, params),
    enabled: !!orgId && !!websiteId && !!formId,
  });
}

export function useFormPerformanceSummary(
  websiteId: string,
  params?: { startDate?: string; endDate?: string }
) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: croQueryKeys.forms.summary(orgId, websiteId, params),
    queryFn: () => formAnalyticsApi.getSummary(orgId, websiteId, params),
    enabled: !!orgId && !!websiteId,
  });
}

export function useAvailableForms(websiteId: string) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: croQueryKeys.forms.available(orgId, websiteId),
    queryFn: () => formAnalyticsApi.getAvailable(orgId, websiteId),
    enabled: !!orgId && !!websiteId,
  });
}

export function useTrackFormEvent() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useMutation({
    mutationFn: (data: TrackFormEventRequest) => formAnalyticsApi.track(orgId, data),
  });
}

export function useTrackFormEventsBatch() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useMutation({
    mutationFn: (events: TrackFormEventRequest[]) => formAnalyticsApi.trackBatch(orgId, events),
  });
}

// ============================================
// Recommendations Hooks
// ============================================

export function useCroRecommendations(
  websiteId: string,
  params?: { status?: RecommendationStatus; page?: number; size?: number }
) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: croQueryKeys.recommendations.list(orgId, websiteId, params),
    queryFn: () => recommendationsApi.list(orgId, websiteId, params),
    enabled: !!orgId && !!websiteId,
  });
}

export function useCroRecommendation(recommendationId: string) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: croQueryKeys.recommendations.detail(orgId, recommendationId),
    queryFn: () => recommendationsApi.get(orgId, recommendationId),
    enabled: !!orgId && !!recommendationId,
  });
}

export function useTopCroRecommendations(websiteId: string, limit = 5) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: croQueryKeys.recommendations.top(orgId, websiteId),
    queryFn: () => recommendationsApi.getTop(orgId, websiteId, limit),
    enabled: !!orgId && !!websiteId,
  });
}

export function useCroRecommendationStats(websiteId: string) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: croQueryKeys.recommendations.stats(orgId, websiteId),
    queryFn: () => recommendationsApi.getStats(orgId, websiteId),
    enabled: !!orgId && !!websiteId,
  });
}

export function useStartTestingRecommendation() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ recommendationId, experimentId }: { recommendationId: string; experimentId: string }) =>
      recommendationsApi.startTesting(orgId, recommendationId, experimentId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: croQueryKeys.recommendations.all(orgId) });
      toast.success('Testing started');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to start testing');
    },
  });
}

export function useImplementRecommendation() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (recommendationId: string) =>
      recommendationsApi.markImplemented(orgId, recommendationId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: croQueryKeys.recommendations.all(orgId) });
      toast.success('Recommendation marked as implemented');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to mark as implemented');
    },
  });
}

export function useDismissRecommendation() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ recommendationId, reason }: { recommendationId: string; reason: string }) =>
      recommendationsApi.dismiss(orgId, recommendationId, reason),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: croQueryKeys.recommendations.all(orgId) });
      toast.success('Recommendation dismissed');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to dismiss recommendation');
    },
  });
}

export function useGenerateRecommendations() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (websiteId: string) => recommendationsApi.generate(orgId, websiteId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: croQueryKeys.recommendations.all(orgId) });
      toast.success('Recommendations generated');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to generate recommendations');
    },
  });
}

// ============================================
// Dashboard Hooks
// ============================================

export function useCroDashboard(websiteId: string) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: croQueryKeys.dashboard.data(orgId, websiteId),
    queryFn: () => croDashboardApi.get(orgId, websiteId),
    enabled: !!orgId && !!websiteId,
    refetchInterval: 60000, // Refresh every minute
  });
}
