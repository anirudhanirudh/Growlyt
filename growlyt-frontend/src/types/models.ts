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
