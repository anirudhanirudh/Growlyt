/**
 * CMS Publishing Types
 *
 * Types for publishing Growlyt content to external CMS platforms.
 */

/**
 * Publish status enum
 */
export type PublishStatus =
  | 'PENDING'
  | 'PUBLISHING'
  | 'PUBLISHED'
  | 'FAILED'
  | 'UPDATED'
  | 'DELETED'
  | 'SCHEDULED';

/**
 * Source type for publishing
 */
export type SourceType = 'ARTICLE' | 'PAGE';

/**
 * Post status for CMS
 */
export type CmsPostStatus = 'publish' | 'draft' | 'scheduled';

/**
 * Request to publish content to external CMS
 */
export interface PublishRequest {
  externalSiteId: string;
  sourceArticleId: string;
  sourceType?: SourceType;
  title?: string;
  content?: string;
  excerpt?: string;
  slug?: string;
  status?: CmsPostStatus;
  featuredImageUrl?: string;
  categories?: string[];
  tags?: string[];
  meta?: Record<string, unknown>;
  scheduledAt?: string;
}

/**
 * Publishing options sub-object
 */
export interface PublishOptions {
  status?: CmsPostStatus;
  categories?: string[];
  tags?: string[];
  featuredImageUrl?: string;
  excerpt?: string;
  slug?: string;
  title?: string;
  meta?: Record<string, unknown>;
}

/**
 * Request to schedule content for future publishing
 */
export interface SchedulePublishRequest {
  externalSiteId: string;
  sourceArticleId: string;
  scheduledAt: string;
  publishOptions?: PublishOptions;
}

/**
 * Request to update published content
 */
export interface UpdatePublishRequest {
  title?: string;
  content?: string;
  excerpt?: string;
  categories?: string[];
  tags?: string[];
  featuredImageUrl?: string;
}

/**
 * Basic publish response
 */
export interface PublishResponse {
  publishId: string;
  status: PublishStatus;
  externalSiteId: string;
  siteName?: string;
  sourceArticleId: string;
  title?: string;
  publishedUrl?: string;
  externalPostId?: string;
  message?: string;
  errorMessage?: string;
  scheduledAt?: string;
  publishedAt?: string;
  createdAt: string;
}

/**
 * Detailed publish response with full information
 */
export interface DetailedPublishResponse {
  publishId: string;
  status: PublishStatus;
  sourceType?: string;

  // Site info
  externalSiteId: string;
  siteName?: string;
  siteUrl?: string;
  cmsType?: string;

  // Article info
  sourceArticleId: string;
  title?: string;

  // Publish details
  publishedUrl?: string;
  externalPostId?: string;
  responseCode?: number;
  responseData?: Record<string, unknown>;
  errorMessage?: string;

  // Timing
  scheduledAt?: string;
  publishedAt?: string;
  createdAt: string;
  createdBy?: string;
}

/**
 * Publishing summary statistics
 */
export interface PublishSummary {
  totalPublishes: number;
  successfulPublishes: number;
  failedPublishes: number;
  pendingPublishes: number;
  countBySite?: Record<string, number>;
  recentPublishes?: PublishResponse[];
}

/**
 * Site publish info for article status
 */
export interface SitePublishInfo {
  siteId: string;
  siteName: string;
  siteUrl?: string;
  cmsType?: string;
  isPublished: boolean;
  publishedUrl?: string;
  lastStatus?: PublishStatus;
  lastPublishedAt?: string;
}

/**
 * Article publish status across all connected sites
 */
export interface ArticlePublishStatus {
  articleId: string;
  title?: string;
  sites: SitePublishInfo[];
}

/**
 * Paginated response wrapper
 */
export interface PaginatedResponse<T> {
  content: T[];
  totalElements: number;
  totalPages: number;
  size: number;
  number: number;
  first: boolean;
  last: boolean;
  empty: boolean;
}

/**
 * Publish history query parameters
 */
export interface PublishHistoryParams {
  page?: number;
  size?: number;
  sortBy?: string;
  sortDir?: 'ASC' | 'DESC';
}

/**
 * Connected site for publishing (used in UI dropdown)
 */
export interface ConnectedSiteForPublish {
  id: string;
  name: string;
  url: string;
  cmsType: string;
  isConnected: boolean;
}

// ==================== WordPress Taxonomy Types ====================

/**
 * WordPress category
 */
export interface WordPressCategory {
  id: string;
  name: string;
  slug: string;
  parentId?: string;
}

/**
 * WordPress tag
 */
export interface WordPressTag {
  id: string;
  name: string;
  slug: string;
}

/**
 * Request to create a new WordPress category
 */
export interface CreateCategoryRequest {
  name: string;
  parentId?: string;
}

/**
 * Request to create a new WordPress tag
 */
export interface CreateTagRequest {
  name: string;
}

/**
 * Response for media upload
 */
export interface MediaUploadResponse {
  mediaId?: string;
  mediaUrl?: string;
  success: boolean;
  errorMessage?: string;
}
