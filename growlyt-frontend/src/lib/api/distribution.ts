/**
 * Distribution Module API client - MOD-11
 */
import api from './client';
import type { PagedResponse } from '@/types/api';
import type {
  SocialAccount,
  SocialAccountsSummary,
  AccountHealth,
  OAuthInitResponse,
  SocialPost,
  PostCalendarResponse,
  OptimalTimeSuggestion,
  PostPreview,
  RepurposedContent,
  SuggestionsSummary,
  ContentTypeInfo,
  OverviewMetrics,
  PlatformMetrics,
  TimelineResponse,
  TopPost,
  HeatmapResponse,
  PostingInsights,
  SocialAnalyticsDashboard,
  EmailIntegration,
  IntegrationSummary,
  PlatformInfo,
  Newsletter,
  NewsletterAnalytics,
  NewsletterPreview,
  NewsletterTemplate,
  SyndicationChannel,
  SyndicationSubmission,
  SyndicationSummary,
  HaroQuery,
  HaroResponse,
  DistributionDashboard,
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
} from '@/types/distribution';

// ============================================
// Base URL
// ============================================

const BASE_URL = (orgId: string) => `/organizations/${orgId}/distribution`;

// ============================================
// Social Accounts API
// ============================================

export const socialAccountsApi = {
  list: (orgId: string) =>
    api.get<SocialAccount[]>(`${BASE_URL(orgId)}/social-accounts`),

  getActive: (orgId: string) =>
    api.get<SocialAccount[]>(`${BASE_URL(orgId)}/social-accounts/active`),

  get: (orgId: string, accountId: string) =>
    api.get<SocialAccount>(`${BASE_URL(orgId)}/social-accounts/${accountId}`),

  getSummary: (orgId: string) =>
    api.get<SocialAccountsSummary>(`${BASE_URL(orgId)}/social-accounts/summary`),

  initiateOAuth: (orgId: string, data: OAuthInitRequest) =>
    api.post<OAuthInitResponse>(`${BASE_URL(orgId)}/social-accounts/oauth/initiate`, data),

  completeOAuth: (orgId: string, data: OAuthCallbackRequest) =>
    api.post<SocialAccount>(`${BASE_URL(orgId)}/social-accounts/oauth/callback`, data),

  update: (orgId: string, accountId: string, data: UpdateAccountRequest) =>
    api.put<SocialAccount>(`${BASE_URL(orgId)}/social-accounts/${accountId}`, data),

  refreshToken: (orgId: string, accountId: string) =>
    api.post<SocialAccount>(`${BASE_URL(orgId)}/social-accounts/${accountId}/refresh-token`),

  disconnect: (orgId: string, accountId: string) =>
    api.delete<void>(`${BASE_URL(orgId)}/social-accounts/${accountId}`),

  checkHealth: (orgId: string, accountId: string) =>
    api.get<AccountHealth>(`${BASE_URL(orgId)}/social-accounts/${accountId}/health`),
};

// ============================================
// Social Posts API
// ============================================

export const socialPostsApi = {
  list: (orgId: string, params?: {
    status?: string;
    platform?: string;
    page?: number;
    size?: number;
    sortBy?: string;
    sortDir?: string;
  }) =>
    api.get<PagedResponse<SocialPost>>(`${BASE_URL(orgId)}/posts`, { params }),

  get: (orgId: string, postId: string) =>
    api.get<SocialPost>(`${BASE_URL(orgId)}/posts/${postId}`),

  create: (orgId: string, data: CreatePostRequest) =>
    api.post<SocialPost>(`${BASE_URL(orgId)}/posts`, data),

  createBulk: (orgId: string, data: BulkCreatePostRequest) =>
    api.post<SocialPost[]>(`${BASE_URL(orgId)}/posts/bulk`, data),

  update: (orgId: string, postId: string, data: UpdatePostRequest) =>
    api.put<SocialPost>(`${BASE_URL(orgId)}/posts/${postId}`, data),

  delete: (orgId: string, postId: string) =>
    api.delete<void>(`${BASE_URL(orgId)}/posts/${postId}`),

  publishNow: (orgId: string, postId: string) =>
    api.post<SocialPost>(`${BASE_URL(orgId)}/posts/${postId}/publish-now`),

  retry: (orgId: string, postId: string) =>
    api.post<SocialPost>(`${BASE_URL(orgId)}/posts/${postId}/retry`),

  getCalendar: (orgId: string, startDate: string, endDate: string, platform?: string) =>
    api.get<PostCalendarResponse>(`${BASE_URL(orgId)}/posts/calendar`, {
      params: { startDate, endDate, platform },
    }),

  getUpcoming: (orgId: string, limit?: number) =>
    api.get<SocialPost[]>(`${BASE_URL(orgId)}/posts/upcoming`, { params: { limit } }),

  getOptimalTimes: (orgId: string, platform?: string) =>
    api.get<OptimalTimeSuggestion[]>(`${BASE_URL(orgId)}/posts/optimal-times`, {
      params: { platform },
    }),

  preview: (orgId: string, data: { content: string; platform: SocialPlatform }) =>
    api.post<PostPreview>(`${BASE_URL(orgId)}/posts/preview`, data),
};

// ============================================
// Content Repurposing API
// ============================================

export const repurposingApi = {
  getSuggestions: (orgId: string, params?: {
    status?: string;
    page?: number;
    size?: number;
  }) =>
    api.get<RepurposedContent[]>(`${BASE_URL(orgId)}/repurposing/suggestions`, { params }),

  getSuggestion: (orgId: string, suggestionId: string) =>
    api.get<RepurposedContent>(`${BASE_URL(orgId)}/repurposing/suggestions/${suggestionId}`),

  getSuggestionsSummary: (orgId: string) =>
    api.get<SuggestionsSummary>(`${BASE_URL(orgId)}/repurposing/suggestions/summary`),

  generate: (orgId: string, data: GenerateContentRequest) =>
    api.post<RepurposedContent[]>(`${BASE_URL(orgId)}/repurposing/generate`, data),

  generateFromPage: (orgId: string, data: GenerateFromPageRequest) =>
    api.post<RepurposedContent[]>(`${BASE_URL(orgId)}/repurposing/generate/from-page`, data),

  approve: (orgId: string, suggestionId: string, data: ApproveContentRequest) =>
    api.post<RepurposedContent>(
      `${BASE_URL(orgId)}/repurposing/suggestions/${suggestionId}/approve`,
      data
    ),

  reject: (orgId: string, suggestionId: string, reason?: string) =>
    api.post<RepurposedContent>(
      `${BASE_URL(orgId)}/repurposing/suggestions/${suggestionId}/reject`,
      { reason }
    ),

  update: (orgId: string, suggestionId: string, data: { generatedContent: string }) =>
    api.put<RepurposedContent>(
      `${BASE_URL(orgId)}/repurposing/suggestions/${suggestionId}`,
      data
    ),

  delete: (orgId: string, suggestionId: string) =>
    api.delete<void>(`${BASE_URL(orgId)}/repurposing/suggestions/${suggestionId}`),

  regenerate: (orgId: string, suggestionId: string, instructions?: string) =>
    api.post<RepurposedContent>(
      `${BASE_URL(orgId)}/repurposing/suggestions/${suggestionId}/regenerate`,
      { instructions }
    ),

  getContentTypes: (orgId: string) =>
    api.get<ContentTypeInfo[]>(`${BASE_URL(orgId)}/repurposing/content-types`),
};

// ============================================
// Social Analytics API
// ============================================

export const socialAnalyticsApi = {
  getDashboard: (orgId: string, startDate: string, endDate: string) =>
    api.get<SocialAnalyticsDashboard>(`${BASE_URL(orgId)}/analytics/dashboard`, {
      params: { startDate, endDate },
    }),

  getOverview: (orgId: string, startDate: string, endDate: string) =>
    api.get<OverviewMetrics>(`${BASE_URL(orgId)}/analytics/overview`, {
      params: { startDate, endDate },
    }),

  getByPlatform: (orgId: string, startDate: string, endDate: string) =>
    api.get<PlatformMetrics[]>(`${BASE_URL(orgId)}/analytics/by-platform`, {
      params: { startDate, endDate },
    }),

  getTimeline: (orgId: string, startDate: string, endDate: string, granularity?: string) =>
    api.get<TimelineResponse>(`${BASE_URL(orgId)}/analytics/timeline`, {
      params: { startDate, endDate, granularity },
    }),

  getTopPosts: (orgId: string, startDate: string, endDate: string, limit?: number, sortBy?: string) =>
    api.get<TopPost[]>(`${BASE_URL(orgId)}/analytics/top-posts`, {
      params: { startDate, endDate, limit, sortBy },
    }),

  getHeatmap: (orgId: string, platform?: string) =>
    api.get<HeatmapResponse>(`${BASE_URL(orgId)}/analytics/engagement-heatmap`, {
      params: { platform },
    }),

  getPostingInsights: (orgId: string) =>
    api.get<PostingInsights>(`${BASE_URL(orgId)}/analytics/posting-insights`),

  syncAnalytics: (orgId: string, accountId?: string) =>
    api.post<void>(`${BASE_URL(orgId)}/analytics/sync`, null, { params: { accountId } }),

  exportAnalytics: (orgId: string, startDate: string, endDate: string, format?: string) =>
    api.get<Blob>(`${BASE_URL(orgId)}/analytics/export`, {
      params: { startDate, endDate, format },
      responseType: 'blob',
    }),
};

// ============================================
// Email Integration API
// ============================================

export const emailIntegrationApi = {
  list: (orgId: string) =>
    api.get<EmailIntegration[]>(`${BASE_URL(orgId)}/email/integrations`),

  getActive: (orgId: string) =>
    api.get<EmailIntegration[]>(`${BASE_URL(orgId)}/email/integrations/active`),

  get: (orgId: string, integrationId: string) =>
    api.get<EmailIntegration>(`${BASE_URL(orgId)}/email/integrations/${integrationId}`),

  getSummary: (orgId: string) =>
    api.get<IntegrationSummary>(`${BASE_URL(orgId)}/email/summary`),

  getAvailablePlatforms: (orgId: string) =>
    api.get<PlatformInfo[]>(`${BASE_URL(orgId)}/email/platforms`),

  connect: (orgId: string, data: ConnectEmailRequest) =>
    api.post<EmailIntegration>(`${BASE_URL(orgId)}/email/connect`, data),

  update: (orgId: string, integrationId: string, data: UpdateIntegrationRequest) =>
    api.put<EmailIntegration>(`${BASE_URL(orgId)}/email/integrations/${integrationId}`, data),

  disconnect: (orgId: string, integrationId: string) =>
    api.delete<void>(`${BASE_URL(orgId)}/email/integrations/${integrationId}`),

  syncLists: (orgId: string, integrationId: string) =>
    api.post<EmailIntegration>(`${BASE_URL(orgId)}/email/integrations/${integrationId}/sync`),
};

// ============================================
// Newsletter API
// ============================================

export const newsletterApi = {
  list: (orgId: string, params?: {
    status?: string;
    page?: number;
    size?: number;
    sortBy?: string;
    sortDir?: string;
  }) =>
    api.get<PagedResponse<Newsletter>>(`${BASE_URL(orgId)}/newsletters`, { params }),

  get: (orgId: string, newsletterId: string) =>
    api.get<Newsletter>(`${BASE_URL(orgId)}/newsletters/${newsletterId}`),

  create: (orgId: string, data: CreateNewsletterRequest) =>
    api.post<Newsletter>(`${BASE_URL(orgId)}/newsletters`, data),

  update: (orgId: string, newsletterId: string, data: UpdateNewsletterRequest) =>
    api.put<Newsletter>(`${BASE_URL(orgId)}/newsletters/${newsletterId}`, data),

  delete: (orgId: string, newsletterId: string) =>
    api.delete<void>(`${BASE_URL(orgId)}/newsletters/${newsletterId}`),

  schedule: (orgId: string, newsletterId: string, data: ScheduleNewsletterRequest) =>
    api.post<Newsletter>(`${BASE_URL(orgId)}/newsletters/${newsletterId}/schedule`, data),

  sendNow: (orgId: string, newsletterId: string) =>
    api.post<Newsletter>(`${BASE_URL(orgId)}/newsletters/${newsletterId}/send-now`),

  sendTest: (orgId: string, newsletterId: string, data: TestEmailRequest) =>
    api.post<void>(`${BASE_URL(orgId)}/newsletters/${newsletterId}/send-test`, data),

  cancel: (orgId: string, newsletterId: string) =>
    api.post<Newsletter>(`${BASE_URL(orgId)}/newsletters/${newsletterId}/cancel`),

  duplicate: (orgId: string, newsletterId: string) =>
    api.post<Newsletter>(`${BASE_URL(orgId)}/newsletters/${newsletterId}/duplicate`),

  getAnalytics: (orgId: string, newsletterId: string) =>
    api.get<NewsletterAnalytics>(`${BASE_URL(orgId)}/newsletters/${newsletterId}/analytics`),

  preview: (orgId: string, newsletterId: string) =>
    api.get<NewsletterPreview>(`${BASE_URL(orgId)}/newsletters/${newsletterId}/preview`),

  getTemplates: (orgId: string) =>
    api.get<NewsletterTemplate[]>(`${BASE_URL(orgId)}/newsletters/templates`),

  createFromPage: (orgId: string, data: CreateFromPageRequest) =>
    api.post<Newsletter>(`${BASE_URL(orgId)}/newsletters/from-page`, data),
};

// ============================================
// Syndication API
// ============================================

export const syndicationApi = {
  getChannels: (orgId: string) =>
    api.get<SyndicationChannel[]>(`${BASE_URL(orgId)}/syndication/channels`),

  getActiveChannels: (orgId: string) =>
    api.get<SyndicationChannel[]>(`${BASE_URL(orgId)}/syndication/channels/active`),

  getChannel: (orgId: string, channelId: string) =>
    api.get<SyndicationChannel>(`${BASE_URL(orgId)}/syndication/channels/${channelId}`),

  createChannel: (orgId: string, data: CreateChannelRequest) =>
    api.post<SyndicationChannel>(`${BASE_URL(orgId)}/syndication/channels`, data),

  updateChannel: (orgId: string, channelId: string, data: UpdateChannelRequest) =>
    api.put<SyndicationChannel>(`${BASE_URL(orgId)}/syndication/channels/${channelId}`, data),

  deleteChannel: (orgId: string, channelId: string) =>
    api.delete<void>(`${BASE_URL(orgId)}/syndication/channels/${channelId}`),

  getSubmissions: (orgId: string, params?: {
    status?: string;
    channelId?: string;
    page?: number;
    size?: number;
    sortBy?: string;
    sortDir?: string;
  }) =>
    api.get<PagedResponse<SyndicationSubmission>>(`${BASE_URL(orgId)}/syndication/submissions`, { params }),

  getSubmission: (orgId: string, submissionId: string) =>
    api.get<SyndicationSubmission>(`${BASE_URL(orgId)}/syndication/submissions/${submissionId}`),

  submitContent: (orgId: string, data: SubmitContentRequest) =>
    api.post<SyndicationSubmission[]>(`${BASE_URL(orgId)}/syndication/submit`, data),

  retrySubmission: (orgId: string, submissionId: string) =>
    api.post<SyndicationSubmission>(`${BASE_URL(orgId)}/syndication/submissions/${submissionId}/retry`),

  cancelSubmission: (orgId: string, submissionId: string) =>
    api.delete<void>(`${BASE_URL(orgId)}/syndication/submissions/${submissionId}`),

  getSummary: (orgId: string) =>
    api.get<SyndicationSummary>(`${BASE_URL(orgId)}/syndication/summary`),

  getHaroQueries: (orgId: string) =>
    api.get<HaroQuery[]>(`${BASE_URL(orgId)}/syndication/haro`),

  respondToHaro: (orgId: string, queryId: string, data: HaroResponseRequest) =>
    api.post<HaroResponse>(`${BASE_URL(orgId)}/syndication/haro/${queryId}/respond`, data),

  publishToMedium: (orgId: string, data: MediumPublishRequest) =>
    api.post<SyndicationSubmission>(`${BASE_URL(orgId)}/syndication/medium/publish`, data),

  publishToLinkedIn: (orgId: string, data: LinkedInPublishRequest) =>
    api.post<SyndicationSubmission>(`${BASE_URL(orgId)}/syndication/linkedin/publish`, data),
};

// ============================================
// Distribution Dashboard API
// ============================================

export const distributionDashboardApi = {
  get: (orgId: string) =>
    api.get<DistributionDashboard>(`${BASE_URL(orgId)}/dashboard`),
};

// ============================================
// Export all APIs
// ============================================

export {
  socialAccountsApi as socialAccounts,
  socialPostsApi as socialPosts,
  repurposingApi as repurposing,
  socialAnalyticsApi as socialAnalytics,
  emailIntegrationApi as emailIntegration,
  newsletterApi as newsletter,
  syndicationApi as syndication,
  distributionDashboardApi as distributionDashboard,
};
