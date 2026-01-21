/**
 * Content Engine React Query Hooks - MOD-05
 */
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { toast } from 'sonner';
import { useAuthStore } from '@/stores/authStore';
import { useContentStore } from '@/stores/contentStore';
import {
  keywordApi,
  clusterApi,
  briefApi,
  articleApi,
  calendarApi,
  refreshApi,
  type KeywordResearchRequest,
  type UpdateKeywordRequest,
  type CreateClusterRequest,
  type UpdateClusterRequest,
  type CreateBriefRequest,
  type UpdateBriefRequest,
  type GenerateBriefRequest,
  type CreateArticleRequest,
  type UpdateArticleRequest,
  type GenerateArticleRequest,
  type TopicGenerateArticleRequest,
  type CreateCalendarEntryRequest,
  type UpdateCalendarEntryRequest,
  type ApplyRefreshRequest,
} from '@/lib/api/content';
import type {
  SearchIntent,
  KeywordPriority,
  ContentStatus,
  ContentType,
  BriefStatus,
} from '@/types/content';

// ============================================
// Query Keys
// ============================================

export const contentQueryKeys = {
  keywords: {
    all: (orgId: string) => ['keywords', orgId] as const,
    list: (orgId: string, filters?: Record<string, unknown>) => ['keywords', orgId, 'list', filters] as const,
    detail: (orgId: string, id: string) => ['keywords', orgId, id] as const,
    quickWins: (orgId: string) => ['keywords', orgId, 'quick-wins'] as const,
    tracked: (orgId: string) => ['keywords', orgId, 'tracked'] as const,
    unclustered: (orgId: string) => ['keywords', orgId, 'unclustered'] as const,
    research: (orgId: string, taskId: string) => ['keywords', orgId, 'research', taskId] as const,
  },
  clusters: {
    all: (orgId: string) => ['clusters', orgId] as const,
    list: (orgId: string) => ['clusters', orgId, 'list'] as const,
    detail: (orgId: string, id: string) => ['clusters', orgId, id] as const,
    keywords: (orgId: string, id: string) => ['clusters', orgId, id, 'keywords'] as const,
  },
  briefs: {
    all: (orgId: string) => ['briefs', orgId] as const,
    list: (orgId: string, filters?: Record<string, unknown>) => ['briefs', orgId, 'list', filters] as const,
    detail: (orgId: string, id: string) => ['briefs', orgId, id] as const,
  },
  articles: {
    all: (orgId: string) => ['articles', orgId] as const,
    list: (orgId: string, filters?: Record<string, unknown>) => ['articles', orgId, 'list', filters] as const,
    detail: (orgId: string, id: string) => ['articles', orgId, id] as const,
    recent: (orgId: string) => ['articles', orgId, 'recent'] as const,
    stats: (orgId: string) => ['articles', orgId, 'stats'] as const,
    topPerforming: (orgId: string) => ['articles', orgId, 'top-performing'] as const,
    needingRefresh: (orgId: string) => ['articles', orgId, 'needing-refresh'] as const,
    versions: (orgId: string, id: string) => ['articles', orgId, id, 'versions'] as const,
    generation: (orgId: string, taskId: string) => ['articles', orgId, 'generation', taskId] as const,
  },
  calendar: {
    all: (orgId: string) => ['calendar', orgId] as const,
    view: (orgId: string, month?: string) => ['calendar', orgId, 'view', month] as const,
    entries: (orgId: string) => ['calendar', orgId, 'entries'] as const,
  },
  refresh: {
    all: (orgId: string) => ['refresh', orgId] as const,
    list: (orgId: string) => ['refresh', orgId, 'list'] as const,
    detail: (orgId: string, id: string) => ['refresh', orgId, id] as const,
  },
};

// ============================================
// Keyword Hooks
// ============================================

export function useKeywords(params?: {
  page?: number;
  size?: number;
  search?: string;
  intent?: SearchIntent;
  priority?: KeywordPriority;
  clusterId?: string;
}) {
  const organization = useAuthStore((s) => s.organization);
  const setKeywords = useContentStore((s) => s.setKeywords);
  const setKeywordsTotalCount = useContentStore((s) => s.setKeywordsTotalCount);

  return useQuery({
    queryKey: contentQueryKeys.keywords.list(organization?.id || '', params),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      const result = await keywordApi.list(organization.id, params);
      setKeywords(result.content);
      setKeywordsTotalCount(result.totalElements);
      return result;
    },
    enabled: !!organization?.id,
    staleTime: 30000,
  });
}

export function useKeyword(keywordId: string) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: contentQueryKeys.keywords.detail(organization?.id || '', keywordId),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return keywordApi.get(organization.id, keywordId);
    },
    enabled: !!organization?.id && !!keywordId,
  });
}

export function useQuickWinKeywords() {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: contentQueryKeys.keywords.quickWins(organization?.id || ''),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return keywordApi.getQuickWins(organization.id);
    },
    enabled: !!organization?.id,
    staleTime: 60000,
  });
}

export function useTrackedKeywords() {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: contentQueryKeys.keywords.tracked(organization?.id || ''),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return keywordApi.getTracked(organization.id);
    },
    enabled: !!organization?.id,
  });
}

export function useUpdateKeyword() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const updateKeywordInStore = useContentStore((s) => s.updateKeyword);

  return useMutation({
    mutationFn: async ({ keywordId, data }: { keywordId: string; data: UpdateKeywordRequest }) => {
      if (!organization?.id) throw new Error('No organization');
      return keywordApi.update(organization.id, keywordId, data);
    },
    onSuccess: (keyword) => {
      updateKeywordInStore(keyword);
      queryClient.invalidateQueries({ queryKey: contentQueryKeys.keywords.all(organization?.id || '') });
      toast.success('Keyword updated successfully');
    },
    onError: () => {
      toast.error('Failed to update keyword');
    },
  });
}

export function useDeleteKeyword() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const removeKeyword = useContentStore((s) => s.removeKeyword);

  return useMutation({
    mutationFn: async (keywordId: string) => {
      if (!organization?.id) throw new Error('No organization');
      await keywordApi.delete(organization.id, keywordId);
      return keywordId;
    },
    onSuccess: (keywordId) => {
      removeKeyword(keywordId);
      queryClient.invalidateQueries({ queryKey: contentQueryKeys.keywords.all(organization?.id || '') });
      toast.success('Keyword deleted');
    },
    onError: () => {
      toast.error('Failed to delete keyword');
    },
  });
}

export function useStartKeywordResearch() {
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (data: KeywordResearchRequest) => {
      if (!organization?.id) throw new Error('No organization');
      return keywordApi.startResearch(organization.id, data);
    },
    onSuccess: () => {
      toast.success('Keyword research started');
    },
    onError: () => {
      toast.error('Failed to start keyword research');
    },
  });
}

export function useKeywordResearchStatus(taskId: string | null, options?: { refetchInterval?: number }) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: contentQueryKeys.keywords.research(organization?.id || '', taskId || ''),
    queryFn: async () => {
      if (!organization?.id || !taskId) throw new Error('No organization or task');
      return keywordApi.getResearchStatus(organization.id, taskId);
    },
    enabled: !!organization?.id && !!taskId,
    refetchInterval: options?.refetchInterval || (taskId ? 2000 : false),
  });
}

// ============================================
// Cluster Hooks
// ============================================

export function useClusters() {
  const organization = useAuthStore((s) => s.organization);
  const setClusters = useContentStore((s) => s.setClusters);

  return useQuery({
    queryKey: contentQueryKeys.clusters.list(organization?.id || ''),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      const result = await clusterApi.list(organization.id);
      setClusters(result.content);
      return result;
    },
    enabled: !!organization?.id,
    staleTime: 60000,
  });
}

export function useCluster(clusterId: string) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: contentQueryKeys.clusters.detail(organization?.id || '', clusterId),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return clusterApi.get(organization.id, clusterId);
    },
    enabled: !!organization?.id && !!clusterId,
  });
}

export function useCreateCluster() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const addCluster = useContentStore((s) => s.addCluster);

  return useMutation({
    mutationFn: async (data: CreateClusterRequest) => {
      if (!organization?.id) throw new Error('No organization');
      return clusterApi.create(organization.id, data);
    },
    onSuccess: (cluster) => {
      addCluster(cluster);
      queryClient.invalidateQueries({ queryKey: contentQueryKeys.clusters.all(organization?.id || '') });
      toast.success('Cluster created successfully');
    },
    onError: () => {
      toast.error('Failed to create cluster');
    },
  });
}

export function useUpdateCluster() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const updateClusterInStore = useContentStore((s) => s.updateCluster);

  return useMutation({
    mutationFn: async ({ clusterId, data }: { clusterId: string; data: UpdateClusterRequest }) => {
      if (!organization?.id) throw new Error('No organization');
      return clusterApi.update(organization.id, clusterId, data);
    },
    onSuccess: (cluster) => {
      updateClusterInStore(cluster);
      queryClient.invalidateQueries({ queryKey: contentQueryKeys.clusters.all(organization?.id || '') });
      toast.success('Cluster updated successfully');
    },
    onError: () => {
      toast.error('Failed to update cluster');
    },
  });
}

export function useDeleteCluster() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const removeCluster = useContentStore((s) => s.removeCluster);

  return useMutation({
    mutationFn: async (clusterId: string) => {
      if (!organization?.id) throw new Error('No organization');
      await clusterApi.delete(organization.id, clusterId);
      return clusterId;
    },
    onSuccess: (clusterId) => {
      removeCluster(clusterId);
      queryClient.invalidateQueries({ queryKey: contentQueryKeys.clusters.all(organization?.id || '') });
      toast.success('Cluster deleted');
    },
    onError: () => {
      toast.error('Failed to delete cluster');
    },
  });
}

// ============================================
// Brief Hooks
// ============================================

export function useBriefs(params?: { page?: number; size?: number; status?: BriefStatus }) {
  const organization = useAuthStore((s) => s.organization);
  const setBriefs = useContentStore((s) => s.setBriefs);

  return useQuery({
    queryKey: contentQueryKeys.briefs.list(organization?.id || '', params),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      const result = await briefApi.list(organization.id, params);
      setBriefs(result.content);
      return result;
    },
    enabled: !!organization?.id,
  });
}

export function useBrief(briefId: string) {
  const organization = useAuthStore((s) => s.organization);
  const setSelectedBrief = useContentStore((s) => s.setSelectedBrief);

  return useQuery({
    queryKey: contentQueryKeys.briefs.detail(organization?.id || '', briefId),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      const brief = await briefApi.get(organization.id, briefId);
      setSelectedBrief(brief);
      return brief;
    },
    enabled: !!organization?.id && !!briefId,
  });
}

export function useCreateBrief() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const addBrief = useContentStore((s) => s.addBrief);

  return useMutation({
    mutationFn: async (data: CreateBriefRequest) => {
      if (!organization?.id) throw new Error('No organization');
      return briefApi.create(organization.id, data);
    },
    onSuccess: (brief) => {
      addBrief(brief);
      queryClient.invalidateQueries({ queryKey: contentQueryKeys.briefs.all(organization?.id || '') });
      toast.success('Brief created successfully');
    },
    onError: () => {
      toast.error('Failed to create brief');
    },
  });
}

export function useGenerateBrief() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const addBrief = useContentStore((s) => s.addBrief);

  return useMutation({
    mutationFn: async (data: GenerateBriefRequest) => {
      if (!organization?.id) throw new Error('No organization');
      return briefApi.generate(organization.id, data);
    },
    onSuccess: (brief) => {
      addBrief(brief);
      queryClient.invalidateQueries({ queryKey: contentQueryKeys.briefs.all(organization?.id || '') });
      toast.success('Brief generated successfully');
    },
    onError: () => {
      toast.error('Failed to generate brief');
    },
  });
}

export function useUpdateBrief() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const updateBriefInStore = useContentStore((s) => s.updateBrief);

  return useMutation({
    mutationFn: async ({ briefId, data }: { briefId: string; data: UpdateBriefRequest }) => {
      if (!organization?.id) throw new Error('No organization');
      return briefApi.update(organization.id, briefId, data);
    },
    onSuccess: (brief) => {
      updateBriefInStore(brief);
      queryClient.invalidateQueries({ queryKey: contentQueryKeys.briefs.all(organization?.id || '') });
      toast.success('Brief updated successfully');
    },
    onError: () => {
      toast.error('Failed to update brief');
    },
  });
}

export function useApproveBrief() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const updateBriefInStore = useContentStore((s) => s.updateBrief);

  return useMutation({
    mutationFn: async (briefId: string) => {
      if (!organization?.id) throw new Error('No organization');
      return briefApi.approve(organization.id, briefId);
    },
    onSuccess: (brief) => {
      updateBriefInStore(brief);
      queryClient.invalidateQueries({ queryKey: contentQueryKeys.briefs.all(organization?.id || '') });
      toast.success('Brief approved successfully');
    },
    onError: () => {
      toast.error('Failed to approve brief');
    },
  });
}

export function useDeleteBrief() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const removeBrief = useContentStore((s) => s.removeBrief);

  return useMutation({
    mutationFn: async (briefId: string) => {
      if (!organization?.id) throw new Error('No organization');
      await briefApi.delete(organization.id, briefId);
      return briefId;
    },
    onSuccess: (briefId) => {
      removeBrief(briefId);
      queryClient.invalidateQueries({ queryKey: contentQueryKeys.briefs.all(organization?.id || '') });
      toast.success('Brief deleted');
    },
    onError: () => {
      toast.error('Failed to delete brief');
    },
  });
}

// ============================================
// Article Hooks
// ============================================

/**
 * Transform API response to flatten nested objects into the Article type expected by frontend.
 * Backend returns: { seo: { metaTitle, ... }, scores: { seoScore, ... }, ... }
 * Frontend expects: { metaTitle, seoScore, ... } (flat structure)
 */
function transformArticleResponse(apiResponse: any): any {
  if (!apiResponse) return apiResponse;

  return {
    ...apiResponse,
    // Flatten SEO fields
    metaTitle: apiResponse.seo?.metaTitle ?? apiResponse.metaTitle,
    metaDescription: apiResponse.seo?.metaDescription ?? apiResponse.metaDescription,
    focusKeyphrase: apiResponse.seo?.focusKeyphrase ?? apiResponse.focusKeyphrase,
    targetKeyword: apiResponse.seo?.targetKeyword ?? apiResponse.targetKeyword,
    // Flatten scores
    seoScore: apiResponse.scores?.seoScore ?? apiResponse.seoScore ?? 0,
    readabilityScore: apiResponse.scores?.readabilityScore ?? apiResponse.readabilityScore ?? 0,
    contentScore: apiResponse.scores?.contentScore ?? apiResponse.contentScore ?? 0,
    seoAnalysis: apiResponse.scores?.seoAnalysis ?? apiResponse.seoAnalysis ?? {},
    // Flatten publishing
    status: apiResponse.publishing?.status ?? apiResponse.status ?? 'DRAFT',
    scheduledAt: apiResponse.publishing?.scheduledAt ?? apiResponse.scheduledAt,
    publishedAt: apiResponse.publishing?.publishedAt ?? apiResponse.publishedAt,
    lastModifiedAt: apiResponse.publishing?.lastModifiedAt ?? apiResponse.lastModifiedAt,
    // Flatten organization info
    category: apiResponse.organization?.category ?? apiResponse.category,
    tags: apiResponse.organization?.tags ?? apiResponse.tags ?? [],
    cluster: apiResponse.organization?.cluster ?? apiResponse.cluster,
    // Flatten media
    featuredImage: apiResponse.media?.featuredImage ?? apiResponse.featuredImage,
    images: apiResponse.media?.images ?? apiResponse.images ?? [],
    // Flatten generation
    briefId: apiResponse.generation?.briefId ?? apiResponse.briefId,
    aiGenerated: apiResponse.generation?.aiGenerated ?? apiResponse.aiGenerated ?? false,
    aiModel: apiResponse.generation?.aiModel ?? apiResponse.aiModel,
    // Flatten versioning
    version: apiResponse.versioning?.version ?? apiResponse.version ?? 1,
    publishedVersion: apiResponse.versioning?.publishedVersion ?? apiResponse.publishedVersion,
    // Flatten performance
    totalViews: apiResponse.performance?.totalViews ?? apiResponse.totalViews ?? 0,
    uniqueViews: apiResponse.performance?.uniqueViews ?? apiResponse.uniqueViews ?? 0,
    avgTimeOnPage: apiResponse.performance?.avgTimeOnPage ?? apiResponse.avgTimeOnPage,
    bounceRate: apiResponse.performance?.bounceRate ?? apiResponse.bounceRate,
  };
}

export function useArticles(params?: {
  page?: number;
  size?: number;
  status?: ContentStatus;
  contentType?: ContentType;
  clusterId?: string;
  search?: string;
}) {
  const organization = useAuthStore((s) => s.organization);
  const setArticles = useContentStore((s) => s.setArticles);
  const setArticlesTotalCount = useContentStore((s) => s.setArticlesTotalCount);

  return useQuery({
    queryKey: contentQueryKeys.articles.list(organization?.id || '', params),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      const result = await articleApi.list(organization.id, params);
      // Transform each article to flatten nested objects
      const transformedContent = result.content.map(transformArticleResponse);
      setArticles(transformedContent);
      setArticlesTotalCount(result.totalElements);
      return { ...result, content: transformedContent };
    },
    enabled: !!organization?.id,
  });
}

export function useArticle(articleId: string) {
  const organization = useAuthStore((s) => s.organization);
  const setSelectedArticle = useContentStore((s) => s.setSelectedArticle);

  return useQuery({
    queryKey: contentQueryKeys.articles.detail(organization?.id || '', articleId),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      const apiResponse = await articleApi.get(organization.id, articleId);
      const article = transformArticleResponse(apiResponse);
      setSelectedArticle(article);
      return article;
    },
    enabled: !!organization?.id && !!articleId,
  });
}

export function useRecentArticles(limit?: number) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: contentQueryKeys.articles.recent(organization?.id || ''),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return articleApi.getRecent(organization.id, limit);
    },
    enabled: !!organization?.id,
  });
}

export function useArticleStats() {
  const organization = useAuthStore((s) => s.organization);
  const setContentStats = useContentStore((s) => s.setContentStats);

  return useQuery({
    queryKey: contentQueryKeys.articles.stats(organization?.id || ''),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      const stats = await articleApi.getStats(organization.id);
      setContentStats(stats);
      return stats;
    },
    enabled: !!organization?.id,
    staleTime: 30000,
  });
}

export function useCreateArticle() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const addArticle = useContentStore((s) => s.addArticle);

  return useMutation({
    mutationFn: async (data: CreateArticleRequest) => {
      if (!organization?.id) throw new Error('No organization');
      return articleApi.create(organization.id, data);
    },
    onSuccess: (article) => {
      addArticle(article);
      queryClient.invalidateQueries({ queryKey: contentQueryKeys.articles.all(organization?.id || '') });
      toast.success('Article created successfully');
    },
    onError: (error: any) => {
      const message = error?.response?.data?.message || error?.message || 'Failed to create article';
      toast.error(message);
      console.error('Create article error:', error);
    },
  });
}

export function useUpdateArticle() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const updateArticleInStore = useContentStore((s) => s.updateArticle);

  return useMutation({
    mutationFn: async ({ articleId, data }: { articleId: string; data: UpdateArticleRequest }) => {
      if (!organization?.id) throw new Error('No organization');
      return articleApi.update(organization.id, articleId, data);
    },
    onSuccess: (article) => {
      updateArticleInStore(article);
      queryClient.invalidateQueries({ queryKey: contentQueryKeys.articles.all(organization?.id || '') });
      toast.success('Article saved');
    },
    onError: () => {
      toast.error('Failed to save article');
    },
  });
}

export function useDeleteArticle() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const removeArticle = useContentStore((s) => s.removeArticle);

  return useMutation({
    mutationFn: async (articleId: string) => {
      if (!organization?.id) throw new Error('No organization');
      await articleApi.delete(organization.id, articleId);
      return articleId;
    },
    onSuccess: (articleId) => {
      removeArticle(articleId);
      queryClient.invalidateQueries({ queryKey: contentQueryKeys.articles.all(organization?.id || '') });
      toast.success('Article deleted');
    },
    onError: () => {
      toast.error('Failed to delete article');
    },
  });
}

export function useGenerateArticle() {
  const organization = useAuthStore((s) => s.organization);
  const setIsGenerating = useContentStore((s) => s.setIsGenerating);
  const setGenerationTask = useContentStore((s) => s.setGenerationTask);

  return useMutation({
    mutationFn: async (data: GenerateArticleRequest) => {
      if (!organization?.id) throw new Error('No organization');
      setIsGenerating(true);
      return articleApi.generate(organization.id, data);
    },
    onSuccess: (task) => {
      setGenerationTask(task.taskId, task.progress, task.currentStep || 'Starting...');
      toast.success('Article generation started');
    },
    onError: () => {
      setIsGenerating(false);
      toast.error('Failed to start article generation');
    },
  });
}

export function useGenerateArticleFromTopic() {
  const organization = useAuthStore((s) => s.organization);
  const setIsGenerating = useContentStore((s) => s.setIsGenerating);
  const setGenerationTask = useContentStore((s) => s.setGenerationTask);

  return useMutation({
    mutationFn: async (data: TopicGenerateArticleRequest) => {
      if (!organization?.id) throw new Error('No organization');
      setIsGenerating(true);
      return articleApi.generateFromTopic(organization.id, data);
    },
    onSuccess: (task) => {
      setGenerationTask(task.taskId, task.progress, task.currentStep || 'Analyzing topic...');
      toast.success('AI article generation started');
    },
    onError: () => {
      setIsGenerating(false);
      toast.error('Failed to start AI article generation');
    },
  });
}

export function useGenerationStatus(taskId: string | null, options?: { refetchInterval?: number }) {
  const organization = useAuthStore((s) => s.organization);
  const setGenerationTask = useContentStore((s) => s.setGenerationTask);
  const setIsGenerating = useContentStore((s) => s.setIsGenerating);
  const clearGeneration = useContentStore((s) => s.clearGeneration);

  return useQuery({
    queryKey: contentQueryKeys.articles.generation(organization?.id || '', taskId || ''),
    queryFn: async () => {
      if (!organization?.id || !taskId) throw new Error('No organization or task');
      const status = await articleApi.getGenerationStatus(organization.id, taskId);
      setGenerationTask(status.taskId, status.progress, status.currentStep || '');

      if (status.status === 'COMPLETED' || status.status === 'FAILED' || status.status === 'CANCELLED') {
        setIsGenerating(false);
        if (status.status === 'COMPLETED') {
          toast.success('Article generated successfully');
        } else if (status.status === 'FAILED') {
          toast.error('Article generation failed');
          clearGeneration();
        }
      }

      return status;
    },
    enabled: !!organization?.id && !!taskId,
    refetchInterval: options?.refetchInterval || (taskId ? 2000 : false),
  });
}

export function usePublishArticle() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const updateArticleInStore = useContentStore((s) => s.updateArticle);

  return useMutation({
    mutationFn: async (articleId: string) => {
      if (!organization?.id) throw new Error('No organization');
      return articleApi.publish(organization.id, articleId);
    },
    onSuccess: (article) => {
      updateArticleInStore(article);
      queryClient.invalidateQueries({ queryKey: contentQueryKeys.articles.all(organization?.id || '') });
      toast.success('Article published');
    },
    onError: () => {
      toast.error('Failed to publish article');
    },
  });
}

export function useUnpublishArticle() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const updateArticleInStore = useContentStore((s) => s.updateArticle);

  return useMutation({
    mutationFn: async (articleId: string) => {
      if (!organization?.id) throw new Error('No organization');
      return articleApi.unpublish(organization.id, articleId);
    },
    onSuccess: (article) => {
      updateArticleInStore(article);
      queryClient.invalidateQueries({ queryKey: contentQueryKeys.articles.all(organization?.id || '') });
      toast.success('Article unpublished');
    },
    onError: () => {
      toast.error('Failed to unpublish article');
    },
  });
}

export function useArticleVersions(articleId: string) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: contentQueryKeys.articles.versions(organization?.id || '', articleId),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return articleApi.getVersions(organization.id, articleId);
    },
    enabled: !!organization?.id && !!articleId,
  });
}

// ============================================
// Calendar Hooks
// ============================================

export function useCalendarView(month?: string) {
  const organization = useAuthStore((s) => s.organization);
  const setCalendarEntries = useContentStore((s) => s.setCalendarEntries);

  return useQuery({
    queryKey: contentQueryKeys.calendar.view(organization?.id || '', month),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      const view = await calendarApi.getView(organization.id, month);
      setCalendarEntries(view.entries);
      return view;
    },
    enabled: !!organization?.id,
  });
}

export function useCreateCalendarEntry() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const addCalendarEntry = useContentStore((s) => s.addCalendarEntry);

  return useMutation({
    mutationFn: async (data: CreateCalendarEntryRequest) => {
      if (!organization?.id) throw new Error('No organization');
      return calendarApi.createEntry(organization.id, data);
    },
    onSuccess: (entry) => {
      addCalendarEntry(entry);
      queryClient.invalidateQueries({ queryKey: contentQueryKeys.calendar.all(organization?.id || '') });
      toast.success('Scheduled successfully');
    },
    onError: () => {
      toast.error('Failed to schedule');
    },
  });
}

export function useUpdateCalendarEntry() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const updateCalendarEntry = useContentStore((s) => s.updateCalendarEntry);

  return useMutation({
    mutationFn: async ({ entryId, data }: { entryId: string; data: UpdateCalendarEntryRequest }) => {
      if (!organization?.id) throw new Error('No organization');
      return calendarApi.updateEntry(organization.id, entryId, data);
    },
    onSuccess: (entry) => {
      updateCalendarEntry(entry);
      queryClient.invalidateQueries({ queryKey: contentQueryKeys.calendar.all(organization?.id || '') });
      toast.success('Schedule updated');
    },
    onError: () => {
      toast.error('Failed to update schedule');
    },
  });
}

export function useDeleteCalendarEntry() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const removeCalendarEntry = useContentStore((s) => s.removeCalendarEntry);

  return useMutation({
    mutationFn: async (entryId: string) => {
      if (!organization?.id) throw new Error('No organization');
      await calendarApi.deleteEntry(organization.id, entryId);
      return entryId;
    },
    onSuccess: (entryId) => {
      removeCalendarEntry(entryId);
      queryClient.invalidateQueries({ queryKey: contentQueryKeys.calendar.all(organization?.id || '') });
      toast.success('Schedule removed');
    },
    onError: () => {
      toast.error('Failed to remove schedule');
    },
  });
}

// ============================================
// Refresh Hooks
// ============================================

export function useRefreshTasks(params?: { page?: number; size?: number; status?: string }) {
  const organization = useAuthStore((s) => s.organization);
  const setRefreshTasks = useContentStore((s) => s.setRefreshTasks);

  return useQuery({
    queryKey: contentQueryKeys.refresh.list(organization?.id || ''),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      const result = await refreshApi.list(organization.id, params);
      setRefreshTasks(result.content);
      return result;
    },
    enabled: !!organization?.id,
  });
}

export function useApplyRefresh() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async ({ taskId, data }: { taskId: string; data?: ApplyRefreshRequest }) => {
      if (!organization?.id) throw new Error('No organization');
      return refreshApi.apply(organization.id, taskId, data);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: contentQueryKeys.refresh.all(organization?.id || '') });
      toast.success('Refresh started');
    },
    onError: () => {
      toast.error('Failed to start refresh');
    },
  });
}

export function useDismissRefresh() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const removeRefreshTask = useContentStore((s) => s.removeRefreshTask);

  return useMutation({
    mutationFn: async (taskId: string) => {
      if (!organization?.id) throw new Error('No organization');
      await refreshApi.dismiss(organization.id, taskId);
      return taskId;
    },
    onSuccess: (taskId) => {
      removeRefreshTask(taskId);
      queryClient.invalidateQueries({ queryKey: contentQueryKeys.refresh.all(organization?.id || '') });
      toast.success('Task dismissed');
    },
    onError: () => {
      toast.error('Failed to dismiss task');
    },
  });
}

export function useScanForRefresh() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      await refreshApi.scan(organization.id);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: contentQueryKeys.refresh.all(organization?.id || '') });
      toast.success('Scan started for refreshable content');
    },
    onError: () => {
      toast.error('Failed to scan for refreshable content');
    },
  });
}
