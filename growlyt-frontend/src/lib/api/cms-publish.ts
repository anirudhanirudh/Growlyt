/**
 * CMS Publishing API Client
 *
 * API client for publishing Growlyt content to external CMS platforms.
 */
import api from './client';
import type {
  PublishRequest,
  SchedulePublishRequest,
  UpdatePublishRequest,
  PublishResponse,
  DetailedPublishResponse,
  PublishSummary,
  ArticlePublishStatus,
  PaginatedResponse,
  PublishHistoryParams,
  WordPressCategory,
  WordPressTag,
  CreateCategoryRequest,
  MediaUploadResponse,
} from '@/types/cms-publish';

// ============================================
// API Endpoints
// ============================================

export const CMS_PUBLISH_ENDPOINTS = {
  BASE: (orgId: string) => `/organizations/${orgId}/external/publish`,
  BY_ID: (orgId: string, publishId: string) =>
    `/organizations/${orgId}/external/publish/${publishId}`,
  SCHEDULE: (orgId: string) => `/organizations/${orgId}/external/publish/schedule`,
  UPDATE: (orgId: string, publishId: string) =>
    `/organizations/${orgId}/external/publish/${publishId}/update`,
  DELETE: (orgId: string, publishId: string) =>
    `/organizations/${orgId}/external/publish/${publishId}/delete`,
  HISTORY: (orgId: string) => `/organizations/${orgId}/external/publish/history`,
  HISTORY_BY_SITE: (orgId: string, siteId: string) =>
    `/organizations/${orgId}/external/publish/history/site/${siteId}`,
  SUMMARY: (orgId: string) => `/organizations/${orgId}/external/publish/summary`,
  ARTICLE_STATUS: (orgId: string, articleId: string) =>
    `/organizations/${orgId}/external/publish/article/${articleId}/status`,
  // WordPress taxonomy endpoints
  WP_CATEGORIES: (orgId: string, siteId: string) =>
    `/organizations/${orgId}/external/publish/sites/${siteId}/wordpress/categories`,
  WP_TAGS: (orgId: string, siteId: string) =>
    `/organizations/${orgId}/external/publish/sites/${siteId}/wordpress/tags`,
  WP_MEDIA: (orgId: string, siteId: string) =>
    `/organizations/${orgId}/external/publish/sites/${siteId}/wordpress/media`,
};

// ============================================
// CMS Publishing API
// ============================================

export const cmsPublishApi = {
  /**
   * Publish content to external CMS immediately
   */
  publish: (orgId: string, data: PublishRequest) =>
    api.post<PublishResponse>(CMS_PUBLISH_ENDPOINTS.BASE(orgId), data),

  /**
   * Schedule content for future publishing
   */
  schedulePublish: (orgId: string, data: SchedulePublishRequest) =>
    api.post<PublishResponse>(CMS_PUBLISH_ENDPOINTS.SCHEDULE(orgId), data),

  /**
   * Get detailed status of a publish operation
   */
  getStatus: (orgId: string, publishId: string) =>
    api.get<DetailedPublishResponse>(CMS_PUBLISH_ENDPOINTS.BY_ID(orgId, publishId)),

  /**
   * Update content that was already published to CMS
   */
  update: (orgId: string, publishId: string, data: UpdatePublishRequest) =>
    api.post<PublishResponse>(CMS_PUBLISH_ENDPOINTS.UPDATE(orgId, publishId), data),

  /**
   * Delete published content from external CMS
   */
  delete: (orgId: string, publishId: string) =>
    api.post<PublishResponse>(CMS_PUBLISH_ENDPOINTS.DELETE(orgId, publishId)),

  /**
   * Get publish history for the organization
   */
  getHistory: (orgId: string, params?: PublishHistoryParams) =>
    api.get<PaginatedResponse<PublishResponse>>(CMS_PUBLISH_ENDPOINTS.HISTORY(orgId), { params }),

  /**
   * Get publish history for a specific site
   */
  getHistoryBySite: (
    orgId: string,
    siteId: string,
    params?: { page?: number; size?: number }
  ) =>
    api.get<PaginatedResponse<PublishResponse>>(
      CMS_PUBLISH_ENDPOINTS.HISTORY_BY_SITE(orgId, siteId),
      { params }
    ),

  /**
   * Get publish summary statistics
   */
  getSummary: (orgId: string) =>
    api.get<PublishSummary>(CMS_PUBLISH_ENDPOINTS.SUMMARY(orgId)),

  /**
   * Get publish status of an article across all connected sites
   */
  getArticleStatus: (orgId: string, articleId: string) =>
    api.get<ArticlePublishStatus>(CMS_PUBLISH_ENDPOINTS.ARTICLE_STATUS(orgId, articleId)),

  // ==================== WordPress Taxonomy API ====================

  /**
   * Get WordPress categories from a site
   */
  getWordPressCategories: (orgId: string, siteId: string) =>
    api.get<WordPressCategory[]>(CMS_PUBLISH_ENDPOINTS.WP_CATEGORIES(orgId, siteId)),

  /**
   * Get WordPress tags from a site
   */
  getWordPressTags: (orgId: string, siteId: string) =>
    api.get<WordPressTag[]>(CMS_PUBLISH_ENDPOINTS.WP_TAGS(orgId, siteId)),

  /**
   * Create a new WordPress category
   */
  createWordPressCategory: (orgId: string, siteId: string, data: CreateCategoryRequest) =>
    api.post<WordPressCategory>(CMS_PUBLISH_ENDPOINTS.WP_CATEGORIES(orgId, siteId), data),

  /**
   * Upload media to WordPress from URL
   */
  uploadMediaFromUrl: (orgId: string, siteId: string, imageUrl: string) =>
    api.post<MediaUploadResponse>(
      CMS_PUBLISH_ENDPOINTS.WP_MEDIA(orgId, siteId),
      null,
      { params: { imageUrl } }
    ),
};

export default cmsPublishApi;
