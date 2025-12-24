/**
 * User status enum
 */
export type UserStatus = 'ACTIVE' | 'INACTIVE' | 'SUSPENDED' | 'PENDING_VERIFICATION';

/**
 * Subscription status enum
 */
export type SubscriptionStatus = 'TRIALING' | 'ACTIVE' | 'PAST_DUE' | 'CANCELED' | 'UNPAID';

/**
 * Subscription tier enum
 */
export type SubscriptionTier = 'STARTER' | 'GROWTH' | 'SCALE' | 'ENTERPRISE' | 'AGENCY';

/**
 * User model
 */
export interface User {
  id: string;
  email: string;
  firstName: string;
  lastName: string;
  fullName: string;
  avatarUrl?: string;
  status: UserStatus;
  emailVerified: boolean;
  organizationId?: string;
  roles: string[];
  createdAt: string;
  updatedAt: string;
  lastLoginAt?: string;
}

/**
 * Organization model
 */
export interface Organization {
  id: string;
  name: string;
  slug: string;
  logoUrl?: string;
  subscriptionTier: SubscriptionTier;
  subscriptionStatus: SubscriptionStatus;
  trialEndsAt?: string;
  membersCount: number;
  sitesCount: number;
  createdAt: string;
  updatedAt: string;
}

/**
 * Site model
 */
export interface Site {
  id: string;
  name: string;
  domain: string;
  slug: string;
  logoUrl?: string;
  description?: string;
  organizationId: string;
  status: 'ACTIVE' | 'INACTIVE' | 'PENDING';
  isVerified: boolean;
  settings: SiteSettings;
  createdAt: string;
  updatedAt: string;
}

/**
 * Site settings
 */
export interface SiteSettings {
  timezone: string;
  language: string;
  analytics: {
    enabled: boolean;
    googleAnalyticsId?: string;
  };
  seo: {
    enabled: boolean;
    autoGenerateMetaTags: boolean;
  };
  content: {
    defaultTone: string;
    targetAudience: string;
  };
}

/**
 * Content model
 */
export interface Content {
  id: string;
  siteId: string;
  title: string;
  slug: string;
  type: ContentType;
  status: ContentStatus;
  body: string;
  excerpt?: string;
  featuredImageUrl?: string;
  metaTitle?: string;
  metaDescription?: string;
  keywords: string[];
  author: Pick<User, 'id' | 'fullName' | 'avatarUrl'>;
  publishedAt?: string;
  scheduledAt?: string;
  createdAt: string;
  updatedAt: string;
}

/**
 * Content type enum
 */
export type ContentType = 'BLOG_POST' | 'LANDING_PAGE' | 'SOCIAL_POST' | 'EMAIL' | 'AD_COPY';

/**
 * Content status enum
 */
export type ContentStatus = 'DRAFT' | 'PUBLISHED' | 'SCHEDULED' | 'ARCHIVED';

/**
 * Lead model
 */
export interface Lead {
  id: string;
  siteId: string;
  email: string;
  firstName?: string;
  lastName?: string;
  phone?: string;
  company?: string;
  source: string;
  status: LeadStatus;
  score: number;
  tags: string[];
  customFields: Record<string, unknown>;
  createdAt: string;
  updatedAt: string;
  convertedAt?: string;
}

/**
 * Lead status enum
 */
export type LeadStatus = 'NEW' | 'CONTACTED' | 'QUALIFIED' | 'CONVERTED' | 'LOST';

/**
 * Notification model
 */
export interface Notification {
  id: string;
  userId: string;
  type: NotificationType;
  title: string;
  message: string;
  data?: Record<string, unknown>;
  read: boolean;
  createdAt: string;
}

/**
 * Notification type enum
 */
export type NotificationType =
  | 'CONTENT_PUBLISHED'
  | 'LEAD_CAPTURED'
  | 'SEO_ALERT'
  | 'SUBSCRIPTION_UPDATE'
  | 'TEAM_INVITE'
  | 'SYSTEM';

/**
 * Audit log model
 */
export interface AuditLog {
  id: string;
  entityType: string;
  entityId: string;
  action: 'CREATE' | 'UPDATE' | 'DELETE' | 'ACCESS';
  actorId?: string;
  actorType: 'USER' | 'SYSTEM' | 'API_KEY';
  oldValue?: Record<string, unknown>;
  newValue?: Record<string, unknown>;
  ipAddress?: string;
  userAgent?: string;
  createdAt: string;
}

/**
 * System configuration model
 */
export interface SystemConfig {
  id: string;
  key: string;
  value: unknown;
  description?: string;
  isPublic: boolean;
  createdAt: string;
  updatedAt: string;
}

/**
 * Feature flag model
 */
export interface FeatureFlag {
  id: string;
  key: string;
  name: string;
  description?: string;
  enabled: boolean;
  enabledForTiers: SubscriptionTier[];
  enabledForUsers: string[];
  rolloutPercentage: number;
  createdAt: string;
  updatedAt: string;
}

// ============================================
// Website Module Types
// ============================================

/**
 * Website type enum
 */
export type WebsiteType = 'COMPANY' | 'BLOG';

/**
 * Website status enum
 */
export type WebsiteStatus = 'DRAFT' | 'GENERATING' | 'PUBLISHED' | 'PAUSED' | 'ARCHIVED';

/**
 * Page status enum
 */
export type PageStatus = 'DRAFT' | 'PUBLISHED' | 'ARCHIVED';

/**
 * Publish status enum
 */
export type PublishStatusType = 'PENDING' | 'IN_PROGRESS' | 'COMPLETED' | 'FAILED';

/**
 * Generation status enum
 */
export type GenerationStatus = 'PENDING' | 'IN_PROGRESS' | 'COMPLETED' | 'FAILED' | 'CANCELLED';

/**
 * SSL status enum
 */
export type SslStatus = 'PENDING' | 'PROVISIONING' | 'ACTIVE' | 'FAILED' | 'EXPIRED';

/**
 * Domain type enum
 */
export type DomainType = 'SUBDOMAIN' | 'CUSTOM' | 'ALIAS';

/**
 * Website theme model
 */
export interface WebsiteTheme {
  id: string;
  name: string;
  slug: string;
  description?: string;
  previewImageUrl?: string;
  previewUrl?: string;
  category: string;
  industries?: string[];
  tags?: string[];
  isPremium: boolean;
  premiumPrice?: number;
  defaultColors: Record<string, string>;
  defaultTypography: Record<string, string>;
  defaultSettings: Record<string, unknown>;
  isActive: boolean;
  createdAt: string;
  updatedAt: string;
}

/**
 * Website list item model
 */
export interface WebsiteListItem {
  id: string;
  name: string;
  type: WebsiteType;
  status: WebsiteStatus;
  subdomain?: string;
  customDomain?: string;
  sslStatus?: SslStatus;
  publishedAt?: string;
  lastPublishedAt?: string;
  pageCount: number;
  previewUrl?: string;
  liveUrl?: string;
  generationStatus?: GenerationStatus;
  generationProgress?: number;
  createdAt: string;
  updatedAt: string;
}

/**
 * Website details model
 */
export interface Website extends WebsiteListItem {
  organizationId: string;
  businessProfileId?: string;
  description?: string;
  theme?: {
    id: string;
    name: string;
    slug: string;
  };
  themeSettings: Record<string, unknown>;
  brandColors: Record<string, string>;
  typography: Record<string, unknown>;
  customCss?: string;
  seo: {
    siteTitle?: string;
    siteDescription?: string;
    faviconUrl?: string;
    ogImageUrl?: string;
    robotsTxt?: string;
    sitemapUrl?: string;
  };
  analytics: {
    googleAnalyticsId?: string;
    googleTagManagerId?: string;
    facebookPixelId?: string;
    customHeadScripts?: string;
    customBodyScripts?: string;
  };
  pages: PageListItem[];
}

/**
 * Page list item model
 */
export interface PageListItem {
  id: string;
  title: string;
  slug: string;
  pageType: string;
  status: PageStatus;
  isInNavigation: boolean;
  navigationLabel?: string;
  sortOrder: number;
  sectionCount?: number;
  version: number;
  publishedVersion?: number;
  updatedAt: string;
}

/**
 * Page details model
 */
export interface WebsitePage extends PageListItem {
  websiteId: string;
  description?: string;
  content: {
    sections: PageSection[];
  };
  seo: {
    metaTitle?: string;
    metaDescription?: string;
    ogTitle?: string;
    ogDescription?: string;
    ogImageUrl?: string;
    canonicalUrl?: string;
    noIndex?: boolean;
  };
  template?: {
    id: string;
    name: string;
  };
  hierarchy: {
    parentId?: string;
    children?: string[];
  };
  navigation: {
    isInNavigation: boolean;
    label?: string;
    sortOrder: number;
  };
  publishedAt?: string;
  createdAt: string;
}

/**
 * Page section model
 */
export interface PageSection {
  id: string;
  sectionType: string;
  name?: string;
  content: Record<string, unknown>;
  settings: Record<string, unknown>;
  sortOrder: number;
  isVisible: boolean;
  desktopSettings?: Record<string, unknown>;
  tabletSettings?: Record<string, unknown>;
  mobileSettings?: Record<string, unknown>;
}

/**
 * Section type definition model
 */
export interface SectionType {
  id: string;
  typeKey: string;
  name: string;
  description?: string;
  category: string;
  icon?: string;
  contentSchema: Record<string, unknown>;
  settingsSchema: Record<string, unknown>;
  defaultContent: Record<string, unknown>;
  defaultSettings: Record<string, unknown>;
  previewImageUrl?: string;
  isActive: boolean;
  sortOrder: number;
}

/**
 * Media asset model
 */
export interface MediaAsset {
  id: string;
  organizationId: string;
  websiteId?: string;
  fileName: string;
  originalName: string;
  fileType: string;
  mimeType: string;
  fileSize: number;
  fileSizeFormatted: string;
  storageBucket?: string;
  storageKey?: string;
  storageUrl: string;
  cdnUrl?: string;
  thumbnailUrl?: string;
  url: string;
  width?: number;
  height?: number;
  aspectRatio?: string;
  fileExtension?: string;
  altText?: string;
  folder?: string;
  tags?: string[];
  metadata?: Record<string, unknown>;
  usageCount: number;
  createdAt: string;
  updatedAt: string;
}

/**
 * Domain configuration model
 */
export interface DomainConfig {
  id: string;
  websiteId: string;
  domain: string;
  domainType: DomainType;
  dnsConfigured: boolean;
  dnsRecords: DnsRecord[];
  dnsVerifiedAt?: string;
  sslStatus: SslStatus;
  sslCertificateId?: string;
  sslIssuedAt?: string;
  sslExpiresAt?: string;
  isPrimary: boolean;
  isActive: boolean;
  createdAt: string;
  updatedAt: string;
}

/**
 * DNS record model
 */
export interface DnsRecord {
  type: string;
  name: string;
  value: string;
  status: 'PENDING' | 'VERIFIED' | 'FAILED';
}

/**
 * Publish history item model
 */
export interface PublishHistoryItem {
  id: string;
  websiteId: string;
  version: number;
  publishType: 'FULL' | 'INCREMENTAL' | 'PAGE_ONLY';
  pagesPublished: number;
  status: PublishStatusType;
  startedAt?: string;
  completedAt?: string;
  errorMessage?: string;
  changes: PublishChange[];
  deploymentUrl?: string;
  publishedBy?: string;
  createdAt: string;
}

/**
 * Publish change model
 */
export interface PublishChange {
  page: string;
  action: 'CREATED' | 'UPDATED' | 'DELETED' | 'NO_CHANGE';
  details?: string;
}

/**
 * Generation task model
 */
export interface GenerationTask {
  id: string;
  websiteId: string;
  organizationId: string;
  websiteType: WebsiteType;
  status: GenerationStatus;
  progressPercent: number;
  currentStep?: string;
  stepsCompleted: string[];
  totalSteps: number;
  estimatedTimeRemaining?: number;
  errorMessage?: string;
  startedAt?: string;
  completedAt?: string;
  resultWebsite?: WebsiteListItem;
  createdAt: string;
}

/**
 * Storage stats model
 */
export interface StorageStats {
  usedBytes: number;
  usedFormatted: string;
  limitBytes: number;
  limitFormatted: string;
  percentUsed: number;
  totalAssets: number;
  imageCount: number;
  videoCount: number;
  documentCount: number;
}

/**
 * Theme settings model (legacy)
 */
export interface ThemeSettings {
  colors: Record<string, string>;
  typography: Record<string, unknown>;
  layout: Record<string, unknown>;
  components: Record<string, unknown>;
  animations: Record<string, unknown>;
  customCss?: string;
}

/**
 * Website theme colors
 */
export interface WebsiteThemeColors {
  primary: string;
  secondary: string;
  accent: string;
  background: string;
  text: string;
  textMuted: string;
}

/**
 * Website theme typography
 */
export interface WebsiteThemeTypography {
  headingFont: string;
  bodyFont: string;
  baseFontSize: number;
  lineHeight: number;
  scaleRatio: number;
}

/**
 * Website theme layout
 */
export interface WebsiteThemeLayout {
  maxWidth: string;
  containerPadding: string;
  sectionSpacing: string;
  borderRadius: string;
}

/**
 * Website theme components
 */
export interface WebsiteThemeComponents {
  buttonStyle: string;
  cardStyle: string;
  inputStyle: string;
}

/**
 * Website theme customization model (for website-specific theme settings)
 */
export interface WebsiteThemeCustomization {
  id: string;
  websiteId: string;
  templateId: string | null;
  colors: WebsiteThemeColors;
  typography: WebsiteThemeTypography;
  layout: WebsiteThemeLayout;
  components: WebsiteThemeComponents;
  customCss: string;
  createdAt: string;
  updatedAt: string;
}
