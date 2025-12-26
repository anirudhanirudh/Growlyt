/**
 * Content Store Tests - MOD-05 Content Engine
 * Tests for Zustand store state management
 */
import { describe, it, expect, beforeEach } from 'vitest';
import { useContentStore } from '@/stores/contentStore';
import type { Keyword, KeywordCluster, ContentBrief, Article, ContentCalendarEntry, RefreshTask } from '@/types/content';

// Mock Keyword factory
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
  organizationId: 'org-1',
  createdAt: new Date().toISOString(),
  updatedAt: new Date().toISOString(),
  ...overrides,
});

// Mock Cluster factory
const createMockCluster = (overrides?: Partial<KeywordCluster>): KeywordCluster => ({
  id: 'cluster-1',
  name: 'Startup Accounting',
  slug: 'startup-accounting',
  description: 'Content cluster for startup accounting',
  totalSearchVolume: 8500,
  averageDifficulty: 32,
  keywordCount: 15,
  contentCoverage: 60,
  articlesPublished: 9,
  articlesInProgress: 2,
  status: 'ACTIVE',
  organizationId: 'org-1',
  createdAt: new Date().toISOString(),
  updatedAt: new Date().toISOString(),
  ...overrides,
});

// Mock Article factory
const createMockArticle = (overrides?: Partial<Article>): Article => ({
  id: 'article-1',
  organizationId: 'org-1',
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

// Mock ContentBrief factory
const createMockBrief = (overrides?: Partial<ContentBrief>): ContentBrief => ({
  id: 'brief-1',
  organizationId: 'org-1',
  title: 'Complete Guide to Startup Bookkeeping',
  contentType: 'HOW_TO',
  targetWordCount: 2000,
  targetAudience: 'Startup founders',
  status: 'DRAFT',
  createdAt: new Date().toISOString(),
  updatedAt: new Date().toISOString(),
  ...overrides,
});

// Mock CalendarEntry factory
const createMockCalendarEntry = (overrides?: Partial<ContentCalendarEntry>): ContentCalendarEntry => ({
  id: 'cal-1',
  organizationId: 'org-1',
  scheduledDate: '2024-12-25',
  scheduledTime: '09:00',
  timezone: 'UTC',
  status: 'SCHEDULED',
  autoPublish: true,
  autoGenerate: false,
  createdAt: new Date().toISOString(),
  updatedAt: new Date().toISOString(),
  ...overrides,
});

// Mock RefreshTask factory
const createMockRefreshTask = (overrides?: Partial<RefreshTask>): RefreshTask => ({
  id: 'refresh-1',
  organizationId: 'org-1',
  articleId: 'article-1',
  triggerType: 'OUTDATED',
  priority: 95,
  impactScore: 85,
  status: 'PENDING',
  recommendations: [
    { type: 'UPDATE_TITLE', description: 'Update year', effort: 'LOW', impact: 'HIGH' },
  ],
  createdAt: new Date().toISOString(),
  updatedAt: new Date().toISOString(),
  ...overrides,
});

describe('ContentStore', () => {
  beforeEach(() => {
    // Reset the store before each test
    useContentStore.getState().reset();
  });

  describe('Initial State', () => {
    it('should initialize with empty arrays', () => {
      const state = useContentStore.getState();
      expect(state.keywords).toEqual([]);
      expect(state.clusters).toEqual([]);
      expect(state.briefs).toEqual([]);
      expect(state.articles).toEqual([]);
      expect(state.calendarEntries).toEqual([]);
      expect(state.refreshTasks).toEqual([]);
    });

    it('should initialize with default filter state', () => {
      const state = useContentStore.getState();
      expect(state.keywordFilters).toEqual({ search: '' });
      expect(state.articleFilters).toEqual({ search: '' });
    });

    it('should initialize with not generating', () => {
      const state = useContentStore.getState();
      expect(state.isGenerating).toBe(false);
      expect(state.generationTaskId).toBeNull();
      expect(state.generationProgress).toBe(0);
    });
  });

  describe('Keywords Actions', () => {
    it('should set keywords', () => {
      const keywords = [createMockKeyword(), createMockKeyword({ id: 'kw-2', keyword: 'tax planning' })];
      useContentStore.getState().setKeywords(keywords);

      expect(useContentStore.getState().keywords).toHaveLength(2);
      expect(useContentStore.getState().keywords[0].keyword).toBe('startup bookkeeping');
    });

    it('should add keywords without duplicates', () => {
      const keyword1 = createMockKeyword();
      const keyword2 = createMockKeyword({ id: 'kw-2', keyword: 'tax planning' });

      useContentStore.getState().setKeywords([keyword1]);
      useContentStore.getState().addKeywords([keyword1, keyword2]); // keyword1 is duplicate

      expect(useContentStore.getState().keywords).toHaveLength(2);
    });

    it('should update a keyword', () => {
      const keyword = createMockKeyword();
      useContentStore.getState().setKeywords([keyword]);

      const updatedKeyword = { ...keyword, isTracked: true, priority: 'AUTHORITY_BUILDER' as const };
      useContentStore.getState().updateKeyword(updatedKeyword);

      expect(useContentStore.getState().keywords[0].isTracked).toBe(true);
      expect(useContentStore.getState().keywords[0].priority).toBe('AUTHORITY_BUILDER');
    });

    it('should remove a keyword', () => {
      const keywords = [createMockKeyword(), createMockKeyword({ id: 'kw-2' })];
      useContentStore.getState().setKeywords(keywords);

      useContentStore.getState().removeKeyword('kw-1');

      expect(useContentStore.getState().keywords).toHaveLength(1);
      expect(useContentStore.getState().keywords[0].id).toBe('kw-2');
    });

    it('should manage keyword selection', () => {
      useContentStore.getState().setSelectedKeywords(['kw-1', 'kw-2']);
      expect(useContentStore.getState().selectedKeywords).toEqual(['kw-1', 'kw-2']);

      useContentStore.getState().toggleKeywordSelection('kw-1');
      expect(useContentStore.getState().selectedKeywords).toEqual(['kw-2']);

      useContentStore.getState().toggleKeywordSelection('kw-3');
      expect(useContentStore.getState().selectedKeywords).toEqual(['kw-2', 'kw-3']);
    });

    it('should set and clear keyword filters', () => {
      useContentStore.getState().setKeywordFilters({
        search: 'bookkeeping',
        intent: 'INFORMATIONAL',
        priority: 'QUICK_WIN',
      });

      const filters = useContentStore.getState().keywordFilters;
      expect(filters.search).toBe('bookkeeping');
      expect(filters.intent).toBe('INFORMATIONAL');
      expect(filters.priority).toBe('QUICK_WIN');

      useContentStore.getState().clearKeywordFilters();
      expect(useContentStore.getState().keywordFilters).toEqual({ search: '' });
    });

    it('should also remove keyword from selectedKeywords when removed', () => {
      useContentStore.getState().setSelectedKeywords(['kw-1', 'kw-2']);
      useContentStore.getState().removeKeyword('kw-1');

      expect(useContentStore.getState().selectedKeywords).toEqual(['kw-2']);
    });
  });

  describe('Clusters Actions', () => {
    it('should set clusters', () => {
      const clusters = [createMockCluster(), createMockCluster({ id: 'cluster-2', name: 'Tax Planning' })];
      useContentStore.getState().setClusters(clusters);

      expect(useContentStore.getState().clusters).toHaveLength(2);
    });

    it('should add a cluster', () => {
      const cluster = createMockCluster();
      useContentStore.getState().addCluster(cluster);

      expect(useContentStore.getState().clusters).toHaveLength(1);
    });

    it('should update a cluster', () => {
      const cluster = createMockCluster();
      useContentStore.getState().setClusters([cluster]);

      const updated = { ...cluster, keywordCount: 20 };
      useContentStore.getState().updateCluster(updated);

      expect(useContentStore.getState().clusters[0].keywordCount).toBe(20);
    });

    it('should update selectedCluster when cluster is updated', () => {
      const cluster = createMockCluster();
      useContentStore.getState().setClusters([cluster]);
      useContentStore.getState().setSelectedCluster(cluster);

      const updated = { ...cluster, keywordCount: 25 };
      useContentStore.getState().updateCluster(updated);

      expect(useContentStore.getState().selectedCluster?.keywordCount).toBe(25);
    });

    it('should remove a cluster and clear selectedCluster if needed', () => {
      const cluster = createMockCluster();
      useContentStore.getState().setClusters([cluster]);
      useContentStore.getState().setSelectedCluster(cluster);

      useContentStore.getState().removeCluster('cluster-1');

      expect(useContentStore.getState().clusters).toHaveLength(0);
      expect(useContentStore.getState().selectedCluster).toBeNull();
    });
  });

  describe('Briefs Actions', () => {
    it('should set briefs', () => {
      const briefs = [createMockBrief(), createMockBrief({ id: 'brief-2' })];
      useContentStore.getState().setBriefs(briefs);

      expect(useContentStore.getState().briefs).toHaveLength(2);
    });

    it('should add a brief at the beginning', () => {
      const brief1 = createMockBrief({ id: 'brief-1' });
      const brief2 = createMockBrief({ id: 'brief-2' });

      useContentStore.getState().setBriefs([brief1]);
      useContentStore.getState().addBrief(brief2);

      expect(useContentStore.getState().briefs[0].id).toBe('brief-2');
      expect(useContentStore.getState().briefs).toHaveLength(2);
    });

    it('should update a brief', () => {
      const brief = createMockBrief();
      useContentStore.getState().setBriefs([brief]);

      const updated = { ...brief, status: 'APPROVED' as const };
      useContentStore.getState().updateBrief(updated);

      expect(useContentStore.getState().briefs[0].status).toBe('APPROVED');
    });

    it('should remove a brief', () => {
      const briefs = [createMockBrief(), createMockBrief({ id: 'brief-2' })];
      useContentStore.getState().setBriefs(briefs);

      useContentStore.getState().removeBrief('brief-1');

      expect(useContentStore.getState().briefs).toHaveLength(1);
    });
  });

  describe('Articles Actions', () => {
    it('should set articles', () => {
      const articles = [createMockArticle(), createMockArticle({ id: 'article-2' })];
      useContentStore.getState().setArticles(articles);

      expect(useContentStore.getState().articles).toHaveLength(2);
    });

    it('should add an article at the beginning', () => {
      const article1 = createMockArticle({ id: 'article-1' });
      const article2 = createMockArticle({ id: 'article-2' });

      useContentStore.getState().setArticles([article1]);
      useContentStore.getState().addArticle(article2);

      expect(useContentStore.getState().articles[0].id).toBe('article-2');
    });

    it('should update an article', () => {
      const article = createMockArticle();
      useContentStore.getState().setArticles([article]);

      const updated = { ...article, status: 'PUBLISHED' as const, seoScore: 92 };
      useContentStore.getState().updateArticle(updated);

      expect(useContentStore.getState().articles[0].status).toBe('PUBLISHED');
      expect(useContentStore.getState().articles[0].seoScore).toBe(92);
    });

    it('should update selectedArticle when article is updated', () => {
      const article = createMockArticle();
      useContentStore.getState().setArticles([article]);
      useContentStore.getState().setSelectedArticle(article);

      const updated = { ...article, title: 'Updated Title' };
      useContentStore.getState().updateArticle(updated);

      expect(useContentStore.getState().selectedArticle?.title).toBe('Updated Title');
    });

    it('should remove an article', () => {
      const articles = [createMockArticle(), createMockArticle({ id: 'article-2' })];
      useContentStore.getState().setArticles(articles);

      useContentStore.getState().removeArticle('article-1');

      expect(useContentStore.getState().articles).toHaveLength(1);
    });

    it('should set and clear article filters', () => {
      useContentStore.getState().setArticleFilters({
        search: 'bookkeeping',
        status: 'PUBLISHED',
        contentType: 'HOW_TO',
      });

      const filters = useContentStore.getState().articleFilters;
      expect(filters.search).toBe('bookkeeping');
      expect(filters.status).toBe('PUBLISHED');
      expect(filters.contentType).toBe('HOW_TO');

      useContentStore.getState().clearArticleFilters();
      expect(useContentStore.getState().articleFilters).toEqual({ search: '' });
    });
  });

  describe('Calendar Actions', () => {
    it('should set calendar entries', () => {
      const entries = [createMockCalendarEntry(), createMockCalendarEntry({ id: 'cal-2' })];
      useContentStore.getState().setCalendarEntries(entries);

      expect(useContentStore.getState().calendarEntries).toHaveLength(2);
    });

    it('should add a calendar entry', () => {
      const entry = createMockCalendarEntry();
      useContentStore.getState().addCalendarEntry(entry);

      expect(useContentStore.getState().calendarEntries).toHaveLength(1);
    });

    it('should update a calendar entry', () => {
      const entry = createMockCalendarEntry();
      useContentStore.getState().setCalendarEntries([entry]);

      const updated = { ...entry, status: 'PUBLISHED' as const };
      useContentStore.getState().updateCalendarEntry(updated);

      expect(useContentStore.getState().calendarEntries[0].status).toBe('PUBLISHED');
    });

    it('should remove a calendar entry', () => {
      const entries = [createMockCalendarEntry(), createMockCalendarEntry({ id: 'cal-2' })];
      useContentStore.getState().setCalendarEntries(entries);

      useContentStore.getState().removeCalendarEntry('cal-1');

      expect(useContentStore.getState().calendarEntries).toHaveLength(1);
    });

    it('should set calendar month', () => {
      useContentStore.getState().setCalendarMonth('2025-01');
      expect(useContentStore.getState().calendarMonth).toBe('2025-01');
    });
  });

  describe('Refresh Tasks Actions', () => {
    it('should set refresh tasks', () => {
      const tasks = [createMockRefreshTask(), createMockRefreshTask({ id: 'refresh-2' })];
      useContentStore.getState().setRefreshTasks(tasks);

      expect(useContentStore.getState().refreshTasks).toHaveLength(2);
    });

    it('should update a refresh task', () => {
      const task = createMockRefreshTask();
      useContentStore.getState().setRefreshTasks([task]);

      const updated = { ...task, status: 'IN_PROGRESS' as const };
      useContentStore.getState().updateRefreshTask(updated);

      expect(useContentStore.getState().refreshTasks[0].status).toBe('IN_PROGRESS');
    });

    it('should remove a refresh task', () => {
      const tasks = [createMockRefreshTask(), createMockRefreshTask({ id: 'refresh-2' })];
      useContentStore.getState().setRefreshTasks(tasks);

      useContentStore.getState().removeRefreshTask('refresh-1');

      expect(useContentStore.getState().refreshTasks).toHaveLength(1);
    });
  });

  describe('Generation Actions', () => {
    it('should set generation task', () => {
      useContentStore.getState().setGenerationTask('task-123', 50, 'Writing content');

      const state = useContentStore.getState();
      expect(state.generationTaskId).toBe('task-123');
      expect(state.generationProgress).toBe(50);
      expect(state.generationStep).toBe('Writing content');
    });

    it('should set isGenerating', () => {
      useContentStore.getState().setIsGenerating(true);
      expect(useContentStore.getState().isGenerating).toBe(true);

      useContentStore.getState().setIsGenerating(false);
      expect(useContentStore.getState().isGenerating).toBe(false);
    });

    it('should clear generation', () => {
      useContentStore.getState().setGenerationTask('task-123', 50, 'Writing');
      useContentStore.getState().setIsGenerating(true);

      useContentStore.getState().clearGeneration();

      const state = useContentStore.getState();
      expect(state.generationTaskId).toBeNull();
      expect(state.generationProgress).toBe(0);
      expect(state.generationStep).toBe('');
      expect(state.isGenerating).toBe(false);
    });
  });

  describe('Stats Actions', () => {
    it('should set content stats', () => {
      const stats = {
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

      useContentStore.getState().setContentStats(stats);
      expect(useContentStore.getState().contentStats?.totalArticles).toBe(45);
    });

    it('should clear content stats', () => {
      useContentStore.getState().setContentStats({
        totalArticles: 45,
        publishedArticles: 38,
        draftArticles: 5,
        scheduledArticles: 2,
        avgSeoScore: 82,
        avgReadabilityScore: 75,
        totalViews: 15000,
        viewsThisMonth: 3200,
        topPerformingArticles: [],
      });

      useContentStore.getState().setContentStats(null);
      expect(useContentStore.getState().contentStats).toBeNull();
    });
  });

  describe('UI Actions', () => {
    it('should toggle sidebar', () => {
      useContentStore.getState().setSidebarOpen(false);
      expect(useContentStore.getState().sidebarOpen).toBe(false);

      useContentStore.getState().setSidebarOpen(true);
      expect(useContentStore.getState().sidebarOpen).toBe(true);
    });

    it('should set active tab', () => {
      useContentStore.getState().setActiveTab('articles');
      expect(useContentStore.getState().activeTab).toBe('articles');
    });
  });

  describe('Reset Action', () => {
    it('should reset all state to initial values', () => {
      // Add some data
      useContentStore.getState().setKeywords([createMockKeyword()]);
      useContentStore.getState().setClusters([createMockCluster()]);
      useContentStore.getState().setArticles([createMockArticle()]);
      useContentStore.getState().setIsGenerating(true);

      // Reset
      useContentStore.getState().reset();

      const state = useContentStore.getState();
      expect(state.keywords).toEqual([]);
      expect(state.clusters).toEqual([]);
      expect(state.articles).toEqual([]);
      expect(state.isGenerating).toBe(false);
    });
  });
});
