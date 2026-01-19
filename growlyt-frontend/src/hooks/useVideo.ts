/**
 * Video Engine React Query Hooks - MOD-18
 * Hooks for AI video content generation and management
 */
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { toast } from 'sonner';
import { useAuthStore } from '@/stores/authStore';
import {
  avatarApi,
  voiceApi,
  videoProjectApi,
  shortFormApi,
  videoPublishingApi,
  videoAnalyticsApi,
  aiProviderApi,
  lipSyncApi,
  type CreateAvatarRequest,
  type UpdateAvatarRequest,
  type CreateVoiceRequest,
  type CloneVoiceRequest,
  type SynthesizeVoiceRequest,
  type CreateVideoProjectRequest,
  type CreateFromArticleRequest,
  type CreateVideoSceneRequest,
  type CreateShortFormRequest,
  type GenerateShortsFromArticleRequest,
  type ConnectPlatformRequest,
  type PublishVideoRequest,
  type ConfigureProviderRequest,
  type LipSyncRequest,
  type LipSyncTranslateRequest,
} from '@/lib/api/video';

// ============================================
// Query Keys
// ============================================

export const videoQueryKeys = {
  avatars: {
    all: (orgId: string) => ['video', 'avatars', orgId] as const,
    list: (orgId: string, filters?: Record<string, unknown>) => ['video', 'avatars', orgId, 'list', filters] as const,
    stock: (orgId: string) => ['video', 'avatars', orgId, 'stock'] as const,
    detail: (orgId: string, id: string) => ['video', 'avatars', orgId, id] as const,
    providers: (orgId: string) => ['video', 'avatars', orgId, 'providers'] as const,
  },
  voices: {
    all: (orgId: string) => ['video', 'voices', orgId] as const,
    list: (orgId: string, filters?: Record<string, unknown>) => ['video', 'voices', orgId, 'list', filters] as const,
    stock: (orgId: string) => ['video', 'voices', orgId, 'stock'] as const,
    detail: (orgId: string, id: string) => ['video', 'voices', orgId, id] as const,
  },
  projects: {
    all: (orgId: string) => ['video', 'projects', orgId] as const,
    list: (orgId: string, filters?: Record<string, unknown>) => ['video', 'projects', orgId, 'list', filters] as const,
    recent: (orgId: string) => ['video', 'projects', orgId, 'recent'] as const,
    stats: (orgId: string) => ['video', 'projects', orgId, 'stats'] as const,
    detail: (orgId: string, id: string) => ['video', 'projects', orgId, id] as const,
    generation: (orgId: string, id: string) => ['video', 'projects', orgId, id, 'generation'] as const,
    scenes: (orgId: string, id: string) => ['video', 'projects', orgId, id, 'scenes'] as const,
  },
  shorts: {
    all: (orgId: string) => ['video', 'shorts', orgId] as const,
    list: (orgId: string, filters?: Record<string, unknown>) => ['video', 'shorts', orgId, 'list', filters] as const,
    stats: (orgId: string) => ['video', 'shorts', orgId, 'stats'] as const,
    detail: (orgId: string, id: string) => ['video', 'shorts', orgId, id] as const,
  },
  publishing: {
    connections: (orgId: string) => ['video', 'publishing', orgId, 'connections'] as const,
    videos: (orgId: string, filters?: Record<string, unknown>) => ['video', 'publishing', orgId, 'videos', filters] as const,
    topPerforming: (orgId: string) => ['video', 'publishing', orgId, 'top-performing'] as const,
    detail: (orgId: string, id: string) => ['video', 'publishing', orgId, id] as const,
  },
  analytics: {
    overview: (orgId: string, period?: string) => ['video', 'analytics', orgId, period] as const,
    video: (orgId: string, videoId: string) => ['video', 'analytics', orgId, 'video', videoId] as const,
    insights: (orgId: string) => ['video', 'analytics', orgId, 'insights'] as const,
  },
  providers: {
    all: (orgId: string) => ['video', 'providers', orgId] as const,
    byType: (orgId: string, type: string) => ['video', 'providers', orgId, type] as const,
    available: (orgId: string) => ['video', 'providers', orgId, 'available'] as const,
    detail: (orgId: string, id: string) => ['video', 'providers', orgId, id] as const,
    usage: (orgId: string, period?: string) => ['video', 'providers', orgId, 'usage', period] as const,
  },
  lipSync: {
    providers: (orgId: string) => ['video', 'lipsync', orgId, 'providers'] as const,
    jobs: (orgId: string) => ['video', 'lipsync', orgId, 'jobs'] as const,
    job: (orgId: string, jobId: string) => ['video', 'lipsync', orgId, 'job', jobId] as const,
  },
};

// ============================================
// Avatar Hooks
// ============================================

export function useAvatars() {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: videoQueryKeys.avatars.list(organization?.id || ''),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return avatarApi.list(organization.id);
    },
    enabled: !!organization?.id,
  });
}

export function useStockAvatars() {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: videoQueryKeys.avatars.stock(organization?.id || ''),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return avatarApi.listStock(organization.id);
    },
    enabled: !!organization?.id,
  });
}

export function useAvatar(avatarId: string) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: videoQueryKeys.avatars.detail(organization?.id || '', avatarId),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return avatarApi.get(organization.id, avatarId);
    },
    enabled: !!organization?.id && !!avatarId,
  });
}

export function useCreateAvatar() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (data: CreateAvatarRequest) => {
      if (!organization?.id) throw new Error('No organization');
      return avatarApi.create(organization.id, data);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: videoQueryKeys.avatars.all(organization?.id || '') });
      toast.success('Avatar created successfully');
    },
    onError: () => {
      toast.error('Failed to create avatar');
    },
  });
}

export function useUpdateAvatar() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async ({ avatarId, data }: { avatarId: string; data: UpdateAvatarRequest }) => {
      if (!organization?.id) throw new Error('No organization');
      return avatarApi.update(organization.id, avatarId, data);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: videoQueryKeys.avatars.all(organization?.id || '') });
      toast.success('Avatar updated');
    },
    onError: () => {
      toast.error('Failed to update avatar');
    },
  });
}

export function useDeleteAvatar() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (avatarId: string) => {
      if (!organization?.id) throw new Error('No organization');
      await avatarApi.delete(organization.id, avatarId);
      return avatarId;
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: videoQueryKeys.avatars.all(organization?.id || '') });
      toast.success('Avatar deleted');
    },
    onError: () => {
      toast.error('Failed to delete avatar');
    },
  });
}

export function useAnalyzePhoto() {
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (photoUrl: string) => {
      if (!organization?.id) throw new Error('No organization');
      return avatarApi.analyzePhoto(organization.id, photoUrl);
    },
  });
}

// ============================================
// Voice Hooks
// ============================================

export function useVoices() {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: videoQueryKeys.voices.list(organization?.id || ''),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return voiceApi.list(organization.id);
    },
    enabled: !!organization?.id,
  });
}

export function useStockVoices() {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: videoQueryKeys.voices.stock(organization?.id || ''),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return voiceApi.listStock(organization.id);
    },
    enabled: !!organization?.id,
  });
}

export function useVoice(voiceId: string) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: videoQueryKeys.voices.detail(organization?.id || '', voiceId),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return voiceApi.get(organization.id, voiceId);
    },
    enabled: !!organization?.id && !!voiceId,
  });
}

export function useCreateVoice() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (data: CreateVoiceRequest) => {
      if (!organization?.id) throw new Error('No organization');
      return voiceApi.create(organization.id, data);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: videoQueryKeys.voices.all(organization?.id || '') });
      toast.success('Voice profile created');
    },
    onError: () => {
      toast.error('Failed to create voice profile');
    },
  });
}

export function useCloneVoice() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (data: CloneVoiceRequest) => {
      if (!organization?.id) throw new Error('No organization');
      return voiceApi.clone(organization.id, data);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: videoQueryKeys.voices.all(organization?.id || '') });
      toast.success('Voice cloned successfully');
    },
    onError: () => {
      toast.error('Failed to clone voice');
    },
  });
}

export function useSynthesizeVoice() {
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async ({ voiceId, data }: { voiceId: string; data: SynthesizeVoiceRequest }) => {
      if (!organization?.id) throw new Error('No organization');
      return voiceApi.synthesize(organization.id, voiceId, data);
    },
  });
}

export function useDeleteVoice() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (voiceId: string) => {
      if (!organization?.id) throw new Error('No organization');
      await voiceApi.delete(organization.id, voiceId);
      return voiceId;
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: videoQueryKeys.voices.all(organization?.id || '') });
      toast.success('Voice profile deleted');
    },
    onError: () => {
      toast.error('Failed to delete voice profile');
    },
  });
}

// ============================================
// Video Project Hooks
// ============================================

export function useVideoProjects(params?: {
  status?: string;
  videoType?: string;
  search?: string;
  page?: number;
  size?: number;
}) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: videoQueryKeys.projects.list(organization?.id || '', params),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return videoProjectApi.list(organization.id, params);
    },
    enabled: !!organization?.id,
  });
}

export function useRecentVideoProjects(limit?: number) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: videoQueryKeys.projects.recent(organization?.id || ''),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return videoProjectApi.getRecent(organization.id, limit);
    },
    enabled: !!organization?.id,
    staleTime: 30000,
  });
}

export function useVideoStats() {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: videoQueryKeys.projects.stats(organization?.id || ''),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return videoProjectApi.getStats(organization.id);
    },
    enabled: !!organization?.id,
    staleTime: 30000,
  });
}

export function useVideoProject(projectId: string) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: videoQueryKeys.projects.detail(organization?.id || '', projectId),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return videoProjectApi.get(organization.id, projectId);
    },
    enabled: !!organization?.id && !!projectId,
  });
}

export function useCreateVideoProject() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (data: CreateVideoProjectRequest) => {
      if (!organization?.id) throw new Error('No organization');
      return videoProjectApi.create(organization.id, data);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: videoQueryKeys.projects.all(organization?.id || '') });
      toast.success('Video project created');
    },
    onError: () => {
      toast.error('Failed to create video project');
    },
  });
}

export function useCreateVideoFromArticle() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (data: CreateFromArticleRequest) => {
      if (!organization?.id) throw new Error('No organization');
      return videoProjectApi.createFromArticle(organization.id, data);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: videoQueryKeys.projects.all(organization?.id || '') });
      toast.success('Video project created from article');
    },
    onError: () => {
      toast.error('Failed to create video from article');
    },
  });
}

export function useUpdateVideoProject() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async ({ projectId, data }: { projectId: string; data: CreateVideoProjectRequest }) => {
      if (!organization?.id) throw new Error('No organization');
      return videoProjectApi.update(organization.id, projectId, data);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: videoQueryKeys.projects.all(organization?.id || '') });
      toast.success('Video project updated');
    },
    onError: () => {
      toast.error('Failed to update video project');
    },
  });
}

export function useDeleteVideoProject() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (projectId: string) => {
      if (!organization?.id) throw new Error('No organization');
      await videoProjectApi.delete(organization.id, projectId);
      return projectId;
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: videoQueryKeys.projects.all(organization?.id || '') });
      toast.success('Video project deleted');
    },
    onError: () => {
      toast.error('Failed to delete video project');
    },
  });
}

export function useStartVideoGeneration() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (projectId: string) => {
      if (!organization?.id) throw new Error('No organization');
      return videoProjectApi.startGeneration(organization.id, projectId);
    },
    onSuccess: () => {
      toast.success('Video generation started');
    },
    onError: () => {
      toast.error('Failed to start video generation');
    },
  });
}

export function useVideoGenerationStatus(projectId: string | null, options?: { refetchInterval?: number }) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: videoQueryKeys.projects.generation(organization?.id || '', projectId || ''),
    queryFn: async () => {
      if (!organization?.id || !projectId) throw new Error('No organization or project');
      return videoProjectApi.getGenerationStatus(organization.id, projectId);
    },
    enabled: !!organization?.id && !!projectId,
    refetchInterval: options?.refetchInterval || (projectId ? 2000 : false),
  });
}

export function useCancelVideoGeneration() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (projectId: string) => {
      if (!organization?.id) throw new Error('No organization');
      await videoProjectApi.cancelGeneration(organization.id, projectId);
      return projectId;
    },
    onSuccess: (projectId) => {
      queryClient.invalidateQueries({
        queryKey: videoQueryKeys.projects.generation(organization?.id || '', projectId),
      });
      toast.success('Video generation cancelled');
    },
    onError: () => {
      toast.error('Failed to cancel generation');
    },
  });
}

// ============================================
// Video Scene Hooks
// ============================================

export function useVideoScenes(projectId: string) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: videoQueryKeys.projects.scenes(organization?.id || '', projectId),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return videoProjectApi.listScenes(organization.id, projectId);
    },
    enabled: !!organization?.id && !!projectId,
  });
}

export function useAddVideoScene() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async ({ projectId, data }: { projectId: string; data: CreateVideoSceneRequest }) => {
      if (!organization?.id) throw new Error('No organization');
      return videoProjectApi.addScene(organization.id, projectId, data);
    },
    onSuccess: (_, { projectId }) => {
      queryClient.invalidateQueries({
        queryKey: videoQueryKeys.projects.scenes(organization?.id || '', projectId),
      });
      toast.success('Scene added');
    },
    onError: () => {
      toast.error('Failed to add scene');
    },
  });
}

export function useUpdateVideoScene() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async ({
      projectId,
      sceneId,
      data,
    }: {
      projectId: string;
      sceneId: string;
      data: CreateVideoSceneRequest;
    }) => {
      if (!organization?.id) throw new Error('No organization');
      return videoProjectApi.updateScene(organization.id, projectId, sceneId, data);
    },
    onSuccess: (_, { projectId }) => {
      queryClient.invalidateQueries({
        queryKey: videoQueryKeys.projects.scenes(organization?.id || '', projectId),
      });
      toast.success('Scene updated');
    },
    onError: () => {
      toast.error('Failed to update scene');
    },
  });
}

export function useDeleteVideoScene() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async ({ projectId, sceneId }: { projectId: string; sceneId: string }) => {
      if (!organization?.id) throw new Error('No organization');
      await videoProjectApi.deleteScene(organization.id, projectId, sceneId);
      return { projectId, sceneId };
    },
    onSuccess: (_, { projectId }) => {
      queryClient.invalidateQueries({
        queryKey: videoQueryKeys.projects.scenes(organization?.id || '', projectId),
      });
      toast.success('Scene deleted');
    },
    onError: () => {
      toast.error('Failed to delete scene');
    },
  });
}

// ============================================
// Short-Form Hooks
// ============================================

export function useShortForms(params?: { status?: string; page?: number; size?: number }) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: videoQueryKeys.shorts.list(organization?.id || '', params),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return shortFormApi.list(organization.id, params);
    },
    enabled: !!organization?.id,
  });
}

export function useShortFormStats() {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: videoQueryKeys.shorts.stats(organization?.id || ''),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return shortFormApi.getStats(organization.id);
    },
    enabled: !!organization?.id,
  });
}

export function useShortForm(shortFormId: string) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: videoQueryKeys.shorts.detail(organization?.id || '', shortFormId),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return shortFormApi.get(organization.id, shortFormId);
    },
    enabled: !!organization?.id && !!shortFormId,
  });
}

export function useCreateShortForm() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (data: CreateShortFormRequest) => {
      if (!organization?.id) throw new Error('No organization');
      return shortFormApi.create(organization.id, data);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: videoQueryKeys.shorts.all(organization?.id || '') });
      toast.success('Short-form video created');
    },
    onError: () => {
      toast.error('Failed to create short-form video');
    },
  });
}

export function useGenerateShortsFromArticle() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (data: GenerateShortsFromArticleRequest) => {
      if (!organization?.id) throw new Error('No organization');
      return shortFormApi.generateFromArticle(organization.id, data);
    },
    onSuccess: (result) => {
      queryClient.invalidateQueries({ queryKey: videoQueryKeys.shorts.all(organization?.id || '') });
      toast.success(`Generated ${result.length} short-form videos`);
    },
    onError: () => {
      toast.error('Failed to generate shorts from article');
    },
  });
}

export function useUpdateShortForm() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async ({ shortFormId, data }: { shortFormId: string; data: CreateShortFormRequest }) => {
      if (!organization?.id) throw new Error('No organization');
      return shortFormApi.update(organization.id, shortFormId, data);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: videoQueryKeys.shorts.all(organization?.id || '') });
      toast.success('Short-form video updated');
    },
    onError: () => {
      toast.error('Failed to update short-form video');
    },
  });
}

export function useDeleteShortForm() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (shortFormId: string) => {
      if (!organization?.id) throw new Error('No organization');
      await shortFormApi.delete(organization.id, shortFormId);
      return shortFormId;
    },
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: videoQueryKeys.shorts.all(organization?.id || '') });
      toast.success('Short-form video deleted');
    },
    onError: () => {
      toast.error('Failed to delete short-form video');
    },
  });
}

export function useStartShortFormGeneration() {
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (shortFormId: string) => {
      if (!organization?.id) throw new Error('No organization');
      return shortFormApi.startGeneration(organization.id, shortFormId);
    },
    onSuccess: () => {
      toast.success('Short-form generation started');
    },
    onError: () => {
      toast.error('Failed to start generation');
    },
  });
}

export function useAnalyzeHook() {
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (data: { hookText: string; platforms?: string[] }) => {
      if (!organization?.id) throw new Error('No organization');
      return shortFormApi.analyzeHook(organization.id, data);
    },
  });
}

// ============================================
// Publishing Hooks
// ============================================

export function usePlatformConnections() {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: videoQueryKeys.publishing.connections(organization?.id || ''),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return videoPublishingApi.listConnections(organization.id);
    },
    enabled: !!organization?.id,
  });
}

export function useConnectedPlatforms() {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: [...videoQueryKeys.publishing.connections(organization?.id || ''), 'connected'] as const,
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return videoPublishingApi.listConnectedPlatforms(organization.id);
    },
    enabled: !!organization?.id,
  });
}

export function useConnectPlatform() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (data: ConnectPlatformRequest) => {
      if (!organization?.id) throw new Error('No organization');
      return videoPublishingApi.connectPlatform(organization.id, data);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({
        queryKey: videoQueryKeys.publishing.connections(organization?.id || ''),
      });
      toast.success('Platform connected');
    },
    onError: () => {
      toast.error('Failed to connect platform');
    },
  });
}

export function useDisconnectPlatform() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (connectionId: string) => {
      if (!organization?.id) throw new Error('No organization');
      await videoPublishingApi.disconnectPlatform(organization.id, connectionId);
      return connectionId;
    },
    onSuccess: () => {
      queryClient.invalidateQueries({
        queryKey: videoQueryKeys.publishing.connections(organization?.id || ''),
      });
      toast.success('Platform disconnected');
    },
    onError: () => {
      toast.error('Failed to disconnect platform');
    },
  });
}

export function useTestPlatformConnection() {
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (connectionId: string) => {
      if (!organization?.id) throw new Error('No organization');
      return videoPublishingApi.testConnection(organization.id, connectionId);
    },
    onSuccess: (result) => {
      if (result.success) {
        toast.success('Connection is healthy');
      } else {
        toast.warning(result.message);
      }
    },
    onError: () => {
      toast.error('Failed to test connection');
    },
  });
}

export function usePublishedVideos(params?: { platform?: string; page?: number; size?: number }) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: videoQueryKeys.publishing.videos(organization?.id || '', params),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return videoPublishingApi.listPublishedVideos(organization.id, params);
    },
    enabled: !!organization?.id,
  });
}

export function useTopPerformingVideos(limit?: number) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: videoQueryKeys.publishing.topPerforming(organization?.id || ''),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return videoPublishingApi.getTopPerforming(organization.id, limit);
    },
    enabled: !!organization?.id,
  });
}

export function usePublishVideo() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (data: PublishVideoRequest) => {
      if (!organization?.id) throw new Error('No organization');
      return videoPublishingApi.publishVideo(organization.id, data);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({
        queryKey: videoQueryKeys.publishing.videos(organization?.id || ''),
      });
      toast.success('Video publishing started');
    },
    onError: () => {
      toast.error('Failed to publish video');
    },
  });
}

export function useUnpublishVideo() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (publishedVideoId: string) => {
      if (!organization?.id) throw new Error('No organization');
      await videoPublishingApi.unpublishVideo(organization.id, publishedVideoId);
      return publishedVideoId;
    },
    onSuccess: () => {
      queryClient.invalidateQueries({
        queryKey: videoQueryKeys.publishing.videos(organization?.id || ''),
      });
      toast.success('Video unpublished');
    },
    onError: () => {
      toast.error('Failed to unpublish video');
    },
  });
}

// ============================================
// Analytics Hooks
// ============================================

export function useVideoAnalytics(period?: string) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: videoQueryKeys.analytics.overview(organization?.id || '', period),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return videoAnalyticsApi.getAnalytics(organization.id, period);
    },
    enabled: !!organization?.id,
    staleTime: 60000,
  });
}

export function useVideoDetailedAnalytics(videoId: string) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: videoQueryKeys.analytics.video(organization?.id || '', videoId),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return videoAnalyticsApi.getVideoAnalytics(organization.id, videoId);
    },
    enabled: !!organization?.id && !!videoId,
  });
}

export function useVideoPerformanceInsights() {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: videoQueryKeys.analytics.insights(organization?.id || ''),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return videoAnalyticsApi.getInsights(organization.id);
    },
    enabled: !!organization?.id,
    staleTime: 300000,
  });
}

export function useSyncVideoAnalytics() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return videoAnalyticsApi.syncAnalytics(organization.id);
    },
    onSuccess: (result) => {
      queryClient.invalidateQueries({
        queryKey: ['video', 'analytics', organization?.id],
      });
      toast.success(`Synced ${result.syncedSuccessfully} videos`);
    },
    onError: () => {
      toast.error('Failed to sync analytics');
    },
  });
}

// Alias for useSyncVideoAnalytics - used by analytics page
export const useSyncAnalytics = useSyncVideoAnalytics;

// Alias for useVideoPerformanceInsights - used by analytics page
export function useVideoInsights(period?: string) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: [...videoQueryKeys.analytics.insights(organization?.id || ''), period] as const,
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return videoAnalyticsApi.getInsights(organization.id, period);
    },
    enabled: !!organization?.id,
    staleTime: 300000,
  });
}

export function useSetActiveProvider() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async ({ providerId, capability }: { providerId: string; capability: string }) => {
      if (!organization?.id) throw new Error('No organization');
      return aiProviderApi.setActive(organization.id, providerId, capability);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({
        queryKey: videoQueryKeys.providers.all(organization?.id || ''),
      });
      toast.success('Provider set as active');
    },
    onError: () => {
      toast.error('Failed to set active provider');
    },
  });
}

// ============================================
// AI Provider Hooks
// ============================================

export function useAiProviders() {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: videoQueryKeys.providers.all(organization?.id || ''),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return aiProviderApi.list(organization.id);
    },
    enabled: !!organization?.id,
  });
}

export function useAiProvidersByType(type: string) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: videoQueryKeys.providers.byType(organization?.id || '', type),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return aiProviderApi.listByType(organization.id, type);
    },
    enabled: !!organization?.id && !!type,
  });
}

export function useAvailableProviders() {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: videoQueryKeys.providers.available(organization?.id || ''),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return aiProviderApi.listAvailable(organization.id);
    },
    enabled: !!organization?.id,
  });
}

export function useProviderUsage(period?: string) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: videoQueryKeys.providers.usage(organization?.id || '', period),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return aiProviderApi.getUsage(organization.id, period);
    },
    enabled: !!organization?.id,
  });
}

export function useConfigureProvider() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (data: ConfigureProviderRequest) => {
      if (!organization?.id) throw new Error('No organization');
      return aiProviderApi.configure(organization.id, data);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({
        queryKey: videoQueryKeys.providers.all(organization?.id || ''),
      });
      toast.success('Provider configured');
    },
    onError: () => {
      toast.error('Failed to configure provider');
    },
  });
}

export function useTestProvider() {
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (providerId: string) => {
      if (!organization?.id) throw new Error('No organization');
      return aiProviderApi.test(organization.id, providerId);
    },
    onSuccess: (result) => {
      if (result.success) {
        toast.success('Provider test successful');
      } else {
        toast.warning(result.message);
      }
    },
    onError: () => {
      toast.error('Failed to test provider');
    },
  });
}

export function useDeleteProvider() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (providerId: string) => {
      if (!organization?.id) throw new Error('No organization');
      await aiProviderApi.delete(organization.id, providerId);
      return providerId;
    },
    onSuccess: () => {
      queryClient.invalidateQueries({
        queryKey: videoQueryKeys.providers.all(organization?.id || ''),
      });
      toast.success('Provider configuration removed');
    },
    onError: () => {
      toast.error('Failed to remove provider configuration');
    },
  });
}

// ============================================
// Lip-Sync Hooks
// ============================================

export function useLipSyncProviders() {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: videoQueryKeys.lipSync.providers(organization?.id || ''),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return lipSyncApi.listProviders(organization.id);
    },
    enabled: !!organization?.id,
  });
}

export function useLipSyncJobs() {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: videoQueryKeys.lipSync.jobs(organization?.id || ''),
    queryFn: async () => {
      if (!organization?.id) throw new Error('No organization');
      return lipSyncApi.listRecentJobs(organization.id);
    },
    enabled: !!organization?.id,
  });
}

export function useLipSyncJobStatus(jobId: string | null, options?: { refetchInterval?: number }) {
  const organization = useAuthStore((s) => s.organization);

  return useQuery({
    queryKey: videoQueryKeys.lipSync.job(organization?.id || '', jobId || ''),
    queryFn: async () => {
      if (!organization?.id || !jobId) throw new Error('No organization or job');
      return lipSyncApi.getJobStatus(organization.id, jobId);
    },
    enabled: !!organization?.id && !!jobId,
    refetchInterval: options?.refetchInterval || (jobId ? 2000 : false),
  });
}

export function useStartLipSync() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (data: LipSyncRequest) => {
      if (!organization?.id) throw new Error('No organization');
      return lipSyncApi.generate(organization.id, data);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({
        queryKey: videoQueryKeys.lipSync.jobs(organization?.id || ''),
      });
      toast.success('Lip-sync generation started');
    },
    onError: () => {
      toast.error('Failed to start lip-sync');
    },
  });
}

export function useStartVideoTranslation() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (data: LipSyncTranslateRequest) => {
      if (!organization?.id) throw new Error('No organization');
      return lipSyncApi.translate(organization.id, data);
    },
    onSuccess: () => {
      queryClient.invalidateQueries({
        queryKey: videoQueryKeys.lipSync.jobs(organization?.id || ''),
      });
      toast.success('Video translation started');
    },
    onError: () => {
      toast.error('Failed to start translation');
    },
  });
}

export function useCancelLipSyncJob() {
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  return useMutation({
    mutationFn: async (jobId: string) => {
      if (!organization?.id) throw new Error('No organization');
      await lipSyncApi.cancelJob(organization.id, jobId);
      return jobId;
    },
    onSuccess: () => {
      queryClient.invalidateQueries({
        queryKey: videoQueryKeys.lipSync.jobs(organization?.id || ''),
      });
      toast.success('Job cancelled');
    },
    onError: () => {
      toast.error('Failed to cancel job');
    },
  });
}
