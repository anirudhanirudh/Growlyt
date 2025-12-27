/**
 * SEO Hooks with Seed Data Fallback
 *
 * SAMPLE DATA INTEGRATION
 * These hooks wrap the original SEO hooks and provide seed data fallback
 * when the backend returns empty/error responses.
 *
 * Usage: Import these hooks instead of the original useSeo hooks when
 * you want seed data fallback for visualization.
 */

import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { toast } from 'sonner';
import { useAuthStore } from '@/stores/authStore';
import { useSeoStore } from '@/stores/seoStore';
import {
  seoHealthApi,
  seoAuditApi,
  seoIssueApi,
  coreWebVitalsApi,
  indexStatusApi,
  gscApi,
  ga4Api,
} from '@/lib/api/seo';
import { seoSeedData } from '@/lib/seed-data/seo-seed-data';
import { seoQueryKeys } from './useSeo';
import type {
  SeoIssueSeverity,
  SeoIssueStatus,
  DeviceType,
  IndexState,
  SeoHealth,
  SeoAudit,
  SeoIssue,
  CoreWebVitals,
  IndexStatus,
  SeoHealthHistory,
  GscConnection,
  GscPerformance,
  Ga4Connection,
  Ga4Traffic,
} from '@/types/seo';
import type { Website } from '@/types/models';
import { websiteApi } from '@/lib/api/website';
import { websiteKeys } from './website/useWebsites';

// ============================================
// Seed Data Configuration
// ============================================

/** Check if we should use seed data (can be controlled via env or context) */
const shouldUseSeedData = () => {
  // In development, default to using seed data
  // This can be enhanced to read from context/localStorage
  if (typeof window !== 'undefined') {
    const stored = localStorage.getItem('growlyt_use_seed_data');
    return stored === null || stored === 'true';
  }
  return true;
};

// ============================================
// SEO Health Hooks with Seed Data
// ============================================

export interface SeedDataResult<T> {
  data: T;
  isFromSeedData: boolean;
}

// ============================================
// Website Hook with Seed Data
// ============================================

export function useWebsiteWithSeedData(websiteId: string) {
  return useQuery({
    queryKey: [...websiteKeys.detail(websiteId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<Website>> => {
      try {
        const website = await websiteApi.get(websiteId);
        if (website) {
          return { data: website, isFromSeedData: false };
        }
        throw new Error('No website found');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedWebsite = seoSeedData.createWebsite(websiteId);
          return { data: seedWebsite, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!websiteId,
  });
}

// ============================================
// SEO Health Hooks with Seed Data
// ============================================

export function useSeoHealthWithSeedData(websiteId: string) {
  const organization = useAuthStore((s) => s.organization);
  const setSeoHealth = useSeoStore((s) => s.setSeoHealth);
  const setHealthLoading = useSeoStore((s) => s.setHealthLoading);
  const setHealthError = useSeoStore((s) => s.setHealthError);

  return useQuery({
    queryKey: [...seoQueryKeys.health.summary(organization?.id || '', websiteId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<SeoHealth>> => {
      if (!organization?.id) throw new Error('No organization');
      setHealthLoading(true);
      setHealthError(null);

      try {
        const health = await seoHealthApi.getHealth(organization.id, websiteId);
        setSeoHealth(health);
        return { data: health, isFromSeedData: false };
      } catch (error) {
        // Fallback to seed data
        if (shouldUseSeedData()) {
          const seedHealth = seoSeedData.createHealth(websiteId);
          setSeoHealth(seedHealth);
          return { data: seedHealth, isFromSeedData: true };
        }
        setHealthError('Failed to load SEO health');
        throw error;
      } finally {
        setHealthLoading(false);
      }
    },
    enabled: !!organization?.id && !!websiteId,
    staleTime: 60000,
  });
}

export function useSeoHealthHistoryWithSeedData(websiteId: string, days?: number) {
  const organization = useAuthStore((s) => s.organization);
  const setHealthHistory = useSeoStore((s) => s.setHealthHistory);

  return useQuery({
    queryKey: [...seoQueryKeys.health.history(organization?.id || '', websiteId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<SeoHealthHistory[]>> => {
      if (!organization?.id) throw new Error('No organization');

      try {
        const history = await seoHealthApi.getRecentHistory(organization.id, websiteId, days);
        if (history && history.length > 0) {
          setHealthHistory(history);
          return { data: history, isFromSeedData: false };
        }
        throw new Error('Empty history');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedHistory = seoSeedData.createHealthHistory(websiteId);
          setHealthHistory(seedHistory);
          return { data: seedHistory, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!organization?.id && !!websiteId,
    staleTime: 300000,
  });
}

// ============================================
// SEO Audit Hooks with Seed Data
// ============================================

export function useSeoAuditsWithSeedData(websiteId: string, params?: { page?: number; size?: number }) {
  const organization = useAuthStore((s) => s.organization);
  const setAudits = useSeoStore((s) => s.setAudits);
  const setAuditsTotalCount = useSeoStore((s) => s.setAuditsTotalCount);
  const setAuditsLoading = useSeoStore((s) => s.setAuditsLoading);

  return useQuery({
    queryKey: [...seoQueryKeys.audits.list(organization?.id || '', websiteId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<{ content: SeoAudit[]; totalElements: number }>> => {
      if (!organization?.id) throw new Error('No organization');
      setAuditsLoading(true);

      try {
        const result = await seoAuditApi.getWebsiteAudits(organization.id, websiteId, params);
        if (result && result.content && result.content.length > 0) {
          setAudits(result.content);
          setAuditsTotalCount(result.totalElements);
          return { data: result, isFromSeedData: false };
        }
        throw new Error('Empty audits');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedAudits = seoSeedData.createAudits(websiteId);
          setAudits(seedAudits);
          setAuditsTotalCount(seedAudits.length);
          return {
            data: { content: seedAudits, totalElements: seedAudits.length },
            isFromSeedData: true,
          };
        }
        throw error;
      } finally {
        setAuditsLoading(false);
      }
    },
    enabled: !!organization?.id && !!websiteId,
  });
}

export function useLatestAuditWithSeedData(websiteId: string) {
  const organization = useAuthStore((s) => s.organization);
  const setCurrentAudit = useSeoStore((s) => s.setCurrentAudit);

  return useQuery({
    queryKey: [...seoQueryKeys.audits.latest(organization?.id || '', websiteId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<SeoAudit | null>> => {
      if (!organization?.id) throw new Error('No organization');

      try {
        const audit = await seoAuditApi.getLatestAudit(organization.id, websiteId);
        if (audit) {
          setCurrentAudit(audit);
          return { data: audit, isFromSeedData: false };
        }
        throw new Error('No audit found');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedAudit = seoSeedData.createAudit(websiteId, 0);
          setCurrentAudit(seedAudit);
          return { data: seedAudit, isFromSeedData: true };
        }
        return { data: null, isFromSeedData: false };
      }
    },
    enabled: !!organization?.id && !!websiteId,
  });
}

// ============================================
// SEO Issues Hooks with Seed Data
// ============================================

export function useSeoIssuesWithSeedData(
  websiteId: string,
  params?: {
    page?: number;
    size?: number;
    severity?: SeoIssueSeverity;
    status?: SeoIssueStatus;
    category?: string;
  }
) {
  const organization = useAuthStore((s) => s.organization);
  const setIssues = useSeoStore((s) => s.setIssues);
  const setIssuesTotalCount = useSeoStore((s) => s.setIssuesTotalCount);
  const setIssuesLoading = useSeoStore((s) => s.setIssuesLoading);

  return useQuery({
    queryKey: [...seoQueryKeys.issues.list(organization?.id || '', websiteId, params), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<{ content: SeoIssue[]; totalElements: number }>> => {
      if (!organization?.id) throw new Error('No organization');
      setIssuesLoading(true);

      try {
        const result = await seoIssueApi.getIssues(organization.id, websiteId, params);
        if (result && result.content && result.content.length > 0) {
          setIssues(result.content);
          setIssuesTotalCount(result.totalElements);
          return { data: result, isFromSeedData: false };
        }
        throw new Error('Empty issues');
      } catch (error) {
        if (shouldUseSeedData()) {
          let seedIssues = seoSeedData.createIssues(websiteId);

          // Apply filters
          if (params?.severity) {
            seedIssues = seedIssues.filter((i) => i.severity === params.severity);
          }
          if (params?.status) {
            seedIssues = seedIssues.filter((i) => i.status === params.status);
          }
          if (params?.category) {
            seedIssues = seedIssues.filter((i) => i.category === params.category);
          }

          // Apply pagination
          const page = params?.page || 0;
          const size = params?.size || 20;
          const paginatedIssues = seedIssues.slice(page * size, (page + 1) * size);

          setIssues(paginatedIssues);
          setIssuesTotalCount(seedIssues.length);
          return {
            data: { content: paginatedIssues, totalElements: seedIssues.length },
            isFromSeedData: true,
          };
        }
        throw error;
      } finally {
        setIssuesLoading(false);
      }
    },
    enabled: !!organization?.id && !!websiteId,
  });
}

// ============================================
// Core Web Vitals Hooks with Seed Data
// ============================================

export function useLatestVitalsWithSeedData(websiteId: string, deviceType?: DeviceType) {
  const organization = useAuthStore((s) => s.organization);
  const setVitals = useSeoStore((s) => s.setVitals);
  const setVitalsLoading = useSeoStore((s) => s.setVitalsLoading);

  return useQuery({
    queryKey: [...seoQueryKeys.vitals.latest(organization?.id || '', websiteId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<CoreWebVitals | null>> => {
      if (!organization?.id) throw new Error('No organization');
      setVitalsLoading(true);

      try {
        const vitals = await coreWebVitalsApi.getLatest(organization.id, websiteId, deviceType);
        if (vitals) {
          setVitals(vitals);
          return { data: vitals, isFromSeedData: false };
        }
        throw new Error('No vitals found');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedVitals = seoSeedData.createCoreWebVitals(websiteId);
          setVitals(seedVitals);
          return { data: seedVitals, isFromSeedData: true };
        }
        return { data: null, isFromSeedData: false };
      } finally {
        setVitalsLoading(false);
      }
    },
    enabled: !!organization?.id && !!websiteId,
    staleTime: 120000,
  });
}

export function useVitalsHistoryWithSeedData(websiteId: string, deviceType?: DeviceType, days?: number) {
  const organization = useAuthStore((s) => s.organization);
  const setVitalsHistory = useSeoStore((s) => s.setVitalsHistory);

  return useQuery({
    queryKey: [...seoQueryKeys.vitals.history(organization?.id || '', websiteId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<CoreWebVitals[]>> => {
      if (!organization?.id) throw new Error('No organization');

      try {
        const history = await coreWebVitalsApi.getHistory(organization.id, websiteId, deviceType, days);
        if (history && history.length > 0) {
          setVitalsHistory(history);
          return { data: history, isFromSeedData: false };
        }
        throw new Error('Empty history');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedHistory = seoSeedData.createVitalsHistory(websiteId);
          setVitalsHistory(seedHistory);
          return { data: seedHistory, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!organization?.id && !!websiteId,
    staleTime: 120000,
  });
}

// ============================================
// Index Status Hooks with Seed Data
// ============================================

export function useIndexStatusesWithSeedData(
  websiteId: string,
  params?: { page?: number; size?: number; state?: IndexState }
) {
  const organization = useAuthStore((s) => s.organization);
  const setIndexStatuses = useSeoStore((s) => s.setIndexStatuses);
  const setIndexStatusTotalCount = useSeoStore((s) => s.setIndexStatusTotalCount);
  const setIndexStatusLoading = useSeoStore((s) => s.setIndexStatusLoading);

  return useQuery({
    queryKey: [...seoQueryKeys.indexStatus.list(organization?.id || '', websiteId, params), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<{ content: IndexStatus[]; totalElements: number }>> => {
      if (!organization?.id) throw new Error('No organization');
      setIndexStatusLoading(true);

      try {
        const result = await indexStatusApi.getStatuses(organization.id, websiteId, params);
        if (result && result.content && result.content.length > 0) {
          setIndexStatuses(result.content);
          setIndexStatusTotalCount(result.totalElements);
          return { data: result, isFromSeedData: false };
        }
        throw new Error('Empty statuses');
      } catch (error) {
        if (shouldUseSeedData()) {
          let seedStatuses = seoSeedData.createIndexStatuses(websiteId);

          // Apply state filter
          if (params?.state) {
            seedStatuses = seedStatuses.filter((s) => s.indexState === params.state);
          }

          // Apply pagination
          const page = params?.page || 0;
          const size = params?.size || 20;
          const paginatedStatuses = seedStatuses.slice(page * size, (page + 1) * size);

          setIndexStatuses(paginatedStatuses);
          setIndexStatusTotalCount(seedStatuses.length);
          return {
            data: { content: paginatedStatuses, totalElements: seedStatuses.length },
            isFromSeedData: true,
          };
        }
        throw error;
      } finally {
        setIndexStatusLoading(false);
      }
    },
    enabled: !!organization?.id && !!websiteId,
  });
}

export function useIndexSummaryWithSeedData(websiteId: string) {
  const organization = useAuthStore((s) => s.organization);
  const setIndexSummary = useSeoStore((s) => s.setIndexSummary);

  return useQuery({
    queryKey: [...seoQueryKeys.indexStatus.summary(organization?.id || '', websiteId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<{ totalPages: number; indexedPages: number; notIndexedPages: number; indexRate: number }>> => {
      if (!organization?.id) throw new Error('No organization');

      try {
        const summary = await indexStatusApi.getSummary(organization.id, websiteId);
        if (summary) {
          // Cast the API response to the expected type
          const typedSummary = summary as { totalPages: number; indexedPages: number; notIndexedPages: number; indexRate: number };
          setIndexSummary(typedSummary);
          return { data: typedSummary, isFromSeedData: false };
        }
        throw new Error('No summary');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedSummary = seoSeedData.indexSummary;
          setIndexSummary(seedSummary);
          return { data: seedSummary, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!organization?.id && !!websiteId,
    staleTime: 60000,
  });
}

// ============================================
// GSC Integration Hooks with Seed Data
// ============================================

export function useGscConnectionWithSeedData(websiteId: string) {
  const organization = useAuthStore((s) => s.organization);
  const setGscConnection = useSeoStore((s) => s.setGscConnection);
  const setGscLoading = useSeoStore((s) => s.setGscLoading);

  return useQuery({
    queryKey: [...seoQueryKeys.gsc.connection(organization?.id || '', websiteId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<GscConnection | null>> => {
      if (!organization?.id) throw new Error('No organization');
      setGscLoading(true);

      try {
        const connection = await gscApi.getConnection(organization.id, websiteId);
        if (connection) {
          setGscConnection(connection);
          return { data: connection, isFromSeedData: false };
        }
        throw new Error('No connection');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedConnection = seoSeedData.createGscConnection(websiteId);
          setGscConnection(seedConnection);
          return { data: seedConnection, isFromSeedData: true };
        }
        return { data: null, isFromSeedData: false };
      } finally {
        setGscLoading(false);
      }
    },
    enabled: !!organization?.id && !!websiteId,
    retry: false,
  });
}

export function useGscPerformanceWithSeedData(websiteId: string, startDate: string, endDate: string) {
  const organization = useAuthStore((s) => s.organization);
  const setGscPerformance = useSeoStore((s) => s.setGscPerformance);

  return useQuery({
    queryKey: [
      ...seoQueryKeys.gsc.performance(organization?.id || '', websiteId, { start: startDate, end: endDate }),
      'with-seed',
    ],
    queryFn: async (): Promise<SeedDataResult<GscPerformance>> => {
      if (!organization?.id) throw new Error('No organization');

      try {
        const performance = await gscApi.getPerformance(organization.id, websiteId, startDate, endDate);
        if (performance) {
          setGscPerformance(performance);
          return { data: performance, isFromSeedData: false };
        }
        throw new Error('No performance data');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedPerformance = seoSeedData.createGscPerformance();
          setGscPerformance(seedPerformance);
          return { data: seedPerformance, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!organization?.id && !!websiteId && !!startDate && !!endDate,
    staleTime: 300000,
  });
}

// ============================================
// GA4 Integration Hooks with Seed Data
// ============================================

export function useGa4ConnectionWithSeedData(websiteId: string) {
  const organization = useAuthStore((s) => s.organization);
  const setGa4Connection = useSeoStore((s) => s.setGa4Connection);
  const setGa4Loading = useSeoStore((s) => s.setGa4Loading);

  return useQuery({
    queryKey: [...seoQueryKeys.ga4.connection(organization?.id || '', websiteId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<Ga4Connection | null>> => {
      if (!organization?.id) throw new Error('No organization');
      setGa4Loading(true);

      try {
        const connection = await ga4Api.getConnection(organization.id, websiteId);
        if (connection) {
          setGa4Connection(connection);
          return { data: connection, isFromSeedData: false };
        }
        throw new Error('No connection');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedConnection = seoSeedData.createGa4Connection(websiteId);
          setGa4Connection(seedConnection);
          return { data: seedConnection, isFromSeedData: true };
        }
        return { data: null, isFromSeedData: false };
      } finally {
        setGa4Loading(false);
      }
    },
    enabled: !!organization?.id && !!websiteId,
    retry: false,
  });
}

export function useGa4TrafficWithSeedData(websiteId: string, startDate: string, endDate: string) {
  const organization = useAuthStore((s) => s.organization);
  const setGa4Traffic = useSeoStore((s) => s.setGa4Traffic);

  return useQuery({
    queryKey: [
      ...seoQueryKeys.ga4.traffic(organization?.id || '', websiteId, { start: startDate, end: endDate }),
      'with-seed',
    ],
    queryFn: async (): Promise<SeedDataResult<Ga4Traffic>> => {
      if (!organization?.id) throw new Error('No organization');

      try {
        const traffic = await ga4Api.getTraffic(organization.id, websiteId, startDate, endDate);
        if (traffic) {
          setGa4Traffic(traffic);
          return { data: traffic, isFromSeedData: false };
        }
        throw new Error('No traffic data');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedTraffic = seoSeedData.createGa4Traffic();
          setGa4Traffic(seedTraffic);
          return { data: seedTraffic, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!organization?.id && !!websiteId && !!startDate && !!endDate,
    staleTime: 300000,
  });
}

// ============================================
// Export all hooks
// ============================================

export const seoHooksWithSeedData = {
  useWebsiteWithSeedData,
  useSeoHealthWithSeedData,
  useSeoHealthHistoryWithSeedData,
  useSeoAuditsWithSeedData,
  useLatestAuditWithSeedData,
  useSeoIssuesWithSeedData,
  useLatestVitalsWithSeedData,
  useVitalsHistoryWithSeedData,
  useIndexStatusesWithSeedData,
  useIndexSummaryWithSeedData,
  useGscConnectionWithSeedData,
  useGscPerformanceWithSeedData,
  useGa4ConnectionWithSeedData,
  useGa4TrafficWithSeedData,
};
