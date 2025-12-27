/**
 * SEO Engine React Query Hooks - MOD-06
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
import type {
  SeoIssueSeverity,
  SeoIssueStatus,
  DeviceType,
  IndexState,
  StartAuditRequest,
  UpdateIssueStatusRequest,
  BulkUpdateIssuesRequest,
  MeasureVitalsRequest,
  GscOAuthRequest,
  GscOAuthCallbackRequest,
  SelectGscPropertyRequest,
} from '@/types/seo';

// ============================================
// Query Keys
// ============================================

export const seoQueryKeys = {
  health: {
    all: (orgId: string) => ['seo-health', orgId] as const,
    summary: (orgId: string, websiteId: string) => ['seo-health', orgId, websiteId, 'summary'] as const,
    history: (orgId: string, websiteId: string) => ['seo-health', orgId, websiteId, 'history'] as const,
    scores: (orgId: string, websiteId: string) => ['seo-health', orgId, websiteId, 'scores'] as const,
  },
  audits: {
    all: (orgId: string) => ['seo-audits', orgId] as const,
    list: (orgId: string, websiteId: string) => ['seo-audits', orgId, websiteId, 'list'] as const,
    detail: (orgId: string, auditId: string) => ['seo-audits', orgId, auditId] as const,
    latest: (orgId: string, websiteId: string) => ['seo-audits', orgId, websiteId, 'latest'] as const,
    crawlResults: (orgId: string, auditId: string) => ['seo-audits', orgId, auditId, 'crawl-results'] as const,
  },
  issues: {
    all: (orgId: string) => ['seo-issues', orgId] as const,
    list: (orgId: string, websiteId: string, filters?: Record<string, unknown>) =>
      ['seo-issues', orgId, websiteId, 'list', filters] as const,
    detail: (orgId: string, issueId: string) => ['seo-issues', orgId, issueId] as const,
    byCategory: (orgId: string, websiteId: string) => ['seo-issues', orgId, websiteId, 'by-category'] as const,
    autoFixable: (orgId: string, websiteId: string) => ['seo-issues', orgId, websiteId, 'auto-fixable'] as const,
  },
  vitals: {
    all: (orgId: string) => ['core-web-vitals', orgId] as const,
    latest: (orgId: string, websiteId: string) => ['core-web-vitals', orgId, websiteId, 'latest'] as const,
    history: (orgId: string, websiteId: string) => ['core-web-vitals', orgId, websiteId, 'history'] as const,
    average: (orgId: string, websiteId: string) => ['core-web-vitals', orgId, websiteId, 'average'] as const,
    forUrl: (orgId: string, websiteId: string, url: string) =>
      ['core-web-vitals', orgId, websiteId, 'url', url] as const,
  },
  indexStatus: {
    all: (orgId: string) => ['index-status', orgId] as const,
    list: (orgId: string, websiteId: string, filters?: Record<string, unknown>) =>
      ['index-status', orgId, websiteId, 'list', filters] as const,
    summary: (orgId: string, websiteId: string) => ['index-status', orgId, websiteId, 'summary'] as const,
    notIndexed: (orgId: string, websiteId: string) => ['index-status', orgId, websiteId, 'not-indexed'] as const,
    needingIndexing: (orgId: string, websiteId: string) =>
      ['index-status', orgId, websiteId, 'needing-indexing'] as const,
  },
  gsc: {
    all: (orgId: string) => ['gsc', orgId] as const,
    connection: (orgId: string, websiteId: string) => ['gsc', orgId, websiteId, 'connection'] as const,
    connections: (orgId: string) => ['gsc', orgId, 'connections'] as const,
    properties: (orgId: string, websiteId: string) => ['gsc', orgId, websiteId, 'properties'] as const,
    performance: (orgId: string, websiteId: string, dateRange: { start: string; end: string }) =>
      ['gsc', orgId, websiteId, 'performance', dateRange] as const,
  },
  ga4: {
    all: (orgId: string) => ['ga4', orgId] as const,
    connection: (orgId: string, websiteId: string) => ['ga4', orgId, websiteId, 'connection'] as const,
    connections: (orgId: string) => ['ga4', orgId, 'connections'] as const,
    properties: (orgId: string, websiteId: string) => ['ga4', orgId, websiteId, 'properties'] as const,
    traffic: (orgId: string, websiteId: string, dateRange: { start: string; end: string }) =>
      ['ga4', orgId, websiteId, 'traffic', dateRange] as const,
  },
};

// ============================================
// SEO Health Hooks
// ============================================

export function useSeoHealth(websiteId: string) {
  const organization = useAuthStore((s) => s.organization);
  const setSeoHealth = useSeoStore((s) => s.setSeoHealth);
  const setHealthLoading = useSeoStore((s) => s.setHealthLoading);
  const setHealthError = useSeoStore((s) => s.setHealthError);

  return useQuery({
    queryKey: seoQueryKeys.health.summary(organization?.id || '', websiteId),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      setHealthLoading(true);
      setHealthError(null);
      try {
        const health = await seoHealthApi.getHealth(organization.id, websiteId);
        setSeoHealth(health);
        return health;
      } catch (error) {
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

export function useSeoHealthHistory(websiteId: string, days?: number) {
  const organization = useAuthStore((s) => s.organization);
  const setHealthHistory = useSeoStore((s) => s.setHealthHistory);

  return useQuery({
    queryKey: seoQueryKeys.health.history(organization?.id || '', websiteId),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      const history = await seoHealthApi.getRecentHistory(organization.id, websiteId, days);
      setHealthHistory(history);
      return history;
    },
    enabled: !!organization?.id && !!websiteId,
    staleTime: 300000,
  });
}

export function useSeoScores(websiteId: string) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: seoQueryKeys.health.scores(organization?.id || '', websiteId),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return seoHealthApi.getScores(organization.id, websiteId);
    },
    enabled: !!organization?.id && !!websiteId,
    staleTime: 60000,
  });
}

// ============================================
// SEO Audit Hooks
// ============================================

export function useSeoAudits(websiteId: string, params?: { page?: number; size?: number }) {
  const organization = useAuthStore((s) => s.organization);
  const setAudits = useSeoStore((s) => s.setAudits);
  const setAuditsTotalCount = useSeoStore((s) => s.setAuditsTotalCount);
  const setAuditsLoading = useSeoStore((s) => s.setAuditsLoading);

  return useQuery({
    queryKey: seoQueryKeys.audits.list(organization?.id || '', websiteId),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      setAuditsLoading(true);
      try {
        const result = await seoAuditApi.getWebsiteAudits(organization.id, websiteId, params);
        setAudits(result.content);
        setAuditsTotalCount(result.totalElements);
        return result;
      } finally {
        setAuditsLoading(false);
      }
    },
    enabled: !!organization?.id && !!websiteId,
  });
}

export function useSeoAudit(auditId: string) {
  const organization = useAuthStore((s) => s.organization);
  const setCurrentAudit = useSeoStore((s) => s.setCurrentAudit);

  return useQuery({
    queryKey: seoQueryKeys.audits.detail(organization?.id || '', auditId),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      const audit = await seoAuditApi.getAudit(organization.id, auditId);
      setCurrentAudit(audit);
      return audit;
    },
    enabled: !!organization?.id && !!auditId,
  });
}

export function useLatestAudit(websiteId: string) {
  const organization = useAuthStore((s) => s.organization);
  const setCurrentAudit = useSeoStore((s) => s.setCurrentAudit);

  return useQuery({
    queryKey: seoQueryKeys.audits.latest(organization?.id || '', websiteId),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      const audit = await seoAuditApi.getLatestAudit(organization.id, websiteId);
      if (audit) setCurrentAudit(audit);
      return audit;
    },
    enabled: !!organization?.id && !!websiteId,
  });
}

export function useStartAudit() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const setAuditInProgress = useSeoStore((s) => s.setAuditInProgress);
  const addAudit = useSeoStore((s) => s.addAudit);

  return useMutation({
    mutationFn: async (data: StartAuditRequest) => {
      if (!organization?.id) throw new Error('No organization');
      setAuditInProgress(true);
      return seoAuditApi.startAudit(organization.id, data);
    },
    onSuccess: (audit) => {
      addAudit(audit);
      queryClient.invalidateQueries({ queryKey: seoQueryKeys.audits.all(organization?.id || '') });
      toast.success('SEO audit started');
    },
    onError: () => {
      setAuditInProgress(false);
      toast.error('Failed to start audit');
    },
  });
}

export function useAuditStatus(auditId: string | null) {
  const organization = useAuthStore((s) => s.organization);
  const updateAudit = useSeoStore((s) => s.updateAudit);
  const setAuditInProgress = useSeoStore((s) => s.setAuditInProgress);
  const queryClient = useQueryClient();

  return useQuery({
    queryKey: seoQueryKeys.audits.detail(organization?.id || '', auditId || ''),
    queryFn: async () => {
      if (!organization?.id || !auditId) throw new Error('No organization or audit');
      const audit = await seoAuditApi.getAudit(organization.id, auditId);
      updateAudit(audit);

      if (audit.status === 'COMPLETED' || audit.status === 'FAILED') {
        setAuditInProgress(false);
        queryClient.invalidateQueries({ queryKey: seoQueryKeys.health.all(organization?.id || '') });
        queryClient.invalidateQueries({ queryKey: seoQueryKeys.issues.all(organization?.id || '') });
        if (audit.status === 'COMPLETED') {
          toast.success('SEO audit completed');
        } else {
          toast.error('SEO audit failed');
        }
      }

      return audit;
    },
    enabled: !!organization?.id && !!auditId,
    refetchInterval: (query) => {
      const data = query.state?.data;
      if (data?.status === 'PENDING' || data?.status === 'IN_PROGRESS') {
        return 3000;
      }
      return false;
    },
  });
}

export function useCrawlResults(auditId: string) {
  const organization = useAuthStore((s) => s.organization);
  const setCrawlResults = useSeoStore((s) => s.setCrawlResults);
  const setCrawlResultsLoading = useSeoStore((s) => s.setCrawlResultsLoading);

  return useQuery({
    queryKey: seoQueryKeys.audits.crawlResults(organization?.id || '', auditId),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      setCrawlResultsLoading(true);
      try {
        const result = await seoAuditApi.getCrawlResults(organization.id, auditId);
        setCrawlResults(result);
        return result;
      } finally {
        setCrawlResultsLoading(false);
      }
    },
    enabled: !!organization?.id && !!auditId,
  });
}

// ============================================
// SEO Issues Hooks
// ============================================

export function useSeoIssues(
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
    queryKey: seoQueryKeys.issues.list(organization?.id || '', websiteId, params),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      setIssuesLoading(true);
      try {
        const result = await seoIssueApi.getIssues(organization.id, websiteId, params);
        setIssues(result.content);
        setIssuesTotalCount(result.totalElements);
        return result;
      } finally {
        setIssuesLoading(false);
      }
    },
    enabled: !!organization?.id && !!websiteId,
  });
}

export function useSeoIssue(issueId: string) {
  const organization = useAuthStore((s) => s.organization);
  const setSelectedIssue = useSeoStore((s) => s.setSelectedIssue);

  return useQuery({
    queryKey: seoQueryKeys.issues.detail(organization?.id || '', issueId),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      const issue = await seoIssueApi.getIssue(organization.id, issueId);
      setSelectedIssue(issue);
      return issue;
    },
    enabled: !!organization?.id && !!issueId,
  });
}

export function useIssuesByCategory(websiteId: string) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: seoQueryKeys.issues.byCategory(organization?.id || '', websiteId),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return seoIssueApi.getStatsByCategory(organization.id, websiteId);
    },
    enabled: !!organization?.id && !!websiteId,
  });
}

export function useAutoFixableIssues(websiteId: string) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: seoQueryKeys.issues.autoFixable(organization?.id || '', websiteId),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return seoIssueApi.getAutoFixableIssues(organization.id, websiteId);
    },
    enabled: !!organization?.id && !!websiteId,
  });
}

export function useUpdateIssueStatus() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const updateIssue = useSeoStore((s) => s.updateIssue);

  return useMutation({
    mutationFn: async ({ issueId, data }: { issueId: string; data: UpdateIssueStatusRequest }) => {
      if (!organization?.id) throw new Error('No organization');
      return seoIssueApi.updateStatus(organization.id, issueId, data);
    },
    onSuccess: (issue) => {
      updateIssue(issue);
      queryClient.invalidateQueries({ queryKey: seoQueryKeys.issues.all(organization?.id || '') });
      queryClient.invalidateQueries({ queryKey: seoQueryKeys.health.all(organization?.id || '') });
      toast.success('Issue status updated');
    },
    onError: () => {
      toast.error('Failed to update issue status');
    },
  });
}

export function useBulkUpdateIssues() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const clearIssueSelection = useSeoStore((s) => s.clearIssueSelection);

  return useMutation({
    mutationFn: async (data: BulkUpdateIssuesRequest) => {
      if (!organization?.id) throw new Error('No organization');
      return seoIssueApi.bulkUpdate(organization.id, data);
    },
    onSuccess: (result) => {
      clearIssueSelection();
      queryClient.invalidateQueries({ queryKey: seoQueryKeys.issues.all(organization?.id || '') });
      queryClient.invalidateQueries({ queryKey: seoQueryKeys.health.all(organization?.id || '') });
      toast.success(`${result.updated} issues updated`);
    },
    onError: () => {
      toast.error('Failed to update issues');
    },
  });
}

export function useAutoFixIssues() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (websiteId: string) => {
      if (!organization?.id) throw new Error('No organization');
      return seoIssueApi.autoFix(organization.id, websiteId);
    },
    onSuccess: (result) => {
      queryClient.invalidateQueries({ queryKey: seoQueryKeys.issues.all(organization?.id || '') });
      queryClient.invalidateQueries({ queryKey: seoQueryKeys.health.all(organization?.id || '') });
      toast.success(`${result.length} issues auto-fixed`);
    },
    onError: () => {
      toast.error('Failed to auto-fix issues');
    },
  });
}

// ============================================
// Core Web Vitals Hooks
// ============================================

export function useLatestVitals(websiteId: string, deviceType?: DeviceType) {
  const organization = useAuthStore((s) => s.organization);
  const setVitals = useSeoStore((s) => s.setVitals);
  const setVitalsLoading = useSeoStore((s) => s.setVitalsLoading);

  return useQuery({
    queryKey: seoQueryKeys.vitals.latest(organization?.id || '', websiteId),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      setVitalsLoading(true);
      try {
        const vitals = await coreWebVitalsApi.getLatest(organization.id, websiteId, deviceType);
        if (vitals) setVitals(vitals);
        return vitals;
      } finally {
        setVitalsLoading(false);
      }
    },
    enabled: !!organization?.id && !!websiteId,
    staleTime: 120000,
  });
}

export function useVitalsHistory(websiteId: string, deviceType?: DeviceType, days?: number) {
  const organization = useAuthStore((s) => s.organization);
  const setVitalsHistory = useSeoStore((s) => s.setVitalsHistory);

  return useQuery({
    queryKey: seoQueryKeys.vitals.history(organization?.id || '', websiteId),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      const history = await coreWebVitalsApi.getHistory(organization.id, websiteId, deviceType, days);
      setVitalsHistory(history);
      return history;
    },
    enabled: !!organization?.id && !!websiteId,
    staleTime: 120000,
  });
}

export function useAverageVitals(websiteId: string, deviceType?: DeviceType, days?: number) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: seoQueryKeys.vitals.average(organization?.id || '', websiteId),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return coreWebVitalsApi.getAverage(organization.id, websiteId, deviceType, days);
    },
    enabled: !!organization?.id && !!websiteId,
    staleTime: 120000,
  });
}

export function useMeasureVitals() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const setVitals = useSeoStore((s) => s.setVitals);

  return useMutation({
    mutationFn: async (data: MeasureVitalsRequest) => {
      if (!organization?.id) throw new Error('No organization');
      return coreWebVitalsApi.measure(organization.id, data);
    },
    onSuccess: (vitals) => {
      setVitals(vitals);
      queryClient.invalidateQueries({ queryKey: seoQueryKeys.vitals.all(organization?.id || '') });
      toast.success('Core Web Vitals measured');
    },
    onError: () => {
      toast.error('Failed to measure Core Web Vitals');
    },
  });
}

export function useMeasureAllVitals() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (websiteId: string) => {
      if (!organization?.id) throw new Error('No organization');
      return coreWebVitalsApi.measureAll(organization.id, websiteId);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: seoQueryKeys.vitals.all(organization?.id || '') });
      toast.success('Measuring Core Web Vitals for all pages');
    },
    onError: () => {
      toast.error('Failed to start measurement');
    },
  });
}

// ============================================
// Index Status Hooks
// ============================================

export function useIndexStatuses(
  websiteId: string,
  params?: { page?: number; size?: number; state?: IndexState }
) {
  const organization = useAuthStore((s) => s.organization);
  const setIndexStatuses = useSeoStore((s) => s.setIndexStatuses);
  const setIndexStatusTotalCount = useSeoStore((s) => s.setIndexStatusTotalCount);
  const setIndexStatusLoading = useSeoStore((s) => s.setIndexStatusLoading);

  return useQuery({
    queryKey: seoQueryKeys.indexStatus.list(organization?.id || '', websiteId, params),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      setIndexStatusLoading(true);
      try {
        const result = await indexStatusApi.getStatuses(organization.id, websiteId, params);
        setIndexStatuses(result.content);
        setIndexStatusTotalCount(result.totalElements);
        return result;
      } finally {
        setIndexStatusLoading(false);
      }
    },
    enabled: !!organization?.id && !!websiteId,
  });
}

type IndexSummary = {
  totalPages: number;
  indexedPages: number;
  notIndexedPages: number;
  indexRate: number;
};

export function useIndexSummary(websiteId: string) {
  const organization = useAuthStore((s) => s.organization);
  const setIndexSummary = useSeoStore((s) => s.setIndexSummary);

  return useQuery({
    queryKey: seoQueryKeys.indexStatus.summary(organization?.id || '', websiteId),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      const summary = await indexStatusApi.getSummary(organization.id, websiteId) as IndexSummary;
      setIndexSummary(summary);
      return summary;
    },
    enabled: !!organization?.id && !!websiteId,
    staleTime: 60000,
  });
}

export function useNotIndexedPages(websiteId: string) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: seoQueryKeys.indexStatus.notIndexed(organization?.id || '', websiteId),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return indexStatusApi.getNotIndexed(organization.id, websiteId);
    },
    enabled: !!organization?.id && !!websiteId,
  });
}

export function usePagesNeedingIndexing(websiteId: string, limit?: number) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: seoQueryKeys.indexStatus.needingIndexing(organization?.id || '', websiteId),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return indexStatusApi.getNeedingIndexing(organization.id, websiteId, limit);
    },
    enabled: !!organization?.id && !!websiteId,
  });
}

export function useRequestIndexing() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async ({ websiteId, urls }: { websiteId: string; urls: string[] }) => {
      if (!organization?.id) throw new Error('No organization');
      return indexStatusApi.requestIndexing(organization.id, websiteId, { urls });
    },
    onSuccess: (result) => {
      queryClient.invalidateQueries({ queryKey: seoQueryKeys.indexStatus.all(organization?.id || '') });
      toast.success(`Indexing requested for ${result.requested} URLs`);
    },
    onError: () => {
      toast.error('Failed to request indexing');
    },
  });
}

export function useSyncIndexStatus() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (websiteId: string) => {
      if (!organization?.id) throw new Error('No organization');
      return indexStatusApi.sync(organization.id, websiteId);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: seoQueryKeys.indexStatus.all(organization?.id || '') });
      toast.success('Index status synced');
    },
    onError: () => {
      toast.error('Failed to sync index status');
    },
  });
}

export function useInitializeIndexStatuses() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (websiteId: string) => {
      if (!organization?.id) throw new Error('No organization');
      return indexStatusApi.initialize(organization.id, websiteId);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: seoQueryKeys.indexStatus.all(organization?.id || '') });
      toast.success('Index status initialization started');
    },
    onError: () => {
      toast.error('Failed to initialize index statuses');
    },
  });
}

// ============================================
// GSC Integration Hooks
// ============================================

export function useGscConnection(websiteId: string) {
  const organization = useAuthStore((s) => s.organization);
  const setGscConnection = useSeoStore((s) => s.setGscConnection);
  const setGscLoading = useSeoStore((s) => s.setGscLoading);

  return useQuery({
    queryKey: seoQueryKeys.gsc.connection(organization?.id || '', websiteId),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      setGscLoading(true);
      try {
        const connection = await gscApi.getConnection(organization.id, websiteId);
        setGscConnection(connection);
        return connection;
      } finally {
        setGscLoading(false);
      }
    },
    enabled: !!organization?.id && !!websiteId,
    retry: false,
  });
}

export function useGscConnections() {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: seoQueryKeys.gsc.connections(organization?.id || ''),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return gscApi.getConnections(organization.id);
    },
    enabled: !!organization?.id,
  });
}

export function useGscProperties(websiteId: string) {
  const organization = useAuthStore((s) => s.organization);
  const setGscProperties = useSeoStore((s) => s.setGscProperties);

  return useQuery({
    queryKey: seoQueryKeys.gsc.properties(organization?.id || '', websiteId),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      const properties = await gscApi.getProperties(organization.id, websiteId);
      setGscProperties(properties);
      return properties;
    },
    enabled: !!organization?.id && !!websiteId,
  });
}

export function useGscPerformance(websiteId: string, startDate: string, endDate: string) {
  const organization = useAuthStore((s) => s.organization);
  const setGscPerformance = useSeoStore((s) => s.setGscPerformance);

  return useQuery({
    queryKey: seoQueryKeys.gsc.performance(organization?.id || '', websiteId, { start: startDate, end: endDate }),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      const performance = await gscApi.getPerformance(organization.id, websiteId, startDate, endDate);
      setGscPerformance(performance);
      return performance;
    },
    enabled: !!organization?.id && !!websiteId && !!startDate && !!endDate,
    staleTime: 300000,
  });
}

export function useGenerateGscOAuthUrl() {
  const organization = useAuthStore((s) => s.organization);
  const setGscConnecting = useSeoStore((s) => s.setGscConnecting);

  return useMutation({
    mutationFn: async (data: GscOAuthRequest) => {
      if (!organization?.id) throw new Error('No organization');
      setGscConnecting(true);
      return gscApi.generateOAuthUrl(organization.id, data);
    },
    onError: () => {
      setGscConnecting(false);
      toast.error('Failed to generate OAuth URL');
    },
  });
}

export function useHandleGscOAuthCallback() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const setGscConnection = useSeoStore((s) => s.setGscConnection);
  const setGscConnecting = useSeoStore((s) => s.setGscConnecting);

  return useMutation({
    mutationFn: async (data: GscOAuthCallbackRequest) => {
      if (!organization?.id) throw new Error('No organization');
      return gscApi.handleCallback(organization.id, data);
    },
    onSuccess: (connection) => {
      setGscConnection(connection);
      setGscConnecting(false);
      queryClient.invalidateQueries({ queryKey: seoQueryKeys.gsc.all(organization?.id || '') });
      toast.success('Google Search Console connected');
    },
    onError: () => {
      setGscConnecting(false);
      toast.error('Failed to connect Google Search Console');
    },
  });
}

export function useSelectGscProperty() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const setGscConnection = useSeoStore((s) => s.setGscConnection);

  return useMutation({
    mutationFn: async ({ websiteId, data }: { websiteId: string; data: SelectGscPropertyRequest }) => {
      if (!organization?.id) throw new Error('No organization');
      return gscApi.selectProperty(organization.id, websiteId, data);
    },
    onSuccess: (connection) => {
      setGscConnection(connection);
      queryClient.invalidateQueries({ queryKey: seoQueryKeys.gsc.all(organization?.id || '') });
      toast.success('GSC property selected');
    },
    onError: () => {
      toast.error('Failed to select property');
    },
  });
}

export function useDisconnectGsc() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const setGscConnection = useSeoStore((s) => s.setGscConnection);

  return useMutation({
    mutationFn: async (websiteId: string) => {
      if (!organization?.id) throw new Error('No organization');
      return gscApi.disconnect(organization.id, websiteId);
    },
    onSuccess: () => {
      setGscConnection(null);
      queryClient.invalidateQueries({ queryKey: seoQueryKeys.gsc.all(organization?.id || '') });
      toast.success('Google Search Console disconnected');
    },
    onError: () => {
      toast.error('Failed to disconnect');
    },
  });
}

export function useSyncGscData() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (websiteId: string) => {
      if (!organization?.id) throw new Error('No organization');
      return gscApi.sync(organization.id, websiteId);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: seoQueryKeys.gsc.all(organization?.id || '') });
      toast.success('GSC data synced');
    },
    onError: () => {
      toast.error('Failed to sync GSC data');
    },
  });
}

// ============================================
// GA4 Integration Hooks
// ============================================

export function useGa4Connection(websiteId: string) {
  const organization = useAuthStore((s) => s.organization);
  const setGa4Connection = useSeoStore((s) => s.setGa4Connection);
  const setGa4Loading = useSeoStore((s) => s.setGa4Loading);

  return useQuery({
    queryKey: seoQueryKeys.ga4.connection(organization?.id || '', websiteId),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      setGa4Loading(true);
      try {
        const connection = await ga4Api.getConnection(organization.id, websiteId);
        setGa4Connection(connection);
        return connection;
      } finally {
        setGa4Loading(false);
      }
    },
    enabled: !!organization?.id && !!websiteId,
    retry: false,
  });
}

export function useGa4Connections() {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: seoQueryKeys.ga4.connections(organization?.id || ''),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return ga4Api.getConnections(organization.id);
    },
    enabled: !!organization?.id,
  });
}

export function useGa4Properties(websiteId: string) {
  const organization = useAuthStore((s) => s.organization);
  const setGa4Properties = useSeoStore((s) => s.setGa4Properties);

  return useQuery({
    queryKey: seoQueryKeys.ga4.properties(organization?.id || '', websiteId),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      const properties = await ga4Api.getProperties(organization.id, websiteId);
      setGa4Properties(properties);
      return properties;
    },
    enabled: !!organization?.id && !!websiteId,
  });
}

export function useGa4Traffic(websiteId: string, startDate: string, endDate: string) {
  const organization = useAuthStore((s) => s.organization);
  const setGa4Traffic = useSeoStore((s) => s.setGa4Traffic);

  return useQuery({
    queryKey: seoQueryKeys.ga4.traffic(organization?.id || '', websiteId, { start: startDate, end: endDate }),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      const traffic = await ga4Api.getTraffic(organization.id, websiteId, startDate, endDate);
      setGa4Traffic(traffic);
      return traffic;
    },
    enabled: !!organization?.id && !!websiteId && !!startDate && !!endDate,
    staleTime: 300000,
  });
}

export function useGenerateGa4OAuthUrl() {
  const organization = useAuthStore((s) => s.organization);
  const setGa4Connecting = useSeoStore((s) => s.setGa4Connecting);

  return useMutation({
    mutationFn: async (data: GscOAuthRequest) => {
      if (!organization?.id) throw new Error('No organization');
      setGa4Connecting(true);
      return ga4Api.generateOAuthUrl(organization.id, data);
    },
    onError: () => {
      setGa4Connecting(false);
      toast.error('Failed to generate OAuth URL');
    },
  });
}

export function useHandleGa4OAuthCallback() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const setGa4Connection = useSeoStore((s) => s.setGa4Connection);
  const setGa4Connecting = useSeoStore((s) => s.setGa4Connecting);

  return useMutation({
    mutationFn: async (data: GscOAuthCallbackRequest) => {
      if (!organization?.id) throw new Error('No organization');
      return ga4Api.handleCallback(organization.id, data);
    },
    onSuccess: (connection) => {
      setGa4Connection(connection);
      setGa4Connecting(false);
      queryClient.invalidateQueries({ queryKey: seoQueryKeys.ga4.all(organization?.id || '') });
      toast.success('Google Analytics 4 connected');
    },
    onError: () => {
      setGa4Connecting(false);
      toast.error('Failed to connect Google Analytics 4');
    },
  });
}

export function useSelectGa4Property() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const setGa4Connection = useSeoStore((s) => s.setGa4Connection);

  return useMutation({
    mutationFn: async ({
      websiteId,
      propertyId,
      propertyName,
    }: {
      websiteId: string;
      propertyId: string;
      propertyName?: string;
    }) => {
      if (!organization?.id) throw new Error('No organization');
      return ga4Api.selectProperty(organization.id, websiteId, propertyId, propertyName);
    },
    onSuccess: (connection) => {
      setGa4Connection(connection);
      queryClient.invalidateQueries({ queryKey: seoQueryKeys.ga4.all(organization?.id || '') });
      toast.success('GA4 property selected');
    },
    onError: () => {
      toast.error('Failed to select property');
    },
  });
}

export function useDisconnectGa4() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const setGa4Connection = useSeoStore((s) => s.setGa4Connection);

  return useMutation({
    mutationFn: async (websiteId: string) => {
      if (!organization?.id) throw new Error('No organization');
      return ga4Api.disconnect(organization.id, websiteId);
    },
    onSuccess: () => {
      setGa4Connection(null);
      queryClient.invalidateQueries({ queryKey: seoQueryKeys.ga4.all(organization?.id || '') });
      toast.success('Google Analytics 4 disconnected');
    },
    onError: () => {
      toast.error('Failed to disconnect');
    },
  });
}

export function useSyncGa4Data() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (websiteId: string) => {
      if (!organization?.id) throw new Error('No organization');
      return ga4Api.sync(organization.id, websiteId);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: seoQueryKeys.ga4.all(organization?.id || '') });
      toast.success('GA4 data synced');
    },
    onError: () => {
      toast.error('Failed to sync GA4 data');
    },
  });
}
