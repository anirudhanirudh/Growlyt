/**
 * Local SEO Seed Data - MOD-09
 *
 * SAMPLE DATA FOR VISUALIZATION PURPOSES
 * This data is for UI testing and demonstration only.
 * Will be removed once backend integration is complete.
 *
 * All data marked with [SAMPLE] indicator in UI
 */

import type {
  LocalSeoDashboard,
  DashboardOverview,
  GbpProfileSummary,
  ReviewsSummary,
  CitationsSummary,
  LocalContentSummary,
  GbpProfile,
  OptimizationIssue,
  GbpPost,
  PostType,
  PostStatus,
  CtaType,
  Review,
  ReviewPlatform,
  ReviewSentiment,
  ReviewStatus,
  ReviewListResponse,
  ReviewAnalytics,
  GeneratedReviewResponse,
  CitationDirectory,
  Citation,
  CitationStatus,
  CitationListResponse,
  NapAuditResult,
  LocationPage,
  PageType,
  LocationPageStatus,
  PostStats,
  PageStats,
} from '@/types/local-seo';

// ============================================
// Helper to generate dates
// ============================================

const now = new Date();
const daysAgo = (days: number) => new Date(now.getTime() - days * 24 * 60 * 60 * 1000).toISOString();
const hoursAgo = (hours: number) => new Date(now.getTime() - hours * 60 * 60 * 1000).toISOString();
const daysFromNow = (days: number) => new Date(now.getTime() + days * 24 * 60 * 60 * 1000).toISOString();

// ============================================
// GBP Profile Seed Data
// ============================================

const businessName = 'Acme Digital Marketing';
const businessAddress = {
  street: '123 Main Street',
  city: 'San Francisco',
  state: 'CA',
  zip: '94102',
  country: 'USA',
};

export function createSeedGbpProfile(): GbpProfile {
  return {
    id: 'gbp-1',
    googleLocationId: 'ChIJrTLr-GyuEmsRBfy61i59si0',
    businessName,
    categoryPrimary: 'Marketing Agency',
    categoriesSecondary: ['SEO Agency', 'Digital Marketing Consultant'],
    address: businessAddress,
    phone: '+1 (415) 555-0123',
    website: 'https://acmedigital.com',
    description: 'Acme Digital Marketing is a full-service digital marketing agency specializing in SEO, content marketing, and PPC advertising. We help businesses grow their online presence.',
    shortDescription: 'Full-service digital marketing agency',
    hours: {
      monday: { open: '09:00', close: '18:00' },
      tuesday: { open: '09:00', close: '18:00' },
      wednesday: { open: '09:00', close: '18:00' },
      thursday: { open: '09:00', close: '18:00' },
      friday: { open: '09:00', close: '17:00' },
      saturday: { open: 'closed', close: 'closed' },
      sunday: { open: 'closed', close: 'closed' },
    },
    specialHours: [
      { date: '2025-12-25', isClosed: true },
      { date: '2025-01-01', isClosed: true },
    ],
    attributes: {
      'wheelchair_accessible': true,
      'free_parking': true,
      'accepts_credit_cards': true,
    },
    services: [
      { name: 'SEO Services', description: 'Search engine optimization', price: 'Starting at $1,500/mo' },
      { name: 'PPC Management', description: 'Google Ads management', price: 'Starting at $1,000/mo' },
      { name: 'Content Marketing', description: 'Blog and content creation', price: 'Starting at $2,000/mo' },
    ],
    products: [],
    photos: [
      { url: 'https://example.com/office.jpg', type: 'exterior', isPrimary: true },
      { url: 'https://example.com/team.jpg', type: 'team', isPrimary: false },
    ],
    logoUrl: 'https://example.com/logo.png',
    coverUrl: 'https://example.com/cover.jpg',
    verificationStatus: 'verified',
    lastSyncedAt: hoursAgo(2),
    optimizationScore: 82,
    optimizationIssues: [
      {
        field: 'description',
        issue: 'Description is under 750 characters',
        recommendation: 'Expand description to include more keywords and details',
        severity: 'medium',
      },
      {
        field: 'photos',
        issue: 'Only 2 photos uploaded',
        recommendation: 'Add more photos of your business, services, and team',
        severity: 'low',
      },
    ],
    isConnected: true,
    createdAt: daysAgo(365),
    updatedAt: hoursAgo(2),
  };
}

export function createSeedGbpProfileSummary(): GbpProfileSummary {
  return {
    id: 'gbp-1',
    businessName,
    verificationStatus: 'verified',
    lastSynced: hoursAgo(2),
    optimizationScore: 82,
    issues: ['Description under 750 chars', 'Only 2 photos'],
  };
}

// ============================================
// GBP Posts Seed Data
// ============================================

const postTemplates = [
  {
    type: 'update' as PostType,
    title: 'New SEO Report Feature',
    content: 'We\'re excited to announce our new automated SEO reporting feature! Get detailed insights delivered to your inbox weekly.',
  },
  {
    type: 'offer' as PostType,
    title: '20% Off First Month',
    content: 'New clients get 20% off their first month of SEO services. Limited time offer!',
  },
  {
    type: 'event' as PostType,
    title: 'Free SEO Workshop',
    content: 'Join us for a free online workshop on SEO best practices for 2025. Learn from our experts!',
  },
  {
    type: 'update' as PostType,
    title: 'Client Success Story',
    content: 'Our client saw a 150% increase in organic traffic in just 6 months. Read their success story!',
  },
];

export function createSeedGbpPost(index: number): GbpPost {
  const template = postTemplates[index % postTemplates.length];
  const statuses: PostStatus[] = ['published', 'scheduled', 'draft', 'expired'];
  const status = statuses[index % statuses.length];

  return {
    id: `post-${index + 1}`,
    gbpProfileId: 'gbp-1',
    googlePostId: status === 'published' ? `google-post-${index + 1}` : null,
    postType: template.type,
    title: template.title,
    content: template.content,
    ctaType: 'learn_more' as CtaType,
    ctaUrl: 'https://acmedigital.com/contact',
    mediaUrl: `https://example.com/post-image-${index + 1}.jpg`,
    mediaType: 'image',
    eventStartDate: template.type === 'event' ? daysFromNow(7) : null,
    eventEndDate: template.type === 'event' ? daysFromNow(7) : null,
    offerCode: template.type === 'offer' ? 'NEWCLIENT20' : null,
    offerTerms: template.type === 'offer' ? 'Valid for new clients only' : null,
    status,
    scheduledAt: status === 'scheduled' ? daysFromNow(2) : null,
    publishedAt: status === 'published' ? daysAgo(index * 7) : null,
    expiresAt: template.type === 'offer' ? daysFromNow(30) : null,
    views: status === 'published' ? Math.floor(Math.random() * 500) + 100 : 0,
    clicks: status === 'published' ? Math.floor(Math.random() * 50) + 10 : 0,
    errorMessage: null,
    createdAt: daysAgo(index * 7 + 1),
    updatedAt: daysAgo(index * 7),
  };
}

export function createSeedGbpPosts(count: number = 4): GbpPost[] {
  return Array.from({ length: count }, (_, i) => createSeedGbpPost(i));
}

export function createSeedPostStats(): PostStats {
  return {
    publishedPosts: 12,
    totalViews: 2450,
    totalClicks: 185,
  };
}

// ============================================
// Reviews Seed Data
// ============================================

const reviewerNames = ['John Smith', 'Sarah Johnson', 'Mike Chen', 'Emily Davis', 'Robert Wilson', 'Jennifer Brown'];
const reviewTexts = [
  'Excellent service! The team helped us increase our organic traffic by 200% in just 3 months. Highly recommend their SEO services.',
  'Great experience working with Acme Digital. Very professional and knowledgeable team.',
  'Impressed with the results! Our local search visibility improved dramatically.',
  'The team is responsive and always available to answer questions. Great communication throughout.',
  'Good results but took longer than expected. Still happy with the outcome.',
  'Average experience. The results were okay but nothing exceptional.',
];

const platforms: ReviewPlatform[] = ['google', 'yelp', 'facebook', 'trustpilot'];

export function createSeedReview(index: number): Review {
  const rating = index < 3 ? 5 : index < 5 ? 4 : 3;
  const sentiments: ReviewSentiment[] = ['positive', 'positive', 'positive', 'positive', 'neutral', 'neutral'];
  const statuses: ReviewStatus[] = ['new', 'read', 'responded', 'responded', 'new', 'ignored'];

  return {
    id: `review-${index + 1}`,
    platform: platforms[index % platforms.length],
    platformIcon: `/icons/${platforms[index % platforms.length]}.svg`,
    reviewerName: reviewerNames[index % reviewerNames.length],
    reviewerAvatarUrl: null,
    reviewerProfileUrl: `https://${platforms[index % platforms.length]}.com/user/${index + 1}`,
    rating,
    reviewText: reviewTexts[index % reviewTexts.length],
    reviewDate: daysAgo(index * 5),
    photos: [],
    sentiment: sentiments[index % sentiments.length],
    sentimentScore: rating >= 4 ? 0.8 + Math.random() * 0.2 : 0.4 + Math.random() * 0.2,
    keywords: ['seo', 'service', 'results', 'team'],
    status: statuses[index % statuses.length],
    hasResponse: statuses[index % statuses.length] === 'responded',
    responseText: statuses[index % statuses.length] === 'responded'
      ? 'Thank you for your wonderful feedback! We appreciate your trust in our services.'
      : null,
    responseDate: statuses[index % statuses.length] === 'responded' ? daysAgo(index * 5 - 1) : null,
    responseAuthor: statuses[index % statuses.length] === 'responded' ? 'John (Owner)' : null,
    hasDraftedResponse: false,
    draftedResponse: null,
    draftedResponseTone: null,
    isFeatured: index === 0,
    isFlagged: false,
    flagReason: null,
    needsAttention: statuses[index % statuses.length] === 'new' && rating <= 3,
    attentionReason: rating <= 3 ? 'Low rating requires response' : null,
    createdAt: daysAgo(index * 5),
    updatedAt: daysAgo(index * 5 - 1),
  };
}

export function createSeedReviews(count: number = 10): Review[] {
  return Array.from({ length: count }, (_, i) => createSeedReview(i));
}

export function createSeedReviewListResponse(): ReviewListResponse {
  const reviews = createSeedReviews(10);
  return {
    items: reviews,
    pagination: {
      page: 0,
      size: 20,
      total: reviews.length,
      totalPages: 1,
    },
    summary: {
      averageRating: 4.3,
      totalReviews: reviews.length,
      pendingResponses: reviews.filter(r => r.status === 'new').length,
      bySentiment: { positive: 6, neutral: 3, negative: 1 },
    },
  };
}

export function createSeedReviewsSummary(): ReviewsSummary {
  return {
    averageRating: 4.3,
    totalReviews: 47,
    byPlatform: {
      google: { count: 28, avgRating: 4.5 },
      yelp: { count: 12, avgRating: 4.0 },
      facebook: { count: 5, avgRating: 4.6 },
      trustpilot: { count: 2, avgRating: 4.0 },
    },
    recentReviews: createSeedReviews(3).map(r => ({
      id: r.id,
      platform: r.platform,
      rating: r.rating,
      excerpt: r.reviewText?.substring(0, 100) || '',
      date: r.reviewDate,
      reviewerName: r.reviewerName,
      status: r.status,
    })),
    pendingResponses: 3,
  };
}

export function createSeedReviewAnalytics(): ReviewAnalytics {
  return {
    overview: {
      averageRating: 4.3,
      totalReviews: 47,
      reviewsThisMonth: 5,
      ratingTrend: 'up',
      responseRate: 78,
      avgResponseTime: '2.5 hours',
    },
    ratingDistribution: {
      5: 25,
      4: 15,
      3: 5,
      2: 1,
      1: 1,
    },
    byPlatform: [
      { platform: 'google', count: 28, averageRating: 4.5, trend: 'up' },
      { platform: 'yelp', count: 12, averageRating: 4.0, trend: 'stable' },
      { platform: 'facebook', count: 5, averageRating: 4.6, trend: 'up' },
      { platform: 'trustpilot', count: 2, averageRating: 4.0, trend: 'stable' },
    ],
    sentimentTrend: [
      { month: 'Oct 2024', positive: 5, neutral: 1, negative: 0 },
      { month: 'Nov 2024', positive: 4, neutral: 2, negative: 1 },
      { month: 'Dec 2024', positive: 4, neutral: 1, negative: 0 },
    ],
    topKeywords: [
      { keyword: 'professional', count: 15, sentiment: 'positive' },
      { keyword: 'results', count: 12, sentiment: 'positive' },
      { keyword: 'responsive', count: 10, sentiment: 'positive' },
      { keyword: 'slow', count: 3, sentiment: 'negative' },
    ],
    competitorComparison: {
      yourRating: 4.3,
      localAverage: 4.1,
      industryAverage: 4.0,
    },
  };
}

export function createSeedGeneratedResponse(): GeneratedReviewResponse {
  return {
    suggestedResponse: 'Thank you so much for your kind words! We\'re thrilled to hear about your positive experience with our SEO services. Your success is our priority, and we look forward to continuing to help your business grow.',
    alternatives: [
      'We appreciate your wonderful feedback! It means a lot to our team to know that our hard work has made a difference for your business.',
      'Thank you for taking the time to share your experience! We\'re committed to delivering results and are glad you\'ve seen the value of our services.',
    ],
    tone: 'professional',
    keyPointsAddressed: ['gratitude', 'success acknowledgment', 'future commitment'],
    confidenceScore: 0.92,
  };
}

// ============================================
// Citations Seed Data
// ============================================

const directoryData = [
  { name: 'Google My Business', domain: 'google.com', da: 100, category: 'general' },
  { name: 'Yelp', domain: 'yelp.com', da: 94, category: 'general' },
  { name: 'Facebook', domain: 'facebook.com', da: 96, category: 'general' },
  { name: 'Yellow Pages', domain: 'yellowpages.com', da: 91, category: 'general' },
  { name: 'BBB', domain: 'bbb.org', da: 93, category: 'general' },
  { name: 'Clutch', domain: 'clutch.co', da: 72, category: 'industry_specific' },
  { name: 'UpCity', domain: 'upcity.com', da: 65, category: 'industry_specific' },
  { name: 'Expertise', domain: 'expertise.com', da: 68, category: 'local' },
];

export function createSeedCitationDirectory(index: number): CitationDirectory {
  const dir = directoryData[index % directoryData.length];
  return {
    id: `dir-${index + 1}`,
    name: dir.name,
    domain: dir.domain,
    description: `Leading ${dir.category === 'industry_specific' ? 'industry' : 'business'} directory`,
    category: dir.category as 'general' | 'industry_specific' | 'local',
    industry: dir.category === 'industry_specific' ? 'Marketing' : null,
    country: 'USA',
    domainAuthority: dir.da,
    isFree: index < 5,
    submissionUrl: `https://${dir.domain}/add-business`,
    submissionType: index < 3 ? 'api' : 'manual',
    avgIndexingDays: Math.floor(Math.random() * 14) + 3,
    requiresVerification: index < 4,
    supportsImages: true,
    supportsHours: true,
    supportsDescription: true,
    logoUrl: `https://logo.clearbit.com/${dir.domain}`,
    priority: index + 1,
  };
}

export function createSeedCitationDirectories(count: number = 8): CitationDirectory[] {
  return Array.from({ length: Math.min(count, directoryData.length) }, (_, i) =>
    createSeedCitationDirectory(i)
  );
}

export function createSeedCitation(index: number): Citation {
  const dir = directoryData[index % directoryData.length];
  const statuses: CitationStatus[] = ['live', 'live', 'live', 'pending', 'needs_update', 'submitted'];

  return {
    id: `citation-${index + 1}`,
    directoryId: `dir-${index + 1}`,
    directoryName: dir.name,
    directoryDomain: dir.domain,
    directoryLogoUrl: `https://logo.clearbit.com/${dir.domain}`,
    listingUrl: `https://${dir.domain}/biz/acme-digital-marketing`,
    businessName,
    addressLine1: businessAddress.street,
    addressLine2: null,
    city: businessAddress.city,
    state: businessAddress.state,
    zip: businessAddress.zip,
    country: businessAddress.country,
    phone: '+1 (415) 555-0123',
    website: 'https://acmedigital.com',
    description: 'Full-service digital marketing agency',
    categories: ['Marketing Agency', 'SEO Services'],
    napMatchScore: statuses[index % statuses.length] === 'needs_update' ? 75 : 100,
    napIssues: statuses[index % statuses.length] === 'needs_update' ? [
      { field: 'phone', expected: '+1 (415) 555-0123', found: '(415) 555-0123', severity: 'medium' },
    ] : [],
    status: statuses[index % statuses.length],
    submissionType: index < 3 ? 'automated' : 'manual',
    submittedAt: daysAgo(30 + index * 5),
    verifiedAt: statuses[index % statuses.length] === 'live' ? daysAgo(20 + index * 5) : null,
    lastCheckedAt: hoursAgo(24),
    errorMessage: null,
    createdAt: daysAgo(60),
    updatedAt: hoursAgo(24),
  };
}

export function createSeedCitations(count: number = 8): Citation[] {
  return Array.from({ length: count }, (_, i) => createSeedCitation(i));
}

export function createSeedCitationListResponse(): CitationListResponse {
  const citations = createSeedCitations(8);
  return {
    items: citations,
    pagination: {
      page: 0,
      size: 20,
      total: citations.length,
      totalPages: 1,
    },
    summary: {
      napScore: 92,
      totalCitations: citations.length,
      liveCitations: citations.filter(c => c.status === 'live').length,
      consistentCitations: citations.filter(c => c.napMatchScore === 100).length,
      inconsistentCitations: citations.filter(c => c.napMatchScore !== null && c.napMatchScore < 100).length,
      byStatus: {
        live: 5,
        pending: 1,
        submitted: 1,
        needs_update: 1,
      },
    },
  };
}

export function createSeedCitationsSummary(): CitationsSummary {
  return {
    napScore: 92,
    totalCitations: 45,
    consistentCitations: 41,
    issuesCitations: 4,
    recentSubmissions: 3,
  };
}

export function createSeedNapAuditResult(): NapAuditResult {
  return {
    id: 'audit-1',
    organizationId: 'org-1',
    gbpProfileId: 'gbp-1',
    auditDate: daysAgo(0),
    overallScore: 92,
    totalCitationsChecked: 45,
    consistentCitations: 41,
    inconsistentCitations: 4,
    missingCitations: 8,
    canonicalName: businessName,
    canonicalAddress: `${businessAddress.street}, ${businessAddress.city}, ${businessAddress.state} ${businessAddress.zip}`,
    canonicalPhone: '+1 (415) 555-0123',
    canonicalWebsite: 'https://acmedigital.com',
    issues: [
      {
        citation: 'Yellow Pages',
        score: 75,
        issues: [
          { field: 'phone', expected: '+1 (415) 555-0123', found: '(415) 555-0123', severity: 'medium' },
        ],
      },
      {
        citation: 'Yelp',
        score: 85,
        issues: [
          { field: 'website', expected: 'https://acmedigital.com', found: 'http://acmedigital.com', severity: 'low' },
        ],
      },
    ],
    recommendations: [
      { type: 'fix', message: 'Update phone format on Yellow Pages to include country code', priority: 'high' },
      { type: 'fix', message: 'Update website URL on Yelp to use HTTPS', priority: 'medium' },
      { type: 'add', message: 'Submit to 8 missing directories to improve coverage', priority: 'medium' },
    ],
    previousScore: 88,
    scoreChange: 4,
    createdAt: daysAgo(0),
  };
}

// ============================================
// Location Pages Seed Data
// ============================================

const locationData = [
  { name: 'San Francisco', type: 'city', city: 'San Francisco', state: 'CA' },
  { name: 'Oakland', type: 'city', city: 'Oakland', state: 'CA' },
  { name: 'San Jose', type: 'city', city: 'San Jose', state: 'CA' },
  { name: 'Mission District', type: 'neighborhood', city: 'San Francisco', state: 'CA' },
  { name: 'Bay Area', type: 'service_area', city: '', state: 'CA' },
];

export function createSeedLocationPage(index: number): LocationPage {
  const loc = locationData[index % locationData.length];
  const statuses: LocationPageStatus[] = ['published', 'published', 'draft', 'published', 'draft'];

  return {
    id: `location-${index + 1}`,
    websiteId: 'website-1',
    gbpProfileId: 'gbp-1',
    pageType: loc.type as PageType,
    title: `SEO Services in ${loc.name}`,
    slug: `seo-services-${loc.name.toLowerCase().replace(/\s+/g, '-')}`,
    locationName: loc.name,
    city: loc.city || null,
    state: loc.state,
    zip: null,
    country: 'USA',
    latitude: 37.7749 + (index * 0.1),
    longitude: -122.4194 + (index * 0.1),
    contentSections: [
      { type: 'hero', title: `Top SEO Services in ${loc.name}` },
      { type: 'services', title: 'Our Services' },
      { type: 'testimonials', title: 'What Our Clients Say' },
    ],
    localSchema: {
      '@type': 'LocalBusiness',
      'name': businessName,
      'address': {
        '@type': 'PostalAddress',
        'addressLocality': loc.city,
        'addressRegion': loc.state,
      },
    },
    metaTitle: `Best SEO Agency in ${loc.name} | ${businessName}`,
    metaDescription: `Looking for SEO services in ${loc.name}? ${businessName} offers expert SEO, content marketing, and digital advertising services.`,
    targetKeywords: [`seo ${loc.name.toLowerCase()}`, `seo agency ${loc.city.toLowerCase()}`],
    heroImageUrl: `https://example.com/locations/${loc.name.toLowerCase().replace(/\s+/g, '-')}.jpg`,
    galleryImages: [],
    testimonials: [
      { author: 'Local Business Owner', text: 'Great local SEO results!', rating: 5, source: 'google' },
    ],
    faqs: [
      { question: `What SEO services do you offer in ${loc.name}?`, answer: 'We offer comprehensive SEO services including local SEO, technical SEO, content optimization, and link building.' },
    ],
    nearbyLocations: [],
    status: statuses[index % statuses.length],
    publishedAt: statuses[index % statuses.length] === 'published' ? daysAgo(30 + index * 10) : null,
    publishedUrl: statuses[index % statuses.length] === 'published' ? `https://acmedigital.com/${loc.name.toLowerCase().replace(/\s+/g, '-')}-seo` : null,
    trafficLast30Days: statuses[index % statuses.length] === 'published' ? Math.floor(Math.random() * 500) + 100 : 0,
    rankings: [
      { keyword: `seo ${loc.name.toLowerCase()}`, position: Math.floor(Math.random() * 10) + 1, change: Math.floor(Math.random() * 5) - 2 },
    ],
    createdAt: daysAgo(60),
    updatedAt: daysAgo(5),
  };
}

export function createSeedLocationPages(count: number = 5): LocationPage[] {
  return Array.from({ length: Math.min(count, locationData.length) }, (_, i) =>
    createSeedLocationPage(i)
  );
}

export function createSeedLocalContentSummary(): LocalContentSummary {
  return {
    locationPages: 5,
    publishedPages: 3,
    avgLocalTraffic: 250,
  };
}

export function createSeedPageStats(): PageStats {
  return {
    totalPages: 5,
    publishedPages: 3,
    draftPages: 2,
    totalTraffic: 1250,
    pagesByType: {
      city: 3,
      neighborhood: 1,
      service_area: 1,
    },
  };
}

// ============================================
// Dashboard Seed Data
// ============================================

export function createSeedDashboardOverview(): DashboardOverview {
  return {
    gbpOptimizationScore: 82,
    averageRating: 4.3,
    totalReviews: 47,
    reviewsThisMonth: 5,
    citationScore: 92,
    localRankings: {
      top3: 8,
      top10: 24,
    },
  };
}

export function createSeedLocalSeoDashboard(): LocalSeoDashboard {
  return {
    overview: createSeedDashboardOverview(),
    gbpProfile: createSeedGbpProfileSummary(),
    reviewsSummary: createSeedReviewsSummary(),
    citationsSummary: createSeedCitationsSummary(),
    localContent: createSeedLocalContentSummary(),
  };
}

// ============================================
// Export all seed data creators
// ============================================

export const localSeoSeedData = {
  createGbpProfile: createSeedGbpProfile,
  createGbpProfileSummary: createSeedGbpProfileSummary,
  createGbpPost: createSeedGbpPost,
  createGbpPosts: createSeedGbpPosts,
  createPostStats: createSeedPostStats,
  createReview: createSeedReview,
  createReviews: createSeedReviews,
  createReviewListResponse: createSeedReviewListResponse,
  createReviewsSummary: createSeedReviewsSummary,
  createReviewAnalytics: createSeedReviewAnalytics,
  createGeneratedResponse: createSeedGeneratedResponse,
  createCitationDirectory: createSeedCitationDirectory,
  createCitationDirectories: createSeedCitationDirectories,
  createCitation: createSeedCitation,
  createCitations: createSeedCitations,
  createCitationListResponse: createSeedCitationListResponse,
  createCitationsSummary: createSeedCitationsSummary,
  createNapAuditResult: createSeedNapAuditResult,
  createLocationPage: createSeedLocationPage,
  createLocationPages: createSeedLocationPages,
  createLocalContentSummary: createSeedLocalContentSummary,
  createPageStats: createSeedPageStats,
  createDashboardOverview: createSeedDashboardOverview,
  createDashboard: createSeedLocalSeoDashboard,
};

export default localSeoSeedData;
