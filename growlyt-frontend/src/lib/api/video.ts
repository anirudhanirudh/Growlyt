/**
 * Video Engine API Client - MOD-18
 * API methods for AI video content generation and management
 */
import { api } from './client';
import type {
  Avatar,
  VoiceProfile,
  VideoProject,
  VideoScene,
  ShortForm,
  PublishedVideo,
  PlatformConnection,
  AiProvider,
  VideoAnalytics,
  LipSyncJob,
  VideoGenerationStatus,
  VideoStats,
  HookAnalysis,
  PhotoAnalysis,
  ProviderUsage,
  PerformanceInsights,
} from '@/types/video';
import type { PagedResponse } from '@/types/api';

// ============================================
// Avatar API
// ============================================

export const avatarApi = {
  list: (orgId: string) =>
    api.get<Avatar[]>(`/organizations/${orgId}/video/avatars`),

  listPaged: (
    orgId: string,
    params?: { type?: string; gender?: string; style?: string; page?: number; size?: number }
  ) =>
    api.get<PagedResponse<Avatar>>(`/organizations/${orgId}/video/avatars/paged`, { params }),

  listStock: (orgId: string) =>
    api.get<Avatar[]>(`/organizations/${orgId}/video/avatars/stock`),

  get: (orgId: string, id: string) =>
    api.get<Avatar>(`/organizations/${orgId}/video/avatars/${id}`),

  create: (orgId: string, data: CreateAvatarRequest) =>
    api.post<Avatar>(`/organizations/${orgId}/video/avatars`, data),

  update: (orgId: string, id: string, data: UpdateAvatarRequest) =>
    api.put<Avatar>(`/organizations/${orgId}/video/avatars/${id}`, data),

  delete: (orgId: string, id: string) =>
    api.delete<void>(`/organizations/${orgId}/video/avatars/${id}`),

  analyzePhoto: (orgId: string, photoUrl: string) =>
    api.post<PhotoAnalysis>(`/organizations/${orgId}/video/avatars/analyze-photo`, { photoUrl }),

  getProviders: (orgId: string) =>
    api.get<AiProvider[]>(`/organizations/${orgId}/video/avatars/providers`),
};

// ============================================
// Voice API
// ============================================

export const voiceApi = {
  list: (orgId: string) =>
    api.get<VoiceProfile[]>(`/organizations/${orgId}/video/voices`),

  listPaged: (
    orgId: string,
    params?: { language?: string; gender?: string; providerCode?: string; page?: number; size?: number }
  ) =>
    api.get<PagedResponse<VoiceProfile>>(`/organizations/${orgId}/video/voices/paged`, { params }),

  listStock: (orgId: string) =>
    api.get<VoiceProfile[]>(`/organizations/${orgId}/video/voices/stock`),

  get: (orgId: string, id: string) =>
    api.get<VoiceProfile>(`/organizations/${orgId}/video/voices/${id}`),

  create: (orgId: string, data: CreateVoiceRequest) =>
    api.post<VoiceProfile>(`/organizations/${orgId}/video/voices`, data),

  clone: (orgId: string, data: CloneVoiceRequest) =>
    api.post<VoiceProfile>(`/organizations/${orgId}/video/voices/clone`, data),

  update: (orgId: string, id: string, data: CreateVoiceRequest) =>
    api.put<VoiceProfile>(`/organizations/${orgId}/video/voices/${id}`, data),

  delete: (orgId: string, id: string) =>
    api.delete<void>(`/organizations/${orgId}/video/voices/${id}`),

  synthesize: (orgId: string, id: string, data: SynthesizeVoiceRequest) =>
    api.post<{ audioUrl: string; durationSeconds: number }>(`/organizations/${orgId}/video/voices/${id}/synthesize`, data),
};

// ============================================
// Video Project API
// ============================================

export const videoProjectApi = {
  list: (
    orgId: string,
    params?: { status?: string; videoType?: string; search?: string; page?: number; size?: number }
  ) =>
    api.get<PagedResponse<VideoProject>>(`/organizations/${orgId}/video/projects`, { params }),

  getRecent: (orgId: string, limit?: number) =>
    api.get<VideoProject[]>(`/organizations/${orgId}/video/projects/recent`, {
      params: { limit: limit || 10 },
    }),

  getStats: (orgId: string) =>
    api.get<VideoStats>(`/organizations/${orgId}/video/projects/stats`),

  get: (orgId: string, id: string) =>
    api.get<VideoProject>(`/organizations/${orgId}/video/projects/${id}`),

  create: (orgId: string, data: CreateVideoProjectRequest) =>
    api.post<VideoProject>(`/organizations/${orgId}/video/projects`, data),

  createFromArticle: (orgId: string, data: CreateFromArticleRequest) =>
    api.post<VideoProject>(`/organizations/${orgId}/video/projects/from-article`, data),

  update: (orgId: string, id: string, data: CreateVideoProjectRequest) =>
    api.put<VideoProject>(`/organizations/${orgId}/video/projects/${id}`, data),

  delete: (orgId: string, id: string) =>
    api.delete<void>(`/organizations/${orgId}/video/projects/${id}`),

  // Generation
  startGeneration: (orgId: string, id: string) =>
    api.post<VideoGenerationStatus>(`/organizations/${orgId}/video/projects/${id}/generate`),

  getGenerationStatus: (orgId: string, id: string) =>
    api.get<VideoGenerationStatus>(`/organizations/${orgId}/video/projects/${id}/generate/status`),

  cancelGeneration: (orgId: string, id: string) =>
    api.post<void>(`/organizations/${orgId}/video/projects/${id}/generate/cancel`),

  // Scenes
  listScenes: (orgId: string, projectId: string) =>
    api.get<VideoScene[]>(`/organizations/${orgId}/video/projects/${projectId}/scenes`),

  addScene: (orgId: string, projectId: string, data: CreateVideoSceneRequest) =>
    api.post<VideoScene>(`/organizations/${orgId}/video/projects/${projectId}/scenes`, data),

  updateScene: (orgId: string, projectId: string, sceneId: string, data: CreateVideoSceneRequest) =>
    api.put<VideoScene>(`/organizations/${orgId}/video/projects/${projectId}/scenes/${sceneId}`, data),

  deleteScene: (orgId: string, projectId: string, sceneId: string) =>
    api.delete<void>(`/organizations/${orgId}/video/projects/${projectId}/scenes/${sceneId}`),
};

// ============================================
// Short-Form Video API
// ============================================

export const shortFormApi = {
  list: (orgId: string, params?: { status?: string; page?: number; size?: number }) =>
    api.get<PagedResponse<ShortForm>>(`/organizations/${orgId}/video/shorts`, { params }),

  get: (orgId: string, id: string) =>
    api.get<ShortForm>(`/organizations/${orgId}/video/shorts/${id}`),

  getStats: (orgId: string) =>
    api.get<{
      total: number;
      pending: number;
      generating: number;
      ready: number;
      published: number;
      failed: number;
    }>(`/organizations/${orgId}/video/shorts/stats`),

  create: (orgId: string, data: CreateShortFormRequest) =>
    api.post<ShortForm>(`/organizations/${orgId}/video/shorts`, data),

  generateFromArticle: (orgId: string, data: GenerateShortsFromArticleRequest) =>
    api.post<ShortForm[]>(`/organizations/${orgId}/video/shorts/from-article`, data),

  update: (orgId: string, id: string, data: CreateShortFormRequest) =>
    api.put<ShortForm>(`/organizations/${orgId}/video/shorts/${id}`, data),

  delete: (orgId: string, id: string) =>
    api.delete<void>(`/organizations/${orgId}/video/shorts/${id}`),

  startGeneration: (orgId: string, id: string) =>
    api.post<VideoGenerationStatus>(`/organizations/${orgId}/video/shorts/${id}/generate`),

  getGenerationStatus: (orgId: string, id: string) =>
    api.get<VideoGenerationStatus>(`/organizations/${orgId}/video/shorts/${id}/generate/status`),

  analyzeHook: (orgId: string, data: { hookText: string; platforms?: string[] }) =>
    api.post<HookAnalysis>(`/organizations/${orgId}/video/shorts/analyze-hook`, data),
};

// ============================================
// Video Publishing API
// ============================================

export const videoPublishingApi = {
  // Platform connections
  listConnections: (orgId: string) =>
    api.get<PlatformConnection[]>(`/organizations/${orgId}/video/publishing/connections`),

  listConnectedPlatforms: (orgId: string) =>
    api.get<PlatformConnection[]>(`/organizations/${orgId}/video/publishing/connections/connected`),

  getConnection: (orgId: string, id: string) =>
    api.get<PlatformConnection>(`/organizations/${orgId}/video/publishing/connections/${id}`),

  connectPlatform: (orgId: string, data: ConnectPlatformRequest) =>
    api.post<PlatformConnection>(`/organizations/${orgId}/video/publishing/connections`, data),

  disconnectPlatform: (orgId: string, id: string) =>
    api.delete<void>(`/organizations/${orgId}/video/publishing/connections/${id}`),

  testConnection: (orgId: string, id: string) =>
    api.post<{
      success: boolean;
      message: string;
      platform: string;
      channelName?: string;
      testedAt: string;
    }>(`/organizations/${orgId}/video/publishing/connections/${id}/test`),

  // Published videos
  listPublishedVideos: (orgId: string, params?: { platform?: string; page?: number; size?: number }) =>
    api.get<PagedResponse<PublishedVideo>>(`/organizations/${orgId}/video/publishing/videos`, { params }),

  getPublishedVideo: (orgId: string, id: string) =>
    api.get<PublishedVideo>(`/organizations/${orgId}/video/publishing/videos/${id}`),

  getTopPerforming: (orgId: string, limit?: number) =>
    api.get<PublishedVideo[]>(`/organizations/${orgId}/video/publishing/videos/top`, {
      params: { limit: limit || 10 },
    }),

  getPublicationsForProject: (orgId: string, projectId: string) =>
    api.get<PublishedVideo[]>(`/organizations/${orgId}/video/publishing/projects/${projectId}/publications`),

  publishVideo: (orgId: string, data: PublishVideoRequest) =>
    api.post<PublishedVideo>(`/organizations/${orgId}/video/publishing/publish`, data),

  getPublishStatus: (orgId: string, id: string) =>
    api.get<{
      id: string;
      projectId: string;
      platform: string;
      status: string;
      uploadProgress: number;
      platformVideoId?: string;
      platformUrl?: string;
      errorMessage?: string;
      publishedAt?: string;
    }>(`/organizations/${orgId}/video/publishing/videos/${id}/status`),

  republishVideo: (orgId: string, id: string) =>
    api.post<PublishedVideo>(`/organizations/${orgId}/video/publishing/videos/${id}/republish`),

  unpublishVideo: (orgId: string, id: string) =>
    api.delete<void>(`/organizations/${orgId}/video/publishing/videos/${id}`),
};

// ============================================
// Video Analytics API
// ============================================

export const videoAnalyticsApi = {
  getAnalytics: (orgId: string, period?: string) =>
    api.get<VideoAnalytics>(`/organizations/${orgId}/video/analytics`, {
      params: { period: period || '30d' },
    }),

  getVideoAnalytics: (orgId: string, videoId: string) =>
    api.get<{
      videoId: string;
      title: string;
      platform: string;
      platformUrl: string;
      publishedAt: string;
      totalViews: number;
      totalLikes: number;
      totalComments: number;
      totalShares: number;
      totalWatchTimeSeconds: number;
      avgViewDurationSeconds: number;
      avgViewPercentage: number;
      clickThroughRate: number;
      subscribersGained: number;
      subscribersLost: number;
      engagementRate: number;
      impressions: number;
      history: Array<{
        date: string;
        views: number;
        likes: number;
        comments: number;
        shares: number;
        watchTimeSeconds: number;
      }>;
      lastSyncedAt: string;
    }>(`/organizations/${orgId}/video/analytics/videos/${videoId}`),

  compareVideos: (orgId: string, videoIds: string[]) =>
    api.post<{
      videos: Array<{
        videoId: string;
        title: string;
        platform: string;
        views: number;
        likes: number;
        comments: number;
        watchTimeHours: number;
        engagementRate: number;
      }>;
      averageViews: number;
      averageEngagementRate: number;
    }>(`/organizations/${orgId}/video/analytics/compare`, videoIds),

  getInsights: (orgId: string, period?: string) =>
    api.get<PerformanceInsights>(`/organizations/${orgId}/video/analytics/insights`, {
      params: period ? { period } : undefined,
    }),

  syncAnalytics: (orgId: string) =>
    api.post<{
      totalVideos: number;
      syncedSuccessfully: number;
      failedToSync: number;
      syncedAt: string;
    }>(`/organizations/${orgId}/video/analytics/sync`),
};

// ============================================
// AI Provider API
// ============================================

export const aiProviderApi = {
  list: (orgId: string) =>
    api.get<AiProvider[]>(`/organizations/${orgId}/video/providers`),

  listByType: (orgId: string, type: string) =>
    api.get<AiProvider[]>(`/organizations/${orgId}/video/providers/type/${type}`),

  listAvailable: (orgId: string) =>
    api.get<Array<{
      code: string;
      name: string;
      description: string;
      type: string;
      tier: string;
      qualityScore: number;
      isFree: boolean;
    }>>(`/organizations/${orgId}/video/providers/available`),

  get: (orgId: string, id: string) =>
    api.get<AiProvider>(`/organizations/${orgId}/video/providers/${id}`),

  configure: (orgId: string, data: ConfigureProviderRequest) =>
    api.post<AiProvider>(`/organizations/${orgId}/video/providers`, data),

  test: (orgId: string, id: string) =>
    api.post<{
      success: boolean;
      message: string;
      latencyMs?: number;
      healthStatus: string;
      testedAt: string;
    }>(`/organizations/${orgId}/video/providers/${id}/test`),

  delete: (orgId: string, id: string) =>
    api.delete<void>(`/organizations/${orgId}/video/providers/${id}`),

  getUsage: (orgId: string, period?: string) =>
    api.get<ProviderUsage>(`/organizations/${orgId}/video/providers/usage`, {
      params: { period },
    }),

  setActive: (orgId: string, providerId: string, capability: string) =>
    api.post<AiProvider>(`/organizations/${orgId}/video/providers/${providerId}/set-active`, {
      capability,
    }),
};

// ============================================
// Lip-Sync API
// ============================================

export const lipSyncApi = {
  listProviders: (orgId: string) =>
    api.get<Array<{
      id: string;
      name: string;
      providerCode: string;
      tier: string;
      qualityScore: number;
      maxVideoLengthSeconds: number;
      supportsInstantPhoto: boolean;
      supportsEmotions: boolean;
      supportsGestures: boolean;
      supports4k: boolean;
      avgGenerationTimeSeconds: number;
      healthStatus: string;
    }>>(`/organizations/${orgId}/video/lipsync/providers`),

  generate: (orgId: string, data: LipSyncRequest) =>
    api.post<LipSyncJob>(`/organizations/${orgId}/video/lipsync/generate`, data),

  translate: (orgId: string, data: LipSyncTranslateRequest) =>
    api.post<LipSyncJob>(`/organizations/${orgId}/video/lipsync/translate`, data),

  getJobStatus: (orgId: string, jobId: string) =>
    api.get<LipSyncJob>(`/organizations/${orgId}/video/lipsync/jobs/${jobId}`),

  cancelJob: (orgId: string, jobId: string) =>
    api.delete<void>(`/organizations/${orgId}/video/lipsync/jobs/${jobId}`),

  listRecentJobs: (orgId: string, limit?: number) =>
    api.get<LipSyncJob[]>(`/organizations/${orgId}/video/lipsync/jobs`, {
      params: { limit: limit || 20 },
    }),

  analyzePhoto: (orgId: string, photoUrl: string) =>
    api.post<PhotoAnalysis>(`/organizations/${orgId}/video/lipsync/analyze-photo`, { photoUrl }),
};

// ============================================
// Request Types
// ============================================

export interface CreateAvatarRequest {
  name: string;
  type: string;
  gender?: string;
  photoUrl?: string;
  videoUrl?: string;
  realismLevel?: number;
  realismConfig?: Record<string, unknown>;
  providerCode?: string;
  tags?: string[];
  isCustom?: boolean;
}

export interface UpdateAvatarRequest {
  name?: string;
  realismLevel?: number;
  realismConfig?: Record<string, unknown>;
  tags?: string[];
  isEnabled?: boolean;
}

export interface CreateVoiceRequest {
  name: string;
  providerCode: string;
  providerVoiceId?: string;
  language: string;
  gender?: string;
  style?: string;
  sampleAudioUrl?: string;
  isCustom?: boolean;
}

export interface CloneVoiceRequest {
  name: string;
  sampleAudioUrl: string;
  language: string;
  providerCode?: string;
  description?: string;
}

export interface SynthesizeVoiceRequest {
  text: string;
  speed?: number;
  pitch?: number;
  emotion?: string;
}

export interface CreateVideoProjectRequest {
  title: string;
  videoType: string;
  videoFormat?: string;
  script?: string;
  avatarId?: string;
  voiceId?: string;
  templateId?: string;
  targetDurationSeconds?: number;
  aspectRatio?: string;
  resolution?: string;
  backgroundMusicUrl?: string;
  backgroundMusicVolume?: number;
}

export interface CreateFromArticleRequest {
  articleId: string;
  videoType?: string;
  avatarId?: string;
  voiceId?: string;
  templateId?: string;
}

export interface CreateVideoSceneRequest {
  sequenceNumber: number;
  script?: string;
  voiceOverText?: string;
  avatarId?: string;
  durationSeconds?: number;
  backgroundImageUrl?: string;
  backgroundVideoUrl?: string;
  transitionType?: string;
  transitionDurationMs?: number;
  textOverlays?: Array<{
    text: string;
    x: number;
    y: number;
    fontSize: number;
    fontColor: string;
    animation?: string;
  }>;
}

export interface CreateShortFormRequest {
  sourceArticleId?: string;
  hookText: string;
  script: string;
  targetPlatforms: string[];
  videoFormat?: string;
  targetDurationSeconds?: number;
  avatarId?: string;
  voiceId?: string;
  captionStyle?: string;
  musicStyle?: string;
  scheduledAt?: string;
}

export interface GenerateShortsFromArticleRequest {
  articleId: string;
  count?: number;
  targetPlatforms: string[];
  videoFormat?: string;
  targetDurationSeconds?: number;
  avatarId?: string;
  voiceId?: string;
  captionStyle?: string;
  musicStyle?: string;
}

export interface ConnectPlatformRequest {
  platform: string;
  accessToken: string;
  refreshToken?: string;
  tokenExpiresAt?: string;
  channelId?: string;
  channelName?: string;
  channelUrl?: string;
  profileImageUrl?: string;
}

export interface PublishVideoRequest {
  projectId: string;
  platform: string;
  title: string;
  description?: string;
  tags?: string[];
  thumbnailUrl?: string;
  seoTitle?: string;
  seoDescription?: string;
  category?: string;
  playlistId?: string;
  visibility?: string;
  scheduledAt?: string;
}

export interface ConfigureProviderRequest {
  providerCode: string;
  apiKey?: string;
  apiEndpoint?: string;
  webhookUrl?: string;
  isSelfHosted?: boolean;
  selfHostedEndpoint?: string;
  dockerImage?: string;
  costPerMinute?: number;
  freeCreditsMonthly?: number;
  priority?: number;
  isEnabled?: boolean;
  isFallback?: boolean;
  fallbackProviderId?: string;
  additionalConfig?: Record<string, unknown>;
}

export interface LipSyncRequest {
  inputType: 'PHOTO' | 'VIDEO';
  inputUrl: string;
  audioSource?: {
    type: 'TEXT' | 'AUDIO';
    text?: string;
    voiceId?: string;
    audioUrl?: string;
    language?: string;
  };
  providerCode?: string;
  options?: {
    quality?: string;
    preserveOriginalAudio?: boolean;
    enhanceFace?: boolean;
  };
}

export interface LipSyncTranslateRequest {
  inputUrl: string;
  sourceLanguage: string;
  targetLanguage: string;
  voiceCloning?: boolean;
  preserveEmotion?: boolean;
  providerCode?: string;
}
