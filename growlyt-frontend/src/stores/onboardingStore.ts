import { create } from 'zustand';
import { persist, createJSONStorage } from 'zustand/middleware';
import type {
  BusinessProfile,
  GenerationTask,
  Industry,
  MarketingAudit,
  OnboardingProgress,
  OnboardingStepType,
  RoiProjection,
  TargetPersona,
} from '@/types/onboarding';

interface OnboardingState {
  // Progress tracking
  progress: OnboardingProgress | null;
  isLoading: boolean;
  error: string | null;

  // Business profile
  businessProfile: BusinessProfile | null;
  isProfileLoading: boolean;

  // AI Generation
  generationTask: GenerationTask | null;
  isGenerating: boolean;

  // Personas
  personas: TargetPersona[];
  isPersonasLoading: boolean;

  // Industries
  industries: Industry[];
  isIndustriesLoading: boolean;

  // Marketing Audit
  currentAudit: MarketingAudit | null;
  audits: MarketingAudit[];
  isAuditLoading: boolean;

  // ROI
  roiProjection: RoiProjection | null;
  isRoiLoading: boolean;

  // Wizard navigation state
  canGoNext: boolean;
  canGoBack: boolean;

  // Actions - Progress
  setProgress: (progress: OnboardingProgress | null) => void;
  setLoading: (loading: boolean) => void;
  setError: (error: string | null) => void;

  // Actions - Business Profile
  setBusinessProfile: (profile: BusinessProfile | null) => void;
  setProfileLoading: (loading: boolean) => void;

  // Actions - Generation
  setGenerationTask: (task: GenerationTask | null) => void;
  setGenerating: (generating: boolean) => void;

  // Actions - Personas
  setPersonas: (personas: TargetPersona[]) => void;
  addPersona: (persona: TargetPersona) => void;
  updatePersona: (id: string, updates: Partial<TargetPersona>) => void;
  removePersona: (id: string) => void;
  setPersonasLoading: (loading: boolean) => void;

  // Actions - Industries
  setIndustries: (industries: Industry[]) => void;
  setIndustriesLoading: (loading: boolean) => void;

  // Actions - Audit
  setCurrentAudit: (audit: MarketingAudit | null) => void;
  setAudits: (audits: MarketingAudit[]) => void;
  setAuditLoading: (loading: boolean) => void;

  // Actions - ROI
  setRoiProjection: (projection: RoiProjection | null) => void;
  setRoiLoading: (loading: boolean) => void;

  // Actions - Navigation
  setCanGoNext: (canGo: boolean) => void;
  setCanGoBack: (canGo: boolean) => void;

  // Computed helpers
  getCurrentStep: () => OnboardingStepType | null;
  getCompletionPercentage: () => number;
  isStepCompleted: (step: OnboardingStepType) => boolean;
  isStepSkipped: (step: OnboardingStepType) => boolean;

  // Reset
  reset: () => void;
}

const initialState = {
  progress: null,
  isLoading: false,
  error: null,
  businessProfile: null,
  isProfileLoading: false,
  generationTask: null,
  isGenerating: false,
  personas: [],
  isPersonasLoading: false,
  industries: [],
  isIndustriesLoading: false,
  currentAudit: null,
  audits: [],
  isAuditLoading: false,
  roiProjection: null,
  isRoiLoading: false,
  canGoNext: false,
  canGoBack: false,
};

export const useOnboardingStore = create<OnboardingState>()(
  persist(
    (set, get) => ({
      ...initialState,

      // Actions - Progress
      setProgress: (progress) =>
        set({
          progress,
          canGoBack: progress ? progress.currentStepNumber > 1 : false,
        }),

      setLoading: (isLoading) => set({ isLoading }),

      setError: (error) => set({ error }),

      // Actions - Business Profile
      setBusinessProfile: (businessProfile) => set({ businessProfile }),

      setProfileLoading: (isProfileLoading) => set({ isProfileLoading }),

      // Actions - Generation
      setGenerationTask: (generationTask) => set({ generationTask }),

      setGenerating: (isGenerating) => set({ isGenerating }),

      // Actions - Personas
      setPersonas: (personas) => set({ personas }),

      addPersona: (persona) =>
        set((state) => ({
          personas: [...state.personas, persona],
        })),

      updatePersona: (id, updates) =>
        set((state) => ({
          personas: state.personas.map((p) => (p.id === id ? { ...p, ...updates } : p)),
        })),

      removePersona: (id) =>
        set((state) => ({
          personas: state.personas.filter((p) => p.id !== id),
        })),

      setPersonasLoading: (isPersonasLoading) => set({ isPersonasLoading }),

      // Actions - Industries
      setIndustries: (industries) => set({ industries }),

      setIndustriesLoading: (isIndustriesLoading) => set({ isIndustriesLoading }),

      // Actions - Audit
      setCurrentAudit: (currentAudit) => set({ currentAudit }),

      setAudits: (audits) => set({ audits }),

      setAuditLoading: (isAuditLoading) => set({ isAuditLoading }),

      // Actions - ROI
      setRoiProjection: (roiProjection) => set({ roiProjection }),

      setRoiLoading: (isRoiLoading) => set({ isRoiLoading }),

      // Actions - Navigation
      setCanGoNext: (canGoNext) => set({ canGoNext }),

      setCanGoBack: (canGoBack) => set({ canGoBack }),

      // Computed helpers
      getCurrentStep: () => {
        const { progress } = get();
        return progress?.currentStep || null;
      },

      getCompletionPercentage: () => {
        const { progress } = get();
        return progress?.completionPercentage || 0;
      },

      isStepCompleted: (step) => {
        const { progress } = get();
        return progress?.completedSteps?.includes(step) || false;
      },

      isStepSkipped: (step) => {
        const { progress } = get();
        return progress?.skippedSteps?.includes(step) || false;
      },

      // Reset
      reset: () => set(initialState),
    }),
    {
      name: 'growlyt-onboarding-storage',
      storage: createJSONStorage(() => sessionStorage),
      partialize: (state) => ({
        progress: state.progress,
        businessProfile: state.businessProfile,
        personas: state.personas,
        roiProjection: state.roiProjection,
      }),
    }
  )
);

// Selectors
export const selectProgress = (state: OnboardingState) => state.progress;
export const selectCurrentStep = (state: OnboardingState) => state.progress?.currentStep;
export const selectBusinessProfile = (state: OnboardingState) => state.businessProfile;
export const selectPersonas = (state: OnboardingState) => state.personas;
export const selectIndustries = (state: OnboardingState) => state.industries;
export const selectCurrentAudit = (state: OnboardingState) => state.currentAudit;
export const selectRoiProjection = (state: OnboardingState) => state.roiProjection;
export const selectIsLoading = (state: OnboardingState) => state.isLoading;
export const selectError = (state: OnboardingState) => state.error;
export const selectCompletionPercentage = (state: OnboardingState) =>
  state.progress?.completionPercentage || 0;
export const selectIsOnboardingComplete = (state: OnboardingState) =>
  state.progress?.completed || false;
