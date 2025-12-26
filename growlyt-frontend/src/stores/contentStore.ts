/**
 * Content Engine Store - MOD-05 State Management
 */
import { create } from 'zustand';
import type {
  Keyword,
  KeywordCluster,
  ContentBrief,
  Article,
  ContentCalendarEntry,
  RefreshTask,
  ContentStats,
  SearchIntent,
  KeywordPriority,
  ContentStatus,
  ContentType,
} from '@/types/content';

// ============================================
// Filters Types
// ============================================

export interface KeywordFilters {
  search: string;
  intent?: SearchIntent;
  priority?: KeywordPriority;
  clusterId?: string;
  isTracked?: boolean;
}

export interface ArticleFilters {
  search: string;
  status?: ContentStatus;
  contentType?: ContentType;
  clusterId?: string;
}

// ============================================
// Store State Interface
// ============================================

interface ContentState {
  // Keywords
  keywords: Keyword[];
  selectedKeywords: string[];
  keywordFilters: KeywordFilters;
  keywordsLoading: boolean;
  keywordsTotalCount: number;

  // Clusters
  clusters: KeywordCluster[];
  selectedCluster: KeywordCluster | null;
  clustersLoading: boolean;

  // Briefs
  briefs: ContentBrief[];
  selectedBrief: ContentBrief | null;
  briefsLoading: boolean;

  // Articles
  articles: Article[];
  selectedArticle: Article | null;
  articleFilters: ArticleFilters;
  articlesLoading: boolean;
  articlesTotalCount: number;

  // Calendar
  calendarEntries: ContentCalendarEntry[];
  calendarMonth: string;
  calendarLoading: boolean;

  // Refresh Queue
  refreshTasks: RefreshTask[];
  refreshLoading: boolean;

  // Stats
  contentStats: ContentStats | null;

  // Generation
  generationTaskId: string | null;
  generationProgress: number;
  generationStep: string;
  isGenerating: boolean;

  // UI State
  sidebarOpen: boolean;
  activeTab: string;
}

interface ContentActions {
  // Keywords Actions
  setKeywords: (keywords: Keyword[]) => void;
  addKeywords: (keywords: Keyword[]) => void;
  updateKeyword: (keyword: Keyword) => void;
  removeKeyword: (keywordId: string) => void;
  setSelectedKeywords: (ids: string[]) => void;
  toggleKeywordSelection: (id: string) => void;
  setKeywordFilters: (filters: Partial<KeywordFilters>) => void;
  clearKeywordFilters: () => void;
  setKeywordsLoading: (loading: boolean) => void;
  setKeywordsTotalCount: (count: number) => void;

  // Clusters Actions
  setClusters: (clusters: KeywordCluster[]) => void;
  addCluster: (cluster: KeywordCluster) => void;
  updateCluster: (cluster: KeywordCluster) => void;
  removeCluster: (clusterId: string) => void;
  setSelectedCluster: (cluster: KeywordCluster | null) => void;
  setClustersLoading: (loading: boolean) => void;

  // Briefs Actions
  setBriefs: (briefs: ContentBrief[]) => void;
  addBrief: (brief: ContentBrief) => void;
  updateBrief: (brief: ContentBrief) => void;
  removeBrief: (briefId: string) => void;
  setSelectedBrief: (brief: ContentBrief | null) => void;
  setBriefsLoading: (loading: boolean) => void;

  // Articles Actions
  setArticles: (articles: Article[]) => void;
  addArticle: (article: Article) => void;
  updateArticle: (article: Article) => void;
  removeArticle: (articleId: string) => void;
  setSelectedArticle: (article: Article | null) => void;
  setArticleFilters: (filters: Partial<ArticleFilters>) => void;
  clearArticleFilters: () => void;
  setArticlesLoading: (loading: boolean) => void;
  setArticlesTotalCount: (count: number) => void;

  // Calendar Actions
  setCalendarEntries: (entries: ContentCalendarEntry[]) => void;
  addCalendarEntry: (entry: ContentCalendarEntry) => void;
  updateCalendarEntry: (entry: ContentCalendarEntry) => void;
  removeCalendarEntry: (entryId: string) => void;
  setCalendarMonth: (month: string) => void;
  setCalendarLoading: (loading: boolean) => void;

  // Refresh Actions
  setRefreshTasks: (tasks: RefreshTask[]) => void;
  updateRefreshTask: (task: RefreshTask) => void;
  removeRefreshTask: (taskId: string) => void;
  setRefreshLoading: (loading: boolean) => void;

  // Stats Actions
  setContentStats: (stats: ContentStats | null) => void;

  // Generation Actions
  setGenerationTask: (taskId: string | null, progress: number, step: string) => void;
  setIsGenerating: (generating: boolean) => void;
  clearGeneration: () => void;

  // UI Actions
  setSidebarOpen: (open: boolean) => void;
  setActiveTab: (tab: string) => void;

  // Reset
  reset: () => void;
}

// ============================================
// Initial State
// ============================================

const initialState: ContentState = {
  keywords: [],
  selectedKeywords: [],
  keywordFilters: { search: '' },
  keywordsLoading: false,
  keywordsTotalCount: 0,

  clusters: [],
  selectedCluster: null,
  clustersLoading: false,

  briefs: [],
  selectedBrief: null,
  briefsLoading: false,

  articles: [],
  selectedArticle: null,
  articleFilters: { search: '' },
  articlesLoading: false,
  articlesTotalCount: 0,

  calendarEntries: [],
  calendarMonth: new Date().toISOString().slice(0, 7),
  calendarLoading: false,

  refreshTasks: [],
  refreshLoading: false,

  contentStats: null,

  generationTaskId: null,
  generationProgress: 0,
  generationStep: '',
  isGenerating: false,

  sidebarOpen: true,
  activeTab: 'keywords',
};

// ============================================
// Store Implementation
// ============================================

export const useContentStore = create<ContentState & ContentActions>((set) => ({
  ...initialState,

  // Keywords Actions
  setKeywords: (keywords) => set({ keywords }),
  addKeywords: (keywords) =>
    set((state) => ({
      keywords: [...state.keywords, ...keywords.filter((k) => !state.keywords.find((ek) => ek.id === k.id))],
    })),
  updateKeyword: (keyword) =>
    set((state) => ({
      keywords: state.keywords.map((k) => (k.id === keyword.id ? keyword : k)),
    })),
  removeKeyword: (keywordId) =>
    set((state) => ({
      keywords: state.keywords.filter((k) => k.id !== keywordId),
      selectedKeywords: state.selectedKeywords.filter((id) => id !== keywordId),
    })),
  setSelectedKeywords: (ids) => set({ selectedKeywords: ids }),
  toggleKeywordSelection: (id) =>
    set((state) => ({
      selectedKeywords: state.selectedKeywords.includes(id)
        ? state.selectedKeywords.filter((i) => i !== id)
        : [...state.selectedKeywords, id],
    })),
  setKeywordFilters: (filters) =>
    set((state) => ({
      keywordFilters: { ...state.keywordFilters, ...filters },
    })),
  clearKeywordFilters: () => set({ keywordFilters: { search: '' } }),
  setKeywordsLoading: (loading) => set({ keywordsLoading: loading }),
  setKeywordsTotalCount: (count) => set({ keywordsTotalCount: count }),

  // Clusters Actions
  setClusters: (clusters) => set({ clusters }),
  addCluster: (cluster) =>
    set((state) => ({
      clusters: [...state.clusters, cluster],
    })),
  updateCluster: (cluster) =>
    set((state) => ({
      clusters: state.clusters.map((c) => (c.id === cluster.id ? cluster : c)),
      selectedCluster: state.selectedCluster?.id === cluster.id ? cluster : state.selectedCluster,
    })),
  removeCluster: (clusterId) =>
    set((state) => ({
      clusters: state.clusters.filter((c) => c.id !== clusterId),
      selectedCluster: state.selectedCluster?.id === clusterId ? null : state.selectedCluster,
    })),
  setSelectedCluster: (cluster) => set({ selectedCluster: cluster }),
  setClustersLoading: (loading) => set({ clustersLoading: loading }),

  // Briefs Actions
  setBriefs: (briefs) => set({ briefs }),
  addBrief: (brief) =>
    set((state) => ({
      briefs: [brief, ...state.briefs],
    })),
  updateBrief: (brief) =>
    set((state) => ({
      briefs: state.briefs.map((b) => (b.id === brief.id ? brief : b)),
      selectedBrief: state.selectedBrief?.id === brief.id ? brief : state.selectedBrief,
    })),
  removeBrief: (briefId) =>
    set((state) => ({
      briefs: state.briefs.filter((b) => b.id !== briefId),
      selectedBrief: state.selectedBrief?.id === briefId ? null : state.selectedBrief,
    })),
  setSelectedBrief: (brief) => set({ selectedBrief: brief }),
  setBriefsLoading: (loading) => set({ briefsLoading: loading }),

  // Articles Actions
  setArticles: (articles) => set({ articles }),
  addArticle: (article) =>
    set((state) => ({
      articles: [article, ...state.articles],
    })),
  updateArticle: (article) =>
    set((state) => ({
      articles: state.articles.map((a) => (a.id === article.id ? article : a)),
      selectedArticle: state.selectedArticle?.id === article.id ? article : state.selectedArticle,
    })),
  removeArticle: (articleId) =>
    set((state) => ({
      articles: state.articles.filter((a) => a.id !== articleId),
      selectedArticle: state.selectedArticle?.id === articleId ? null : state.selectedArticle,
    })),
  setSelectedArticle: (article) => set({ selectedArticle: article }),
  setArticleFilters: (filters) =>
    set((state) => ({
      articleFilters: { ...state.articleFilters, ...filters },
    })),
  clearArticleFilters: () => set({ articleFilters: { search: '' } }),
  setArticlesLoading: (loading) => set({ articlesLoading: loading }),
  setArticlesTotalCount: (count) => set({ articlesTotalCount: count }),

  // Calendar Actions
  setCalendarEntries: (entries) => set({ calendarEntries: entries }),
  addCalendarEntry: (entry) =>
    set((state) => ({
      calendarEntries: [...state.calendarEntries, entry],
    })),
  updateCalendarEntry: (entry) =>
    set((state) => ({
      calendarEntries: state.calendarEntries.map((e) => (e.id === entry.id ? entry : e)),
    })),
  removeCalendarEntry: (entryId) =>
    set((state) => ({
      calendarEntries: state.calendarEntries.filter((e) => e.id !== entryId),
    })),
  setCalendarMonth: (month) => set({ calendarMonth: month }),
  setCalendarLoading: (loading) => set({ calendarLoading: loading }),

  // Refresh Actions
  setRefreshTasks: (tasks) => set({ refreshTasks: tasks }),
  updateRefreshTask: (task) =>
    set((state) => ({
      refreshTasks: state.refreshTasks.map((t) => (t.id === task.id ? task : t)),
    })),
  removeRefreshTask: (taskId) =>
    set((state) => ({
      refreshTasks: state.refreshTasks.filter((t) => t.id !== taskId),
    })),
  setRefreshLoading: (loading) => set({ refreshLoading: loading }),

  // Stats Actions
  setContentStats: (stats) => set({ contentStats: stats }),

  // Generation Actions
  setGenerationTask: (taskId, progress, step) =>
    set({ generationTaskId: taskId, generationProgress: progress, generationStep: step }),
  setIsGenerating: (generating) => set({ isGenerating: generating }),
  clearGeneration: () =>
    set({ generationTaskId: null, generationProgress: 0, generationStep: '', isGenerating: false }),

  // UI Actions
  setSidebarOpen: (open) => set({ sidebarOpen: open }),
  setActiveTab: (tab) => set({ activeTab: tab }),

  // Reset
  reset: () => set(initialState),
}));

// ============================================
// Selectors
// ============================================

export const selectKeywords = (state: ContentState) => state.keywords;
export const selectSelectedKeywords = (state: ContentState) => state.selectedKeywords;
export const selectKeywordFilters = (state: ContentState) => state.keywordFilters;
export const selectClusters = (state: ContentState) => state.clusters;
export const selectSelectedCluster = (state: ContentState) => state.selectedCluster;
export const selectBriefs = (state: ContentState) => state.briefs;
export const selectSelectedBrief = (state: ContentState) => state.selectedBrief;
export const selectArticles = (state: ContentState) => state.articles;
export const selectSelectedArticle = (state: ContentState) => state.selectedArticle;
export const selectArticleFilters = (state: ContentState) => state.articleFilters;
export const selectCalendarEntries = (state: ContentState) => state.calendarEntries;
export const selectRefreshTasks = (state: ContentState) => state.refreshTasks;
export const selectContentStats = (state: ContentState) => state.contentStats;
export const selectIsGenerating = (state: ContentState) => state.isGenerating;
export const selectGenerationProgress = (state: ContentState) => ({
  taskId: state.generationTaskId,
  progress: state.generationProgress,
  step: state.generationStep,
});
