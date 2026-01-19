/**
 * Video Engine Hooks Tests - MOD-18
 * Test suite for video module React Query hooks
 */
import { renderHook, waitFor, act } from '@testing-library/react';
import { QueryClient, QueryClientProvider } from '@tanstack/react-query';
import { vi, describe, it, expect, beforeEach, afterEach } from 'vitest';
import * as React from 'react';

import {
  useAvatars,
  useStockAvatars,
  useCreateAvatar,
  useDeleteAvatar,
  useVideoProjects,
  useVideoStats,
  useCreateVideoProject,
  useShortForms,
  useCreateShortForm,
  useAiProviders,
  useVideoAnalytics,
} from '@/hooks/useVideo';
import { avatarApi, videoProjectApi, shortFormApi, aiProviderApi, videoAnalyticsApi } from '@/lib/api/video';
import { useAuthStore } from '@/stores/authStore';
import type { Avatar, VideoProject, ShortForm, AiProvider } from '@/types/video';

// Mock the API modules
vi.mock('@/lib/api/video', () => ({
  avatarApi: {
    list: vi.fn(),
    listStock: vi.fn(),
    create: vi.fn(),
    delete: vi.fn(),
  },
  videoProjectApi: {
    list: vi.fn(),
    getStats: vi.fn(),
    create: vi.fn(),
  },
  shortFormApi: {
    list: vi.fn(),
    create: vi.fn(),
  },
  aiProviderApi: {
    list: vi.fn(),
  },
  videoAnalyticsApi: {
    getAnalytics: vi.fn(),
  },
}));

// Mock auth store
vi.mock('@/stores/authStore', () => ({
  useAuthStore: vi.fn(),
}));

// Mock toast
vi.mock('sonner', () => ({
  toast: {
    success: vi.fn(),
    error: vi.fn(),
  },
}));

const mockOrganization = { id: 'org-123', name: 'Test Org' };

const createWrapper = () => {
  const queryClient = new QueryClient({
    defaultOptions: {
      queries: {
        retry: false,
      },
    },
  });

  return function Wrapper({ children }: { children: React.ReactNode }) {
    return React.createElement(QueryClientProvider, { client: queryClient }, children);
  };
};

describe('Video Hooks', () => {
  beforeEach(() => {
    vi.clearAllMocks();
    (useAuthStore as unknown as ReturnType<typeof vi.fn>).mockReturnValue(mockOrganization);
  });

  afterEach(() => {
    vi.resetAllMocks();
  });

  describe('useAvatars', () => {
    const mockAvatars: Avatar[] = [
      {
        id: 'avatar-1',
        name: 'Professional Sarah',
        type: 'REALISTIC',
        gender: 'female',
        thumbnailUrl: 'https://example.com/sarah.jpg',
        isStock: true,
        isCustom: false,
        isEnabled: true,
        createdAt: '2025-01-01T00:00:00Z',
      },
      {
        id: 'avatar-2',
        name: 'Custom Avatar',
        type: 'CUSTOM',
        photoUrl: 'https://example.com/custom.jpg',
        isStock: false,
        isCustom: true,
        isEnabled: true,
        createdAt: '2025-01-02T00:00:00Z',
      },
    ];

    it('should fetch avatars successfully', async () => {
      (avatarApi.list as ReturnType<typeof vi.fn>).mockResolvedValue(mockAvatars);

      const { result } = renderHook(() => useAvatars(), {
        wrapper: createWrapper(),
      });

      await waitFor(() => {
        expect(result.current.isSuccess).toBe(true);
      });

      expect(result.current.data).toEqual(mockAvatars);
      expect(avatarApi.list).toHaveBeenCalledWith('org-123');
    });

    it('should handle fetch error', async () => {
      (avatarApi.list as ReturnType<typeof vi.fn>).mockRejectedValue(new Error('API Error'));

      const { result } = renderHook(() => useAvatars(), {
        wrapper: createWrapper(),
      });

      await waitFor(() => {
        expect(result.current.isError).toBe(true);
      });
    });
  });

  describe('useStockAvatars', () => {
    const mockStockAvatars: Avatar[] = [
      {
        id: 'stock-1',
        name: 'Stock Avatar 1',
        type: 'REALISTIC',
        isStock: true,
        isCustom: false,
        isEnabled: true,
        createdAt: '2025-01-01T00:00:00Z',
      },
    ];

    it('should fetch stock avatars', async () => {
      (avatarApi.listStock as ReturnType<typeof vi.fn>).mockResolvedValue(mockStockAvatars);

      const { result } = renderHook(() => useStockAvatars(), {
        wrapper: createWrapper(),
      });

      await waitFor(() => {
        expect(result.current.isSuccess).toBe(true);
      });

      expect(result.current.data).toEqual(mockStockAvatars);
    });
  });

  describe('useCreateAvatar', () => {
    it('should create avatar successfully', async () => {
      const newAvatar: Avatar = {
        id: 'new-avatar',
        name: 'New Avatar',
        type: 'CUSTOM',
        isStock: false,
        isCustom: true,
        isEnabled: true,
        createdAt: '2025-01-03T00:00:00Z',
      };

      (avatarApi.create as ReturnType<typeof vi.fn>).mockResolvedValue(newAvatar);

      const { result } = renderHook(() => useCreateAvatar(), {
        wrapper: createWrapper(),
      });

      await act(async () => {
        await result.current.mutateAsync({
          name: 'New Avatar',
          type: 'CUSTOM',
          isCustom: true,
        });
      });

      expect(avatarApi.create).toHaveBeenCalledWith('org-123', {
        name: 'New Avatar',
        type: 'CUSTOM',
        isCustom: true,
      });
    });
  });

  describe('useVideoProjects', () => {
    const mockProjects = {
      content: [
        {
          id: 'project-1',
          title: 'Marketing Video',
          videoType: 'TALKING_HEAD',
          status: 'DRAFT',
          createdAt: '2025-01-01T00:00:00Z',
        },
      ],
      totalElements: 1,
      totalPages: 1,
      page: 0,
      size: 20,
    };

    it('should fetch video projects', async () => {
      (videoProjectApi.list as ReturnType<typeof vi.fn>).mockResolvedValue(mockProjects);

      const { result } = renderHook(() => useVideoProjects(), {
        wrapper: createWrapper(),
      });

      await waitFor(() => {
        expect(result.current.isSuccess).toBe(true);
      });

      expect(result.current.data).toEqual(mockProjects);
    });
  });

  describe('useVideoStats', () => {
    const mockStats = {
      totalProjects: 10,
      draftProjects: 3,
      generatingProjects: 2,
      readyProjects: 4,
      publishedProjects: 1,
      failedProjects: 0,
    };

    it('should fetch video stats', async () => {
      (videoProjectApi.getStats as ReturnType<typeof vi.fn>).mockResolvedValue(mockStats);

      const { result } = renderHook(() => useVideoStats(), {
        wrapper: createWrapper(),
      });

      await waitFor(() => {
        expect(result.current.isSuccess).toBe(true);
      });

      expect(result.current.data).toEqual(mockStats);
    });
  });

  describe('useShortForms', () => {
    const mockShortForms = {
      content: [
        {
          id: 'short-1',
          hookText: 'Amazing hook!',
          script: 'Short video script',
          targetPlatforms: ['TIKTOK'],
          status: 'PENDING',
          createdAt: '2025-01-01T00:00:00Z',
        },
      ],
      totalElements: 1,
      totalPages: 1,
      page: 0,
      size: 20,
    };

    it('should fetch short-form videos', async () => {
      (shortFormApi.list as ReturnType<typeof vi.fn>).mockResolvedValue(mockShortForms);

      const { result } = renderHook(() => useShortForms(), {
        wrapper: createWrapper(),
      });

      await waitFor(() => {
        expect(result.current.isSuccess).toBe(true);
      });

      expect(result.current.data).toEqual(mockShortForms);
    });
  });

  describe('useAiProviders', () => {
    const mockProviders: AiProvider[] = [
      {
        id: 'provider-1',
        name: 'Chatterbox TTS',
        providerType: 'TTS',
        providerCode: 'CHATTERBOX',
        tier: 'FREE_CLOUD',
        qualityScore: 95,
        isEnabled: true,
        isFallback: false,
        priority: 1,
        supports4k: false,
        supportsGestures: false,
        supportsEmotions: true,
        supportsInstantPhoto: false,
        supportsVoiceCloning: true,
        supportsStreaming: true,
      },
    ];

    it('should fetch AI providers', async () => {
      (aiProviderApi.list as ReturnType<typeof vi.fn>).mockResolvedValue(mockProviders);

      const { result } = renderHook(() => useAiProviders(), {
        wrapper: createWrapper(),
      });

      await waitFor(() => {
        expect(result.current.isSuccess).toBe(true);
      });

      expect(result.current.data).toEqual(mockProviders);
    });
  });

  describe('useVideoAnalytics', () => {
    const mockAnalytics = {
      totalViews: 10000,
      totalLikes: 500,
      totalComments: 100,
      totalShares: 50,
      avgWatchTime: 120,
      videosPublished: 5,
      viewsChange: 10.5,
      engagementChange: 5.2,
      watchTimeChange: 8.3,
      subscribersGained: 25,
      platformBreakdown: [],
      topVideos: [],
    };

    it('should fetch video analytics', async () => {
      (videoAnalyticsApi.getAnalytics as ReturnType<typeof vi.fn>).mockResolvedValue(mockAnalytics);

      const { result } = renderHook(() => useVideoAnalytics('30d'), {
        wrapper: createWrapper(),
      });

      await waitFor(() => {
        expect(result.current.isSuccess).toBe(true);
      });

      expect(result.current.data).toEqual(mockAnalytics);
      expect(videoAnalyticsApi.getAnalytics).toHaveBeenCalledWith('org-123', '30d');
    });
  });
});

describe('Video Hook Query Keys', () => {
  it('should have unique query keys for different resources', () => {
    // Import the query keys
    const { videoQueryKeys } = require('@/hooks/useVideo');

    const orgId = 'org-123';

    // Verify query keys are unique
    const avatarKey = videoQueryKeys.avatars.list(orgId);
    const voiceKey = videoQueryKeys.voices.list(orgId);
    const projectKey = videoQueryKeys.projects.list(orgId);
    const shortsKey = videoQueryKeys.shorts.list(orgId);

    expect(avatarKey).not.toEqual(voiceKey);
    expect(avatarKey).not.toEqual(projectKey);
    expect(projectKey).not.toEqual(shortsKey);
  });
});
