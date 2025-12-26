/**
 * SEO Engine Store - MOD-06 State Management
 */
import { create } from 'zustand';
import type {
  SeoHealth,
  SeoHealthHistory,
  SeoAudit,
  SeoIssue,
  SeoIssueSeverity,
  SeoIssueStatus,
  CoreWebVitals,
  IndexStatus,
  IndexState,
  GscConnection,
  GscPerformance,
  Ga4Connection,
  Ga4Traffic,
  CrawlResult,
  DeviceType,
} from '@/types/seo';

// ============================================
// Filters Types
// ============================================

export interface IssueFilters {
  search: string;
  severity?: SeoIssueSeverity;
  status?: SeoIssueStatus;
  category?: string;
  autoFixable?: boolean;
}

export interface IndexStatusFilters {
  search: string;
  state?: IndexState;
  isIndexed?: boolean;
}

export interface VitalsFilters {
  deviceType?: DeviceType;
  url?: string;
}

// ============================================
// Date Range Type
// ============================================

export interface DateRange {
  startDate: string;
  endDate: string;
}

// ============================================
// Store State Interface
// ============================================

interface SeoState {
  // Current Website Context
  currentWebsiteId: string | null;

  // Health Dashboard
  seoHealth: SeoHealth | null;
  healthHistory: SeoHealthHistory[];
  healthLoading: boolean;
  healthError: string | null;

  // Audits
  audits: SeoAudit[];
  currentAudit: SeoAudit | null;
  auditInProgress: boolean;
  auditsLoading: boolean;
  auditsTotalCount: number;

  // Issues
  issues: SeoIssue[];
  selectedIssues: string[];
  issueFilters: IssueFilters;
  issuesLoading: boolean;
  issuesTotalCount: number;
  selectedIssue: SeoIssue | null;

  // Core Web Vitals
  vitals: CoreWebVitals | null;
  vitalsHistory: CoreWebVitals[];
  vitalsFilters: VitalsFilters;
  vitalsLoading: boolean;

  // Index Status
  indexStatuses: IndexStatus[];
  indexStatusFilters: IndexStatusFilters;
  indexStatusLoading: boolean;
  indexStatusTotalCount: number;
  indexSummary: {
    totalPages: number;
    indexedPages: number;
    notIndexedPages: number;
    indexRate: number;
  } | null;

  // GSC Integration
  gscConnection: GscConnection | null;
  gscPerformance: GscPerformance | null;
  gscProperties: Array<{ siteUrl: string; permissionLevel: string; type: string }>;
  gscLoading: boolean;
  gscConnecting: boolean;
  gscDateRange: DateRange;

  // GA4 Integration
  ga4Connection: Ga4Connection | null;
  ga4Traffic: Ga4Traffic | null;
  ga4Properties: Array<{ propertyId: string; displayName: string; type: string }>;
  ga4Loading: boolean;
  ga4Connecting: boolean;
  ga4DateRange: DateRange;

  // Crawl Results
  crawlResults: CrawlResult[];
  crawlResultsLoading: boolean;

  // UI State
  activeTab: 'overview' | 'issues' | 'vitals' | 'indexing' | 'gsc' | 'ga4';
  issuePanelOpen: boolean;
  auditDrawerOpen: boolean;
}

interface SeoActions {
  // Website Context
  setCurrentWebsiteId: (websiteId: string | null) => void;

  // Health Actions
  setSeoHealth: (health: SeoHealth | null) => void;
  setHealthHistory: (history: SeoHealthHistory[]) => void;
  setHealthLoading: (loading: boolean) => void;
  setHealthError: (error: string | null) => void;

  // Audit Actions
  setAudits: (audits: SeoAudit[]) => void;
  addAudit: (audit: SeoAudit) => void;
  updateAudit: (audit: SeoAudit) => void;
  setCurrentAudit: (audit: SeoAudit | null) => void;
  setAuditInProgress: (inProgress: boolean) => void;
  setAuditsLoading: (loading: boolean) => void;
  setAuditsTotalCount: (count: number) => void;

  // Issues Actions
  setIssues: (issues: SeoIssue[]) => void;
  addIssues: (issues: SeoIssue[]) => void;
  updateIssue: (issue: SeoIssue) => void;
  removeIssue: (issueId: string) => void;
  setSelectedIssues: (ids: string[]) => void;
  toggleIssueSelection: (id: string) => void;
  selectAllIssues: () => void;
  clearIssueSelection: () => void;
  setIssueFilters: (filters: Partial<IssueFilters>) => void;
  clearIssueFilters: () => void;
  setIssuesLoading: (loading: boolean) => void;
  setIssuesTotalCount: (count: number) => void;
  setSelectedIssue: (issue: SeoIssue | null) => void;

  // Vitals Actions
  setVitals: (vitals: CoreWebVitals | null) => void;
  setVitalsHistory: (history: CoreWebVitals[]) => void;
  setVitalsFilters: (filters: Partial<VitalsFilters>) => void;
  clearVitalsFilters: () => void;
  setVitalsLoading: (loading: boolean) => void;

  // Index Status Actions
  setIndexStatuses: (statuses: IndexStatus[]) => void;
  updateIndexStatus: (status: IndexStatus) => void;
  setIndexStatusFilters: (filters: Partial<IndexStatusFilters>) => void;
  clearIndexStatusFilters: () => void;
  setIndexStatusLoading: (loading: boolean) => void;
  setIndexStatusTotalCount: (count: number) => void;
  setIndexSummary: (summary: SeoState['indexSummary']) => void;

  // GSC Actions
  setGscConnection: (connection: GscConnection | null) => void;
  setGscPerformance: (performance: GscPerformance | null) => void;
  setGscProperties: (properties: SeoState['gscProperties']) => void;
  setGscLoading: (loading: boolean) => void;
  setGscConnecting: (connecting: boolean) => void;
  setGscDateRange: (range: DateRange) => void;

  // GA4 Actions
  setGa4Connection: (connection: Ga4Connection | null) => void;
  setGa4Traffic: (traffic: Ga4Traffic | null) => void;
  setGa4Properties: (properties: SeoState['ga4Properties']) => void;
  setGa4Loading: (loading: boolean) => void;
  setGa4Connecting: (connecting: boolean) => void;
  setGa4DateRange: (range: DateRange) => void;

  // Crawl Results Actions
  setCrawlResults: (results: CrawlResult[]) => void;
  setCrawlResultsLoading: (loading: boolean) => void;

  // UI Actions
  setActiveTab: (tab: SeoState['activeTab']) => void;
  setIssuePanelOpen: (open: boolean) => void;
  setAuditDrawerOpen: (open: boolean) => void;

  // Reset
  reset: () => void;
  resetForWebsite: () => void;
}

// ============================================
// Initial State
// ============================================

const getDefaultDateRange = (): DateRange => {
  const endDate = new Date();
  const startDate = new Date();
  startDate.setDate(startDate.getDate() - 28); // Last 28 days
  return {
    startDate: startDate.toISOString().split('T')[0],
    endDate: endDate.toISOString().split('T')[0],
  };
};

const initialState: SeoState = {
  currentWebsiteId: null,

  seoHealth: null,
  healthHistory: [],
  healthLoading: false,
  healthError: null,

  audits: [],
  currentAudit: null,
  auditInProgress: false,
  auditsLoading: false,
  auditsTotalCount: 0,

  issues: [],
  selectedIssues: [],
  issueFilters: { search: '' },
  issuesLoading: false,
  issuesTotalCount: 0,
  selectedIssue: null,

  vitals: null,
  vitalsHistory: [],
  vitalsFilters: {},
  vitalsLoading: false,

  indexStatuses: [],
  indexStatusFilters: { search: '' },
  indexStatusLoading: false,
  indexStatusTotalCount: 0,
  indexSummary: null,

  gscConnection: null,
  gscPerformance: null,
  gscProperties: [],
  gscLoading: false,
  gscConnecting: false,
  gscDateRange: getDefaultDateRange(),

  ga4Connection: null,
  ga4Traffic: null,
  ga4Properties: [],
  ga4Loading: false,
  ga4Connecting: false,
  ga4DateRange: getDefaultDateRange(),

  crawlResults: [],
  crawlResultsLoading: false,

  activeTab: 'overview',
  issuePanelOpen: false,
  auditDrawerOpen: false,
};

// ============================================
// Store Implementation
// ============================================

export const useSeoStore = create<SeoState & SeoActions>((set, get) => ({
  ...initialState,

  // Website Context
  setCurrentWebsiteId: (websiteId) => set({ currentWebsiteId: websiteId }),

  // Health Actions
  setSeoHealth: (health) => set({ seoHealth: health }),
  setHealthHistory: (history) => set({ healthHistory: history }),
  setHealthLoading: (loading) => set({ healthLoading: loading }),
  setHealthError: (error) => set({ healthError: error }),

  // Audit Actions
  setAudits: (audits) => set({ audits }),
  addAudit: (audit) =>
    set((state) => ({
      audits: [audit, ...state.audits],
    })),
  updateAudit: (audit) =>
    set((state) => ({
      audits: state.audits.map((a) => (a.id === audit.id ? audit : a)),
      currentAudit: state.currentAudit?.id === audit.id ? audit : state.currentAudit,
    })),
  setCurrentAudit: (audit) => set({ currentAudit: audit }),
  setAuditInProgress: (inProgress) => set({ auditInProgress: inProgress }),
  setAuditsLoading: (loading) => set({ auditsLoading: loading }),
  setAuditsTotalCount: (count) => set({ auditsTotalCount: count }),

  // Issues Actions
  setIssues: (issues) => set({ issues }),
  addIssues: (issues) =>
    set((state) => ({
      issues: [
        ...state.issues,
        ...issues.filter((i) => !state.issues.find((ei) => ei.id === i.id)),
      ],
    })),
  updateIssue: (issue) =>
    set((state) => ({
      issues: state.issues.map((i) => (i.id === issue.id ? issue : i)),
      selectedIssue: state.selectedIssue?.id === issue.id ? issue : state.selectedIssue,
    })),
  removeIssue: (issueId) =>
    set((state) => ({
      issues: state.issues.filter((i) => i.id !== issueId),
      selectedIssues: state.selectedIssues.filter((id) => id !== issueId),
      selectedIssue: state.selectedIssue?.id === issueId ? null : state.selectedIssue,
    })),
  setSelectedIssues: (ids) => set({ selectedIssues: ids }),
  toggleIssueSelection: (id) =>
    set((state) => ({
      selectedIssues: state.selectedIssues.includes(id)
        ? state.selectedIssues.filter((i) => i !== id)
        : [...state.selectedIssues, id],
    })),
  selectAllIssues: () =>
    set((state) => ({
      selectedIssues: state.issues.map((i) => i.id),
    })),
  clearIssueSelection: () => set({ selectedIssues: [] }),
  setIssueFilters: (filters) =>
    set((state) => ({
      issueFilters: { ...state.issueFilters, ...filters },
    })),
  clearIssueFilters: () => set({ issueFilters: { search: '' } }),
  setIssuesLoading: (loading) => set({ issuesLoading: loading }),
  setIssuesTotalCount: (count) => set({ issuesTotalCount: count }),
  setSelectedIssue: (issue) => set({ selectedIssue: issue, issuePanelOpen: issue !== null }),

  // Vitals Actions
  setVitals: (vitals) => set({ vitals }),
  setVitalsHistory: (history) => set({ vitalsHistory: history }),
  setVitalsFilters: (filters) =>
    set((state) => ({
      vitalsFilters: { ...state.vitalsFilters, ...filters },
    })),
  clearVitalsFilters: () => set({ vitalsFilters: {} }),
  setVitalsLoading: (loading) => set({ vitalsLoading: loading }),

  // Index Status Actions
  setIndexStatuses: (statuses) => set({ indexStatuses: statuses }),
  updateIndexStatus: (status) =>
    set((state) => ({
      indexStatuses: state.indexStatuses.map((s) => (s.id === status.id ? status : s)),
    })),
  setIndexStatusFilters: (filters) =>
    set((state) => ({
      indexStatusFilters: { ...state.indexStatusFilters, ...filters },
    })),
  clearIndexStatusFilters: () => set({ indexStatusFilters: { search: '' } }),
  setIndexStatusLoading: (loading) => set({ indexStatusLoading: loading }),
  setIndexStatusTotalCount: (count) => set({ indexStatusTotalCount: count }),
  setIndexSummary: (summary) => set({ indexSummary: summary }),

  // GSC Actions
  setGscConnection: (connection) => set({ gscConnection: connection }),
  setGscPerformance: (performance) => set({ gscPerformance: performance }),
  setGscProperties: (properties) => set({ gscProperties: properties }),
  setGscLoading: (loading) => set({ gscLoading: loading }),
  setGscConnecting: (connecting) => set({ gscConnecting: connecting }),
  setGscDateRange: (range) => set({ gscDateRange: range }),

  // GA4 Actions
  setGa4Connection: (connection) => set({ ga4Connection: connection }),
  setGa4Traffic: (traffic) => set({ ga4Traffic: traffic }),
  setGa4Properties: (properties) => set({ ga4Properties: properties }),
  setGa4Loading: (loading) => set({ ga4Loading: loading }),
  setGa4Connecting: (connecting) => set({ ga4Connecting: connecting }),
  setGa4DateRange: (range) => set({ ga4DateRange: range }),

  // Crawl Results Actions
  setCrawlResults: (results) => set({ crawlResults: results }),
  setCrawlResultsLoading: (loading) => set({ crawlResultsLoading: loading }),

  // UI Actions
  setActiveTab: (tab) => set({ activeTab: tab }),
  setIssuePanelOpen: (open) => set({ issuePanelOpen: open }),
  setAuditDrawerOpen: (open) => set({ auditDrawerOpen: open }),

  // Reset
  reset: () => set(initialState),
  resetForWebsite: () =>
    set({
      seoHealth: null,
      healthHistory: [],
      healthError: null,
      audits: [],
      currentAudit: null,
      auditInProgress: false,
      issues: [],
      selectedIssues: [],
      issueFilters: { search: '' },
      selectedIssue: null,
      vitals: null,
      vitalsHistory: [],
      vitalsFilters: {},
      indexStatuses: [],
      indexStatusFilters: { search: '' },
      indexSummary: null,
      gscConnection: null,
      gscPerformance: null,
      gscProperties: [],
      ga4Connection: null,
      ga4Traffic: null,
      ga4Properties: [],
      crawlResults: [],
    }),
}));

// ============================================
// Selectors
// ============================================

// Health Selectors
export const selectSeoHealth = (state: SeoState) => state.seoHealth;
export const selectHealthHistory = (state: SeoState) => state.healthHistory;
export const selectHealthLoading = (state: SeoState) => state.healthLoading;

// Audit Selectors
export const selectAudits = (state: SeoState) => state.audits;
export const selectCurrentAudit = (state: SeoState) => state.currentAudit;
export const selectAuditInProgress = (state: SeoState) => state.auditInProgress;

// Issue Selectors
export const selectIssues = (state: SeoState) => state.issues;
export const selectSelectedIssues = (state: SeoState) => state.selectedIssues;
export const selectIssueFilters = (state: SeoState) => state.issueFilters;
export const selectSelectedIssue = (state: SeoState) => state.selectedIssue;

// Derived Issue Selectors
export const selectCriticalIssues = (state: SeoState) =>
  state.issues.filter((i) => i.severity === 'CRITICAL' && i.status === 'OPEN');
export const selectOpenIssuesCount = (state: SeoState) =>
  state.issues.filter((i) => i.status === 'OPEN').length;
export const selectAutoFixableIssues = (state: SeoState) =>
  state.issues.filter((i) => i.autoFixable && i.status === 'OPEN');

// Vitals Selectors
export const selectVitals = (state: SeoState) => state.vitals;
export const selectVitalsHistory = (state: SeoState) => state.vitalsHistory;
export const selectVitalsFilters = (state: SeoState) => state.vitalsFilters;

// Index Status Selectors
export const selectIndexStatuses = (state: SeoState) => state.indexStatuses;
export const selectIndexSummary = (state: SeoState) => state.indexSummary;
export const selectIndexStatusFilters = (state: SeoState) => state.indexStatusFilters;

// GSC Selectors
export const selectGscConnection = (state: SeoState) => state.gscConnection;
export const selectGscPerformance = (state: SeoState) => state.gscPerformance;
export const selectGscDateRange = (state: SeoState) => state.gscDateRange;
export const selectIsGscConnected = (state: SeoState) => state.gscConnection?.isConnected ?? false;

// GA4 Selectors
export const selectGa4Connection = (state: SeoState) => state.ga4Connection;
export const selectGa4Traffic = (state: SeoState) => state.ga4Traffic;
export const selectGa4DateRange = (state: SeoState) => state.ga4DateRange;
export const selectIsGa4Connected = (state: SeoState) => state.ga4Connection?.isConnected ?? false;

// UI Selectors
export const selectActiveTab = (state: SeoState) => state.activeTab;
export const selectIssuePanelOpen = (state: SeoState) => state.issuePanelOpen;
export const selectAuditDrawerOpen = (state: SeoState) => state.auditDrawerOpen;

// Computed Selectors
export const selectOverallScore = (state: SeoState) => state.seoHealth?.overallScore ?? null;
export const selectScoreChange = (state: SeoState) => state.seoHealth?.overallScoreChange ?? null;
export const selectIssueSeverityCounts = (state: SeoState) => {
  const issues = state.issues.filter((i) => i.status === 'OPEN');
  return {
    critical: issues.filter((i) => i.severity === 'CRITICAL').length,
    high: issues.filter((i) => i.severity === 'HIGH').length,
    medium: issues.filter((i) => i.severity === 'MEDIUM').length,
    low: issues.filter((i) => i.severity === 'LOW').length,
  };
};
