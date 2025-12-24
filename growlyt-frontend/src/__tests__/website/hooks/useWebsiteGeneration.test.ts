import { describe, it, expect, beforeEach, vi, afterEach } from 'vitest';
import { renderHook, waitFor, act } from '@testing-library/react';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import * as React from 'react';
import {
  useActiveGenerationTask,
  useWebsiteGenerationStatus,
  useWebsiteGeneration,
} from '@/hooks/website/useWebsiteGeneration';
import type { GenerationTask } from '@/types/models';

// Mock the API
vi.mock('@/lib/api/website', () => ({
  websiteApi: {
    getGenerationStatus: vi.fn(),
    startGeneration: vi.fn(),
    cancelGeneration: vi.fn(),
  },
}));

// Mock next/navigation
vi.mock('next/navigation', () => ({
  useRouter: () => ({
    push: vi.fn(),
    replace: vi.fn(),
    back: vi.fn(),
  }),
}));

// Mock sonner
vi.mock('sonner', () => ({
  toast: {
    success: vi.fn(),
    error: vi.fn(),
    info: vi.fn(),
  },
}));

const STORAGE_KEY = 'growlyt_active_generation';

// Create a wrapper with QueryClient
const createWrapper = () => {
  const queryClient = new QueryClient({
    defaultOptions: {
      queries: {
        retry: false,
      },
    },
  });

  const Wrapper = ({ children }: { children: React.ReactNode }) => (
    React.createElement(QueryClientProvider, { client: queryClient }, children)
  );
  Wrapper.displayName = 'TestQueryClientWrapper';
  return Wrapper;
};

describe('useActiveGenerationTask', () => {
  beforeEach(() => {
    window.localStorage.clear();
  });

  afterEach(() => {
    vi.clearAllMocks();
  });

  it('should return null taskId initially', () => {
    const { result } = renderHook(() => useActiveGenerationTask());
    expect(result.current.taskId).toBeNull();
  });

  it('should set and persist taskId to localStorage', () => {
    const { result } = renderHook(() => useActiveGenerationTask());

    act(() => {
      result.current.setTaskId('test-task-123');
    });

    expect(result.current.taskId).toBe('test-task-123');

    // Check localStorage
    const stored = JSON.parse(window.localStorage.getItem(STORAGE_KEY) || '{}');
    expect(stored.taskId).toBe('test-task-123');
  });

  it('should clear taskId', () => {
    const { result } = renderHook(() => useActiveGenerationTask());

    act(() => {
      result.current.setTaskId('test-task-123');
    });

    act(() => {
      result.current.clearTaskId();
    });

    expect(result.current.taskId).toBeNull();
    expect(window.localStorage.getItem(STORAGE_KEY)).toBeNull();
  });

  it('should restore taskId from localStorage on mount', () => {
    // Pre-populate localStorage
    window.localStorage.setItem(
      STORAGE_KEY,
      JSON.stringify({ taskId: 'stored-task', timestamp: Date.now() })
    );

    const { result } = renderHook(() => useActiveGenerationTask());

    // Need to wait for useEffect to run
    expect(result.current.taskId).toBe('stored-task');
  });

  it('should not restore expired taskId from localStorage', () => {
    // Pre-populate with old timestamp (2 hours ago)
    window.localStorage.setItem(
      STORAGE_KEY,
      JSON.stringify({
        taskId: 'old-task',
        timestamp: Date.now() - 2 * 60 * 60 * 1000,
      })
    );

    const { result } = renderHook(() => useActiveGenerationTask());

    // Should not restore expired task
    expect(result.current.taskId).toBeNull();
  });
});

describe('useWebsiteGenerationStatus', () => {
  beforeEach(() => {
    window.localStorage.clear();
    vi.clearAllMocks();
  });

  it('should not fetch when taskId is null', () => {
    const { result } = renderHook(
      () => useWebsiteGenerationStatus(null),
      { wrapper: createWrapper() }
    );

    expect(result.current.task).toBeUndefined();
    expect(result.current.isGenerating).toBe(false);
  });

  it('should return correct state flags for IN_PROGRESS task', async () => {
    const mockTask: GenerationTask = {
      id: 'task-123',
      websiteId: 'web-456',
      organizationId: 'org-789',
      websiteType: 'COMPANY',
      status: 'IN_PROGRESS',
      progressPercent: 50,
      currentStep: 'Creating homepage',
      stepsCompleted: ['Analyzing profile', 'Generating structure'],
      totalSteps: 5,
      createdAt: new Date().toISOString(),
    };

    const { websiteApi } = await import('@/lib/api/website');
    vi.mocked(websiteApi.getGenerationStatus).mockResolvedValue(mockTask);

    const { result } = renderHook(
      () => useWebsiteGenerationStatus('task-123'),
      { wrapper: createWrapper() }
    );

    await waitFor(() => {
      expect(result.current.task).toBeDefined();
    });

    expect(result.current.isGenerating).toBe(true);
    expect(result.current.isComplete).toBe(false);
    expect(result.current.isFailed).toBe(false);
    expect(result.current.progress).toBe(50);
    expect(result.current.currentStep).toBe('Creating homepage');
  });

  it('should return correct state flags for COMPLETED task', async () => {
    const mockTask: GenerationTask = {
      id: 'task-123',
      websiteId: 'web-456',
      organizationId: 'org-789',
      websiteType: 'COMPANY',
      status: 'COMPLETED',
      progressPercent: 100,
      stepsCompleted: ['Step 1', 'Step 2', 'Step 3'],
      totalSteps: 3,
      createdAt: new Date().toISOString(),
      completedAt: new Date().toISOString(),
    };

    const { websiteApi } = await import('@/lib/api/website');
    vi.mocked(websiteApi.getGenerationStatus).mockResolvedValue(mockTask);

    const { result } = renderHook(
      () => useWebsiteGenerationStatus('task-123'),
      { wrapper: createWrapper() }
    );

    await waitFor(() => {
      expect(result.current.task).toBeDefined();
    });

    expect(result.current.isGenerating).toBe(false);
    expect(result.current.isComplete).toBe(true);
    expect(result.current.isFailed).toBe(false);
  });

  it('should return correct state flags for FAILED task', async () => {
    const mockTask: GenerationTask = {
      id: 'task-123',
      websiteId: 'web-456',
      organizationId: 'org-789',
      websiteType: 'COMPANY',
      status: 'FAILED',
      progressPercent: 30,
      errorMessage: 'Generation failed due to AI error',
      stepsCompleted: ['Step 1'],
      totalSteps: 3,
      createdAt: new Date().toISOString(),
    };

    const { websiteApi } = await import('@/lib/api/website');
    vi.mocked(websiteApi.getGenerationStatus).mockResolvedValue(mockTask);

    const { result } = renderHook(
      () => useWebsiteGenerationStatus('task-123'),
      { wrapper: createWrapper() }
    );

    await waitFor(() => {
      expect(result.current.task).toBeDefined();
    });

    expect(result.current.isGenerating).toBe(false);
    expect(result.current.isComplete).toBe(false);
    expect(result.current.isFailed).toBe(true);
  });
});

describe('useWebsiteGeneration', () => {
  beforeEach(() => {
    window.localStorage.clear();
    vi.clearAllMocks();
  });

  it('should start generation and track taskId', async () => {
    const mockTask: GenerationTask = {
      id: 'new-task-123',
      websiteId: 'new-web-456',
      organizationId: 'org-789',
      websiteType: 'COMPANY',
      status: 'PENDING',
      progressPercent: 0,
      stepsCompleted: [],
      totalSteps: 5,
      createdAt: new Date().toISOString(),
    };

    const { websiteApi } = await import('@/lib/api/website');
    vi.mocked(websiteApi.startGeneration).mockResolvedValue(mockTask);
    vi.mocked(websiteApi.getGenerationStatus).mockResolvedValue(mockTask);

    const { result } = renderHook(
      () => useWebsiteGeneration(),
      { wrapper: createWrapper() }
    );

    await act(async () => {
      await result.current.startGeneration({
        websiteType: 'COMPANY',
        businessProfileId: 'profile-123',
      });
    });

    expect(websiteApi.startGeneration).toHaveBeenCalledWith({
      websiteType: 'COMPANY',
      businessProfileId: 'profile-123',
    });
  });

  it('should reset generation state', () => {
    const { result } = renderHook(
      () => useWebsiteGeneration(),
      { wrapper: createWrapper() }
    );

    // Set a task ID first
    act(() => {
      // Manually set a task ID (simulating a started generation)
      window.localStorage.setItem(
        STORAGE_KEY,
        JSON.stringify({ taskId: 'task-to-reset', timestamp: Date.now() })
      );
    });

    act(() => {
      result.current.reset();
    });

    expect(result.current.taskId).toBeNull();
  });
});
