/**
 * Competitor Intelligence Hooks with Seed Data Fallback - MOD-07
 *
 * SAMPLE DATA INTEGRATION
 * These hooks wrap the original Competitor hooks and provide seed data fallback
 * when the backend returns empty/error responses.
 *
 * Usage: Import these hooks instead of the original useCompetitor hooks when
 * you want seed data fallback for visualization.
 */

import { useQuery } from '@tanstack/react-query';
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
import { competitorSeedData } from '@/lib/seed-data/competitor-seed-data';
import { competitorQueryKeys } from './useCompetitor';
import type {
  Competitor,
  CompetitorMetrics,
  CompetitorContent,
  CompetitorKeyword,
  CompetitorBacklink,
  ContentGap,
  StrategyRecommendation,
  OvertakePlan,
  CompetitorAlert,
  AlertHistory,
  MarketPosition,
  CompetitorComparison,
  CompetitorDashboard,
  CompetitorLimits,
  CompetitorStatus,
  ContentGapStatus,
  RecommendationType,
  RecommendationStatus,
  ImpactLevel,
  CompetitorContentType,
} from '@/types/competitor';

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
// Competitor Dashboard Hook with Seed Data
// ============================================

export function useCompetitorDashboardWithSeedData() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...competitorQueryKeys.competitors.dashboard(orgId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<CompetitorDashboard>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const dashboard = await competitorApi.getDashboard(orgId);
        if (dashboard) {
          return { data: dashboard, isFromSeedData: false };
        }
        throw new Error('No dashboard');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedDashboard = competitorSeedData.createDashboard();
          return { data: seedDashboard, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!orgId,
    refetchInterval: 60000,
  });
}

// ============================================
// Competitors List Hook with Seed Data
// ============================================

export function useCompetitorsWithSeedData(params?: {
  status?: CompetitorStatus;
  search?: string;
  page?: number;
  size?: number;
}) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...competitorQueryKeys.competitors.list(orgId, params), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<{ content: Competitor[]; totalElements: number }>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const result = await competitorApi.list(orgId, params);
        if (result && result.content && result.content.length > 0) {
          return { data: result, isFromSeedData: false };
        }
        throw new Error('Empty competitors');
      } catch (error) {
        if (shouldUseSeedData()) {
          let seedCompetitors = competitorSeedData.createCompetitors(5);

          // Apply filters
          if (params?.status) {
            seedCompetitors = seedCompetitors.filter((c) => c.status === params.status);
          }
          if (params?.search) {
            const search = params.search.toLowerCase();
            seedCompetitors = seedCompetitors.filter(
              (c) =>
                c.name.toLowerCase().includes(search) ||
                c.domain.toLowerCase().includes(search)
            );
          }

          // Apply pagination
          const page = params?.page || 0;
          const size = params?.size || 20;
          const paginatedCompetitors = seedCompetitors.slice(page * size, (page + 1) * size);

          return {
            data: { content: paginatedCompetitors, totalElements: seedCompetitors.length },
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
// Single Competitor Hook with Seed Data
// ============================================

export function useCompetitorWithSeedData(competitorId: string) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...competitorQueryKeys.competitors.detail(orgId, competitorId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<Competitor>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const competitor = await competitorApi.get(orgId, competitorId);
        if (competitor) {
          return { data: competitor, isFromSeedData: false };
        }
        throw new Error('Competitor not found');
      } catch (error) {
        if (shouldUseSeedData()) {
          const index = parseInt(competitorId.replace('competitor-', '')) - 1 || 0;
          const seedCompetitor = competitorSeedData.createCompetitor(index);
          seedCompetitor.id = competitorId;
          return { data: seedCompetitor, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!orgId && !!competitorId,
  });
}

// ============================================
// Competitor Limits Hook with Seed Data
// ============================================

export function useCompetitorLimitsWithSeedData() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...competitorQueryKeys.competitors.limits(orgId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<CompetitorLimits>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const limits = await competitorApi.getLimits(orgId);
        if (limits) {
          return { data: limits, isFromSeedData: false };
        }
        throw new Error('No limits');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedLimits = competitorSeedData.createLimits();
          return { data: seedLimits, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!orgId,
  });
}

// ============================================
// Competitor Metrics Hook with Seed Data
// ============================================

export function useCompetitorMetricsWithSeedData(
  competitorId: string,
  params?: { startDate?: string; endDate?: string; page?: number; size?: number }
) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...competitorQueryKeys.analysis.metrics(orgId, competitorId, params), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<{ content: CompetitorMetrics[]; totalElements: number }>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const result = await competitorAnalysisApi.getMetrics(orgId, competitorId, params);
        if (result && result.content && result.content.length > 0) {
          return { data: result, isFromSeedData: false };
        }
        throw new Error('Empty metrics');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedMetrics = competitorSeedData.createMetrics(competitorId);
          const page = params?.page || 0;
          const size = params?.size || 30;
          const paginatedMetrics = seedMetrics.slice(page * size, (page + 1) * size);
          return {
            data: { content: paginatedMetrics, totalElements: seedMetrics.length },
            isFromSeedData: true,
          };
        }
        throw error;
      }
    },
    enabled: !!orgId && !!competitorId,
  });
}

// ============================================
// Competitor Content Hook with Seed Data
// ============================================

export function useCompetitorContentWithSeedData(
  competitorId: string,
  params?: { contentType?: CompetitorContentType; page?: number; size?: number }
) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...competitorQueryKeys.analysis.content(orgId, competitorId, params), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<{ content: CompetitorContent[]; totalElements: number }>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const result = await competitorAnalysisApi.getContent(orgId, competitorId, params);
        if (result && result.content && result.content.length > 0) {
          return { data: result, isFromSeedData: false };
        }
        throw new Error('Empty content');
      } catch (error) {
        if (shouldUseSeedData()) {
          // Get competitor name for seed data
          const competitors = competitorSeedData.createCompetitors();
          const competitor = competitors.find(c => c.id === competitorId) || competitors[0];
          let seedContent = competitorSeedData.createContent(competitorId, competitor.name);

          // Apply content type filter
          if (params?.contentType) {
            seedContent = seedContent.filter(c => c.contentType === params.contentType);
          }

          const page = params?.page || 0;
          const size = params?.size || 20;
          const paginatedContent = seedContent.slice(page * size, (page + 1) * size);
          return {
            data: { content: paginatedContent, totalElements: seedContent.length },
            isFromSeedData: true,
          };
        }
        throw error;
      }
    },
    enabled: !!orgId && !!competitorId,
  });
}

// ============================================
// Competitor Keywords Hook with Seed Data
// ============================================

export function useCompetitorKeywordsWithSeedData(
  competitorId: string,
  params?: { search?: string; page?: number; size?: number }
) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...competitorQueryKeys.analysis.keywords(orgId, competitorId, params), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<{ content: CompetitorKeyword[]; totalElements: number }>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const result = await competitorAnalysisApi.getKeywords(orgId, competitorId, params);
        if (result && result.content && result.content.length > 0) {
          return { data: result, isFromSeedData: false };
        }
        throw new Error('Empty keywords');
      } catch (error) {
        if (shouldUseSeedData()) {
          const competitors = competitorSeedData.createCompetitors();
          const competitor = competitors.find(c => c.id === competitorId) || competitors[0];
          let seedKeywords = competitorSeedData.createKeywords(competitorId, competitor.name);

          // Apply search filter
          if (params?.search) {
            const search = params.search.toLowerCase();
            seedKeywords = seedKeywords.filter(k => k.keyword.toLowerCase().includes(search));
          }

          const page = params?.page || 0;
          const size = params?.size || 20;
          const paginatedKeywords = seedKeywords.slice(page * size, (page + 1) * size);
          return {
            data: { content: paginatedKeywords, totalElements: seedKeywords.length },
            isFromSeedData: true,
          };
        }
        throw error;
      }
    },
    enabled: !!orgId && !!competitorId,
  });
}

// ============================================
// Competitor Backlinks Hook with Seed Data
// ============================================

export function useCompetitorBacklinksWithSeedData(
  competitorId: string,
  params?: { dofollow?: boolean; page?: number; size?: number }
) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...competitorQueryKeys.analysis.backlinks(orgId, competitorId, params), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<{ content: CompetitorBacklink[]; totalElements: number }>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const result = await competitorAnalysisApi.getBacklinks(orgId, competitorId, params);
        if (result && result.content && result.content.length > 0) {
          return { data: result, isFromSeedData: false };
        }
        throw new Error('Empty backlinks');
      } catch (error) {
        if (shouldUseSeedData()) {
          const competitors = competitorSeedData.createCompetitors();
          const competitor = competitors.find(c => c.id === competitorId) || competitors[0];
          let seedBacklinks = competitorSeedData.createBacklinks(competitorId, competitor.name);

          // Apply dofollow filter
          if (params?.dofollow !== undefined) {
            seedBacklinks = seedBacklinks.filter(b => b.isDofollow === params.dofollow);
          }

          const page = params?.page || 0;
          const size = params?.size || 20;
          const paginatedBacklinks = seedBacklinks.slice(page * size, (page + 1) * size);
          return {
            data: { content: paginatedBacklinks, totalElements: seedBacklinks.length },
            isFromSeedData: true,
          };
        }
        throw error;
      }
    },
    enabled: !!orgId && !!competitorId,
  });
}

// ============================================
// Content Gaps Hooks with Seed Data
// ============================================

export function useContentGapsWithSeedData(params?: {
  status?: ContentGapStatus;
  minOpportunityScore?: number;
  page?: number;
  size?: number;
}) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...competitorQueryKeys.contentGaps.list(orgId, params), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<{ content: ContentGap[]; totalElements: number }>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const result = await contentGapApi.list(orgId, params);
        if (result && result.content && result.content.length > 0) {
          return { data: result, isFromSeedData: false };
        }
        throw new Error('Empty content gaps');
      } catch (error) {
        if (shouldUseSeedData()) {
          let seedGaps = competitorSeedData.createContentGaps();

          // Apply filters
          if (params?.status) {
            seedGaps = seedGaps.filter(g => g.status === params.status);
          }
          if (params?.minOpportunityScore) {
            seedGaps = seedGaps.filter(g => g.opportunityScore >= params.minOpportunityScore!);
          }

          const page = params?.page || 0;
          const size = params?.size || 20;
          const paginatedGaps = seedGaps.slice(page * size, (page + 1) * size);
          return {
            data: { content: paginatedGaps, totalElements: seedGaps.length },
            isFromSeedData: true,
          };
        }
        throw error;
      }
    },
    enabled: !!orgId,
  });
}

export function useTopContentOpportunitiesWithSeedData(limit = 10) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...competitorQueryKeys.contentGaps.top(orgId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<ContentGap[]>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const gaps = await contentGapApi.getTopOpportunities(orgId, limit);
        if (gaps && gaps.length > 0) {
          return { data: gaps, isFromSeedData: false };
        }
        throw new Error('Empty gaps');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedGaps = competitorSeedData.createContentGaps()
            .sort((a, b) => b.opportunityScore - a.opportunityScore)
            .slice(0, limit);
          return { data: seedGaps, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!orgId,
  });
}

// ============================================
// Recommendations Hooks with Seed Data
// ============================================

export function useRecommendationsWithSeedData(params?: {
  type?: RecommendationType;
  status?: RecommendationStatus;
  impact?: ImpactLevel;
  page?: number;
  size?: number;
}) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...competitorQueryKeys.recommendations.list(orgId, params), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<{ content: StrategyRecommendation[]; totalElements: number }>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const result = await recommendationApi.list(orgId, params);
        if (result && result.content && result.content.length > 0) {
          return { data: result, isFromSeedData: false };
        }
        throw new Error('Empty recommendations');
      } catch (error) {
        if (shouldUseSeedData()) {
          let seedRecs = competitorSeedData.createRecommendations();

          // Apply filters
          if (params?.type) {
            seedRecs = seedRecs.filter(r => r.recommendationType === params.type);
          }
          if (params?.status) {
            seedRecs = seedRecs.filter(r => r.status === params.status);
          }
          if (params?.impact) {
            seedRecs = seedRecs.filter(r => r.expectedImpact === params.impact);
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
    enabled: !!orgId,
  });
}

export function useHighImpactRecommendationsWithSeedData(limit = 5) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...competitorQueryKeys.recommendations.highImpact(orgId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<StrategyRecommendation[]>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const recs = await recommendationApi.getHighImpact(orgId, limit);
        if (recs && recs.length > 0) {
          return { data: recs, isFromSeedData: false };
        }
        throw new Error('Empty recommendations');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedRecs = competitorSeedData.createRecommendations()
            .filter(r => r.expectedImpact === 'HIGH')
            .slice(0, limit);
          return { data: seedRecs, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!orgId,
  });
}

// ============================================
// Overtake Plans Hooks with Seed Data
// ============================================

export function useOvertakePlanWithSeedData(competitorId: string) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...competitorQueryKeys.overtakePlans.forCompetitor(orgId, competitorId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<OvertakePlan | null>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const plan = await overtakePlanApi.getForCompetitor(orgId, competitorId);
        if (plan) {
          return { data: plan, isFromSeedData: false };
        }
        throw new Error('No plan');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedPlans = competitorSeedData.createOvertakePlans();
          const plan = seedPlans.find(p => p.competitorId === competitorId);
          return { data: plan || null, isFromSeedData: true };
        }
        return { data: null, isFromSeedData: false };
      }
    },
    enabled: !!orgId && !!competitorId,
    retry: false,
  });
}

export function useActiveOvertakePlansWithSeedData() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...competitorQueryKeys.overtakePlans.active(orgId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<OvertakePlan[]>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const plans = await overtakePlanApi.getActive(orgId);
        if (plans && plans.length > 0) {
          return { data: plans, isFromSeedData: false };
        }
        throw new Error('No active plans');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedPlans = competitorSeedData.createOvertakePlans()
            .filter(p => p.status === 'ACTIVE');
          return { data: seedPlans, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!orgId,
  });
}

// ============================================
// Alert Hooks with Seed Data
// ============================================

export function useAlertConfigsWithSeedData() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...competitorQueryKeys.alerts.configs(orgId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<CompetitorAlert[]>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const result = await competitorAlertApi.getConfigs(orgId);
        if (result && result.content && result.content.length > 0) {
          return { data: result.content, isFromSeedData: false };
        }
        throw new Error('No configs');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedConfigs = competitorSeedData.createAlertConfigs();
          return { data: seedConfigs, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!orgId,
  });
}

export function useAlertHistoryWithSeedData(params?: {
  alertType?: string;
  page?: number;
  size?: number;
}) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...competitorQueryKeys.alerts.history(orgId, params?.page), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<{ content: AlertHistory[]; totalElements: number }>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const result = await competitorAlertApi.getHistory(orgId, params);
        if (result && result.content && result.content.length > 0) {
          return { data: result, isFromSeedData: false };
        }
        throw new Error('Empty history');
      } catch (error) {
        if (shouldUseSeedData()) {
          let seedHistory = competitorSeedData.createAlertHistory();

          // Apply alert type filter
          if (params?.alertType) {
            seedHistory = seedHistory.filter(h => h.alertType === params.alertType);
          }

          const page = params?.page || 0;
          const size = params?.size || 20;
          const paginatedHistory = seedHistory.slice(page * size, (page + 1) * size);
          return {
            data: { content: paginatedHistory, totalElements: seedHistory.length },
            isFromSeedData: true,
          };
        }
        throw error;
      }
    },
    enabled: !!orgId,
  });
}

export function useRecentAlertsWithSeedData(limit = 10) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...competitorQueryKeys.alerts.recent(orgId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<AlertHistory[]>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const alerts = await competitorAlertApi.getRecent(orgId, limit);
        if (alerts && alerts.length > 0) {
          return { data: alerts, isFromSeedData: false };
        }
        throw new Error('No alerts');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedAlerts = competitorSeedData.createAlertHistory().slice(0, limit);
          return { data: seedAlerts, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!orgId,
    refetchInterval: 30000,
  });
}

export function useUnreadAlertsWithSeedData() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...competitorQueryKeys.alerts.unread(orgId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<AlertHistory[]>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const alerts = await competitorAlertApi.getUnread(orgId);
        if (alerts && alerts.length > 0) {
          return { data: alerts, isFromSeedData: false };
        }
        throw new Error('No alerts');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedAlerts = competitorSeedData.createAlertHistory().filter(a => !a.isRead);
          return { data: seedAlerts, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!orgId,
    refetchInterval: 30000,
  });
}

export function useUnreadAlertCountWithSeedData() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...competitorQueryKeys.alerts.unreadCount(orgId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<number>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const result = await competitorAlertApi.countUnread(orgId);
        if (result !== undefined && result.count !== undefined) {
          return { data: result.count, isFromSeedData: false };
        }
        throw new Error('No count');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedCount = competitorSeedData.createAlertHistory().filter(a => !a.isRead).length;
          return { data: seedCount, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!orgId,
    refetchInterval: 30000,
  });
}

// ============================================
// Market Position Hooks with Seed Data
// ============================================

export function useMarketPositionWithSeedData() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...competitorQueryKeys.marketPosition.current(orgId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<MarketPosition | null>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const position = await marketPositionApi.getCurrent(orgId);
        if (position) {
          return { data: position, isFromSeedData: false };
        }
        throw new Error('No position');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedPosition = competitorSeedData.createMarketPosition();
          return { data: seedPosition, isFromSeedData: true };
        }
        return { data: null, isFromSeedData: false };
      }
    },
    enabled: !!orgId,
    retry: false,
  });
}

export function useCompetitorComparisonWithSeedData(competitorId: string) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...competitorQueryKeys.marketPosition.comparison(orgId, competitorId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<CompetitorComparison>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const comparison = await marketPositionApi.getComparison(orgId, competitorId);
        if (comparison) {
          return { data: comparison, isFromSeedData: false };
        }
        throw new Error('No comparison');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedComparison = competitorSeedData.createComparison(competitorId);
          return { data: seedComparison, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!orgId && !!competitorId,
  });
}

// ============================================
// Export all hooks
// ============================================

export const competitorHooksWithSeedData = {
  useCompetitorDashboardWithSeedData,
  useCompetitorsWithSeedData,
  useCompetitorWithSeedData,
  useCompetitorLimitsWithSeedData,
  useCompetitorMetricsWithSeedData,
  useCompetitorContentWithSeedData,
  useCompetitorKeywordsWithSeedData,
  useCompetitorBacklinksWithSeedData,
  useContentGapsWithSeedData,
  useTopContentOpportunitiesWithSeedData,
  useRecommendationsWithSeedData,
  useHighImpactRecommendationsWithSeedData,
  useOvertakePlanWithSeedData,
  useActiveOvertakePlansWithSeedData,
  useAlertConfigsWithSeedData,
  useAlertHistoryWithSeedData,
  useRecentAlertsWithSeedData,
  useUnreadAlertsWithSeedData,
  useUnreadAlertCountWithSeedData,
  useMarketPositionWithSeedData,
  useCompetitorComparisonWithSeedData,
};
