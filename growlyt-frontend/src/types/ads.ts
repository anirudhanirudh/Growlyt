/**
 * Paid Ads Engine Types - MOD-20
 * TypeScript types for AI-powered paid advertising management
 */

// ============================================
// Enums
// ============================================

export type AdPlatform = 'GOOGLE_ADS' | 'META' | 'LINKEDIN' | 'TWITTER' | 'TIKTOK';

export type CampaignObjective =
  | 'AWARENESS'
  | 'TRAFFIC'
  | 'ENGAGEMENT'
  | 'LEADS'
  | 'CONVERSIONS'
  | 'SALES';

export type BidStrategy =
  | 'MANUAL_CPC'
  | 'MAXIMIZE_CLICKS'
  | 'MAXIMIZE_CONVERSIONS'
  | 'TARGET_CPA'
  | 'TARGET_ROAS'
  | 'COST_CAP'
  | 'BID_CAP';

export type AdStatus =
  | 'DRAFT'
  | 'PENDING_REVIEW'
  | 'ACTIVE'
  | 'PAUSED'
  | 'COMPLETED'
  | 'REJECTED';

export type CreativeType =
  | 'IMAGE'
  | 'VIDEO'
  | 'CAROUSEL'
  | 'HTML5'
  | 'RESPONSIVE';

export type AdFormat =
  | 'SEARCH'
  | 'DISPLAY'
  | 'VIDEO'
  | 'CAROUSEL'
  | 'STORY'
  | 'SHOPPING'
  | 'APP'
  | 'NATIVE'
  | 'LEAD_FORM';

export type AudienceType =
  | 'CUSTOM'
  | 'LOOKALIKE'
  | 'SAVED'
  | 'INTEREST'
  | 'RETARGETING';

export type AdProviderType = 'AD_COPY_LLM' | 'AD_IMAGE' | 'AD_VIDEO';

export type AdProviderCode =
  | 'GROQ'
  | 'POLLINATIONS'
  | 'TOGETHER_AI'
  | 'OPENAI'
  | 'ANTHROPIC'
  | 'IDEOGRAM'
  | 'REPLICATE';

export type AdProviderTier = 'FREE' | 'PAY_PER_USE' | 'SELF_HOSTED';

// ============================================
// Platform Connection Types
// ============================================

export interface AdPlatformConnection {
  id: string;
  platform: AdPlatform;
  accountId?: string;
  accountName?: string;
  accessToken?: string;
  refreshToken?: string;
  tokenExpiresAt?: string;
  isConnected: boolean;
  needsReconnect?: boolean;
  scopes?: string[];
  connectedAt?: string;
  lastSyncedAt?: string;
  createdAt: string;
  updatedAt?: string;
}

// ============================================
// Campaign Types
// ============================================

export interface AdCampaign {
  id: string;
  name: string;
  platform: AdPlatform;
  platformCampaignId?: string;
  objective: CampaignObjective;
  status: AdStatus;
  // Budget
  dailyBudget?: number;
  totalBudget?: number;
  currency: string;
  // Bidding
  bidStrategy: BidStrategy;
  targetCpa?: number;
  targetRoas?: number;
  maxCpc?: number;
  // Schedule
  startDate?: string;
  endDate?: string;
  // Targeting
  targetingConfig?: TargetingConfig;
  // Performance Metrics
  impressions: number;
  clicks: number;
  conversions: number;
  spend: number;
  revenue: number;
  ctr: number;
  cpc: number;
  cpa: number;
  roas: number;
  // Meta
  adSetCount?: number;
  adCount?: number;
  syncedAt?: string;
  createdAt: string;
  updatedAt?: string;
  createdBy?: string;
}

export interface TargetingConfig {
  locations?: string[];
  excludedLocations?: string[];
  languages?: string[];
  ageMin?: number;
  ageMax?: number;
  genders?: string[];
  interests?: string[];
  behaviors?: string[];
  keywords?: string[];
  negativeKeywords?: string[];
  placements?: string[];
  devices?: string[];
  customAudiences?: string[];
  lookalikeAudiences?: string[];
}

// ============================================
// Ad Set Types
// ============================================

export interface AdSet {
  id: string;
  campaignId: string;
  name: string;
  platformAdSetId?: string;
  status: AdStatus;
  // Audience
  audienceId?: string;
  audienceName?: string;
  // Budget & Bidding (can override campaign)
  dailyBudget?: number;
  bidAmount?: number;
  bidStrategy?: BidStrategy;
  // Schedule
  startDate?: string;
  endDate?: string;
  // Performance Metrics
  impressions: number;
  clicks: number;
  conversions: number;
  spend: number;
  revenue: number;
  ctr: number;
  cpc: number;
  cpa: number;
  roas: number;
  // Meta
  adCount?: number;
  createdAt: string;
  updatedAt?: string;
}

// ============================================
// Ad Types
// ============================================

export interface Ad {
  id: string;
  adSetId: string;
  campaignId: string;
  name: string;
  platformAdId?: string;
  status: AdStatus;
  format: AdFormat;
  // Creative
  creativeId?: string;
  headline?: string;
  headlines?: string[];
  description?: string;
  descriptions?: string[];
  displayUrl?: string;
  destinationUrl: string;
  callToAction?: string;
  // Media
  imageUrl?: string;
  imageUrls?: string[];
  videoUrl?: string;
  videoId?: string;
  thumbnailUrl?: string;
  // Performance Metrics
  impressions: number;
  clicks: number;
  conversions: number;
  spend: number;
  revenue: number;
  ctr: number;
  cpc: number;
  cpa: number;
  roas: number;
  qualityScore?: number;
  relevanceScore?: number;
  // Meta
  rejectionReason?: string;
  createdAt: string;
  updatedAt?: string;
}

// ============================================
// Creative Types
// ============================================

export interface AdCreative {
  id: string;
  name: string;
  type: CreativeType;
  // Content
  headline?: string;
  headlines?: string[];
  description?: string;
  descriptions?: string[];
  // Media
  imageUrl?: string;
  imageUrls?: string[];
  videoUrl?: string;
  videoId?: string;
  thumbnailUrl?: string;
  // AI Generation
  isAiGenerated: boolean;
  generationPrompt?: string;
  providerCode?: string;
  // Specs
  width?: number;
  height?: number;
  aspectRatio?: string;
  fileSize?: number;
  format?: string;
  // Meta
  usageCount?: number;
  tags?: string[];
  createdAt: string;
  updatedAt?: string;
}

export interface GeneratedCreative {
  type: 'copy' | 'image' | 'both';
  // Copy
  headlines?: string[];
  descriptions?: string[];
  callToActions?: string[];
  // Image
  imageUrl?: string;
  imageUrls?: string[];
  thumbnailUrl?: string;
  // Meta
  prompt: string;
  providerCode: string;
  generatedAt: string;
}

// ============================================
// Audience Types
// ============================================

export interface AdAudience {
  id: string;
  name: string;
  description?: string;
  type: AudienceType;
  // Size
  estimatedSize?: number;
  estimatedSizeMin?: number;
  estimatedSizeMax?: number;
  // Definition
  definition?: AudienceDefinition;
  // Source (for lookalikes)
  sourceAudienceId?: string;
  sourceAudienceName?: string;
  lookalikePercentage?: number;
  // Platform sync
  platformAudienceId?: string;
  platform?: AdPlatform;
  syncedAt?: string;
  // Meta
  usedInCampaigns?: number;
  isActive: boolean;
  tags?: string[];
  createdAt: string;
  updatedAt?: string;
}

export interface AudienceDefinition {
  locations?: string[];
  languages?: string[];
  ageMin?: number;
  ageMax?: number;
  genders?: string[];
  interests?: string[];
  behaviors?: string[];
  customRules?: AudienceRule[];
}

export interface AudienceRule {
  type: 'include' | 'exclude';
  field: string;
  operator: string;
  value: string | string[];
}

// ============================================
// Analytics & Performance Types
// ============================================

export interface AdsDashboard {
  // Overview Metrics
  totalSpend: number;
  totalRevenue: number;
  totalImpressions: number;
  totalClicks: number;
  totalConversions: number;
  overallRoas: number;
  overallCtr: number;
  overallCpc: number;
  overallCpa: number;
  // Changes (vs previous period)
  spendChange?: number;
  revenueChange?: number;
  impressionsChange?: number;
  clicksChange?: number;
  conversionsChange?: number;
  roasChange?: number;
  // Breakdown
  byPlatform: PlatformMetrics[];
  byCampaign: CampaignMetrics[];
  // Top Performers
  topCampaigns: CampaignSummary[];
  topAds: AdSummary[];
  // Trend
  dailyTrend: DailyAdMetrics[];
  // Budget
  budgetUtilization: number;
  remainingBudget: number;
}

export interface PlatformMetrics {
  platform: AdPlatform;
  spend: number;
  revenue: number;
  impressions: number;
  clicks: number;
  conversions: number;
  roas: number;
  ctr: number;
  cpc: number;
  cpa: number;
  campaignCount: number;
  percentage: number;
}

export interface CampaignMetrics {
  campaignId: string;
  campaignName: string;
  platform: AdPlatform;
  status: AdStatus;
  spend: number;
  revenue: number;
  impressions: number;
  clicks: number;
  conversions: number;
  roas: number;
  ctr: number;
}

export interface CampaignSummary {
  id: string;
  name: string;
  platform: AdPlatform;
  status: AdStatus;
  spend: number;
  revenue: number;
  roas: number;
  conversions: number;
}

export interface AdSummary {
  id: string;
  name: string;
  campaignName: string;
  platform: AdPlatform;
  thumbnailUrl?: string;
  spend: number;
  conversions: number;
  ctr: number;
  cpa: number;
}

export interface DailyAdMetrics {
  date: string;
  spend: number;
  revenue: number;
  impressions: number;
  clicks: number;
  conversions: number;
  roas: number;
}

export interface AdAnalytics {
  // Period info
  startDate: string;
  endDate: string;
  // Aggregated Metrics
  totalSpend: number;
  totalRevenue: number;
  totalImpressions: number;
  totalClicks: number;
  totalConversions: number;
  avgCtr: number;
  avgCpc: number;
  avgCpa: number;
  avgRoas: number;
  // Comparisons
  spendChange?: number;
  revenueChange?: number;
  conversionChange?: number;
  // Breakdown by dimension
  byPlatform: PlatformMetrics[];
  byCampaign: CampaignMetrics[];
  byObjective: ObjectiveMetrics[];
  byAudience: AudienceMetrics[];
  // Timeline
  timeline: DailyAdMetrics[];
  // Insights
  insights: AdInsight[];
}

export interface ObjectiveMetrics {
  objective: CampaignObjective;
  campaignCount: number;
  spend: number;
  conversions: number;
  avgCpa: number;
  avgRoas: number;
}

export interface AudienceMetrics {
  audienceId: string;
  audienceName: string;
  audienceType: AudienceType;
  spend: number;
  conversions: number;
  cpa: number;
  roas: number;
}

export interface AdInsight {
  type: 'success' | 'warning' | 'info' | 'error';
  title: string;
  description: string;
  metric?: string;
  value?: number;
  change?: number;
  action?: string;
}

// ============================================
// Budget Optimization Types
// ============================================

export interface BudgetRecommendation {
  recommendations: BudgetRecommendationItem[];
  totalCurrentBudget: number;
  totalRecommendedBudget: number;
  expectedImpact: BudgetImpact;
  generatedAt: string;
}

export interface BudgetRecommendationItem {
  campaignId: string;
  campaignName: string;
  platform: AdPlatform;
  currentBudget: number;
  recommendedBudget: number;
  changeAmount: number;
  changePercent: number;
  reasoning: string;
  confidence: number;
  expectedRoasChange?: number;
  expectedConversionChange?: number;
  priority: 'high' | 'medium' | 'low';
}

export interface BudgetImpact {
  expectedRoasChange: number;
  expectedConversionChange: number;
  expectedRevenueChange: number;
  projectedRoas: number;
  projectedConversions: number;
  projectedRevenue: number;
}

// ============================================
// Bid Optimization Types
// ============================================

export interface BidOptimizationRule {
  id: string;
  name: string;
  campaignId?: string;
  adSetId?: string;
  isEnabled: boolean;
  // Condition
  conditionType: string;
  conditionOperator: string;
  conditionValue: number;
  lookbackDays: number;
  // Action
  actionType: string;
  actionValue: number;
  minBid?: number;
  maxBid?: number;
  // Execution
  lastExecutedAt?: string;
  executionCount: number;
  lastActionTaken?: string;
  createdAt: string;
  updatedAt?: string;
}

// ============================================
// Competitor Intelligence Types
// ============================================

export interface CompetitorAd {
  id: string;
  competitorDomain: string;
  competitorName?: string;
  platform: AdPlatform;
  format?: AdFormat;
  // Creative
  headline?: string;
  description?: string;
  imageUrl?: string;
  videoUrl?: string;
  destinationUrl?: string;
  callToAction?: string;
  // Analysis
  estimatedSpend?: number;
  estimatedImpressions?: number;
  firstSeenAt?: string;
  lastSeenAt?: string;
  isActive: boolean;
  // Categories
  category?: string;
  keywords?: string[];
  targetingHints?: string[];
  // Meta
  sourceLibrary?: string;
  createdAt: string;
}

export interface CompetitorAdAnalysis {
  totalAds: number;
  activeAds: number;
  totalEstimatedSpend: number;
  byPlatform: CompetitorPlatformBreakdown[];
  byFormat: CompetitorFormatBreakdown[];
  topCompetitors: CompetitorSummary[];
  trendingKeywords: string[];
  commonCtas: string[];
  insights: string[];
}

export interface CompetitorPlatformBreakdown {
  platform: AdPlatform;
  adCount: number;
  estimatedSpend: number;
  percentage: number;
}

export interface CompetitorFormatBreakdown {
  format: AdFormat;
  adCount: number;
  percentage: number;
}

export interface CompetitorSummary {
  domain: string;
  name?: string;
  adCount: number;
  estimatedSpend: number;
  primaryPlatform: AdPlatform;
  lastSeenAt: string;
}

// ============================================
// AI Provider Types
// ============================================

export interface AiAdProvider {
  id: string;
  name: string;
  providerType: AdProviderType;
  providerCode: AdProviderCode;
  tier: AdProviderTier;
  apiEndpoint?: string;
  isSelfHosted: boolean;
  selfHostedEndpoint?: string;
  // Capabilities
  supportsHeadlines: boolean;
  supportsDescriptions: boolean;
  supportsImages: boolean;
  supportsVideo: boolean;
  maxHeadlineLength?: number;
  maxDescriptionLength?: number;
  // Cost
  costPerGeneration?: number;
  freeGenerationsMonthly?: number;
  // Status
  isEnabled: boolean;
  isFallback: boolean;
  priority: number;
  healthStatus?: string;
  lastHealthCheckAt?: string;
  // Usage
  totalGenerations?: number;
  successRate?: number;
  avgGenerationTimeMs?: number;
  createdAt: string;
  updatedAt?: string;
}

// ============================================
// Request/Response Types
// ============================================

export interface CreateCampaignRequest {
  name: string;
  platform: AdPlatform;
  objective: CampaignObjective;
  dailyBudget?: number;
  totalBudget?: number;
  currency?: string;
  bidStrategy?: BidStrategy;
  targetCpa?: number;
  targetRoas?: number;
  maxCpc?: number;
  startDate?: string;
  endDate?: string;
  targeting?: TargetingConfig;
}

export interface UpdateCampaignRequest {
  name?: string;
  dailyBudget?: number;
  totalBudget?: number;
  bidStrategy?: BidStrategy;
  targetCpa?: number;
  targetRoas?: number;
  maxCpc?: number;
  startDate?: string;
  endDate?: string;
  targeting?: TargetingConfig;
}

export interface CreateAudienceRequest {
  name: string;
  description?: string;
  type: AudienceType;
  definition?: AudienceDefinition;
  sourceAudienceId?: string;
  lookalikePercentage?: number;
  platform?: AdPlatform;
  tags?: string[];
}

export interface CreateCreativeRequest {
  name: string;
  type: CreativeType;
  headline?: string;
  headlines?: string[];
  description?: string;
  descriptions?: string[];
  imageUrl?: string;
  imageUrls?: string[];
  videoUrl?: string;
  videoId?: string;
  thumbnailUrl?: string;
  width?: number;
  height?: number;
  aspectRatio?: string;
  tags?: string[];
}

export interface GenerateCreativeRequest {
  type: 'copy' | 'image' | 'both';
  // Context
  businessDescription?: string;
  productName?: string;
  targetAudience?: string;
  tone?: string;
  platform?: AdPlatform;
  objective?: CampaignObjective;
  // Copy generation
  copyPrompt?: string;
  headlineCount?: number;
  descriptionCount?: number;
  maxHeadlineLength?: number;
  maxDescriptionLength?: number;
  includeCtaOptions?: boolean;
  // Image generation
  imagePrompt?: string;
  imageStyle?: string;
  imageCount?: number;
  aspectRatio?: string;
  // Provider preferences
  preferredCopyProvider?: AdProviderCode;
  preferredImageProvider?: AdProviderCode;
}

// ============================================
// Stats Types
// ============================================

export interface AdStats {
  totalCampaigns: number;
  activeCampaigns: number;
  draftCampaigns: number;
  pausedCampaigns: number;
  totalCreatives: number;
  totalAudiences: number;
  totalSpendToday: number;
  totalSpendThisMonth: number;
  totalRevenueToday: number;
  totalRevenueThisMonth: number;
  avgRoasThisMonth: number;
}
