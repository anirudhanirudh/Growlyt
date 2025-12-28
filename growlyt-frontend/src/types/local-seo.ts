/**
 * Local SEO TypeScript Types
 */

// ============================================
// Enums
// ============================================

export type VerificationStatus = 'pending' | 'verified' | 'suspended';
export type PostType = 'update' | 'offer' | 'event' | 'product';
export type PostStatus = 'draft' | 'scheduled' | 'published' | 'expired' | 'failed';
export type CtaType = 'learn_more' | 'book' | 'order' | 'shop' | 'sign_up' | 'call';
export type ReviewPlatform = 'google' | 'yelp' | 'facebook' | 'tripadvisor' | 'trustpilot' | string;
export type ReviewSentiment = 'positive' | 'neutral' | 'negative';
export type ReviewStatus = 'new' | 'read' | 'responded' | 'ignored';
export type ResponseTone = 'professional' | 'friendly' | 'apologetic' | 'empathetic';
export type CitationStatus = 'pending' | 'submitted' | 'live' | 'error' | 'not_found' | 'needs_update';
export type PageType = 'city' | 'neighborhood' | 'service_area' | 'store';
export type LocationPageStatus = 'draft' | 'published' | 'archived';

// ============================================
// Dashboard Types
// ============================================

export interface LocalSeoDashboard {
  overview: DashboardOverview;
  gbpProfile: GbpProfileSummary | null;
  reviewsSummary: ReviewsSummary;
  citationsSummary: CitationsSummary;
  localContent: LocalContentSummary;
}

export interface DashboardOverview {
  gbpOptimizationScore: number;
  averageRating: number;
  totalReviews: number;
  reviewsThisMonth: number;
  citationScore: number;
  localRankings: {
    top3: number;
    top10: number;
  };
}

export interface GbpProfileSummary {
  id: string;
  businessName: string;
  verificationStatus: VerificationStatus;
  lastSynced: string | null;
  optimizationScore: number;
  issues: string[];
}

export interface ReviewsSummary {
  averageRating: number;
  totalReviews: number;
  byPlatform: Record<string, { count: number; avgRating: number | null }>;
  recentReviews: RecentReview[];
  pendingResponses: number;
}

export interface RecentReview {
  id: string;
  platform: ReviewPlatform;
  rating: number;
  excerpt: string;
  date: string;
  reviewerName: string;
  status: ReviewStatus;
}

export interface CitationsSummary {
  napScore: number;
  totalCitations: number;
  consistentCitations: number;
  issuesCitations: number;
  recentSubmissions: number;
}

export interface LocalContentSummary {
  locationPages: number;
  publishedPages: number;
  avgLocalTraffic: number;
}

// ============================================
// GBP Profile Types
// ============================================

export interface GbpProfile {
  id: string;
  googleLocationId: string | null;
  businessName: string;
  categoryPrimary: string | null;
  categoriesSecondary: string[];
  address: Record<string, string>;
  phone: string | null;
  website: string | null;
  description: string | null;
  shortDescription: string | null;
  hours: Record<string, { open: string; close: string }>;
  specialHours: Array<{ date: string; open?: string; close?: string; isClosed?: boolean }>;
  attributes: Record<string, unknown>;
  services: Array<{ name: string; description?: string; price?: string }>;
  products: Array<{ name: string; description?: string; price?: string; imageUrl?: string }>;
  photos: Array<{ url: string; type: string; isPrimary?: boolean }>;
  logoUrl: string | null;
  coverUrl: string | null;
  verificationStatus: VerificationStatus;
  lastSyncedAt: string | null;
  optimizationScore: number;
  optimizationIssues: OptimizationIssue[];
  isConnected: boolean;
  createdAt: string;
  updatedAt: string;
}

export interface OptimizationIssue {
  field: string;
  issue: string;
  recommendation: string;
  severity: 'low' | 'medium' | 'high';
}

export interface CreateGbpProfileRequest {
  businessName: string;
  categoryPrimary?: string;
  categoriesSecondary?: string[];
  address?: Record<string, string>;
  phone?: string;
  website?: string;
  shortDescription?: string;
  description?: string;
  hours?: Record<string, { open: string; close: string }>;
}

export interface UpdateGbpProfileRequest extends Partial<CreateGbpProfileRequest> {
  specialHours?: Array<{ date: string; open?: string; close?: string; isClosed?: boolean }>;
  attributes?: Record<string, unknown>;
  services?: Array<{ name: string; description?: string; price?: string }>;
  products?: Array<{ name: string; description?: string; price?: string; imageUrl?: string }>;
  logoUrl?: string;
  coverUrl?: string;
}

// ============================================
// GBP Post Types
// ============================================

export interface GbpPost {
  id: string;
  gbpProfileId: string;
  googlePostId: string | null;
  postType: PostType;
  title: string | null;
  content: string;
  ctaType: CtaType | null;
  ctaUrl: string | null;
  mediaUrl: string | null;
  mediaType: 'image' | 'video' | null;
  eventStartDate: string | null;
  eventEndDate: string | null;
  offerCode: string | null;
  offerTerms: string | null;
  status: PostStatus;
  scheduledAt: string | null;
  publishedAt: string | null;
  expiresAt: string | null;
  views: number;
  clicks: number;
  errorMessage: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface CreateGbpPostRequest {
  postType: PostType;
  title?: string;
  content: string;
  ctaType?: CtaType;
  ctaUrl?: string;
  mediaUrl?: string;
  mediaType?: 'image' | 'video';
  eventStartDate?: string;
  eventEndDate?: string;
  offerCode?: string;
  offerTerms?: string;
  scheduledAt?: string;
  expiresAt?: string;
  publishImmediately?: boolean;
}

export interface PostStats {
  publishedPosts: number;
  totalViews: number;
  totalClicks: number;
}

// ============================================
// Review Types
// ============================================

export interface Review {
  id: string;
  platform: ReviewPlatform;
  platformIcon: string;
  reviewerName: string;
  reviewerAvatarUrl: string | null;
  reviewerProfileUrl: string | null;
  rating: number;
  reviewText: string | null;
  reviewDate: string;
  photos: string[];
  sentiment: ReviewSentiment | null;
  sentimentScore: number | null;
  keywords: string[];
  status: ReviewStatus;
  hasResponse: boolean;
  responseText: string | null;
  responseDate: string | null;
  responseAuthor: string | null;
  hasDraftedResponse: boolean;
  draftedResponse: string | null;
  draftedResponseTone: ResponseTone | null;
  isFeatured: boolean;
  isFlagged: boolean;
  flagReason: string | null;
  needsAttention: boolean;
  attentionReason: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface ReviewListResponse {
  items: Review[];
  pagination: {
    page: number;
    size: number;
    total: number;
    totalPages: number;
  };
  summary: {
    averageRating: number;
    totalReviews: number;
    pendingResponses: number;
    bySentiment: Record<string, number>;
  };
}

export interface ReviewAnalytics {
  overview: {
    averageRating: number;
    totalReviews: number;
    reviewsThisMonth: number;
    ratingTrend: string;
    responseRate: number;
    avgResponseTime: string;
  };
  ratingDistribution: Record<number, number>;
  byPlatform: Array<{
    platform: string;
    count: number;
    averageRating: number | null;
    trend: string;
  }>;
  sentimentTrend: Array<{
    month: string;
    positive: number;
    neutral: number;
    negative: number;
  }>;
  topKeywords: Array<{
    keyword: string;
    count: number;
    sentiment: string;
  }>;
  competitorComparison: {
    yourRating: number;
    localAverage: number;
    industryAverage: number;
  };
}

export interface GenerateReviewResponseRequest {
  tone?: ResponseTone;
  includeCallToAction?: boolean;
  mentionSpecifics?: boolean;
  customInstructions?: string;
}

export interface GeneratedReviewResponse {
  suggestedResponse: string;
  alternatives: string[];
  tone: ResponseTone;
  keyPointsAddressed: string[];
  confidenceScore: number;
}

export interface RespondToReviewRequest {
  responseText: string;
  publishImmediately?: boolean;
}

// ============================================
// Citation Types
// ============================================

export interface CitationDirectory {
  id: string;
  name: string;
  domain: string;
  description: string | null;
  category: 'general' | 'industry_specific' | 'local';
  industry: string | null;
  country: string | null;
  domainAuthority: number;
  isFree: boolean;
  submissionUrl: string | null;
  submissionType: 'manual' | 'api' | 'automated';
  avgIndexingDays: number | null;
  requiresVerification: boolean;
  supportsImages: boolean;
  supportsHours: boolean;
  supportsDescription: boolean;
  logoUrl: string | null;
  priority: number;
}

export interface Citation {
  id: string;
  directoryId: string;
  directoryName: string;
  directoryDomain: string;
  directoryLogoUrl: string | null;
  listingUrl: string | null;
  businessName: string;
  addressLine1: string | null;
  addressLine2: string | null;
  city: string | null;
  state: string | null;
  zip: string | null;
  country: string | null;
  phone: string | null;
  website: string | null;
  description: string | null;
  categories: string[];
  napMatchScore: number | null;
  napIssues: NapIssue[];
  status: CitationStatus;
  submissionType: 'manual' | 'automated' | null;
  submittedAt: string | null;
  verifiedAt: string | null;
  lastCheckedAt: string | null;
  errorMessage: string | null;
  createdAt: string;
  updatedAt: string;
}

export interface NapIssue {
  field: string;
  expected: string;
  found: string;
  severity: 'low' | 'medium' | 'high';
}

export interface CitationListResponse {
  items: Citation[];
  pagination: {
    page: number;
    size: number;
    total: number;
    totalPages: number;
  };
  summary: {
    napScore: number;
    totalCitations: number;
    liveCitations: number;
    consistentCitations: number;
    inconsistentCitations: number;
    byStatus: Record<string, number>;
  };
}

export interface CreateCitationRequest {
  directoryId: string;
  listingUrl?: string;
  businessName: string;
  addressLine1?: string;
  addressLine2?: string;
  city?: string;
  state?: string;
  zip?: string;
  country?: string;
  phone?: string;
  website?: string;
  description?: string;
  categories?: string[];
}

export interface NapAuditResult {
  id: string;
  organizationId: string;
  gbpProfileId: string | null;
  auditDate: string;
  overallScore: number;
  totalCitationsChecked: number;
  consistentCitations: number;
  inconsistentCitations: number;
  missingCitations: number;
  canonicalName: string;
  canonicalAddress: string;
  canonicalPhone: string;
  canonicalWebsite: string | null;
  issues: Array<{
    citation: string;
    score: number;
    issues: NapIssue[];
  }>;
  recommendations: Array<{
    type: string;
    message: string;
    priority: string;
  }>;
  previousScore: number | null;
  scoreChange: number | null;
  createdAt: string;
}

// ============================================
// Location Page Types
// ============================================

export interface LocationPage {
  id: string;
  websiteId: string | null;
  gbpProfileId: string | null;
  pageType: PageType;
  title: string;
  slug: string;
  locationName: string;
  city: string | null;
  state: string | null;
  zip: string | null;
  country: string | null;
  latitude: number | null;
  longitude: number | null;
  contentSections: Array<Record<string, unknown>>;
  localSchema: Record<string, unknown>;
  metaTitle: string | null;
  metaDescription: string | null;
  targetKeywords: string[];
  heroImageUrl: string | null;
  galleryImages: string[];
  testimonials: Testimonial[];
  faqs: Faq[];
  nearbyLocations: NearbyLocation[];
  status: LocationPageStatus;
  publishedAt: string | null;
  publishedUrl: string | null;
  trafficLast30Days: number;
  rankings: KeywordRanking[];
  createdAt: string;
  updatedAt: string;
}

export interface Testimonial {
  author: string;
  text: string;
  rating: number | null;
  source: string | null;
}

export interface Faq {
  question: string;
  answer: string;
}

export interface NearbyLocation {
  pageId: string;
  name: string;
  slug: string;
  distance: number;
}

export interface KeywordRanking {
  keyword: string;
  position: number;
  change: number;
}

export interface CreateLocationPageRequest {
  websiteId?: string;
  gbpProfileId?: string;
  pageType: PageType;
  title: string;
  slug: string;
  locationName: string;
  city?: string;
  state?: string;
  zip?: string;
  country?: string;
  latitude?: number;
  longitude?: number;
  contentSections?: Array<Record<string, unknown>>;
  metaTitle?: string;
  metaDescription?: string;
  targetKeywords?: string[];
  heroImageUrl?: string;
  galleryImages?: string[];
}

export interface UpdateLocationPageRequest extends Partial<CreateLocationPageRequest> {
  localSchema?: Record<string, unknown>;
  testimonials?: Array<Record<string, unknown>>;
  faqs?: Array<Record<string, string>>;
}

export interface PageStats {
  totalPages: number;
  publishedPages: number;
  draftPages: number;
  totalTraffic: number;
  pagesByType: Record<string, number>;
}
