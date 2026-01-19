/**
 * Paid Ads Engine API Client - MOD-20
 * API methods for AI-powered paid advertising management
 */
import { api } from './client';
import type {
  AdCampaign,
  AdSet,
  Ad,
  AdCreative,
  AdAudience,
  AdPlatformConnection,
  AdsDashboard,
  AdAnalytics,
  BudgetRecommendation,
  BidOptimizationRule,
  CompetitorAd,
  CompetitorAdAnalysis,
  AiAdProvider,
  GeneratedCreative,
  AdStats,
  CreateCampaignRequest,
  UpdateCampaignRequest,
  CreateAudienceRequest,
  CreateCreativeRequest,
  GenerateCreativeRequest,
} from '@/types/ads';
import type { PagedResponse } from '@/types/api';

// ============================================
// Campaign API
// ============================================

export const adCampaignApi = {
  list: (
    orgId: string,
    params?: {
      status?: string;
      platform?: string;
      search?: string;
      page?: number;
      size?: number;
    }
  ) =>
    api.get<PagedResponse<AdCampaign>>(`/organizations/${orgId}/ads/campaigns`, { params }),

  get: (orgId: string, campaignId: string) =>
    api.get<AdCampaign>(`/organizations/${orgId}/ads/campaigns/${campaignId}`),

  create: (orgId: string, data: CreateCampaignRequest) =>
    api.post<AdCampaign>(`/organizations/${orgId}/ads/campaigns`, data),

  update: (orgId: string, campaignId: string, data: UpdateCampaignRequest) =>
    api.put<AdCampaign>(`/organizations/${orgId}/ads/campaigns/${campaignId}`, data),

  delete: (orgId: string, campaignId: string) =>
    api.delete<void>(`/organizations/${orgId}/ads/campaigns/${campaignId}`),

  launch: (orgId: string, campaignId: string) =>
    api.post<AdCampaign>(`/organizations/${orgId}/ads/campaigns/${campaignId}/launch`),

  pause: (orgId: string, campaignId: string) =>
    api.post<AdCampaign>(`/organizations/${orgId}/ads/campaigns/${campaignId}/pause`),

  resume: (orgId: string, campaignId: string) =>
    api.post<AdCampaign>(`/organizations/${orgId}/ads/campaigns/${campaignId}/resume`),

  getStats: (orgId: string) =>
    api.get<AdStats>(`/organizations/${orgId}/ads/campaigns/stats`),
};

// ============================================
// Ad Set API
// ============================================

export const adSetApi = {
  list: (
    orgId: string,
    campaignId: string,
    params?: { status?: string; page?: number; size?: number }
  ) =>
    api.get<PagedResponse<AdSet>>(
      `/organizations/${orgId}/ads/campaigns/${campaignId}/adsets`,
      { params }
    ),

  get: (orgId: string, campaignId: string, adSetId: string) =>
    api.get<AdSet>(
      `/organizations/${orgId}/ads/campaigns/${campaignId}/adsets/${adSetId}`
    ),

  create: (
    orgId: string,
    campaignId: string,
    data: {
      name: string;
      audienceId?: string;
      dailyBudget?: number;
      bidAmount?: number;
      bidStrategy?: string;
      startDate?: string;
      endDate?: string;
    }
  ) =>
    api.post<AdSet>(
      `/organizations/${orgId}/ads/campaigns/${campaignId}/adsets`,
      data
    ),

  update: (
    orgId: string,
    campaignId: string,
    adSetId: string,
    data: {
      name?: string;
      audienceId?: string;
      dailyBudget?: number;
      bidAmount?: number;
      startDate?: string;
      endDate?: string;
    }
  ) =>
    api.put<AdSet>(
      `/organizations/${orgId}/ads/campaigns/${campaignId}/adsets/${adSetId}`,
      data
    ),

  delete: (orgId: string, campaignId: string, adSetId: string) =>
    api.delete<void>(
      `/organizations/${orgId}/ads/campaigns/${campaignId}/adsets/${adSetId}`
    ),
};

// ============================================
// Ad API
// ============================================

export const adApi = {
  list: (
    orgId: string,
    adSetId: string,
    params?: { status?: string; page?: number; size?: number }
  ) =>
    api.get<PagedResponse<Ad>>(`/organizations/${orgId}/ads/adsets/${adSetId}/ads`, {
      params,
    }),

  get: (orgId: string, adSetId: string, adId: string) =>
    api.get<Ad>(`/organizations/${orgId}/ads/adsets/${adSetId}/ads/${adId}`),

  create: (
    orgId: string,
    adSetId: string,
    data: {
      name: string;
      format: string;
      creativeId?: string;
      headline?: string;
      headlines?: string[];
      description?: string;
      descriptions?: string[];
      destinationUrl: string;
      displayUrl?: string;
      callToAction?: string;
      imageUrl?: string;
      imageUrls?: string[];
      videoUrl?: string;
      videoId?: string;
    }
  ) =>
    api.post<Ad>(`/organizations/${orgId}/ads/adsets/${adSetId}/ads`, data),

  update: (
    orgId: string,
    adSetId: string,
    adId: string,
    data: {
      name?: string;
      headline?: string;
      headlines?: string[];
      description?: string;
      descriptions?: string[];
      destinationUrl?: string;
      displayUrl?: string;
      callToAction?: string;
    }
  ) =>
    api.put<Ad>(`/organizations/${orgId}/ads/adsets/${adSetId}/ads/${adId}`, data),

  delete: (orgId: string, adSetId: string, adId: string) =>
    api.delete<void>(`/organizations/${orgId}/ads/adsets/${adSetId}/ads/${adId}`),
};

// ============================================
// Creative API
// ============================================

export const adCreativeApi = {
  list: (
    orgId: string,
    params?: { type?: string; search?: string; page?: number; size?: number }
  ) =>
    api.get<PagedResponse<AdCreative>>(`/organizations/${orgId}/ads/creatives`, {
      params,
    }),

  get: (orgId: string, creativeId: string) =>
    api.get<AdCreative>(`/organizations/${orgId}/ads/creatives/${creativeId}`),

  create: (orgId: string, data: CreateCreativeRequest) =>
    api.post<AdCreative>(`/organizations/${orgId}/ads/creatives`, data),

  update: (orgId: string, creativeId: string, data: CreateCreativeRequest) =>
    api.put<AdCreative>(`/organizations/${orgId}/ads/creatives/${creativeId}`, data),

  delete: (orgId: string, creativeId: string) =>
    api.delete<void>(`/organizations/${orgId}/ads/creatives/${creativeId}`),

  generate: (orgId: string, data: GenerateCreativeRequest) =>
    api.post<GeneratedCreative>(`/organizations/${orgId}/ads/creatives/generate`, data),

  saveGenerated: (
    orgId: string,
    generated: GeneratedCreative,
    name?: string
  ) =>
    api.post<AdCreative>(`/organizations/${orgId}/ads/creatives/generate/save`, {
      ...generated,
      name,
    }),
};

// ============================================
// Audience API
// ============================================

export const adAudienceApi = {
  list: (
    orgId: string,
    params?: { type?: string; search?: string; page?: number; size?: number }
  ) =>
    api.get<PagedResponse<AdAudience>>(`/organizations/${orgId}/ads/audiences`, {
      params,
    }),

  get: (orgId: string, audienceId: string) =>
    api.get<AdAudience>(`/organizations/${orgId}/ads/audiences/${audienceId}`),

  create: (orgId: string, data: CreateAudienceRequest) =>
    api.post<AdAudience>(`/organizations/${orgId}/ads/audiences`, data),

  update: (orgId: string, audienceId: string, data: CreateAudienceRequest) =>
    api.put<AdAudience>(`/organizations/${orgId}/ads/audiences/${audienceId}`, data),

  delete: (orgId: string, audienceId: string) =>
    api.delete<void>(`/organizations/${orgId}/ads/audiences/${audienceId}`),

  createLookalike: (
    orgId: string,
    audienceId: string,
    name?: string,
    percentage?: number
  ) =>
    api.post<AdAudience>(
      `/organizations/${orgId}/ads/audiences/${audienceId}/lookalike`,
      null,
      { params: { name, percentage } }
    ),

  suggest: (orgId: string, businessType?: string, targetMarket?: string) =>
    api.post<AdAudience[]>(`/organizations/${orgId}/ads/audiences/suggest`, null, {
      params: { businessType, targetMarket },
    }),
};

// ============================================
// Analytics API
// ============================================

export const adAnalyticsApi = {
  getDashboard: (orgId: string, startDate?: string, endDate?: string) =>
    api.get<AdsDashboard>(`/organizations/${orgId}/ads/dashboard`, {
      params: { startDate, endDate },
    }),

  getAnalytics: (orgId: string, startDate?: string, endDate?: string) =>
    api.get<AdAnalytics>(`/organizations/${orgId}/ads/analytics`, {
      params: { startDate, endDate },
    }),

  getBudgetRecommendations: (orgId: string) =>
    api.get<BudgetRecommendation>(
      `/organizations/${orgId}/ads/optimization/recommendations`
    ),

  getCampaignAnalytics: (
    orgId: string,
    campaignId: string,
    startDate?: string,
    endDate?: string
  ) =>
    api.get<AdAnalytics>(
      `/organizations/${orgId}/ads/campaigns/${campaignId}/analytics`,
      { params: { startDate, endDate } }
    ),
};

// ============================================
// Platform Connection API
// ============================================

export const adPlatformApi = {
  listConnections: (orgId: string) =>
    api.get<AdPlatformConnection[]>(`/organizations/${orgId}/ads/platforms`),

  getConnection: (orgId: string, connectionId: string) =>
    api.get<AdPlatformConnection>(
      `/organizations/${orgId}/ads/platforms/${connectionId}`
    ),

  connect: (
    orgId: string,
    data: {
      platform: string;
      accessToken: string;
      refreshToken?: string;
      tokenExpiresAt?: string;
      accountId?: string;
      accountName?: string;
    }
  ) =>
    api.post<AdPlatformConnection>(`/organizations/${orgId}/ads/platforms`, data),

  disconnect: (orgId: string, connectionId: string) =>
    api.delete<void>(`/organizations/${orgId}/ads/platforms/${connectionId}`),

  testConnection: (orgId: string, connectionId: string) =>
    api.post<{ success: boolean; message: string; testedAt: string }>(
      `/organizations/${orgId}/ads/platforms/${connectionId}/test`
    ),

  sync: (orgId: string, connectionId: string) =>
    api.post<{ campaignsSynced: number; adsSynced: number; syncedAt: string }>(
      `/organizations/${orgId}/ads/platforms/${connectionId}/sync`
    ),

  // OAuth and Sync Status
  getAvailablePlatforms: (orgId: string) =>
    api.get<Array<{
      platform: string;
      displayName: string;
      isConfigured: boolean;
      icon: string;
      description: string;
    }>>(`/organizations/${orgId}/ads/platforms/available`),

  getOAuthUrl: (orgId: string, platform: string) =>
    api.get<{ platform: string; authUrl: string; state: string; expiresIn: number }>(
      `/organizations/${orgId}/ads/platforms/${platform}/oauth/url`
    ),

  getSyncStatus: (orgId: string) =>
    api.get<Array<{
      platform: string;
      connectionId: string;
      isConnected: boolean;
      needsReconnect: boolean;
      lastSyncedAt?: string;
      lastSyncStatus: string;
      lastSyncError?: string;
      nextScheduledSync?: string;
      syncProgress?: number;
      syncMessage?: string;
    }>>(`/organizations/${orgId}/ads/platforms/sync/status`),

  getConnectionSyncStatus: (orgId: string, connectionId: string) =>
    api.get<{
      platform: string;
      connectionId: string;
      isConnected: boolean;
      needsReconnect: boolean;
      lastSyncedAt?: string;
      lastSyncStatus: string;
      lastSyncError?: string;
      nextScheduledSync?: string;
      syncProgress?: number;
      syncMessage?: string;
    }>(`/organizations/${orgId}/ads/platforms/${connectionId}/sync/status`),

  syncAllPlatforms: (orgId: string) =>
    api.post<Array<{
      success: boolean;
      platform: string;
      error?: string;
      campaignsSynced?: number;
      adSetsSynced?: number;
      adsSynced?: number;
    }>>(`/organizations/${orgId}/ads/platforms/sync`),

  disconnectPlatform: (orgId: string, connectionId: string) =>
    api.post<void>(`/organizations/${orgId}/ads/platforms/${connectionId}/disconnect`),

  refreshToken: (orgId: string, connectionId: string) =>
    api.post<{ success: boolean; message: string }>(
      `/organizations/${orgId}/ads/platforms/${connectionId}/refresh-token`
    ),
};

// ============================================
// Bid Optimization API
// ============================================

export const bidOptimizationApi = {
  listRules: (orgId: string) =>
    api.get<BidOptimizationRule[]>(`/organizations/${orgId}/ads/optimization/rules`),

  getRule: (orgId: string, ruleId: string) =>
    api.get<BidOptimizationRule>(
      `/organizations/${orgId}/ads/optimization/rules/${ruleId}`
    ),

  createRule: (
    orgId: string,
    data: {
      name: string;
      campaignId?: string;
      adSetId?: string;
      conditionType: string;
      conditionOperator: string;
      conditionValue: number;
      lookbackDays: number;
      actionType: string;
      actionValue: number;
      minBid?: number;
      maxBid?: number;
    }
  ) =>
    api.post<BidOptimizationRule>(
      `/organizations/${orgId}/ads/optimization/rules`,
      data
    ),

  updateRule: (
    orgId: string,
    ruleId: string,
    data: {
      name?: string;
      conditionType?: string;
      conditionOperator?: string;
      conditionValue?: number;
      lookbackDays?: number;
      actionType?: string;
      actionValue?: number;
      minBid?: number;
      maxBid?: number;
      isEnabled?: boolean;
    }
  ) =>
    api.put<BidOptimizationRule>(
      `/organizations/${orgId}/ads/optimization/rules/${ruleId}`,
      data
    ),

  deleteRule: (orgId: string, ruleId: string) =>
    api.delete<void>(`/organizations/${orgId}/ads/optimization/rules/${ruleId}`),

  executeRule: (orgId: string, ruleId: string) =>
    api.post<{ executed: boolean; actionTaken?: string; executedAt: string }>(
      `/organizations/${orgId}/ads/optimization/rules/${ruleId}/execute`
    ),
};

// ============================================
// Competitor Intelligence API
// ============================================

export const competitorAdsApi = {
  list: (
    orgId: string,
    params?: {
      platform?: string;
      competitorDomain?: string;
      isActive?: boolean;
      page?: number;
      size?: number;
    }
  ) =>
    api.get<PagedResponse<CompetitorAd>>(`/organizations/${orgId}/ads/competitors`, {
      params,
    }),

  get: (orgId: string, competitorAdId: string) =>
    api.get<CompetitorAd>(
      `/organizations/${orgId}/ads/competitors/${competitorAdId}`
    ),

  getAnalysis: (orgId: string) =>
    api.get<CompetitorAdAnalysis>(`/organizations/${orgId}/ads/competitors/analysis`),

  discover: (
    orgId: string,
    data: { domains: string[]; platforms?: string[] }
  ) =>
    api.post<{ discovered: number; discoveredAt: string }>(
      `/organizations/${orgId}/ads/competitors/discover`,
      data
    ),

  trackCompetitor: (orgId: string, domain: string, name?: string) =>
    api.post<{ tracked: boolean; domain: string }>(
      `/organizations/${orgId}/ads/competitors/track`,
      { domain, name }
    ),

  untrackCompetitor: (orgId: string, domain: string) =>
    api.delete<void>(`/organizations/${orgId}/ads/competitors/track/${domain}`),
};

// ============================================
// AI Provider API
// ============================================

export const adProviderApi = {
  list: (orgId: string) =>
    api.get<AiAdProvider[]>(`/organizations/${orgId}/ads/providers`),

  listByType: (orgId: string, type: string) =>
    api.get<AiAdProvider[]>(`/organizations/${orgId}/ads/providers/type/${type}`),

  get: (orgId: string, providerId: string) =>
    api.get<AiAdProvider>(`/organizations/${orgId}/ads/providers/${providerId}`),

  configure: (
    orgId: string,
    data: {
      providerCode: string;
      apiKey?: string;
      apiEndpoint?: string;
      isSelfHosted?: boolean;
      selfHostedEndpoint?: string;
      priority?: number;
      isEnabled?: boolean;
      isFallback?: boolean;
    }
  ) =>
    api.post<AiAdProvider>(`/organizations/${orgId}/ads/providers`, data),

  test: (orgId: string, providerId: string) =>
    api.post<{
      success: boolean;
      message: string;
      latencyMs?: number;
      testedAt: string;
    }>(`/organizations/${orgId}/ads/providers/${providerId}/test`),

  delete: (orgId: string, providerId: string) =>
    api.delete<void>(`/organizations/${orgId}/ads/providers/${providerId}`),

  getUsage: (orgId: string, period?: string) =>
    api.get<{
      period: string;
      totalGenerations: number;
      byCopyProvider: Array<{
        providerCode: string;
        generations: number;
        successRate: number;
      }>;
      byImageProvider: Array<{
        providerCode: string;
        generations: number;
        successRate: number;
      }>;
    }>(`/organizations/${orgId}/ads/providers/usage`, { params: { period } }),
};
