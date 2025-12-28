/**
 * Local SEO API client
 */
import type {
  LocalSeoDashboard,
  GbpProfile,
  CreateGbpProfileRequest,
  UpdateGbpProfileRequest,
  GbpPost,
  CreateGbpPostRequest,
  PostStats,
  Review,
  ReviewListResponse,
  ReviewAnalytics,
  GenerateReviewResponseRequest,
  GeneratedReviewResponse,
  RespondToReviewRequest,
  CitationDirectory,
  Citation,
  CitationListResponse,
  CreateCitationRequest,
  NapAuditResult,
  LocationPage,
  CreateLocationPageRequest,
  UpdateLocationPageRequest,
  PageStats,
} from '@/types/local-seo';

const API_BASE = process.env.NEXT_PUBLIC_API_URL || '/api/v1';

async function fetchApi<T>(url: string, options?: RequestInit): Promise<T> {
  const response = await fetch(`${API_BASE}${url}`, {
    ...options,
    headers: {
      'Content-Type': 'application/json',
      ...options?.headers,
    },
    credentials: 'include',
  });

  if (!response.ok) {
    const error = await response.json().catch(() => ({ message: 'Request failed' }));
    throw new Error(error.message || `HTTP ${response.status}`);
  }

  return response.json();
}

// ============================================
// Dashboard API
// ============================================

export const localSeoApi = {
  getDashboard: (orgId: string) =>
    fetchApi<LocalSeoDashboard>(`/organizations/${orgId}/local-seo/dashboard`),
};

// ============================================
// GBP Profile API
// ============================================

export const gbpProfileApi = {
  list: (orgId: string) =>
    fetchApi<GbpProfile[]>(`/organizations/${orgId}/local-seo/gbp/profiles`),

  get: (orgId: string, profileId: string) =>
    fetchApi<GbpProfile>(`/organizations/${orgId}/local-seo/gbp/profiles/${profileId}`),

  create: (orgId: string, data: CreateGbpProfileRequest) =>
    fetchApi<GbpProfile>(`/organizations/${orgId}/local-seo/gbp/profiles`, {
      method: 'POST',
      body: JSON.stringify(data),
    }),

  update: (orgId: string, profileId: string, data: UpdateGbpProfileRequest) =>
    fetchApi<GbpProfile>(`/organizations/${orgId}/local-seo/gbp/profiles/${profileId}`, {
      method: 'PUT',
      body: JSON.stringify(data),
    }),

  delete: (orgId: string, profileId: string) =>
    fetchApi<void>(`/organizations/${orgId}/local-seo/gbp/profiles/${profileId}`, {
      method: 'DELETE',
    }),

  sync: (orgId: string, profileId: string) =>
    fetchApi<GbpProfile>(`/organizations/${orgId}/local-seo/gbp/profiles/${profileId}/sync`, {
      method: 'POST',
    }),
};

// ============================================
// GBP Post API
// ============================================

export const gbpPostApi = {
  list: (orgId: string, profileId: string, params?: { page?: number; size?: number }) => {
    const searchParams = new URLSearchParams();
    if (params?.page !== undefined) searchParams.set('page', String(params.page));
    if (params?.size !== undefined) searchParams.set('size', String(params.size));
    const query = searchParams.toString();
    return fetchApi<{ content: GbpPost[]; totalElements: number; totalPages: number }>(
      `/organizations/${orgId}/local-seo/gbp/profiles/${profileId}/posts${query ? `?${query}` : ''}`
    );
  },

  get: (orgId: string, profileId: string, postId: string) =>
    fetchApi<GbpPost>(`/organizations/${orgId}/local-seo/gbp/profiles/${profileId}/posts/${postId}`),

  create: (orgId: string, profileId: string, data: CreateGbpPostRequest) =>
    fetchApi<GbpPost>(`/organizations/${orgId}/local-seo/gbp/profiles/${profileId}/posts`, {
      method: 'POST',
      body: JSON.stringify(data),
    }),

  update: (orgId: string, profileId: string, postId: string, data: CreateGbpPostRequest) =>
    fetchApi<GbpPost>(`/organizations/${orgId}/local-seo/gbp/profiles/${profileId}/posts/${postId}`, {
      method: 'PUT',
      body: JSON.stringify(data),
    }),

  delete: (orgId: string, profileId: string, postId: string) =>
    fetchApi<void>(`/organizations/${orgId}/local-seo/gbp/profiles/${profileId}/posts/${postId}`, {
      method: 'DELETE',
    }),

  publish: (orgId: string, profileId: string, postId: string) =>
    fetchApi<GbpPost>(`/organizations/${orgId}/local-seo/gbp/profiles/${profileId}/posts/${postId}/publish`, {
      method: 'POST',
    }),

  getStats: (orgId: string, profileId: string) =>
    fetchApi<PostStats>(`/organizations/${orgId}/local-seo/gbp/profiles/${profileId}/posts/stats`),
};

// ============================================
// Review API
// ============================================

export const reviewApi = {
  list: (orgId: string, params?: {
    platform?: string;
    sentiment?: string;
    status?: string;
    minRating?: number;
    maxRating?: number;
    page?: number;
    size?: number;
  }) => {
    const searchParams = new URLSearchParams();
    if (params?.platform) searchParams.set('platform', params.platform);
    if (params?.sentiment) searchParams.set('sentiment', params.sentiment);
    if (params?.status) searchParams.set('status', params.status);
    if (params?.minRating !== undefined) searchParams.set('minRating', String(params.minRating));
    if (params?.maxRating !== undefined) searchParams.set('maxRating', String(params.maxRating));
    if (params?.page !== undefined) searchParams.set('page', String(params.page));
    if (params?.size !== undefined) searchParams.set('size', String(params.size));
    const query = searchParams.toString();
    return fetchApi<ReviewListResponse>(
      `/organizations/${orgId}/local-seo/reviews${query ? `?${query}` : ''}`
    );
  },

  get: (orgId: string, reviewId: string) =>
    fetchApi<Review>(`/organizations/${orgId}/local-seo/reviews/${reviewId}`),

  getAnalytics: (orgId: string) =>
    fetchApi<ReviewAnalytics>(`/organizations/${orgId}/local-seo/reviews/analytics`),

  getNeedsAttention: (orgId: string) =>
    fetchApi<Review[]>(`/organizations/${orgId}/local-seo/reviews/needs-attention`),

  markAsRead: (orgId: string, reviewId: string) =>
    fetchApi<Review>(`/organizations/${orgId}/local-seo/reviews/${reviewId}/mark-read`, {
      method: 'POST',
    }),

  toggleFeatured: (orgId: string, reviewId: string) =>
    fetchApi<Review>(`/organizations/${orgId}/local-seo/reviews/${reviewId}/toggle-featured`, {
      method: 'POST',
    }),

  flag: (orgId: string, reviewId: string, reason: string) =>
    fetchApi<Review>(`/organizations/${orgId}/local-seo/reviews/${reviewId}/flag?reason=${encodeURIComponent(reason)}`, {
      method: 'POST',
    }),

  generateResponse: (orgId: string, reviewId: string, data: GenerateReviewResponseRequest) =>
    fetchApi<GeneratedReviewResponse>(`/organizations/${orgId}/local-seo/reviews/${reviewId}/generate-response`, {
      method: 'POST',
      body: JSON.stringify(data),
    }),

  respond: (orgId: string, reviewId: string, data: RespondToReviewRequest) =>
    fetchApi<Review>(`/organizations/${orgId}/local-seo/reviews/${reviewId}/respond`, {
      method: 'POST',
      body: JSON.stringify(data),
    }),
};

// ============================================
// Citation API
// ============================================

export const citationApi = {
  getDirectories: (params?: { category?: string; industry?: string }) => {
    const searchParams = new URLSearchParams();
    if (params?.category) searchParams.set('category', params.category);
    if (params?.industry) searchParams.set('industry', params.industry);
    const query = searchParams.toString();
    // Directories don't need orgId, but we pass it for consistency
    return fetchApi<CitationDirectory[]>(
      `/organizations/default/local-seo/citations/directories${query ? `?${query}` : ''}`
    );
  },

  getRecommendedDirectories: (orgId: string, limit?: number) => {
    const searchParams = new URLSearchParams();
    if (limit !== undefined) searchParams.set('limit', String(limit));
    const query = searchParams.toString();
    return fetchApi<CitationDirectory[]>(
      `/organizations/${orgId}/local-seo/citations/directories/recommended${query ? `?${query}` : ''}`
    );
  },

  list: (orgId: string, params?: { status?: string; hasIssues?: boolean; page?: number; size?: number }) => {
    const searchParams = new URLSearchParams();
    if (params?.status) searchParams.set('status', params.status);
    if (params?.hasIssues !== undefined) searchParams.set('hasIssues', String(params.hasIssues));
    if (params?.page !== undefined) searchParams.set('page', String(params.page));
    if (params?.size !== undefined) searchParams.set('size', String(params.size));
    const query = searchParams.toString();
    return fetchApi<CitationListResponse>(
      `/organizations/${orgId}/local-seo/citations${query ? `?${query}` : ''}`
    );
  },

  get: (orgId: string, citationId: string) =>
    fetchApi<Citation>(`/organizations/${orgId}/local-seo/citations/${citationId}`),

  create: (orgId: string, data: CreateCitationRequest) =>
    fetchApi<Citation>(`/organizations/${orgId}/local-seo/citations`, {
      method: 'POST',
      body: JSON.stringify(data),
    }),

  update: (orgId: string, citationId: string, data: CreateCitationRequest) =>
    fetchApi<Citation>(`/organizations/${orgId}/local-seo/citations/${citationId}`, {
      method: 'PUT',
      body: JSON.stringify(data),
    }),

  delete: (orgId: string, citationId: string) =>
    fetchApi<void>(`/organizations/${orgId}/local-seo/citations/${citationId}`, {
      method: 'DELETE',
    }),

  submit: (orgId: string, citationId: string) =>
    fetchApi<Citation>(`/organizations/${orgId}/local-seo/citations/${citationId}/submit`, {
      method: 'POST',
    }),

  runNapAudit: (orgId: string) =>
    fetchApi<NapAuditResult>(`/organizations/${orgId}/local-seo/citations/nap-audit`, {
      method: 'POST',
    }),

  getLatestNapAudit: (orgId: string) =>
    fetchApi<NapAuditResult>(`/organizations/${orgId}/local-seo/citations/nap-audit/latest`),
};

// ============================================
// Location Page API
// ============================================

export const locationPageApi = {
  list: (orgId: string, params?: { status?: string; pageType?: string; page?: number; size?: number }) => {
    const searchParams = new URLSearchParams();
    if (params?.status) searchParams.set('status', params.status);
    if (params?.pageType) searchParams.set('pageType', params.pageType);
    if (params?.page !== undefined) searchParams.set('page', String(params.page));
    if (params?.size !== undefined) searchParams.set('size', String(params.size));
    const query = searchParams.toString();
    return fetchApi<{ content: LocationPage[]; totalElements: number; totalPages: number }>(
      `/organizations/${orgId}/local-seo/location-pages${query ? `?${query}` : ''}`
    );
  },

  get: (orgId: string, pageId: string) =>
    fetchApi<LocationPage>(`/organizations/${orgId}/local-seo/location-pages/${pageId}`),

  create: (orgId: string, data: CreateLocationPageRequest) =>
    fetchApi<LocationPage>(`/organizations/${orgId}/local-seo/location-pages`, {
      method: 'POST',
      body: JSON.stringify(data),
    }),

  update: (orgId: string, pageId: string, data: UpdateLocationPageRequest) =>
    fetchApi<LocationPage>(`/organizations/${orgId}/local-seo/location-pages/${pageId}`, {
      method: 'PUT',
      body: JSON.stringify(data),
    }),

  delete: (orgId: string, pageId: string) =>
    fetchApi<void>(`/organizations/${orgId}/local-seo/location-pages/${pageId}`, {
      method: 'DELETE',
    }),

  publish: (orgId: string, pageId: string) =>
    fetchApi<LocationPage>(`/organizations/${orgId}/local-seo/location-pages/${pageId}/publish`, {
      method: 'POST',
    }),

  unpublish: (orgId: string, pageId: string) =>
    fetchApi<LocationPage>(`/organizations/${orgId}/local-seo/location-pages/${pageId}/unpublish`, {
      method: 'POST',
    }),

  archive: (orgId: string, pageId: string) =>
    fetchApi<LocationPage>(`/organizations/${orgId}/local-seo/location-pages/${pageId}/archive`, {
      method: 'POST',
    }),

  generateContent: (orgId: string, pageId: string) =>
    fetchApi<LocationPage>(`/organizations/${orgId}/local-seo/location-pages/${pageId}/generate-content`, {
      method: 'POST',
    }),

  getStats: (orgId: string) =>
    fetchApi<PageStats>(`/organizations/${orgId}/local-seo/location-pages/stats`),
};
