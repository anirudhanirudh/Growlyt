import { describe, it, expect, vi, beforeEach } from 'vitest';
import { renderHook, waitFor } from '@testing-library/react';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import React, { ReactNode } from 'react';
import { BusinessProfileProvider, useBusinessProfile } from '@/contexts/BusinessProfileContext';
import type { BusinessProfile, TargetPersona } from '@/types/onboarding';

// ============================================================================
// Mocks
// ============================================================================

const mockBusinessProfile: BusinessProfile = {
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
  valueProposition: 'We help businesses grow faster',
  uniqueSellingPoints: ['Expert team', 'Fast results'],
  brandVoice: {
    tone: 'Professional',
    personality: 'Knowledgeable',
    adjectives: ['trusted', 'innovative'],
  },
  status: 'ACTIVE',
  onboardingCompleted: true,
  createdAt: new Date().toISOString(),
  updatedAt: new Date().toISOString(),
};

const mockPersonas: TargetPersona[] = [
  {
    id: 'persona-1',
    businessProfileId: 'profile-123',
    name: 'Startup Sam',
    roleTitle: 'Founder/CEO',
    ageRange: '25-40',
    gender: 'All',
    goals: ['Scale business'],
    painPoints: ['Lack of time'],
    searchTerms: ['startup consulting', 'business growth'],
    priority: 1,
    isActive: true,
    aiGenerated: true,
    createdAt: new Date().toISOString(),
    updatedAt: new Date().toISOString(),
  },
  {
    id: 'persona-2',
    businessProfileId: 'profile-123',
    name: 'Enterprise Emma',
    roleTitle: 'VP Operations',
    ageRange: '35-50',
    gender: 'All',
    goals: ['Improve efficiency'],
    painPoints: ['Complex processes'],
    searchTerms: ['enterprise consulting', 'operations optimization'],
    priority: 2,
    isActive: true,
    aiGenerated: true,
    createdAt: new Date().toISOString(),
    updatedAt: new Date().toISOString(),
  },
];

// Mock the API module
vi.mock('@/lib/api/onboarding', () => ({
  getBusinessProfile: vi.fn(() => Promise.resolve(mockBusinessProfile)),
  getPersonas: vi.fn(() => Promise.resolve(mockPersonas)),
  updateBusinessProfile: vi.fn((data) => Promise.resolve({ ...mockBusinessProfile, ...data })),
  createPersona: vi.fn((data) => Promise.resolve({ id: 'new-persona', ...data })),
  updatePersona: vi.fn((id, data) => Promise.resolve({ id, ...data })),
  deletePersona: vi.fn(() => Promise.resolve()),
}));

// ============================================================================
// Test Wrapper
// ============================================================================

function createTestWrapper() {
  const queryClient = new QueryClient({
    defaultOptions: {
      queries: {
        retry: false,
        gcTime: 0,
      },
    },
  });

  return function Wrapper({ children }: { children: ReactNode }) {
    return (
      <QueryClientProvider client={queryClient}>
        <BusinessProfileProvider>{children}</BusinessProfileProvider>
      </QueryClientProvider>
    );
  };
}

// ============================================================================
// Tests
// ============================================================================

describe('BusinessProfileContext', () => {
  beforeEach(() => {
    vi.clearAllMocks();
  });

  describe('useBusinessProfile hook', () => {
    it('should throw error when used outside provider', () => {
      // Suppress console.error for this test since we expect an error
      const consoleSpy = vi.spyOn(console, 'error').mockImplementation(() => {});

      expect(() => {
        renderHook(() => useBusinessProfile());
      }).toThrow('useBusinessProfile must be used within a BusinessProfileProvider');

      consoleSpy.mockRestore();
    });

    it('should provide profile data when loaded', async () => {
      const { result } = renderHook(() => useBusinessProfile(), {
        wrapper: createTestWrapper(),
      });

      await waitFor(() => {
        expect(result.current.isProfileLoading).toBe(false);
      });

      expect(result.current.profile).toEqual(mockBusinessProfile);
      expect(result.current.hasProfile).toBe(true);
    });

    it('should provide personas data when loaded', async () => {
      const { result } = renderHook(() => useBusinessProfile(), {
        wrapper: createTestWrapper(),
      });

      // Wait for both profile (which triggers personas fetch) and personas to load
      await waitFor(() => {
        expect(result.current.isLoading).toBe(false);
        expect(result.current.personas.length).toBeGreaterThan(0);
      });

      expect(result.current.personas).toEqual(mockPersonas);
      expect(result.current.personas.length).toBe(2);
    });

    it('should indicate onboarding completion status', async () => {
      const { result } = renderHook(() => useBusinessProfile(), {
        wrapper: createTestWrapper(),
      });

      await waitFor(() => {
        expect(result.current.isLoading).toBe(false);
      });

      expect(result.current.isOnboardingComplete).toBe(true);
    });
  });

  describe('Helper functions', () => {
    it('should get brand voice', async () => {
      const { result } = renderHook(() => useBusinessProfile(), {
        wrapper: createTestWrapper(),
      });

      await waitFor(() => {
        expect(result.current.isLoading).toBe(false);
      });

      const brandVoice = result.current.getBrandVoice();
      expect(brandVoice).toEqual(mockBusinessProfile.brandVoice);
      expect(brandVoice?.tone).toBe('Professional');
    });

    it('should get primary persona', async () => {
      const { result } = renderHook(() => useBusinessProfile(), {
        wrapper: createTestWrapper(),
      });

      // Wait for both profile and personas to load
      await waitFor(() => {
        expect(result.current.isLoading).toBe(false);
        expect(result.current.personas.length).toBeGreaterThan(0);
      });

      const primaryPersona = result.current.getPrimaryPersona();
      expect(primaryPersona).not.toBeNull();
      expect(primaryPersona?.name).toBe('Startup Sam');
      expect(primaryPersona?.priority).toBe(1);
    });

    it('should aggregate search terms from all active personas', async () => {
      const { result } = renderHook(() => useBusinessProfile(), {
        wrapper: createTestWrapper(),
      });

      // Wait for both profile and personas to load
      await waitFor(() => {
        expect(result.current.isLoading).toBe(false);
        expect(result.current.personas.length).toBeGreaterThan(0);
      });

      const searchTerms = result.current.getSearchTerms();
      expect(searchTerms).toContain('startup consulting');
      expect(searchTerms).toContain('business growth');
      expect(searchTerms).toContain('enterprise consulting');
      expect(searchTerms).toContain('operations optimization');
    });

    it('should return unique search terms', async () => {
      const { result } = renderHook(() => useBusinessProfile(), {
        wrapper: createTestWrapper(),
      });

      // Wait for both profile and personas to load
      await waitFor(() => {
        expect(result.current.isLoading).toBe(false);
        expect(result.current.personas.length).toBeGreaterThan(0);
      });

      const searchTerms = result.current.getSearchTerms();
      const uniqueTerms = new Set(searchTerms);
      expect(searchTerms.length).toBe(uniqueTerms.size);
    });

    it('should get value proposition', async () => {
      const { result } = renderHook(() => useBusinessProfile(), {
        wrapper: createTestWrapper(),
      });

      await waitFor(() => {
        expect(result.current.isLoading).toBe(false);
      });

      const valueProposition = result.current.getValueProposition();
      expect(valueProposition).toBe('We help businesses grow faster');
    });

    it('should get industry niche', async () => {
      const { result } = renderHook(() => useBusinessProfile(), {
        wrapper: createTestWrapper(),
      });

      await waitFor(() => {
        expect(result.current.isLoading).toBe(false);
      });

      const industryNiche = result.current.getIndustryNiche();
      expect(industryNiche).toBe('Professional Services - Consulting');
    });
  });

  describe('Loading states', () => {
    it('should show loading state initially', () => {
      const { result } = renderHook(() => useBusinessProfile(), {
        wrapper: createTestWrapper(),
      });

      expect(result.current.isLoading).toBe(true);
    });

    it('should clear loading state after data loads', async () => {
      const { result } = renderHook(() => useBusinessProfile(), {
        wrapper: createTestWrapper(),
      });

      await waitFor(() => {
        expect(result.current.isLoading).toBe(false);
      });
    });
  });
});
