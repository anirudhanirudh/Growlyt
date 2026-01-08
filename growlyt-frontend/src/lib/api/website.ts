/**
 * Website API client
 */
import api from './client';
import { ENDPOINTS } from './endpoints';
import type {
  Website,
  WebsiteListItem,
  WebsitePage,
  PageListItem,
  PageSection,
  SectionType,
  MediaAsset,
  DomainConfig,
  PublishHistoryItem,
  GenerationTask,
  WebsiteTheme,
  ThemeSettings,
  StorageStats,
  WebsiteType,
} from '@/types/models';
import type { PagedResponse } from '@/types/api';

// ============================================
// Request/Response Types
// ============================================

export interface CreateWebsiteRequest {
  name: string;
  type: WebsiteType;
  subdomain: string;
  businessProfileId?: string;
  themeId?: string;
  generateContent?: boolean;
}

export interface UpdateWebsiteRequest {
  name?: string;
  description?: string;
  brandColors?: Record<string, string>;
  typography?: Record<string, unknown>;
  seo?: {
    siteTitle?: string;
    siteDescription?: string;
    faviconUrl?: string;
    ogImageUrl?: string;
  };
  analytics?: {
    googleAnalyticsId?: string;
    googleTagManagerId?: string;
    facebookPixelId?: string;
  };
  customCss?: string;
}

export interface CreatePageRequest {
  title: string;
  slug: string;
  pageType: string;
  templateId?: string;
  isInNavigation?: boolean;
  navigationLabel?: string;
  parentId?: string;
  seo?: {
    metaTitle?: string;
    metaDescription?: string;
  };
}

export interface UpdatePageRequest {
  title?: string;
  slug?: string;
  description?: string;
  content?: {
    sections: unknown[];
  };
  seo?: {
    metaTitle?: string;
    metaDescription?: string;
    ogTitle?: string;
    ogDescription?: string;
    ogImageUrl?: string;
    canonicalUrl?: string;
    noIndex?: boolean;
  };
  isInNavigation?: boolean;
  navigationLabel?: string;
  parentId?: string;
}

export interface CreateSectionRequest {
  sectionType: string;
  name?: string;
  content?: Record<string, unknown>;
  settings?: Record<string, unknown>;
  sortOrder?: number;
}

export interface UpdateSectionRequest {
  name?: string;
  content?: Record<string, unknown>;
  settings?: Record<string, unknown>;
  isVisible?: boolean;
}

export interface StartGenerationRequest {
  websiteType: WebsiteType;
  businessProfileId: string;
  subdomain: string;
  themeId?: string;
  generateImages?: boolean;
  imageStyle?: 'STOCK' | 'AI_GENERATED' | 'ILLUSTRATIONS';
  generateTestimonials?: boolean;
  testimonialCount?: number;
}

export interface PublishRequest {
  publishType?: 'FULL' | 'INCREMENTAL' | 'PAGE_ONLY';
  includeUnpublishedPages?: boolean;
  purgeCache?: boolean;
}

export interface AddDomainRequest {
  domain: string;
  isPrimary?: boolean;
}

export interface ApplyThemeRequest {
  themeId: string;
  preserveContent?: boolean;
  applyDefaultSettings?: boolean;
}

export interface UpdateThemeSettingsRequest {
  colors?: Record<string, string>;
  typography?: Record<string, unknown>;
  layout?: Record<string, unknown>;
  components?: Record<string, unknown>;
  animations?: Record<string, unknown>;
  customCss?: string;
}

export interface UpdateMediaAssetRequest {
  fileName?: string;
  altText?: string;
  folder?: string;
  tags?: string[];
  metadata?: Record<string, unknown>;
  websiteId?: string;
}

// ============================================
// Website API Functions
// ============================================

export const websiteApi = {
  // Website CRUD
  list: (params?: { page?: number; size?: number }) =>
    api.get<PagedResponse<WebsiteListItem>>(ENDPOINTS.WEBSITES.BASE, { params }),

  listAll: () =>
    api.get<WebsiteListItem[]>(ENDPOINTS.WEBSITES.ALL),

  get: (id: string) =>
    api.get<Website>(ENDPOINTS.WEBSITES.BY_ID(id)),

  create: (data: CreateWebsiteRequest) =>
    api.post<Website>(ENDPOINTS.WEBSITES.BASE, data),

  update: (id: string, data: UpdateWebsiteRequest) =>
    api.put<Website>(ENDPOINTS.WEBSITES.BY_ID(id), data),

  delete: (id: string) =>
    api.delete<void>(ENDPOINTS.WEBSITES.BY_ID(id)),

  checkSubdomain: (subdomain: string) =>
    api.get<{ available: boolean }>(`${ENDPOINTS.WEBSITES.CHECK_SUBDOMAIN}?subdomain=${subdomain}`),

  getCount: () =>
    api.get<{ total: number; company: number; blog: number }>(ENDPOINTS.WEBSITES.COUNT),

  // Website Generation
  startGeneration: (data: StartGenerationRequest) =>
    api.post<GenerationTask>(ENDPOINTS.GENERATION.START, data),

  getGenerationStatus: (taskId: string) =>
    api.get<GenerationTask>(ENDPOINTS.GENERATION.STATUS(taskId)),

  cancelGeneration: (taskId: string) =>
    api.post<void>(ENDPOINTS.GENERATION.CANCEL(taskId)),

  // Pages
  listPages: (websiteId: string, params?: { page?: number; size?: number }) =>
    api.get<PagedResponse<PageListItem>>(`${ENDPOINTS.WEBSITES.PAGES(websiteId)}/paginated`, { params }),

  listAllPages: (websiteId: string) =>
    api.get<PageListItem[]>(ENDPOINTS.WEBSITES.PAGES(websiteId)),

  getNavigationPages: (websiteId: string) =>
    api.get<PageListItem[]>(ENDPOINTS.WEBSITES.PAGES_NAVIGATION(websiteId)),

  getUnpublishedPages: (websiteId: string) =>
    api.get<PageListItem[]>(ENDPOINTS.WEBSITES.PAGES_UNPUBLISHED(websiteId)),

  getPage: (websiteId: string, pageId: string) =>
    api.get<WebsitePage>(ENDPOINTS.WEBSITES.PAGE(websiteId, pageId)),

  createPage: (websiteId: string, data: CreatePageRequest) =>
    api.post<WebsitePage>(ENDPOINTS.WEBSITES.PAGES(websiteId), data),

  updatePage: (websiteId: string, pageId: string, data: UpdatePageRequest) =>
    api.put<WebsitePage>(ENDPOINTS.WEBSITES.PAGE(websiteId, pageId), data),

  deletePage: (websiteId: string, pageId: string) =>
    api.delete<void>(ENDPOINTS.WEBSITES.PAGE(websiteId, pageId)),

  duplicatePage: (websiteId: string, pageId: string, data?: { title?: string; slug?: string }) =>
    api.post<WebsitePage>(ENDPOINTS.WEBSITES.PAGE_DUPLICATE(websiteId, pageId), data),

  reorderPages: (websiteId: string, pageOrder: { id: string; sortOrder: number }[]) =>
    api.put<void>(ENDPOINTS.WEBSITES.PAGES_REORDER(websiteId), { pageOrder }),

  publishPage: (websiteId: string, pageId: string) =>
    api.post<PageListItem>(ENDPOINTS.WEBSITES.PAGE_PUBLISH(websiteId, pageId)),

  unpublishPage: (websiteId: string, pageId: string) =>
    api.post<PageListItem>(ENDPOINTS.WEBSITES.PAGE_UNPUBLISH(websiteId, pageId)),

  // Sections
  listSections: (websiteId: string, pageId: string) =>
    api.get<PageSection[]>(ENDPOINTS.WEBSITES.SECTIONS(websiteId, pageId)),

  getSection: (websiteId: string, pageId: string, sectionId: string) =>
    api.get<PageSection>(ENDPOINTS.WEBSITES.SECTION(websiteId, pageId, sectionId)),

  createSection: (websiteId: string, pageId: string, data: CreateSectionRequest) =>
    api.post<PageSection>(ENDPOINTS.WEBSITES.SECTIONS(websiteId, pageId), data),

  updateSection: (websiteId: string, pageId: string, sectionId: string, data: UpdateSectionRequest) =>
    api.put<PageSection>(ENDPOINTS.WEBSITES.SECTION(websiteId, pageId, sectionId), data),

  deleteSection: (websiteId: string, pageId: string, sectionId: string) =>
    api.delete<void>(ENDPOINTS.WEBSITES.SECTION(websiteId, pageId, sectionId)),

  reorderSections: (websiteId: string, pageId: string, sectionOrder: { id: string; sortOrder: number }[]) =>
    api.put<void>(ENDPOINTS.WEBSITES.SECTIONS_REORDER(websiteId, pageId), { sectionOrder }),

  // Publishing
  publish: (websiteId: string, data?: PublishRequest) =>
    api.post<PublishHistoryItem>(ENDPOINTS.WEBSITES.PUBLISH(websiteId), data),

  getPublishStatus: (websiteId: string, publishId: string) =>
    api.get<PublishHistoryItem>(ENDPOINTS.WEBSITES.PUBLISH_STATUS(websiteId, publishId)),

  unpublish: (websiteId: string) =>
    api.post<void>(ENDPOINTS.WEBSITES.UNPUBLISH(websiteId)),

  getPreviewUrl: (websiteId: string) =>
    api.get<{ url: string }>(ENDPOINTS.WEBSITES.PREVIEW(websiteId)),

  getPublishHistory: (websiteId: string, params?: { page?: number; size?: number }) =>
    api.get<PagedResponse<PublishHistoryItem>>(ENDPOINTS.WEBSITES.PUBLISH_HISTORY(websiteId), { params }),

  getRecentPublishes: (websiteId: string) =>
    api.get<PublishHistoryItem[]>(ENDPOINTS.WEBSITES.PUBLISH_HISTORY_RECENT(websiteId)),

  rollback: (websiteId: string, version: number) =>
    api.post<PublishHistoryItem>(`${ENDPOINTS.WEBSITES.ROLLBACK(websiteId, version)}`),

  // Domains
  listDomains: (websiteId: string) =>
    api.get<DomainConfig[]>(ENDPOINTS.WEBSITES.DOMAINS(websiteId)),

  getDomain: (websiteId: string, domainId: string) =>
    api.get<DomainConfig>(ENDPOINTS.WEBSITES.DOMAIN(websiteId, domainId)),

  addDomain: (websiteId: string, data: AddDomainRequest) =>
    api.post<DomainConfig>(ENDPOINTS.WEBSITES.DOMAINS(websiteId), data),

  removeDomain: (websiteId: string, domainId: string) =>
    api.delete<void>(ENDPOINTS.WEBSITES.DOMAIN(websiteId, domainId)),

  verifyDns: (websiteId: string, domainId: string) =>
    api.post<DomainConfig>(ENDPOINTS.WEBSITES.DOMAIN_VERIFY_DNS(websiteId, domainId)),

  setPrimaryDomain: (websiteId: string, domainId: string) =>
    api.post<DomainConfig>(ENDPOINTS.WEBSITES.DOMAIN_SET_PRIMARY(websiteId, domainId)),

  checkDomainAvailability: (websiteId: string, domain: string) =>
    api.get<{ available: boolean }>(`${ENDPOINTS.WEBSITES.DOMAINS_CHECK_AVAILABILITY(websiteId)}?domain=${domain}`),

  // Theme
  applyTheme: (websiteId: string, data: ApplyThemeRequest) =>
    api.put<Website>(ENDPOINTS.WEBSITES.THEME(websiteId), data),

  getThemeSettings: (websiteId: string) =>
    api.get<ThemeSettings>(ENDPOINTS.WEBSITES.THEME_SETTINGS(websiteId)),

  updateThemeSettings: (websiteId: string, data: UpdateThemeSettingsRequest) =>
    api.put<ThemeSettings>(ENDPOINTS.WEBSITES.THEME_SETTINGS(websiteId), data),

  resetTheme: (websiteId: string) =>
    api.post<ThemeSettings>(ENDPOINTS.WEBSITES.THEME_RESET(websiteId)),
};

// ============================================
// Theme API Functions
// ============================================

export const themeApi = {
  list: (params?: { category?: string; industry?: string }) =>
    api.get<WebsiteTheme[]>(ENDPOINTS.THEMES.BASE, { params }),

  get: (id: string) =>
    api.get<WebsiteTheme>(ENDPOINTS.THEMES.BY_ID(id)),

  getBySlug: (slug: string) =>
    api.get<WebsiteTheme>(ENDPOINTS.THEMES.BY_SLUG(slug)),
};

// ============================================
// Section Types API Functions
// ============================================

export const sectionTypeApi = {
  list: () =>
    api.get<SectionType[]>(ENDPOINTS.SECTION_TYPES.BASE),

  get: (typeKey: string) =>
    api.get<SectionType>(ENDPOINTS.SECTION_TYPES.BY_KEY(typeKey)),

  getGrouped: () =>
    api.get<Record<string, SectionType[]>>(ENDPOINTS.SECTION_TYPES.GROUPED),

  getByCategory: (category: string) =>
    api.get<SectionType[]>(ENDPOINTS.SECTION_TYPES.BY_CATEGORY(category)),

  getByPageType: (pageType: string) =>
    api.get<SectionType[]>(ENDPOINTS.SECTION_TYPES.BY_PAGE_TYPE(pageType)),

  getCategories: () =>
    api.get<string[]>(ENDPOINTS.SECTION_TYPES.CATEGORIES),
};

// ============================================
// Media API Functions
// ============================================

export const mediaApi = {
  list: (params?: { fileType?: string; folder?: string; search?: string; page?: number; size?: number }) =>
    api.get<PagedResponse<MediaAsset>>(ENDPOINTS.MEDIA.BASE, { params }),

  listByWebsite: (websiteId: string, params?: { page?: number; size?: number }) =>
    api.get<PagedResponse<MediaAsset>>(ENDPOINTS.MEDIA.BY_WEBSITE(websiteId), { params }),

  get: (id: string) =>
    api.get<MediaAsset>(ENDPOINTS.MEDIA.BY_ID(id)),

  upload: (file: File, data?: { websiteId?: string; folder?: string; altText?: string }) => {
    const formData = new FormData();
    formData.append('file', file);
    if (data?.websiteId) formData.append('websiteId', data.websiteId);
    if (data?.folder) formData.append('folder', data.folder);
    if (data?.altText) formData.append('altText', data.altText);

    return api.post<MediaAsset>(ENDPOINTS.MEDIA.BASE, formData, {
      headers: { 'Content-Type': 'multipart/form-data' },
    });
  },

  update: (id: string, data: UpdateMediaAssetRequest) =>
    api.put<MediaAsset>(ENDPOINTS.MEDIA.BY_ID(id), data),

  delete: (id: string) =>
    api.delete<void>(ENDPOINTS.MEDIA.BY_ID(id)),

  getStats: () =>
    api.get<StorageStats>(ENDPOINTS.MEDIA.STATS),

  getFolders: () =>
    api.get<string[]>(ENDPOINTS.MEDIA.FOLDERS),

  getTags: () =>
    api.get<string[]>(ENDPOINTS.MEDIA.TAGS),
};

export default websiteApi;
