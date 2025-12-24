'use client';

import React, { createContext, useContext, useCallback, useEffect, useMemo, ReactNode } from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { toast } from 'sonner';
import * as onboardingApi from '@/lib/api/onboarding';
import { onboardingKeys } from '@/hooks/onboarding/useOnboarding';
import type {
  BusinessProfile,
  BusinessProfileRequest,
  TargetPersona,
  TargetPersonaRequest,
} from '@/types/onboarding';
import type { ApiError } from '@/types/api';

// ============================================================================
// Context Types
// ============================================================================

interface BusinessProfileContextType {
  // Business Profile
  profile: BusinessProfile | null;
  isProfileLoading: boolean;
  profileError: Error | null;

  // Personas
  personas: TargetPersona[];
  isPersonasLoading: boolean;
  personasError: Error | null;

  // Combined loading state
  isLoading: boolean;
  hasProfile: boolean;
  isOnboardingComplete: boolean;

  // Profile Actions
  refreshProfile: () => Promise<void>;
  updateProfile: (updates: BusinessProfileRequest) => Promise<BusinessProfile | null>;

  // Persona Actions
  refreshPersonas: () => Promise<void>;
  addPersona: (persona: TargetPersonaRequest) => Promise<TargetPersona | null>;
  updatePersona: (id: string, updates: TargetPersonaRequest) => Promise<TargetPersona | null>;
  deletePersona: (id: string) => Promise<boolean>;

  // Helpers for content generation
  getBrandVoice: () => BusinessProfile['brandVoice'] | null;
  getPrimaryPersona: () => TargetPersona | null;
  getSearchTerms: () => string[];
  getValueProposition: () => string | null;
  getIndustryNiche: () => string | null;
}

// ============================================================================
// Context Creation
// ============================================================================

const BusinessProfileContext = createContext<BusinessProfileContextType | undefined>(undefined);

// ============================================================================
// Provider Component
// ============================================================================

interface BusinessProfileProviderProps {
  children: ReactNode;
}

export function BusinessProfileProvider({ children }: BusinessProfileProviderProps) {
  const queryClient = useQueryClient();

  // -------------------------------------------------------------------------
  // Queries
  // -------------------------------------------------------------------------

  const profileQuery = useQuery({
    queryKey: onboardingKeys.profile(),
    queryFn: onboardingApi.getBusinessProfile,
    staleTime: 60000, // 1 minute
    retry: 1,
    // Don't refetch on window focus for profile data
    refetchOnWindowFocus: false,
  });

  const personasQuery = useQuery({
    queryKey: onboardingKeys.personas(),
    queryFn: onboardingApi.getPersonas,
    staleTime: 60000, // 1 minute
    retry: 1,
    enabled: !!profileQuery.data, // Only fetch personas if we have a profile
    refetchOnWindowFocus: false,
  });

  // -------------------------------------------------------------------------
  // Profile Mutations
  // -------------------------------------------------------------------------

  const updateProfileMutation = useMutation({
    mutationFn: onboardingApi.updateBusinessProfile,
    onSuccess: (data) => {
      queryClient.setQueryData(onboardingKeys.profile(), data);
      toast.success('Profile updated successfully');
    },
    onError: (error: ApiError) => {
      toast.error(error.message || 'Failed to update profile');
    },
  });

  // -------------------------------------------------------------------------
  // Persona Mutations
  // -------------------------------------------------------------------------

  const createPersonaMutation = useMutation({
    mutationFn: onboardingApi.createPersona,
    onSuccess: (data) => {
      queryClient.invalidateQueries({ queryKey: onboardingKeys.personas() });
      toast.success('Persona created');
      return data;
    },
    onError: (error: ApiError) => {
      toast.error(error.message || 'Failed to create persona');
    },
  });

  const updatePersonaMutation = useMutation({
    mutationFn: ({ id, request }: { id: string; request: TargetPersonaRequest }) =>
      onboardingApi.updatePersona(id, request),
    onSuccess: (data) => {
      queryClient.invalidateQueries({ queryKey: onboardingKeys.personas() });
      toast.success('Persona updated');
      return data;
    },
    onError: (error: ApiError) => {
      toast.error(error.message || 'Failed to update persona');
    },
  });

  const deletePersonaMutation = useMutation({
    mutationFn: onboardingApi.deletePersona,
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: onboardingKeys.personas() });
      toast.success('Persona deleted');
    },
    onError: (error: ApiError) => {
      toast.error(error.message || 'Failed to delete persona');
    },
  });

  // -------------------------------------------------------------------------
  // Actions
  // -------------------------------------------------------------------------

  const refreshProfile = useCallback(async () => {
    await queryClient.invalidateQueries({ queryKey: onboardingKeys.profile() });
    await profileQuery.refetch();
  }, [queryClient, profileQuery]);

  const updateProfile = useCallback(
    async (updates: BusinessProfileRequest): Promise<BusinessProfile | null> => {
      try {
        const result = await updateProfileMutation.mutateAsync(updates);
        return result;
      } catch {
        return null;
      }
    },
    [updateProfileMutation]
  );

  const refreshPersonas = useCallback(async () => {
    await queryClient.invalidateQueries({ queryKey: onboardingKeys.personas() });
    await personasQuery.refetch();
  }, [queryClient, personasQuery]);

  const addPersona = useCallback(
    async (persona: TargetPersonaRequest): Promise<TargetPersona | null> => {
      try {
        const result = await createPersonaMutation.mutateAsync(persona);
        return result;
      } catch {
        return null;
      }
    },
    [createPersonaMutation]
  );

  const updatePersona = useCallback(
    async (id: string, updates: TargetPersonaRequest): Promise<TargetPersona | null> => {
      try {
        const result = await updatePersonaMutation.mutateAsync({ id, request: updates });
        return result;
      } catch {
        return null;
      }
    },
    [updatePersonaMutation]
  );

  const deletePersona = useCallback(
    async (id: string): Promise<boolean> => {
      try {
        await deletePersonaMutation.mutateAsync(id);
        return true;
      } catch {
        return false;
      }
    },
    [deletePersonaMutation]
  );

  // -------------------------------------------------------------------------
  // Helper functions for content generation
  // -------------------------------------------------------------------------

  const getBrandVoice = useCallback(() => {
    return profileQuery.data?.brandVoice || null;
  }, [profileQuery.data]);

  const getPrimaryPersona = useCallback(() => {
    const personas = personasQuery.data || [];
    // Find the persona with priority 1 or the first active persona
    return personas.find((p) => p.priority === 1 && p.isActive) || personas.find((p) => p.isActive) || null;
  }, [personasQuery.data]);

  const getSearchTerms = useCallback(() => {
    const personas = personasQuery.data || [];
    // Aggregate all search terms from active personas
    const allTerms: string[] = [];
    personas
      .filter((p) => p.isActive)
      .forEach((p) => {
        if (p.searchTerms) {
          allTerms.push(...p.searchTerms);
        }
      });
    // Return unique terms
    return Array.from(new Set(allTerms));
  }, [personasQuery.data]);

  const getValueProposition = useCallback(() => {
    return profileQuery.data?.valueProposition || null;
  }, [profileQuery.data]);

  const getIndustryNiche = useCallback(() => {
    const profile = profileQuery.data;
    if (!profile) return null;
    const parts = [profile.industry?.name, profile.niche].filter(Boolean);
    return parts.length > 0 ? parts.join(' - ') : null;
  }, [profileQuery.data]);

  // -------------------------------------------------------------------------
  // Memoized Context Value
  // -------------------------------------------------------------------------

  const value = useMemo<BusinessProfileContextType>(
    () => ({
      // Profile
      profile: profileQuery.data || null,
      isProfileLoading: profileQuery.isLoading,
      profileError: profileQuery.error,

      // Personas
      personas: personasQuery.data || [],
      isPersonasLoading: personasQuery.isLoading,
      personasError: personasQuery.error,

      // Combined states
      isLoading: profileQuery.isLoading || personasQuery.isLoading,
      hasProfile: !!profileQuery.data,
      isOnboardingComplete: profileQuery.data?.onboardingCompleted || false,

      // Profile Actions
      refreshProfile,
      updateProfile,

      // Persona Actions
      refreshPersonas,
      addPersona,
      updatePersona,
      deletePersona,

      // Helpers
      getBrandVoice,
      getPrimaryPersona,
      getSearchTerms,
      getValueProposition,
      getIndustryNiche,
    }),
    [
      profileQuery.data,
      profileQuery.isLoading,
      profileQuery.error,
      personasQuery.data,
      personasQuery.isLoading,
      personasQuery.error,
      refreshProfile,
      updateProfile,
      refreshPersonas,
      addPersona,
      updatePersona,
      deletePersona,
      getBrandVoice,
      getPrimaryPersona,
      getSearchTerms,
      getValueProposition,
      getIndustryNiche,
    ]
  );

  return (
    <BusinessProfileContext.Provider value={value}>
      {children}
    </BusinessProfileContext.Provider>
  );
}

// ============================================================================
// Hook
// ============================================================================

export function useBusinessProfile(): BusinessProfileContextType {
  const context = useContext(BusinessProfileContext);
  if (context === undefined) {
    throw new Error('useBusinessProfile must be used within a BusinessProfileProvider');
  }
  return context;
}

// ============================================================================
// Exports
// ============================================================================

export { BusinessProfileContext };
export type { BusinessProfileContextType };
