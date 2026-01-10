/**
 * Content Module Types - MOD-05 Content Intelligence Engine
 */

// ============================================
// Enums
// ============================================

export type SearchIntent = 'INFORMATIONAL' | 'COMMERCIAL' | 'TRANSACTIONAL' | 'NAVIGATIONAL';

export type KeywordPriority = 'QUICK_WIN' | 'AUTHORITY_BUILDER' | 'LONG_TERM' | 'MONITOR';

export type ContentStatus = 'IDEA' | 'BRIEF' | 'DRAFT' | 'REVIEW' | 'SCHEDULED' | 'PUBLISHED' | 'ARCHIVED';

export type ContentType = 'BLOG_POST' | 'LANDING_PAGE' | 'GUIDE' | 'LISTICLE' | 'COMPARISON' | 'HOW_TO' | 'NEWS' | 'CASE_STUDY' | 'FAQ';

export type RefreshTriggerType = 'RANKING_DROP' | 'TRAFFIC_DECLINE' | 'OUTDATED' | 'COMPETITOR_UPDATE' | 'CONTENT_DECAY' | 'MANUAL';

export type RefreshTaskStatus = 'PENDING' | 'IN_PROGRESS' | 'COMPLETED' | 'SKIPPED';

export type CalendarEntryStatus = 'SCHEDULED' | 'DRAFT_DUE' | 'REVIEW_DUE' | 'PUBLISHED' | 'MISSED';

export type GenerationTaskStatus = 'PENDING' | 'IN_PROGRESS' | 'COMPLETED' | 'FAILED' | 'CANCELLED';

export type BriefStatus = 'DRAFT' | 'APPROVED' | 'IN_PROGRESS' | 'COMPLETED';

// ============================================
// Keyword Models
// ============================================

export interface Keyword {
  id: string;
  organizationId: string;
  keyword: string;
  searchVolume: number;
  keywordDifficulty: number;
  cpc: number;
  searchIntent: SearchIntent;
  trend: 'UP' | 'DOWN' | 'STABLE';
  serpFeatures: string[];
  serpPosition?: number;
  priority: KeywordPriority;
  clusterId?: string;
  clusterName?: string;
  isPrimary: boolean;
  isTracked: boolean;
  lastSerpCheck?: string;
  positionHistory: { date: string; position: number }[];
  targetPageId?: string;
  targetArticleId?: string;
  targetArticleTitle?: string;
  source: 'SEED' | 'EXPANSION' | 'COMPETITOR' | 'MANUAL';
  discoveredAt: string;
  createdAt: string;
  updatedAt: string;
}

export interface KeywordCluster {
  id: string;
  organizationId: string;
  name: string;
  slug: string;
  description?: string;
  pillarKeywordId?: string;
  pillarKeyword?: Keyword;
  pillarArticleId?: string;
  pillarArticle?: {
    id: string;
    title: string;
    status: ContentStatus;
    url?: string;
  };
  totalSearchVolume: number;
  averageDifficulty: number;
  keywordCount: number;
  contentCoverage: number;
  articlesPublished: number;
  articlesInProgress: number;
  keywords?: Keyword[];
  status: 'ACTIVE' | 'COMPLETED' | 'ARCHIVED';
  createdAt: string;
  updatedAt: string;
}

export interface KeywordResearchResult {
  taskId: string;
  status: 'PENDING' | 'IN_PROGRESS' | 'COMPLETED' | 'FAILED';
  keywords: Keyword[];
  clusters: {
    name: string;
    keywords: string[];
    totalVolume: number;
    avgDifficulty: number;
  }[];
  quickWins: {
    keyword: string;
    reason: string;
  }[];
  contentGaps: {
    topic: string;
    keywords: string[];
    reason: string;
  }[];
  totalKeywordsFound: number;
  processingTimeMs: number;
  estimatedTimeSeconds?: number;
  message?: string;
}

// ============================================
// Content Brief Models
// ============================================

export interface ContentBrief {
  id: string;
  organizationId: string;
  title: string;
  targetKeywordId?: string;
  targetKeyword?: Keyword;
  secondaryKeywords: Keyword[];
  contentType: ContentType;
  targetWordCount: number;
  targetAudience?: string;
  outline: {
    sections: {
      heading: string;
      type: string;
      points: string[];
      targetWords: number;
    }[];
  };
  keyPoints: string[];
  questionsToAnswer: string[];
  titleSuggestions: string[];
  metaDescriptionSuggestion?: string;
  internalLinksSuggested: {
    text: string;
    targetPage: string;
  }[];
  externalSources: {
    title: string;
    url: string;
    authority: 'HIGH' | 'MEDIUM' | 'LOW';
  }[];
  competitorContent: {
    url: string;
    title: string;
    wordCount: number;
    strengths: string[];
    gaps: string[];
  }[];
  contentGaps: string[];
  aiRecommendations: {
    uniqueAngle?: string;
    differentiators: string[];
  };
  status: BriefStatus;
  createdAt: string;
  updatedAt: string;
}

// ============================================
// Article Models
// ============================================

/**
 * Represents a section of an AI-generated article with heading, content, and image prompt.
 */
export interface ArticleSection {
  id: string;
  headingLevel: 'H2' | 'H3';
  heading: string;
  content: string;
  imagePrompt?: string;
  imageUrl?: string;
  imageId?: string;
  wordCount: number;
  order: number;
}

export interface Article {
  id: string;
  organizationId: string;
  websiteId?: string;
  pageId?: string;
  title: string;
  slug: string;
  excerpt?: string;
  content: string;
  contentJson?: Record<string, unknown>;
  contentType: ContentType;
  wordCount: number;
  readingTimeMinutes: number;
  metaTitle?: string;
  metaDescription?: string;
  targetKeywordId?: string;
  targetKeyword?: Keyword;
  secondaryKeywords: Keyword[];
  focusKeyphrase?: string;
  featuredImageId?: string;
  featuredImage?: {
    id: string;
    url: string;
    alt?: string;
  };
  images: { id: string; url: string; alt?: string }[];
  authorId?: string;
  author?: {
    id: string;
    name: string;
    bio?: string;
    avatarUrl?: string;
  };
  category?: string;
  tags: string[];
  clusterId?: string;
  cluster?: {
    id: string;
    name: string;
  };
  briefId?: string;
  aiGenerated: boolean;
  aiModel?: string;
  // AI-generated sections with image prompts
  sections?: ArticleSection[];
  imagePrompts?: Record<string, string>;
  seoScore: number;
  readabilityScore: number;
  contentScore: number;
  seoAnalysis: SEOAnalysis;
  status: ContentStatus;
  scheduledAt?: string;
  publishedAt?: string;
  lastModifiedAt?: string;
  version: number;
  publishedVersion?: number;
  totalViews: number;
  uniqueViews: number;
  avgTimeOnPage?: number;
  bounceRate?: number;
  url?: string;
  createdAt: string;
  updatedAt: string;
}

export interface ArticleVersion {
  id: string;
  articleId: string;
  version: number;
  title: string;
  content: string;
  contentJson?: Record<string, unknown>;
  changeSummary?: string;
  changedBy?: string;
  createdAt: string;
}

export interface SEOAnalysis {
  overallScore: number;
  checks: Record<string, SEOCheck>;
  recommendations: SEORecommendation[];
}

export interface SEOCheck {
  status: 'OK' | 'WARNING' | 'ERROR';
  message: string;
  value?: unknown;
  recommended?: unknown;
}

export interface SEORecommendation {
  type: string;
  priority: 'HIGH' | 'MEDIUM' | 'LOW';
  message: string;
  suggestions?: { text: string; targetUrl: string }[];
}

// ============================================
// Content Calendar Models
// ============================================

export interface ContentCalendarEntry {
  id: string;
  organizationId: string;
  articleId?: string;
  article?: {
    id: string;
    title: string;
    status: ContentStatus;
    contentType: ContentType;
  };
  briefId?: string;
  brief?: {
    id: string;
    title: string;
    contentType: ContentType;
  };
  scheduledDate: string;
  scheduledTime?: string;
  timezone: string;
  status: CalendarEntryStatus;
  autoPublish: boolean;
  autoGenerate: boolean;
  notes?: string;
  createdAt: string;
  updatedAt: string;
}

export interface ContentCalendarView {
  month: string;
  entries: ContentCalendarEntry[];
  stats: {
    scheduledThisMonth: number;
    publishedThisMonth: number;
    draftsDue: number;
    overdue: number;
  };
  recommendations: {
    type: 'FREQUENCY' | 'TIMING' | 'TOPIC';
    message: string;
    currentFrequency?: number;
    recommendedFrequency?: number;
    suggestedDays?: string[];
  }[];
}

// ============================================
// Content Refresh Models
// ============================================

export interface RefreshTask {
  id: string;
  organizationId: string;
  articleId: string;
  article: {
    id: string;
    title: string;
    publishedAt?: string;
    url?: string;
  };
  triggerType: RefreshTriggerType;
  triggerDetails: {
    reason?: string;
    detectedIssues?: string[];
    previousPosition?: number;
    currentPosition?: number;
    dropPercent?: number;
  };
  priority: number;
  impactScore?: number;
  recommendations: {
    type: string;
    description: string;
    effort: 'LOW' | 'MEDIUM' | 'HIGH';
    impact?: 'LOW' | 'MEDIUM' | 'HIGH';
  }[];
  beforeMetrics?: {
    position?: number;
    monthlyTraffic?: number;
    seoScore?: number;
  };
  afterMetrics?: {
    position?: number;
    monthlyTraffic?: number;
    seoScore?: number;
  };
  status: RefreshTaskStatus;
  assignedTo?: string;
  completedAt?: string;
  createdAt: string;
  updatedAt: string;
}

// ============================================
// Generation Models
// ============================================

export interface GenerationTask {
  taskId: string;
  status: GenerationTaskStatus;
  progress: number;
  currentStep?: string;
  steps?: {
    name: string;
    status: 'PENDING' | 'IN_PROGRESS' | 'COMPLETED' | 'FAILED';
    progress?: number;
  }[];
  estimatedTimeRemaining?: number;
  estimatedTimeSeconds?: number;
  article?: Article;
  suggestions?: string[];
  processingTimeMs?: number;
  errorMessage?: string;
  message?: string;
}

// ============================================
// Statistics Models
// ============================================

export interface ContentStats {
  totalArticles: number;
  publishedArticles: number;
  draftArticles: number;
  scheduledArticles: number;
  avgSeoScore: number;
  totalViews: number;
  totalKeywords: number;
  trackedKeywords: number;
  clustersCount: number;
}

export interface KeywordStats {
  total: number;
  tracked: number;
  quickWins: number;
  authorityBuilders: number;
  longTerm: number;
  byIntent: Record<SearchIntent, number>;
}
