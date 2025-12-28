/**
 * CRO Engine Hooks with Seed Data Fallback - MOD-08
 *
 * SAMPLE DATA INTEGRATION
 * These hooks wrap the original CRO hooks and provide seed data fallback
 * when the backend returns empty/error responses.
 *
 * Usage: Import these hooks instead of the original useCro hooks when
 * you want seed data fallback for visualization.
 */

import { useQuery } from '@tanstack/react-query';
import { useAuthStore } from '@/stores/authStore';
import {
  experimentApi,
  heatmapApi,
  sessionRecordingApi,
  personalizationApi,
  formAnalyticsApi,
  recommendationsApi,
  croDashboardApi,
} from '@/lib/api/cro';
import { croSeedData } from '@/lib/seed-data/cro-seed-data';
import { croQueryKeys } from './useCro';
import type {
  Experiment,
  ExperimentResult,
  ExperimentStatus,
  HeatmapResponse,
  HeatmapType,
  DeviceType,
  SessionRecording,
  SessionRecordingResponse,
  SessionRecordingFilters,
  PersonalizationRule,
  PersonalizationSegment,
  FormAnalyticsResponse,
  CroRecommendation,
  CroDashboard,
  ExperimentStats,
  RecommendationStats,
  RecommendationStatus,
} from '@/types/cro';

// ============================================
// Seed Data Configuration
// ============================================

/** Check if we should use seed data (can be controlled via localStorage) */
const shouldUseSeedData = () => {
  if (typeof window !== 'undefined') {
    const stored = localStorage.getItem('growlyt_use_seed_data');
    return stored === null || stored === 'true';
  }
  return true;
};

// ============================================
// Types
// ============================================

export interface SeedDataResult<T> {
  data: T;
  isFromSeedData: boolean;
}

// ============================================
// CRO Dashboard Hook with Seed Data
// ============================================

export function useCroDashboardWithSeedData(websiteId: string) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...croQueryKeys.dashboard.data(orgId, websiteId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<CroDashboard>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const dashboard = await croDashboardApi.get(orgId, websiteId);
        if (dashboard) {
          return { data: dashboard, isFromSeedData: false };
        }
        throw new Error('No dashboard data');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedDashboard = croSeedData.createDashboard();
          return { data: seedDashboard, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!orgId && !!websiteId,
    refetchInterval: 60000,
  });
}

// ============================================
// Experiments Hooks with Seed Data
// ============================================

export function useExperimentsWithSeedData(params?: {
  websiteId?: string;
  status?: ExperimentStatus;
  page?: number;
  size?: number;
}) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...croQueryKeys.experiments.list(orgId, params), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<{ content: Experiment[]; totalElements: number }>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const result = await experimentApi.list(orgId, params);
        if (result && result.content && result.content.length > 0) {
          return { data: result, isFromSeedData: false };
        }
        throw new Error('Empty experiments');
      } catch (error) {
        if (shouldUseSeedData()) {
          let seedExperiments = croSeedData.createExperiments(5);

          // Apply filters
          if (params?.status) {
            seedExperiments = seedExperiments.filter((e) => e.status === params.status);
          }

          // Apply pagination
          const page = params?.page || 0;
          const size = params?.size || 20;
          const paginatedExperiments = seedExperiments.slice(page * size, (page + 1) * size);

          return {
            data: { content: paginatedExperiments, totalElements: seedExperiments.length },
            isFromSeedData: true,
          };
        }
        throw error;
      }
    },
    enabled: !!orgId,
  });
}

export function useExperimentWithSeedData(experimentId: string) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...croQueryKeys.experiments.detail(orgId, experimentId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<Experiment>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const experiment = await experimentApi.get(orgId, experimentId);
        if (experiment) {
          return { data: experiment, isFromSeedData: false };
        }
        throw new Error('Experiment not found');
      } catch (error) {
        if (shouldUseSeedData()) {
          const index = parseInt(experimentId.replace('exp-', '')) - 1 || 0;
          const seedExperiment = croSeedData.createExperiment(index);
          seedExperiment.id = experimentId;
          return { data: seedExperiment, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!orgId && !!experimentId,
  });
}

export function useExperimentResultsWithSeedData(experimentId: string) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...croQueryKeys.experiments.results(orgId, experimentId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<ExperimentResult[]>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const results = await experimentApi.getResults(orgId, experimentId);
        if (results && results.length > 0) {
          return { data: results, isFromSeedData: false };
        }
        throw new Error('No results');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedResults = croSeedData.createExperimentResults(experimentId);
          return { data: seedResults, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!orgId && !!experimentId,
  });
}

export function useRunningExperimentsWithSeedData(websiteId: string) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...croQueryKeys.experiments.running(orgId, websiteId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<Experiment[]>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const response = await experimentApi.list(orgId, { websiteId, status: 'RUNNING' });
        const experiments = response.content || [];
        if (experiments && experiments.length > 0) {
          return { data: experiments, isFromSeedData: false };
        }
        throw new Error('No running experiments');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedExperiments = croSeedData.createExperiments(5)
            .filter(e => e.status === 'RUNNING');
          return { data: seedExperiments, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!orgId && !!websiteId,
  });
}

// ============================================
// Heatmap Hooks with Seed Data
// ============================================

export function useHeatmapDataWithSeedData(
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
    queryKey: [...croQueryKeys.heatmaps.data(orgId, websiteId, params), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<HeatmapResponse>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const heatmap = await heatmapApi.get(orgId, websiteId, params);
        if (heatmap) {
          return { data: heatmap, isFromSeedData: false };
        }
        throw new Error('No heatmap data');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedHeatmap = croSeedData.createHeatmapData(
            params.pageUrl,
            params.heatmapType,
            params.deviceType || 'DESKTOP'
          );
          return {
            data: {
              id: seedHeatmap.id,
              websiteId: seedHeatmap.websiteId,
              pageUrl: seedHeatmap.pageUrl,
              heatmapType: seedHeatmap.heatmapType,
              deviceType: seedHeatmap.deviceType,
              viewportWidth: seedHeatmap.viewportWidth,
              startDate: params.startDate,
              endDate: params.endDate,
              dataPoints: seedHeatmap.dataPoints,
              scrollDepthData: seedHeatmap.scrollDepthData,
              attentionData: seedHeatmap.attentionData,
              totalSessions: seedHeatmap.totalSessions,
              aggregatedFrom: 7,
            },
            isFromSeedData: true,
          };
        }
        throw error;
      }
    },
    enabled: !!orgId && !!websiteId && !!params.pageUrl,
  });
}

export function useHeatmapPagesWithSeedData(websiteId: string) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...croQueryKeys.heatmaps.pages(orgId, websiteId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<string[]>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const pages = await heatmapApi.getPages(orgId, websiteId);
        if (pages && pages.length > 0) {
          return { data: pages, isFromSeedData: false };
        }
        throw new Error('No pages');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedPages = [
            '/',
            '/pricing',
            '/features',
            '/checkout',
            '/product/laptop-pro',
            '/blog/getting-started',
          ];
          return { data: seedPages, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!orgId && !!websiteId,
  });
}

// ============================================
// Session Recording Hooks with Seed Data
// ============================================

export function useSessionRecordingsWithSeedData(
  websiteId: string,
  params?: SessionRecordingFilters & { page?: number; size?: number }
) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...croQueryKeys.sessions.list(orgId, websiteId, params as Record<string, unknown>), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<{ content: SessionRecording[]; totalElements: number }>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const result = await sessionRecordingApi.list(orgId, websiteId, params);
        if (result && result.content && result.content.length > 0) {
          return { data: result, isFromSeedData: false };
        }
        throw new Error('Empty sessions');
      } catch (error) {
        if (shouldUseSeedData()) {
          let seedSessions = croSeedData.createSessionRecordings(20);

          // Apply filters
          if (params?.deviceType) {
            seedSessions = seedSessions.filter((s) => s.deviceType === params.deviceType);
          }
          if (params?.hasConversion !== undefined) {
            seedSessions = seedSessions.filter((s) => s.converted === params.hasConversion);
          }
          if (params?.minFrustration !== undefined) {
            seedSessions = seedSessions.filter((s) => s.frustrationScore >= params.minFrustration!);
          }
          if (params?.isStarred !== undefined) {
            seedSessions = seedSessions.filter((s) => s.isStarred === params.isStarred);
          }

          const page = params?.page || 0;
          const size = params?.size || 20;
          const paginatedSessions = seedSessions.slice(page * size, (page + 1) * size);

          return {
            data: { content: paginatedSessions, totalElements: seedSessions.length },
            isFromSeedData: true,
          };
        }
        throw error;
      }
    },
    enabled: !!orgId && !!websiteId,
  });
}

export function useSessionRecordingWithSeedData(sessionId: string) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...croQueryKeys.sessions.detail(orgId, sessionId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<SessionRecordingResponse>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const session = await sessionRecordingApi.get(orgId, sessionId);
        if (session) {
          return { data: session, isFromSeedData: false };
        }
        throw new Error('Session not found');
      } catch (error) {
        if (shouldUseSeedData()) {
          const index = parseInt(sessionId.replace('session-', '')) - 1 || 0;
          const seedSession = croSeedData.createSessionRecordingResponse(index);
          seedSession.id = sessionId;
          return { data: seedSession, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!orgId && !!sessionId,
  });
}

export function useFrustratedSessionsWithSeedData(
  websiteId: string,
  params?: { minFrustration?: number; limit?: number }
) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...croQueryKeys.sessions.frustrated(orgId, websiteId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<SessionRecording[]>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const response = await sessionRecordingApi.list(orgId, websiteId, {
          minFrustration: params?.minFrustration || 70,
          size: params?.limit || 10,
        });
        const sessions = response?.content || [];
        if (sessions && sessions.length > 0) {
          return { data: sessions, isFromSeedData: false };
        }
        throw new Error('No frustrated sessions');
      } catch (error) {
        if (shouldUseSeedData()) {
          const minFrustration = params?.minFrustration || 70;
          const limit = params?.limit || 10;
          const seedSessions = croSeedData.createSessionRecordings(20)
            .filter(s => s.frustrationScore >= minFrustration)
            .slice(0, limit);
          return { data: seedSessions, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!orgId && !!websiteId,
  });
}

export function useStarredSessionsWithSeedData(websiteId: string) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...croQueryKeys.sessions.starred(orgId, websiteId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<SessionRecording[]>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const response = await sessionRecordingApi.list(orgId, websiteId, { isStarred: true });
        const sessions = response?.content || [];
        if (sessions && sessions.length > 0) {
          return { data: sessions, isFromSeedData: false };
        }
        throw new Error('No starred sessions');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedSessions = croSeedData.createSessionRecordings(20)
            .filter(s => s.isStarred);
          return { data: seedSessions, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!orgId && !!websiteId,
  });
}

// ============================================
// Personalization Hooks with Seed Data
// ============================================

export function usePersonalizationRulesWithSeedData(params?: { page?: number; size?: number }) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...croQueryKeys.personalization.rules(orgId, params), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<{ content: PersonalizationRule[]; totalElements: number }>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const result = await personalizationApi.listRules(orgId, params);
        if (result && result.content && result.content.length > 0) {
          return { data: result, isFromSeedData: false };
        }
        throw new Error('Empty rules');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedRules = croSeedData.createPersonalizationRules(4);

          const page = params?.page || 0;
          const size = params?.size || 20;
          const paginatedRules = seedRules.slice(page * size, (page + 1) * size);

          return {
            data: { content: paginatedRules, totalElements: seedRules.length },
            isFromSeedData: true,
          };
        }
        throw error;
      }
    },
    enabled: !!orgId,
  });
}

export function usePersonalizationRuleWithSeedData(ruleId: string) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...croQueryKeys.personalization.rule(orgId, ruleId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<PersonalizationRule>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const rule = await personalizationApi.getRule(orgId, ruleId);
        if (rule) {
          return { data: rule, isFromSeedData: false };
        }
        throw new Error('Rule not found');
      } catch (error) {
        if (shouldUseSeedData()) {
          const index = parseInt(ruleId.replace('rule-', '')) - 1 || 0;
          const seedRule = croSeedData.createPersonalizationRule(index);
          seedRule.id = ruleId;
          return { data: seedRule, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!orgId && !!ruleId,
  });
}

export function usePersonalizationSegmentsWithSeedData(params?: { page?: number; size?: number }) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...croQueryKeys.personalization.segments(orgId, params), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<{ content: PersonalizationSegment[]; totalElements: number }>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const result = await personalizationApi.listSegments(orgId, params);
        if (result && result.content && result.content.length > 0) {
          return { data: result, isFromSeedData: false };
        }
        throw new Error('Empty segments');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedSegments = croSeedData.createPersonalizationSegments(5);

          const page = params?.page || 0;
          const size = params?.size || 20;
          const paginatedSegments = seedSegments.slice(page * size, (page + 1) * size);

          return {
            data: { content: paginatedSegments, totalElements: seedSegments.length },
            isFromSeedData: true,
          };
        }
        throw error;
      }
    },
    enabled: !!orgId,
  });
}

// ============================================
// Form Analytics Hooks with Seed Data
// ============================================

export function useFormAnalyticsWithSeedData(
  websiteId: string,
  params?: { startDate?: string; endDate?: string }
) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...croQueryKeys.forms.list(orgId, websiteId, params), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<{ content: FormAnalyticsResponse[]; totalElements: number }>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const defaultStartDate = new Date(Date.now() - 30 * 24 * 60 * 60 * 1000).toISOString().split('T')[0];
        const defaultEndDate = new Date().toISOString().split('T')[0];
        const result = await formAnalyticsApi.list(orgId, websiteId, {
          startDate: params?.startDate || defaultStartDate,
          endDate: params?.endDate || defaultEndDate,
        });
        if (result && result.length > 0) {
          return { data: { content: result, totalElements: result.length }, isFromSeedData: false };
        }
        throw new Error('Empty form analytics');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedForms = croSeedData.createFormAnalyticsList(5);
          return {
            data: { content: seedForms, totalElements: seedForms.length },
            isFromSeedData: true,
          };
        }
        throw error;
      }
    },
    enabled: !!orgId && !!websiteId,
  });
}

export function useFormAnalyticsDetailWithSeedData(
  websiteId: string,
  formId: string,
  params?: { startDate?: string; endDate?: string }
) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...croQueryKeys.forms.detail(orgId, websiteId, formId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<FormAnalyticsResponse>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const defaultStartDate = new Date(Date.now() - 30 * 24 * 60 * 60 * 1000).toISOString().split('T')[0];
        const defaultEndDate = new Date().toISOString().split('T')[0];
        const analytics = await formAnalyticsApi.get(orgId, websiteId, formId, {
          startDate: params?.startDate || defaultStartDate,
          endDate: params?.endDate || defaultEndDate,
        });
        if (analytics) {
          return { data: analytics, isFromSeedData: false };
        }
        throw new Error('Form analytics not found');
      } catch (error) {
        if (shouldUseSeedData()) {
          const index = parseInt(formId.replace('form-analytics-', '')) - 1 || 0;
          const seedAnalytics = croSeedData.createFormAnalytics(index);
          return { data: seedAnalytics, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!orgId && !!websiteId && !!formId,
  });
}

// ============================================
// CRO Recommendations Hooks with Seed Data
// ============================================

export function useCroRecommendationsWithSeedData(
  websiteId: string,
  params?: { status?: RecommendationStatus; page?: number; size?: number }
) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...croQueryKeys.recommendations.list(orgId, websiteId, params), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<{ content: CroRecommendation[]; totalElements: number }>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const result = await recommendationsApi.list(orgId, websiteId, params);
        if (result && result.content && result.content.length > 0) {
          return { data: result, isFromSeedData: false };
        }
        throw new Error('Empty recommendations');
      } catch (error) {
        if (shouldUseSeedData()) {
          let seedRecs = croSeedData.createCroRecommendations(6);

          // Apply status filter
          if (params?.status) {
            seedRecs = seedRecs.filter((r) => r.status === params.status);
          }

          const page = params?.page || 0;
          const size = params?.size || 20;
          const paginatedRecs = seedRecs.slice(page * size, (page + 1) * size);

          return {
            data: { content: paginatedRecs, totalElements: seedRecs.length },
            isFromSeedData: true,
          };
        }
        throw error;
      }
    },
    enabled: !!orgId && !!websiteId,
  });
}

export function useCroRecommendationWithSeedData(recommendationId: string) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...croQueryKeys.recommendations.detail(orgId, recommendationId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<CroRecommendation>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const rec = await recommendationsApi.get(orgId, recommendationId);
        if (rec) {
          return { data: rec, isFromSeedData: false };
        }
        throw new Error('Recommendation not found');
      } catch (error) {
        if (shouldUseSeedData()) {
          const index = parseInt(recommendationId.replace('cro-rec-', '')) - 1 || 0;
          const seedRec = croSeedData.createCroRecommendation(index);
          seedRec.id = recommendationId;
          return { data: seedRec, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!orgId && !!recommendationId,
  });
}

export function useTopCroRecommendationsWithSeedData(websiteId: string, limit = 5) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...croQueryKeys.recommendations.top(orgId, websiteId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<CroRecommendation[]>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const recs = await recommendationsApi.getTop(orgId, websiteId, limit);
        if (recs && recs.length > 0) {
          return { data: recs, isFromSeedData: false };
        }
        throw new Error('No top recommendations');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedRecs = croSeedData.createCroRecommendations(6)
            .filter(r => r.status === 'PENDING')
            .sort((a, b) => a.priority - b.priority)
            .slice(0, limit);
          return { data: seedRecs, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!orgId && !!websiteId,
  });
}

export function useCroRecommendationStatsWithSeedData(websiteId: string) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...croQueryKeys.recommendations.stats(orgId, websiteId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<RecommendationStats>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const stats = await recommendationsApi.getStats(orgId, websiteId);
        if (stats) {
          return { data: stats, isFromSeedData: false };
        }
        throw new Error('No stats');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedStats = croSeedData.createRecommendationStats();
          return { data: seedStats, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!orgId && !!websiteId,
  });
}

// ============================================
// Export all hooks
// ============================================

export const croHooksWithSeedData = {
  useCroDashboardWithSeedData,
  useExperimentsWithSeedData,
  useExperimentWithSeedData,
  useExperimentResultsWithSeedData,
  useRunningExperimentsWithSeedData,
  useHeatmapDataWithSeedData,
  useHeatmapPagesWithSeedData,
  useSessionRecordingsWithSeedData,
  useSessionRecordingWithSeedData,
  useFrustratedSessionsWithSeedData,
  useStarredSessionsWithSeedData,
  usePersonalizationRulesWithSeedData,
  usePersonalizationRuleWithSeedData,
  usePersonalizationSegmentsWithSeedData,
  useFormAnalyticsWithSeedData,
  useFormAnalyticsDetailWithSeedData,
  useCroRecommendationsWithSeedData,
  useCroRecommendationWithSeedData,
  useTopCroRecommendationsWithSeedData,
  useCroRecommendationStatsWithSeedData,
};
