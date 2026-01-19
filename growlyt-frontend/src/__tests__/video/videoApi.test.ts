/**
 * Video Engine API Client Tests - MOD-18
 * Test suite for video module API client
 */
import { vi, describe, it, expect, beforeEach, afterEach } from 'vitest';
import {
  avatarApi,
  voiceApi,
  videoProjectApi,
  shortFormApi,
  videoPublishingApi,
  videoAnalyticsApi,
  aiProviderApi,
  lipSyncApi,
} from '@/lib/api/video';
import { api } from '@/lib/api/client';

// Mock the base API client
vi.mock('@/lib/api/client', () => ({
  api: {
    get: vi.fn(),
    post: vi.fn(),
    put: vi.fn(),
    delete: vi.fn(),
  },
}));

const mockOrgId = 'org-123';

describe('Video API Client', () => {
  beforeEach(() => {
    vi.clearAllMocks();
  });

  afterEach(() => {
    vi.resetAllMocks();
  });

  describe('avatarApi', () => {
    it('should list avatars', async () => {
      const mockResponse = [{ id: 'avatar-1', name: 'Test Avatar' }];
      (api.get as ReturnType<typeof vi.fn>).mockResolvedValue(mockResponse);

      const result = await avatarApi.list(mockOrgId);

      expect(api.get).toHaveBeenCalledWith(`/organizations/${mockOrgId}/video/avatars`);
      expect(result).toEqual(mockResponse);
    });

    it('should list stock avatars', async () => {
      const mockResponse = [{ id: 'stock-1', name: 'Stock Avatar' }];
      (api.get as ReturnType<typeof vi.fn>).mockResolvedValue(mockResponse);

      const result = await avatarApi.listStock(mockOrgId);

      expect(api.get).toHaveBeenCalledWith(`/organizations/${mockOrgId}/video/avatars/stock`);
      expect(result).toEqual(mockResponse);
    });

    it('should create avatar', async () => {
      const createData = { name: 'New Avatar', type: 'CUSTOM' };
      const mockResponse = { id: 'new-avatar', ...createData };
      (api.post as ReturnType<typeof vi.fn>).mockResolvedValue(mockResponse);

      const result = await avatarApi.create(mockOrgId, createData);

      expect(api.post).toHaveBeenCalledWith(
        `/organizations/${mockOrgId}/video/avatars`,
        createData
      );
      expect(result).toEqual(mockResponse);
    });

    it('should analyze photo', async () => {
      const photoUrl = 'https://example.com/photo.jpg';
      const mockResponse = { suitable: true, qualityScore: 90 };
      (api.post as ReturnType<typeof vi.fn>).mockResolvedValue(mockResponse);

      const result = await avatarApi.analyzePhoto(mockOrgId, photoUrl);

      expect(api.post).toHaveBeenCalledWith(
        `/organizations/${mockOrgId}/video/avatars/analyze-photo`,
        { photoUrl }
      );
      expect(result).toEqual(mockResponse);
    });
  });

  describe('voiceApi', () => {
    it('should list voices', async () => {
      const mockResponse = [{ id: 'voice-1', name: 'Test Voice' }];
      (api.get as ReturnType<typeof vi.fn>).mockResolvedValue(mockResponse);

      const result = await voiceApi.list(mockOrgId);

      expect(api.get).toHaveBeenCalledWith(`/organizations/${mockOrgId}/video/voices`);
      expect(result).toEqual(mockResponse);
    });

    it('should clone voice', async () => {
      const cloneData = {
        name: 'Cloned Voice',
        sampleAudioUrl: 'https://example.com/audio.wav',
        language: 'en-US',
      };
      const mockResponse = { id: 'cloned-1', ...cloneData, isCloned: true };
      (api.post as ReturnType<typeof vi.fn>).mockResolvedValue(mockResponse);

      const result = await voiceApi.clone(mockOrgId, cloneData);

      expect(api.post).toHaveBeenCalledWith(
        `/organizations/${mockOrgId}/video/voices/clone`,
        cloneData
      );
      expect(result).toEqual(mockResponse);
    });

    it('should synthesize voice', async () => {
      const voiceId = 'voice-1';
      const synthesizeData = { text: 'Hello world', speed: 1.0 };
      const mockResponse = { audioUrl: 'https://example.com/output.wav', durationSeconds: 2.5 };
      (api.post as ReturnType<typeof vi.fn>).mockResolvedValue(mockResponse);

      const result = await voiceApi.synthesize(mockOrgId, voiceId, synthesizeData);

      expect(api.post).toHaveBeenCalledWith(
        `/organizations/${mockOrgId}/video/voices/${voiceId}/synthesize`,
        synthesizeData
      );
      expect(result).toEqual(mockResponse);
    });
  });

  describe('videoProjectApi', () => {
    it('should list projects with pagination', async () => {
      const params = { page: 0, size: 20, status: 'DRAFT' };
      const mockResponse = { content: [], totalElements: 0 };
      (api.get as ReturnType<typeof vi.fn>).mockResolvedValue(mockResponse);

      const result = await videoProjectApi.list(mockOrgId, params);

      expect(api.get).toHaveBeenCalledWith(
        `/organizations/${mockOrgId}/video/projects`,
        { params }
      );
      expect(result).toEqual(mockResponse);
    });

    it('should create project from article', async () => {
      const createData = { articleId: 'article-1', videoType: 'TALKING_HEAD' };
      const mockResponse = { id: 'project-1', title: 'From Article' };
      (api.post as ReturnType<typeof vi.fn>).mockResolvedValue(mockResponse);

      const result = await videoProjectApi.createFromArticle(mockOrgId, createData);

      expect(api.post).toHaveBeenCalledWith(
        `/organizations/${mockOrgId}/video/projects/from-article`,
        createData
      );
      expect(result).toEqual(mockResponse);
    });

    it('should start video generation', async () => {
      const projectId = 'project-1';
      const mockResponse = { projectId, status: 'GENERATING', progress: 0 };
      (api.post as ReturnType<typeof vi.fn>).mockResolvedValue(mockResponse);

      const result = await videoProjectApi.startGeneration(mockOrgId, projectId);

      expect(api.post).toHaveBeenCalledWith(
        `/organizations/${mockOrgId}/video/projects/${projectId}/generate`
      );
      expect(result).toEqual(mockResponse);
    });

    it('should get generation status', async () => {
      const projectId = 'project-1';
      const mockResponse = { projectId, status: 'GENERATING', progress: 50 };
      (api.get as ReturnType<typeof vi.fn>).mockResolvedValue(mockResponse);

      const result = await videoProjectApi.getGenerationStatus(mockOrgId, projectId);

      expect(api.get).toHaveBeenCalledWith(
        `/organizations/${mockOrgId}/video/projects/${projectId}/generate/status`
      );
      expect(result).toEqual(mockResponse);
    });
  });

  describe('shortFormApi', () => {
    it('should list short-form videos', async () => {
      const mockResponse = { content: [], totalElements: 0 };
      (api.get as ReturnType<typeof vi.fn>).mockResolvedValue(mockResponse);

      const result = await shortFormApi.list(mockOrgId);

      expect(api.get).toHaveBeenCalledWith(
        `/organizations/${mockOrgId}/video/shorts`,
        { params: undefined }
      );
      expect(result).toEqual(mockResponse);
    });

    it('should analyze hook text', async () => {
      const hookData = { hookText: 'Amazing hook!', platforms: ['TIKTOK'] };
      const mockResponse = { score: 85, suggestions: [] };
      (api.post as ReturnType<typeof vi.fn>).mockResolvedValue(mockResponse);

      const result = await shortFormApi.analyzeHook(mockOrgId, hookData);

      expect(api.post).toHaveBeenCalledWith(
        `/organizations/${mockOrgId}/video/shorts/analyze-hook`,
        hookData
      );
      expect(result).toEqual(mockResponse);
    });
  });

  describe('videoPublishingApi', () => {
    it('should list platform connections', async () => {
      const mockResponse = [{ id: 'conn-1', platform: 'YOUTUBE', isConnected: true }];
      (api.get as ReturnType<typeof vi.fn>).mockResolvedValue(mockResponse);

      const result = await videoPublishingApi.listConnections(mockOrgId);

      expect(api.get).toHaveBeenCalledWith(
        `/organizations/${mockOrgId}/video/publishing/connections`
      );
      expect(result).toEqual(mockResponse);
    });

    it('should connect platform', async () => {
      const connectData = { platform: 'YOUTUBE', accessToken: 'token123' };
      const mockResponse = { id: 'conn-new', platform: 'YOUTUBE', isConnected: true };
      (api.post as ReturnType<typeof vi.fn>).mockResolvedValue(mockResponse);

      const result = await videoPublishingApi.connectPlatform(mockOrgId, connectData);

      expect(api.post).toHaveBeenCalledWith(
        `/organizations/${mockOrgId}/video/publishing/connections`,
        connectData
      );
      expect(result).toEqual(mockResponse);
    });

    it('should publish video', async () => {
      const publishData = {
        projectId: 'project-1',
        platform: 'YOUTUBE',
        title: 'Test Video',
      };
      const mockResponse = { id: 'pub-1', status: 'UPLOADING' };
      (api.post as ReturnType<typeof vi.fn>).mockResolvedValue(mockResponse);

      const result = await videoPublishingApi.publishVideo(mockOrgId, publishData);

      expect(api.post).toHaveBeenCalledWith(
        `/organizations/${mockOrgId}/video/publishing/publish`,
        publishData
      );
      expect(result).toEqual(mockResponse);
    });
  });

  describe('videoAnalyticsApi', () => {
    it('should get analytics with period', async () => {
      const period = '30d';
      const mockResponse = { totalViews: 1000 };
      (api.get as ReturnType<typeof vi.fn>).mockResolvedValue(mockResponse);

      const result = await videoAnalyticsApi.getAnalytics(mockOrgId, period);

      expect(api.get).toHaveBeenCalledWith(
        `/organizations/${mockOrgId}/video/analytics`,
        { params: { period } }
      );
      expect(result).toEqual(mockResponse);
    });

    it('should sync analytics', async () => {
      const mockResponse = { syncedSuccessfully: 5, failedToSync: 0 };
      (api.post as ReturnType<typeof vi.fn>).mockResolvedValue(mockResponse);

      const result = await videoAnalyticsApi.syncAnalytics(mockOrgId);

      expect(api.post).toHaveBeenCalledWith(
        `/organizations/${mockOrgId}/video/analytics/sync`
      );
      expect(result).toEqual(mockResponse);
    });
  });

  describe('aiProviderApi', () => {
    it('should list providers', async () => {
      const mockResponse = [{ id: 'prov-1', name: 'Chatterbox' }];
      (api.get as ReturnType<typeof vi.fn>).mockResolvedValue(mockResponse);

      const result = await aiProviderApi.list(mockOrgId);

      expect(api.get).toHaveBeenCalledWith(`/organizations/${mockOrgId}/video/providers`);
      expect(result).toEqual(mockResponse);
    });

    it('should test provider', async () => {
      const providerId = 'prov-1';
      const mockResponse = { success: true, latencyMs: 150 };
      (api.post as ReturnType<typeof vi.fn>).mockResolvedValue(mockResponse);

      const result = await aiProviderApi.test(mockOrgId, providerId);

      expect(api.post).toHaveBeenCalledWith(
        `/organizations/${mockOrgId}/video/providers/${providerId}/test`
      );
      expect(result).toEqual(mockResponse);
    });

    it('should set active provider', async () => {
      const providerId = 'prov-1';
      const capability = 'TTS';
      const mockResponse = { id: providerId, isDefault: true };
      (api.post as ReturnType<typeof vi.fn>).mockResolvedValue(mockResponse);

      const result = await aiProviderApi.setActive(mockOrgId, providerId, capability);

      expect(api.post).toHaveBeenCalledWith(
        `/organizations/${mockOrgId}/video/providers/${providerId}/set-active`,
        { capability }
      );
      expect(result).toEqual(mockResponse);
    });
  });

  describe('lipSyncApi', () => {
    it('should list lip-sync providers', async () => {
      const mockResponse = [{ id: 'ls-1', name: 'Hallo3' }];
      (api.get as ReturnType<typeof vi.fn>).mockResolvedValue(mockResponse);

      const result = await lipSyncApi.listProviders(mockOrgId);

      expect(api.get).toHaveBeenCalledWith(
        `/organizations/${mockOrgId}/video/lipsync/providers`
      );
      expect(result).toEqual(mockResponse);
    });

    it('should generate lip-sync video', async () => {
      const generateData = {
        inputType: 'PHOTO' as const,
        inputUrl: 'https://example.com/photo.jpg',
        audioSource: {
          type: 'TEXT' as const,
          text: 'Hello world',
          voiceId: 'voice-1',
        },
      };
      const mockResponse = { jobId: 'job-1', status: 'PENDING' };
      (api.post as ReturnType<typeof vi.fn>).mockResolvedValue(mockResponse);

      const result = await lipSyncApi.generate(mockOrgId, generateData);

      expect(api.post).toHaveBeenCalledWith(
        `/organizations/${mockOrgId}/video/lipsync/generate`,
        generateData
      );
      expect(result).toEqual(mockResponse);
    });

    it('should translate video', async () => {
      const translateData = {
        inputUrl: 'https://example.com/video.mp4',
        sourceLanguage: 'en',
        targetLanguage: 'es',
        voiceCloning: true,
      };
      const mockResponse = { jobId: 'job-2', status: 'PENDING' };
      (api.post as ReturnType<typeof vi.fn>).mockResolvedValue(mockResponse);

      const result = await lipSyncApi.translate(mockOrgId, translateData);

      expect(api.post).toHaveBeenCalledWith(
        `/organizations/${mockOrgId}/video/lipsync/translate`,
        translateData
      );
      expect(result).toEqual(mockResponse);
    });
  });
});
