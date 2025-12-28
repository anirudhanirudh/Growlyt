/**
 * Local SEO React Query hooks
 */
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import {
  localSeoApi,
  gbpProfileApi,
  gbpPostApi,
  reviewApi,
  citationApi,
  locationPageApi,
} from '@/lib/api/local-seo';
import type {
  CreateGbpProfileRequest,
  UpdateGbpProfileRequest,
  CreateGbpPostRequest,
  GenerateReviewResponseRequest,
  RespondToReviewRequest,
  CreateCitationRequest,
  CreateLocationPageRequest,
  UpdateLocationPageRequest,
} from '@/types/local-seo';
import { toast } from 'sonner';

// ============================================
// Query Keys
// ============================================

export const localSeoKeys = {
  all: ['local-seo'] as const,
  dashboard: (orgId: string) => [...localSeoKeys.all, 'dashboard', orgId] as const,
  gbpProfiles: (orgId: string) => [...localSeoKeys.all, 'gbp-profiles', orgId] as const,
  gbpProfile: (orgId: string, profileId: string) => [...localSeoKeys.gbpProfiles(orgId), profileId] as const,
  gbpPosts: (orgId: string, profileId: string) => [...localSeoKeys.gbpProfile(orgId, profileId), 'posts'] as const,
  gbpPost: (orgId: string, profileId: string, postId: string) => [...localSeoKeys.gbpPosts(orgId, profileId), postId] as const,
  gbpPostStats: (orgId: string, profileId: string) => [...localSeoKeys.gbpPosts(orgId, profileId), 'stats'] as const,
  reviews: (orgId: string) => [...localSeoKeys.all, 'reviews', orgId] as const,
  review: (orgId: string, reviewId: string) => [...localSeoKeys.reviews(orgId), reviewId] as const,
  reviewAnalytics: (orgId: string) => [...localSeoKeys.reviews(orgId), 'analytics'] as const,
  needsAttention: (orgId: string) => [...localSeoKeys.reviews(orgId), 'needs-attention'] as const,
  citations: (orgId: string) => [...localSeoKeys.all, 'citations', orgId] as const,
  citation: (orgId: string, citationId: string) => [...localSeoKeys.citations(orgId), citationId] as const,
  directories: () => [...localSeoKeys.all, 'directories'] as const,
  recommendedDirectories: (orgId: string) => [...localSeoKeys.directories(), 'recommended', orgId] as const,
  locationPages: (orgId: string) => [...localSeoKeys.all, 'location-pages', orgId] as const,
  locationPage: (orgId: string, pageId: string) => [...localSeoKeys.locationPages(orgId), pageId] as const,
  locationPageStats: (orgId: string) => [...localSeoKeys.locationPages(orgId), 'stats'] as const,
};

// ============================================
// Dashboard Hooks
// ============================================

export function useLocalSeoDashboard(orgId: string) {
  return useQuery({
    queryKey: localSeoKeys.dashboard(orgId),
    queryFn: () => localSeoApi.getDashboard(orgId),
    enabled: !!orgId,
  });
}

// ============================================
// GBP Profile Hooks
// ============================================

export function useGbpProfiles(orgId: string) {
  return useQuery({
    queryKey: localSeoKeys.gbpProfiles(orgId),
    queryFn: () => gbpProfileApi.list(orgId),
    enabled: !!orgId,
  });
}

export function useGbpProfile(orgId: string, profileId: string, options?: { enabled?: boolean }) {
  return useQuery({
    queryKey: localSeoKeys.gbpProfile(orgId, profileId),
    queryFn: () => gbpProfileApi.get(orgId, profileId),
    enabled: (options?.enabled ?? true) && !!orgId && !!profileId,
  });
}

export function useCreateGbpProfile(orgId: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (data: CreateGbpProfileRequest) => gbpProfileApi.create(orgId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: localSeoKeys.gbpProfiles(orgId) });
      queryClient.invalidateQueries({ queryKey: localSeoKeys.dashboard(orgId) });
      toast.success('GBP Profile created successfully');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to create profile');
    },
  });
}

export function useUpdateGbpProfile(orgId: string, profileId: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (data: UpdateGbpProfileRequest) => gbpProfileApi.update(orgId, profileId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: localSeoKeys.gbpProfile(orgId, profileId) });
      queryClient.invalidateQueries({ queryKey: localSeoKeys.gbpProfiles(orgId) });
      queryClient.invalidateQueries({ queryKey: localSeoKeys.dashboard(orgId) });
      toast.success('Profile updated successfully');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to update profile');
    },
  });
}

export function useDeleteGbpProfile(orgId: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (profileId: string) => gbpProfileApi.delete(orgId, profileId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: localSeoKeys.gbpProfiles(orgId) });
      queryClient.invalidateQueries({ queryKey: localSeoKeys.dashboard(orgId) });
      toast.success('Profile deleted successfully');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to delete profile');
    },
  });
}

export function useSyncGbpProfile(orgId: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (profileId: string) => gbpProfileApi.sync(orgId, profileId),
    onSuccess: (_, profileId) => {
      queryClient.invalidateQueries({ queryKey: localSeoKeys.gbpProfile(orgId, profileId) });
      queryClient.invalidateQueries({ queryKey: localSeoKeys.gbpProfiles(orgId) });
      toast.success('Profile synced with Google');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to sync profile');
    },
  });
}

// ============================================
// GBP Post Hooks
// ============================================

export function useGbpPosts(orgId: string, profileId: string, options?: { enabled?: boolean; page?: number; size?: number }) {
  return useQuery({
    queryKey: [...localSeoKeys.gbpPosts(orgId, profileId), { page: options?.page, size: options?.size }],
    queryFn: () => gbpPostApi.list(orgId, profileId, { page: options?.page, size: options?.size }),
    enabled: (options?.enabled ?? true) && !!orgId && !!profileId,
  });
}

export function useGbpPostStats(orgId: string, profileId: string, options?: { enabled?: boolean }) {
  return useQuery({
    queryKey: localSeoKeys.gbpPostStats(orgId, profileId),
    queryFn: () => gbpPostApi.getStats(orgId, profileId),
    enabled: (options?.enabled ?? true) && !!orgId && !!profileId,
  });
}

export function useCreateGbpPost(orgId: string, profileId: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (data: CreateGbpPostRequest) => gbpPostApi.create(orgId, profileId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: localSeoKeys.gbpPosts(orgId, profileId) });
      toast.success('Post created successfully');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to create post');
    },
  });
}

export function usePublishGbpPost(orgId: string, profileId: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (postId: string) => gbpPostApi.publish(orgId, profileId, postId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: localSeoKeys.gbpPosts(orgId, profileId) });
      toast.success('Post published successfully');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to publish post');
    },
  });
}

export function useDeleteGbpPost(orgId: string, profileId: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (postId: string) => gbpPostApi.delete(orgId, profileId, postId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: localSeoKeys.gbpPosts(orgId, profileId) });
      toast.success('Post deleted successfully');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to delete post');
    },
  });
}

// ============================================
// Review Hooks
// ============================================

export function useReviews(orgId: string, params?: {
  platform?: string;
  sentiment?: string;
  status?: string;
  minRating?: number;
  maxRating?: number;
  page?: number;
  size?: number;
}) {
  return useQuery({
    queryKey: [...localSeoKeys.reviews(orgId), params],
    queryFn: () => reviewApi.list(orgId, params),
    enabled: !!orgId,
  });
}

export function useReview(orgId: string, reviewId: string) {
  return useQuery({
    queryKey: localSeoKeys.review(orgId, reviewId),
    queryFn: () => reviewApi.get(orgId, reviewId),
    enabled: !!orgId && !!reviewId,
  });
}

export function useReviewAnalytics(orgId: string) {
  return useQuery({
    queryKey: localSeoKeys.reviewAnalytics(orgId),
    queryFn: () => reviewApi.getAnalytics(orgId),
    enabled: !!orgId,
  });
}

export function useReviewsNeedsAttention(orgId: string) {
  return useQuery({
    queryKey: localSeoKeys.needsAttention(orgId),
    queryFn: () => reviewApi.getNeedsAttention(orgId),
    enabled: !!orgId,
  });
}

// Alias for backward compatibility
export const useReviewsNeedingAttention = useReviewsNeedsAttention;

export function useMarkReviewAsRead(orgId: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (reviewId: string) => reviewApi.markAsRead(orgId, reviewId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: localSeoKeys.reviews(orgId) });
    },
  });
}

export function useToggleFeaturedReview(orgId: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (reviewId: string) => reviewApi.toggleFeatured(orgId, reviewId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: localSeoKeys.reviews(orgId) });
      toast.success('Featured status updated');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to update featured status');
    },
  });
}

// Alias for backward compatibility
export const useToggleReviewFeatured = useToggleFeaturedReview;

export function useFlagReview(orgId: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ reviewId, reason }: { reviewId: string; reason: string }) =>
      reviewApi.flag(orgId, reviewId, reason),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: localSeoKeys.reviews(orgId) });
      toast.success('Review flagged');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to flag review');
    },
  });
}

export function useGenerateReviewResponse(orgId: string) {
  return useMutation({
    mutationFn: ({ reviewId, data }: { reviewId: string; data: GenerateReviewResponseRequest }) =>
      reviewApi.generateResponse(orgId, reviewId, data),
  });
}

export function useRespondToReview(orgId: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ reviewId, data }: { reviewId: string; data: RespondToReviewRequest }) =>
      reviewApi.respond(orgId, reviewId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: localSeoKeys.reviews(orgId) });
      queryClient.invalidateQueries({ queryKey: localSeoKeys.dashboard(orgId) });
      toast.success('Response submitted successfully');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to submit response');
    },
  });
}

// ============================================
// Citation Hooks
// ============================================

export function useCitationDirectories(params?: { category?: string; industry?: string }) {
  return useQuery({
    queryKey: [...localSeoKeys.directories(), params],
    queryFn: () => citationApi.getDirectories(params),
  });
}

export function useRecommendedDirectories(orgId: string, limit?: number) {
  return useQuery({
    queryKey: [...localSeoKeys.recommendedDirectories(orgId), limit],
    queryFn: () => citationApi.getRecommendedDirectories(orgId, limit),
    enabled: !!orgId,
  });
}

export function useCitations(orgId: string, params?: {
  status?: string;
  hasIssues?: boolean;
  page?: number;
  size?: number;
}) {
  return useQuery({
    queryKey: [...localSeoKeys.citations(orgId), params],
    queryFn: () => citationApi.list(orgId, params),
    enabled: !!orgId,
  });
}

export function useCitation(orgId: string, citationId: string) {
  return useQuery({
    queryKey: localSeoKeys.citation(orgId, citationId),
    queryFn: () => citationApi.get(orgId, citationId),
    enabled: !!orgId && !!citationId,
  });
}

export function useCreateCitation(orgId: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (data: CreateCitationRequest) => citationApi.create(orgId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: localSeoKeys.citations(orgId) });
      queryClient.invalidateQueries({ queryKey: localSeoKeys.dashboard(orgId) });
      toast.success('Citation created successfully');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to create citation');
    },
  });
}

export function useUpdateCitation(orgId: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ citationId, data }: { citationId: string; data: CreateCitationRequest }) =>
      citationApi.update(orgId, citationId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: localSeoKeys.citations(orgId) });
      toast.success('Citation updated successfully');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to update citation');
    },
  });
}

export function useDeleteCitation(orgId: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (citationId: string) => citationApi.delete(orgId, citationId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: localSeoKeys.citations(orgId) });
      queryClient.invalidateQueries({ queryKey: localSeoKeys.dashboard(orgId) });
      toast.success('Citation deleted successfully');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to delete citation');
    },
  });
}

export function useSubmitCitation(orgId: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (citationId: string) => citationApi.submit(orgId, citationId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: localSeoKeys.citations(orgId) });
      toast.success('Citation submitted successfully');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to submit citation');
    },
  });
}

export function useRunNapAudit(orgId: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: () => citationApi.runNapAudit(orgId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: localSeoKeys.citations(orgId) });
      queryClient.invalidateQueries({ queryKey: localSeoKeys.dashboard(orgId) });
      toast.success('NAP audit completed');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to run NAP audit');
    },
  });
}

// ============================================
// Location Page Hooks
// ============================================

export function useLocationPages(orgId: string, params?: {
  status?: string;
  pageType?: string;
  page?: number;
  size?: number;
}) {
  return useQuery({
    queryKey: [...localSeoKeys.locationPages(orgId), params],
    queryFn: () => locationPageApi.list(orgId, params),
    enabled: !!orgId,
  });
}

export function useLocationPage(orgId: string, pageId: string) {
  return useQuery({
    queryKey: localSeoKeys.locationPage(orgId, pageId),
    queryFn: () => locationPageApi.get(orgId, pageId),
    enabled: !!orgId && !!pageId,
  });
}

export function useLocationPageStats(orgId: string) {
  return useQuery({
    queryKey: localSeoKeys.locationPageStats(orgId),
    queryFn: () => locationPageApi.getStats(orgId),
    enabled: !!orgId,
  });
}

export function useCreateLocationPage(orgId: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (data: CreateLocationPageRequest) => locationPageApi.create(orgId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: localSeoKeys.locationPages(orgId) });
      queryClient.invalidateQueries({ queryKey: localSeoKeys.dashboard(orgId) });
      toast.success('Location page created successfully');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to create location page');
    },
  });
}

export function useUpdateLocationPage(orgId: string, pageId: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (data: UpdateLocationPageRequest) => locationPageApi.update(orgId, pageId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: localSeoKeys.locationPage(orgId, pageId) });
      queryClient.invalidateQueries({ queryKey: localSeoKeys.locationPages(orgId) });
      toast.success('Location page updated successfully');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to update location page');
    },
  });
}

export function useDeleteLocationPage(orgId: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (pageId: string) => locationPageApi.delete(orgId, pageId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: localSeoKeys.locationPages(orgId) });
      queryClient.invalidateQueries({ queryKey: localSeoKeys.dashboard(orgId) });
      toast.success('Location page deleted successfully');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to delete location page');
    },
  });
}

export function usePublishLocationPage(orgId: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (pageId: string) => locationPageApi.publish(orgId, pageId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: localSeoKeys.locationPages(orgId) });
      toast.success('Location page published successfully');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to publish location page');
    },
  });
}

export function useUnpublishLocationPage(orgId: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (pageId: string) => locationPageApi.unpublish(orgId, pageId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: localSeoKeys.locationPages(orgId) });
      toast.success('Location page unpublished');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to unpublish location page');
    },
  });
}

export function useArchiveLocationPage(orgId: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (pageId: string) => locationPageApi.archive(orgId, pageId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: localSeoKeys.locationPages(orgId) });
      toast.success('Location page archived');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to archive location page');
    },
  });
}

export function useGenerateLocationContent(orgId: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (pageId: string) => locationPageApi.generateContent(orgId, pageId),
    onSuccess: (_, pageId) => {
      queryClient.invalidateQueries({ queryKey: localSeoKeys.locationPage(orgId, pageId) });
      queryClient.invalidateQueries({ queryKey: localSeoKeys.locationPages(orgId) });
      toast.success('Content generated successfully');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to generate content');
    },
  });
}

export function useGenerateLocationPageContent(orgId: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (pageId: string) => locationPageApi.generateContent(orgId, pageId),
    onSuccess: (_, pageId) => {
      queryClient.invalidateQueries({ queryKey: localSeoKeys.locationPage(orgId, pageId) });
      toast.success('Content generated successfully');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to generate content');
    },
  });
}
