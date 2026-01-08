/**
 * Website hooks for data fetching and mutations
 */
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import { websiteApi, themeApi, sectionTypeApi, mediaApi } from '@/lib/api/website';
import type {
  CreateWebsiteRequest,
  UpdateWebsiteRequest,
  StartGenerationRequest,
  PublishRequest,
  CreatePageRequest,
  UpdatePageRequest,
  CreateSectionRequest,
  UpdateSectionRequest,
  AddDomainRequest,
  ApplyThemeRequest,
  UpdateThemeSettingsRequest,
  UpdateMediaAssetRequest,
} from '@/lib/api/website';
import { toast } from 'sonner';

// Query keys
export const websiteKeys = {
  all: ['websites'] as const,
  lists: () => [...websiteKeys.all, 'list'] as const,
  list: (filters?: Record<string, unknown>) => [...websiteKeys.lists(), filters] as const,
  details: () => [...websiteKeys.all, 'detail'] as const,
  detail: (id: string) => [...websiteKeys.details(), id] as const,
  pages: (websiteId: string) => [...websiteKeys.detail(websiteId), 'pages'] as const,
  page: (websiteId: string, pageId: string) => [...websiteKeys.pages(websiteId), pageId] as const,
  sections: (websiteId: string, pageId: string) => [...websiteKeys.page(websiteId, pageId), 'sections'] as const,
  domains: (websiteId: string) => [...websiteKeys.detail(websiteId), 'domains'] as const,
  publishHistory: (websiteId: string) => [...websiteKeys.detail(websiteId), 'publish-history'] as const,
  themeSettings: (websiteId: string) => [...websiteKeys.detail(websiteId), 'theme-settings'] as const,
  count: () => [...websiteKeys.all, 'count'] as const,
  generation: (taskId: string) => ['generation', taskId] as const,
};

export const themeKeys = {
  all: ['themes'] as const,
  list: (filters?: Record<string, unknown>) => [...themeKeys.all, 'list', filters] as const,
  detail: (id: string) => [...themeKeys.all, 'detail', id] as const,
};

export const sectionTypeKeys = {
  all: ['section-types'] as const,
  grouped: () => [...sectionTypeKeys.all, 'grouped'] as const,
  byCategory: (category: string) => [...sectionTypeKeys.all, 'category', category] as const,
  byPageType: (pageType: string) => [...sectionTypeKeys.all, 'page-type', pageType] as const,
};

export const mediaKeys = {
  all: ['media'] as const,
  list: (filters?: Record<string, unknown>) => [...mediaKeys.all, 'list', filters] as const,
  detail: (id: string) => [...mediaKeys.all, 'detail', id] as const,
  stats: () => [...mediaKeys.all, 'stats'] as const,
  folders: () => [...mediaKeys.all, 'folders'] as const,
  tags: () => [...mediaKeys.all, 'tags'] as const,
};

// ============================================
// Website Hooks
// ============================================

export function useWebsites(params?: { page?: number; size?: number }) {
  return useQuery({
    queryKey: websiteKeys.list(params),
    queryFn: () => websiteApi.list(params),
  });
}

export function useAllWebsites() {
  return useQuery({
    queryKey: websiteKeys.lists(),
    queryFn: () => websiteApi.listAll(),
  });
}

export function useWebsite(id: string) {
  return useQuery({
    queryKey: websiteKeys.detail(id),
    queryFn: () => websiteApi.get(id),
    enabled: !!id,
  });
}

export function useWebsiteCount() {
  return useQuery({
    queryKey: websiteKeys.count(),
    queryFn: () => websiteApi.getCount(),
  });
}

export function useCreateWebsite() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (data: CreateWebsiteRequest) => websiteApi.create(data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: websiteKeys.lists() });
      queryClient.invalidateQueries({ queryKey: websiteKeys.count() });
      toast.success('Website created successfully');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to create website');
    },
  });
}

export function useUpdateWebsite(id: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (data: UpdateWebsiteRequest) => websiteApi.update(id, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: websiteKeys.detail(id) });
      queryClient.invalidateQueries({ queryKey: websiteKeys.lists() });
      toast.success('Website updated successfully');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to update website');
    },
  });
}

export function useDeleteWebsite() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (id: string) => websiteApi.delete(id),
    onMutate: async (id: string) => {
      // Cancel any outgoing refetches to avoid race conditions
      await queryClient.cancelQueries({ queryKey: websiteKeys.lists() });

      // Snapshot the previous value for rollback
      const previousWebsites = queryClient.getQueryData(websiteKeys.lists());

      // Optimistically remove the website from the list
      queryClient.setQueryData(websiteKeys.lists(), (old: unknown) => {
        if (Array.isArray(old)) {
          return old.filter((website: { id: string }) => website.id !== id);
        }
        return old;
      });

      return { previousWebsites };
    },
    onError: (error: Error, _id, context) => {
      // Rollback to previous state on error
      if (context?.previousWebsites) {
        queryClient.setQueryData(websiteKeys.lists(), context.previousWebsites);
      }
      toast.error(error.message || 'Failed to delete website');
    },
    onSuccess: () => {
      toast.success('Website deleted successfully');
    },
    onSettled: () => {
      // Always refetch to ensure we're in sync with server
      queryClient.invalidateQueries({ queryKey: websiteKeys.lists() });
      queryClient.invalidateQueries({ queryKey: websiteKeys.count() });
    },
  });
}

export function useCheckSubdomain() {
  return useMutation({
    mutationFn: (subdomain: string) => websiteApi.checkSubdomain(subdomain),
  });
}

// ============================================
// Generation Hooks
// ============================================

export function useStartGeneration() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (data: StartGenerationRequest) => websiteApi.startGeneration(data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: websiteKeys.lists() });
      toast.success('Website generation started');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to start generation');
    },
  });
}

export function useGenerationStatus(taskId: string, options?: { enabled?: boolean; refetchInterval?: number | false }) {
  return useQuery({
    queryKey: websiteKeys.generation(taskId),
    queryFn: () => websiteApi.getGenerationStatus(taskId),
    enabled: !!taskId && (options?.enabled ?? true),
    refetchInterval: options?.refetchInterval ?? 2000,
  });
}

export function useCancelGeneration() {
  return useMutation({
    mutationFn: (taskId: string) => websiteApi.cancelGeneration(taskId),
    onSuccess: () => {
      toast.success('Generation cancelled');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to cancel generation');
    },
  });
}

// ============================================
// Page Hooks
// ============================================

export function usePages(websiteId: string, params?: { page?: number; size?: number }) {
  return useQuery({
    queryKey: websiteKeys.pages(websiteId),
    queryFn: () => websiteApi.listPages(websiteId, params),
    enabled: !!websiteId,
  });
}

export function useAllPages(websiteId: string) {
  return useQuery({
    queryKey: [...websiteKeys.pages(websiteId), 'all'],
    queryFn: () => websiteApi.listAllPages(websiteId),
    enabled: !!websiteId,
  });
}

export function useNavigationPages(websiteId: string) {
  return useQuery({
    queryKey: [...websiteKeys.pages(websiteId), 'navigation'],
    queryFn: () => websiteApi.getNavigationPages(websiteId),
    enabled: !!websiteId,
  });
}

export function useUnpublishedPages(websiteId: string) {
  return useQuery({
    queryKey: [...websiteKeys.pages(websiteId), 'unpublished'],
    queryFn: () => websiteApi.getUnpublishedPages(websiteId),
    enabled: !!websiteId,
  });
}

export function usePage(websiteId: string, pageId: string) {
  return useQuery({
    queryKey: websiteKeys.page(websiteId, pageId),
    queryFn: () => websiteApi.getPage(websiteId, pageId),
    enabled: !!websiteId && !!pageId,
  });
}

export function useCreatePage(websiteId: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (data: CreatePageRequest) => websiteApi.createPage(websiteId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: websiteKeys.pages(websiteId) });
      queryClient.invalidateQueries({ queryKey: websiteKeys.detail(websiteId) });
      toast.success('Page created successfully');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to create page');
    },
  });
}

export function useUpdatePage(websiteId: string, pageId: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (data: UpdatePageRequest) => websiteApi.updatePage(websiteId, pageId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: websiteKeys.page(websiteId, pageId) });
      queryClient.invalidateQueries({ queryKey: websiteKeys.pages(websiteId) });
      toast.success('Page updated successfully');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to update page');
    },
  });
}

export function useDeletePage(websiteId: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (pageId: string) => websiteApi.deletePage(websiteId, pageId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: websiteKeys.pages(websiteId) });
      queryClient.invalidateQueries({ queryKey: websiteKeys.detail(websiteId) });
      toast.success('Page deleted successfully');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to delete page');
    },
  });
}

export function useDuplicatePage(websiteId: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ pageId, data }: { pageId: string; data?: { title?: string; slug?: string } }) =>
      websiteApi.duplicatePage(websiteId, pageId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: websiteKeys.pages(websiteId) });
      toast.success('Page duplicated successfully');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to duplicate page');
    },
  });
}

export function useReorderPages(websiteId: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (pageOrder: { id: string; sortOrder: number }[]) =>
      websiteApi.reorderPages(websiteId, pageOrder),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: websiteKeys.pages(websiteId) });
      toast.success('Pages reordered successfully');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to reorder pages');
    },
  });
}

export function usePublishPage(websiteId: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (pageId: string) => websiteApi.publishPage(websiteId, pageId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: websiteKeys.pages(websiteId) });
      toast.success('Page published successfully');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to publish page');
    },
  });
}

export function useUnpublishPage(websiteId: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (pageId: string) => websiteApi.unpublishPage(websiteId, pageId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: websiteKeys.pages(websiteId) });
      toast.success('Page unpublished successfully');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to unpublish page');
    },
  });
}

// ============================================
// Section Hooks
// ============================================

export function useSections(websiteId: string, pageId: string) {
  return useQuery({
    queryKey: websiteKeys.sections(websiteId, pageId),
    queryFn: () => websiteApi.listSections(websiteId, pageId),
    enabled: !!websiteId && !!pageId,
  });
}

export function useCreateSection(websiteId: string, pageId: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (data: CreateSectionRequest) => websiteApi.createSection(websiteId, pageId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: websiteKeys.sections(websiteId, pageId) });
      queryClient.invalidateQueries({ queryKey: websiteKeys.page(websiteId, pageId) });
      toast.success('Section added successfully');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to add section');
    },
  });
}

export function useUpdateSection(websiteId: string, pageId: string, sectionId: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (data: UpdateSectionRequest) => websiteApi.updateSection(websiteId, pageId, sectionId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: websiteKeys.sections(websiteId, pageId) });
      toast.success('Section updated successfully');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to update section');
    },
  });
}

export function useDeleteSection(websiteId: string, pageId: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (sectionId: string) => websiteApi.deleteSection(websiteId, pageId, sectionId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: websiteKeys.sections(websiteId, pageId) });
      queryClient.invalidateQueries({ queryKey: websiteKeys.page(websiteId, pageId) });
      toast.success('Section deleted successfully');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to delete section');
    },
  });
}

export function useReorderSections(websiteId: string, pageId: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (sectionOrder: { id: string; sortOrder: number }[]) =>
      websiteApi.reorderSections(websiteId, pageId, sectionOrder),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: websiteKeys.sections(websiteId, pageId) });
      toast.success('Sections reordered successfully');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to reorder sections');
    },
  });
}

// ============================================
// Publishing Hooks
// ============================================

export function usePublishWebsite(websiteId: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (data?: PublishRequest) => websiteApi.publish(websiteId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: websiteKeys.detail(websiteId) });
      queryClient.invalidateQueries({ queryKey: websiteKeys.publishHistory(websiteId) });
      toast.success('Website publishing started');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to publish website');
    },
  });
}

export function usePublishStatus(websiteId: string, publishId: string, options?: { enabled?: boolean; refetchInterval?: number | false }) {
  return useQuery({
    queryKey: [...websiteKeys.publishHistory(websiteId), publishId],
    queryFn: () => websiteApi.getPublishStatus(websiteId, publishId),
    enabled: !!websiteId && !!publishId && (options?.enabled ?? true),
    refetchInterval: options?.refetchInterval,
  });
}

export function useUnpublishWebsite(websiteId: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: () => websiteApi.unpublish(websiteId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: websiteKeys.detail(websiteId) });
      queryClient.invalidateQueries({ queryKey: websiteKeys.lists() });
      toast.success('Website unpublished');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to unpublish website');
    },
  });
}

export function usePreviewUrl(websiteId: string) {
  return useQuery({
    queryKey: [...websiteKeys.detail(websiteId), 'preview-url'],
    queryFn: () => websiteApi.getPreviewUrl(websiteId),
    enabled: !!websiteId,
  });
}

export function usePublishHistory(websiteId: string, params?: { page?: number; size?: number }) {
  return useQuery({
    queryKey: websiteKeys.publishHistory(websiteId),
    queryFn: () => websiteApi.getPublishHistory(websiteId, params),
    enabled: !!websiteId,
  });
}

export function useRecentPublishes(websiteId: string) {
  return useQuery({
    queryKey: [...websiteKeys.publishHistory(websiteId), 'recent'],
    queryFn: () => websiteApi.getRecentPublishes(websiteId),
    enabled: !!websiteId,
  });
}

export function useRollback(websiteId: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (version: number) => websiteApi.rollback(websiteId, version),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: websiteKeys.detail(websiteId) });
      queryClient.invalidateQueries({ queryKey: websiteKeys.publishHistory(websiteId) });
      toast.success('Rollback completed');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to rollback');
    },
  });
}

// ============================================
// Domain Hooks
// ============================================

export function useDomains(websiteId: string) {
  return useQuery({
    queryKey: websiteKeys.domains(websiteId),
    queryFn: () => websiteApi.listDomains(websiteId),
    enabled: !!websiteId,
  });
}

export function useAddDomain(websiteId: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (data: AddDomainRequest) => websiteApi.addDomain(websiteId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: websiteKeys.domains(websiteId) });
      toast.success('Domain added successfully');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to add domain');
    },
  });
}

export function useRemoveDomain(websiteId: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (domainId: string) => websiteApi.removeDomain(websiteId, domainId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: websiteKeys.domains(websiteId) });
      toast.success('Domain removed successfully');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to remove domain');
    },
  });
}

export function useVerifyDns(websiteId: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (domainId: string) => websiteApi.verifyDns(websiteId, domainId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: websiteKeys.domains(websiteId) });
      toast.success('DNS verification complete');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'DNS verification failed');
    },
  });
}

export function useSetPrimaryDomain(websiteId: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (domainId: string) => websiteApi.setPrimaryDomain(websiteId, domainId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: websiteKeys.domains(websiteId) });
      toast.success('Primary domain updated');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to set primary domain');
    },
  });
}

// ============================================
// Theme Hooks
// ============================================

export function useThemes(params?: { category?: string; industry?: string }) {
  return useQuery({
    queryKey: themeKeys.list(params),
    queryFn: () => themeApi.list(params),
  });
}

export function useTheme(id: string) {
  return useQuery({
    queryKey: themeKeys.detail(id),
    queryFn: () => themeApi.get(id),
    enabled: !!id,
  });
}

export function useApplyTheme(websiteId: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (data: ApplyThemeRequest) => websiteApi.applyTheme(websiteId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: websiteKeys.detail(websiteId) });
      queryClient.invalidateQueries({ queryKey: websiteKeys.themeSettings(websiteId) });
      toast.success('Theme applied successfully');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to apply theme');
    },
  });
}

export function useThemeSettings(websiteId: string) {
  return useQuery({
    queryKey: websiteKeys.themeSettings(websiteId),
    queryFn: () => websiteApi.getThemeSettings(websiteId),
    enabled: !!websiteId,
  });
}

export function useUpdateThemeSettings(websiteId: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (data: UpdateThemeSettingsRequest) => websiteApi.updateThemeSettings(websiteId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: websiteKeys.themeSettings(websiteId) });
      queryClient.invalidateQueries({ queryKey: websiteKeys.detail(websiteId) });
      toast.success('Theme settings updated');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to update theme settings');
    },
  });
}

export function useResetTheme(websiteId: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: () => websiteApi.resetTheme(websiteId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: websiteKeys.themeSettings(websiteId) });
      queryClient.invalidateQueries({ queryKey: websiteKeys.detail(websiteId) });
      toast.success('Theme reset to defaults');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to reset theme');
    },
  });
}

// Aliases for cleaner component usage
export const useWebsiteTheme = useThemeSettings;
export const useUpdateWebsiteTheme = useUpdateThemeSettings;

// ============================================
// Section Type Hooks
// ============================================

export function useSectionTypes() {
  return useQuery({
    queryKey: sectionTypeKeys.all,
    queryFn: () => sectionTypeApi.list(),
  });
}

export function useSectionTypesGrouped() {
  return useQuery({
    queryKey: sectionTypeKeys.grouped(),
    queryFn: () => sectionTypeApi.getGrouped(),
  });
}

export function useSectionTypesByCategory(category: string) {
  return useQuery({
    queryKey: sectionTypeKeys.byCategory(category),
    queryFn: () => sectionTypeApi.getByCategory(category),
    enabled: !!category,
  });
}

export function useSectionTypesByPageType(pageType: string) {
  return useQuery({
    queryKey: sectionTypeKeys.byPageType(pageType),
    queryFn: () => sectionTypeApi.getByPageType(pageType),
    enabled: !!pageType,
  });
}

// ============================================
// Media Hooks
// ============================================

export function useMediaAssets(params?: { fileType?: string; folder?: string; search?: string; page?: number; size?: number }) {
  return useQuery({
    queryKey: mediaKeys.list(params),
    queryFn: () => mediaApi.list(params),
  });
}

export function useMediaAsset(id: string) {
  return useQuery({
    queryKey: mediaKeys.detail(id),
    queryFn: () => mediaApi.get(id),
    enabled: !!id,
  });
}

export function useUploadMedia() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: ({ file, data }: { file: File; data?: { websiteId?: string; folder?: string; altText?: string } }) =>
      mediaApi.upload(file, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: mediaKeys.all });
      toast.success('File uploaded successfully');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to upload file');
    },
  });
}

export function useUpdateMediaAsset(id: string) {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (data: UpdateMediaAssetRequest) => mediaApi.update(id, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: mediaKeys.detail(id) });
      queryClient.invalidateQueries({ queryKey: mediaKeys.list() });
      toast.success('Media updated successfully');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to update media');
    },
  });
}

export function useDeleteMediaAsset() {
  const queryClient = useQueryClient();

  return useMutation({
    mutationFn: (id: string) => mediaApi.delete(id),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: mediaKeys.all });
      toast.success('Media deleted successfully');
    },
    onError: (error: Error) => {
      toast.error(error.message || 'Failed to delete media');
    },
  });
}

export function useStorageStats() {
  return useQuery({
    queryKey: mediaKeys.stats(),
    queryFn: () => mediaApi.getStats(),
  });
}

export function useMediaFolders() {
  return useQuery({
    queryKey: mediaKeys.folders(),
    queryFn: () => mediaApi.getFolders(),
  });
}

export function useMediaTags() {
  return useQuery({
    queryKey: mediaKeys.tags(),
    queryFn: () => mediaApi.getTags(),
  });
}
