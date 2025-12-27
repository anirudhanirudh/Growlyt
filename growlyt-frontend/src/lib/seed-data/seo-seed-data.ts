/**
 * SEO Engine Seed Data - MOD-06
 *
 * SAMPLE DATA FOR VISUALIZATION PURPOSES
 * This data is for UI testing and demonstration only.
 * Will be removed once backend integration is complete.
 *
 * All data marked with [SAMPLE] indicator in UI
 */

import type {
  SeoHealth,
  SeoAudit,
  SeoIssue,
  SeoHealthHistory,
  CoreWebVitals,
  IndexStatus,
  GscConnection,
  GscPerformance,
  Ga4Connection,
  Ga4Traffic,
  CrawlResult,
  IssueSummary,
  CategoryScore,
  IndexSummary,
} from '@/types/seo';
import type { Website, PageListItem } from '@/types/models';

// ============================================
// Helper to generate dates
// ============================================

const now = new Date();
const daysAgo = (days: number) => new Date(now.getTime() - days * 24 * 60 * 60 * 1000).toISOString();
const hoursAgo = (hours: number) => new Date(now.getTime() - hours * 60 * 60 * 1000).toISOString();

// ============================================
// SEO Health Seed Data
// ============================================

export const seedIssueSummary: IssueSummary = {
  total: 47,
  critical: 3,
  high: 8,
  medium: 18,
  low: 18,
  fixed: 12,
  autoFixable: 15,
};

export const seedCategoryScores: CategoryScore[] = [
  { category: 'Technical SEO', score: 78, issueCount: 12 },
  { category: 'Content', score: 85, issueCount: 8 },
  { category: 'Performance', score: 72, issueCount: 10 },
  { category: 'Mobile', score: 88, issueCount: 5 },
  { category: 'Security', score: 95, issueCount: 2 },
  { category: 'Links', score: 80, issueCount: 6 },
  { category: 'Images', score: 70, issueCount: 9 },
];

export const seedIndexSummary: IndexSummary = {
  totalPages: 45,
  indexedPages: 38,
  notIndexedPages: 7,
  indexRate: 84.4,
};

export function createSeedSeoHealth(websiteId: string): SeoHealth {
  return {
    websiteId,
    overallScore: 78,
    technicalScore: 75,
    contentScore: 85,
    performanceScore: 72,
    mobileScore: 88,
    securityScore: 95,
    overallScoreChange: 3,
    technicalScoreChange: 2,
    contentScoreChange: 5,
    performanceScoreChange: -1,
    mobileScoreChange: 4,
    securityScoreChange: 0,
    issueSummary: seedIssueSummary,
    categoryBreakdown: seedCategoryScores,
    topIssues: createSeedSeoIssues(websiteId).slice(0, 5),
    coreWebVitals: {
      overallRating: 'NEEDS_IMPROVEMENT',
      lcpRating: 'GOOD',
      fidRating: 'GOOD',
      clsRating: 'NEEDS_IMPROVEMENT',
      inpRating: 'GOOD',
    },
    indexStatus: seedIndexSummary,
    lastAuditAt: hoursAgo(2),
    lastAuditStatus: 'COMPLETED',
  };
}

// ============================================
// SEO Health History Seed Data
// ============================================

export function createSeedHealthHistory(websiteId: string): SeoHealthHistory[] {
  return Array.from({ length: 30 }, (_, i) => ({
    id: `history-${websiteId}-${i}`,
    websiteId,
    recordedDate: daysAgo(29 - i),
    overallScore: 70 + Math.floor(Math.random() * 15) + Math.floor(i / 5),
    technicalScore: 68 + Math.floor(Math.random() * 12) + Math.floor(i / 6),
    contentScore: 75 + Math.floor(Math.random() * 15) + Math.floor(i / 4),
    performanceScore: 65 + Math.floor(Math.random() * 15) + Math.floor(i / 5),
    mobileScore: 80 + Math.floor(Math.random() * 10) + Math.floor(i / 6),
    securityScore: 90 + Math.floor(Math.random() * 8),
    criticalIssues: Math.max(0, 5 - Math.floor(i / 6)),
    highIssues: Math.max(0, 10 - Math.floor(i / 4)),
    mediumIssues: 15 + Math.floor(Math.random() * 5),
    lowIssues: 18 + Math.floor(Math.random() * 5),
    totalPages: 40 + Math.floor(i / 5),
    indexedPages: 32 + Math.floor(i / 3),
  }));
}

// ============================================
// SEO Audit Seed Data
// ============================================

export function createSeedSeoAudit(websiteId: string, index: number = 0): SeoAudit {
  const statuses: Array<'COMPLETED' | 'IN_PROGRESS' | 'PENDING' | 'FAILED'> = ['COMPLETED', 'IN_PROGRESS', 'COMPLETED', 'COMPLETED'];
  const status = statuses[index % statuses.length];
  const isCompleted = status === 'COMPLETED';

  return {
    id: `audit-${websiteId}-${index}`,
    websiteId,
    auditType: index % 2 === 0 ? 'FULL' : 'QUICK',
    triggerType: index % 3 === 0 ? 'SCHEDULED' : 'MANUAL',
    overallScore: isCompleted ? 78 - index * 2 : null,
    technicalScore: isCompleted ? 75 - index * 2 : null,
    contentScore: isCompleted ? 85 - index : null,
    performanceScore: isCompleted ? 72 - index * 2 : null,
    mobileScore: isCompleted ? 88 - index : null,
    securityScore: isCompleted ? 95 : null,
    pagesCrawled: isCompleted ? 45 : (status === 'IN_PROGRESS' ? 23 : 0),
    pagesWithIssues: isCompleted ? 28 : 0,
    totalIssues: isCompleted ? 47 - index * 5 : 0,
    criticalIssues: isCompleted ? Math.max(0, 3 - index) : 0,
    highIssues: isCompleted ? Math.max(0, 8 - index) : 0,
    mediumIssues: isCompleted ? 18 : 0,
    lowIssues: isCompleted ? 18 : 0,
    summary: isCompleted ? {
      strengths: [
        'Strong security implementation with HTTPS everywhere',
        'Good mobile responsiveness across pages',
        'Well-structured heading hierarchy',
      ],
      weaknesses: [
        'Several pages missing meta descriptions',
        'Some images lack alt text',
        'Page load times could be improved',
      ],
      recommendations: [
        'Add unique meta descriptions to all pages',
        'Optimize images and add lazy loading',
        'Implement browser caching for static assets',
      ],
    } : {},
    status,
    startedAt: daysAgo(index * 7),
    completedAt: isCompleted ? daysAgo(index * 7) : undefined,
    errorMessage: status === 'FAILED' ? 'Connection timeout' : undefined,
    processingTimeMs: isCompleted ? 45000 + index * 5000 : undefined,
    createdAt: daysAgo(index * 7),
  };
}

export function createSeedSeoAudits(websiteId: string): SeoAudit[] {
  return Array.from({ length: 5 }, (_, i) => createSeedSeoAudit(websiteId, i));
}

// ============================================
// SEO Issues Seed Data
// ============================================

const issueTemplates = [
  {
    issueType: 'MISSING_META_DESCRIPTION',
    category: 'Content',
    severity: 'HIGH' as const,
    title: 'Missing Meta Description',
    description: 'This page does not have a meta description tag, which is important for SEO and click-through rates in search results.',
    recommendation: 'Add a unique, descriptive meta description between 150-160 characters that summarizes the page content.',
    autoFixable: false,
    fixEffort: 'LOW',
    fixImpact: 'HIGH',
  },
  {
    issueType: 'MISSING_ALT_TEXT',
    category: 'Images',
    severity: 'MEDIUM' as const,
    title: 'Image Missing Alt Text',
    description: 'This image does not have alt text, which affects accessibility and image search optimization.',
    recommendation: 'Add descriptive alt text that explains the image content for screen readers and search engines.',
    autoFixable: true,
    fixEffort: 'LOW',
    fixImpact: 'MEDIUM',
  },
  {
    issueType: 'SLOW_PAGE_LOAD',
    category: 'Performance',
    severity: 'CRITICAL' as const,
    title: 'Page Load Time Exceeds 3 Seconds',
    description: 'This page takes more than 3 seconds to load, which negatively impacts user experience and search rankings.',
    recommendation: 'Optimize images, enable compression, leverage browser caching, and minimize JavaScript/CSS.',
    autoFixable: false,
    fixEffort: 'HIGH',
    fixImpact: 'HIGH',
  },
  {
    issueType: 'DUPLICATE_TITLE',
    category: 'Content',
    severity: 'HIGH' as const,
    title: 'Duplicate Page Title',
    description: 'This page has the same title as another page on the site, which can confuse search engines.',
    recommendation: 'Create a unique, descriptive title for each page that includes relevant keywords.',
    autoFixable: false,
    fixEffort: 'LOW',
    fixImpact: 'HIGH',
  },
  {
    issueType: 'BROKEN_LINK',
    category: 'Links',
    severity: 'CRITICAL' as const,
    title: 'Broken Internal Link (404)',
    description: 'This page contains a link that leads to a 404 error page, which hurts user experience and crawl efficiency.',
    recommendation: 'Fix or remove the broken link, or set up a redirect to a relevant page.',
    autoFixable: false,
    fixEffort: 'MEDIUM',
    fixImpact: 'HIGH',
  },
  {
    issueType: 'MISSING_H1',
    category: 'Technical SEO',
    severity: 'MEDIUM' as const,
    title: 'Missing H1 Tag',
    description: 'This page does not have an H1 heading, which is important for page structure and SEO.',
    recommendation: 'Add a single, descriptive H1 tag that includes the primary keyword for the page.',
    autoFixable: false,
    fixEffort: 'LOW',
    fixImpact: 'MEDIUM',
  },
  {
    issueType: 'LOW_WORD_COUNT',
    category: 'Content',
    severity: 'LOW' as const,
    title: 'Low Content Word Count',
    description: 'This page has fewer than 300 words, which may be considered thin content by search engines.',
    recommendation: 'Expand the content with valuable, relevant information for users.',
    autoFixable: false,
    fixEffort: 'MEDIUM',
    fixImpact: 'MEDIUM',
  },
  {
    issueType: 'MISSING_CANONICAL',
    category: 'Technical SEO',
    severity: 'MEDIUM' as const,
    title: 'Missing Canonical Tag',
    description: 'This page does not specify a canonical URL, which can lead to duplicate content issues.',
    recommendation: 'Add a canonical tag pointing to the preferred URL for this content.',
    autoFixable: true,
    fixEffort: 'LOW',
    fixImpact: 'MEDIUM',
  },
  {
    issueType: 'LARGE_IMAGE',
    category: 'Performance',
    severity: 'MEDIUM' as const,
    title: 'Oversized Image File',
    description: 'This image file size is larger than 200KB, which slows down page loading.',
    recommendation: 'Compress the image and convert to WebP format for better performance.',
    autoFixable: true,
    fixEffort: 'LOW',
    fixImpact: 'MEDIUM',
  },
  {
    issueType: 'HTTP_LINK',
    category: 'Security',
    severity: 'HIGH' as const,
    title: 'Insecure HTTP Link on HTTPS Page',
    description: 'This secure page contains links to non-secure HTTP resources, causing mixed content warnings.',
    recommendation: 'Update all links and resources to use HTTPS protocol.',
    autoFixable: true,
    fixEffort: 'LOW',
    fixImpact: 'HIGH',
  },
  {
    issueType: 'MOBILE_VIEWPORT',
    category: 'Mobile',
    severity: 'CRITICAL' as const,
    title: 'Missing Mobile Viewport Meta Tag',
    description: 'This page does not have a viewport meta tag, making it not mobile-friendly.',
    recommendation: 'Add the viewport meta tag: <meta name="viewport" content="width=device-width, initial-scale=1">',
    autoFixable: true,
    fixEffort: 'LOW',
    fixImpact: 'HIGH',
  },
  {
    issueType: 'REDIRECT_CHAIN',
    category: 'Technical SEO',
    severity: 'LOW' as const,
    title: 'Redirect Chain Detected',
    description: 'This URL goes through multiple redirects before reaching the final destination.',
    recommendation: 'Update links to point directly to the final destination URL.',
    autoFixable: false,
    fixEffort: 'MEDIUM',
    fixImpact: 'LOW',
  },
];

const pageUrls = [
  '/home',
  '/about',
  '/services',
  '/products',
  '/contact',
  '/blog',
  '/blog/seo-tips',
  '/blog/marketing-guide',
  '/pricing',
  '/faq',
];

export function createSeedSeoIssues(websiteId: string): SeoIssue[] {
  const issues: SeoIssue[] = [];
  const statuses: Array<'OPEN' | 'IN_PROGRESS' | 'FIXED' | 'IGNORED'> = ['OPEN', 'OPEN', 'OPEN', 'IN_PROGRESS', 'FIXED'];

  issueTemplates.forEach((template, templateIndex) => {
    const count = Math.floor(Math.random() * 3) + 1;
    for (let i = 0; i < count; i++) {
      const status = statuses[Math.floor(Math.random() * statuses.length)];
      const url = pageUrls[Math.floor(Math.random() * pageUrls.length)];
      const daysOld = Math.floor(Math.random() * 30);

      issues.push({
        id: `issue-${websiteId}-${templateIndex}-${i}`,
        websiteId,
        auditId: `audit-${websiteId}-0`,
        pageId: `page-${templateIndex}-${i}`,
        issueType: template.issueType,
        category: template.category,
        severity: template.severity,
        title: template.title,
        description: template.description,
        affectedUrl: `https://example.com${url}`,
        affectedElement: template.category === 'Images' ? `<img src="/images/image-${i}.jpg">` : undefined,
        recommendation: template.recommendation,
        autoFixable: template.autoFixable,
        fixEffort: template.fixEffort,
        fixImpact: template.fixImpact,
        status,
        fixedAt: status === 'FIXED' ? daysAgo(Math.floor(daysOld / 2)) : undefined,
        fixedByName: status === 'FIXED' ? 'John Doe' : undefined,
        fixNotes: status === 'FIXED' ? 'Issue resolved by updating the page content.' : undefined,
        firstDetectedAt: daysAgo(daysOld),
        lastDetectedAt: daysAgo(Math.min(daysOld, 2)),
        occurrences: Math.floor(Math.random() * 5) + 1,
        createdAt: daysAgo(daysOld),
        updatedAt: daysAgo(Math.floor(daysOld / 2)),
      });
    }
  });

  return issues;
}

// ============================================
// Core Web Vitals Seed Data
// ============================================

export function createSeedCoreWebVitals(websiteId: string, url: string = 'https://example.com'): CoreWebVitals {
  return {
    id: `cwv-${websiteId}-${Date.now()}`,
    websiteId,
    pageId: undefined,
    url,
    deviceType: 'DESKTOP',
    lcpValue: 2.1,
    lcpRating: 'GOOD',
    fidValue: 45,
    fidRating: 'GOOD',
    clsValue: 0.15,
    clsRating: 'NEEDS_IMPROVEMENT',
    inpValue: 180,
    inpRating: 'GOOD',
    ttfbValue: 450,
    ttfbRating: 'GOOD',
    overallRating: 'NEEDS_IMPROVEMENT',
    source: 'PAGESPEED_API',
    measuredAt: hoursAgo(1),
  };
}

export function createSeedVitalsHistory(websiteId: string): CoreWebVitals[] {
  type VitalsRating = 'GOOD' | 'NEEDS_IMPROVEMENT' | 'POOR';
  const getRating = (threshold: number): VitalsRating =>
    Math.random() > threshold ? 'GOOD' : 'NEEDS_IMPROVEMENT';

  return Array.from({ length: 14 }, (_, i) => ({
    id: `cwv-${websiteId}-${i}`,
    websiteId,
    pageId: undefined,
    url: 'https://example.com',
    deviceType: 'DESKTOP' as const,
    lcpValue: 1.8 + Math.random() * 1.5,
    lcpRating: getRating(0.3),
    fidValue: 30 + Math.random() * 70,
    fidRating: 'GOOD' as const,
    clsValue: 0.05 + Math.random() * 0.2,
    clsRating: getRating(0.5),
    inpValue: 150 + Math.random() * 100,
    inpRating: getRating(0.4),
    ttfbValue: 300 + Math.random() * 400,
    ttfbRating: getRating(0.6),
    overallRating: getRating(0.5),
    source: 'PAGESPEED_API',
    measuredAt: daysAgo(13 - i),
  }));
}

// ============================================
// Index Status Seed Data
// ============================================

export function createSeedIndexStatuses(websiteId: string): IndexStatus[] {
  const states: Array<'INDEXED' | 'DISCOVERED' | 'CRAWLED' | 'NOT_INDEXED' | 'PENDING'> =
    ['INDEXED', 'INDEXED', 'INDEXED', 'DISCOVERED', 'NOT_INDEXED', 'CRAWLED', 'PENDING'];

  return pageUrls.map((url, i) => {
    const state = states[i % states.length];
    const isIndexed = state === 'INDEXED';

    return {
      id: `index-${websiteId}-${i}`,
      websiteId,
      pageId: `page-${i}`,
      url: `https://example.com${url}`,
      isIndexed,
      indexState: state,
      coverageState: isIndexed ? 'Valid' : state === 'NOT_INDEXED' ? 'Excluded' : 'Unknown',
      lastCrawlTime: isIndexed ? daysAgo(Math.floor(Math.random() * 7)) : undefined,
      crawlAllowed: true,
      indexingAllowed: true,
      robotsTxtState: 'Allowed',
      canonicalUrl: `https://example.com${url}`,
      indexingIssues: state === 'NOT_INDEXED' ? ['Page blocked by robots.txt'] : [],
      lastIndexingRequestAt: state === 'PENDING' ? daysAgo(1) : undefined,
      indexingRequestStatus: state === 'PENDING' ? 'Submitted' : undefined,
      checkedAt: hoursAgo(Math.floor(Math.random() * 24)),
      createdAt: daysAgo(30),
    };
  });
}

// ============================================
// GSC Connection Seed Data
// ============================================

export function createSeedGscConnection(websiteId: string): GscConnection {
  return {
    id: `gsc-${websiteId}`,
    websiteId,
    propertyUrl: 'https://example.com/',
    propertyType: 'URL_PREFIX',
    googleAccountEmail: 'demo@example.com',
    isConnected: true,
    lastSyncAt: hoursAgo(1),
    syncError: undefined,
    autoSyncEnabled: true,
    syncFrequencyHours: 24,
    scopes: ['https://www.googleapis.com/auth/webmasters.readonly'],
    createdAt: daysAgo(30),
    updatedAt: hoursAgo(1),
  };
}

export function createSeedGscPerformance(): GscPerformance {
  return {
    totalClicks: 12450,
    totalImpressions: 245000,
    averageCtr: 5.08,
    averagePosition: 12.3,
    dailyTrend: Array.from({ length: 28 }, (_, i) => ({
      date: daysAgo(27 - i).split('T')[0],
      clicks: 350 + Math.floor(Math.random() * 200),
      impressions: 7000 + Math.floor(Math.random() * 3000),
      position: 10 + Math.random() * 5,
    })),
    topQueries: [
      { query: 'website builder', clicks: 1250, impressions: 15000, ctr: 8.3, position: 5.2 },
      { query: 'seo tools', clicks: 980, impressions: 12000, ctr: 8.2, position: 6.1 },
      { query: 'marketing platform', clicks: 750, impressions: 9500, ctr: 7.9, position: 7.5 },
      { query: 'business growth', clicks: 620, impressions: 8200, ctr: 7.6, position: 8.3 },
      { query: 'lead generation', clicks: 540, impressions: 7100, ctr: 7.6, position: 9.1 },
    ],
    topPages: [
      { page: '/', clicks: 3200, impressions: 45000, ctr: 7.1, position: 8.5 },
      { page: '/services', clicks: 2100, impressions: 32000, ctr: 6.6, position: 10.2 },
      { page: '/pricing', clicks: 1800, impressions: 28000, ctr: 6.4, position: 11.5 },
      { page: '/blog', clicks: 1500, impressions: 24000, ctr: 6.3, position: 12.8 },
      { page: '/about', clicks: 900, impressions: 15000, ctr: 6.0, position: 14.2 },
    ],
    byCountry: [
      { country: 'United States', clicks: 5500, impressions: 95000 },
      { country: 'United Kingdom', clicks: 2100, impressions: 42000 },
      { country: 'Canada', clicks: 1500, impressions: 28000 },
      { country: 'Australia', clicks: 1200, impressions: 22000 },
      { country: 'Germany', clicks: 800, impressions: 15000 },
    ],
    byDevice: [
      { device: 'DESKTOP', clicks: 7200, impressions: 140000 },
      { device: 'MOBILE', clicks: 4500, impressions: 90000 },
      { device: 'TABLET', clicks: 750, impressions: 15000 },
    ],
  };
}

// ============================================
// GA4 Connection Seed Data
// ============================================

export function createSeedGa4Connection(websiteId: string): Ga4Connection {
  return {
    id: `ga4-${websiteId}`,
    websiteId,
    propertyId: '123456789',
    propertyName: 'Example Website - GA4',
    measurementId: 'G-XXXXXXXXXX',
    streamId: '1234567890',
    googleAccountEmail: 'demo@example.com',
    isConnected: true,
    lastSyncAt: hoursAgo(1),
    syncError: undefined,
    autoSyncEnabled: true,
    createdAt: daysAgo(30),
    updatedAt: hoursAgo(1),
  };
}

export function createSeedGa4Traffic(): Ga4Traffic {
  return {
    totalSessions: 28500,
    totalUsers: 19200,
    totalNewUsers: 12400,
    totalPageviews: 85000,
    avgSessionDuration: 185,
    bounceRate: 42.5,
    pagesPerSession: 2.98,
    dailyTrend: Array.from({ length: 28 }, (_, i) => ({
      date: daysAgo(27 - i).split('T')[0],
      sessions: 900 + Math.floor(Math.random() * 300),
      users: 650 + Math.floor(Math.random() * 200),
      pageviews: 2500 + Math.floor(Math.random() * 800),
    })),
    bySource: [
      { source: 'google', medium: 'organic', sessions: 12500, users: 8500 },
      { source: '(direct)', medium: '(none)', sessions: 8200, users: 5800 },
      { source: 'facebook', medium: 'social', sessions: 3200, users: 2400 },
      { source: 'linkedin', medium: 'social', sessions: 2100, users: 1600 },
      { source: 'newsletter', medium: 'email', sessions: 1500, users: 1200 },
    ],
    topPages: [
      { pagePath: '/', pageviews: 22000, avgSessionDuration: 120, bounceRate: 35.2 },
      { pagePath: '/services', pageviews: 15000, avgSessionDuration: 180, bounceRate: 38.5 },
      { pagePath: '/pricing', pageviews: 12000, avgSessionDuration: 210, bounceRate: 32.1 },
      { pagePath: '/blog', pageviews: 9500, avgSessionDuration: 240, bounceRate: 45.8 },
      { pagePath: '/contact', pageviews: 7200, avgSessionDuration: 90, bounceRate: 28.3 },
    ],
    byCountry: [
      { country: 'United States', sessions: 12800, users: 8500 },
      { country: 'United Kingdom', sessions: 4200, users: 2900 },
      { country: 'Canada', sessions: 3100, users: 2200 },
      { country: 'Australia', sessions: 2400, users: 1700 },
      { country: 'Germany', sessions: 1800, users: 1300 },
    ],
    byDevice: [
      { device: 'desktop', sessions: 15200, users: 10500 },
      { device: 'mobile', sessions: 11500, users: 7800 },
      { device: 'tablet', sessions: 1800, users: 900 },
    ],
  };
}

// ============================================
// Crawl Results Seed Data
// ============================================

export function createSeedCrawlResults(auditId: string): CrawlResult[] {
  return pageUrls.map((url, i) => ({
    id: `crawl-${auditId}-${i}`,
    auditId,
    pageId: `page-${i}`,
    url: `https://example.com${url}`,
    statusCode: i === 4 ? 404 : 200,
    contentType: 'text/html',
    title: `Page Title - ${url.replace('/', '').replace(/-/g, ' ').replace(/\b\w/g, l => l.toUpperCase()) || 'Home'}`,
    metaDescription: i % 3 === 0 ? undefined : `Description for ${url} page with relevant content.`,
    canonicalUrl: `https://example.com${url}`,
    robotsDirectives: ['index', 'follow'],
    wordCount: 500 + Math.floor(Math.random() * 1500),
    headingStructure: {
      h1: 1,
      h2: 3 + Math.floor(Math.random() * 3),
      h3: 5 + Math.floor(Math.random() * 5),
    },
    internalLinks: 8 + Math.floor(Math.random() * 12),
    externalLinks: 2 + Math.floor(Math.random() * 5),
    imagesCount: 5 + Math.floor(Math.random() * 10),
    imagesWithoutAlt: Math.floor(Math.random() * 3),
    pageSizeBytes: 150000 + Math.floor(Math.random() * 100000),
    loadTimeMs: 800 + Math.floor(Math.random() * 2000),
    isMobileFriendly: true,
    hasStructuredData: i % 2 === 0,
    structuredDataTypes: i % 2 === 0 ? ['Organization', 'WebPage'] : [],
    inboundInternalLinks: 5 + Math.floor(Math.random() * 10),
    outboundInternalLinks: 8 + Math.floor(Math.random() * 12),
    outboundExternalLinks: 2 + Math.floor(Math.random() * 5),
    brokenLinks: i === 4 ? [{ url: '/broken-link', statusCode: 404 }] : [],
    hasHttps: true,
    hasMixedContent: false,
    issues: [],
    crawledAt: hoursAgo(2),
  }));
}

// ============================================
// Website Seed Data
// ============================================

export function createSeedWebsite(websiteId: string): Website {
  const seedPages: PageListItem[] = [
    {
      id: 'page-home',
      title: 'Home',
      slug: '',
      pageType: 'HOME',
      status: 'PUBLISHED',
      isInNavigation: true,
      navigationLabel: 'Home',
      sortOrder: 0,
      sectionCount: 5,
      version: 1,
      publishedVersion: 1,
      updatedAt: daysAgo(1),
    },
    {
      id: 'page-about',
      title: 'About Us',
      slug: 'about',
      pageType: 'ABOUT',
      status: 'PUBLISHED',
      isInNavigation: true,
      navigationLabel: 'About',
      sortOrder: 1,
      sectionCount: 4,
      version: 1,
      publishedVersion: 1,
      updatedAt: daysAgo(5),
    },
    {
      id: 'page-services',
      title: 'Services',
      slug: 'services',
      pageType: 'SERVICES',
      status: 'PUBLISHED',
      isInNavigation: true,
      navigationLabel: 'Services',
      sortOrder: 2,
      sectionCount: 6,
      version: 1,
      publishedVersion: 1,
      updatedAt: daysAgo(3),
    },
    {
      id: 'page-contact',
      title: 'Contact',
      slug: 'contact',
      pageType: 'CONTACT',
      status: 'PUBLISHED',
      isInNavigation: true,
      navigationLabel: 'Contact',
      sortOrder: 3,
      sectionCount: 3,
      version: 1,
      publishedVersion: 1,
      updatedAt: daysAgo(2),
    },
    {
      id: 'page-blog',
      title: 'Blog',
      slug: 'blog',
      pageType: 'BLOG',
      status: 'PUBLISHED',
      isInNavigation: true,
      navigationLabel: 'Blog',
      sortOrder: 4,
      sectionCount: 2,
      version: 1,
      publishedVersion: 1,
      updatedAt: daysAgo(1),
    },
  ];

  return {
    id: websiteId,
    organizationId: 'seed-org-id',
    name: 'Sample Website [SEED DATA]',
    type: 'COMPANY',
    status: 'PUBLISHED',
    subdomain: 'sample-website',
    customDomain: 'www.example.com',
    sslStatus: 'ACTIVE',
    publishedAt: daysAgo(7),
    lastPublishedAt: daysAgo(1),
    pageCount: seedPages.length,
    previewUrl: 'https://preview.growlyt.com/sample-website',
    liveUrl: 'https://www.example.com',
    generationStatus: 'COMPLETED',
    generationProgress: 100,
    createdAt: daysAgo(30),
    updatedAt: daysAgo(1),
    description: 'This is a sample website for SEO testing and visualization purposes.',
    theme: {
      id: 'theme-modern',
      name: 'Modern Business',
      slug: 'modern-business',
    },
    themeSettings: {},
    brandColors: {
      primary: '#3B82F6',
      secondary: '#10B981',
      accent: '#F59E0B',
    },
    typography: {},
    seo: {
      siteTitle: 'Sample Website - Your Business Solution',
      siteDescription: 'Professional business website showcasing our services and expertise.',
      faviconUrl: '/favicon.ico',
      robotsTxt: 'User-agent: *\nAllow: /',
    },
    analytics: {
      googleAnalyticsId: 'GA-SAMPLE-123',
    },
    pages: seedPages,
  };
}

// ============================================
// Export all seed data creators
// ============================================

export const seoSeedData = {
  createHealth: createSeedSeoHealth,
  createHealthHistory: createSeedHealthHistory,
  createAudit: createSeedSeoAudit,
  createAudits: createSeedSeoAudits,
  createIssues: createSeedSeoIssues,
  createCoreWebVitals: createSeedCoreWebVitals,
  createVitalsHistory: createSeedVitalsHistory,
  createIndexStatuses: createSeedIndexStatuses,
  createGscConnection: createSeedGscConnection,
  createGscPerformance: createSeedGscPerformance,
  createGa4Connection: createSeedGa4Connection,
  createGa4Traffic: createSeedGa4Traffic,
  createCrawlResults: createSeedCrawlResults,
  createWebsite: createSeedWebsite,
  issueSummary: seedIssueSummary,
  categoryScores: seedCategoryScores,
  indexSummary: seedIndexSummary,
};

export default seoSeedData;
