/**
 * Content Engine API client - MOD-05
 */
import api from './client';
import type { PagedResponse } from '@/types/api';
import type {
  Keyword,
  KeywordCluster,
  KeywordResearchResult,
  ContentBrief,
  Article,
  ArticleVersion,
  ContentCalendarEntry,
  ContentCalendarView,
  RefreshTask,
  GenerationTask,
  ContentStats,
  KeywordStats,
  SEOAnalysis,
  SearchIntent,
  KeywordPriority,
  ContentType,
  ContentStatus,
  BriefStatus,
} from '@/types/content';

// ============================================
// Request Types
// ============================================

export interface KeywordResearchRequest {
  seedKeywords: string[];
  competitorUrls?: string[];
  location?: string;
  language?: string;
  includeQuestions?: boolean;
  includeRelated?: boolean;
  maxKeywords?: number;
}

export interface UpdateKeywordRequest {
  priority?: KeywordPriority;
  isTracked?: boolean;
  clusterId?: string;
  targetArticleId?: string;
}

export interface CreateClusterRequest {
  name: string;
  description?: string;
  pillarKeywordId?: string;
  keywordIds?: string[];
}

export interface UpdateClusterRequest {
  name?: string;
  description?: string;
  pillarKeywordId?: string;
  pillarArticleId?: string;
  status?: 'ACTIVE' | 'COMPLETED' | 'ARCHIVED';
}

export interface GenerateBriefRequest {
  targetKeywordId: string;
  contentType: ContentType;
  targetWordCount?: number;
  targetAudience?: string;
  analyzeCompetitors?: boolean;
  competitorUrls?: string[];
}

export interface CreateBriefRequest {
  title: string;
  targetKeywordId?: string;
  secondaryKeywordIds?: string[];
  contentType: ContentType;
  targetWordCount?: number;
  targetAudience?: string;
  outline?: {
    sections: {
      heading: string;
      type: string;
      points: string[];
      targetWords: number;
    }[];
  };
  keyPoints?: string[];
  questionsToAnswer?: string[];
}

export interface UpdateBriefRequest {
  title?: string;
  contentType?: ContentType;
  targetWordCount?: number;
  targetAudience?: string;
  outline?: {
    sections: {
      heading: string;
      type: string;
      points: string[];
      targetWords: number;
    }[];
  };
  keyPoints?: string[];
  questionsToAnswer?: string[];
  status?: BriefStatus;
}

export interface CreateArticleRequest {
  title: string;
  slug: string;
  contentType: ContentType;
  briefId?: string;
  websiteId?: string;
  content?: string;
  excerpt?: string;
  targetKeywordId?: string;
  secondaryKeywordIds?: string[];
  metaTitle?: string;
  metaDescription?: string;
  category?: string;
  tags?: string[];
  featuredImageId?: string;
  authorId?: string;
  clusterId?: string;
}

export interface UpdateArticleRequest {
  title?: string;
  slug?: string;
  content?: string;
  contentJson?: Record<string, unknown>;
  excerpt?: string;
  metaTitle?: string;
  metaDescription?: string;
  targetKeywordId?: string;
  secondaryKeywordIds?: string[];
  focusKeyphrase?: string;
  category?: string;
  tags?: string[];
  featuredImageId?: string;
  authorId?: string;
  clusterId?: string;
  status?: ContentStatus;
}

export interface GenerateArticleRequest {
  briefId?: string;
  targetKeywordId?: string;
  contentType?: ContentType;
  options?: {
    tone?: string;
    targetWordCount?: number;
    includeImages?: boolean;
    imageStyle?: 'STOCK' | 'AI_GENERATED' | 'ILLUSTRATIONS';
    includeFaq?: boolean;
    faqCount?: number;
    includeStats?: boolean;
    citeSources?: boolean;
    internalLinkingEnabled?: boolean;
  };
}

export interface TopicGenerateArticleRequest {
  topic: string;
  contentType?: ContentType;
  tone?: 'professional' | 'casual' | 'technical' | 'conversational' | 'authoritative';
  targetWordCount?: number;
  includeImages?: boolean;
  imageStyle?: 'STOCK' | 'AI_GENERATED' | 'ILLUSTRATIONS';
  generateImagesImmediately?: boolean;
  includeFaq?: boolean;
  faqCount?: number;
  includeStats?: boolean;
  citeSources?: boolean;
}

export interface CreateCalendarEntryRequest {
  articleId?: string;
  briefId?: string;
  scheduledDate: string;
  scheduledTime?: string;
  timezone?: string;
  autoGenerate?: boolean;
  autoPublish?: boolean;
  notes?: string;
}

export interface UpdateCalendarEntryRequest {
  scheduledDate?: string;
  scheduledTime?: string;
  timezone?: string;
  autoGenerate?: boolean;
  autoPublish?: boolean;
  notes?: string;
}

export interface OptimizeCalendarRequest {
  month: string;
  targetPostsPerWeek?: number;
  preferredDays?: string[];
  preferredTime?: string;
  topicDistribution?: {
    informational?: number;
    commercial?: number;
    seasonal?: number;
  };
}

export interface ApplyRefreshRequest {
  autoRefresh?: boolean;
  refreshOptions?: {
    updateTitle?: boolean;
    expandContent?: boolean;
    updateStats?: boolean;
    improveReadability?: boolean;
    addInternalLinks?: boolean;
  };
}

// ============================================
// API Endpoints helper
// ============================================

const CONTENT_ENDPOINTS = {
  // Keywords
  KEYWORDS: (orgId: string) => `/organizations/${orgId}/keywords`,
  KEYWORD: (orgId: string, id: string) => `/organizations/${orgId}/keywords/${id}`,
  KEYWORDS_QUICK_WINS: (orgId: string) => `/organizations/${orgId}/keywords/quick-wins`,
  KEYWORDS_TRACKED: (orgId: string) => `/organizations/${orgId}/keywords/tracked`,
  KEYWORDS_UNCLUSTERED: (orgId: string) => `/organizations/${orgId}/keywords/unclustered`,
  KEYWORDS_RESEARCH: (orgId: string) => `/organizations/${orgId}/keywords/research`,
  KEYWORDS_RESEARCH_STATUS: (orgId: string, taskId: string) => `/organizations/${orgId}/keywords/research/${taskId}`,

  // Clusters
  CLUSTERS: (orgId: string) => `/organizations/${orgId}/clusters`,
  CLUSTER: (orgId: string, id: string) => `/organizations/${orgId}/clusters/${id}`,
  CLUSTER_KEYWORDS: (orgId: string, id: string) => `/organizations/${orgId}/clusters/${id}/keywords`,
  CLUSTERS_GENERATE: (orgId: string) => `/organizations/${orgId}/clusters/generate`,

  // Briefs
  BRIEFS: (orgId: string) => `/organizations/${orgId}/briefs`,
  BRIEF: (orgId: string, id: string) => `/organizations/${orgId}/briefs/${id}`,
  BRIEF_APPROVE: (orgId: string, id: string) => `/organizations/${orgId}/briefs/${id}/approve`,
  BRIEFS_GENERATE: (orgId: string) => `/organizations/${orgId}/briefs/generate`,

  // Articles
  ARTICLES: (orgId: string) => `/organizations/${orgId}/articles`,
  ARTICLE: (orgId: string, id: string) => `/organizations/${orgId}/articles/${id}`,
  ARTICLES_RECENT: (orgId: string) => `/organizations/${orgId}/articles/recent`,
  ARTICLES_STATS: (orgId: string) => `/organizations/${orgId}/articles/stats`,
  ARTICLES_TOP: (orgId: string) => `/organizations/${orgId}/articles/top-performing`,
  ARTICLES_NEEDING_REFRESH: (orgId: string) => `/organizations/${orgId}/articles/needing-refresh`,
  ARTICLE_GENERATE: (orgId: string) => `/organizations/${orgId}/articles/generate`,
  ARTICLE_GENERATE_FROM_TOPIC: (orgId: string) => `/organizations/${orgId}/articles/generate-from-topic`,
  ARTICLE_GENERATE_STATUS: (orgId: string, taskId: string) => `/organizations/${orgId}/articles/generate/${taskId}/status`,
  ARTICLE_CANCEL_GENERATION: (orgId: string, taskId: string) => `/organizations/${orgId}/articles/generate/${taskId}`,
  ARTICLE_PUBLISH: (orgId: string, id: string) => `/organizations/${orgId}/articles/${id}/publish`,
  ARTICLE_UNPUBLISH: (orgId: string, id: string) => `/organizations/${orgId}/articles/${id}/unpublish`,
  ARTICLE_SCHEDULE: (orgId: string, id: string) => `/organizations/${orgId}/articles/${id}/schedule`,
  ARTICLE_SEO: (orgId: string, id: string) => `/organizations/${orgId}/articles/${id}/analyze-seo`,
  ARTICLE_VERSIONS: (orgId: string, id: string) => `/organizations/${orgId}/articles/${id}/versions`,
  ARTICLE_RESTORE: (orgId: string, id: string, version: number) => `/organizations/${orgId}/articles/${id}/versions/${version}/restore`,

  // Calendar
  CALENDAR: (orgId: string) => `/organizations/${orgId}/calendar`,
  CALENDAR_ENTRIES: (orgId: string) => `/organizations/${orgId}/calendar/entries`,
  CALENDAR_ENTRY: (orgId: string, id: string) => `/organizations/${orgId}/calendar/entries/${id}`,
  CALENDAR_ENTRY_RESCHEDULE: (orgId: string, id: string) => `/organizations/${orgId}/calendar/entries/${id}/reschedule`,
  CALENDAR_STATS: (orgId: string) => `/organizations/${orgId}/calendar/stats`,
  CALENDAR_UPCOMING: (orgId: string) => `/organizations/${orgId}/calendar/upcoming`,
  CALENDAR_OVERDUE: (orgId: string) => `/organizations/${orgId}/calendar/overdue`,

  // Refresh
  REFRESH_QUEUE: (orgId: string) => `/organizations/${orgId}/refresh/queue`,
  REFRESH_TASK: (orgId: string, id: string) => `/organizations/${orgId}/refresh/tasks/${id}`,
  REFRESH_APPLY: (orgId: string, id: string) => `/organizations/${orgId}/refresh/tasks/${id}/apply`,
  REFRESH_DISMISS: (orgId: string, id: string) => `/organizations/${orgId}/refresh/tasks/${id}/dismiss`,
  REFRESH_CREATE: (orgId: string, articleId: string) => `/organizations/${orgId}/refresh/articles/${articleId}`,
  REFRESH_PRIORITY: (orgId: string) => `/organizations/${orgId}/refresh/priority`,
  REFRESH_STATS: (orgId: string) => `/organizations/${orgId}/refresh/stats`,
  REFRESH_SCAN: (orgId: string) => `/organizations/${orgId}/refresh/scan`,
};

// ============================================
// Keyword API Functions
// ============================================

export const keywordApi = {
  list: (
    organizationId: string,
    params?: {
      page?: number;
      size?: number;
      search?: string;
      intent?: SearchIntent;
      priority?: KeywordPriority;
      clusterId?: string;
    }
  ) => api.get<PagedResponse<Keyword>>(CONTENT_ENDPOINTS.KEYWORDS(organizationId), { params }),

  get: (organizationId: string, keywordId: string) =>
    api.get<Keyword>(CONTENT_ENDPOINTS.KEYWORD(organizationId, keywordId)),

  getQuickWins: (organizationId: string) =>
    api.get<Keyword[]>(CONTENT_ENDPOINTS.KEYWORDS_QUICK_WINS(organizationId)),

  getTracked: (organizationId: string) =>
    api.get<Keyword[]>(CONTENT_ENDPOINTS.KEYWORDS_TRACKED(organizationId)),

  getUnclustered: (organizationId: string) =>
    api.get<Keyword[]>(CONTENT_ENDPOINTS.KEYWORDS_UNCLUSTERED(organizationId)),

  update: (organizationId: string, keywordId: string, data: UpdateKeywordRequest) =>
    api.put<Keyword>(CONTENT_ENDPOINTS.KEYWORD(organizationId, keywordId), data),

  delete: (organizationId: string, keywordId: string) =>
    api.delete<void>(CONTENT_ENDPOINTS.KEYWORD(organizationId, keywordId)),

  startResearch: (organizationId: string, data: KeywordResearchRequest) =>
    api.post<KeywordResearchResult>(CONTENT_ENDPOINTS.KEYWORDS_RESEARCH(organizationId), data),

  getResearchStatus: (organizationId: string, taskId: string) =>
    api.get<KeywordResearchResult>(CONTENT_ENDPOINTS.KEYWORDS_RESEARCH_STATUS(organizationId, taskId)),
};

// ============================================
// Cluster API Functions
// ============================================

export const clusterApi = {
  list: (organizationId: string, params?: { page?: number; size?: number }) =>
    api.get<PagedResponse<KeywordCluster>>(CONTENT_ENDPOINTS.CLUSTERS(organizationId), { params }),

  get: (organizationId: string, clusterId: string) =>
    api.get<KeywordCluster>(CONTENT_ENDPOINTS.CLUSTER(organizationId, clusterId)),

  create: (organizationId: string, data: CreateClusterRequest) =>
    api.post<KeywordCluster>(CONTENT_ENDPOINTS.CLUSTERS(organizationId), data),

  update: (organizationId: string, clusterId: string, data: UpdateClusterRequest) =>
    api.put<KeywordCluster>(CONTENT_ENDPOINTS.CLUSTER(organizationId, clusterId), data),

  delete: (organizationId: string, clusterId: string) =>
    api.delete<void>(CONTENT_ENDPOINTS.CLUSTER(organizationId, clusterId)),

  getKeywords: (organizationId: string, clusterId: string) =>
    api.get<Keyword[]>(CONTENT_ENDPOINTS.CLUSTER_KEYWORDS(organizationId, clusterId)),

  addKeyword: (organizationId: string, clusterId: string, keywordId: string) =>
    api.post<void>(CONTENT_ENDPOINTS.CLUSTER_KEYWORDS(organizationId, clusterId), { keywordId }),

  generateClusters: (
    organizationId: string,
    data: { keywordIds: string[]; maxClusters?: number; minKeywordsPerCluster?: number }
  ) => api.post<KeywordCluster[]>(CONTENT_ENDPOINTS.CLUSTERS_GENERATE(organizationId), data),
};

// ============================================
// Brief API Functions
// ============================================

export const briefApi = {
  list: (
    organizationId: string,
    params?: { page?: number; size?: number; status?: BriefStatus }
  ) => api.get<PagedResponse<ContentBrief>>(CONTENT_ENDPOINTS.BRIEFS(organizationId), { params }),

  get: (organizationId: string, briefId: string) =>
    api.get<ContentBrief>(CONTENT_ENDPOINTS.BRIEF(organizationId, briefId)),

  create: (organizationId: string, data: CreateBriefRequest) =>
    api.post<ContentBrief>(CONTENT_ENDPOINTS.BRIEFS(organizationId), data),

  update: (organizationId: string, briefId: string, data: UpdateBriefRequest) =>
    api.put<ContentBrief>(CONTENT_ENDPOINTS.BRIEF(organizationId, briefId), data),

  delete: (organizationId: string, briefId: string) =>
    api.delete<void>(CONTENT_ENDPOINTS.BRIEF(organizationId, briefId)),

  generate: (organizationId: string, data: GenerateBriefRequest) =>
    api.post<ContentBrief>(CONTENT_ENDPOINTS.BRIEFS_GENERATE(organizationId), data),

  approve: (organizationId: string, briefId: string) =>
    api.post<ContentBrief>(CONTENT_ENDPOINTS.BRIEF_APPROVE(organizationId, briefId)),
};

// ============================================
// Article API Functions
// ============================================

export const articleApi = {
  list: (
    organizationId: string,
    params?: {
      page?: number;
      size?: number;
      status?: ContentStatus;
      contentType?: ContentType;
      clusterId?: string;
      search?: string;
    }
  ) => api.get<PagedResponse<Article>>(CONTENT_ENDPOINTS.ARTICLES(organizationId), { params }),

  get: (organizationId: string, articleId: string) =>
    api.get<Article>(CONTENT_ENDPOINTS.ARTICLE(organizationId, articleId)),

  getRecent: (organizationId: string, limit?: number) =>
    api.get<Article[]>(CONTENT_ENDPOINTS.ARTICLES_RECENT(organizationId), { params: { limit } }),

  getStats: (organizationId: string) =>
    api.get<ContentStats>(CONTENT_ENDPOINTS.ARTICLES_STATS(organizationId)),

  getTopPerforming: (organizationId: string, limit?: number) =>
    api.get<Article[]>(CONTENT_ENDPOINTS.ARTICLES_TOP(organizationId), { params: { limit } }),

  getNeedingRefresh: (organizationId: string, limit?: number) =>
    api.get<Article[]>(CONTENT_ENDPOINTS.ARTICLES_NEEDING_REFRESH(organizationId), { params: { limit } }),

  create: (organizationId: string, data: CreateArticleRequest) =>
    api.post<Article>(CONTENT_ENDPOINTS.ARTICLES(organizationId), data),

  update: (organizationId: string, articleId: string, data: UpdateArticleRequest) =>
    api.put<Article>(CONTENT_ENDPOINTS.ARTICLE(organizationId, articleId), data),

  delete: (organizationId: string, articleId: string) =>
    api.delete<void>(CONTENT_ENDPOINTS.ARTICLE(organizationId, articleId)),

  generate: (organizationId: string, data: GenerateArticleRequest) =>
    api.post<GenerationTask>(CONTENT_ENDPOINTS.ARTICLE_GENERATE(organizationId), data),

  generateFromTopic: (organizationId: string, data: TopicGenerateArticleRequest) =>
    api.post<GenerationTask>(CONTENT_ENDPOINTS.ARTICLE_GENERATE_FROM_TOPIC(organizationId), data),

  getGenerationStatus: (organizationId: string, taskId: string) =>
    api.get<GenerationTask>(CONTENT_ENDPOINTS.ARTICLE_GENERATE_STATUS(organizationId, taskId)),

  cancelGeneration: (organizationId: string, taskId: string) =>
    api.delete<void>(CONTENT_ENDPOINTS.ARTICLE_CANCEL_GENERATION(organizationId, taskId)),

  publish: (organizationId: string, articleId: string) =>
    api.post<Article>(CONTENT_ENDPOINTS.ARTICLE_PUBLISH(organizationId, articleId)),

  unpublish: (organizationId: string, articleId: string) =>
    api.post<Article>(CONTENT_ENDPOINTS.ARTICLE_UNPUBLISH(organizationId, articleId)),

  schedule: (organizationId: string, articleId: string, scheduledAt: string) =>
    api.post<Article>(CONTENT_ENDPOINTS.ARTICLE_SCHEDULE(organizationId, articleId), null, {
      params: { scheduledAt },
    }),

  analyzeSEO: (organizationId: string, articleId: string) =>
    api.post<SEOAnalysis>(CONTENT_ENDPOINTS.ARTICLE_SEO(organizationId, articleId)),

  getVersions: (organizationId: string, articleId: string) =>
    api.get<ArticleVersion[]>(CONTENT_ENDPOINTS.ARTICLE_VERSIONS(organizationId, articleId)),

  restoreVersion: (organizationId: string, articleId: string, versionNumber: number) =>
    api.post<Article>(CONTENT_ENDPOINTS.ARTICLE_RESTORE(organizationId, articleId, versionNumber)),
};

// ============================================
// Calendar API Functions
// ============================================

export const calendarApi = {
  getView: (organizationId: string, month?: string) =>
    api.get<ContentCalendarView>(CONTENT_ENDPOINTS.CALENDAR(organizationId), {
      params: { month },
    }),

  listEntries: (organizationId: string, params?: { startDate?: string; endDate?: string }) =>
    api.get<ContentCalendarEntry[]>(CONTENT_ENDPOINTS.CALENDAR(organizationId), { params }),

  createEntry: (organizationId: string, data: CreateCalendarEntryRequest) =>
    api.post<ContentCalendarEntry>(CONTENT_ENDPOINTS.CALENDAR_ENTRIES(organizationId), data),

  updateEntry: (organizationId: string, entryId: string, data: UpdateCalendarEntryRequest) =>
    api.put<ContentCalendarEntry>(CONTENT_ENDPOINTS.CALENDAR_ENTRY(organizationId, entryId), data),

  deleteEntry: (organizationId: string, entryId: string) =>
    api.delete<void>(CONTENT_ENDPOINTS.CALENDAR_ENTRY(organizationId, entryId)),

  reschedule: (organizationId: string, entryId: string, date: string, time?: string) =>
    api.patch<ContentCalendarEntry>(CONTENT_ENDPOINTS.CALENDAR_ENTRY_RESCHEDULE(organizationId, entryId), null, {
      params: { date, time },
    }),

  getStats: (organizationId: string) =>
    api.get<Record<string, unknown>>(CONTENT_ENDPOINTS.CALENDAR_STATS(organizationId)),

  getUpcoming: (organizationId: string, limit?: number) =>
    api.get<ContentCalendarEntry[]>(CONTENT_ENDPOINTS.CALENDAR_UPCOMING(organizationId), {
      params: { limit },
    }),

  getOverdue: (organizationId: string) =>
    api.get<ContentCalendarEntry[]>(CONTENT_ENDPOINTS.CALENDAR_OVERDUE(organizationId)),
};

// ============================================
// Refresh API Functions
// ============================================

export const refreshApi = {
  list: (
    organizationId: string,
    params?: { page?: number; size?: number; status?: string }
  ) => api.get<PagedResponse<RefreshTask>>(CONTENT_ENDPOINTS.REFRESH_QUEUE(organizationId), { params }),

  get: (organizationId: string, taskId: string) =>
    api.get<RefreshTask>(CONTENT_ENDPOINTS.REFRESH_TASK(organizationId, taskId)),

  apply: (organizationId: string, taskId: string, data?: ApplyRefreshRequest) =>
    api.post<RefreshTask>(CONTENT_ENDPOINTS.REFRESH_APPLY(organizationId, taskId), data),

  dismiss: (organizationId: string, taskId: string) =>
    api.post<void>(CONTENT_ENDPOINTS.REFRESH_DISMISS(organizationId, taskId)),

  create: (organizationId: string, articleId: string, triggerType?: string, details?: Record<string, unknown>) =>
    api.post<RefreshTask>(CONTENT_ENDPOINTS.REFRESH_CREATE(organizationId, articleId), details, {
      params: { triggerType: triggerType || 'MANUAL' },
    }),

  getPriority: (organizationId: string, limit?: number) =>
    api.get<RefreshTask[]>(CONTENT_ENDPOINTS.REFRESH_PRIORITY(organizationId), {
      params: { limit },
    }),

  getStats: (organizationId: string) =>
    api.get<Record<string, unknown>>(CONTENT_ENDPOINTS.REFRESH_STATS(organizationId)),

  scan: (organizationId: string) =>
    api.post<void>(CONTENT_ENDPOINTS.REFRESH_SCAN(organizationId)),
};

// ============================================
// Export all APIs
// ============================================

export const contentApi = {
  keywords: keywordApi,
  clusters: clusterApi,
  briefs: briefApi,
  articles: articleApi,
  calendar: calendarApi,
  refresh: refreshApi,
};

export default contentApi;
