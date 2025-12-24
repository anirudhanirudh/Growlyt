'use client';

import { useMutation, useQuery, useQueryClient } from '@tanstack/react-query';
import { toast } from 'sonner';
import * as onboardingApi from '@/lib/api/onboarding';
import { useOnboardingStore } from '@/stores/onboardingStore';
import type {
  BusinessProfileRequest,
  CalculateRoiRequest,
  GeneratePersonasRequest,
  GenerateProfileRequest,
  OnboardingStepType,
  StartAuditRequest,
  TargetPersonaRequest,
  UpdateProgressRequest,
} from '@/types/onboarding';
import type { ApiError } from '@/types/api';
import { useCallback, useEffect } from 'react';

// Query keys
export const onboardingKeys = {
  all: ['onboarding'] as const,
  progress: () => [...onboardingKeys.all, 'progress'] as const,
  status: () => [...onboardingKeys.all, 'status'] as const,
  profile: () => [...onboardingKeys.all, 'profile'] as const,
  personas: () => [...onboardingKeys.all, 'personas'] as const,
  persona: (id: string) => [...onboardingKeys.personas(), id] as const,
  industries: () => [...onboardingKeys.all, 'industries'] as const,
  audits: () => [...onboardingKeys.all, 'audits'] as const,
  audit: (id: string) => [...onboardingKeys.audits(), id] as const,
  roi: () => [...onboardingKeys.all, 'roi'] as const,
  generationTask: (taskId: string) => [...onboardingKeys.all, 'generation', taskId] as const,
};

/**
 * Hook for onboarding progress
 */
export function useOnboardingProgress() {
  const queryClient = useQueryClient();
  const { setProgress, setLoading, setError } = useOnboardingStore();

  const query = useQuery({
    queryKey: onboardingKeys.progress(),
    queryFn: onboardingApi.getOnboardingProgress,
    staleTime: 30000, // 30 seconds
    retry: 1,
  });

  useEffect(() => {
    setLoading(query.isLoading);
    if (query.data) {
      setProgress(query.data);
    }
    if (query.error) {
      const error = query.error as unknown as ApiError;
      setError(error?.message || 'Failed to load onboarding progress');
    }
  }, [query.isLoading, query.data, query.error, setLoading, setProgress, setError]);

  const updateProgressMutation = useMutation({
    mutationFn: onboardingApi.updateOnboardingProgress,
    onSuccess: (data) => {
      setProgress(data);
      queryClient.setQueryData(onboardingKeys.progress(), data);
    },
    onError: (error: ApiError) => {
      toast.error(error.message || 'Failed to update progress');
    },
  });

  const completeStepMutation = useMutation({
    mutationFn: ({ step, stepData }: { step: OnboardingStepType; stepData?: Record<string, unknown> }) =>
      onboardingApi.completeStep(step, stepData),
    onSuccess: (data) => {
      setProgress(data);
      queryClient.setQueryData(onboardingKeys.progress(), data);
    },
    onError: (error: ApiError) => {
      toast.error(error.message || 'Failed to complete step');
    },
  });

  const skipStepMutation = useMutation({
    mutationFn: onboardingApi.skipStep,
    onSuccess: (data) => {
      setProgress(data);
      queryClient.setQueryData(onboardingKeys.progress(), data);
    },
    onError: (error: ApiError) => {
      toast.error(error.message || 'Failed to skip step');
    },
  });

  const goToStepMutation = useMutation({
    mutationFn: onboardingApi.goToStep,
    onSuccess: (data) => {
      setProgress(data);
      queryClient.setQueryData(onboardingKeys.progress(), data);
    },
    onError: (error: ApiError) => {
      toast.error(error.message || 'Failed to navigate');
    },
  });

  const completeOnboardingMutation = useMutation({
    mutationFn: onboardingApi.completeOnboarding,
    onSuccess: (data) => {
      setProgress(data);
      queryClient.setQueryData(onboardingKeys.progress(), data);
      toast.success('Onboarding complete!');
    },
    onError: (error: ApiError) => {
      toast.error(error.message || 'Failed to complete onboarding');
    },
  });

  return {
    progress: query.data,
    isLoading: query.isLoading,
    error: query.error,
    refetch: query.refetch,

    updateProgress: updateProgressMutation.mutate,
    isUpdating: updateProgressMutation.isPending,

    completeStep: completeStepMutation.mutate,
    isCompletingStep: completeStepMutation.isPending,

    skipStep: skipStepMutation.mutate,
    isSkipping: skipStepMutation.isPending,

    goToStep: goToStepMutation.mutate,
    isNavigating: goToStepMutation.isPending,

    completeOnboarding: completeOnboardingMutation.mutate,
    isCompletingOnboarding: completeOnboardingMutation.isPending,
  };
}

/**
 * Hook for business profile
 */
export function useBusinessProfile() {
  const queryClient = useQueryClient();
  const { setBusinessProfile, setProfileLoading } = useOnboardingStore();

  const query = useQuery({
    queryKey: onboardingKeys.profile(),
    queryFn: onboardingApi.getBusinessProfile,
    staleTime: 60000, // 1 minute
    retry: 1,
  });

  useEffect(() => {
    setProfileLoading(query.isLoading);
    if (query.data) {
      setBusinessProfile(query.data);
    }
  }, [query.isLoading, query.data, setProfileLoading, setBusinessProfile]);

  const createMutation = useMutation({
    mutationFn: onboardingApi.createBusinessProfile,
    onSuccess: (data) => {
      setBusinessProfile(data);
      queryClient.setQueryData(onboardingKeys.profile(), data);
      toast.success('Business profile created');
    },
    onError: (error: ApiError) => {
      toast.error(error.message || 'Failed to create profile');
    },
  });

  const updateMutation = useMutation({
    mutationFn: onboardingApi.updateBusinessProfile,
    onSuccess: (data) => {
      setBusinessProfile(data);
      queryClient.setQueryData(onboardingKeys.profile(), data);
      toast.success('Profile updated');
    },
    onError: (error: ApiError) => {
      toast.error(error.message || 'Failed to update profile');
    },
  });

  return {
    profile: query.data,
    isLoading: query.isLoading,
    error: query.error,
    refetch: query.refetch,

    createProfile: createMutation.mutate,
    isCreating: createMutation.isPending,

    updateProfile: updateMutation.mutate,
    isUpdating: updateMutation.isPending,
  };
}

/**
 * Hook for AI profile generation
 */
export function useProfileGeneration() {
  const queryClient = useQueryClient();
  const { setGenerationTask, setGenerating, setBusinessProfile, setPersonas } = useOnboardingStore();

  const generateMutation = useMutation({
    mutationFn: onboardingApi.generateBusinessProfile,
    onSuccess: (data) => {
      setGenerationTask(data);
      setGenerating(true);
    },
    onError: (error: ApiError) => {
      setGenerating(false);
      toast.error(error.message || 'Failed to start generation');
    },
  });

  const pollTask = useCallback(
    async (taskId: string) => {
      const poll = async () => {
        try {
          const task = await onboardingApi.getGenerationTaskStatus(taskId);
          setGenerationTask(task);

          if (task.status === 'COMPLETED') {
            setGenerating(false);
            if (task.result?.businessProfile) {
              setBusinessProfile(task.result.businessProfile);
              queryClient.setQueryData(onboardingKeys.profile(), task.result.businessProfile);
            }
            if (task.result?.personas) {
              setPersonas(task.result.personas);
              queryClient.setQueryData(onboardingKeys.personas(), task.result.personas);
            }
            toast.success('Profile generated successfully!');
            return true;
          } else if (task.status === 'FAILED') {
            setGenerating(false);
            toast.error(task.error || 'Generation failed');
            return true;
          }
          return false;
        } catch (error) {
          setGenerating(false);
          return true;
        }
      };

      const interval = setInterval(async () => {
        const done = await poll();
        if (done) {
          clearInterval(interval);
        }
      }, 2000); // Poll every 2 seconds

      // Initial poll
      await poll();

      // Cleanup on unmount
      return () => clearInterval(interval);
    },
    [queryClient, setGenerationTask, setGenerating, setBusinessProfile, setPersonas]
  );

  return {
    generate: generateMutation.mutate,
    isStarting: generateMutation.isPending,
    pollTask,
  };
}

/**
 * Hook for target personas
 */
export function usePersonas() {
  const queryClient = useQueryClient();
  const { setPersonas, addPersona, updatePersona, removePersona, setPersonasLoading } =
    useOnboardingStore();

  const query = useQuery({
    queryKey: onboardingKeys.personas(),
    queryFn: onboardingApi.getPersonas,
    staleTime: 60000,
  });

  useEffect(() => {
    setPersonasLoading(query.isLoading);
    if (query.data) {
      setPersonas(query.data);
    }
  }, [query.isLoading, query.data, setPersonasLoading, setPersonas]);

  const createMutation = useMutation({
    mutationFn: onboardingApi.createPersona,
    onSuccess: (data) => {
      addPersona(data);
      queryClient.invalidateQueries({ queryKey: onboardingKeys.personas() });
      toast.success('Persona created');
    },
    onError: (error: ApiError) => {
      toast.error(error.message || 'Failed to create persona');
    },
  });

  const updateMutation = useMutation({
    mutationFn: ({ id, request }: { id: string; request: TargetPersonaRequest }) =>
      onboardingApi.updatePersona(id, request),
    onSuccess: (data) => {
      updatePersona(data.id, data);
      queryClient.invalidateQueries({ queryKey: onboardingKeys.personas() });
      toast.success('Persona updated');
    },
    onError: (error: ApiError) => {
      toast.error(error.message || 'Failed to update persona');
    },
  });

  const deleteMutation = useMutation({
    mutationFn: onboardingApi.deletePersona,
    onSuccess: (_, id) => {
      removePersona(id);
      queryClient.invalidateQueries({ queryKey: onboardingKeys.personas() });
      toast.success('Persona deleted');
    },
    onError: (error: ApiError) => {
      toast.error(error.message || 'Failed to delete persona');
    },
  });

  const generateMutation = useMutation({
    mutationFn: onboardingApi.generatePersonas,
    onError: (error: ApiError) => {
      toast.error(error.message || 'Failed to generate personas');
    },
  });

  return {
    personas: query.data || [],
    isLoading: query.isLoading,
    error: query.error,
    refetch: query.refetch,

    createPersona: createMutation.mutate,
    isCreating: createMutation.isPending,

    updatePersona: (id: string, request: TargetPersonaRequest) =>
      updateMutation.mutate({ id, request }),
    isUpdating: updateMutation.isPending,

    deletePersona: deleteMutation.mutate,
    isDeleting: deleteMutation.isPending,

    generatePersonas: generateMutation.mutate,
    isGenerating: generateMutation.isPending,
  };
}

/**
 * Hook for industries
 */
export function useIndustries() {
  const { setIndustries, setIndustriesLoading } = useOnboardingStore();

  const query = useQuery({
    queryKey: onboardingKeys.industries(),
    queryFn: onboardingApi.getIndustries,
    staleTime: 300000, // 5 minutes - industries don't change often
  });

  useEffect(() => {
    setIndustriesLoading(query.isLoading);
    if (query.data) {
      setIndustries(query.data);
    }
  }, [query.isLoading, query.data, setIndustriesLoading, setIndustries]);

  return {
    industries: query.data || [],
    isLoading: query.isLoading,
    error: query.error,
  };
}

/**
 * Hook for marketing audits
 */
export function useMarketingAudit() {
  const queryClient = useQueryClient();
  const { setCurrentAudit, setAudits, setAuditLoading } = useOnboardingStore();

  const auditsQuery = useQuery({
    queryKey: onboardingKeys.audits(),
    queryFn: onboardingApi.getAudits,
    staleTime: 60000,
  });

  useEffect(() => {
    setAuditLoading(auditsQuery.isLoading);
    if (auditsQuery.data) {
      setAudits(auditsQuery.data);
    }
  }, [auditsQuery.isLoading, auditsQuery.data, setAuditLoading, setAudits]);

  const startAuditMutation = useMutation({
    mutationFn: onboardingApi.startAudit,
    onSuccess: (data) => {
      setCurrentAudit(data);
      toast.success('Audit started');
    },
    onError: (error: ApiError) => {
      toast.error(error.message || 'Failed to start audit');
    },
  });

  const pollAudit = useCallback(
    async (auditId: string) => {
      const poll = async () => {
        try {
          const audit = await onboardingApi.getAudit(auditId);
          setCurrentAudit(audit);

          if (audit.status === 'COMPLETED') {
            queryClient.invalidateQueries({ queryKey: onboardingKeys.audits() });
            toast.success('Audit complete!');
            return true;
          } else if (audit.status === 'FAILED') {
            toast.error(audit.errorMessage || 'Audit failed');
            return true;
          }
          return false;
        } catch (error) {
          return true;
        }
      };

      const interval = setInterval(async () => {
        const done = await poll();
        if (done) {
          clearInterval(interval);
        }
      }, 3000); // Poll every 3 seconds

      // Initial poll
      await poll();

      return () => clearInterval(interval);
    },
    [queryClient, setCurrentAudit]
  );

  return {
    audits: auditsQuery.data || [],
    isLoading: auditsQuery.isLoading,
    error: auditsQuery.error,
    refetch: auditsQuery.refetch,

    startAudit: startAuditMutation.mutate,
    isStarting: startAuditMutation.isPending,
    pollAudit,
  };
}

/**
 * Hook for ROI calculator
 */
export function useRoiCalculator() {
  const queryClient = useQueryClient();
  const { setRoiProjection, setRoiLoading } = useOnboardingStore();

  const latestQuery = useQuery({
    queryKey: onboardingKeys.roi(),
    queryFn: onboardingApi.getLatestRoiProjection,
    staleTime: 60000,
    retry: 1,
  });

  useEffect(() => {
    setRoiLoading(latestQuery.isLoading);
    if (latestQuery.data) {
      setRoiProjection(latestQuery.data);
    }
  }, [latestQuery.isLoading, latestQuery.data, setRoiLoading, setRoiProjection]);

  const calculateMutation = useMutation({
    mutationFn: onboardingApi.calculateRoi,
    onSuccess: (data) => {
      setRoiProjection(data);
      queryClient.setQueryData(onboardingKeys.roi(), data);
    },
    onError: (error: ApiError) => {
      toast.error(error.message || 'Failed to calculate ROI');
    },
  });

  return {
    projection: latestQuery.data,
    isLoading: latestQuery.isLoading,
    error: latestQuery.error,
    refetch: latestQuery.refetch,

    calculate: calculateMutation.mutate,
    isCalculating: calculateMutation.isPending,
  };
}
