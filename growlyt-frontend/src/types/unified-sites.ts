/**
 * Unified Sites Types
 *
 * Types for the unified sites experience that combines both
 * Growlyt-hosted websites and external websites.
 */

/**
 * Hosting type enum for unified site cards
 */
export type HostingType = 'GROWLYT' | 'EXTERNAL';

/**
 * Platform type for external sites
 */
export type PlatformType =
  | 'WORDPRESS'
  | 'WIX'
  | 'SHOPIFY'
  | 'WEBFLOW'
  | 'SQUARESPACE'
  | 'GHOST'
  | 'CUSTOM'
  | 'HEADLESS';

/**
 * CMS Connection status
 */
export type CmsConnectionStatus =
  | 'CONNECTED'
  | 'DISCONNECTED'
  | 'ERROR'
  | 'EXPIRED'
  | 'PENDING';

/**
 * UnifiedSite - Abstraction that works for both Growlyt and External sites
 */
export interface UnifiedSite {
  id: string;
  name: string;
  url: string;
  domain: string;
  hostingType: HostingType;
  platformType?: PlatformType | null;
  seoScore?: number | null;
  leadCount?: number | null;
  lastAuditAt?: string | null;
  lastPublishAt?: string | null;
  isActive: boolean;
  isCmsConnected: boolean;
  pageCount?: number;
  createdAt: string;
  updatedAt?: string;

  // For Growlyt sites
  subdomain?: string;
  customDomain?: string;
  status?: string;

  // For External sites
  siteType?: PlatformType;
  ga4Connected?: boolean;
  gscConnected?: boolean;
}

/**
 * Site selector dropdown data
 */
export interface SiteSelectorData {
  totalCount: number;
  growlytCount: number;
  externalCount: number;
  sites: UnifiedSite[];
  growlytSites: UnifiedSite[];
  externalSites: UnifiedSite[];
}

/**
 * External Site creation request
 */
export interface CreateExternalSiteRequest {
  name: string;
  siteUrl: string;
  siteType: PlatformType;
}

/**
 * External Site response
 */
export interface ExternalSite {
  id: string;
  organizationId: string;
  name: string;
  siteUrl: string;
  siteType: PlatformType;
  detectedCms?: string;
  detectedCmsVersion?: string;
  hasSsl: boolean;
  isMobileFriendly?: boolean;
  ga4PropertyId?: string;
  gscPropertyUrl?: string;
  ga4Connected: boolean;
  gscConnected: boolean;
  isActive: boolean;
  lastCrawlAt?: string;
  lastPublishAt?: string;
  settings?: Record<string, unknown>;
  metadata?: Record<string, unknown>;
  createdAt: string;
  updatedAt: string;
  createdBy?: string;
  cmsConnection?: CmsConnection;
}

/**
 * CMS Connection
 */
export interface CmsConnection {
  id: string;
  organizationId: string;
  externalSiteId: string;
  cmsType: PlatformType;
  authType: 'oauth2' | 'api_key' | 'application_password' | 'webhook';
  status: CmsConnectionStatus;
  apiBaseUrl?: string;
  apiVersion?: string;
  lastVerifiedAt?: string;
  errorMessage?: string;
  errorCount: number;
  syncPosts: boolean;
  syncPages: boolean;
  syncMedia: boolean;
  syncCategories: boolean;
  autoPublish: boolean;
  createdAt: string;
  updatedAt: string;
}

/**
 * CMS Detection response
 */
export interface CmsDetectionResponse {
  detectedCms: string;
  version?: string;
  generator?: string;
  apiEndpoint?: string;
  capabilities: {
    restApi: boolean;
    xmlRpc?: boolean;
    applicationPasswords?: boolean;
  };
  recommendations: string[];
}

/**
 * Connect CMS request for WordPress with Application Password
 */
export interface ConnectWordPressCmsRequest {
  cmsType: 'WORDPRESS';
  username: string;
  applicationPassword: string;
  apiBaseUrl?: string;
}

/**
 * Connect CMS request for OAuth platforms
 */
export interface ConnectOAuthCmsRequest {
  cmsType: PlatformType;
  authType: 'oauth2';
  redirectUrl: string;
}

/**
 * OAuth initiate response
 */
export interface OAuthInitiateResponse {
  authorizationUrl: string;
  state: string;
  expiresIn: number;
}

/**
 * CMS Connection capabilities
 */
export interface CmsCapabilities {
  canPublishPosts: boolean;
  canPublishPages: boolean;
  canUploadMedia: boolean;
  canManageCategories: boolean;
}

/**
 * CMS Connection status response
 */
export interface CmsConnectionStatusResponse {
  id: string;
  externalSiteId: string;
  siteName?: string;
  siteUrl?: string;
  cmsType: PlatformType;
  authType: string;
  status: CmsConnectionStatus;
  apiBaseUrl?: string;
  lastVerifiedAt?: string;
  errorMessage?: string;
  capabilities: CmsCapabilities;
  syncSettings: {
    syncPosts: boolean;
    syncPages: boolean;
    syncMedia: boolean;
    autoPublish: boolean;
  };
  createdAt?: string;
  updatedAt?: string;
}

/**
 * CMS Verification Response
 */
export interface CmsVerificationResponse {
  valid: boolean;
  status: string;
  message?: string;
  capabilities?: CmsCapabilities;
  lastVerifiedAt?: string;
}

/**
 * External SEO Audit Scores
 */
export interface ExternalSeoAuditScores {
  overall?: number;
  technical?: number;
  content?: number;
  performance?: number;
  mobile?: number;
  security?: number;
  accessibility?: number;
}

/**
 * External SEO Audit Stats
 */
export interface ExternalSeoAuditStats {
  pagesDiscovered?: number;
  pagesCrawled?: number;
  pagesWithIssues?: number;
  totalIssues?: number;
  criticalIssues?: number;
  highIssues?: number;
  mediumIssues?: number;
  lowIssues?: number;
}

/**
 * External SEO Audit Progress
 */
export interface ExternalSeoAuditProgress {
  pagesDiscovered?: number;
  pagesCrawled?: number;
  currentUrl?: string;
  percentage?: number;
}

/**
 * External SEO Audit Site Info
 */
export interface ExternalSeoAuditSiteInfo {
  sitemapFound?: boolean;
  robotsTxtFound?: boolean;
  sslValid?: boolean;
}

/**
 * External SEO Audit Response (from API)
 */
export interface ExternalSeoAudit {
  id: string;
  externalSiteId: string;
  siteName?: string;
  siteUrl?: string;
  auditType: 'FULL' | 'QUICK' | 'SCHEDULED' | 'TARGETED';
  status: 'PENDING' | 'IN_PROGRESS' | 'COMPLETED' | 'FAILED' | 'PAUSED' | 'CANCELLED';
  progress?: ExternalSeoAuditProgress;
  scores?: ExternalSeoAuditScores;
  stats?: ExternalSeoAuditStats;
  siteInfo?: ExternalSeoAuditSiteInfo;
  topIssues?: ExternalSeoAuditTopIssue[];
  processingTimeMs?: number;
  estimatedTimeRemaining?: number;
  errorMessage?: string;
  startedAt?: string;
  completedAt?: string;
  createdAt: string;
}

/**
 * External SEO Audit Top Issue
 */
export interface ExternalSeoAuditTopIssue {
  type: string;
  severity: string;
  count: number;
  recommendation?: string;
}

/**
 * External SEO Issue
 */
export interface ExternalSeoIssue {
  id: string;
  organizationId: string;
  externalSiteId: string;
  auditId?: string;
  pageId?: string;
  issueType: string;
  category: string;
  severity: 'CRITICAL' | 'HIGH' | 'MEDIUM' | 'LOW';
  title: string;
  description?: string;
  affectedUrl?: string;
  affectedElement?: string;
  recommendation?: string;
  fixEffort?: string;
  fixImpact?: string;
  status: 'OPEN' | 'ACKNOWLEDGED' | 'IN_PROGRESS' | 'FIXED' | 'WONT_FIX';
  acknowledgedAt?: string;
  acknowledgedBy?: string;
  notes?: string;
  firstDetectedAt: string;
  lastDetectedAt: string;
  occurrences: number;
  createdAt: string;
  updatedAt: string;
}

/**
 * Extended Social Account (YouTube, TikTok, Pinterest, Threads)
 */
export interface ExtendedSocialAccount {
  id: string;
  organizationId: string;
  platform: 'youtube' | 'tiktok' | 'pinterest' | 'threads';
  platformUserId?: string;
  accountName?: string;
  accountHandle?: string;
  profileImageUrl?: string;
  isActive: boolean;
  isVerified: boolean;
  lastVerifiedAt?: string;
  errorMessage?: string;
  followerCount?: number;
  followingCount?: number;
  postCount?: number;
  statsUpdatedAt?: string;
  youtubeChannelId?: string;
  youtubeUploadPlaylistId?: string;
  tiktokOpenId?: string;
  pinterestBoardIds?: string[];
  createdAt: string;
  updatedAt: string;
}

/**
 * Influencer Profile
 */
export interface InfluencerProfile {
  id: string;
  organizationId: string;
  userId: string;
  displayName?: string;
  bio?: string;
  niche?: string;
  subNiches?: string[];
  totalFollowers: number;
  primaryPlatform?: string;
  platformsConnected?: string[];
  contentPillars?: string[];
  postingFrequency?: string;
  bestPostingTimes?: Record<string, string[]>;
  avgEngagementRate?: number;
  avgReach?: number;
  avgImpressions?: number;
  growthRate30d?: number;
  followerGoal?: number;
  engagementGoal?: number;
  contentGoalWeekly?: number;
  settings?: Record<string, unknown>;
  createdAt: string;
  updatedAt: string;
}

/**
 * Hashtag Research
 */
export interface HashtagResearch {
  id: string;
  organizationId: string;
  hashtag: string;
  platform: string;
  postCount?: number;
  avgLikes?: number;
  avgComments?: number;
  avgEngagementRate?: number;
  category?: string;
  difficulty?: 'LOW' | 'MEDIUM' | 'HIGH' | 'VERY_HIGH';
  trending: boolean;
  trendingScore?: number;
  relatedHashtags?: string[];
  lastUpdatedAt: string;
  createdAt: string;
}

/**
 * Trending Topic
 */
export interface TrendingTopic {
  id: string;
  topic: string;
  platform: string;
  region: string;
  volume?: number;
  velocity?: number;
  trendScore?: number;
  relatedHashtags?: string[];
  samplePosts?: Record<string, unknown>[];
  firstSeenAt: string;
  lastSeenAt: string;
  peakAt?: string;
  isActive: boolean;
}

/**
 * Content Idea
 */
export interface ContentIdea {
  id: string;
  organizationId: string;
  influencerProfileId?: string;
  title: string;
  description?: string;
  contentType?: 'VIDEO' | 'IMAGE' | 'CAROUSEL' | 'STORY' | 'REEL' | 'SHORT' | 'POST';
  targetPlatforms?: string[];
  pillar?: string;
  category?: string;
  tags?: string[];
  isTrending: boolean;
  trendScore?: number;
  relevanceScore?: number;
  suggestedHashtags?: string[];
  suggestedCaption?: string;
  suggestedCta?: string;
  status: 'SUGGESTED' | 'SAVED' | 'IN_PROGRESS' | 'PUBLISHED' | 'ARCHIVED';
  source?: 'AI_GENERATED' | 'TREND_BASED' | 'USER_CREATED' | 'COMPETITOR_INSPIRED';
  createdAt: string;
  updatedAt: string;
}

/**
 * Embed Form
 */
export interface EmbedForm {
  id: string;
  organizationId: string;
  externalSiteId?: string;
  name: string;
  formType: 'LEAD_CAPTURE' | 'NEWSLETTER' | 'CONTACT' | 'SURVEY';
  fields: EmbedFormField[];
  styling: EmbedFormStyling;
  settings: EmbedFormSettings;
  embedCode?: string;
  embedScriptUrl?: string;
  allowedDomains?: string[];
  isActive: boolean;
  submissionCount: number;
  viewCount: number;
  conversionRate?: number;
  webhookUrl?: string;
  crmIntegrationId?: string;
  emailNotification: boolean;
  notificationEmails?: string[];
  createdAt: string;
  updatedAt: string;
  createdBy?: string;
}

/**
 * Embed Form Field
 */
export interface EmbedFormField {
  name: string;
  type: 'text' | 'email' | 'phone' | 'number' | 'textarea' | 'select' | 'checkbox' | 'radio';
  label: string;
  required: boolean;
  placeholder?: string;
  options?: string[]; // for select, radio
  validation?: Record<string, unknown>;
}

/**
 * Embed Form Styling
 */
export interface EmbedFormStyling {
  theme: 'light' | 'dark' | 'auto';
  primaryColor: string;
  borderRadius?: string;
  fontFamily?: string;
  backgroundColor?: string;
  textColor?: string;
}

/**
 * Embed Form Settings
 */
export interface EmbedFormSettings {
  submitButtonText: string;
  successMessage: string;
  redirectUrl?: string;
  honeypot: boolean;
  recaptcha: boolean;
  doubleOptIn?: boolean;
}

/**
 * Embed Code Response
 */
export interface EmbedCodeResponse {
  formId: string;
  embedCode: {
    html: string;
    script: string;
    combined: string;
  };
  iframeEmbed: {
    url: string;
    html: string;
  };
}

/**
 * External Lead
 */
export interface ExternalLead {
  id: string;
  organizationId: string;
  externalSiteId?: string;
  embedFormId?: string;
  email?: string;
  firstName?: string;
  lastName?: string;
  phone?: string;
  company?: string;
  sourceUrl?: string;
  sourcePage?: string;
  referrer?: string;
  utmSource?: string;
  utmMedium?: string;
  utmCampaign?: string;
  formData?: Record<string, unknown>;
  ipAddress?: string;
  userAgent?: string;
  deviceType?: string;
  country?: string;
  city?: string;
  status: 'NEW' | 'CONTACTED' | 'QUALIFIED' | 'CONVERTED' | 'LOST';
  score?: number;
  syncedToCrm: boolean;
  crmLeadId?: string;
  syncedToMainLeads: boolean;
  mainLeadId?: string;
  createdAt: string;
  updatedAt: string;
}
