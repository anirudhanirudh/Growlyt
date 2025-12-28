/**
 * CRO Store - Global state for CRO module
 */
import { create } from 'zustand';
import { persist } from 'zustand/middleware';

export type CroTab = 'overview' | 'experiments' | 'heatmaps' | 'sessions' | 'personalization' | 'forms' | 'recommendations';

interface CroState {
  // Current active tab
  activeTab: CroTab;
  setActiveTab: (tab: CroTab) => void;

  // Selected website for CRO
  selectedWebsiteId: string | null;
  setSelectedWebsiteId: (websiteId: string | null) => void;

  // Experiment builder modal
  isExperimentBuilderOpen: boolean;
  setExperimentBuilderOpen: (open: boolean) => void;

  // Personalization rule modal
  isRuleEditorOpen: boolean;
  setRuleEditorOpen: (open: boolean) => void;
  editingRuleId: string | null;
  setEditingRuleId: (ruleId: string | null) => void;

  // Session player modal
  isSessionPlayerOpen: boolean;
  setSessionPlayerOpen: (open: boolean) => void;
  playingSessionId: string | null;
  setPlayingSessionId: (sessionId: string | null) => void;

  // Heatmap viewer settings
  heatmapSettings: {
    type: 'CLICK' | 'SCROLL' | 'MOVE' | 'ATTENTION';
    device: 'DESKTOP' | 'TABLET' | 'MOBILE';
    pageUrl: string;
  };
  setHeatmapSettings: (settings: Partial<CroState['heatmapSettings']>) => void;

  // Form analytics settings
  formAnalyticsSettings: {
    dateRange: { start: string; end: string };
    selectedFormId: string | null;
  };
  setFormAnalyticsSettings: (settings: Partial<CroState['formAnalyticsSettings']>) => void;

  // Session filter settings
  sessionFilters: {
    minDuration?: number;
    maxDuration?: number;
    minFrustration?: number;
    hasConversion?: boolean;
    deviceType?: 'DESKTOP' | 'TABLET' | 'MOBILE';
    isStarred?: boolean;
  };
  setSessionFilters: (filters: Partial<CroState['sessionFilters']>) => void;
  clearSessionFilters: () => void;

  // Experiment filter settings
  experimentFilters: {
    status?: 'DRAFT' | 'RUNNING' | 'PAUSED' | 'COMPLETED' | 'ARCHIVED';
  };
  setExperimentFilters: (filters: Partial<CroState['experimentFilters']>) => void;
  clearExperimentFilters: () => void;
}

// Get date range for last 30 days
function getDefaultDateRange() {
  const end = new Date();
  const start = new Date();
  start.setDate(start.getDate() - 30);
  return {
    start: start.toISOString().split('T')[0],
    end: end.toISOString().split('T')[0],
  };
}

export const useCroStore = create<CroState>()(
  persist(
    (set) => ({
      // Tab management
      activeTab: 'overview',
      setActiveTab: (tab) => set({ activeTab: tab }),

      // Website selection
      selectedWebsiteId: null,
      setSelectedWebsiteId: (websiteId) => set({ selectedWebsiteId: websiteId }),

      // Experiment builder
      isExperimentBuilderOpen: false,
      setExperimentBuilderOpen: (open) => set({ isExperimentBuilderOpen: open }),

      // Rule editor
      isRuleEditorOpen: false,
      setRuleEditorOpen: (open) => set({ isRuleEditorOpen: open }),
      editingRuleId: null,
      setEditingRuleId: (ruleId) => set({ editingRuleId: ruleId }),

      // Session player
      isSessionPlayerOpen: false,
      setSessionPlayerOpen: (open) => set({ isSessionPlayerOpen: open }),
      playingSessionId: null,
      setPlayingSessionId: (sessionId) => set({ playingSessionId: sessionId }),

      // Heatmap settings
      heatmapSettings: {
        type: 'CLICK',
        device: 'DESKTOP',
        pageUrl: '',
      },
      setHeatmapSettings: (settings) =>
        set((state) => ({
          heatmapSettings: { ...state.heatmapSettings, ...settings },
        })),

      // Form analytics settings
      formAnalyticsSettings: {
        dateRange: getDefaultDateRange(),
        selectedFormId: null,
      },
      setFormAnalyticsSettings: (settings) =>
        set((state) => ({
          formAnalyticsSettings: { ...state.formAnalyticsSettings, ...settings },
        })),

      // Session filters
      sessionFilters: {},
      setSessionFilters: (filters) =>
        set((state) => ({
          sessionFilters: { ...state.sessionFilters, ...filters },
        })),
      clearSessionFilters: () => set({ sessionFilters: {} }),

      // Experiment filters
      experimentFilters: {},
      setExperimentFilters: (filters) =>
        set((state) => ({
          experimentFilters: { ...state.experimentFilters, ...filters },
        })),
      clearExperimentFilters: () => set({ experimentFilters: {} }),
    }),
    {
      name: 'growlyt-cro-storage',
      partialize: (state) => ({
        selectedWebsiteId: state.selectedWebsiteId,
        heatmapSettings: state.heatmapSettings,
        formAnalyticsSettings: state.formAnalyticsSettings,
      }),
    }
  )
);
