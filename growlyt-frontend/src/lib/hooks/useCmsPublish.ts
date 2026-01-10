/**
 * CMS Publishing Hooks
 *
 * React Query hooks for publishing Growlyt content to external CMS platforms.
 */
'use client';

import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useAuthStore } from '@/stores/authStore';
import { cmsPublishApi } from '@/lib/api/cms-publish';
import type {
  PublishRequest,
  SchedulePublishRequest,
  UpdatePublishRequest,
  PublishHistoryParams,
  CreateCategoryRequest,
} from '@/types/cms-publish';

// ============================================
// Query Keys
// ============================================

export const cmsPublishKeys = {
  all: ['cms-publish'] as const,
  history: (filters?: PublishHistoryParams) =>
    [...cmsPublishKeys.all, 'history', filters] as const,
  historySite: (siteId: string, filters?: Record<string, unknown>) =>
    [...cmsPublishKeys.all, 'history', 'site', siteId, filters] as const,
  status: (publishId: string) => [...cmsPublishKeys.all, 'status', publishId] as const,
  summary: () => [...cmsPublishKeys.all, 'summary'] as const,
  articleStatus: (articleId: string) =>
    [...cmsPublishKeys.all, 'article', articleId, 'status'] as const,
  // WordPress taxonomy keys
  wpCategories: (siteId: string) =>
    [...cmsPublishKeys.all, 'wordpress', 'categories', siteId] as const,
  wpTags: (siteId: string) =>
    [...cmsPublishKeys.all, 'wordpress', 'tags', siteId] as const,
};

// ============================================
// Publishing Mutations
// ============================================

/**
 * Hook to publish content to external CMS immediately
 */
export function usePublishToWordPress() {
  const queryClient = useQueryClient();
  const { user, organization } = useAuthStore();
  const orgId = user?.organizationId || organization?.id;

  return useMutation({
    mutationFn: (data: PublishRequest) => cmsPublishApi.publish(orgId!, data),
    onSuccess: (_, variables) => {
      // Invalidate relevant queries
      queryClient.invalidateQueries({ queryKey: cmsPublishKeys.all });
      queryClient.invalidateQueries({
        queryKey: cmsPublishKeys.articleStatus(variables.sourceArticleId),
      });
    },
  });
}

/**
 * Hook to schedule content for future publishing
 */
export function useSchedulePublish() {
  const queryClient = useQueryClient();
  const { user, organization } = useAuthStore();
  const orgId = user?.organizationId || organization?.id;

  return useMutation({
    mutationFn: (data: SchedulePublishRequest) =>
      cmsPublishApi.schedulePublish(orgId!, data),
    onSuccess: (_, variables) => {
      queryClient.invalidateQueries({ queryKey: cmsPublishKeys.all });
      queryClient.invalidateQueries({
        queryKey: cmsPublishKeys.articleStatus(variables.sourceArticleId),
      });
    },
  });
}

/**
 * Hook to update published content
 */
export function useUpdatePublished(publishId: string) {
  const queryClient = useQueryClient();
  const { user, organization } = useAuthStore();
  const orgId = user?.organizationId || organization?.id;

  return useMutation({
    mutationFn: (data: UpdatePublishRequest) =>
      cmsPublishApi.update(orgId!, publishId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: cmsPublishKeys.status(publishId) });
      queryClient.invalidateQueries({ queryKey: cmsPublishKeys.history() });
    },
  });
}

/**
 * Hook to delete published content from CMS
 */
export function useDeleteFromCms(publishId: string) {
  const queryClient = useQueryClient();
  const { user, organization } = useAuthStore();
  const orgId = user?.organizationId || organization?.id;

  return useMutation({
    mutationFn: () => cmsPublishApi.delete(orgId!, publishId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: cmsPublishKeys.all });
    },
  });
}

// ============================================
// Query Hooks
// ============================================

/**
 * Hook to get publish status for a specific publish operation
 */
export function usePublishStatus(publishId: string | undefined | null) {
  const { user, organization } = useAuthStore();
  const orgId = user?.organizationId || organization?.id;

  return useQuery({
    queryKey: cmsPublishKeys.status(publishId || ''),
    queryFn: () => cmsPublishApi.getStatus(orgId!, publishId!),
    enabled: !!orgId && !!publishId,
    staleTime: 30 * 1000, // 30 seconds
  });
}

/**
 * Hook to get publish history for the organization
 */
export function usePublishHistory(params?: PublishHistoryParams) {
  const { user, organization } = useAuthStore();
  const orgId = user?.organizationId || organization?.id;

  return useQuery({
    queryKey: cmsPublishKeys.history(params),
    queryFn: () => cmsPublishApi.getHistory(orgId!, params),
    enabled: !!orgId,
  });
}

/**
 * Hook to get publish history for a specific site
 */
export function usePublishHistoryBySite(
  siteId: string | undefined | null,
  params?: { page?: number; size?: number }
) {
  const { user, organization } = useAuthStore();
  const orgId = user?.organizationId || organization?.id;

  return useQuery({
    queryKey: cmsPublishKeys.historySite(siteId || '', params),
    queryFn: () => cmsPublishApi.getHistoryBySite(orgId!, siteId!, params),
    enabled: !!orgId && !!siteId,
  });
}

/**
 * Hook to get publish summary statistics
 */
export function usePublishSummary() {
  const { user, organization } = useAuthStore();
  const orgId = user?.organizationId || organization?.id;

  return useQuery({
    queryKey: cmsPublishKeys.summary(),
    queryFn: () => cmsPublishApi.getSummary(orgId!),
    enabled: !!orgId,
    staleTime: 60 * 1000, // 1 minute
  });
}

/**
 * Hook to get article publish status across all connected sites
 */
export function useArticlePublishStatus(articleId: string | undefined | null) {
  const { user, organization } = useAuthStore();
  const orgId = user?.organizationId || organization?.id;

  return useQuery({
    queryKey: cmsPublishKeys.articleStatus(articleId || ''),
    queryFn: () => cmsPublishApi.getArticleStatus(orgId!, articleId!),
    enabled: !!orgId && !!articleId,
    staleTime: 30 * 1000, // 30 seconds
  });
}

// ============================================
// Combined Hooks for UI
// ============================================

/**
 * Hook that provides all publish-related data and actions for an article
 */
export function useArticlePublishing(articleId: string | undefined | null) {
  const publishStatus = useArticlePublishStatus(articleId);
  const publishMutation = usePublishToWordPress();
  const scheduleMutation = useSchedulePublish();

  return {
    // Status data
    publishStatus: publishStatus.data,
    isLoadingStatus: publishStatus.isLoading,
    statusError: publishStatus.error,
    refetchStatus: publishStatus.refetch,

    // Publish action
    publish: publishMutation.mutate,
    publishAsync: publishMutation.mutateAsync,
    isPublishing: publishMutation.isPending,
    publishError: publishMutation.error,

    // Schedule action
    schedule: scheduleMutation.mutate,
    scheduleAsync: scheduleMutation.mutateAsync,
    isScheduling: scheduleMutation.isPending,
    scheduleError: scheduleMutation.error,

    // Combined states
    isLoading: publishStatus.isLoading,
    isMutating: publishMutation.isPending || scheduleMutation.isPending,
  };
}

// ============================================
// WordPress Taxonomy Hooks
// ============================================

/**
 * Hook to get WordPress categories from a site
 */
export function useWordPressCategories(siteId: string | undefined | null) {
  const { user, organization } = useAuthStore();
  const orgId = user?.organizationId || organization?.id;

  return useQuery({
    queryKey: cmsPublishKeys.wpCategories(siteId || ''),
    queryFn: () => cmsPublishApi.getWordPressCategories(orgId!, siteId!),
    enabled: !!orgId && !!siteId,
    staleTime: 5 * 60 * 1000, // 5 minutes - categories don't change often
  });
}

/**
 * Hook to get WordPress tags from a site
 */
export function useWordPressTags(siteId: string | undefined | null) {
  const { user, organization } = useAuthStore();
  const orgId = user?.organizationId || organization?.id;

  return useQuery({
    queryKey: cmsPublishKeys.wpTags(siteId || ''),
    queryFn: () => cmsPublishApi.getWordPressTags(orgId!, siteId!),
    enabled: !!orgId && !!siteId,
    staleTime: 5 * 60 * 1000, // 5 minutes - tags don't change often
  });
}

/**
 * Hook to create a new WordPress category
 */
export function useCreateWordPressCategory(siteId: string) {
  const queryClient = useQueryClient();
  const { user, organization } = useAuthStore();
  const orgId = user?.organizationId || organization?.id;

  return useMutation({
    mutationFn: (data: CreateCategoryRequest) =>
      cmsPublishApi.createWordPressCategory(orgId!, siteId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({
        queryKey: cmsPublishKeys.wpCategories(siteId),
      });
    },
  });
}

/**
 * Hook to upload media from URL to WordPress
 */
export function useUploadMediaToWordPress(siteId: string) {
  const { user, organization } = useAuthStore();
  const orgId = user?.organizationId || organization?.id;

  return useMutation({
    mutationFn: (imageUrl: string) =>
      cmsPublishApi.uploadMediaFromUrl(orgId!, siteId, imageUrl),
  });
}
