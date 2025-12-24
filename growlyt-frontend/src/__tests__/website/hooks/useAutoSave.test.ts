import { describe, it, expect, beforeEach, vi, afterEach } from 'vitest';
import { renderHook, waitFor, act } from '@testing-library/react';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import * as React from 'react';
import { useAutoSave, useSaveIndicator } from '@/hooks/website/useAutoSave';
import type { WebsitePage } from '@/types/models';

// Mock the API
vi.mock('@/lib/api/website', () => ({
  websiteApi: {
    updatePage: vi.fn(),
  },
}));

// Mock sonner
vi.mock('sonner', () => ({
  toast: {
    success: vi.fn(),
    error: vi.fn(),
    info: vi.fn(),
  },
}));

// Create a wrapper with QueryClient
const createWrapper = () => {
  const queryClient = new QueryClient({
    defaultOptions: {
      queries: {
        retry: false,
      },
      mutations: {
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

const mockPage: WebsitePage = {
  id: 'page-123',
  websiteId: 'web-456',
  title: 'Home Page',
  slug: 'home',
  pageType: 'HOME',
  status: 'DRAFT',
  isInNavigation: true,
  sortOrder: 0,
  version: 1,
  content: { sections: [] },
  seo: {},
  hierarchy: {},
  navigation: { isInNavigation: true, sortOrder: 0 },
  updatedAt: new Date().toISOString(),
  createdAt: new Date().toISOString(),
};

describe('useAutoSave', () => {
  beforeEach(() => {
    vi.useFakeTimers();
    vi.clearAllMocks();
  });

  afterEach(() => {
    vi.useRealTimers();
  });

  it('should initialize with idle status', () => {
    const getContent = vi.fn().mockReturnValue({ title: 'Test' });

    const { result } = renderHook(
      () => useAutoSave('web-456', 'page-123', getContent, { enabled: false }),
      { wrapper: createWrapper() }
    );

    expect(result.current.status).toBe('idle');
    expect(result.current.hasUnsavedChanges).toBe(false);
    expect(result.current.lastSavedAt).toBeNull();
  });

  it('should track unsaved changes when markChanged is called', () => {
    const getContent = vi.fn().mockReturnValue({ title: 'Test' });

    const { result } = renderHook(
      () => useAutoSave('web-456', 'page-123', getContent, { enabled: false }),
      { wrapper: createWrapper() }
    );

    act(() => {
      result.current.markChanged();
    });

    expect(result.current.hasUnsavedChanges).toBe(true);
  });

  it('should reset changes tracking', () => {
    const getContent = vi.fn().mockReturnValue({ title: 'Test' });

    const { result } = renderHook(
      () => useAutoSave('web-456', 'page-123', getContent, { enabled: false }),
      { wrapper: createWrapper() }
    );

    act(() => {
      result.current.markChanged();
    });

    expect(result.current.hasUnsavedChanges).toBe(true);

    act(() => {
      result.current.resetChanges();
    });

    expect(result.current.hasUnsavedChanges).toBe(false);
    expect(result.current.status).toBe('idle');
  });

  it('should call save when triggered manually', async () => {
    const { websiteApi } = await import('@/lib/api/website');
    const mockUpdatedPage = { ...mockPage, version: 2 };
    vi.mocked(websiteApi.updatePage).mockResolvedValue(mockUpdatedPage);

    const getContent = vi.fn().mockReturnValue({ title: 'Updated Title' });

    const { result } = renderHook(
      () => useAutoSave('web-456', 'page-123', getContent, { enabled: true }),
      { wrapper: createWrapper() }
    );

    // Mark as changed first
    act(() => {
      result.current.markChanged();
    });

    // Trigger manual save
    await act(async () => {
      await result.current.save();
    });

    expect(websiteApi.updatePage).toHaveBeenCalledWith('web-456', 'page-123', {
      title: 'Updated Title',
    });
  });

  it('should not save when there are no unsaved changes', async () => {
    const { websiteApi } = await import('@/lib/api/website');

    const getContent = vi.fn().mockReturnValue({ title: 'Test' });

    const { result } = renderHook(
      () => useAutoSave('web-456', 'page-123', getContent, { enabled: false }),
      { wrapper: createWrapper() }
    );

    // Try to save without any changes
    await act(async () => {
      await result.current.save();
    });

    expect(websiteApi.updatePage).not.toHaveBeenCalled();
  });

  it('should update status to saved on successful save', async () => {
    const { websiteApi } = await import('@/lib/api/website');
    const mockUpdatedPage = { ...mockPage, version: 2 };
    vi.mocked(websiteApi.updatePage).mockResolvedValue(mockUpdatedPage);

    const getContent = vi.fn().mockReturnValue({ title: 'Updated' });

    const { result } = renderHook(
      () => useAutoSave('web-456', 'page-123', getContent, { enabled: true }),
      { wrapper: createWrapper() }
    );

    act(() => {
      result.current.markChanged();
    });

    await act(async () => {
      await result.current.save();
    });

    expect(result.current.status).toBe('saved');
    expect(result.current.hasUnsavedChanges).toBe(false);
    expect(result.current.lastSavedAt).not.toBeNull();
  });

  it('should update status to error on failed save', async () => {
    const { websiteApi } = await import('@/lib/api/website');
    vi.mocked(websiteApi.updatePage).mockRejectedValue(new Error('Network error'));

    const getContent = vi.fn().mockReturnValue({ title: 'Updated' });

    const { result } = renderHook(
      () => useAutoSave('web-456', 'page-123', getContent, { enabled: true }),
      { wrapper: createWrapper() }
    );

    act(() => {
      result.current.markChanged();
    });

    await act(async () => {
      try {
        await result.current.save();
      } catch {
        // Expected error
      }
    });

    expect(result.current.status).toBe('error');
  });
});

describe('useSaveIndicator', () => {
  it('should return "Saving..." message when status is saving', () => {
    const { result } = renderHook(() =>
      useSaveIndicator({
        status: 'saving',
        lastSavedAt: null,
        hasUnsavedChanges: true,
      })
    );

    expect(result.current.message).toBe('Saving...');
  });

  it('should return "All changes saved" when status is saved', () => {
    const { result } = renderHook(() =>
      useSaveIndicator({
        status: 'saved',
        lastSavedAt: new Date(),
        hasUnsavedChanges: false,
      })
    );

    expect(result.current.message).toBe('All changes saved');
  });

  it('should return "Unsaved changes" when there are unsaved changes', () => {
    const { result } = renderHook(() =>
      useSaveIndicator({
        status: 'idle',
        lastSavedAt: null,
        hasUnsavedChanges: true,
      })
    );

    expect(result.current.message).toBe('Unsaved changes');
  });

  it('should return "Failed to save" when status is error', () => {
    const { result } = renderHook(() =>
      useSaveIndicator({
        status: 'error',
        lastSavedAt: null,
        hasUnsavedChanges: true,
      })
    );

    expect(result.current.message).toBe('Failed to save');
  });

  it('should return "Conflict detected" when status is conflict', () => {
    const { result } = renderHook(() =>
      useSaveIndicator({
        status: 'conflict',
        lastSavedAt: null,
        hasUnsavedChanges: true,
      })
    );

    expect(result.current.message).toBe('Conflict detected');
  });

  it('should return correct color for each status', () => {
    const testCases = [
      { status: 'saving' as const, expected: 'text-muted-foreground' },
      { status: 'saved' as const, expected: 'text-green-600 dark:text-green-400' },
      { status: 'error' as const, expected: 'text-destructive' },
      { status: 'conflict' as const, expected: 'text-yellow-600 dark:text-yellow-400' },
    ];

    for (const { status, expected } of testCases) {
      const { result } = renderHook(() =>
        useSaveIndicator({
          status,
          lastSavedAt: null,
          hasUnsavedChanges: false,
        })
      );

      expect(result.current.color).toBe(expected);
    }
  });

  it('should show indicator when there are unsaved changes', () => {
    const { result } = renderHook(() =>
      useSaveIndicator({
        status: 'idle',
        lastSavedAt: null,
        hasUnsavedChanges: true,
      })
    );

    expect(result.current.showIndicator).toBe(true);
  });

  it('should show indicator when lastSavedAt is set', () => {
    const { result } = renderHook(() =>
      useSaveIndicator({
        status: 'idle',
        lastSavedAt: new Date(),
        hasUnsavedChanges: false,
      })
    );

    expect(result.current.showIndicator).toBe(true);
  });
});
