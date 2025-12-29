/**
 * Distribution Module Hooks with Seed Data Fallback - MOD-10
 *
 * SAMPLE DATA INTEGRATION
 * These hooks wrap the original Distribution hooks and provide seed data fallback
 * when the backend returns empty/error responses.
 *
 * Usage: Import these hooks instead of the original useDistribution hooks when
 * you want seed data fallback for visualization.
 */

import { useQuery } from '@tanstack/react-query';
import { useAuthStore } from '@/stores/authStore';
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
import { distributionSeedData } from '@/lib/seed-data/distribution-seed-data';
import { distributionQueryKeys } from './useDistribution';
import type {
  DistributionDashboard,
  SocialAccount,
  SocialAccountsSummary,
  AccountHealth,
  SocialPost,
  SocialPostStatus,
  SocialPlatform,
  PostCalendarResponse,
  OptimalTimeSuggestion,
  RepurposedContent,
  RepurposedContentStatus,
  SuggestionsSummary,
  SocialAnalyticsDashboard,
  OverviewMetrics,
  PlatformMetrics,
  TimelineResponse,
  TopPost,
  HeatmapResponse,
  PostingInsights,
  EmailIntegration,
  IntegrationSummary,
  Newsletter,
  NewsletterStatus,
  NewsletterAnalytics,
  SyndicationChannel,
  SyndicationSubmission,
  SyndicationSummary,
} from '@/types/distribution';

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
// Dashboard Hook with Seed Data
// ============================================

export function useDistributionDashboardWithSeedData() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...distributionQueryKeys.dashboard(orgId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<DistributionDashboard>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const dashboard = await distributionDashboardApi.get(orgId);
        if (dashboard) {
          return { data: dashboard, isFromSeedData: false };
        }
        throw new Error('No dashboard data');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedDashboard = distributionSeedData.createDashboard();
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
// Social Account Hooks with Seed Data
// ============================================

export function useSocialAccountsWithSeedData() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...distributionQueryKeys.socialAccounts.list(orgId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<SocialAccount[]>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const accounts = await socialAccountsApi.list(orgId);
        if (accounts && accounts.length > 0) {
          return { data: accounts, isFromSeedData: false };
        }
        throw new Error('No accounts');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedAccounts = distributionSeedData.createSocialAccounts(4);
          return { data: seedAccounts, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!orgId,
  });
}

export function useSocialAccountWithSeedData(accountId: string) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...distributionQueryKeys.socialAccounts.detail(orgId, accountId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<SocialAccount>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const account = await socialAccountsApi.get(orgId, accountId);
        if (account) {
          return { data: account, isFromSeedData: false };
        }
        throw new Error('Account not found');
      } catch (error) {
        if (shouldUseSeedData()) {
          const index = parseInt(accountId.replace('account-', '')) - 1 || 0;
          const seedAccount = distributionSeedData.createSocialAccount(index);
          seedAccount.id = accountId;
          return { data: seedAccount, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!orgId && !!accountId,
  });
}

export function useSocialAccountsSummaryWithSeedData() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...distributionQueryKeys.socialAccounts.summary(orgId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<SocialAccountsSummary>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const summary = await socialAccountsApi.getSummary(orgId);
        if (summary) {
          return { data: summary, isFromSeedData: false };
        }
        throw new Error('No summary');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedSummary = distributionSeedData.createSocialAccountsSummary();
          return { data: seedSummary, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!orgId,
  });
}

export function useAccountHealthWithSeedData(accountId: string) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...distributionQueryKeys.socialAccounts.health(orgId, accountId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<AccountHealth>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const health = await socialAccountsApi.checkHealth(orgId, accountId);
        if (health) {
          return { data: health, isFromSeedData: false };
        }
        throw new Error('No health data');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedHealth = distributionSeedData.createAccountHealth(accountId);
          return { data: seedHealth, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!orgId && !!accountId,
  });
}

// ============================================
// Social Posts Hooks with Seed Data
// ============================================

export function useSocialPostsWithSeedData(params?: {
  accountId?: string;
  platform?: SocialPlatform;
  status?: SocialPostStatus;
  page?: number;
  size?: number;
}) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...distributionQueryKeys.posts.list(orgId, params), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<{ content: SocialPost[]; totalElements: number }>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const result = await socialPostsApi.list(orgId, params);
        if (result && result.content && result.content.length > 0) {
          return { data: result, isFromSeedData: false };
        }
        throw new Error('Empty posts');
      } catch (error) {
        if (shouldUseSeedData()) {
          let seedPosts = distributionSeedData.createSocialPosts(15);

          // Apply filters
          if (params?.platform) {
            seedPosts = seedPosts.filter((p) => p.platform === params.platform);
          }
          if (params?.status) {
            seedPosts = seedPosts.filter((p) => p.status === params.status);
          }
          if (params?.accountId) {
            seedPosts = seedPosts.filter((p) => p.accountId === params.accountId);
          }

          const page = params?.page || 0;
          const size = params?.size || 20;
          const paginatedPosts = seedPosts.slice(page * size, (page + 1) * size);

          return {
            data: { content: paginatedPosts, totalElements: seedPosts.length },
            isFromSeedData: true,
          };
        }
        throw error;
      }
    },
    enabled: !!orgId,
  });
}

export function useSocialPostWithSeedData(postId: string) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...distributionQueryKeys.posts.detail(orgId, postId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<SocialPost>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const post = await socialPostsApi.get(orgId, postId);
        if (post) {
          return { data: post, isFromSeedData: false };
        }
        throw new Error('Post not found');
      } catch (error) {
        if (shouldUseSeedData()) {
          const index = parseInt(postId.replace('post-', '')) - 1 || 0;
          const seedPost = distributionSeedData.createSocialPost(index);
          seedPost.id = postId;
          return { data: seedPost, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!orgId && !!postId,
  });
}

export function usePostCalendarWithSeedData(
  startDate: string,
  endDate: string,
  platform?: SocialPlatform
) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...distributionQueryKeys.posts.calendar(orgId, startDate, endDate, platform), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<PostCalendarResponse>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const calendar = await socialPostsApi.getCalendar(orgId, startDate, endDate, platform);
        if (calendar) {
          return { data: calendar, isFromSeedData: false };
        }
        throw new Error('No calendar data');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedCalendar = distributionSeedData.createPostCalendar(startDate, endDate);
          return { data: seedCalendar, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!orgId && !!startDate && !!endDate,
  });
}

export function useOptimalTimesWithSeedData(platform?: SocialPlatform) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...distributionQueryKeys.posts.optimalTimes(orgId, platform), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<OptimalTimeSuggestion[]>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const times = await socialPostsApi.getOptimalTimes(orgId, platform);
        if (times && times.length > 0) {
          return { data: times, isFromSeedData: false };
        }
        throw new Error('No optimal times');
      } catch (error) {
        if (shouldUseSeedData()) {
          let seedTimes = distributionSeedData.createOptimalTimeSuggestions();
          if (platform) {
            seedTimes = seedTimes.filter((t) => t.platform === platform);
          }
          return { data: seedTimes, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!orgId,
  });
}

// ============================================
// Content Repurposing Hooks with Seed Data
// ============================================

export function useRepurposedContentWithSeedData(params?: {
  status?: RepurposedContentStatus;
  page?: number;
  size?: number;
}) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...distributionQueryKeys.repurposing.suggestions(orgId, params), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<{ content: RepurposedContent[]; totalElements: number }>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const result = await repurposingApi.getSuggestions(orgId, params);
        if (result && result.length > 0) {
          return { data: { content: result, totalElements: result.length }, isFromSeedData: false };
        }
        throw new Error('Empty suggestions');
      } catch (error) {
        if (shouldUseSeedData()) {
          let seedContent = distributionSeedData.createRepurposedContents(8);

          if (params?.status) {
            seedContent = seedContent.filter((c) => c.status === params.status);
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
    enabled: !!orgId,
  });
}

export function useRepurposingSummaryWithSeedData() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...distributionQueryKeys.repurposing.summary(orgId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<SuggestionsSummary>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const summary = await repurposingApi.getSuggestionsSummary(orgId);
        if (summary) {
          return { data: summary, isFromSeedData: false };
        }
        throw new Error('No summary');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedSummary = distributionSeedData.createSuggestionsSummary();
          return { data: seedSummary, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!orgId,
  });
}

// ============================================
// Social Analytics Hooks with Seed Data
// ============================================

export function useSocialAnalyticsDashboardWithSeedData(startDate: string, endDate: string) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...distributionQueryKeys.analytics.dashboard(orgId, startDate, endDate), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<SocialAnalyticsDashboard>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const dashboard = await socialAnalyticsApi.getDashboard(orgId, startDate, endDate);
        if (dashboard) {
          return { data: dashboard, isFromSeedData: false };
        }
        throw new Error('No analytics dashboard');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedDashboard = distributionSeedData.createSocialAnalyticsDashboard();
          return { data: seedDashboard, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!orgId && !!startDate && !!endDate,
  });
}

export function useOverviewMetricsWithSeedData(startDate: string, endDate: string) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...distributionQueryKeys.analytics.overview(orgId, startDate, endDate), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<OverviewMetrics>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const metrics = await socialAnalyticsApi.getOverview(orgId, startDate, endDate);
        if (metrics) {
          return { data: metrics, isFromSeedData: false };
        }
        throw new Error('No overview metrics');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedMetrics = distributionSeedData.createOverviewMetrics();
          return { data: seedMetrics, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!orgId && !!startDate && !!endDate,
  });
}

export function usePlatformMetricsWithSeedData(startDate: string, endDate: string) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...distributionQueryKeys.analytics.byPlatform(orgId, startDate, endDate), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<PlatformMetrics[]>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const metrics = await socialAnalyticsApi.getByPlatform(orgId, startDate, endDate);
        if (metrics && metrics.length > 0) {
          return { data: metrics, isFromSeedData: false };
        }
        throw new Error('No platform metrics');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedMetrics = distributionSeedData.createPlatformMetrics();
          return { data: seedMetrics, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!orgId && !!startDate && !!endDate,
  });
}

export function useTopPostsWithSeedData(startDate: string, endDate: string) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...distributionQueryKeys.analytics.topPosts(orgId, startDate, endDate), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<TopPost[]>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const posts = await socialAnalyticsApi.getTopPosts(orgId, startDate, endDate);
        if (posts && posts.length > 0) {
          return { data: posts, isFromSeedData: false };
        }
        throw new Error('No top posts');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedPosts = distributionSeedData.createTopPosts();
          return { data: seedPosts, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!orgId && !!startDate && !!endDate,
  });
}

export function useEngagementHeatmapWithSeedData(platform?: SocialPlatform) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...distributionQueryKeys.analytics.heatmap(orgId, platform), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<HeatmapResponse>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const heatmap = await socialAnalyticsApi.getHeatmap(orgId, platform);
        if (heatmap) {
          return { data: heatmap, isFromSeedData: false };
        }
        throw new Error('No heatmap');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedHeatmap = distributionSeedData.createHeatmapData();
          if (platform) {
            seedHeatmap.platform = platform;
          }
          return { data: seedHeatmap, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!orgId,
  });
}

export function usePostingInsightsWithSeedData() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...distributionQueryKeys.analytics.insights(orgId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<PostingInsights>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const insights = await socialAnalyticsApi.getPostingInsights(orgId);
        if (insights) {
          return { data: insights, isFromSeedData: false };
        }
        throw new Error('No insights');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedInsights = distributionSeedData.createPostingInsights();
          return { data: seedInsights, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!orgId,
  });
}

// ============================================
// Email Integration Hooks with Seed Data
// ============================================

export function useEmailIntegrationsWithSeedData() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...distributionQueryKeys.email.integrations(orgId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<EmailIntegration[]>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const integrations = await emailIntegrationApi.list(orgId);
        if (integrations && integrations.length > 0) {
          return { data: integrations, isFromSeedData: false };
        }
        throw new Error('No integrations');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedIntegrations = distributionSeedData.createEmailIntegrations(2);
          return { data: seedIntegrations, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!orgId,
  });
}

export function useIntegrationSummaryWithSeedData() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...distributionQueryKeys.email.summary(orgId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<IntegrationSummary>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const summary = await emailIntegrationApi.getSummary(orgId);
        if (summary) {
          return { data: summary, isFromSeedData: false };
        }
        throw new Error('No summary');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedSummary = distributionSeedData.createIntegrationSummary();
          return { data: seedSummary, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!orgId,
  });
}

// ============================================
// Newsletter Hooks with Seed Data
// ============================================

export function useNewslettersWithSeedData(params?: {
  status?: NewsletterStatus;
  page?: number;
  size?: number;
}) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...distributionQueryKeys.newsletters.list(orgId, params), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<{ content: Newsletter[]; totalElements: number }>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const result = await newsletterApi.list(orgId, params);
        if (result && result.content && result.content.length > 0) {
          return { data: result, isFromSeedData: false };
        }
        throw new Error('Empty newsletters');
      } catch (error) {
        if (shouldUseSeedData()) {
          let seedNewsletters = distributionSeedData.createNewsletters(5);

          if (params?.status) {
            seedNewsletters = seedNewsletters.filter((n) => n.status === params.status);
          }

          const page = params?.page || 0;
          const size = params?.size || 20;
          const paginatedNewsletters = seedNewsletters.slice(page * size, (page + 1) * size);

          return {
            data: { content: paginatedNewsletters, totalElements: seedNewsletters.length },
            isFromSeedData: true,
          };
        }
        throw error;
      }
    },
    enabled: !!orgId,
  });
}

export function useNewsletterWithSeedData(newsletterId: string) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...distributionQueryKeys.newsletters.detail(orgId, newsletterId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<Newsletter>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const newsletter = await newsletterApi.get(orgId, newsletterId);
        if (newsletter) {
          return { data: newsletter, isFromSeedData: false };
        }
        throw new Error('Newsletter not found');
      } catch (error) {
        if (shouldUseSeedData()) {
          const index = parseInt(newsletterId.replace('newsletter-', '')) - 1 || 0;
          const seedNewsletter = distributionSeedData.createNewsletter(index);
          seedNewsletter.id = newsletterId;
          return { data: seedNewsletter, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!orgId && !!newsletterId,
  });
}

export function useNewsletterAnalyticsWithSeedData(newsletterId: string) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...distributionQueryKeys.newsletters.analytics(orgId, newsletterId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<NewsletterAnalytics>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const analytics = await newsletterApi.getAnalytics(orgId, newsletterId);
        if (analytics) {
          return { data: analytics, isFromSeedData: false };
        }
        throw new Error('No analytics');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedAnalytics = distributionSeedData.createNewsletterAnalytics(newsletterId);
          return { data: seedAnalytics, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!orgId && !!newsletterId,
  });
}

// ============================================
// Syndication Hooks with Seed Data
// ============================================

export function useSyndicationChannelsWithSeedData() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...distributionQueryKeys.syndication.channels(orgId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<SyndicationChannel[]>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const channels = await syndicationApi.getChannels(orgId);
        if (channels && channels.length > 0) {
          return { data: channels, isFromSeedData: false };
        }
        throw new Error('No channels');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedChannels = distributionSeedData.createSyndicationChannels(5);
          return { data: seedChannels, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!orgId,
  });
}

export function useSyndicationSubmissionsWithSeedData(params?: {
  status?: string;
  page?: number;
  size?: number;
}) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...distributionQueryKeys.syndication.submissions(orgId, params), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<{ content: SyndicationSubmission[]; totalElements: number }>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const result = await syndicationApi.getSubmissions(orgId, params);
        if (result && result.content && result.content.length > 0) {
          return { data: result, isFromSeedData: false };
        }
        throw new Error('Empty submissions');
      } catch (error) {
        if (shouldUseSeedData()) {
          let seedSubmissions = distributionSeedData.createSyndicationSubmissions(5);

          if (params?.status) {
            seedSubmissions = seedSubmissions.filter((s) => s.status === params.status);
          }

          const page = params?.page || 0;
          const size = params?.size || 20;
          const paginatedSubmissions = seedSubmissions.slice(page * size, (page + 1) * size);

          return {
            data: { content: paginatedSubmissions, totalElements: seedSubmissions.length },
            isFromSeedData: true,
          };
        }
        throw error;
      }
    },
    enabled: !!orgId,
  });
}

export function useSyndicationSummaryWithSeedData() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...distributionQueryKeys.syndication.summary(orgId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<SyndicationSummary>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const summary = await syndicationApi.getSummary(orgId);
        if (summary) {
          return { data: summary, isFromSeedData: false };
        }
        throw new Error('No summary');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedSummary = distributionSeedData.createSyndicationSummary();
          return { data: seedSummary, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!orgId,
  });
}

// ============================================
// Export all hooks
// ============================================

export const distributionHooksWithSeedData = {
  useDistributionDashboardWithSeedData,
  useSocialAccountsWithSeedData,
  useSocialAccountWithSeedData,
  useSocialAccountsSummaryWithSeedData,
  useAccountHealthWithSeedData,
  useSocialPostsWithSeedData,
  useSocialPostWithSeedData,
  usePostCalendarWithSeedData,
  useOptimalTimesWithSeedData,
  useRepurposedContentWithSeedData,
  useRepurposingSummaryWithSeedData,
  useSocialAnalyticsDashboardWithSeedData,
  useOverviewMetricsWithSeedData,
  usePlatformMetricsWithSeedData,
  useTopPostsWithSeedData,
  useEngagementHeatmapWithSeedData,
  usePostingInsightsWithSeedData,
  useEmailIntegrationsWithSeedData,
  useIntegrationSummaryWithSeedData,
  useNewslettersWithSeedData,
  useNewsletterWithSeedData,
  useNewsletterAnalyticsWithSeedData,
  useSyndicationChannelsWithSeedData,
  useSyndicationSubmissionsWithSeedData,
  useSyndicationSummaryWithSeedData,
};
