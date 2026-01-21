/**
 * Unified Sites Hooks
 *
 * React Query hooks for the unified sites experience.
 */
'use client';

import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useAuthStore } from '@/stores/authStore';
import {
  unifiedSitesApi,
  externalSitesApi,
  cmsConnectionApi,
  externalSeoApi,
  extendedSocialApi,
  influencerApi,
  embedFormsApi,
  externalLeadsApi,
  CreateEmbedFormRequest,
} from '@/lib/api/unified-sites';
import type {
  UnifiedSite,
  SiteSelectorData,
  ExternalSite,
  CreateExternalSiteRequest,
  ConnectWordPressCmsRequest,
  ConnectOAuthCmsRequest,
  HostingType,
  PlatformType,
  ExternalSeoAudit,
  ExternalSeoIssue,
  ExtendedSocialAccount,
  InfluencerProfile,
  HashtagResearch,
  TrendingTopic,
  ContentIdea,
  EmbedForm,
  ExternalLead,
} from '@/types/unified-sites';

// ============================================
// Query Keys
// ============================================

export const unifiedSitesKeys = {
  all: ['unified-sites'] as const,
  lists: () => [...unifiedSitesKeys.all, 'list'] as const,
  list: (filters: Record<string, unknown>) =>
    [...unifiedSitesKeys.lists(), filters] as const,
  selector: () => [...unifiedSitesKeys.all, 'selector'] as const,
  summary: () => [...unifiedSitesKeys.all, 'summary'] as const,
  details: () => [...unifiedSitesKeys.all, 'detail'] as const,
  detail: (id: string) => [...unifiedSitesKeys.details(), id] as const,
};

export const externalSitesKeys = {
  all: ['external-sites'] as const,
  lists: () => [...externalSitesKeys.all, 'list'] as const,
  list: (filters: Record<string, unknown>) =>
    [...externalSitesKeys.lists(), filters] as const,
  details: () => [...externalSitesKeys.all, 'detail'] as const,
  detail: (id: string) => [...externalSitesKeys.details(), id] as const,
  cms: (siteId: string) => [...externalSitesKeys.all, 'cms', siteId] as const,
};

export const externalSeoKeys = {
  all: ['external-seo'] as const,
  audits: (siteId: string) => [...externalSeoKeys.all, 'audits', siteId] as const,
  audit: (siteId: string, auditId: string) =>
    [...externalSeoKeys.all, 'audit', siteId, auditId] as const,
  latestAudit: (siteId: string) =>
    [...externalSeoKeys.all, 'latest-audit', siteId] as const,
  issues: (siteId: string, filters?: Record<string, unknown>) =>
    [...externalSeoKeys.all, 'issues', siteId, filters] as const,
  healthHistory: (siteId: string) =>
    [...externalSeoKeys.all, 'health-history', siteId] as const,
};

export const socialKeys = {
  all: ['social'] as const,
  extended: () => [...socialKeys.all, 'extended'] as const,
  accounts: () => [...socialKeys.extended(), 'accounts'] as const,
  account: (id: string) => [...socialKeys.extended(), 'account', id] as const,
};

export const influencerKeys = {
  all: ['influencer'] as const,
  profile: () => [...influencerKeys.all, 'profile'] as const,
  hashtags: (filters?: Record<string, unknown>) =>
    [...influencerKeys.all, 'hashtags', filters] as const,
  trending: (filters?: Record<string, unknown>) =>
    [...influencerKeys.all, 'trending', filters] as const,
  ideas: (filters?: Record<string, unknown>) =>
    [...influencerKeys.all, 'ideas', filters] as const,
  analytics: (filters?: Record<string, unknown>) =>
    [...influencerKeys.all, 'analytics', filters] as const,
  recommendations: () => [...influencerKeys.all, 'recommendations'] as const,
};

export const embedFormsKeys = {
  all: ['embed-forms'] as const,
  lists: () => [...embedFormsKeys.all, 'list'] as const,
  list: (filters?: Record<string, unknown>) =>
    [...embedFormsKeys.lists(), filters] as const,
  details: () => [...embedFormsKeys.all, 'detail'] as const,
  detail: (id: string) => [...embedFormsKeys.details(), id] as const,
  embedCode: (id: string) => [...embedFormsKeys.all, 'embed-code', id] as const,
  submissions: (id: string, filters?: Record<string, unknown>) =>
    [...embedFormsKeys.all, 'submissions', id, filters] as const,
};

export const externalLeadsKeys = {
  all: ['external-leads'] as const,
  lists: () => [...externalLeadsKeys.all, 'list'] as const,
  list: (siteId: string, filters?: Record<string, unknown>) =>
    [...externalLeadsKeys.lists(), siteId, filters] as const,
  details: () => [...externalLeadsKeys.all, 'detail'] as const,
  detail: (siteId: string, leadId: string) =>
    [...externalLeadsKeys.details(), siteId, leadId] as const,
};

// ============================================
// Unified Sites Hooks
// ============================================

/**
 * Hook to get all sites (both Growlyt and External)
 */
export function useUnifiedSites(params?: {
  hostingType?: HostingType | 'ALL';
  search?: string;
  page?: number;
  size?: number;
}) {
  const { user, organization } = useAuthStore();
  const orgId = user?.organizationId || organization?.id;

  return useQuery({
    queryKey: unifiedSitesKeys.list({ orgId, ...params }),
    queryFn: () => unifiedSitesApi.list(orgId!, params),
    enabled: !!orgId,
    staleTime: 30 * 1000, // 30 seconds
  });
}

/**
 * Hook to get single site by ID
 */
export function useUnifiedSite(siteId: string | undefined | null) {
  const { user, organization } = useAuthStore();
  const orgId = user?.organizationId || organization?.id;

  return useQuery({
    queryKey: unifiedSitesKeys.detail(siteId || ''),
    queryFn: () => unifiedSitesApi.get(orgId!, siteId!),
    enabled: !!orgId && !!siteId,
    staleTime: 60 * 1000, // 1 minute
  });
}

/**
 * Hook to get site selector dropdown data
 */
export function useSiteSelectorData() {
  const { user, organization } = useAuthStore();
  const orgId = user?.organizationId || organization?.id;

  return useQuery({
    queryKey: unifiedSitesKeys.selector(),
    queryFn: () => unifiedSitesApi.getSelectorData(orgId!),
    enabled: !!orgId,
    staleTime: 60 * 1000, // 1 minute
  });
}

/**
 * Hook to get site summary counts
 */
export function useSitesSummary() {
  const { user, organization } = useAuthStore();
  const orgId = user?.organizationId || organization?.id;

  return useQuery({
    queryKey: unifiedSitesKeys.summary(),
    queryFn: () => unifiedSitesApi.getSummary(orgId!),
    enabled: !!orgId,
    staleTime: 30 * 1000,
  });
}

// ============================================
// External Sites Hooks
// ============================================

/**
 * Hook to get external sites
 */
export function useExternalSites(params?: { page?: number; size?: number }) {
  const { user, organization } = useAuthStore();
  const orgId = user?.organizationId || organization?.id;

  return useQuery({
    queryKey: externalSitesKeys.list({ orgId, ...params }),
    queryFn: () => externalSitesApi.list(orgId!, params),
    enabled: !!orgId,
  });
}

/**
 * Hook to get single external site
 */
export function useExternalSite(siteId: string | undefined | null) {
  const { user, organization } = useAuthStore();
  const orgId = user?.organizationId || organization?.id;

  return useQuery({
    queryKey: externalSitesKeys.detail(siteId || ''),
    queryFn: () => externalSitesApi.get(orgId!, siteId!),
    enabled: !!orgId && !!siteId,
  });
}

/**
 * Hook to create external site
 */
export function useCreateExternalSite() {
  const queryClient = useQueryClient();
  const { user, organization } = useAuthStore();
  const orgId = user?.organizationId || organization?.id;

  return useMutation({
    mutationFn: (data: CreateExternalSiteRequest) =>
      externalSitesApi.create(orgId!, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: unifiedSitesKeys.all });
      queryClient.invalidateQueries({ queryKey: externalSitesKeys.all });
    },
  });
}

/**
 * Hook to update external site
 */
export function useUpdateExternalSite(siteId: string) {
  const queryClient = useQueryClient();
  const { user, organization } = useAuthStore();
  const orgId = user?.organizationId || organization?.id;

  return useMutation({
    mutationFn: (data: Partial<CreateExternalSiteRequest>) =>
      externalSitesApi.update(orgId!, siteId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: unifiedSitesKeys.all });
      queryClient.invalidateQueries({ queryKey: externalSitesKeys.detail(siteId) });
    },
  });
}

/**
 * Hook to delete external site
 */
export function useDeleteExternalSite() {
  const queryClient = useQueryClient();
  const { user, organization } = useAuthStore();
  const orgId = user?.organizationId || organization?.id;

  return useMutation({
    mutationFn: (siteId: string) => externalSitesApi.delete(orgId!, siteId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: unifiedSitesKeys.all });
      queryClient.invalidateQueries({ queryKey: externalSitesKeys.all });
    },
  });
}

/**
 * Hook to detect CMS
 */
export function useDetectCms(siteId: string) {
  const { user, organization } = useAuthStore();
  const orgId = user?.organizationId || organization?.id;

  return useMutation({
    mutationFn: () => externalSitesApi.detectCms(orgId!, siteId),
  });
}

// ============================================
// CMS Connection Hooks
// ============================================

/**
 * Hook to get CMS connection status
 */
export function useCmsConnection(siteId: string | undefined | null) {
  const { user, organization } = useAuthStore();
  const orgId = user?.organizationId || organization?.id;

  return useQuery({
    queryKey: externalSitesKeys.cms(siteId || ''),
    queryFn: () => cmsConnectionApi.get(orgId!, siteId!),
    enabled: !!orgId && !!siteId,
    retry: false, // Don't retry if not connected
  });
}

/**
 * Hook to connect CMS with credentials
 */
export function useConnectCmsCredentials(siteId: string) {
  const queryClient = useQueryClient();
  const { user, organization } = useAuthStore();
  const orgId = user?.organizationId || organization?.id;

  return useMutation({
    mutationFn: (data: ConnectWordPressCmsRequest) =>
      cmsConnectionApi.connectWithCredentials(orgId!, siteId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: externalSitesKeys.cms(siteId) });
      queryClient.invalidateQueries({ queryKey: externalSitesKeys.detail(siteId) });
      queryClient.invalidateQueries({ queryKey: unifiedSitesKeys.all });
    },
  });
}

/**
 * Hook to initiate OAuth connection
 */
export function useInitiateOAuthCms(siteId: string) {
  const { user, organization } = useAuthStore();
  const orgId = user?.organizationId || organization?.id;

  return useMutation({
    mutationFn: (data: ConnectOAuthCmsRequest) =>
      cmsConnectionApi.initiateOAuth(orgId!, siteId, data),
  });
}

/**
 * Hook to disconnect CMS
 */
export function useDisconnectCms(siteId: string) {
  const queryClient = useQueryClient();
  const { user, organization } = useAuthStore();
  const orgId = user?.organizationId || organization?.id;

  return useMutation({
    mutationFn: () => cmsConnectionApi.disconnect(orgId!, siteId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: externalSitesKeys.cms(siteId) });
      queryClient.invalidateQueries({ queryKey: externalSitesKeys.detail(siteId) });
      queryClient.invalidateQueries({ queryKey: unifiedSitesKeys.all });
    },
  });
}

/**
 * Hook to verify CMS connection
 */
export function useVerifyCmsConnection(siteId: string) {
  const queryClient = useQueryClient();
  const { user, organization } = useAuthStore();
  const orgId = user?.organizationId || organization?.id;

  return useMutation({
    mutationFn: () => cmsConnectionApi.verify(orgId!, siteId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: externalSitesKeys.cms(siteId) });
    },
  });
}

// ============================================
// External SEO Hooks
// ============================================

/**
 * Hook to get SEO audits for external site
 */
export function useExternalSeoAudits(
  siteId: string | undefined | null,
  params?: { page?: number; size?: number }
) {
  const { user, organization } = useAuthStore();
  const orgId = user?.organizationId || organization?.id;

  return useQuery({
    queryKey: externalSeoKeys.audits(siteId || ''),
    queryFn: () => externalSeoApi.listAudits(orgId!, siteId!, params),
    enabled: !!orgId && !!siteId,
  });
}

/**
 * Hook to get latest SEO audit
 */
export function useLatestExternalSeoAudit(siteId: string | undefined | null) {
  const { user, organization } = useAuthStore();
  const orgId = user?.organizationId || organization?.id;

  return useQuery({
    queryKey: externalSeoKeys.latestAudit(siteId || ''),
    queryFn: () => externalSeoApi.getLatestAudit(orgId!, siteId!),
    enabled: !!orgId && !!siteId,
    retry: false,
  });
}

/**
 * Hook to start SEO audit
 */
export function useStartExternalSeoAudit(siteId: string) {
  const queryClient = useQueryClient();
  const { user, organization } = useAuthStore();
  const orgId = user?.organizationId || organization?.id;

  return useMutation({
    mutationFn: (options?: { auditType?: 'FULL' | 'QUICK'; maxPages?: number }) =>
      externalSeoApi.startAudit(orgId!, siteId, options),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: externalSeoKeys.audits(siteId) });
      queryClient.invalidateQueries({ queryKey: externalSeoKeys.latestAudit(siteId) });
    },
  });
}

/**
 * Hook to cancel an in-progress SEO audit
 */
export function useCancelExternalSeoAudit(siteId: string) {
  const queryClient = useQueryClient();
  const { user, organization } = useAuthStore();
  const orgId = user?.organizationId || organization?.id;

  return useMutation({
    mutationFn: (auditId: string) =>
      externalSeoApi.cancelAudit(orgId!, siteId, auditId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: externalSeoKeys.audits(siteId) });
      queryClient.invalidateQueries({ queryKey: externalSeoKeys.latestAudit(siteId) });
    },
  });
}

/**
 * Hook to get SEO issues
 */
export function useExternalSeoIssues(
  siteId: string | undefined | null,
  params?: { severity?: string; status?: string; page?: number; size?: number }
) {
  const { user, organization } = useAuthStore();
  const orgId = user?.organizationId || organization?.id;

  return useQuery({
    queryKey: externalSeoKeys.issues(siteId || '', params),
    queryFn: () => externalSeoApi.listIssues(orgId!, siteId!, params),
    enabled: !!orgId && !!siteId,
  });
}

/**
 * Hook to get health score history
 */
export function useExternalSeoHealthHistory(
  siteId: string | undefined | null,
  params?: { days?: number }
) {
  const { user, organization } = useAuthStore();
  const orgId = user?.organizationId || organization?.id;

  return useQuery({
    queryKey: externalSeoKeys.healthHistory(siteId || ''),
    queryFn: () => externalSeoApi.getHealthHistory(orgId!, siteId!, params),
    enabled: !!orgId && !!siteId,
  });
}

// ============================================
// Extended Social Hooks
// ============================================

/**
 * Hook to get extended social accounts
 */
export function useExtendedSocialAccounts() {
  const { user, organization } = useAuthStore();
  const orgId = user?.organizationId || organization?.id;

  return useQuery({
    queryKey: socialKeys.accounts(),
    queryFn: () => extendedSocialApi.listAccounts(orgId!),
    enabled: !!orgId,
  });
}

/**
 * Hook to connect extended social account
 */
export function useConnectExtendedSocial() {
  const { user, organization } = useAuthStore();
  const orgId = user?.organizationId || organization?.id;

  return useMutation({
    mutationFn: (platform: 'youtube' | 'tiktok' | 'pinterest' | 'threads') =>
      extendedSocialApi.connect(orgId!, platform),
  });
}

/**
 * Hook to disconnect extended social account
 */
export function useDisconnectExtendedSocial() {
  const queryClient = useQueryClient();
  const { user, organization } = useAuthStore();
  const orgId = user?.organizationId || organization?.id;

  return useMutation({
    mutationFn: (accountId: string) => extendedSocialApi.disconnect(orgId!, accountId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: socialKeys.accounts() });
    },
  });
}

// ============================================
// Influencer Toolkit Hooks
// ============================================

/**
 * Hook to get influencer profile
 */
export function useInfluencerProfile() {
  const { user, organization } = useAuthStore();
  const orgId = user?.organizationId || organization?.id;

  return useQuery({
    queryKey: influencerKeys.profile(),
    queryFn: () => influencerApi.getProfile(orgId!),
    enabled: !!orgId,
    retry: false,
  });
}

/**
 * Hook to update influencer profile
 */
export function useUpdateInfluencerProfile() {
  const queryClient = useQueryClient();
  const { user, organization } = useAuthStore();
  const orgId = user?.organizationId || organization?.id;

  return useMutation({
    mutationFn: (data: Partial<InfluencerProfile>) =>
      influencerApi.updateProfile(orgId!, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: influencerKeys.profile() });
    },
  });
}

/**
 * Hook to research hashtags
 */
export function useResearchHashtags() {
  const queryClient = useQueryClient();
  const { user, organization } = useAuthStore();
  const orgId = user?.organizationId || organization?.id;

  return useMutation({
    mutationFn: (params: { hashtags: string[]; platform: string }) =>
      influencerApi.researchHashtags(orgId!, params),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: influencerKeys.hashtags() });
    },
  });
}

/**
 * Hook to get saved hashtags
 */
export function useSavedHashtags(params?: { platform?: string }) {
  const { user, organization } = useAuthStore();
  const orgId = user?.organizationId || organization?.id;

  return useQuery({
    queryKey: influencerKeys.hashtags(params),
    queryFn: () => influencerApi.getSavedHashtags(orgId!, params),
    enabled: !!orgId,
  });
}

/**
 * Hook to get trending topics
 */
export function useTrendingTopics(params?: {
  platform?: string;
  region?: string;
  niche?: string;
}) {
  const { user, organization } = useAuthStore();
  const orgId = user?.organizationId || organization?.id;

  return useQuery({
    queryKey: influencerKeys.trending(params),
    queryFn: () => influencerApi.getTrendingTopics(orgId!, params),
    enabled: !!orgId,
    staleTime: 5 * 60 * 1000, // 5 minutes
  });
}

/**
 * Hook to get content ideas
 */
export function useContentIdeas(params?: {
  status?: string;
  page?: number;
  size?: number;
}) {
  const { user, organization } = useAuthStore();
  const orgId = user?.organizationId || organization?.id;

  return useQuery({
    queryKey: influencerKeys.ideas(params),
    queryFn: () => influencerApi.getContentIdeas(orgId!, params),
    enabled: !!orgId,
  });
}

/**
 * Hook to generate content ideas
 */
export function useGenerateContentIdeas() {
  const queryClient = useQueryClient();
  const { user, organization } = useAuthStore();
  const orgId = user?.organizationId || organization?.id;

  return useMutation({
    mutationFn: (params?: {
      count?: number;
      basedOnTrending?: boolean;
      platform?: string;
    }) => influencerApi.generateIdeas(orgId!, params),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: influencerKeys.ideas() });
    },
  });
}

/**
 * Hook to get growth recommendations
 */
export function useGrowthRecommendations() {
  const { user, organization } = useAuthStore();
  const orgId = user?.organizationId || organization?.id;

  return useQuery({
    queryKey: influencerKeys.recommendations(),
    queryFn: () => influencerApi.getRecommendations(orgId!),
    enabled: !!orgId,
    staleTime: 30 * 60 * 1000, // 30 minutes
  });
}

// ============================================
// Embed Forms Hooks
// ============================================

/**
 * Hook to get embed forms
 */
export function useEmbedForms(params?: {
  externalSiteId?: string;
  page?: number;
  size?: number;
}) {
  const { user, organization } = useAuthStore();
  const orgId = user?.organizationId || organization?.id;

  return useQuery({
    queryKey: embedFormsKeys.list(params),
    queryFn: () => embedFormsApi.list(orgId!, params),
    enabled: !!orgId,
  });
}

/**
 * Hook to get single embed form
 */
export function useEmbedForm(formId: string | undefined | null) {
  const { user, organization } = useAuthStore();
  const orgId = user?.organizationId || organization?.id;

  return useQuery({
    queryKey: embedFormsKeys.detail(formId || ''),
    queryFn: () => embedFormsApi.get(orgId!, formId!),
    enabled: !!orgId && !!formId,
  });
}

/**
 * Hook to create embed form
 */
export function useCreateEmbedForm() {
  const queryClient = useQueryClient();
  const { user, organization } = useAuthStore();
  const orgId = user?.organizationId || organization?.id;

  return useMutation({
    mutationFn: (data: CreateEmbedFormRequest) => embedFormsApi.create(orgId!, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: embedFormsKeys.all });
    },
  });
}

/**
 * Hook to update embed form
 */
export function useUpdateEmbedForm(formId: string) {
  const queryClient = useQueryClient();
  const { user, organization } = useAuthStore();
  const orgId = user?.organizationId || organization?.id;

  return useMutation({
    mutationFn: (data: Partial<CreateEmbedFormRequest>) =>
      embedFormsApi.update(orgId!, formId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: embedFormsKeys.detail(formId) });
      queryClient.invalidateQueries({ queryKey: embedFormsKeys.lists() });
    },
  });
}

/**
 * Hook to delete embed form
 */
export function useDeleteEmbedForm() {
  const queryClient = useQueryClient();
  const { user, organization } = useAuthStore();
  const orgId = user?.organizationId || organization?.id;

  return useMutation({
    mutationFn: (formId: string) => embedFormsApi.delete(orgId!, formId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: embedFormsKeys.all });
    },
  });
}

/**
 * Hook to get embed code
 */
export function useEmbedCode(formId: string | undefined | null) {
  const { user, organization } = useAuthStore();
  const orgId = user?.organizationId || organization?.id;

  return useQuery({
    queryKey: embedFormsKeys.embedCode(formId || ''),
    queryFn: () => embedFormsApi.getEmbedCode(orgId!, formId!),
    enabled: !!orgId && !!formId,
  });
}

/**
 * Hook to get form submissions
 */
export function useFormSubmissions(
  formId: string | undefined | null,
  params?: { page?: number; size?: number }
) {
  const { user, organization } = useAuthStore();
  const orgId = user?.organizationId || organization?.id;

  return useQuery({
    queryKey: embedFormsKeys.submissions(formId || '', params),
    queryFn: () => embedFormsApi.getSubmissions(orgId!, formId!, params),
    enabled: !!orgId && !!formId,
  });
}

// ============================================
// External Leads Hooks
// ============================================

/**
 * Hook to get external leads
 */
export function useExternalLeads(
  siteId: string | undefined | null,
  params?: { status?: string; page?: number; size?: number }
) {
  const { user, organization } = useAuthStore();
  const orgId = user?.organizationId || organization?.id;

  return useQuery({
    queryKey: externalLeadsKeys.list(siteId || '', params),
    queryFn: () => externalLeadsApi.list(orgId!, siteId!, params),
    enabled: !!orgId && !!siteId,
  });
}

/**
 * Hook to update external lead
 */
export function useUpdateExternalLead(siteId: string) {
  const queryClient = useQueryClient();
  const { user, organization } = useAuthStore();
  const orgId = user?.organizationId || organization?.id;

  return useMutation({
    mutationFn: ({
      leadId,
      data,
    }: {
      leadId: string;
      data: Partial<ExternalLead>;
    }) => externalLeadsApi.update(orgId!, siteId, leadId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: externalLeadsKeys.all });
    },
  });
}
