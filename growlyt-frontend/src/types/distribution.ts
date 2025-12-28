/**
 * Distribution Module Types - MOD-11 Multi-Channel Content Distribution
 */

// ============================================
// Enums
// ============================================

export type SocialPlatform = 'linkedin' | 'twitter' | 'facebook' | 'instagram';

export type SocialAccountStatus = 'active' | 'expired' | 'revoked' | 'error';

export type SocialPostStatus = 'draft' | 'scheduled' | 'publishing' | 'published' | 'failed' | 'cancelled';

export type RepurposedContentStatus = 'suggested' | 'approved' | 'rejected' | 'scheduled' | 'published';

export type ContentTypeForRepurpose = 'twitter_thread' | 'linkedin_post' | 'instagram_carousel' | 'facebook_post' | 'newsletter_section' | 'email_snippet';

export type EmailPlatform = 'mailchimp' | 'convertkit' | 'activecampaign' | 'klaviyo';

export type NewsletterStatus = 'draft' | 'scheduled' | 'sending' | 'sent' | 'failed' | 'cancelled';

export type NewsletterBlockType = 'heading' | 'paragraph' | 'image' | 'button' | 'divider' | 'list' | 'quote' | 'html';

export type SyndicationChannelType = 'medium' | 'linkedin_article' | 'dev_to' | 'hashnode' | 'haro' | 'custom';

export type SyndicationSubmissionStatus = 'pending' | 'submitted' | 'published' | 'rejected' | 'failed';

// ============================================
// Social Account Models
// ============================================

export interface SocialAccount {
  id: string;
  organizationId: string;
  platform: SocialPlatform;
  platformAccountId: string;
  accountName: string;
  accountHandle?: string;
  profileImageUrl?: string;
  isActive: boolean;
  status: SocialAccountStatus;
  tokenExpiresAt?: string;
  lastSyncAt?: string;
  followerCount: number;
  postCount: number;
  avgEngagementRate?: number;
  connectedBy?: string;
  createdAt: string;
  updatedAt: string;
}

export interface SocialAccountsSummary {
  totalAccounts: number;
  activeAccounts: number;
  expiringAccounts: number;
  totalFollowers: number;
  byPlatform: {
    platform: SocialPlatform;
    count: number;
    followers: number;
    isConnected: boolean;
  }[];
  availablePlatforms: {
    platform: SocialPlatform;
    label: string;
    icon: string;
    isConnected: boolean;
  }[];
}

export interface AccountHealth {
  accountId: string;
  isHealthy: boolean;
  tokenValid: boolean;
  tokenExpiresAt?: string;
  tokenExpiresInDays?: number;
  lastSuccessfulPost?: string;
  failedPostsCount: number;
  issues: {
    type: string;
    message: string;
    severity: 'low' | 'medium' | 'high';
  }[];
  recommendations: string[];
}

export interface OAuthInitResponse {
  authorizationUrl: string;
  state: string;
  platform: SocialPlatform;
}

// ============================================
// Social Post Models
// ============================================

export interface SocialPost {
  id: string;
  organizationId: string;
  accountId: string;
  account?: {
    id: string;
    platform: SocialPlatform;
    accountName: string;
    accountHandle?: string;
  };
  platform: SocialPlatform;
  content: string;
  mediaUrls: string[];
  mediaType?: 'image' | 'video' | 'carousel';
  linkUrl?: string;
  linkPreview?: {
    title: string;
    description: string;
    imageUrl: string;
  };
  hashtags: string[];
  mentions: string[];
  firstComment?: string;
  status: SocialPostStatus;
  scheduledAt?: string;
  publishedAt?: string;
  platformPostId?: string;
  platformPostUrl?: string;
  impressions: number;
  engagements: number;
  clicks: number;
  shares: number;
  comments: number;
  likes: number;
  engagementRate?: number;
  retryCount: number;
  lastError?: string;
  sourcePageId?: string;
  sourceArticleId?: string;
  repurposedContentId?: string;
  createdBy?: string;
  createdAt: string;
  updatedAt: string;
}

export interface PostCalendarDay {
  date: string;
  posts: SocialPost[];
  count: number;
  hasScheduled: boolean;
  hasPublished: boolean;
  hasFailed: boolean;
}

export interface PostCalendarResponse {
  startDate: string;
  endDate: string;
  days: PostCalendarDay[];
  totalScheduled: number;
  totalPublished: number;
  totalFailed: number;
  byPlatform: {
    platform: SocialPlatform;
    scheduled: number;
    published: number;
  }[];
}

export interface OptimalTimeSuggestion {
  platform: SocialPlatform;
  dayOfWeek: string;
  hour: number;
  minute: number;
  timezone: string;
  suggestedTime: string;
  engagementScore: number;
  reason: string;
}

export interface PostPreview {
  platform: SocialPlatform;
  characterCount: number;
  characterLimit: number;
  isValid: boolean;
  warnings: string[];
  formattedContent: string;
  hashtagCount: number;
  mentionCount: number;
  linkDetected: boolean;
  estimatedReach?: number;
}

// ============================================
// Content Repurposing Models
// ============================================

export interface RepurposedContent {
  id: string;
  organizationId: string;
  sourceType: 'page' | 'article' | 'manual';
  sourceId?: string;
  sourceTitle?: string;
  sourceUrl?: string;
  targetContentType: ContentTypeForRepurpose;
  targetPlatform: SocialPlatform | 'newsletter';
  generatedContent: string;
  threadParts?: string[];
  carouselSlides?: { text: string; imagePrompt?: string }[];
  suggestedHashtags: string[];
  suggestedMediaPrompt?: string;
  status: RepurposedContentStatus;
  approvedBy?: string;
  approvedAt?: string;
  rejectedReason?: string;
  scheduledPostId?: string;
  publishedAt?: string;
  aiModel?: string;
  aiPromptUsed?: string;
  createdAt: string;
  updatedAt: string;
}

export interface SuggestionsSummary {
  pendingSuggestions: number;
  approvedThisWeek: number;
  publishedThisWeek: number;
  rejectedThisWeek: number;
  byContentType: Record<ContentTypeForRepurpose, number>;
  byPlatform: Record<string, number>;
}

export interface ContentTypeInfo {
  type: ContentTypeForRepurpose;
  label: string;
  description: string;
  targetPlatforms: SocialPlatform[];
  characterLimit?: number;
  bestPractices: string[];
}

// ============================================
// Social Analytics Models
// ============================================

export interface OverviewMetrics {
  totalPosts: number;
  totalImpressions: number;
  totalEngagements: number;
  totalClicks: number;
  avgEngagementRate: number;
  impressionsChange: number;
  engagementsChange: number;
  clicksChange: number;
}

export interface PlatformMetrics {
  platform: SocialPlatform;
  posts: number;
  impressions: number;
  engagements: number;
  clicks: number;
  shares: number;
  comments: number;
  likes: number;
  avgEngagementRate: number;
  followerGrowth: number;
}

export interface TimelineDataPoint {
  date: string;
  impressions: number;
  engagements: number;
  clicks: number;
  posts: number;
}

export interface TimelineResponse {
  granularity: 'hour' | 'day' | 'week' | 'month';
  data: TimelineDataPoint[];
  totals: {
    impressions: number;
    engagements: number;
    clicks: number;
    posts: number;
  };
}

export interface TopPost {
  id: string;
  platform: SocialPlatform;
  content: string;
  publishedAt: string;
  impressions: number;
  engagements: number;
  engagementRate: number;
  platformPostUrl?: string;
}

export interface HeatmapCell {
  dayOfWeek: number;
  hour: number;
  engagements: number;
  posts: number;
  avgEngagementRate: number;
}

export interface HeatmapResponse {
  cells: HeatmapCell[];
  bestTimes: { dayOfWeek: number; hour: number; score: number }[];
  platform?: SocialPlatform;
}

export interface PostingInsights {
  optimalTimes: OptimalTimeSuggestion[];
  frequencyRecommendation: {
    platform: SocialPlatform;
    currentFrequency: number;
    recommendedFrequency: number;
    message: string;
  }[];
  contentTypePerformance: {
    type: string;
    avgEngagement: number;
    count: number;
  }[];
  hashtagPerformance: {
    hashtag: string;
    avgEngagement: number;
    usageCount: number;
  }[];
}

export interface SocialAnalyticsDashboard {
  overview: OverviewMetrics;
  byPlatform: PlatformMetrics[];
  timeline: TimelineDataPoint[];
  topPosts: TopPost[];
}

// ============================================
// Email Integration Models
// ============================================

export interface EmailIntegration {
  id: string;
  organizationId: string;
  platform: EmailPlatform;
  platformLabel: string;
  platformIcon: string;
  accountId?: string;
  accountName?: string;
  isActive: boolean;
  syncStatus: 'pending' | 'syncing' | 'synced' | 'error';
  syncError?: string;
  lastSyncAt?: string;
  lists: MailingList[];
  defaultListId?: string;
  totalSubscribers: number;
  createdAt: string;
  updatedAt: string;
}

export interface MailingList {
  id: string;
  name: string;
  memberCount: number;
  isDefault: boolean;
}

export interface PlatformInfo {
  platform: EmailPlatform;
  label: string;
  description: string;
  logoUrl: string;
  features: string[];
  requiresApiSecret: boolean;
  requiresServerPrefix: boolean;
}

export interface IntegrationSummary {
  connectedPlatforms: number;
  totalLists: number;
  totalSubscribers: number;
  integrations: EmailIntegration[];
  availablePlatforms: PlatformInfo[];
}

// ============================================
// Newsletter Models
// ============================================

export interface Newsletter {
  id: string;
  organizationId: string;
  integrationId?: string;
  integration?: {
    id: string;
    platform: EmailPlatform;
    accountName?: string;
  };
  title: string;
  subject: string;
  preheader?: string;
  fromName: string;
  fromEmail: string;
  replyTo?: string;
  content: NewsletterBlock[];
  contentHtml?: string;
  templateId?: string;
  listIds: string[];
  segmentIds?: string[];
  status: NewsletterStatus;
  scheduledAt?: string;
  sentAt?: string;
  totalRecipients: number;
  delivered: number;
  opened: number;
  clicked: number;
  unsubscribed: number;
  bounced: number;
  openRate?: number;
  clickRate?: number;
  sourcePageId?: string;
  sourceArticleId?: string;
  createdBy?: string;
  createdAt: string;
  updatedAt: string;
}

export interface NewsletterBlock {
  id: string;
  type: NewsletterBlockType;
  content: string;
  settings?: {
    level?: number;
    alignment?: 'left' | 'center' | 'right';
    backgroundColor?: string;
    textColor?: string;
    imageUrl?: string;
    imageAlt?: string;
    buttonText?: string;
    buttonUrl?: string;
    buttonStyle?: string;
    listStyle?: 'bullet' | 'numbered';
    items?: string[];
  };
  order: number;
}

export interface NewsletterTemplate {
  id: string;
  name: string;
  description: string;
  previewImageUrl: string;
  blocks: NewsletterBlock[];
  category: string;
}

export interface NewsletterAnalytics {
  newsletterId: string;
  totalRecipients: number;
  delivered: number;
  deliveryRate: number;
  opened: number;
  uniqueOpens: number;
  openRate: number;
  clicked: number;
  uniqueClicks: number;
  clickRate: number;
  unsubscribed: number;
  unsubscribeRate: number;
  bounced: number;
  bounceRate: number;
  topLinks: { url: string; clicks: number }[];
  opensByHour: { hour: number; opens: number }[];
  deviceBreakdown: { device: string; count: number }[];
}

export interface NewsletterPreview {
  html: string;
  plainText: string;
  subject: string;
  preheader?: string;
}

// ============================================
// Syndication Models
// ============================================

export interface SyndicationChannel {
  id: string;
  organizationId?: string;
  name: string;
  channelType: SyndicationChannelType;
  description?: string;
  websiteUrl?: string;
  logoUrl?: string;
  isGlobal: boolean;
  isActive: boolean;
  requiresAuth: boolean;
  authConfigured: boolean;
  submissionMethod: 'api' | 'email' | 'manual' | 'rss';
  estimatedReach?: number;
  domainAuthority?: number;
  createdAt: string;
  updatedAt: string;
}

export interface SyndicationSubmission {
  id: string;
  organizationId: string;
  channelId: string;
  channel?: {
    id: string;
    name: string;
    channelType: SyndicationChannelType;
    logoUrl?: string;
  };
  sourceType: 'page' | 'article';
  sourceId: string;
  sourceTitle: string;
  sourceUrl?: string;
  submittedContent?: string;
  customTitle?: string;
  customExcerpt?: string;
  tags?: string[];
  status: SyndicationSubmissionStatus;
  submittedAt?: string;
  publishedAt?: string;
  publishedUrl?: string;
  rejectionReason?: string;
  trafficGenerated: number;
  backlinksGained: number;
  submittedBy?: string;
  createdAt: string;
  updatedAt: string;
}

export interface SyndicationSummary {
  totalChannels: number;
  activeChannels: number;
  pendingSubmissions: number;
  publishedSubmissions: number;
  rejectedSubmissions: number;
  totalTrafficGenerated: number;
  totalBacklinksGained: number;
  recentSubmissions: SyndicationSubmission[];
}

export interface HaroQuery {
  id: string;
  subject: string;
  query: string;
  category: string;
  outlet?: string;
  requirements?: string;
  deadline: string;
  receivedAt: string;
  isRelevant: boolean;
  relevanceScore?: number;
  suggestedResponse?: string;
}

export interface HaroResponse {
  id: string;
  queryId: string;
  response: string;
  authorName: string;
  authorTitle: string;
  authorBio?: string;
  companyName?: string;
  websiteUrl?: string;
  submittedAt: string;
  status: 'draft' | 'submitted' | 'accepted' | 'rejected';
}

// ============================================
// Distribution Dashboard Models
// ============================================

export interface DistributionDashboard {
  social: {
    connectedAccounts: number;
    totalFollowers: number;
    scheduledPosts: number;
    publishedThisMonth: number;
    totalImpressions: number;
    totalEngagements: number;
    avgEngagementRate: number;
    postsByPlatform: Record<SocialPlatform, number>;
    engagementsByPlatform: Record<SocialPlatform, number>;
  };
  email: {
    connectedPlatforms: number;
    totalSubscribers: number;
    newslettersSentThisMonth: number;
    scheduledNewsletters: number;
    avgOpenRate: number;
    avgClickRate: number;
    totalOpens: number;
    totalClicks: number;
  };
  syndication: {
    availableChannels: number;
    pendingSubmissions: number;
    publishedSubmissions: number;
    totalTraffic: number;
    totalBacklinks: number;
    haroOpportunities: number;
  };
  repurposing: {
    pendingSuggestions: number;
    approvedThisWeek: number;
    publishedThisWeek: number;
    byContentType: Record<ContentTypeForRepurpose, number>;
  };
  connectedAccounts: SocialAccount[];
  upcomingPosts: SocialPost[];
  pendingSuggestions: RepurposedContent[];
  optimalTimes: OptimalTimeSuggestion[];
}

// ============================================
// Request Types
// ============================================

export interface OAuthInitRequest {
  platform: SocialPlatform;
  redirectUri: string;
}

export interface OAuthCallbackRequest {
  platform: SocialPlatform;
  code: string;
  state: string;
}

export interface UpdateAccountRequest {
  isActive?: boolean;
}

export interface CreatePostRequest {
  accountId: string;
  content: string;
  mediaUrls?: string[];
  mediaType?: 'image' | 'video' | 'carousel';
  linkUrl?: string;
  hashtags?: string[];
  mentions?: string[];
  firstComment?: string;
  scheduledAt?: string;
  sourcePageId?: string;
  sourceArticleId?: string;
}

export interface BulkCreatePostRequest {
  accountIds: string[];
  content: string;
  mediaUrls?: string[];
  hashtags?: string[];
  scheduledAt?: string;
  adaptContentPerPlatform?: boolean;
}

export interface UpdatePostRequest {
  content?: string;
  mediaUrls?: string[];
  hashtags?: string[];
  scheduledAt?: string;
  firstComment?: string;
}

export interface GenerateContentRequest {
  sourceType: 'page' | 'article' | 'manual';
  sourceId?: string;
  manualContent?: string;
  targetContentTypes: ContentTypeForRepurpose[];
  targetPlatforms: (SocialPlatform | 'newsletter')[];
  tone?: string;
  additionalInstructions?: string;
}

export interface GenerateFromPageRequest {
  pageId: string;
  targetContentTypes: ContentTypeForRepurpose[];
  targetPlatforms: (SocialPlatform | 'newsletter')[];
}

export interface ApproveContentRequest {
  editedContent?: string;
  scheduledAt?: string;
  accountId?: string;
}

export interface ConnectEmailRequest {
  platform: EmailPlatform;
  apiKey: string;
  apiSecret?: string;
  serverPrefix?: string;
}

export interface UpdateIntegrationRequest {
  defaultListId?: string;
  isActive?: boolean;
}

export interface CreateNewsletterRequest {
  integrationId?: string;
  title: string;
  subject: string;
  preheader?: string;
  fromName: string;
  fromEmail: string;
  replyTo?: string;
  content: NewsletterBlock[];
  templateId?: string;
  listIds: string[];
}

export interface UpdateNewsletterRequest {
  title?: string;
  subject?: string;
  preheader?: string;
  fromName?: string;
  fromEmail?: string;
  content?: NewsletterBlock[];
  listIds?: string[];
}

export interface ScheduleNewsletterRequest {
  scheduledAt: string;
  timezone?: string;
}

export interface TestEmailRequest {
  emails: string[];
}

export interface CreateFromPageRequest {
  pageId: string;
  integrationId?: string;
  listIds: string[];
  templateId?: string;
}

export interface CreateChannelRequest {
  name: string;
  channelType: SyndicationChannelType;
  description?: string;
  websiteUrl?: string;
  authConfig?: Record<string, string>;
}

export interface UpdateChannelRequest {
  name?: string;
  description?: string;
  isActive?: boolean;
  authConfig?: Record<string, string>;
}

export interface SubmitContentRequest {
  sourceType: 'page' | 'article';
  sourceId: string;
  channelIds: string[];
  customTitle?: string;
  customExcerpt?: string;
  tags?: string[];
}

export interface HaroResponseRequest {
  response: string;
  authorName: string;
  authorTitle: string;
  authorBio?: string;
  companyName?: string;
  websiteUrl?: string;
}

export interface MediumPublishRequest {
  pageId?: string;
  articleId?: string;
  title: string;
  content: string;
  tags?: string[];
  canonicalUrl?: string;
  publishStatus?: 'public' | 'draft' | 'unlisted';
}

export interface LinkedInPublishRequest {
  pageId?: string;
  articleId?: string;
  title: string;
  content: string;
  visibility?: 'public' | 'connections';
}
