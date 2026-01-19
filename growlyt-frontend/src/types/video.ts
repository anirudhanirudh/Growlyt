/**
 * Video Engine Types - MOD-18
 * TypeScript types for AI video content generation
 */

// ============================================
// Avatar Types
// ============================================

export interface Avatar {
  id: string;
  name: string;
  type: AvatarType;
  gender?: string;
  photoUrl?: string;
  videoUrl?: string;
  thumbnailUrl?: string;
  realismLevel?: number;
  realismConfig?: AvatarRealismConfig;
  providerCode?: string;
  providerAvatarId?: string;
  tags?: string[];
  isStock: boolean;
  isCustom: boolean;
  isEnabled: boolean;
  createdAt: string;
  updatedAt?: string;
}

export type AvatarType = 'REALISTIC' | 'CARTOON' | 'ANIMATED' | 'CUSTOM' | 'INSTANT';

export interface AvatarRealismConfig {
  skinTexture?: number;
  eyeMovement?: number;
  microExpressions?: number;
  breathingMotion?: boolean;
  blinkRate?: number;
}

// ============================================
// Voice Types
// ============================================

export interface VoiceProfile {
  id: string;
  name: string;
  providerCode: string;
  providerVoiceId?: string;
  language: string;
  gender?: string;
  style?: string;
  sampleAudioUrl?: string;
  isStock: boolean;
  isCustom: boolean;
  isCloned: boolean;
  cloneSourceUrl?: string;
  isEnabled: boolean;
  createdAt: string;
  updatedAt?: string;
}

// ============================================
// Video Project Types
// ============================================

export interface VideoProject {
  id: string;
  title: string;
  description?: string;
  videoType: VideoType;
  videoFormat: VideoFormat;
  script?: string;
  avatarId?: string;
  avatarName?: string;
  voiceId?: string;
  voiceName?: string;
  templateId?: string;
  templateName?: string;
  sourceArticleId?: string;
  sourceArticleTitle?: string;
  targetDurationSeconds?: number;
  actualDurationSeconds?: number;
  aspectRatio: string;
  resolution: string;
  backgroundMusicUrl?: string;
  backgroundMusicVolume?: number;
  status: VideoStatus;
  videoUrl?: string;
  thumbnailUrl?: string;
  errorMessage?: string;
  sceneCount?: number;
  createdAt: string;
  updatedAt?: string;
}

export type VideoType =
  | 'TALKING_HEAD'
  | 'EXPLAINER'
  | 'PRODUCT_DEMO'
  | 'TUTORIAL'
  | 'TESTIMONIAL'
  | 'SHORT_FORM'
  | 'CUSTOM';

export type VideoFormat =
  | 'LANDSCAPE'
  | 'PORTRAIT'
  | 'SQUARE';

export type VideoStatus =
  | 'DRAFT'
  | 'PENDING'
  | 'GENERATING'
  | 'COMPLETED'
  | 'READY'
  | 'PUBLISHED'
  | 'FAILED'
  | 'ARCHIVED';

// ============================================
// Video Scene Types
// ============================================

export interface VideoScene {
  id: string;
  projectId: string;
  sequenceNumber: number;
  script?: string;
  voiceOverText?: string;
  avatarId?: string;
  durationSeconds?: number;
  backgroundImageUrl?: string;
  backgroundVideoUrl?: string;
  transitionType?: string;
  transitionDurationMs?: number;
  textOverlays?: TextOverlay[];
  status: string;
  audioUrl?: string;
  videoUrl?: string;
  createdAt: string;
  // Convenience fields for frontend
  thumbnailUrl?: string;
}

export interface TextOverlay {
  text: string;
  x: number;
  y: number;
  fontSize: number;
  fontColor: string;
  fontFamily?: string;
  animation?: string;
  startTime?: number;
  endTime?: number;
}

// ============================================
// Short-Form Types
// ============================================

export interface ShortForm {
  id: string;
  projectId?: string;
  sourceArticleId?: string;
  sourceArticleTitle?: string;
  hookText: string;
  script: string;
  targetPlatforms: string[];
  videoFormat: string;
  targetDurationSeconds: number;
  avatarId?: string;
  avatarName?: string;
  voiceId?: string;
  voiceName?: string;
  captionStyle: string;
  musicStyle?: string;
  status: string;
  progress: number;
  errorMessage?: string;
  videoUrl?: string;
  thumbnailUrl?: string;
  scheduledAt?: string;
  hookScore?: number;
  engagementPrediction?: number;
  createdAt: string;
}

export interface HookAnalysis {
  hookText: string;
  score: number;
  engagementPrediction: number;
  suggestions: string[];
  estimatedViewRetention: number;
}

// ============================================
// Publishing Types
// ============================================

export interface PublishedVideo {
  id: string;
  projectId: string;
  projectTitle?: string;
  platform: VideoPlatform;
  platformVideoId?: string;
  platformUrl?: string;
  title: string;
  description?: string;
  tags?: string[];
  thumbnailUrl?: string;
  seoTitle?: string;
  seoDescription?: string;
  category?: string;
  playlistId?: string;
  visibility: string;
  scheduledAt?: string;
  status: PublishStatus;
  uploadProgress: number;
  publishedAt?: string;
  errorMessage?: string;
  // Analytics
  viewCount: number;
  likeCount: number;
  dislikeCount: number;
  commentCount: number;
  shareCount: number;
  watchTimeSeconds: number;
  watchTimeHours?: number;
  avgViewDurationSeconds?: number;
  avgViewPercentage?: number;
  clickThroughRate?: number;
  impressions: number;
  subscribersGained: number;
  subscribersLost: number;
  netSubscribers?: number;
  engagementRate?: number;
  lastSyncedAt?: string;
  createdAt: string;
}

export type VideoPlatform =
  | 'YOUTUBE'
  | 'YOUTUBE_SHORTS'
  | 'TIKTOK'
  | 'INSTAGRAM_REELS'
  | 'FACEBOOK'
  | 'LINKEDIN'
  | 'TWITTER';

export type PublishStatus =
  | 'PENDING'
  | 'UPLOADING'
  | 'PROCESSING'
  | 'SCHEDULED'
  | 'PUBLISHED'
  | 'FAILED'
  | 'REMOVED';

export interface PlatformConnection {
  id: string;
  platform: VideoPlatform;
  platformDisplayName?: string;
  channelId?: string;
  channelName?: string;
  channelUrl?: string;
  profileImageUrl?: string;
  subscriberCount?: number;
  videoCount?: number;
  isConnected: boolean;
  needsReconnect?: boolean;
  connectedAt?: string;
  tokenExpiresAt?: string;
  lastSyncedAt?: string;
}

// ============================================
// Analytics Types
// ============================================

export interface VideoAnalytics {
  overview: AnalyticsOverview;
  byPlatform: PlatformMetrics[];
  timeline: DailyMetrics[];
  topPerformers: TopVideo[];
  // Convenience fields for frontend
  totalViews?: number;
  totalWatchTimeHours?: number;
  totalEngagement?: number;
  totalLikes?: number;
  totalComments?: number;
  totalShares?: number;
  subscribersGained?: number;
  avgWatchTime?: number;
  avgEngagementRate?: number;
  totalVideos?: number;
  videosPublished?: number;
  viewsChange?: number;
  watchTimeChange?: number;
  engagementChange?: number;
  platformBreakdown?: PlatformMetrics[];
  topVideos?: TopVideo[];
}

export interface AnalyticsOverview {
  totalViews: number;
  totalWatchTimeSeconds: number;
  totalWatchTimeHours: number;
  totalLikes: number;
  totalComments: number;
  totalShares: number;
  totalSubscribersGained?: number;
  totalImpressions?: number;
  avgEngagementRate: number;
  totalVideos: number;
  viewsChange?: number;
  watchTimeChange?: number;
  engagementChange?: number;
}

export interface PlatformMetrics {
  platform: string;
  views: number;
  likes: number;
  comments?: number;
  shares?: number;
  watchTimeSeconds?: number;
  watchTimeHours?: number;
  videoCount: number;
  percentage: number;
}

export interface DailyMetrics {
  date: string;
  views: number;
  watchTimeSeconds: number;
  likes?: number;
  comments?: number;
}

export interface TopVideo {
  id: string;
  title: string;
  thumbnailUrl?: string;
  platform: string;
  platformUrl?: string;
  viewCount: number;
  watchTimeHours: number;
  engagementCount: number;
  avgViewPercentage?: number;
  // Convenience fields for frontend
  views?: number;
  likes?: number;
}

export interface PerformanceInsights {
  insights: string[];
  recommendations: string[];
  analyzedVideos: number;
  generatedAt: string;
}

// ============================================
// AI Provider Types
// ============================================

export interface AiProvider {
  id: string;
  name: string;
  providerType: ProviderType;
  providerCode: string;
  tier: ProviderTier;
  apiEndpoint?: string;
  webhookUrl?: string;
  isSelfHosted: boolean;
  selfHostedEndpoint?: string;
  dockerImage?: string;
  maxVideoLengthSeconds?: number;
  supportedLanguages?: string[];
  supports4k: boolean;
  supportsGestures: boolean;
  supportsEmotions: boolean;
  supportsInstantPhoto: boolean;
  supportsVoiceCloning: boolean;
  supportsStreaming: boolean;
  avgGenerationTimeSeconds?: number;
  costPerMinute?: number;
  freeCreditsMonthly?: number;
  qualityScore: number;
  isEnabled: boolean;
  isFallback: boolean;
  priority: number;
  healthStatus?: string;
  latencyMs?: number;
  lastHealthCheckAt?: string;
  totalRequests?: number;
  errorCount?: number;
  totalVideosGenerated?: number;
  totalCostUsd?: number;
  // Convenience fields for frontend
  status?: 'ACTIVE' | 'INACTIVE' | 'ERROR';
  isDefault?: boolean;
  description?: string;
  capabilities?: string[];
  latency?: string;
  rateLimitInfo?: string;
}

export type ProviderType =
  | 'AVATAR'
  | 'TTS'
  | 'STT'
  | 'LLM'
  | 'LIPSYNC'
  | 'MUSIC'
  | 'IMAGE';

export type ProviderTier =
  | 'LOCAL_DEV'
  | 'FREE_CLOUD'
  | 'PAY_PER_USE'
  | 'SELF_HOSTED';

export interface ProviderUsage {
  period: string;
  totalVideosGenerated: number;
  totalMinutesGenerated: number;
  totalCost: number;
  byProvider: Array<{
    providerCode: string;
    providerName: string;
    videos: number;
    minutes: number;
    cost?: number;
    avgQualityScore?: number;
    failureRate?: number;
  }>;
  recommendations: string[];
}

// ============================================
// Lip-Sync Types
// ============================================

export interface LipSyncJob {
  jobId: string;
  status: 'PENDING' | 'PROCESSING' | 'COMPLETED' | 'FAILED' | 'CANCELLED';
  progress: number;
  outputUrl?: string;
  thumbnailUrl?: string;
  errorMessage?: string;
  estimatedTimeSeconds?: number;
  provider?: string;
  startedAt?: string;
  completedAt?: string;
}

export interface PhotoAnalysis {
  suitable: boolean;
  faceDetected: boolean;
  faceCount: number;
  issues: string[];
  qualityScore: number;
  requirements?: PhotoRequirements;
  recommendations: string[];
}

export interface PhotoRequirements {
  minWidth: number;
  minHeight: number;
  maxFileSize: string;
  supportedFormats: string[];
  requirements: string[];
}

// ============================================
// Generation Status Types
// ============================================

export interface VideoGenerationStatus {
  projectId: string;
  status: string;
  progress: number;
  currentStep?: string;
  message?: string;
  videoUrl?: string;
  thumbnailUrl?: string;
  startedAt?: string;
  estimatedCompletionAt?: string;
}

// ============================================
// Stats Types
// ============================================

export interface VideoStats {
  totalProjects: number;
  draftProjects: number;
  generatingProjects: number;
  readyProjects: number;
  publishedProjects: number;
  failedProjects: number;
  totalMinutesGenerated?: number;
  totalCost?: number;
  averageGenerationTime?: number;
}

// ============================================
// Analytics Dashboard Types (Extended)
// ============================================

export interface VideoAnalyticsDashboard {
  totalViews: number;
  totalEngagement: number;
  totalLikes: number;
  totalComments: number;
  totalShares: number;
  avgWatchTime: number;
  videosPublished: number;
  viewsChange: number;
  engagementChange: number;
  watchTimeChange: number;
  subscribersGained: number;
  platformBreakdown: PlatformBreakdownItem[];
  topVideos: TopVideoItem[];
}

export interface PlatformBreakdownItem {
  platform: string;
  videoCount: number;
  views: number;
  likes: number;
  comments: number;
  shares: number;
  watchTimeSeconds: number;
}

export interface TopVideoItem {
  id: string;
  title: string;
  thumbnailUrl?: string;
  platform: string;
  platformUrl?: string;
  views: number;
  likes: number;
  comments: number;
  shares: number;
  publishedAt: string;
}

export interface VideoInsight {
  type: 'success' | 'warning' | 'info' | 'error';
  title: string;
  description: string;
  action?: string;
}
