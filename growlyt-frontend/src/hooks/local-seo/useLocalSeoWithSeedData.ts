/**
 * Local SEO Hooks with Seed Data Fallback - MOD-09
 *
 * SAMPLE DATA INTEGRATION
 * These hooks wrap the original Local SEO hooks and provide seed data fallback
 * when the backend returns empty/error responses.
 *
 * Usage: Import these hooks instead of the original useLocalSeo hooks when
 * you want seed data fallback for visualization.
 */

import { useQuery } from '@tanstack/react-query';
import { useAuthStore } from '@/stores/authStore';
import {
  localSeoApi,
  gbpProfileApi,
  gbpPostApi,
  reviewApi,
  citationApi,
  locationPageApi,
} from '@/lib/api/local-seo';
import { localSeoSeedData } from '@/lib/seed-data/local-seo-seed-data';
import { localSeoKeys } from './useLocalSeo';
import type {
  LocalSeoDashboard,
  GbpProfile,
  GbpPost,
  PostStats,
  ReviewListResponse,
  Review,
  ReviewAnalytics,
  CitationDirectory,
  CitationListResponse,
  Citation,
  NapAuditResult,
  LocationPage,
  PageStats,
} from '@/types/local-seo';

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

export function useLocalSeoDashboardWithSeedData() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...localSeoKeys.dashboard(orgId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<LocalSeoDashboard>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const dashboard = await localSeoApi.getDashboard(orgId);
        if (dashboard) {
          return { data: dashboard, isFromSeedData: false };
        }
        throw new Error('No dashboard data');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedDashboard = localSeoSeedData.createDashboard();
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
// GBP Profile Hooks with Seed Data
// ============================================

export function useGbpProfilesWithSeedData() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...localSeoKeys.gbpProfiles(orgId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<GbpProfile[]>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const profiles = await gbpProfileApi.list(orgId);
        if (profiles && profiles.length > 0) {
          return { data: profiles, isFromSeedData: false };
        }
        throw new Error('No profiles');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedProfile = localSeoSeedData.createGbpProfile();
          return { data: [seedProfile], isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!orgId,
  });
}

export function useGbpProfileWithSeedData(profileId: string) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...localSeoKeys.gbpProfile(orgId, profileId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<GbpProfile>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const profile = await gbpProfileApi.get(orgId, profileId);
        if (profile) {
          return { data: profile, isFromSeedData: false };
        }
        throw new Error('Profile not found');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedProfile = localSeoSeedData.createGbpProfile();
          seedProfile.id = profileId;
          return { data: seedProfile, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!orgId && !!profileId,
  });
}

// ============================================
// GBP Posts Hooks with Seed Data
// ============================================

export function useGbpPostsWithSeedData(
  profileId: string,
  params?: { page?: number; size?: number }
) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...localSeoKeys.gbpPosts(orgId, profileId), params, 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<{ content: GbpPost[]; totalElements: number }>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const result = await gbpPostApi.list(orgId, profileId, params);
        if (result && result.content && result.content.length > 0) {
          return { data: result, isFromSeedData: false };
        }
        throw new Error('Empty posts');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedPosts = localSeoSeedData.createGbpPosts(4);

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
    enabled: !!orgId && !!profileId,
  });
}

export function useGbpPostStatsWithSeedData(profileId: string) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...localSeoKeys.gbpPostStats(orgId, profileId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<PostStats>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const stats = await gbpPostApi.getStats(orgId, profileId);
        if (stats) {
          return { data: stats, isFromSeedData: false };
        }
        throw new Error('No stats');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedStats = localSeoSeedData.createPostStats();
          return { data: seedStats, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!orgId && !!profileId,
  });
}

// ============================================
// Reviews Hooks with Seed Data
// ============================================

export function useReviewsWithSeedData(params?: {
  platform?: string;
  sentiment?: string;
  status?: string;
  minRating?: number;
  maxRating?: number;
  page?: number;
  size?: number;
}) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...localSeoKeys.reviews(orgId), params, 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<ReviewListResponse>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const result = await reviewApi.list(orgId, params);
        if (result && result.items && result.items.length > 0) {
          return { data: result, isFromSeedData: false };
        }
        throw new Error('Empty reviews');
      } catch (error) {
        if (shouldUseSeedData()) {
          let seedReviews = localSeoSeedData.createReviews(10);

          // Apply filters
          if (params?.platform) {
            seedReviews = seedReviews.filter((r) => r.platform === params.platform);
          }
          if (params?.sentiment) {
            seedReviews = seedReviews.filter((r) => r.sentiment === params.sentiment);
          }
          if (params?.status) {
            seedReviews = seedReviews.filter((r) => r.status === params.status);
          }
          if (params?.minRating !== undefined) {
            seedReviews = seedReviews.filter((r) => r.rating >= params.minRating!);
          }
          if (params?.maxRating !== undefined) {
            seedReviews = seedReviews.filter((r) => r.rating <= params.maxRating!);
          }

          const page = params?.page || 0;
          const size = params?.size || 20;
          const paginatedReviews = seedReviews.slice(page * size, (page + 1) * size);

          return {
            data: {
              items: paginatedReviews,
              pagination: {
                page,
                size,
                total: seedReviews.length,
                totalPages: Math.ceil(seedReviews.length / size),
              },
              summary: {
                averageRating: 4.3,
                totalReviews: seedReviews.length,
                pendingResponses: seedReviews.filter((r) => r.status === 'new').length,
                bySentiment: { positive: 6, neutral: 3, negative: 1 },
              },
            },
            isFromSeedData: true,
          };
        }
        throw error;
      }
    },
    enabled: !!orgId,
  });
}

export function useReviewWithSeedData(reviewId: string) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...localSeoKeys.review(orgId, reviewId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<Review>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const review = await reviewApi.get(orgId, reviewId);
        if (review) {
          return { data: review, isFromSeedData: false };
        }
        throw new Error('Review not found');
      } catch (error) {
        if (shouldUseSeedData()) {
          const index = parseInt(reviewId.replace('review-', '')) - 1 || 0;
          const seedReview = localSeoSeedData.createReview(index);
          seedReview.id = reviewId;
          return { data: seedReview, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!orgId && !!reviewId,
  });
}

export function useReviewAnalyticsWithSeedData() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...localSeoKeys.reviewAnalytics(orgId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<ReviewAnalytics>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const analytics = await reviewApi.getAnalytics(orgId);
        if (analytics) {
          return { data: analytics, isFromSeedData: false };
        }
        throw new Error('No analytics');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedAnalytics = localSeoSeedData.createReviewAnalytics();
          return { data: seedAnalytics, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!orgId,
  });
}

export function useReviewsNeedsAttentionWithSeedData() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...localSeoKeys.needsAttention(orgId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<Review[]>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const reviews = await reviewApi.getNeedsAttention(orgId);
        if (reviews && reviews.length > 0) {
          return { data: reviews, isFromSeedData: false };
        }
        throw new Error('No reviews needing attention');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedReviews = localSeoSeedData.createReviews(10)
            .filter((r) => r.needsAttention);
          return { data: seedReviews, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!orgId,
  });
}

// ============================================
// Citations Hooks with Seed Data
// ============================================

export function useCitationDirectoriesWithSeedData(params?: { category?: string; industry?: string }) {
  return useQuery({
    queryKey: [...localSeoKeys.directories(), params, 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<CitationDirectory[]>> => {
      try {
        const directories = await citationApi.getDirectories(params);
        if (directories && directories.length > 0) {
          return { data: directories, isFromSeedData: false };
        }
        throw new Error('No directories');
      } catch (error) {
        if (shouldUseSeedData()) {
          let seedDirectories = localSeoSeedData.createCitationDirectories(8);

          // Apply filters
          if (params?.category) {
            seedDirectories = seedDirectories.filter((d) => d.category === params.category);
          }
          if (params?.industry) {
            seedDirectories = seedDirectories.filter((d) => d.industry === params.industry);
          }

          return { data: seedDirectories, isFromSeedData: true };
        }
        throw error;
      }
    },
  });
}

export function useCitationsWithSeedData(params?: {
  status?: string;
  hasIssues?: boolean;
  page?: number;
  size?: number;
}) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...localSeoKeys.citations(orgId), params, 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<CitationListResponse>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const result = await citationApi.list(orgId, params);
        if (result && result.items && result.items.length > 0) {
          return { data: result, isFromSeedData: false };
        }
        throw new Error('Empty citations');
      } catch (error) {
        if (shouldUseSeedData()) {
          let seedCitations = localSeoSeedData.createCitations(8);

          // Apply filters
          if (params?.status) {
            seedCitations = seedCitations.filter((c) => c.status === params.status);
          }
          if (params?.hasIssues) {
            seedCitations = seedCitations.filter((c) => c.napIssues.length > 0);
          }

          const page = params?.page || 0;
          const size = params?.size || 20;
          const paginatedCitations = seedCitations.slice(page * size, (page + 1) * size);

          const listResponse = localSeoSeedData.createCitationListResponse();
          listResponse.items = paginatedCitations;
          listResponse.pagination = {
            page,
            size,
            total: seedCitations.length,
            totalPages: Math.ceil(seedCitations.length / size),
          };

          return { data: listResponse, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!orgId,
  });
}

export function useCitationWithSeedData(citationId: string) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...localSeoKeys.citation(orgId, citationId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<Citation>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const citation = await citationApi.get(orgId, citationId);
        if (citation) {
          return { data: citation, isFromSeedData: false };
        }
        throw new Error('Citation not found');
      } catch (error) {
        if (shouldUseSeedData()) {
          const index = parseInt(citationId.replace('citation-', '')) - 1 || 0;
          const seedCitation = localSeoSeedData.createCitation(index);
          seedCitation.id = citationId;
          return { data: seedCitation, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!orgId && !!citationId,
  });
}

export function useNapAuditResultWithSeedData() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...localSeoKeys.citations(orgId), 'nap-audit', 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<NapAuditResult>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const result = await citationApi.getLatestNapAudit(orgId);
        if (result) {
          return { data: result, isFromSeedData: false };
        }
        throw new Error('No NAP audit result');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedResult = localSeoSeedData.createNapAuditResult();
          return { data: seedResult, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!orgId,
  });
}

// ============================================
// Location Pages Hooks with Seed Data
// ============================================

export function useLocationPagesWithSeedData(params?: {
  status?: string;
  pageType?: string;
  page?: number;
  size?: number;
}) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...localSeoKeys.locationPages(orgId), params, 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<{ content: LocationPage[]; totalElements: number }>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const result = await locationPageApi.list(orgId, params);
        if (result && result.content && result.content.length > 0) {
          return { data: result, isFromSeedData: false };
        }
        throw new Error('Empty location pages');
      } catch (error) {
        if (shouldUseSeedData()) {
          let seedPages = localSeoSeedData.createLocationPages(5);

          // Apply filters
          if (params?.status) {
            seedPages = seedPages.filter((p) => p.status === params.status);
          }
          if (params?.pageType) {
            seedPages = seedPages.filter((p) => p.pageType === params.pageType);
          }

          const page = params?.page || 0;
          const size = params?.size || 20;
          const paginatedPages = seedPages.slice(page * size, (page + 1) * size);

          return {
            data: { content: paginatedPages, totalElements: seedPages.length },
            isFromSeedData: true,
          };
        }
        throw error;
      }
    },
    enabled: !!orgId,
  });
}

export function useLocationPageWithSeedData(pageId: string) {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...localSeoKeys.locationPage(orgId, pageId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<LocationPage>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const page = await locationPageApi.get(orgId, pageId);
        if (page) {
          return { data: page, isFromSeedData: false };
        }
        throw new Error('Location page not found');
      } catch (error) {
        if (shouldUseSeedData()) {
          const index = parseInt(pageId.replace('location-', '')) - 1 || 0;
          const seedPage = localSeoSeedData.createLocationPage(index);
          seedPage.id = pageId;
          return { data: seedPage, isFromSeedData: true };
        }
        throw error;
      }
    },
    enabled: !!orgId && !!pageId,
  });
}

export function useLocationPageStatsWithSeedData() {
  const organization = useAuthStore((s) => s.organization);
  const orgId = organization?.id || '';

  return useQuery({
    queryKey: [...localSeoKeys.locationPageStats(orgId), 'with-seed'],
    queryFn: async (): Promise<SeedDataResult<PageStats>> => {
      if (!orgId) throw new Error('No organization');

      try {
        const stats = await locationPageApi.getStats(orgId);
        if (stats) {
          return { data: stats, isFromSeedData: false };
        }
        throw new Error('No stats');
      } catch (error) {
        if (shouldUseSeedData()) {
          const seedStats = localSeoSeedData.createPageStats();
          return { data: seedStats, isFromSeedData: true };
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

export const localSeoHooksWithSeedData = {
  useLocalSeoDashboardWithSeedData,
  useGbpProfilesWithSeedData,
  useGbpProfileWithSeedData,
  useGbpPostsWithSeedData,
  useGbpPostStatsWithSeedData,
  useReviewsWithSeedData,
  useReviewWithSeedData,
  useReviewAnalyticsWithSeedData,
  useReviewsNeedsAttentionWithSeedData,
  useCitationDirectoriesWithSeedData,
  useCitationsWithSeedData,
  useCitationWithSeedData,
  useNapAuditResultWithSeedData,
  useLocationPagesWithSeedData,
  useLocationPageWithSeedData,
  useLocationPageStatsWithSeedData,
};
