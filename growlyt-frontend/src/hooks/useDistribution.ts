/**
 * Distribution Module React Query Hooks - MOD-11
 */
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { toast } from 'sonner';
import { useAuthStore } from '@/stores/authStore';
import { useDistributionStore } from '@/stores/distributionStore';
import {
  socialAccountsApi,
  socialPostsApi,
  repurposingApi,
  socialAnalyticsApi,
  emailIntegrationApi,
  newsletterApi,
  syndicationApi,
  distributionDashboardApi,
} from '@/lib/api/distribution';
import type {
  SocialPlatform,
  OAuthInitRequest,
  OAuthCallbackRequest,
  UpdateAccountRequest,
  CreatePostRequest,
  BulkCreatePostRequest,
  UpdatePostRequest,
  GenerateContentRequest,
  GenerateFromPageRequest,
  ApproveContentRequest,
  ConnectEmailRequest,
  UpdateIntegrationRequest,
  CreateNewsletterRequest,
  UpdateNewsletterRequest,
  ScheduleNewsletterRequest,
  TestEmailRequest,
  CreateFromPageRequest,
  CreateChannelRequest,
  UpdateChannelRequest,
  SubmitContentRequest,
  HaroResponseRequest,
  MediumPublishRequest,
  LinkedInPublishRequest,
  RepurposedContentStatus,
  SocialPostStatus,
  NewsletterStatus,
} from '@/types/distribution';

// ============================================
// Query Keys
// ============================================

export const distributionQueryKeys = {
  socialAccounts: {
    all: (orgId: string) => ['distribution', 'social-accounts', orgId] as const,
    list: (orgId: string) => ['distribution', 'social-accounts', orgId, 'list'] as const,
    active: (orgId: string) => ['distribution', 'social-accounts', orgId, 'active'] as const,
    detail: (orgId: string, id: string) => ['distribution', 'social-accounts', orgId, id] as const,
    summary: (orgId: string) => ['distribution', 'social-accounts', orgId, 'summary'] as const,
    health: (orgId: string, id: string) => ['distribution', 'social-accounts', orgId, id, 'health'] as const,
  },
  posts: {
    all: (orgId: string) => ['distribution', 'posts', orgId] as const,
    list: (orgId: string, filters?: Record<string, unknown>) => ['distribution', 'posts', orgId, 'list', filters] as const,
    detail: (orgId: string, id: string) => ['distribution', 'posts', orgId, id] as const,
    calendar: (orgId: string, startDate: string, endDate: string, platform?: string) =>
      ['distribution', 'posts', orgId, 'calendar', startDate, endDate, platform] as const,
    upcoming: (orgId: string) => ['distribution', 'posts', orgId, 'upcoming'] as const,
    optimalTimes: (orgId: string, platform?: string) => ['distribution', 'posts', orgId, 'optimal-times', platform] as const,
  },
  repurposing: {
    all: (orgId: string) => ['distribution', 'repurposing', orgId] as const,
    suggestions: (orgId: string, filters?: Record<string, unknown>) =>
      ['distribution', 'repurposing', orgId, 'suggestions', filters] as const,
    detail: (orgId: string, id: string) => ['distribution', 'repurposing', orgId, id] as const,
    summary: (orgId: string) => ['distribution', 'repurposing', orgId, 'summary'] as const,
    contentTypes: (orgId: string) => ['distribution', 'repurposing', orgId, 'content-types'] as const,
  },
  analytics: {
    all: (orgId: string) => ['distribution', 'analytics', orgId] as const,
    dashboard: (orgId: string, startDate: string, endDate: string) =>
      ['distribution', 'analytics', orgId, 'dashboard', startDate, endDate] as const,
    overview: (orgId: string, startDate: string, endDate: string) =>
      ['distribution', 'analytics', orgId, 'overview', startDate, endDate] as const,
    byPlatform: (orgId: string, startDate: string, endDate: string) =>
      ['distribution', 'analytics', orgId, 'by-platform', startDate, endDate] as const,
    timeline: (orgId: string, startDate: string, endDate: string, granularity?: string) =>
      ['distribution', 'analytics', orgId, 'timeline', startDate, endDate, granularity] as const,
    topPosts: (orgId: string, startDate: string, endDate: string) =>
      ['distribution', 'analytics', orgId, 'top-posts', startDate, endDate] as const,
    heatmap: (orgId: string, platform?: string) => ['distribution', 'analytics', orgId, 'heatmap', platform] as const,
    insights: (orgId: string) => ['distribution', 'analytics', orgId, 'insights'] as const,
  },
  email: {
    all: (orgId: string) => ['distribution', 'email', orgId] as const,
    integrations: (orgId: string) => ['distribution', 'email', orgId, 'integrations'] as const,
    detail: (orgId: string, id: string) => ['distribution', 'email', orgId, id] as const,
    summary: (orgId: string) => ['distribution', 'email', orgId, 'summary'] as const,
    platforms: (orgId: string) => ['distribution', 'email', orgId, 'platforms'] as const,
  },
  newsletters: {
    all: (orgId: string) => ['distribution', 'newsletters', orgId] as const,
    list: (orgId: string, filters?: Record<string, unknown>) =>
      ['distribution', 'newsletters', orgId, 'list', filters] as const,
    detail: (orgId: string, id: string) => ['distribution', 'newsletters', orgId, id] as const,
    analytics: (orgId: string, id: string) => ['distribution', 'newsletters', orgId, id, 'analytics'] as const,
    preview: (orgId: string, id: string) => ['distribution', 'newsletters', orgId, id, 'preview'] as const,
    templates: (orgId: string) => ['distribution', 'newsletters', orgId, 'templates'] as const,
  },
  syndication: {
    all: (orgId: string) => ['distribution', 'syndication', orgId] as const,
    channels: (orgId: string) => ['distribution', 'syndication', orgId, 'channels'] as const,
    channelDetail: (orgId: string, id: string) => ['distribution', 'syndication', orgId, 'channels', id] as const,
    submissions: (orgId: string, filters?: Record<string, unknown>) =>
      ['distribution', 'syndication', orgId, 'submissions', filters] as const,
    submissionDetail: (orgId: string, id: string) => ['distribution', 'syndication', orgId, 'submissions', id] as const,
    summary: (orgId: string) => ['distribution', 'syndication', orgId, 'summary'] as const,
    haro: (orgId: string) => ['distribution', 'syndication', orgId, 'haro'] as const,
  },
  dashboard: (orgId: string) => ['distribution', 'dashboard', orgId] as const,
};

// ============================================
// Distribution Dashboard Hooks
// ============================================

export function useDistributionDashboard() {
  const organization = useAuthStore((s) => s.organization);
  const setDashboard = useDistributionStore((s) => s.setDashboard);

  return useQuery({
    queryKey: distributionQueryKeys.dashboard(organization?.id || ''),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      const dashboard = await distributionDashboardApi.get(organization.id);
      setDashboard(dashboard);
      return dashboard;
    },
    enabled: !!organization?.id,
    staleTime: 30000,
  });
}

// ============================================
// Social Account Hooks
// ============================================

export function useSocialAccounts() {
  const organization = useAuthStore((s) => s.organization);
  const setSocialAccounts = useDistributionStore((s) => s.setSocialAccounts);

  return useQuery({
    queryKey: distributionQueryKeys.socialAccounts.list(organization?.id || ''),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      const accounts = await socialAccountsApi.list(organization.id);
      setSocialAccounts(accounts);
      return accounts;
    },
    enabled: !!organization?.id,
  });
}

export function useActiveSocialAccounts() {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: distributionQueryKeys.socialAccounts.active(organization?.id || ''),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return socialAccountsApi.getActive(organization.id);
    },
    enabled: !!organization?.id,
  });
}

export function useSocialAccount(accountId: string) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: distributionQueryKeys.socialAccounts.detail(organization?.id || '', accountId),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return socialAccountsApi.get(organization.id, accountId);
    },
    enabled: !!organization?.id && !!accountId,
  });
}

export function useSocialAccountsSummary() {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: distributionQueryKeys.socialAccounts.summary(organization?.id || ''),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return socialAccountsApi.getSummary(organization.id);
    },
    enabled: !!organization?.id,
    staleTime: 60000,
  });
}

export function useAccountHealth(accountId: string) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: distributionQueryKeys.socialAccounts.health(organization?.id || '', accountId),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return socialAccountsApi.checkHealth(organization.id, accountId);
    },
    enabled: !!organization?.id && !!accountId,
  });
}

export function useInitiateOAuth() {
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (data: OAuthInitRequest) => {
      if (!organization?.id) throw new Error('No organization');
      return socialAccountsApi.initiateOAuth(organization.id, data);
    },
    onSuccess: (result) => {
      // Redirect to OAuth authorization URL
      window.location.href = result.authorizationUrl;
    },
    onError: () => {
      toast.error('Failed to initiate OAuth connection');
    },
  });
}

export function useCompleteOAuth() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const addSocialAccount = useDistributionStore((s) => s.addSocialAccount);

  return useMutation({
    mutationFn: async (data: OAuthCallbackRequest) => {
      if (!organization?.id) throw new Error('No organization');
      return socialAccountsApi.completeOAuth(organization.id, data);
    },
    onSuccess: (account) => {
      addSocialAccount(account);
      queryClient.invalidateQueries({ queryKey: distributionQueryKeys.socialAccounts.all(organization?.id || '') });
      toast.success(`${account.platform} account connected successfully`);
    },
    onError: () => {
      toast.error('Failed to complete OAuth connection');
    },
  });
}

export function useUpdateSocialAccount() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const updateSocialAccount = useDistributionStore((s) => s.updateSocialAccount);

  return useMutation({
    mutationFn: async ({ accountId, data }: { accountId: string; data: UpdateAccountRequest }) => {
      if (!organization?.id) throw new Error('No organization');
      return socialAccountsApi.update(organization.id, accountId, data);
    },
    onSuccess: (account) => {
      updateSocialAccount(account);
      queryClient.invalidateQueries({ queryKey: distributionQueryKeys.socialAccounts.all(organization?.id || '') });
      toast.success('Account updated');
    },
    onError: () => {
      toast.error('Failed to update account');
    },
  });
}

export function useRefreshToken() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const updateSocialAccount = useDistributionStore((s) => s.updateSocialAccount);

  return useMutation({
    mutationFn: async (accountId: string) => {
      if (!organization?.id) throw new Error('No organization');
      return socialAccountsApi.refreshToken(organization.id, accountId);
    },
    onSuccess: (account) => {
      updateSocialAccount(account);
      queryClient.invalidateQueries({ queryKey: distributionQueryKeys.socialAccounts.all(organization?.id || '') });
      toast.success('Token refreshed');
    },
    onError: () => {
      toast.error('Failed to refresh token');
    },
  });
}

export function useDisconnectAccount() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const removeSocialAccount = useDistributionStore((s) => s.removeSocialAccount);

  return useMutation({
    mutationFn: async (accountId: string) => {
      if (!organization?.id) throw new Error('No organization');
      await socialAccountsApi.disconnect(organization.id, accountId);
      return accountId;
    },
    onSuccess: (accountId) => {
      removeSocialAccount(accountId);
      queryClient.invalidateQueries({ queryKey: distributionQueryKeys.socialAccounts.all(organization?.id || '') });
      toast.success('Account disconnected');
    },
    onError: () => {
      toast.error('Failed to disconnect account');
    },
  });
}

// ============================================
// Social Post Hooks
// ============================================

export function useSocialPosts(params?: {
  status?: SocialPostStatus;
  platform?: SocialPlatform;
  page?: number;
  size?: number;
}) {
  const organization = useAuthStore((s) => s.organization);
  const setSocialPosts = useDistributionStore((s) => s.setSocialPosts);

  return useQuery({
    queryKey: distributionQueryKeys.posts.list(organization?.id || '', params),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      const result = await socialPostsApi.list(organization.id, params);
      setSocialPosts(result.content);
      return result;
    },
    enabled: !!organization?.id,
  });
}

export function useSocialPost(postId: string) {
  const organization = useAuthStore((s) => s.organization);
  const setSelectedPost = useDistributionStore((s) => s.setSelectedPost);

  return useQuery({
    queryKey: distributionQueryKeys.posts.detail(organization?.id || '', postId),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      const post = await socialPostsApi.get(organization.id, postId);
      setSelectedPost(post);
      return post;
    },
    enabled: !!organization?.id && !!postId,
  });
}

export function usePostCalendar(startDate: string, endDate: string, platform?: string) {
  const organization = useAuthStore((s) => s.organization);
  const setCalendarData = useDistributionStore((s) => s.setCalendarData);

  return useQuery({
    queryKey: distributionQueryKeys.posts.calendar(organization?.id || '', startDate, endDate, platform),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      const calendar = await socialPostsApi.getCalendar(organization.id, startDate, endDate, platform);
      setCalendarData(calendar);
      return calendar;
    },
    enabled: !!organization?.id && !!startDate && !!endDate,
  });
}

export function useUpcomingPosts(limit?: number) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: distributionQueryKeys.posts.upcoming(organization?.id || ''),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return socialPostsApi.getUpcoming(organization.id, limit);
    },
    enabled: !!organization?.id,
  });
}

export function useOptimalPostingTimes(platform?: SocialPlatform) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: distributionQueryKeys.posts.optimalTimes(organization?.id || '', platform),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return socialPostsApi.getOptimalTimes(organization.id, platform);
    },
    enabled: !!organization?.id,
    staleTime: 300000, // 5 minutes
  });
}

export function useCreatePost() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const addPost = useDistributionStore((s) => s.addPost);

  return useMutation({
    mutationFn: async (data: CreatePostRequest) => {
      if (!organization?.id) throw new Error('No organization');
      return socialPostsApi.create(organization.id, data);
    },
    onSuccess: (post) => {
      addPost(post);
      queryClient.invalidateQueries({ queryKey: distributionQueryKeys.posts.all(organization?.id || '') });
      toast.success(post.status === 'scheduled' ? 'Post scheduled' : 'Post created');
    },
    onError: () => {
      toast.error('Failed to create post');
    },
  });
}

export function useCreateBulkPosts() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (data: BulkCreatePostRequest) => {
      if (!organization?.id) throw new Error('No organization');
      return socialPostsApi.createBulk(organization.id, data);
    },
    onSuccess: (posts) => {
      queryClient.invalidateQueries({ queryKey: distributionQueryKeys.posts.all(organization?.id || '') });
      toast.success(`${posts.length} posts created`);
    },
    onError: () => {
      toast.error('Failed to create posts');
    },
  });
}

export function useUpdatePost() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const updatePost = useDistributionStore((s) => s.updatePost);

  return useMutation({
    mutationFn: async ({ postId, data }: { postId: string; data: UpdatePostRequest }) => {
      if (!organization?.id) throw new Error('No organization');
      return socialPostsApi.update(organization.id, postId, data);
    },
    onSuccess: (post) => {
      updatePost(post);
      queryClient.invalidateQueries({ queryKey: distributionQueryKeys.posts.all(organization?.id || '') });
      toast.success('Post updated');
    },
    onError: () => {
      toast.error('Failed to update post');
    },
  });
}

export function useDeletePost() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const removePost = useDistributionStore((s) => s.removePost);

  return useMutation({
    mutationFn: async (postId: string) => {
      if (!organization?.id) throw new Error('No organization');
      await socialPostsApi.delete(organization.id, postId);
      return postId;
    },
    onSuccess: (postId) => {
      removePost(postId);
      queryClient.invalidateQueries({ queryKey: distributionQueryKeys.posts.all(organization?.id || '') });
      toast.success('Post deleted');
    },
    onError: () => {
      toast.error('Failed to delete post');
    },
  });
}

export function usePublishPostNow() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const updatePost = useDistributionStore((s) => s.updatePost);

  return useMutation({
    mutationFn: async (postId: string) => {
      if (!organization?.id) throw new Error('No organization');
      return socialPostsApi.publishNow(organization.id, postId);
    },
    onSuccess: (post) => {
      updatePost(post);
      queryClient.invalidateQueries({ queryKey: distributionQueryKeys.posts.all(organization?.id || '') });
      toast.success('Post published');
    },
    onError: () => {
      toast.error('Failed to publish post');
    },
  });
}

export function useRetryPost() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const updatePost = useDistributionStore((s) => s.updatePost);

  return useMutation({
    mutationFn: async (postId: string) => {
      if (!organization?.id) throw new Error('No organization');
      return socialPostsApi.retry(organization.id, postId);
    },
    onSuccess: (post) => {
      updatePost(post);
      queryClient.invalidateQueries({ queryKey: distributionQueryKeys.posts.all(organization?.id || '') });
      toast.success('Retrying post...');
    },
    onError: () => {
      toast.error('Failed to retry post');
    },
  });
}

// ============================================
// Content Repurposing Hooks
// ============================================

export function useRepurposingSuggestions(params?: { status?: RepurposedContentStatus; page?: number; size?: number }) {
  const organization = useAuthStore((s) => s.organization);
  const setRepurposedContent = useDistributionStore((s) => s.setRepurposedContent);

  return useQuery({
    queryKey: distributionQueryKeys.repurposing.suggestions(organization?.id || '', params),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      const suggestions = await repurposingApi.getSuggestions(organization.id, params);
      setRepurposedContent(suggestions);
      return suggestions;
    },
    enabled: !!organization?.id,
  });
}

export function useRepurposingSuggestion(suggestionId: string) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: distributionQueryKeys.repurposing.detail(organization?.id || '', suggestionId),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return repurposingApi.getSuggestion(organization.id, suggestionId);
    },
    enabled: !!organization?.id && !!suggestionId,
  });
}

export function useRepurposingSummary() {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: distributionQueryKeys.repurposing.summary(organization?.id || ''),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return repurposingApi.getSuggestionsSummary(organization.id);
    },
    enabled: !!organization?.id,
    staleTime: 60000,
  });
}

export function useContentTypes() {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: distributionQueryKeys.repurposing.contentTypes(organization?.id || ''),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return repurposingApi.getContentTypes(organization.id);
    },
    enabled: !!organization?.id,
    staleTime: 600000, // 10 minutes
  });
}

export function useGenerateRepurposedContent() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (data: GenerateContentRequest) => {
      if (!organization?.id) throw new Error('No organization');
      return repurposingApi.generate(organization.id, data);
    },
    onSuccess: (suggestions) => {
      queryClient.invalidateQueries({ queryKey: distributionQueryKeys.repurposing.all(organization?.id || '') });
      toast.success(`Generated ${suggestions.length} content suggestions`);
    },
    onError: () => {
      toast.error('Failed to generate content');
    },
  });
}

export function useGenerateFromPage() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (data: GenerateFromPageRequest) => {
      if (!organization?.id) throw new Error('No organization');
      return repurposingApi.generateFromPage(organization.id, data);
    },
    onSuccess: (suggestions) => {
      queryClient.invalidateQueries({ queryKey: distributionQueryKeys.repurposing.all(organization?.id || '') });
      toast.success(`Generated ${suggestions.length} content suggestions from page`);
    },
    onError: () => {
      toast.error('Failed to generate content from page');
    },
  });
}

export function useApproveSuggestion() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const updateRepurposedContent = useDistributionStore((s) => s.updateRepurposedContent);

  return useMutation({
    mutationFn: async ({ suggestionId, data }: { suggestionId: string; data: ApproveContentRequest }) => {
      if (!organization?.id) throw new Error('No organization');
      return repurposingApi.approve(organization.id, suggestionId, data);
    },
    onSuccess: (content) => {
      updateRepurposedContent(content);
      queryClient.invalidateQueries({ queryKey: distributionQueryKeys.repurposing.all(organization?.id || '') });
      toast.success('Content approved');
    },
    onError: () => {
      toast.error('Failed to approve content');
    },
  });
}

export function useRejectSuggestion() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const updateRepurposedContent = useDistributionStore((s) => s.updateRepurposedContent);

  return useMutation({
    mutationFn: async ({ suggestionId, reason }: { suggestionId: string; reason?: string }) => {
      if (!organization?.id) throw new Error('No organization');
      return repurposingApi.reject(organization.id, suggestionId, reason);
    },
    onSuccess: (content) => {
      updateRepurposedContent(content);
      queryClient.invalidateQueries({ queryKey: distributionQueryKeys.repurposing.all(organization?.id || '') });
      toast.success('Content rejected');
    },
    onError: () => {
      toast.error('Failed to reject content');
    },
  });
}

export function useRegenerateSuggestion() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const updateRepurposedContent = useDistributionStore((s) => s.updateRepurposedContent);

  return useMutation({
    mutationFn: async ({ suggestionId, instructions }: { suggestionId: string; instructions?: string }) => {
      if (!organization?.id) throw new Error('No organization');
      return repurposingApi.regenerate(organization.id, suggestionId, instructions);
    },
    onSuccess: (content) => {
      updateRepurposedContent(content);
      queryClient.invalidateQueries({ queryKey: distributionQueryKeys.repurposing.all(organization?.id || '') });
      toast.success('Content regenerated');
    },
    onError: () => {
      toast.error('Failed to regenerate content');
    },
  });
}

// ============================================
// Social Analytics Hooks
// ============================================

export function useSocialAnalyticsDashboard(startDate: string, endDate: string) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: distributionQueryKeys.analytics.dashboard(organization?.id || '', startDate, endDate),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return socialAnalyticsApi.getDashboard(organization.id, startDate, endDate);
    },
    enabled: !!organization?.id && !!startDate && !!endDate,
    staleTime: 60000,
  });
}

export function useAnalyticsOverview(startDate: string, endDate: string) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: distributionQueryKeys.analytics.overview(organization?.id || '', startDate, endDate),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return socialAnalyticsApi.getOverview(organization.id, startDate, endDate);
    },
    enabled: !!organization?.id && !!startDate && !!endDate,
  });
}

export function useAnalyticsByPlatform(startDate: string, endDate: string) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: distributionQueryKeys.analytics.byPlatform(organization?.id || '', startDate, endDate),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return socialAnalyticsApi.getByPlatform(organization.id, startDate, endDate);
    },
    enabled: !!organization?.id && !!startDate && !!endDate,
  });
}

export function useAnalyticsTimeline(startDate: string, endDate: string, granularity?: string) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: distributionQueryKeys.analytics.timeline(organization?.id || '', startDate, endDate, granularity),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return socialAnalyticsApi.getTimeline(organization.id, startDate, endDate, granularity);
    },
    enabled: !!organization?.id && !!startDate && !!endDate,
  });
}

export function useTopPosts(startDate: string, endDate: string, limit?: number, sortBy?: string) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: distributionQueryKeys.analytics.topPosts(organization?.id || '', startDate, endDate),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return socialAnalyticsApi.getTopPosts(organization.id, startDate, endDate, limit, sortBy);
    },
    enabled: !!organization?.id && !!startDate && !!endDate,
  });
}

export function useEngagementHeatmap(platform?: SocialPlatform) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: distributionQueryKeys.analytics.heatmap(organization?.id || '', platform),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return socialAnalyticsApi.getHeatmap(organization.id, platform);
    },
    enabled: !!organization?.id,
    staleTime: 300000,
  });
}

export function usePostingInsights() {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: distributionQueryKeys.analytics.insights(organization?.id || ''),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return socialAnalyticsApi.getPostingInsights(organization.id);
    },
    enabled: !!organization?.id,
    staleTime: 300000,
  });
}

export function useSyncAnalytics() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (accountId?: string) => {
      if (!organization?.id) throw new Error('No organization');
      return socialAnalyticsApi.syncAnalytics(organization.id, accountId);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: distributionQueryKeys.analytics.all(organization?.id || '') });
      toast.success('Analytics sync started');
    },
    onError: () => {
      toast.error('Failed to sync analytics');
    },
  });
}

// ============================================
// Email Integration Hooks
// ============================================

export function useEmailIntegrations() {
  const organization = useAuthStore((s) => s.organization);
  const setEmailIntegrations = useDistributionStore((s) => s.setEmailIntegrations);

  return useQuery({
    queryKey: distributionQueryKeys.email.integrations(organization?.id || ''),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      const integrations = await emailIntegrationApi.list(organization.id);
      setEmailIntegrations(integrations);
      return integrations;
    },
    enabled: !!organization?.id,
  });
}

export function useEmailIntegrationSummary() {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: distributionQueryKeys.email.summary(organization?.id || ''),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return emailIntegrationApi.getSummary(organization.id);
    },
    enabled: !!organization?.id,
    staleTime: 60000,
  });
}

export function useAvailableEmailPlatforms() {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: distributionQueryKeys.email.platforms(organization?.id || ''),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return emailIntegrationApi.getAvailablePlatforms(organization.id);
    },
    enabled: !!organization?.id,
    staleTime: 600000,
  });
}

export function useConnectEmailPlatform() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const addEmailIntegration = useDistributionStore((s) => s.addEmailIntegration);

  return useMutation({
    mutationFn: async (data: ConnectEmailRequest) => {
      if (!organization?.id) throw new Error('No organization');
      return emailIntegrationApi.connect(organization.id, data);
    },
    onSuccess: (integration) => {
      addEmailIntegration(integration);
      queryClient.invalidateQueries({ queryKey: distributionQueryKeys.email.all(organization?.id || '') });
      toast.success(`${integration.platformLabel} connected successfully`);
    },
    onError: () => {
      toast.error('Failed to connect email platform');
    },
  });
}

export function useUpdateEmailIntegration() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const updateEmailIntegration = useDistributionStore((s) => s.updateEmailIntegration);

  return useMutation({
    mutationFn: async ({ integrationId, data }: { integrationId: string; data: UpdateIntegrationRequest }) => {
      if (!organization?.id) throw new Error('No organization');
      return emailIntegrationApi.update(organization.id, integrationId, data);
    },
    onSuccess: (integration) => {
      updateEmailIntegration(integration);
      queryClient.invalidateQueries({ queryKey: distributionQueryKeys.email.all(organization?.id || '') });
      toast.success('Integration updated');
    },
    onError: () => {
      toast.error('Failed to update integration');
    },
  });
}

export function useDisconnectEmailPlatform() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const removeEmailIntegration = useDistributionStore((s) => s.removeEmailIntegration);

  return useMutation({
    mutationFn: async (integrationId: string) => {
      if (!organization?.id) throw new Error('No organization');
      await emailIntegrationApi.disconnect(organization.id, integrationId);
      return integrationId;
    },
    onSuccess: (integrationId) => {
      removeEmailIntegration(integrationId);
      queryClient.invalidateQueries({ queryKey: distributionQueryKeys.email.all(organization?.id || '') });
      toast.success('Platform disconnected');
    },
    onError: () => {
      toast.error('Failed to disconnect platform');
    },
  });
}

export function useSyncEmailLists() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const updateEmailIntegration = useDistributionStore((s) => s.updateEmailIntegration);

  return useMutation({
    mutationFn: async (integrationId: string) => {
      if (!organization?.id) throw new Error('No organization');
      return emailIntegrationApi.syncLists(organization.id, integrationId);
    },
    onSuccess: (integration) => {
      updateEmailIntegration(integration);
      queryClient.invalidateQueries({ queryKey: distributionQueryKeys.email.all(organization?.id || '') });
      toast.success('Lists synced');
    },
    onError: () => {
      toast.error('Failed to sync lists');
    },
  });
}

// ============================================
// Newsletter Hooks
// ============================================

export function useNewsletters(params?: { status?: NewsletterStatus; page?: number; size?: number }) {
  const organization = useAuthStore((s) => s.organization);
  const setNewsletters = useDistributionStore((s) => s.setNewsletters);

  return useQuery({
    queryKey: distributionQueryKeys.newsletters.list(organization?.id || '', params),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      const result = await newsletterApi.list(organization.id, params);
      setNewsletters(result.content);
      return result;
    },
    enabled: !!organization?.id,
  });
}

export function useNewsletter(newsletterId: string) {
  const organization = useAuthStore((s) => s.organization);
  const setSelectedNewsletter = useDistributionStore((s) => s.setSelectedNewsletter);

  return useQuery({
    queryKey: distributionQueryKeys.newsletters.detail(organization?.id || '', newsletterId),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      const newsletter = await newsletterApi.get(organization.id, newsletterId);
      setSelectedNewsletter(newsletter);
      return newsletter;
    },
    enabled: !!organization?.id && !!newsletterId,
  });
}

export function useNewsletterAnalytics(newsletterId: string) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: distributionQueryKeys.newsletters.analytics(organization?.id || '', newsletterId),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return newsletterApi.getAnalytics(organization.id, newsletterId);
    },
    enabled: !!organization?.id && !!newsletterId,
  });
}

export function useNewsletterPreview(newsletterId: string) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: distributionQueryKeys.newsletters.preview(organization?.id || '', newsletterId),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return newsletterApi.preview(organization.id, newsletterId);
    },
    enabled: !!organization?.id && !!newsletterId,
  });
}

export function useNewsletterTemplates() {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: distributionQueryKeys.newsletters.templates(organization?.id || ''),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return newsletterApi.getTemplates(organization.id);
    },
    enabled: !!organization?.id,
    staleTime: 600000,
  });
}

export function useCreateNewsletter() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const addNewsletter = useDistributionStore((s) => s.addNewsletter);

  return useMutation({
    mutationFn: async (data: CreateNewsletterRequest) => {
      if (!organization?.id) throw new Error('No organization');
      return newsletterApi.create(organization.id, data);
    },
    onSuccess: (newsletter) => {
      addNewsletter(newsletter);
      queryClient.invalidateQueries({ queryKey: distributionQueryKeys.newsletters.all(organization?.id || '') });
      toast.success('Newsletter created');
    },
    onError: () => {
      toast.error('Failed to create newsletter');
    },
  });
}

export function useUpdateNewsletter() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const updateNewsletter = useDistributionStore((s) => s.updateNewsletter);

  return useMutation({
    mutationFn: async ({ newsletterId, data }: { newsletterId: string; data: UpdateNewsletterRequest }) => {
      if (!organization?.id) throw new Error('No organization');
      return newsletterApi.update(organization.id, newsletterId, data);
    },
    onSuccess: (newsletter) => {
      updateNewsletter(newsletter);
      queryClient.invalidateQueries({ queryKey: distributionQueryKeys.newsletters.all(organization?.id || '') });
      toast.success('Newsletter saved');
    },
    onError: () => {
      toast.error('Failed to save newsletter');
    },
  });
}

export function useDeleteNewsletter() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const removeNewsletter = useDistributionStore((s) => s.removeNewsletter);

  return useMutation({
    mutationFn: async (newsletterId: string) => {
      if (!organization?.id) throw new Error('No organization');
      await newsletterApi.delete(organization.id, newsletterId);
      return newsletterId;
    },
    onSuccess: (newsletterId) => {
      removeNewsletter(newsletterId);
      queryClient.invalidateQueries({ queryKey: distributionQueryKeys.newsletters.all(organization?.id || '') });
      toast.success('Newsletter deleted');
    },
    onError: () => {
      toast.error('Failed to delete newsletter');
    },
  });
}

export function useScheduleNewsletter() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const updateNewsletter = useDistributionStore((s) => s.updateNewsletter);

  return useMutation({
    mutationFn: async ({ newsletterId, data }: { newsletterId: string; data: ScheduleNewsletterRequest }) => {
      if (!organization?.id) throw new Error('No organization');
      return newsletterApi.schedule(organization.id, newsletterId, data);
    },
    onSuccess: (newsletter) => {
      updateNewsletter(newsletter);
      queryClient.invalidateQueries({ queryKey: distributionQueryKeys.newsletters.all(organization?.id || '') });
      toast.success('Newsletter scheduled');
    },
    onError: () => {
      toast.error('Failed to schedule newsletter');
    },
  });
}

export function useSendNewsletterNow() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const updateNewsletter = useDistributionStore((s) => s.updateNewsletter);

  return useMutation({
    mutationFn: async (newsletterId: string) => {
      if (!organization?.id) throw new Error('No organization');
      return newsletterApi.sendNow(organization.id, newsletterId);
    },
    onSuccess: (newsletter) => {
      updateNewsletter(newsletter);
      queryClient.invalidateQueries({ queryKey: distributionQueryKeys.newsletters.all(organization?.id || '') });
      toast.success('Newsletter sending started');
    },
    onError: () => {
      toast.error('Failed to send newsletter');
    },
  });
}

export function useSendTestEmail() {
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async ({ newsletterId, data }: { newsletterId: string; data: TestEmailRequest }) => {
      if (!organization?.id) throw new Error('No organization');
      return newsletterApi.sendTest(organization.id, newsletterId, data);
    },
    onSuccess: () => {
      toast.success('Test email sent');
    },
    onError: () => {
      toast.error('Failed to send test email');
    },
  });
}

export function useDuplicateNewsletter() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const addNewsletter = useDistributionStore((s) => s.addNewsletter);

  return useMutation({
    mutationFn: async (newsletterId: string) => {
      if (!organization?.id) throw new Error('No organization');
      return newsletterApi.duplicate(organization.id, newsletterId);
    },
    onSuccess: (newsletter) => {
      addNewsletter(newsletter);
      queryClient.invalidateQueries({ queryKey: distributionQueryKeys.newsletters.all(organization?.id || '') });
      toast.success('Newsletter duplicated');
    },
    onError: () => {
      toast.error('Failed to duplicate newsletter');
    },
  });
}

export function useCreateNewsletterFromPage() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);
  const addNewsletter = useDistributionStore((s) => s.addNewsletter);

  return useMutation({
    mutationFn: async (data: CreateFromPageRequest) => {
      if (!organization?.id) throw new Error('No organization');
      return newsletterApi.createFromPage(organization.id, data);
    },
    onSuccess: (newsletter) => {
      addNewsletter(newsletter);
      queryClient.invalidateQueries({ queryKey: distributionQueryKeys.newsletters.all(organization?.id || '') });
      toast.success('Newsletter created from page');
    },
    onError: () => {
      toast.error('Failed to create newsletter from page');
    },
  });
}

// ============================================
// Syndication Hooks
// ============================================

export function useSyndicationChannels() {
  const organization = useAuthStore((s) => s.organization);
  const setSyndicationChannels = useDistributionStore((s) => s.setSyndicationChannels);

  return useQuery({
    queryKey: distributionQueryKeys.syndication.channels(organization?.id || ''),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      const channels = await syndicationApi.getChannels(organization.id);
      setSyndicationChannels(channels);
      return channels;
    },
    enabled: !!organization?.id,
  });
}

export function useSyndicationSummary() {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: distributionQueryKeys.syndication.summary(organization?.id || ''),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return syndicationApi.getSummary(organization.id);
    },
    enabled: !!organization?.id,
    staleTime: 60000,
  });
}

export function useSyndicationSubmissions(params?: { status?: string; channelId?: string; page?: number; size?: number }) {
  const organization = useAuthStore((s) => s.organization);
  const setSyndicationSubmissions = useDistributionStore((s) => s.setSyndicationSubmissions);

  return useQuery({
    queryKey: distributionQueryKeys.syndication.submissions(organization?.id || '', params),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      const result = await syndicationApi.getSubmissions(organization.id, params);
      setSyndicationSubmissions(result.content);
      return result;
    },
    enabled: !!organization?.id,
  });
}

export function useHaroQueries() {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: distributionQueryKeys.syndication.haro(organization?.id || ''),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return syndicationApi.getHaroQueries(organization.id);
    },
    enabled: !!organization?.id,
    staleTime: 300000,
  });
}

export function useSubmitContent() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (data: SubmitContentRequest) => {
      if (!organization?.id) throw new Error('No organization');
      return syndicationApi.submitContent(organization.id, data);
    },
    onSuccess: (submissions) => {
      queryClient.invalidateQueries({ queryKey: distributionQueryKeys.syndication.all(organization?.id || '') });
      toast.success(`Submitted to ${submissions.length} channels`);
    },
    onError: () => {
      toast.error('Failed to submit content');
    },
  });
}

export function useRespondToHaro() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async ({ queryId, data }: { queryId: string; data: HaroResponseRequest }) => {
      if (!organization?.id) throw new Error('No organization');
      return syndicationApi.respondToHaro(organization.id, queryId, data);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: distributionQueryKeys.syndication.haro(organization?.id || '') });
      toast.success('HARO response submitted');
    },
    onError: () => {
      toast.error('Failed to submit HARO response');
    },
  });
}

export function usePublishToMedium() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (data: MediumPublishRequest) => {
      if (!organization?.id) throw new Error('No organization');
      return syndicationApi.publishToMedium(organization.id, data);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: distributionQueryKeys.syndication.all(organization?.id || '') });
      toast.success('Published to Medium');
    },
    onError: () => {
      toast.error('Failed to publish to Medium');
    },
  });
}

export function usePublishToLinkedIn() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (data: LinkedInPublishRequest) => {
      if (!organization?.id) throw new Error('No organization');
      return syndicationApi.publishToLinkedIn(organization.id, data);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: distributionQueryKeys.syndication.all(organization?.id || '') });
      toast.success('Published to LinkedIn');
    },
    onError: () => {
      toast.error('Failed to publish to LinkedIn');
    },
  });
}
