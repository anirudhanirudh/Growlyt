/**
 * Content Hooks Tests - MOD-05 Content Engine
 * Tests for React Query hooks
 */
import { describe, it, expect, beforeEach, vi, afterEach } from 'vitest';
import { renderHook, waitFor, act } from '@testing-library/react';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import * as React from 'react';
import {
  useKeywords,
  useQuickWinKeywords,
  useTrackedKeywords,
  useStartKeywordResearch,
  useKeywordResearchStatus,
  useClusters,
  useBriefs,
  useBrief,
  useGenerateBrief,
  useArticles,
  useArticle,
  useArticleStats,
  useGenerateArticle,
  useGenerationStatus,
  usePublishArticle,
  useUnpublishArticle,
  useCalendarView,
  useCreateCalendarEntry,
  useRefreshTasks,
  useScanForRefresh,
  contentQueryKeys,
} from '@/hooks/useContent';
import type { Keyword, KeywordCluster, Article, ContentBrief, ContentStats, GenerationTask } from '@/types/content';

// Mock the API
vi.mock('@/lib/api/content', () => ({
  keywordApi: {
    list: vi.fn(),
    getQuickWins: vi.fn(),
    getTracked: vi.fn(),
    startResearch: vi.fn(),
    getResearchStatus: vi.fn(),
    update: vi.fn(),
    delete: vi.fn(),
  },
  clusterApi: {
    list: vi.fn(),
    get: vi.fn(),
    create: vi.fn(),
    update: vi.fn(),
    delete: vi.fn(),
  },
  briefApi: {
    list: vi.fn(),
    get: vi.fn(),
    create: vi.fn(),
    update: vi.fn(),
    delete: vi.fn(),
    generate: vi.fn(),
  },
  articleApi: {
    list: vi.fn(),
    get: vi.fn(),
    getRecent: vi.fn(),
    getStats: vi.fn(),
    create: vi.fn(),
    update: vi.fn(),
    delete: vi.fn(),
    generate: vi.fn(),
    getGenerationStatus: vi.fn(),
    publish: vi.fn(),
    unpublish: vi.fn(),
    getVersions: vi.fn(),
  },
  calendarApi: {
    getView: vi.fn(),
    createEntry: vi.fn(),
    updateEntry: vi.fn(),
    deleteEntry: vi.fn(),
  },
  refreshApi: {
    list: vi.fn(),
    get: vi.fn(),
    apply: vi.fn(),
    skip: vi.fn(),
    scan: vi.fn(),
  },
}));

// Mock auth store
vi.mock('@/stores/authStore', () => ({
  useAuthStore: vi.fn((selector) => {
    const state = {
      organization: { id: 'org-123' },
    };
    return selector(state);
  }),
}));

// Mock content store
vi.mock('@/stores/contentStore', () => {
  const mockStore = {
    setKeywords: vi.fn(),
    setKeywordsTotalCount: vi.fn(),
    setClusters: vi.fn(),
    setBriefs: vi.fn(),
    setSelectedBrief: vi.fn(),
    setArticles: vi.fn(),
    setArticlesTotalCount: vi.fn(),
    setSelectedArticle: vi.fn(),
    addArticle: vi.fn(),
    updateArticle: vi.fn(),
    setContentStats: vi.fn(),
    setCalendarEntries: vi.fn(),
    addCalendarEntry: vi.fn(),
    setRefreshTasks: vi.fn(),
    setIsGenerating: vi.fn(),
    setGenerationTask: vi.fn(),
    clearGeneration: vi.fn(),
    addBrief: vi.fn(),
  };

  return {
    useContentStore: vi.fn((selector) => {
      if (typeof selector === 'function') {
        return selector(mockStore);
      }
      return mockStore;
    }),
  };
});

// Mock sonner
vi.mock('sonner', () => ({
  toast: {
    success: vi.fn(),
    error: vi.fn(),
    info: vi.fn(),
  },
}));

// Create mock data factories
const createMockKeyword = (overrides?: Partial<Keyword>): Keyword => ({
  id: 'kw-1',
  keyword: 'startup bookkeeping',
  searchVolume: 2400,
  keywordDifficulty: 28,
  cpc: 12.50,
  searchIntent: 'INFORMATIONAL',
  trend: 'UP',
  serpFeatures: ['featured_snippet'],
  priority: 'QUICK_WIN',
  isTracked: false,
  source: 'SEED',
  organizationId: 'org-123',
  createdAt: new Date().toISOString(),
  updatedAt: new Date().toISOString(),
  ...overrides,
});

const createMockCluster = (overrides?: Partial<KeywordCluster>): KeywordCluster => ({
  id: 'cluster-1',
  name: 'Startup Accounting',
  slug: 'startup-accounting',
  totalSearchVolume: 8500,
  averageDifficulty: 32,
  keywordCount: 15,
  contentCoverage: 60,
  articlesPublished: 9,
  articlesInProgress: 2,
  status: 'ACTIVE',
  organizationId: 'org-123',
  createdAt: new Date().toISOString(),
  updatedAt: new Date().toISOString(),
  ...overrides,
});

const createMockArticle = (overrides?: Partial<Article>): Article => ({
  id: 'article-1',
  organizationId: 'org-123',
  title: 'How to Do Startup Bookkeeping',
  slug: 'startup-bookkeeping-guide',
  contentType: 'HOW_TO',
  wordCount: 2150,
  readingTimeMinutes: 9,
  seoScore: 87,
  readabilityScore: 72,
  contentScore: 91,
  status: 'DRAFT',
  aiGenerated: false,
  totalViews: 0,
  uniqueViews: 0,
  version: 1,
  createdAt: new Date().toISOString(),
  updatedAt: new Date().toISOString(),
  ...overrides,
});

const createMockBrief = (overrides?: Partial<ContentBrief>): ContentBrief => ({
  id: 'brief-1',
  organizationId: 'org-123',
  title: 'Complete Guide to Startup Bookkeeping',
  contentType: 'HOW_TO',
  targetWordCount: 2000,
  targetAudience: 'Startup founders',
  status: 'DRAFT',
  createdAt: new Date().toISOString(),
  updatedAt: new Date().toISOString(),
  ...overrides,
});

// Create QueryClient wrapper
const createWrapper = () => {
  const queryClient = new QueryClient({
    defaultOptions: {
      queries: {
        retry: false,
      },
    },
  });

  const Wrapper = ({ children }: { children: React.ReactNode }) =>
    React.createElement(QueryClientProvider, { client: queryClient }, children);
  Wrapper.displayName = 'TestQueryClientWrapper';
  return Wrapper;
};

describe('Content Query Keys', () => {
  it('should generate correct keyword query keys', () => {
    expect(contentQueryKeys.keywords.all('org-1')).toEqual(['keywords', 'org-1']);
    expect(contentQueryKeys.keywords.list('org-1', { page: 1 })).toEqual(['keywords', 'org-1', 'list', { page: 1 }]);
    expect(contentQueryKeys.keywords.detail('org-1', 'kw-1')).toEqual(['keywords', 'org-1', 'kw-1']);
  });

  it('should generate correct cluster query keys', () => {
    expect(contentQueryKeys.clusters.all('org-1')).toEqual(['clusters', 'org-1']);
    expect(contentQueryKeys.clusters.list('org-1')).toEqual(['clusters', 'org-1', 'list']);
    expect(contentQueryKeys.clusters.detail('org-1', 'cluster-1')).toEqual(['clusters', 'org-1', 'cluster-1']);
  });

  it('should generate correct article query keys', () => {
    expect(contentQueryKeys.articles.all('org-1')).toEqual(['articles', 'org-1']);
    expect(contentQueryKeys.articles.stats('org-1')).toEqual(['articles', 'org-1', 'stats']);
    expect(contentQueryKeys.articles.recent('org-1')).toEqual(['articles', 'org-1', 'recent']);
  });

  it('should generate correct calendar query keys', () => {
    expect(contentQueryKeys.calendar.all('org-1')).toEqual(['calendar', 'org-1']);
    expect(contentQueryKeys.calendar.view('org-1', '2024-12')).toEqual(['calendar', 'org-1', 'view', '2024-12']);
  });
});

describe('useKeywords', () => {
  beforeEach(() => {
    vi.clearAllMocks();
  });

  it('should fetch keywords successfully', async () => {
    const mockKeywords = [createMockKeyword(), createMockKeyword({ id: 'kw-2' })];
    const mockResponse = {
      content: mockKeywords,
      totalElements: 2,
      totalPages: 1,
      page: 0,
      size: 10,
    };

    const { keywordApi } = await import('@/lib/api/content');
    vi.mocked(keywordApi.list).mockResolvedValue(mockResponse);

    const { result } = renderHook(() => useKeywords(), { wrapper: createWrapper() });

    await waitFor(() => {
      expect(result.current.isSuccess).toBe(true);
    });

    expect(result.current.data?.content).toHaveLength(2);
    expect(keywordApi.list).toHaveBeenCalledWith('org-123', undefined);
  });

  it('should pass params to API', async () => {
    const mockResponse = { content: [], totalElements: 0, totalPages: 0, page: 0, size: 10 };
    const { keywordApi } = await import('@/lib/api/content');
    vi.mocked(keywordApi.list).mockResolvedValue(mockResponse);

    const { result } = renderHook(
      () => useKeywords({ page: 2, size: 25, intent: 'COMMERCIAL' }),
      { wrapper: createWrapper() }
    );

    await waitFor(() => {
      expect(result.current.isSuccess).toBe(true);
    });

    expect(keywordApi.list).toHaveBeenCalledWith('org-123', {
      page: 2,
      size: 25,
      intent: 'COMMERCIAL',
    });
  });
});

describe('useQuickWinKeywords', () => {
  it('should fetch quick win keywords', async () => {
    const mockKeywords = [
      createMockKeyword({ priority: 'QUICK_WIN', keywordDifficulty: 15 }),
    ];

    const { keywordApi } = await import('@/lib/api/content');
    vi.mocked(keywordApi.getQuickWins).mockResolvedValue(mockKeywords);

    const { result } = renderHook(() => useQuickWinKeywords(), { wrapper: createWrapper() });

    await waitFor(() => {
      expect(result.current.isSuccess).toBe(true);
    });

    expect(result.current.data).toHaveLength(1);
    expect(result.current.data?.[0].priority).toBe('QUICK_WIN');
  });
});

describe('useStartKeywordResearch', () => {
  it('should start keyword research', async () => {
    const mockResult = {
      taskId: 'research-123',
      status: 'IN_PROGRESS' as const,
      totalKeywordsFound: 0,
    };

    const { keywordApi } = await import('@/lib/api/content');
    vi.mocked(keywordApi.startResearch).mockResolvedValue(mockResult);

    const { result } = renderHook(() => useStartKeywordResearch(), { wrapper: createWrapper() });

    await act(async () => {
      await result.current.mutateAsync({
        seedKeywords: ['startup bookkeeping', 'accounting software'],
        includeQuestions: true,
        includeRelated: true,
        maxKeywords: 100,
      });
    });

    expect(keywordApi.startResearch).toHaveBeenCalledWith('org-123', {
      seedKeywords: ['startup bookkeeping', 'accounting software'],
      includeQuestions: true,
      includeRelated: true,
      maxKeywords: 100,
    });
  });
});

describe('useClusters', () => {
  it('should fetch clusters', async () => {
    const mockClusters = [createMockCluster()];
    const mockResponse = {
      content: mockClusters,
      totalElements: 1,
      totalPages: 1,
      page: 0,
      size: 10,
    };

    const { clusterApi } = await import('@/lib/api/content');
    vi.mocked(clusterApi.list).mockResolvedValue(mockResponse);

    const { result } = renderHook(() => useClusters(), { wrapper: createWrapper() });

    await waitFor(() => {
      expect(result.current.isSuccess).toBe(true);
    });

    expect(result.current.data?.content).toHaveLength(1);
    expect(result.current.data?.content[0].name).toBe('Startup Accounting');
  });
});

describe('useBriefs', () => {
  it('should fetch briefs', async () => {
    const mockBriefs = [createMockBrief()];
    const mockResponse = {
      content: mockBriefs,
      totalElements: 1,
      totalPages: 1,
      page: 0,
      size: 10,
    };

    const { briefApi } = await import('@/lib/api/content');
    vi.mocked(briefApi.list).mockResolvedValue(mockResponse);

    const { result } = renderHook(() => useBriefs(), { wrapper: createWrapper() });

    await waitFor(() => {
      expect(result.current.isSuccess).toBe(true);
    });

    expect(result.current.data?.content).toHaveLength(1);
  });

  it('should filter by status', async () => {
    const mockResponse = { content: [], totalElements: 0, totalPages: 0, page: 0, size: 10 };
    const { briefApi } = await import('@/lib/api/content');
    vi.mocked(briefApi.list).mockResolvedValue(mockResponse);

    const { result } = renderHook(() => useBriefs({ status: 'APPROVED' }), { wrapper: createWrapper() });

    await waitFor(() => {
      expect(result.current.isSuccess).toBe(true);
    });

    expect(briefApi.list).toHaveBeenCalledWith('org-123', { status: 'APPROVED' });
  });
});

describe('useGenerateBrief', () => {
  it('should generate a brief', async () => {
    const mockBrief = createMockBrief();
    const { briefApi } = await import('@/lib/api/content');
    vi.mocked(briefApi.generate).mockResolvedValue(mockBrief);

    const { result } = renderHook(() => useGenerateBrief(), { wrapper: createWrapper() });

    await act(async () => {
      await result.current.mutateAsync({
        targetKeywordId: 'kw-1',
        contentType: 'HOW_TO',
        targetWordCount: 2000,
      });
    });

    expect(briefApi.generate).toHaveBeenCalledWith('org-123', {
      targetKeywordId: 'kw-1',
      contentType: 'HOW_TO',
      targetWordCount: 2000,
    });
  });
});

describe('useArticles', () => {
  it('should fetch articles', async () => {
    const mockArticles = [createMockArticle()];
    const mockResponse = {
      content: mockArticles,
      totalElements: 1,
      totalPages: 1,
      page: 0,
      size: 10,
    };

    const { articleApi } = await import('@/lib/api/content');
    vi.mocked(articleApi.list).mockResolvedValue(mockResponse);

    const { result } = renderHook(() => useArticles(), { wrapper: createWrapper() });

    await waitFor(() => {
      expect(result.current.isSuccess).toBe(true);
    });

    expect(result.current.data?.content).toHaveLength(1);
  });

  it('should filter by status and type', async () => {
    const mockResponse = { content: [], totalElements: 0, totalPages: 0, page: 0, size: 10 };
    const { articleApi } = await import('@/lib/api/content');
    vi.mocked(articleApi.list).mockResolvedValue(mockResponse);

    const { result } = renderHook(
      () => useArticles({ status: 'PUBLISHED', contentType: 'HOW_TO' }),
      { wrapper: createWrapper() }
    );

    await waitFor(() => {
      expect(result.current.isSuccess).toBe(true);
    });

    expect(articleApi.list).toHaveBeenCalledWith('org-123', {
      status: 'PUBLISHED',
      contentType: 'HOW_TO',
    });
  });
});

describe('useArticleStats', () => {
  it('should fetch article stats', async () => {
    const mockStats: ContentStats = {
      totalArticles: 45,
      publishedArticles: 38,
      draftArticles: 5,
      scheduledArticles: 2,
      avgSeoScore: 82,
      avgReadabilityScore: 75,
      totalViews: 15000,
      viewsThisMonth: 3200,
      topPerformingArticles: [],
    };

    const { articleApi } = await import('@/lib/api/content');
    vi.mocked(articleApi.getStats).mockResolvedValue(mockStats);

    const { result } = renderHook(() => useArticleStats(), { wrapper: createWrapper() });

    await waitFor(() => {
      expect(result.current.isSuccess).toBe(true);
    });

    expect(result.current.data?.totalArticles).toBe(45);
    expect(result.current.data?.avgSeoScore).toBe(82);
  });
});

describe('useGenerateArticle', () => {
  it('should start article generation', async () => {
    const mockTask: GenerationTask = {
      taskId: 'gen-123',
      status: 'IN_PROGRESS',
      progress: 0,
      currentStep: 'Analyzing brief',
    };

    const { articleApi } = await import('@/lib/api/content');
    vi.mocked(articleApi.generate).mockResolvedValue(mockTask);

    const { result } = renderHook(() => useGenerateArticle(), { wrapper: createWrapper() });

    await act(async () => {
      await result.current.mutateAsync({
        briefId: 'brief-1',
        options: {
          tone: 'professional',
          targetWordCount: 2000,
        },
      });
    });

    expect(articleApi.generate).toHaveBeenCalledWith('org-123', {
      briefId: 'brief-1',
      options: {
        tone: 'professional',
        targetWordCount: 2000,
      },
    });
  });
});

describe('usePublishArticle', () => {
  it('should publish an article', async () => {
    const mockArticle = createMockArticle({ status: 'PUBLISHED' });

    const { articleApi } = await import('@/lib/api/content');
    vi.mocked(articleApi.publish).mockResolvedValue(mockArticle);

    const { result } = renderHook(() => usePublishArticle(), { wrapper: createWrapper() });

    await act(async () => {
      await result.current.mutateAsync('article-1');
    });

    expect(articleApi.publish).toHaveBeenCalledWith('org-123', 'article-1');
  });
});

describe('useUnpublishArticle', () => {
  it('should unpublish an article', async () => {
    const mockArticle = createMockArticle({ status: 'DRAFT' });

    const { articleApi } = await import('@/lib/api/content');
    vi.mocked(articleApi.unpublish).mockResolvedValue(mockArticle);

    const { result } = renderHook(() => useUnpublishArticle(), { wrapper: createWrapper() });

    await act(async () => {
      await result.current.mutateAsync('article-1');
    });

    expect(articleApi.unpublish).toHaveBeenCalledWith('org-123', 'article-1');
  });
});

describe('useCalendarView', () => {
  it('should fetch calendar view', async () => {
    const mockView = {
      month: '2024-12',
      entries: [],
      stats: {
        scheduledThisMonth: 10,
        publishedThisMonth: 8,
        draftsDue: 2,
        overdue: 0,
      },
      recommendations: [],
    };

    const { calendarApi } = await import('@/lib/api/content');
    vi.mocked(calendarApi.getView).mockResolvedValue(mockView);

    const { result } = renderHook(() => useCalendarView('2024-12'), { wrapper: createWrapper() });

    await waitFor(() => {
      expect(result.current.isSuccess).toBe(true);
    });

    expect(result.current.data?.month).toBe('2024-12');
    expect(result.current.data?.stats.scheduledThisMonth).toBe(10);
  });
});

describe('useCreateCalendarEntry', () => {
  it('should create a calendar entry', async () => {
    const mockEntry = {
      id: 'cal-1',
      organizationId: 'org-123',
      scheduledDate: '2024-12-25',
      scheduledTime: '09:00',
      status: 'SCHEDULED' as const,
      autoPublish: true,
      autoGenerate: false,
      createdAt: new Date().toISOString(),
      updatedAt: new Date().toISOString(),
    };

    const { calendarApi } = await import('@/lib/api/content');
    vi.mocked(calendarApi.createEntry).mockResolvedValue(mockEntry);

    const { result } = renderHook(() => useCreateCalendarEntry(), { wrapper: createWrapper() });

    await act(async () => {
      await result.current.mutateAsync({
        articleId: 'article-1',
        scheduledDate: '2024-12-25',
        scheduledTime: '09:00',
        autoPublish: true,
      });
    });

    expect(calendarApi.createEntry).toHaveBeenCalledWith('org-123', {
      articleId: 'article-1',
      scheduledDate: '2024-12-25',
      scheduledTime: '09:00',
      autoPublish: true,
    });
  });
});

describe('useScanForRefresh', () => {
  it('should scan for content needing refresh', async () => {
    const mockResult = { tasksCreated: 5 };

    const { refreshApi } = await import('@/lib/api/content');
    vi.mocked(refreshApi.scan).mockResolvedValue(mockResult);

    const { result } = renderHook(() => useScanForRefresh(), { wrapper: createWrapper() });

    await act(async () => {
      await result.current.mutateAsync();
    });

    expect(refreshApi.scan).toHaveBeenCalledWith('org-123');
  });
});
