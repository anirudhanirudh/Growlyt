/**
 * Competitor Intelligence Store - MOD-08
 */
import { create } from 'zustand';
import { devtools } from 'zustand/middleware';
import type {
  Competitor,
  CompetitorDashboard,
  MarketPosition,
  ContentGap,
  StrategyRecommendation,
  OvertakePlan,
  AlertHistory,
  CompetitorComparison,
} from '@/types/competitor';

// ============================================
// Store Types
// ============================================

interface CompetitorState {
  // Selected competitor
  selectedCompetitor: Competitor | null;
  setSelectedCompetitor: (competitor: Competitor | null) => void;

  // Dashboard data
  dashboard: CompetitorDashboard | null;
  dashboardLoading: boolean;
  dashboardError: string | null;
  setDashboard: (data: CompetitorDashboard | null) => void;
  setDashboardLoading: (loading: boolean) => void;
  setDashboardError: (error: string | null) => void;

  // Market position
  marketPosition: MarketPosition | null;
  setMarketPosition: (position: MarketPosition | null) => void;

  // Active comparison
  activeComparison: CompetitorComparison | null;
  setActiveComparison: (comparison: CompetitorComparison | null) => void;

  // Content gaps
  selectedContentGaps: ContentGap[];
  setSelectedContentGaps: (gaps: ContentGap[]) => void;
  toggleContentGapSelection: (gap: ContentGap) => void;
  clearContentGapSelection: () => void;

  // Recommendations
  selectedRecommendations: StrategyRecommendation[];
  setSelectedRecommendations: (recs: StrategyRecommendation[]) => void;
  toggleRecommendationSelection: (rec: StrategyRecommendation) => void;
  clearRecommendationSelection: () => void;

  // Overtake plan
  activeOvertakePlan: OvertakePlan | null;
  setActiveOvertakePlan: (plan: OvertakePlan | null) => void;

  // Unread alerts
  unreadAlertCount: number;
  setUnreadAlertCount: (count: number) => void;
  recentAlerts: AlertHistory[];
  setRecentAlerts: (alerts: AlertHistory[]) => void;

  // UI State
  isAddCompetitorModalOpen: boolean;
  setAddCompetitorModalOpen: (open: boolean) => void;
  isCompetitorProfileOpen: boolean;
  setCompetitorProfileOpen: (open: boolean) => void;
  activeTab: 'overview' | 'content-gaps' | 'recommendations' | 'market-position' | 'overtake' | 'alerts';
  setActiveTab: (tab: 'overview' | 'content-gaps' | 'recommendations' | 'market-position' | 'overtake' | 'alerts') => void;

  // Filters
  competitorFilters: {
    status?: string;
    search?: string;
    sortBy?: string;
    sortOrder?: 'asc' | 'desc';
  };
  setCompetitorFilters: (filters: Partial<CompetitorState['competitorFilters']>) => void;

  contentGapFilters: {
    status?: string;
    minOpportunityScore?: number;
    sortBy?: string;
    sortOrder?: 'asc' | 'desc';
  };
  setContentGapFilters: (filters: Partial<CompetitorState['contentGapFilters']>) => void;

  recommendationFilters: {
    type?: string;
    status?: string;
    impact?: string;
    sortBy?: string;
    sortOrder?: 'asc' | 'desc';
  };
  setRecommendationFilters: (filters: Partial<CompetitorState['recommendationFilters']>) => void;

  // Reset
  reset: () => void;
}

// ============================================
// Initial State
// ============================================

const initialState = {
  selectedCompetitor: null,
  dashboard: null,
  dashboardLoading: false,
  dashboardError: null,
  marketPosition: null,
  activeComparison: null,
  selectedContentGaps: [],
  selectedRecommendations: [],
  activeOvertakePlan: null,
  unreadAlertCount: 0,
  recentAlerts: [],
  isAddCompetitorModalOpen: false,
  isCompetitorProfileOpen: false,
  activeTab: 'overview' as const,
  competitorFilters: {},
  contentGapFilters: {},
  recommendationFilters: {},
};

// ============================================
// Store
// ============================================

export const useCompetitorStore = create<CompetitorState>()(
  devtools(
    (set) => ({
      ...initialState,

      // Selected competitor
      setSelectedCompetitor: (competitor) => set({ selectedCompetitor: competitor }),

      // Dashboard
      setDashboard: (data) => set({ dashboard: data }),
      setDashboardLoading: (loading) => set({ dashboardLoading: loading }),
      setDashboardError: (error) => set({ dashboardError: error }),

      // Market position
      setMarketPosition: (position) => set({ marketPosition: position }),

      // Active comparison
      setActiveComparison: (comparison) => set({ activeComparison: comparison }),

      // Content gaps
      setSelectedContentGaps: (gaps) => set({ selectedContentGaps: gaps }),
      toggleContentGapSelection: (gap) =>
        set((state) => {
          const exists = state.selectedContentGaps.find((g) => g.id === gap.id);
          if (exists) {
            return {
              selectedContentGaps: state.selectedContentGaps.filter((g) => g.id !== gap.id),
            };
          }
          return { selectedContentGaps: [...state.selectedContentGaps, gap] };
        }),
      clearContentGapSelection: () => set({ selectedContentGaps: [] }),

      // Recommendations
      setSelectedRecommendations: (recs) => set({ selectedRecommendations: recs }),
      toggleRecommendationSelection: (rec) =>
        set((state) => {
          const exists = state.selectedRecommendations.find((r) => r.id === rec.id);
          if (exists) {
            return {
              selectedRecommendations: state.selectedRecommendations.filter(
                (r) => r.id !== rec.id
              ),
            };
          }
          return { selectedRecommendations: [...state.selectedRecommendations, rec] };
        }),
      clearRecommendationSelection: () => set({ selectedRecommendations: [] }),

      // Overtake plan
      setActiveOvertakePlan: (plan) => set({ activeOvertakePlan: plan }),

      // Alerts
      setUnreadAlertCount: (count) => set({ unreadAlertCount: count }),
      setRecentAlerts: (alerts) => set({ recentAlerts: alerts }),

      // UI State
      setAddCompetitorModalOpen: (open) => set({ isAddCompetitorModalOpen: open }),
      setCompetitorProfileOpen: (open) => set({ isCompetitorProfileOpen: open }),
      setActiveTab: (tab) => set({ activeTab: tab }),

      // Filters
      setCompetitorFilters: (filters) =>
        set((state) => ({
          competitorFilters: { ...state.competitorFilters, ...filters },
        })),
      setContentGapFilters: (filters) =>
        set((state) => ({
          contentGapFilters: { ...state.contentGapFilters, ...filters },
        })),
      setRecommendationFilters: (filters) =>
        set((state) => ({
          recommendationFilters: { ...state.recommendationFilters, ...filters },
        })),

      // Reset
      reset: () => set(initialState),
    }),
    { name: 'competitor-store' }
  )
);
