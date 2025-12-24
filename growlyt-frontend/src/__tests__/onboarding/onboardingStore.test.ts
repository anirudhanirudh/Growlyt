import { describe, it, expect, beforeEach } from 'vitest';
import { useOnboardingStore } from '@/stores/onboardingStore';
import type {
  BusinessProfile,
  TargetPersona,
  OnboardingProgress,
  MarketingAudit,
  RoiProjection,
  Industry,
} from '@/types/onboarding';

// ============================================================================
// Mock Data Helpers
// ============================================================================

const createMockProgress = (overrides?: Partial<OnboardingProgress>): OnboardingProgress => ({
  id: 'progress-123',
  organizationId: 'org-123',
  currentStep: 'WELCOME',
  currentStepNumber: 1,
  totalSteps: 8,
  steps: [
    { step: 'WELCOME', stepNumber: 1, name: 'Welcome', description: '', status: 'current', optional: false, canNavigate: true },
    { step: 'BUSINESS_INFO', stepNumber: 2, name: 'Business Info', description: '', status: 'pending', optional: false, canNavigate: false },
  ],
  completedSteps: [],
  skippedSteps: [],
  remainingSteps: ['BUSINESS_INFO', 'BUSINESS_PROFILE', 'PERSONAS', 'AUDIT', 'ROI', 'GOALS', 'COMPLETE'],
  stepData: {},
  completionPercentage: 0,
  completed: false,
  createdAt: new Date().toISOString(),
  updatedAt: new Date().toISOString(),
  ...overrides,
});

const createMockBusinessProfile = (overrides?: Partial<BusinessProfile>): BusinessProfile => ({
  id: 'profile-123',
  organizationId: 'org-123',
  businessName: 'Test Business',
  businessDescription: 'A test business description',
  industry: {
    id: 'ind-123',
    name: 'Professional Services',
    slug: 'professional-services',
  },
  niche: 'Consulting',
  businessModel: 'B2B',
  companyStage: 'GROWTH',
  headquartersCity: 'Austin',
  headquartersCountry: 'USA',
  serviceAreas: ['Austin', 'Texas'],
  isLocalBusiness: true,
  valueProposition: 'We help businesses grow',
  uniqueSellingPoints: ['Expert team', 'Fast results'],
  brandVoice: {
    tone: 'Professional',
    personality: 'Knowledgeable',
    adjectives: ['trusted', 'innovative'],
  },
  status: 'ACTIVE',
  onboardingCompleted: false,
  createdAt: new Date().toISOString(),
  updatedAt: new Date().toISOString(),
  ...overrides,
});

const createMockPersona = (overrides?: Partial<TargetPersona>): TargetPersona => ({
  id: 'persona-123',
  businessProfileId: 'profile-123',
  name: 'Startup Sam',
  roleTitle: 'Founder/CEO',
  ageRange: '25-40',
  gender: 'All',
  goals: ['Scale business', 'Reduce costs'],
  painPoints: ['Lack of time', 'Limited budget'],
  motivations: ['Growth', 'Success'],
  searchTerms: ['startup accounting', 'business consulting'],
  priority: 1,
  isActive: true,
  aiGenerated: true,
  createdAt: new Date().toISOString(),
  updatedAt: new Date().toISOString(),
  ...overrides,
});

const createMockAudit = (overrides?: Partial<MarketingAudit>): MarketingAudit => ({
  id: 'audit-123',
  organizationId: 'org-123',
  auditUrl: 'https://example.com',
  auditType: 'FULL',
  status: 'COMPLETED',
  overallScore: 72,
  scores: {
    seo: 68,
    content: 75,
    technical: 80,
    mobile: 85,
    performance: 70,
    ux: 65,
    conversion: 60,
    social: 55,
    localSeo: 72,
  },
  recommendations: [],
  quickWins: [],
  pagesAnalyzed: 10,
  createdAt: new Date().toISOString(),
  ...overrides,
});

const createMockRoiProjection = (overrides?: Partial<RoiProjection>): RoiProjection => ({
  id: 'roi-123',
  organizationId: 'org-123',
  inputs: {
    currentMonthlySpend: 5000,
    currentMonthlyTraffic: 2000,
    currentMonthlyLeads: 20,
    currentConversionRate: 0.01,
    averageCustomerValue: 5000,
  },
  industryBenchmarks: {
    avgConversionRate: 0.025,
    avgTrafficGrowth: 0.15,
    avgLeadGrowth: 0.20,
    growlytAvgImprovement: 0.35,
  },
  projections: {
    month3: { traffic: 2600, trafficGrowth: 0.30, leads: 32, leadGrowth: 0.60, estimatedRevenue: 160000, revenueGrowth: 0.60 },
    month6: { traffic: 3800, trafficGrowth: 0.90, leads: 57, leadGrowth: 1.85, estimatedRevenue: 285000, revenueGrowth: 1.85 },
    month12: { traffic: 6000, trafficGrowth: 2.00, leads: 120, leadGrowth: 5.00, estimatedRevenue: 600000, revenueGrowth: 5.00 },
  },
  costComparison: {
    agencies: {
      totalMonthly: { low: 14000, high: 45000 },
    },
    growlyt: {
      plan: 'GROWTH',
      monthlyPrice: 297,
      annualPrice: 2970,
    },
    savings: {
      monthlyLow: 13703,
      monthlyHigh: 44703,
      annualLow: 164436,
      annualHigh: 536436,
    },
  },
  roi: {
    estimatedRoiPercent: 1847,
    paybackPeriodMonths: 1,
    breakEvenMonth: 1,
    year1Value: 600000,
    year1Cost: 2970,
    netGain: 597030,
  },
  createdAt: new Date().toISOString(),
  ...overrides,
});

// ============================================================================
// Tests
// ============================================================================

describe('OnboardingStore', () => {
  beforeEach(() => {
    // Reset the store before each test
    useOnboardingStore.setState({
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
    });
    window.sessionStorage.clear();
  });

  describe('Initial State', () => {
    it('should initialize with default state', () => {
      const state = useOnboardingStore.getState();
      expect(state.progress).toBeNull();
      expect(state.businessProfile).toBeNull();
      expect(state.personas).toEqual([]);
      expect(state.isLoading).toBe(false);
      expect(state.error).toBeNull();
    });
  });

  describe('Progress Actions', () => {
    it('should set progress and update canGoBack', () => {
      const mockProgress = createMockProgress({ currentStepNumber: 3 });

      useOnboardingStore.getState().setProgress(mockProgress);

      const state = useOnboardingStore.getState();
      expect(state.progress).toEqual(mockProgress);
      expect(state.canGoBack).toBe(true);
    });

    it('should set canGoBack to false when on first step', () => {
      const mockProgress = createMockProgress({ currentStepNumber: 1 });

      useOnboardingStore.getState().setProgress(mockProgress);

      const state = useOnboardingStore.getState();
      expect(state.canGoBack).toBe(false);
    });

    it('should handle null progress', () => {
      useOnboardingStore.getState().setProgress(null);

      const state = useOnboardingStore.getState();
      expect(state.progress).toBeNull();
      expect(state.canGoBack).toBe(false);
    });

    it('should set loading state', () => {
      useOnboardingStore.getState().setLoading(true);
      expect(useOnboardingStore.getState().isLoading).toBe(true);

      useOnboardingStore.getState().setLoading(false);
      expect(useOnboardingStore.getState().isLoading).toBe(false);
    });

    it('should set error state', () => {
      useOnboardingStore.getState().setError('Test error');
      expect(useOnboardingStore.getState().error).toBe('Test error');

      useOnboardingStore.getState().setError(null);
      expect(useOnboardingStore.getState().error).toBeNull();
    });
  });

  describe('Business Profile Actions', () => {
    it('should set business profile', () => {
      const mockProfile = createMockBusinessProfile();

      useOnboardingStore.getState().setBusinessProfile(mockProfile);

      expect(useOnboardingStore.getState().businessProfile).toEqual(mockProfile);
    });

    it('should set profile loading state', () => {
      useOnboardingStore.getState().setProfileLoading(true);
      expect(useOnboardingStore.getState().isProfileLoading).toBe(true);
    });
  });

  describe('Generation Actions', () => {
    it('should set generation task', () => {
      const mockTask = {
        taskId: 'task-123',
        status: 'PROCESSING' as const,
        estimatedTimeSeconds: 30,
      };

      useOnboardingStore.getState().setGenerationTask(mockTask);

      expect(useOnboardingStore.getState().generationTask).toEqual(mockTask);
    });

    it('should set generating state', () => {
      useOnboardingStore.getState().setGenerating(true);
      expect(useOnboardingStore.getState().isGenerating).toBe(true);
    });
  });

  describe('Persona Actions', () => {
    it('should set personas array', () => {
      const mockPersonas = [createMockPersona(), createMockPersona({ id: 'persona-456' })];

      useOnboardingStore.getState().setPersonas(mockPersonas);

      expect(useOnboardingStore.getState().personas).toEqual(mockPersonas);
      expect(useOnboardingStore.getState().personas.length).toBe(2);
    });

    it('should add a persona', () => {
      const existingPersona = createMockPersona();
      useOnboardingStore.getState().setPersonas([existingPersona]);

      const newPersona = createMockPersona({ id: 'persona-new', name: 'New Persona' });
      useOnboardingStore.getState().addPersona(newPersona);

      const personas = useOnboardingStore.getState().personas;
      expect(personas.length).toBe(2);
      expect(personas[1].name).toBe('New Persona');
    });

    it('should update a persona', () => {
      const persona = createMockPersona();
      useOnboardingStore.getState().setPersonas([persona]);

      useOnboardingStore.getState().updatePersona('persona-123', { name: 'Updated Name' });

      const updatedPersona = useOnboardingStore.getState().personas[0];
      expect(updatedPersona.name).toBe('Updated Name');
    });

    it('should not update non-existent persona', () => {
      const persona = createMockPersona();
      useOnboardingStore.getState().setPersonas([persona]);

      useOnboardingStore.getState().updatePersona('non-existent', { name: 'New Name' });

      const personas = useOnboardingStore.getState().personas;
      expect(personas[0].name).toBe('Startup Sam');
    });

    it('should remove a persona', () => {
      const personas = [
        createMockPersona({ id: 'p1' }),
        createMockPersona({ id: 'p2' }),
        createMockPersona({ id: 'p3' }),
      ];
      useOnboardingStore.getState().setPersonas(personas);

      useOnboardingStore.getState().removePersona('p2');

      const remaining = useOnboardingStore.getState().personas;
      expect(remaining.length).toBe(2);
      expect(remaining.find((p) => p.id === 'p2')).toBeUndefined();
    });
  });

  describe('Industry Actions', () => {
    it('should set industries', () => {
      const industries: Industry[] = [
        { id: 'i1', name: 'Tech', slug: 'tech' },
        { id: 'i2', name: 'Healthcare', slug: 'healthcare' },
      ];

      useOnboardingStore.getState().setIndustries(industries);

      expect(useOnboardingStore.getState().industries).toEqual(industries);
    });

    it('should set industries loading state', () => {
      useOnboardingStore.getState().setIndustriesLoading(true);
      expect(useOnboardingStore.getState().isIndustriesLoading).toBe(true);
    });
  });

  describe('Audit Actions', () => {
    it('should set current audit', () => {
      const audit = createMockAudit();

      useOnboardingStore.getState().setCurrentAudit(audit);

      expect(useOnboardingStore.getState().currentAudit).toEqual(audit);
    });

    it('should set audits list', () => {
      const audits = [createMockAudit(), createMockAudit({ id: 'audit-456' })];

      useOnboardingStore.getState().setAudits(audits);

      expect(useOnboardingStore.getState().audits.length).toBe(2);
    });
  });

  describe('ROI Actions', () => {
    it('should set ROI projection', () => {
      const roi = createMockRoiProjection();

      useOnboardingStore.getState().setRoiProjection(roi);

      expect(useOnboardingStore.getState().roiProjection).toEqual(roi);
    });

    it('should set ROI loading state', () => {
      useOnboardingStore.getState().setRoiLoading(true);
      expect(useOnboardingStore.getState().isRoiLoading).toBe(true);
    });
  });

  describe('Navigation Actions', () => {
    it('should set canGoNext', () => {
      useOnboardingStore.getState().setCanGoNext(true);
      expect(useOnboardingStore.getState().canGoNext).toBe(true);
    });

    it('should set canGoBack', () => {
      useOnboardingStore.getState().setCanGoBack(true);
      expect(useOnboardingStore.getState().canGoBack).toBe(true);
    });
  });

  describe('Computed Helpers', () => {
    it('should get current step', () => {
      const progress = createMockProgress({ currentStep: 'BUSINESS_INFO' });
      useOnboardingStore.getState().setProgress(progress);

      expect(useOnboardingStore.getState().getCurrentStep()).toBe('BUSINESS_INFO');
    });

    it('should return null for current step when no progress', () => {
      expect(useOnboardingStore.getState().getCurrentStep()).toBeNull();
    });

    it('should get completion percentage', () => {
      const progress = createMockProgress({ completionPercentage: 50 });
      useOnboardingStore.getState().setProgress(progress);

      expect(useOnboardingStore.getState().getCompletionPercentage()).toBe(50);
    });

    it('should return 0 for completion percentage when no progress', () => {
      expect(useOnboardingStore.getState().getCompletionPercentage()).toBe(0);
    });

    it('should check if step is completed', () => {
      const progress = createMockProgress({
        completedSteps: ['WELCOME', 'BUSINESS_INFO'],
      });
      useOnboardingStore.getState().setProgress(progress);

      expect(useOnboardingStore.getState().isStepCompleted('WELCOME')).toBe(true);
      expect(useOnboardingStore.getState().isStepCompleted('BUSINESS_INFO')).toBe(true);
      expect(useOnboardingStore.getState().isStepCompleted('PERSONAS')).toBe(false);
    });

    it('should check if step is skipped', () => {
      const progress = createMockProgress({
        skippedSteps: ['AUDIT'],
      });
      useOnboardingStore.getState().setProgress(progress);

      expect(useOnboardingStore.getState().isStepSkipped('AUDIT')).toBe(true);
      expect(useOnboardingStore.getState().isStepSkipped('ROI')).toBe(false);
    });
  });

  describe('Reset Action', () => {
    it('should reset store to initial state', () => {
      // Set some state
      useOnboardingStore.getState().setProgress(createMockProgress());
      useOnboardingStore.getState().setBusinessProfile(createMockBusinessProfile());
      useOnboardingStore.getState().setPersonas([createMockPersona()]);
      useOnboardingStore.getState().setError('Some error');

      // Reset
      useOnboardingStore.getState().reset();

      const state = useOnboardingStore.getState();
      expect(state.progress).toBeNull();
      expect(state.businessProfile).toBeNull();
      expect(state.personas).toEqual([]);
      expect(state.error).toBeNull();
    });
  });
});
