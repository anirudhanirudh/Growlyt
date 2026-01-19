/**
 * Paid Ads Engine React Query Hooks - MOD-20
 * Hooks for AI-powered paid advertising management
 */
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { toast } from 'sonner';
import { useAuthStore } from '@/stores/authStore';
import {
  adCampaignApi,
  adSetApi,
  adApi,
  adCreativeApi,
  adAudienceApi,
  adAnalyticsApi,
  adPlatformApi,
  bidOptimizationApi,
  competitorAdsApi,
  adProviderApi,
} from '@/lib/api/ads';
import type {
  CreateCampaignRequest,
  UpdateCampaignRequest,
  CreateAudienceRequest,
  CreateCreativeRequest,
  GenerateCreativeRequest,
  GeneratedCreative,
} from '@/types/ads';

// ============================================
// Query Keys
// ============================================

export const adsQueryKeys = {
  campaigns: {
    all: (orgId: string) => ['ads', 'campaigns', orgId] as const,
    list: (orgId: string, filters?: Record<string, unknown>) =>
      ['ads', 'campaigns', orgId, 'list', filters] as const,
    detail: (orgId: string, id: string) => ['ads', 'campaigns', orgId, id] as const,
    stats: (orgId: string) => ['ads', 'campaigns', orgId, 'stats'] as const,
    analytics: (orgId: string, id: string) =>
      ['ads', 'campaigns', orgId, id, 'analytics'] as const,
  },
  adSets: {
    all: (orgId: string, campaignId: string) =>
      ['ads', 'adsets', orgId, campaignId] as const,
    list: (orgId: string, campaignId: string, filters?: Record<string, unknown>) =>
      ['ads', 'adsets', orgId, campaignId, 'list', filters] as const,
    detail: (orgId: string, campaignId: string, id: string) =>
      ['ads', 'adsets', orgId, campaignId, id] as const,
  },
  ads: {
    all: (orgId: string, adSetId: string) => ['ads', 'ads', orgId, adSetId] as const,
    list: (orgId: string, adSetId: string, filters?: Record<string, unknown>) =>
      ['ads', 'ads', orgId, adSetId, 'list', filters] as const,
    detail: (orgId: string, adSetId: string, id: string) =>
      ['ads', 'ads', orgId, adSetId, id] as const,
  },
  creatives: {
    all: (orgId: string) => ['ads', 'creatives', orgId] as const,
    list: (orgId: string, filters?: Record<string, unknown>) =>
      ['ads', 'creatives', orgId, 'list', filters] as const,
    detail: (orgId: string, id: string) => ['ads', 'creatives', orgId, id] as const,
  },
  audiences: {
    all: (orgId: string) => ['ads', 'audiences', orgId] as const,
    list: (orgId: string, filters?: Record<string, unknown>) =>
      ['ads', 'audiences', orgId, 'list', filters] as const,
    detail: (orgId: string, id: string) => ['ads', 'audiences', orgId, id] as const,
  },
  analytics: {
    dashboard: (orgId: string, dates?: { start?: string; end?: string }) =>
      ['ads', 'analytics', orgId, 'dashboard', dates] as const,
    detailed: (orgId: string, dates?: { start?: string; end?: string }) =>
      ['ads', 'analytics', orgId, 'detailed', dates] as const,
    budget: (orgId: string) => ['ads', 'analytics', orgId, 'budget'] as const,
  },
  platforms: {
    all: (orgId: string) => ['ads', 'platforms', orgId] as const,
    detail: (orgId: string, id: string) => ['ads', 'platforms', orgId, id] as const,
  },
  optimization: {
    rules: (orgId: string) => ['ads', 'optimization', orgId, 'rules'] as const,
    rule: (orgId: string, id: string) =>
      ['ads', 'optimization', orgId, 'rules', id] as const,
  },
  competitors: {
    all: (orgId: string) => ['ads', 'competitors', orgId] as const,
    list: (orgId: string, filters?: Record<string, unknown>) =>
      ['ads', 'competitors', orgId, 'list', filters] as const,
    analysis: (orgId: string) => ['ads', 'competitors', orgId, 'analysis'] as const,
    detail: (orgId: string, id: string) => ['ads', 'competitors', orgId, id] as const,
  },
  providers: {
    all: (orgId: string) => ['ads', 'providers', orgId] as const,
    byType: (orgId: string, type: string) =>
      ['ads', 'providers', orgId, type] as const,
    usage: (orgId: string, period?: string) =>
      ['ads', 'providers', orgId, 'usage', period] as const,
  },
};

// ============================================
// Campaign Hooks
// ============================================

export function useAdCampaigns(params?: {
  status?: string;
  platform?: string;
  search?: string;
  page?: number;
  size?: number;
}) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: adsQueryKeys.campaigns.list(organization?.id || '', params),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return adCampaignApi.list(organization.id, params);
    },
    enabled: !!organization?.id,
  });
}

export function useAdCampaign(campaignId: string) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: adsQueryKeys.campaigns.detail(organization?.id || '', campaignId),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return adCampaignApi.get(organization.id, campaignId);
    },
    enabled: !!organization?.id && !!campaignId,
  });
}

export function useAdCampaignStats() {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: adsQueryKeys.campaigns.stats(organization?.id || ''),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return adCampaignApi.getStats(organization.id);
    },
    enabled: !!organization?.id,
    staleTime: 30000,
  });
}

export function useCreateAdCampaign() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (data: CreateCampaignRequest) => {
      if (!organization?.id) throw new Error('No organization');
      return adCampaignApi.create(organization.id, data);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({
        queryKey: adsQueryKeys.campaigns.all(organization?.id || ''),
      });
      toast.success('Campaign created successfully');
    },
    onError: () => {
      toast.error('Failed to create campaign');
    },
  });
}

export function useUpdateAdCampaign() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async ({
      campaignId,
      data,
    }: {
      campaignId: string;
      data: UpdateCampaignRequest;
    }) => {
      if (!organization?.id) throw new Error('No organization');
      return adCampaignApi.update(organization.id, campaignId, data);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({
        queryKey: adsQueryKeys.campaigns.all(organization?.id || ''),
      });
      toast.success('Campaign updated');
    },
    onError: () => {
      toast.error('Failed to update campaign');
    },
  });
}

export function useDeleteAdCampaign() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (campaignId: string) => {
      if (!organization?.id) throw new Error('No organization');
      await adCampaignApi.delete(organization.id, campaignId);
      return campaignId;
    },
    onSuccess: () => {
      queryClient.invalidateQueries({
        queryKey: adsQueryKeys.campaigns.all(organization?.id || ''),
      });
      toast.success('Campaign deleted');
    },
    onError: () => {
      toast.error('Failed to delete campaign');
    },
  });
}

export function useLaunchAdCampaign() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (campaignId: string) => {
      if (!organization?.id) throw new Error('No organization');
      return adCampaignApi.launch(organization.id, campaignId);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({
        queryKey: adsQueryKeys.campaigns.all(organization?.id || ''),
      });
      toast.success('Campaign launched for review');
    },
    onError: () => {
      toast.error('Failed to launch campaign');
    },
  });
}

export function usePauseAdCampaign() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (campaignId: string) => {
      if (!organization?.id) throw new Error('No organization');
      return adCampaignApi.pause(organization.id, campaignId);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({
        queryKey: adsQueryKeys.campaigns.all(organization?.id || ''),
      });
      toast.success('Campaign paused');
    },
    onError: () => {
      toast.error('Failed to pause campaign');
    },
  });
}

export function useResumeAdCampaign() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (campaignId: string) => {
      if (!organization?.id) throw new Error('No organization');
      return adCampaignApi.resume(organization.id, campaignId);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({
        queryKey: adsQueryKeys.campaigns.all(organization?.id || ''),
      });
      toast.success('Campaign resumed');
    },
    onError: () => {
      toast.error('Failed to resume campaign');
    },
  });
}

// ============================================
// Ad Set Hooks
// ============================================

export function useAdSets(
  campaignId: string,
  params?: { status?: string; page?: number; size?: number }
) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: adsQueryKeys.adSets.list(organization?.id || '', campaignId, params),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return adSetApi.list(organization.id, campaignId, params);
    },
    enabled: !!organization?.id && !!campaignId,
  });
}

export function useAdSet(campaignId: string, adSetId: string) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: adsQueryKeys.adSets.detail(organization?.id || '', campaignId, adSetId),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return adSetApi.get(organization.id, campaignId, adSetId);
    },
    enabled: !!organization?.id && !!campaignId && !!adSetId,
  });
}

export function useCreateAdSet() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async ({
      campaignId,
      data,
    }: {
      campaignId: string;
      data: {
        name: string;
        audienceId?: string;
        dailyBudget?: number;
        bidAmount?: number;
        bidStrategy?: string;
        startDate?: string;
        endDate?: string;
      };
    }) => {
      if (!organization?.id) throw new Error('No organization');
      return adSetApi.create(organization.id, campaignId, data);
    },
    onSuccess: (_, { campaignId }) => {
      queryClient.invalidateQueries({
        queryKey: adsQueryKeys.adSets.all(organization?.id || '', campaignId),
      });
      toast.success('Ad set created');
    },
    onError: () => {
      toast.error('Failed to create ad set');
    },
  });
}

export function useUpdateAdSet() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async ({
      campaignId,
      adSetId,
      data,
    }: {
      campaignId: string;
      adSetId: string;
      data: {
        name?: string;
        audienceId?: string;
        dailyBudget?: number;
        bidAmount?: number;
        startDate?: string;
        endDate?: string;
      };
    }) => {
      if (!organization?.id) throw new Error('No organization');
      return adSetApi.update(organization.id, campaignId, adSetId, data);
    },
    onSuccess: (_, { campaignId }) => {
      queryClient.invalidateQueries({
        queryKey: adsQueryKeys.adSets.all(organization?.id || '', campaignId),
      });
      toast.success('Ad set updated');
    },
    onError: () => {
      toast.error('Failed to update ad set');
    },
  });
}

export function useDeleteAdSet() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async ({
      campaignId,
      adSetId,
    }: {
      campaignId: string;
      adSetId: string;
    }) => {
      if (!organization?.id) throw new Error('No organization');
      await adSetApi.delete(organization.id, campaignId, adSetId);
      return { campaignId, adSetId };
    },
    onSuccess: (_, { campaignId }) => {
      queryClient.invalidateQueries({
        queryKey: adsQueryKeys.adSets.all(organization?.id || '', campaignId),
      });
      toast.success('Ad set deleted');
    },
    onError: () => {
      toast.error('Failed to delete ad set');
    },
  });
}

// ============================================
// Ad Hooks
// ============================================

export function useAds(
  adSetId: string,
  params?: { status?: string; page?: number; size?: number }
) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: adsQueryKeys.ads.list(organization?.id || '', adSetId, params),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return adApi.list(organization.id, adSetId, params);
    },
    enabled: !!organization?.id && !!adSetId,
  });
}

export function useAd(adSetId: string, adId: string) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: adsQueryKeys.ads.detail(organization?.id || '', adSetId, adId),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return adApi.get(organization.id, adSetId, adId);
    },
    enabled: !!organization?.id && !!adSetId && !!adId,
  });
}

export function useCreateAd() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async ({
      adSetId,
      data,
    }: {
      adSetId: string;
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
      };
    }) => {
      if (!organization?.id) throw new Error('No organization');
      return adApi.create(organization.id, adSetId, data);
    },
    onSuccess: (_, { adSetId }) => {
      queryClient.invalidateQueries({
        queryKey: adsQueryKeys.ads.all(organization?.id || '', adSetId),
      });
      toast.success('Ad created');
    },
    onError: () => {
      toast.error('Failed to create ad');
    },
  });
}

export function useUpdateAd() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async ({
      adSetId,
      adId,
      data,
    }: {
      adSetId: string;
      adId: string;
      data: {
        name?: string;
        headline?: string;
        headlines?: string[];
        description?: string;
        descriptions?: string[];
        destinationUrl?: string;
        displayUrl?: string;
        callToAction?: string;
      };
    }) => {
      if (!organization?.id) throw new Error('No organization');
      return adApi.update(organization.id, adSetId, adId, data);
    },
    onSuccess: (_, { adSetId }) => {
      queryClient.invalidateQueries({
        queryKey: adsQueryKeys.ads.all(organization?.id || '', adSetId),
      });
      toast.success('Ad updated');
    },
    onError: () => {
      toast.error('Failed to update ad');
    },
  });
}

export function useDeleteAd() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async ({ adSetId, adId }: { adSetId: string; adId: string }) => {
      if (!organization?.id) throw new Error('No organization');
      await adApi.delete(organization.id, adSetId, adId);
      return { adSetId, adId };
    },
    onSuccess: (_, { adSetId }) => {
      queryClient.invalidateQueries({
        queryKey: adsQueryKeys.ads.all(organization?.id || '', adSetId),
      });
      toast.success('Ad deleted');
    },
    onError: () => {
      toast.error('Failed to delete ad');
    },
  });
}

// ============================================
// Creative Hooks
// ============================================

export function useAdCreatives(params?: {
  type?: string;
  search?: string;
  page?: number;
  size?: number;
}) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: adsQueryKeys.creatives.list(organization?.id || '', params),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return adCreativeApi.list(organization.id, params);
    },
    enabled: !!organization?.id,
  });
}

export function useAdCreative(creativeId: string) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: adsQueryKeys.creatives.detail(organization?.id || '', creativeId),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return adCreativeApi.get(organization.id, creativeId);
    },
    enabled: !!organization?.id && !!creativeId,
  });
}

export function useCreateAdCreative() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (data: CreateCreativeRequest) => {
      if (!organization?.id) throw new Error('No organization');
      return adCreativeApi.create(organization.id, data);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({
        queryKey: adsQueryKeys.creatives.all(organization?.id || ''),
      });
      toast.success('Creative created');
    },
    onError: () => {
      toast.error('Failed to create creative');
    },
  });
}

export function useUpdateAdCreative() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async ({
      creativeId,
      data,
    }: {
      creativeId: string;
      data: CreateCreativeRequest;
    }) => {
      if (!organization?.id) throw new Error('No organization');
      return adCreativeApi.update(organization.id, creativeId, data);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({
        queryKey: adsQueryKeys.creatives.all(organization?.id || ''),
      });
      toast.success('Creative updated');
    },
    onError: () => {
      toast.error('Failed to update creative');
    },
  });
}

export function useDeleteAdCreative() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (creativeId: string) => {
      if (!organization?.id) throw new Error('No organization');
      await adCreativeApi.delete(organization.id, creativeId);
      return creativeId;
    },
    onSuccess: () => {
      queryClient.invalidateQueries({
        queryKey: adsQueryKeys.creatives.all(organization?.id || ''),
      });
      toast.success('Creative deleted');
    },
    onError: () => {
      toast.error('Failed to delete creative');
    },
  });
}

export function useGenerateAdCreative() {
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (data: GenerateCreativeRequest) => {
      if (!organization?.id) throw new Error('No organization');
      return adCreativeApi.generate(organization.id, data);
    },
    onSuccess: () => {
      toast.success('Creative generated with AI');
    },
    onError: () => {
      toast.error('Failed to generate creative');
    },
  });
}

export function useSaveGeneratedCreative() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async ({
      generated,
      name,
    }: {
      generated: GeneratedCreative;
      name?: string;
    }) => {
      if (!organization?.id) throw new Error('No organization');
      return adCreativeApi.saveGenerated(organization.id, generated, name);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({
        queryKey: adsQueryKeys.creatives.all(organization?.id || ''),
      });
      toast.success('Generated creative saved');
    },
    onError: () => {
      toast.error('Failed to save creative');
    },
  });
}

// ============================================
// Audience Hooks
// ============================================

export function useAdAudiences(params?: {
  type?: string;
  search?: string;
  page?: number;
  size?: number;
}) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: adsQueryKeys.audiences.list(organization?.id || '', params),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return adAudienceApi.list(organization.id, params);
    },
    enabled: !!organization?.id,
  });
}

export function useAdAudience(audienceId: string) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: adsQueryKeys.audiences.detail(organization?.id || '', audienceId),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return adAudienceApi.get(organization.id, audienceId);
    },
    enabled: !!organization?.id && !!audienceId,
  });
}

export function useCreateAdAudience() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (data: CreateAudienceRequest) => {
      if (!organization?.id) throw new Error('No organization');
      return adAudienceApi.create(organization.id, data);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({
        queryKey: adsQueryKeys.audiences.all(organization?.id || ''),
      });
      toast.success('Audience created');
    },
    onError: () => {
      toast.error('Failed to create audience');
    },
  });
}

export function useUpdateAdAudience() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async ({
      audienceId,
      data,
    }: {
      audienceId: string;
      data: CreateAudienceRequest;
    }) => {
      if (!organization?.id) throw new Error('No organization');
      return adAudienceApi.update(organization.id, audienceId, data);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({
        queryKey: adsQueryKeys.audiences.all(organization?.id || ''),
      });
      toast.success('Audience updated');
    },
    onError: () => {
      toast.error('Failed to update audience');
    },
  });
}

export function useDeleteAdAudience() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (audienceId: string) => {
      if (!organization?.id) throw new Error('No organization');
      await adAudienceApi.delete(organization.id, audienceId);
      return audienceId;
    },
    onSuccess: () => {
      queryClient.invalidateQueries({
        queryKey: adsQueryKeys.audiences.all(organization?.id || ''),
      });
      toast.success('Audience deleted');
    },
    onError: () => {
      toast.error('Failed to delete audience');
    },
  });
}

export function useCreateLookalikeAudience() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async ({
      audienceId,
      name,
      percentage,
    }: {
      audienceId: string;
      name?: string;
      percentage?: number;
    }) => {
      if (!organization?.id) throw new Error('No organization');
      return adAudienceApi.createLookalike(organization.id, audienceId, name, percentage);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({
        queryKey: adsQueryKeys.audiences.all(organization?.id || ''),
      });
      toast.success('Lookalike audience created');
    },
    onError: () => {
      toast.error('Failed to create lookalike audience');
    },
  });
}

export function useSuggestAudiences() {
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async ({
      businessType,
      targetMarket,
    }: {
      businessType?: string;
      targetMarket?: string;
    }) => {
      if (!organization?.id) throw new Error('No organization');
      return adAudienceApi.suggest(organization.id, businessType, targetMarket);
    },
    onSuccess: () => {
      toast.success('AI audience suggestions generated');
    },
    onError: () => {
      toast.error('Failed to generate audience suggestions');
    },
  });
}

// ============================================
// Analytics Hooks
// ============================================

export function useAdsDashboard(startDate?: string, endDate?: string) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: adsQueryKeys.analytics.dashboard(organization?.id || '', {
      start: startDate,
      end: endDate,
    }),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return adAnalyticsApi.getDashboard(organization.id, startDate, endDate);
    },
    enabled: !!organization?.id,
    staleTime: 60000,
  });
}

export function useAdAnalytics(startDate?: string, endDate?: string) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: adsQueryKeys.analytics.detailed(organization?.id || '', {
      start: startDate,
      end: endDate,
    }),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return adAnalyticsApi.getAnalytics(organization.id, startDate, endDate);
    },
    enabled: !!organization?.id,
    staleTime: 60000,
  });
}

export function useBudgetRecommendations() {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: adsQueryKeys.analytics.budget(organization?.id || ''),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return adAnalyticsApi.getBudgetRecommendations(organization.id);
    },
    enabled: !!organization?.id,
    staleTime: 300000,
  });
}

// ============================================
// Platform Connection Hooks
// ============================================

export function useAdPlatformConnections() {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: adsQueryKeys.platforms.all(organization?.id || ''),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return adPlatformApi.listConnections(organization.id);
    },
    enabled: !!organization?.id,
  });
}

export function useConnectAdPlatform() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (data: {
      platform: string;
      accessToken: string;
      refreshToken?: string;
      tokenExpiresAt?: string;
      accountId?: string;
      accountName?: string;
    }) => {
      if (!organization?.id) throw new Error('No organization');
      return adPlatformApi.connect(organization.id, data);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({
        queryKey: adsQueryKeys.platforms.all(organization?.id || ''),
      });
      toast.success('Ad platform connected');
    },
    onError: () => {
      toast.error('Failed to connect ad platform');
    },
  });
}

export function useDisconnectAdPlatform() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (connectionId: string) => {
      if (!organization?.id) throw new Error('No organization');
      await adPlatformApi.disconnect(organization.id, connectionId);
      return connectionId;
    },
    onSuccess: () => {
      queryClient.invalidateQueries({
        queryKey: adsQueryKeys.platforms.all(organization?.id || ''),
      });
      toast.success('Ad platform disconnected');
    },
    onError: () => {
      toast.error('Failed to disconnect platform');
    },
  });
}

export function useTestAdPlatformConnection() {
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (connectionId: string) => {
      if (!organization?.id) throw new Error('No organization');
      return adPlatformApi.testConnection(organization.id, connectionId);
    },
    onSuccess: (result) => {
      if (result.success) {
        toast.success('Connection is healthy');
      } else {
        toast.warning(result.message);
      }
    },
    onError: () => {
      toast.error('Failed to test connection');
    },
  });
}

export function useSyncAdPlatform() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (connectionId: string) => {
      if (!organization?.id) throw new Error('No organization');
      return adPlatformApi.sync(organization.id, connectionId);
    },
    onSuccess: (result) => {
      queryClient.invalidateQueries({
        queryKey: adsQueryKeys.campaigns.all(organization?.id || ''),
      });
      toast.success(
        `Synced ${result.campaignsSynced} campaigns and ${result.adsSynced} ads`
      );
    },
    onError: () => {
      toast.error('Failed to sync platform data');
    },
  });
}

// ============================================
// Bid Optimization Hooks
// ============================================

export function useBidOptimizationRules() {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: adsQueryKeys.optimization.rules(organization?.id || ''),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return bidOptimizationApi.listRules(organization.id);
    },
    enabled: !!organization?.id,
  });
}

export function useCreateBidRule() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (data: {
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
    }) => {
      if (!organization?.id) throw new Error('No organization');
      return bidOptimizationApi.createRule(organization.id, data);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({
        queryKey: adsQueryKeys.optimization.rules(organization?.id || ''),
      });
      toast.success('Bid optimization rule created');
    },
    onError: () => {
      toast.error('Failed to create rule');
    },
  });
}

export function useUpdateBidRule() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async ({
      ruleId,
      data,
    }: {
      ruleId: string;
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
      };
    }) => {
      if (!organization?.id) throw new Error('No organization');
      return bidOptimizationApi.updateRule(organization.id, ruleId, data);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({
        queryKey: adsQueryKeys.optimization.rules(organization?.id || ''),
      });
      toast.success('Rule updated');
    },
    onError: () => {
      toast.error('Failed to update rule');
    },
  });
}

export function useDeleteBidRule() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (ruleId: string) => {
      if (!organization?.id) throw new Error('No organization');
      await bidOptimizationApi.deleteRule(organization.id, ruleId);
      return ruleId;
    },
    onSuccess: () => {
      queryClient.invalidateQueries({
        queryKey: adsQueryKeys.optimization.rules(organization?.id || ''),
      });
      toast.success('Rule deleted');
    },
    onError: () => {
      toast.error('Failed to delete rule');
    },
  });
}

export function useExecuteBidRule() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (ruleId: string) => {
      if (!organization?.id) throw new Error('No organization');
      return bidOptimizationApi.executeRule(organization.id, ruleId);
    },
    onSuccess: (result) => {
      queryClient.invalidateQueries({
        queryKey: adsQueryKeys.optimization.rules(organization?.id || ''),
      });
      if (result.executed) {
        toast.success(`Rule executed: ${result.actionTaken}`);
      } else {
        toast.info('Rule conditions not met');
      }
    },
    onError: () => {
      toast.error('Failed to execute rule');
    },
  });
}

// ============================================
// Competitor Intelligence Hooks
// ============================================

export function useCompetitorAds(params?: {
  platform?: string;
  competitorDomain?: string;
  isActive?: boolean;
  page?: number;
  size?: number;
}) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: adsQueryKeys.competitors.list(organization?.id || '', params),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return competitorAdsApi.list(organization.id, params);
    },
    enabled: !!organization?.id,
  });
}

export function useCompetitorAdsAnalysis() {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: adsQueryKeys.competitors.analysis(organization?.id || ''),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return competitorAdsApi.getAnalysis(organization.id);
    },
    enabled: !!organization?.id,
    staleTime: 300000,
  });
}

export function useDiscoverCompetitorAds() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (data: { domains: string[]; platforms?: string[] }) => {
      if (!organization?.id) throw new Error('No organization');
      return competitorAdsApi.discover(organization.id, data);
    },
    onSuccess: (result) => {
      queryClient.invalidateQueries({
        queryKey: adsQueryKeys.competitors.all(organization?.id || ''),
      });
      toast.success(`Discovered ${result.discovered} competitor ads`);
    },
    onError: () => {
      toast.error('Failed to discover competitor ads');
    },
  });
}

export function useTrackCompetitor() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async ({ domain, name }: { domain: string; name?: string }) => {
      if (!organization?.id) throw new Error('No organization');
      return competitorAdsApi.trackCompetitor(organization.id, domain, name);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({
        queryKey: adsQueryKeys.competitors.all(organization?.id || ''),
      });
      toast.success('Competitor added to tracking');
    },
    onError: () => {
      toast.error('Failed to track competitor');
    },
  });
}

export function useUntrackCompetitor() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (domain: string) => {
      if (!organization?.id) throw new Error('No organization');
      await competitorAdsApi.untrackCompetitor(organization.id, domain);
      return domain;
    },
    onSuccess: () => {
      queryClient.invalidateQueries({
        queryKey: adsQueryKeys.competitors.all(organization?.id || ''),
      });
      toast.success('Competitor removed from tracking');
    },
    onError: () => {
      toast.error('Failed to untrack competitor');
    },
  });
}

// ============================================
// AI Provider Hooks
// ============================================

export function useAdProviders() {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: adsQueryKeys.providers.all(organization?.id || ''),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return adProviderApi.list(organization.id);
    },
    enabled: !!organization?.id,
  });
}

export function useAdProvidersByType(type: string) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: adsQueryKeys.providers.byType(organization?.id || '', type),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return adProviderApi.listByType(organization.id, type);
    },
    enabled: !!organization?.id && !!type,
  });
}

export function useAdProviderUsage(period?: string) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: adsQueryKeys.providers.usage(organization?.id || '', period),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return adProviderApi.getUsage(organization.id, period);
    },
    enabled: !!organization?.id,
  });
}

export function useConfigureAdProvider() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (data: {
      providerCode: string;
      apiKey?: string;
      apiEndpoint?: string;
      isSelfHosted?: boolean;
      selfHostedEndpoint?: string;
      priority?: number;
      isEnabled?: boolean;
      isFallback?: boolean;
    }) => {
      if (!organization?.id) throw new Error('No organization');
      return adProviderApi.configure(organization.id, data);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({
        queryKey: adsQueryKeys.providers.all(organization?.id || ''),
      });
      toast.success('AI provider configured');
    },
    onError: () => {
      toast.error('Failed to configure provider');
    },
  });
}

export function useTestAdProvider() {
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (providerId: string) => {
      if (!organization?.id) throw new Error('No organization');
      return adProviderApi.test(organization.id, providerId);
    },
    onSuccess: (result) => {
      if (result.success) {
        toast.success('Provider test successful');
      } else {
        toast.warning(result.message);
      }
    },
    onError: () => {
      toast.error('Failed to test provider');
    },
  });
}

export function useDeleteAdProvider() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (providerId: string) => {
      if (!organization?.id) throw new Error('No organization');
      await adProviderApi.delete(organization.id, providerId);
      return providerId;
    },
    onSuccess: () => {
      queryClient.invalidateQueries({
        queryKey: adsQueryKeys.providers.all(organization?.id || ''),
      });
      toast.success('Provider configuration removed');
    },
    onError: () => {
      toast.error('Failed to remove provider');
    },
  });
}
