/**
 * Competitor Intelligence Seed Data - MOD-07
 *
 * SAMPLE DATA FOR VISUALIZATION PURPOSES
 * This data is for UI testing and demonstration only.
 * Will be removed once backend integration is complete.
 *
 * All data marked with [SAMPLE] indicator in UI
 */

import type {
  Competitor,
  CompetitorMetrics,
  CompetitorContent,
  CompetitorKeyword,
  CompetitorBacklink,
  ContentGap,
  StrategyRecommendation,
  OvertakePlan,
  CompetitorAlert,
  AlertHistory,
  MarketPosition,
  CompetitorComparison,
  CompetitorDashboard,
  CompetitorLimits,
  CompetitorStatus,
  CompanySizeEstimate,
  AlertType,
  AlertSeverity,
  ContentGapStatus,
  RecommendationType,
  RecommendationStatus,
  ImpactLevel,
  OvertakePlanStatus,
  CompetitorContentType,
} from '@/types/competitor';

// ============================================
// Helper to generate dates
// ============================================

const now = new Date();
const daysAgo = (days: number) => new Date(now.getTime() - days * 24 * 60 * 60 * 1000).toISOString();
const hoursAgo = (hours: number) => new Date(now.getTime() - hours * 60 * 60 * 1000).toISOString();
const daysFromNow = (days: number) => new Date(now.getTime() + days * 24 * 60 * 60 * 1000).toISOString();

// ============================================
// Competitor Seed Data
// ============================================

const competitorData = [
  {
    name: 'ContentKing',
    domain: 'contentking.io',
    industry: 'SEO Software',
    size: 'MEDIUM' as CompanySizeEstimate,
    traffic: 125000,
    da: 68,
    keywords: 8500,
    backlinks: 45000,
  },
  {
    name: 'MarketMuse',
    domain: 'marketmuse.com',
    industry: 'Content Intelligence',
    size: 'MEDIUM' as CompanySizeEstimate,
    traffic: 95000,
    da: 72,
    keywords: 12000,
    backlinks: 62000,
  },
  {
    name: 'Clearscope',
    domain: 'clearscope.io',
    industry: 'Content Optimization',
    size: 'SMALL' as CompanySizeEstimate,
    traffic: 78000,
    da: 65,
    keywords: 5200,
    backlinks: 28000,
  },
  {
    name: 'SurferSEO',
    domain: 'surferseo.com',
    industry: 'SEO Software',
    size: 'MEDIUM' as CompanySizeEstimate,
    traffic: 185000,
    da: 75,
    keywords: 15000,
    backlinks: 85000,
  },
  {
    name: 'Frase',
    domain: 'frase.io',
    industry: 'AI Content',
    size: 'SMALL' as CompanySizeEstimate,
    traffic: 65000,
    da: 58,
    keywords: 4800,
    backlinks: 22000,
  },
];

export function createSeedCompetitor(index: number): Competitor {
  const data = competitorData[index % competitorData.length];
  const isPrimary = index === 0;

  return {
    id: `competitor-${index + 1}`,
    name: data.name,
    domain: data.domain,
    logoUrl: `https://logo.clearbit.com/${data.domain}`,
    description: `${data.name} is a leading ${data.industry.toLowerCase()} platform.`,
    industry: data.industry,
    estimatedSize: data.size,
    isPrimary,
    status: 'ACTIVE' as CompetitorStatus,
    lastAnalyzedAt: hoursAgo(Math.floor(Math.random() * 24)),
    nextAnalysisAt: daysFromNow(1),
    createdAt: daysAgo(60),
    updatedAt: hoursAgo(2),
    metricsSummary: {
      estimatedMonthlyTraffic: data.traffic,
      trafficChangePercent: Math.floor(Math.random() * 20) - 5,
      trafficTrend: Math.random() > 0.5 ? 'UP' : 'DOWN',
      domainAuthority: data.da,
      domainAuthorityChange: Math.floor(Math.random() * 4) - 1,
      totalKeywords: data.keywords,
      top10Keywords: Math.floor(data.keywords * 0.15),
      top3Keywords: Math.floor(data.keywords * 0.05),
      keywordsGained: Math.floor(Math.random() * 200) + 50,
      keywordsLost: Math.floor(Math.random() * 100) + 20,
      totalBacklinks: data.backlinks,
      referringDomains: Math.floor(data.backlinks * 0.08),
      contentCount: Math.floor(Math.random() * 300) + 100,
      contentPublishedThisWeek: Math.floor(Math.random() * 5) + 1,
      publishingFrequency: Math.floor(Math.random() * 4) + 2,
      snapshotDate: daysAgo(0).split('T')[0],
    },
  };
}

export function createSeedCompetitors(count: number = 5): Competitor[] {
  return Array.from({ length: Math.min(count, competitorData.length) }, (_, i) => createSeedCompetitor(i));
}

// ============================================
// Competitor Metrics History Seed Data
// ============================================

export function createSeedCompetitorMetrics(competitorId: string): CompetitorMetrics[] {
  const baseTraffic = 100000 + Math.floor(Math.random() * 50000);
  const baseDA = 60 + Math.floor(Math.random() * 15);

  return Array.from({ length: 30 }, (_, i) => ({
    id: `metrics-${competitorId}-${i}`,
    competitorId,
    snapshotDate: daysAgo(29 - i).split('T')[0],
    estimatedMonthlyTraffic: baseTraffic + (i * 1000) + Math.floor(Math.random() * 5000),
    trafficChangePercent: Math.floor(Math.random() * 10) - 3,
    trafficTrend: i % 3 === 0 ? 'DOWN' : 'UP',
    domainAuthority: baseDA + Math.floor(i / 10),
    domainAuthorityChange: Math.floor(Math.random() * 2),
    totalKeywords: 5000 + (i * 50) + Math.floor(Math.random() * 200),
    top10Keywords: 500 + (i * 10),
    top3Keywords: 150 + (i * 3),
    keywordsGained: Math.floor(Math.random() * 100) + 20,
    keywordsLost: Math.floor(Math.random() * 50) + 10,
    totalBacklinks: 30000 + (i * 500),
    referringDomains: 2500 + (i * 50),
    contentCount: 150 + Math.floor(i / 5),
    contentPublishedThisWeek: Math.floor(Math.random() * 5) + 1,
    publishingFrequency: Math.floor(Math.random() * 3) + 2,
  }));
}

// ============================================
// Competitor Content Seed Data
// ============================================

const contentTitles = [
  'Complete Guide to SEO in 2025',
  'How to Build a Content Strategy',
  '10 Best Marketing Tools',
  'Understanding Core Web Vitals',
  'Link Building Strategies That Work',
  'Keyword Research: The Ultimate Guide',
  'Content Optimization Tips',
  'Technical SEO Checklist',
];

export function createSeedCompetitorContent(competitorId: string, competitorName: string): CompetitorContent[] {
  const contentTypes: CompetitorContentType[] = ['BLOG', 'LANDING_PAGE', 'RESOURCE', 'DOCUMENTATION'];

  return contentTitles.map((title, i) => ({
    id: `content-${competitorId}-${i}`,
    competitorId,
    competitorName,
    url: `https://${competitorName.toLowerCase().replace(/\s+/g, '')}.com/blog/${title.toLowerCase().replace(/\s+/g, '-')}`,
    title,
    metaDescription: `Learn about ${title.toLowerCase()} with our comprehensive guide.`,
    contentType: contentTypes[i % contentTypes.length],
    wordCount: 1500 + Math.floor(Math.random() * 3000),
    estimatedTraffic: Math.floor(Math.random() * 5000) + 500,
    keywordsRanking: Math.floor(Math.random() * 50) + 10,
    backlinksCount: Math.floor(Math.random() * 100) + 10,
    publishedAt: daysAgo(Math.floor(Math.random() * 180)),
    discoveredAt: daysAgo(Math.floor(Math.random() * 30)),
    lastCrawledAt: hoursAgo(Math.floor(Math.random() * 48)),
  }));
}

// ============================================
// Competitor Keywords Seed Data
// ============================================

const keywords = [
  { keyword: 'seo software', volume: 12000, difficulty: 78 },
  { keyword: 'content optimization', volume: 8500, difficulty: 65 },
  { keyword: 'keyword research tool', volume: 15000, difficulty: 82 },
  { keyword: 'backlink checker', volume: 9200, difficulty: 71 },
  { keyword: 'site audit tool', volume: 6800, difficulty: 58 },
  { keyword: 'rank tracker', volume: 11000, difficulty: 75 },
  { keyword: 'content marketing platform', volume: 5500, difficulty: 62 },
  { keyword: 'seo analytics', volume: 7200, difficulty: 68 },
  { keyword: 'competitor analysis tool', volume: 4800, difficulty: 55 },
  { keyword: 'organic traffic growth', volume: 3200, difficulty: 48 },
];

export function createSeedCompetitorKeywords(competitorId: string, competitorName: string): CompetitorKeyword[] {
  return keywords.map((kw, i) => ({
    id: `keyword-${competitorId}-${i}`,
    competitorId,
    competitorName,
    keyword: kw.keyword,
    searchVolume: kw.volume,
    keywordDifficulty: kw.difficulty,
    currentPosition: Math.floor(Math.random() * 20) + 1,
    previousPosition: Math.floor(Math.random() * 25) + 1,
    positionChange: Math.floor(Math.random() * 10) - 5,
    positionTrend: Math.random() > 0.5 ? 'UP' : 'DOWN',
    rankingUrl: `https://${competitorName.toLowerCase().replace(/\s+/g, '')}.com/${kw.keyword.replace(/\s+/g, '-')}`,
    firstRankedAt: daysAgo(Math.floor(Math.random() * 180)),
    lastUpdatedAt: hoursAgo(Math.floor(Math.random() * 24)),
  }));
}

// ============================================
// Competitor Backlinks Seed Data
// ============================================

const backLinkDomains = [
  { domain: 'techcrunch.com', dr: 92 },
  { domain: 'producthunt.com', dr: 88 },
  { domain: 'g2.com', dr: 85 },
  { domain: 'capterra.com', dr: 82 },
  { domain: 'forbes.com', dr: 95 },
  { domain: 'entrepreneur.com', dr: 90 },
  { domain: 'hubspot.com', dr: 91 },
  { domain: 'moz.com', dr: 89 },
];

export function createSeedCompetitorBacklinks(competitorId: string, competitorName: string): CompetitorBacklink[] {
  return backLinkDomains.map((source, i) => ({
    id: `backlink-${competitorId}-${i}`,
    competitorId,
    competitorName,
    sourceUrl: `https://${source.domain}/reviews/${competitorName.toLowerCase().replace(/\s+/g, '-')}`,
    sourceDomain: source.domain,
    targetUrl: `https://${competitorName.toLowerCase().replace(/\s+/g, '')}.com`,
    anchorText: competitorName,
    domainRating: source.dr,
    pageAuthority: source.dr - Math.floor(Math.random() * 10),
    isDofollow: Math.random() > 0.2,
    opportunityScore: Math.floor(Math.random() * 40) + 60,
    firstSeenAt: daysAgo(Math.floor(Math.random() * 365)),
    lastCheckedAt: hoursAgo(Math.floor(Math.random() * 48)),
  }));
}

// ============================================
// Content Gaps Seed Data
// ============================================

const gapKeywords = [
  { keyword: 'ai content generation', volume: 8500, difficulty: 62, opportunity: 85 },
  { keyword: 'seo automation tools', volume: 6200, difficulty: 55, opportunity: 78 },
  { keyword: 'content brief generator', volume: 4800, difficulty: 48, opportunity: 72 },
  { keyword: 'serp analysis tool', volume: 5500, difficulty: 58, opportunity: 68 },
  { keyword: 'content gap finder', volume: 3200, difficulty: 42, opportunity: 65 },
  { keyword: 'topical authority building', volume: 2800, difficulty: 38, opportunity: 82 },
  { keyword: 'programmatic seo', volume: 4100, difficulty: 52, opportunity: 75 },
  { keyword: 'entity seo optimization', volume: 2400, difficulty: 45, opportunity: 70 },
];

export function createSeedContentGaps(): ContentGap[] {
  const statuses: ContentGapStatus[] = ['IDENTIFIED', 'TARGETED', 'IN_PROGRESS', 'COMPLETED', 'DISMISSED'];

  return gapKeywords.map((kw, i) => ({
    id: `gap-${i + 1}`,
    keyword: kw.keyword,
    searchVolume: kw.volume,
    keywordDifficulty: kw.difficulty,
    searchIntent: i % 3 === 0 ? 'informational' : i % 3 === 1 ? 'commercial' : 'transactional',
    opportunityScore: kw.opportunity,
    opportunityReason: `${Math.floor(Math.random() * 3) + 2} competitors ranking, low difficulty`,
    estimatedTrafficPotential: Math.floor(kw.volume * 0.15),
    topCompetitorId: `competitor-${(i % 3) + 1}`,
    topCompetitorName: competitorData[i % 3].name,
    topCompetitorPosition: Math.floor(Math.random() * 5) + 1,
    competitorRankings: [
      { competitorId: 'competitor-1', competitorName: competitorData[0].name, position: Math.floor(Math.random() * 10) + 1 },
      { competitorId: 'competitor-2', competitorName: competitorData[1].name, position: Math.floor(Math.random() * 15) + 1 },
    ],
    competitorCount: Math.floor(Math.random() * 3) + 2,
    status: statuses[i % statuses.length],
    identifiedAt: daysAgo(Math.floor(Math.random() * 30) + 5),
    updatedAt: daysAgo(Math.floor(Math.random() * 5)),
  }));
}

// ============================================
// Recommendations Seed Data
// ============================================

const recommendationTemplates = [
  { type: 'CONTENT', title: 'Create pillar content for "AI content generation"', impact: 'HIGH', effort: 'HIGH' },
  { type: 'SEO', title: 'Optimize existing pages for featured snippets', impact: 'MEDIUM', effort: 'LOW' },
  { type: 'BACKLINK', title: 'Pursue link opportunities from industry publications', impact: 'HIGH', effort: 'MEDIUM' },
  { type: 'TECHNICAL', title: 'Improve Core Web Vitals on top landing pages', impact: 'MEDIUM', effort: 'MEDIUM' },
  { type: 'STRATEGY', title: 'Launch a comparison page targeting competitor brand keywords', impact: 'HIGH', effort: 'LOW' },
  { type: 'CONTENT', title: 'Create video content for top-performing blog posts', impact: 'MEDIUM', effort: 'HIGH' },
];

export function createSeedRecommendations(): StrategyRecommendation[] {
  const statuses: RecommendationStatus[] = ['PENDING', 'ACCEPTED', 'IN_PROGRESS', 'COMPLETED', 'DISMISSED'];

  return recommendationTemplates.map((rec, i) => ({
    id: `rec-${i + 1}`,
    competitorId: i % 2 === 0 ? `competitor-${(i % 3) + 1}` : undefined,
    competitorName: i % 2 === 0 ? competitorData[i % 3].name : undefined,
    recommendationType: rec.type as RecommendationType,
    title: rec.title,
    description: `Based on competitor analysis, ${rec.title.toLowerCase()} could significantly improve your competitive position.`,
    reasoning: 'Multiple competitors are seeing success with this approach. Our analysis shows a clear opportunity.',
    expectedImpact: rec.impact as ImpactLevel,
    effortLevel: rec.effort as ImpactLevel,
    priority: i + 1,
    estimatedTrafficGain: Math.floor(Math.random() * 5000) + 1000,
    estimatedTimeWeeks: Math.floor(Math.random() * 8) + 2,
    actionItems: [
      'Research target keywords',
      'Create content outline',
      'Produce and publish content',
      'Promote through channels',
    ],
    relatedKeywords: gapKeywords.slice(0, 3).map(k => k.keyword),
    status: statuses[i % statuses.length],
    acceptedAt: statuses[i % statuses.length] !== 'PENDING' ? daysAgo(Math.floor(Math.random() * 10)) : undefined,
    completedAt: statuses[i % statuses.length] === 'COMPLETED' ? daysAgo(2) : undefined,
    generatedAt: daysAgo(15),
  }));
}

// ============================================
// Overtake Plans Seed Data
// ============================================

export function createSeedOvertakePlans(): OvertakePlan[] {
  return [
    {
      id: 'plan-1',
      competitorId: 'competitor-1',
      competitorName: competitorData[0].name,
      title: `Overtake ${competitorData[0].name} in 12 weeks`,
      description: 'A comprehensive plan to surpass this competitor in organic visibility',
      currentComparison: {
        ourTraffic: 85000,
        theirTraffic: 125000,
        gap: 40000,
      },
      targetMetrics: {
        traffic: 150000,
        keywords: 10000,
        domainAuthority: 70,
      },
      estimatedTimelineWeeks: 12,
      milestones: [
        { week: 1, goal: 'Complete content audit and gap analysis', completed: true },
        { week: 3, goal: 'Publish 5 pillar content pieces', completed: true },
        { week: 6, goal: 'Reach 50% traffic gap closure', completed: false },
        { week: 9, goal: 'Achieve top 10 rankings for 5 key terms', completed: false },
        { week: 12, goal: 'Surpass competitor traffic', completed: false },
      ],
      actionPlan: [
        { phase: 1, title: 'Foundation', duration: '2 weeks', actions: ['Audit existing content', 'Identify quick wins', 'Fix technical issues'] },
        { phase: 2, title: 'Content Expansion', duration: '4 weeks', actions: ['Create pillar content', 'Update existing posts', 'Add internal links'] },
        { phase: 3, title: 'Authority Building', duration: '4 weeks', actions: ['Guest posting campaign', 'Digital PR outreach', 'Build resource pages'] },
        { phase: 4, title: 'Optimization', duration: '2 weeks', actions: ['A/B test titles', 'Optimize for CTR', 'Monitor and adjust'] },
      ],
      status: 'ACTIVE' as OvertakePlanStatus,
      progressPercentage: 35,
      currentMilestone: 2,
      activatedAt: daysAgo(21),
      activatedByName: 'John Doe',
      generatedAt: daysAgo(25),
    },
    {
      id: 'plan-2',
      competitorId: 'competitor-3',
      competitorName: competitorData[2].name,
      title: `Overtake ${competitorData[2].name} in 8 weeks`,
      description: 'Quick win opportunity against a smaller competitor',
      estimatedTimelineWeeks: 8,
      milestones: [
        { week: 2, goal: 'Identify top keyword gaps', completed: false },
        { week: 4, goal: 'Publish competitive content', completed: false },
        { week: 6, goal: 'Build authority links', completed: false },
        { week: 8, goal: 'Achieve overtake', completed: false },
      ],
      actionPlan: [
        { phase: 1, title: 'Analysis', duration: '1 week', actions: ['Keyword gap analysis', 'Content audit'] },
        { phase: 2, title: 'Execution', duration: '5 weeks', actions: ['Content creation', 'Link building'] },
        { phase: 3, title: 'Monitoring', duration: '2 weeks', actions: ['Track progress', 'Optimize'] },
      ],
      status: 'DRAFT' as OvertakePlanStatus,
      progressPercentage: 0,
      currentMilestone: 0,
      generatedAt: daysAgo(5),
    },
  ];
}

// ============================================
// Alerts Seed Data
// ============================================

export function createSeedAlertConfigs(): CompetitorAlert[] {
  const alertTypes: AlertType[] = ['CONTENT_PUBLISHED', 'RANKING_CHANGE', 'TRAFFIC_CHANGE', 'BACKLINK_ACQUIRED'];

  return alertTypes.map((type, i) => ({
    id: `alert-${i + 1}`,
    competitorId: i < 2 ? `competitor-${i + 1}` : undefined,
    competitorName: i < 2 ? competitorData[i].name : undefined,
    alertType: type,
    thresholdValue: type === 'RANKING_CHANGE' ? 5 : type === 'TRAFFIC_CHANGE' ? 10 : undefined,
    thresholdOperator: type === 'RANKING_CHANGE' || type === 'TRAFFIC_CHANGE' ? 'PCT_CHANGE' : undefined,
    isEnabled: true,
    notifyEmail: true,
    notifyInApp: true,
    notifySlack: i === 0,
    createdAt: daysAgo(30),
    updatedAt: daysAgo(5),
  }));
}

export function createSeedAlertHistory(): AlertHistory[] {
  const severities: AlertSeverity[] = ['LOW', 'MEDIUM', 'HIGH', 'CRITICAL'];
  const alertTypes: AlertType[] = ['CONTENT_PUBLISHED', 'RANKING_CHANGE', 'TRAFFIC_CHANGE', 'BACKLINK_ACQUIRED'];

  return Array.from({ length: 10 }, (_, i) => ({
    id: `alert-history-${i + 1}`,
    alertType: alertTypes[i % alertTypes.length],
    competitorId: `competitor-${(i % 3) + 1}`,
    competitorName: competitorData[i % 3].name,
    title: i % 4 === 0
      ? `${competitorData[i % 3].name} published new content`
      : i % 4 === 1
        ? `${competitorData[i % 3].name} ranking change detected`
        : i % 4 === 2
          ? `${competitorData[i % 3].name} traffic increased by 15%`
          : `${competitorData[i % 3].name} acquired new backlink`,
    description: 'Competitor activity detected that may impact your rankings.',
    severity: severities[i % severities.length],
    data: { url: 'https://example.com/new-content', change: '+15%' },
    isRead: i > 3,
    triggeredAt: hoursAgo(i * 8),
    readAt: i > 3 ? hoursAgo(i * 4) : undefined,
  }));
}

// ============================================
// Market Position Seed Data
// ============================================

export function createSeedMarketPosition(): MarketPosition {
  return {
    id: 'market-pos-1',
    summaryDate: daysAgo(0).split('T')[0],
    shareOfVoicePercent: 18.5,
    shareOfVoiceKeywords: 1250,
    shareOfVoiceRank: 3,
    ourPostsPerWeek: 4,
    avgCompetitorPostsPerWeek: 3.2,
    contentVelocityRank: 2,
    ourAuthority: 62,
    industryAvgAuthority: 58,
    authorityRank: 4,
    ourTraffic: 85000,
    totalMarketTraffic: 550000,
    trafficRank: 4,
    competitorCount: 5,
    overallRank: 3,
    competitorRankings: competitorData.map((c, i) => ({
      competitorId: `competitor-${i + 1}`,
      name: c.name,
      shareOfVoice: 25 - (i * 4),
      rank: i + 1,
    })),
  };
}

// ============================================
// Competitor Comparison Seed Data
// ============================================

export function createSeedCompetitorComparison(competitorId: string): CompetitorComparison {
  const competitor = competitorData.find((_, i) => `competitor-${i + 1}` === competitorId) || competitorData[0];

  return {
    id: `comparison-${competitorId}`,
    competitorId,
    competitorName: competitor.name,
    snapshotDate: daysAgo(0).split('T')[0],
    ourTraffic: 85000,
    theirTraffic: competitor.traffic,
    trafficDiff: 85000 - competitor.traffic,
    trafficDiffPercent: ((85000 - competitor.traffic) / competitor.traffic) * 100,
    ourKeywords: 6500,
    theirKeywords: competitor.keywords,
    keywordsDiff: 6500 - competitor.keywords,
    ourTop10Keywords: 650,
    theirTop10Keywords: Math.floor(competitor.keywords * 0.15),
    ourDomainAuthority: 62,
    theirDomainAuthority: competitor.da,
    authorityDiff: 62 - competitor.da,
    ourContentCount: 180,
    theirContentCount: Math.floor(Math.random() * 300) + 100,
    contentDiff: 180 - (Math.floor(Math.random() * 300) + 100),
    ourBacklinks: 35000,
    theirBacklinks: competitor.backlinks,
    backlinksDiff: 35000 - competitor.backlinks,
    overallPosition: 85000 > competitor.traffic ? 'AHEAD' : 85000 < competitor.traffic ? 'BEHIND' : 'TIED',
  };
}

// ============================================
// Dashboard Seed Data
// ============================================

export function createSeedCompetitorDashboard(): CompetitorDashboard {
  const competitors = createSeedCompetitors();

  return {
    totalCompetitors: competitors.length,
    activeCompetitors: competitors.filter(c => c.status === 'ACTIVE').length,
    primaryCompetitor: competitors.find(c => c.isPrimary),
    openContentGaps: 5,
    targetedContentGaps: 2,
    topContentGaps: createSeedContentGaps().slice(0, 3),
    pendingRecommendations: 4,
    inProgressRecommendations: 2,
    unreadAlerts: 4,
    competitorLimit: {
      current: competitors.length,
      limit: 10,
      canAdd: true,
    },
  };
}

export function createSeedCompetitorLimits(): CompetitorLimits {
  return {
    currentCount: 5,
    limit: 10,
    canAdd: true,
    tier: 'Growth',
    isUnlimited: false,
  };
}

// ============================================
// Export all seed data creators
// ============================================

export const competitorSeedData = {
  createCompetitor: createSeedCompetitor,
  createCompetitors: createSeedCompetitors,
  createMetrics: createSeedCompetitorMetrics,
  createContent: createSeedCompetitorContent,
  createKeywords: createSeedCompetitorKeywords,
  createBacklinks: createSeedCompetitorBacklinks,
  createContentGaps: createSeedContentGaps,
  createRecommendations: createSeedRecommendations,
  createOvertakePlans: createSeedOvertakePlans,
  createAlertConfigs: createSeedAlertConfigs,
  createAlertHistory: createSeedAlertHistory,
  createMarketPosition: createSeedMarketPosition,
  createComparison: createSeedCompetitorComparison,
  createDashboard: createSeedCompetitorDashboard,
  createLimits: createSeedCompetitorLimits,
};

export default competitorSeedData;
