/**
 * Website generation hooks with smart polling and state management
 */
import * as React from 'react';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { useRouter } from 'next/navigation';
import { websiteApi } from '@/lib/api/website';
import type { StartGenerationRequest } from '@/lib/api/website';
import type { GenerationTask, GenerationStatus } from '@/types/models';
import { toast } from 'sonner';
import { websiteKeys } from './useWebsites';

const POLLING_INTERVAL = 2000; // 2 seconds
const STORAGE_KEY = 'growlyt_active_generation';

/**
 * Hook to manage generation task state in localStorage
 * Allows tracking generation across page navigations
 */
export function useActiveGenerationTask() {
  const [taskId, setTaskIdState] = React.useState<string | null>(null);

  // Load from localStorage on mount
  React.useEffect(() => {
    if (typeof window !== 'undefined') {
      const stored = localStorage.getItem(STORAGE_KEY);
      if (stored) {
        try {
          const data = JSON.parse(stored);
          // Only restore if task is recent (less than 1 hour old)
          if (data.timestamp && Date.now() - data.timestamp < 3600000) {
            setTaskIdState(data.taskId);
          } else {
            localStorage.removeItem(STORAGE_KEY);
          }
        } catch {
          localStorage.removeItem(STORAGE_KEY);
        }
      }
    }
  }, []);

  const setTaskId = React.useCallback((id: string | null) => {
    setTaskIdState(id);
    if (typeof window !== 'undefined') {
      if (id) {
        localStorage.setItem(STORAGE_KEY, JSON.stringify({ taskId: id, timestamp: Date.now() }));
      } else {
        localStorage.removeItem(STORAGE_KEY);
      }
    }
  }, []);

  const clearTaskId = React.useCallback(() => {
    setTaskId(null);
  }, [setTaskId]);

  return { taskId, setTaskId, clearTaskId };
}

interface UseWebsiteGenerationOptions {
  /** Callback when generation completes successfully */
  onComplete?: (task: GenerationTask) => void;
  /** Callback when generation fails */
  onError?: (task: GenerationTask) => void;
  /** Whether to automatically redirect to editor on completion */
  redirectOnComplete?: boolean;
  /** Whether polling is enabled */
  enabled?: boolean;
}

/**
 * Hook to track a specific generation task with smart polling
 */
export function useWebsiteGenerationStatus(
  taskId: string | null,
  options: UseWebsiteGenerationOptions = {}
) {
  const {
    onComplete,
    onError,
    redirectOnComplete = false,
    enabled = true,
  } = options;

  const router = useRouter();
  const queryClient = useQueryClient();
  const prevStatusRef = React.useRef<GenerationStatus | null>(null);

  const query = useQuery({
    queryKey: websiteKeys.generation(taskId || ''),
    queryFn: () => websiteApi.getGenerationStatus(taskId!),
    enabled: !!taskId && enabled,
    refetchInterval: (query) => {
      const data = query.state.data as GenerationTask | undefined;
      // Stop polling when terminal state reached
      if (data?.status === 'COMPLETED' || data?.status === 'FAILED' || data?.status === 'CANCELLED') {
        return false;
      }
      return POLLING_INTERVAL;
    },
    refetchIntervalInBackground: true,
  });

  // Handle status changes
  React.useEffect(() => {
    const task = query.data;
    if (!task) return;

    const currentStatus = task.status;
    const prevStatus = prevStatusRef.current;

    // Only trigger callbacks on status change
    if (prevStatus !== currentStatus) {
      prevStatusRef.current = currentStatus;

      if (currentStatus === 'COMPLETED') {
        // Refresh website list
        queryClient.invalidateQueries({ queryKey: websiteKeys.lists() });
        queryClient.invalidateQueries({ queryKey: websiteKeys.count() });

        // Trigger callback
        onComplete?.(task);

        // Redirect if configured
        if (redirectOnComplete && task.websiteId) {
          toast.success('Website generated successfully!');
          router.push(`/websites/${task.websiteId}`);
        }
      } else if (currentStatus === 'FAILED') {
        onError?.(task);
        toast.error(task.errorMessage || 'Website generation failed');
      }
    }
  }, [query.data, onComplete, onError, redirectOnComplete, router, queryClient]);

  return {
    ...query,
    task: query.data,
    isGenerating: query.data?.status === 'IN_PROGRESS' || query.data?.status === 'PENDING',
    isComplete: query.data?.status === 'COMPLETED',
    isFailed: query.data?.status === 'FAILED',
    isCancelled: query.data?.status === 'CANCELLED',
    progress: query.data?.progressPercent || 0,
    currentStep: query.data?.currentStep,
    stepsCompleted: query.data?.stepsCompleted || [],
  };
}

/**
 * Combined hook for starting and tracking website generation
 */
export function useWebsiteGeneration(options: UseWebsiteGenerationOptions = {}) {
  const queryClient = useQueryClient();
  const { taskId, setTaskId, clearTaskId } = useActiveGenerationTask();

  // Track the current generation
  const generationStatus = useWebsiteGenerationStatus(taskId, {
    ...options,
    onComplete: (task) => {
      clearTaskId();
      options.onComplete?.(task);
    },
    onError: (task) => {
      clearTaskId();
      options.onError?.(task);
    },
  });

  // Start generation mutation
  const startMutation = useMutation({
    mutationFn: (data: StartGenerationRequest) => websiteApi.startGeneration(data),
    onSuccess: (task) => {
      setTaskId(task.id);
      toast.success('Website generation started');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to start generation');
    },
  });

  // Cancel generation mutation
  const cancelMutation = useMutation({
    mutationFn: () => {
      if (!taskId) throw new Error('No active generation task');
      return websiteApi.cancelGeneration(taskId);
    },
    onSuccess: () => {
      clearTaskId();
      queryClient.invalidateQueries({ queryKey: websiteKeys.generation(taskId!) });
      toast.success('Generation cancelled');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to cancel generation');
    },
  });

  const startGeneration = React.useCallback(
    async (data: StartGenerationRequest) => {
      return startMutation.mutateAsync(data);
    },
    [startMutation]
  );

  const cancelGeneration = React.useCallback(async () => {
    return cancelMutation.mutateAsync();
  }, [cancelMutation]);

  const reset = React.useCallback(() => {
    clearTaskId();
  }, [clearTaskId]);

  return {
    // Current generation state
    taskId,
    task: generationStatus.task,
    isGenerating: generationStatus.isGenerating,
    isComplete: generationStatus.isComplete,
    isFailed: generationStatus.isFailed,
    isCancelled: generationStatus.isCancelled,
    progress: generationStatus.progress,
    currentStep: generationStatus.currentStep,
    stepsCompleted: generationStatus.stepsCompleted,
    isLoading: generationStatus.isLoading,
    error: generationStatus.error,

    // Actions
    startGeneration,
    cancelGeneration,
    reset,

    // Mutation states
    isStarting: startMutation.isPending,
    isCancelling: cancelMutation.isPending,
  };
}

export default useWebsiteGeneration;
