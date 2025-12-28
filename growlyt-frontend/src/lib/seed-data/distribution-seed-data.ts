/**
 * Distribution Module Seed Data - MOD-10
 *
 * SAMPLE DATA FOR VISUALIZATION PURPOSES
 * This data is for UI testing and demonstration only.
 * Will be removed once backend integration is complete.
 *
 * All data marked with [SAMPLE] indicator in UI
 */

import type {
  SocialAccount,
  SocialAccountsSummary,
  AccountHealth,
  SocialPost,
  SocialPostStatus,
  SocialPlatform,
  PostCalendarResponse,
  PostCalendarDay,
  OptimalTimeSuggestion,
  RepurposedContent,
  RepurposedContentStatus,
  ContentTypeForRepurpose,
  SuggestionsSummary,
  OverviewMetrics,
  PlatformMetrics,
  TimelineDataPoint,
  TopPost,
  HeatmapResponse,
  HeatmapCell,
  PostingInsights,
  SocialAnalyticsDashboard,
  EmailIntegration,
  EmailPlatform,
  MailingList,
  IntegrationSummary,
  Newsletter,
  NewsletterStatus,
  NewsletterBlock,
  NewsletterAnalytics,
  SyndicationChannel,
  SyndicationChannelType,
  SyndicationSubmission,
  SyndicationSubmissionStatus,
  SyndicationSummary,
  DistributionDashboard,
} from '@/types/distribution';

// ============================================
// Helper to generate dates
// ============================================

const now = new Date();
const daysAgo = (days: number) => new Date(now.getTime() - days * 24 * 60 * 60 * 1000).toISOString();
const hoursAgo = (hours: number) => new Date(now.getTime() - hours * 60 * 60 * 1000).toISOString();
const daysFromNow = (days: number) => new Date(now.getTime() + days * 24 * 60 * 60 * 1000).toISOString();
const hoursFromNow = (hours: number) => new Date(now.getTime() + hours * 60 * 60 * 1000).toISOString();

// ============================================
// Social Accounts Seed Data
// ============================================

const socialAccountData = [
  { platform: 'linkedin' as SocialPlatform, name: 'Acme Digital Marketing', handle: '@acmedigital', followers: 12500 },
  { platform: 'twitter' as SocialPlatform, name: 'Acme Digital', handle: '@acmedigital', followers: 8200 },
  { platform: 'facebook' as SocialPlatform, name: 'Acme Digital Marketing', handle: 'acmedigitalmarketing', followers: 5800 },
  { platform: 'instagram' as SocialPlatform, name: 'Acme Digital', handle: '@acme_digital', followers: 3400 },
];

export function createSeedSocialAccount(index: number): SocialAccount {
  const data = socialAccountData[index % socialAccountData.length];

  return {
    id: `account-${index + 1}`,
    organizationId: 'org-1',
    platform: data.platform,
    platformAccountId: `platform-${data.platform}-${index}`,
    accountName: data.name,
    accountHandle: data.handle,
    profileImageUrl: `https://example.com/avatars/${data.platform}.jpg`,
    isActive: true,
    status: 'active',
    tokenExpiresAt: daysFromNow(30 + index * 10),
    lastSyncAt: hoursAgo(2),
    followerCount: data.followers,
    postCount: Math.floor(Math.random() * 200) + 50,
    avgEngagementRate: 2.5 + Math.random() * 3,
    connectedBy: 'user-1',
    createdAt: daysAgo(180),
    updatedAt: hoursAgo(2),
  };
}

export function createSeedSocialAccounts(count: number = 4): SocialAccount[] {
  return Array.from({ length: Math.min(count, socialAccountData.length) }, (_, i) =>
    createSeedSocialAccount(i)
  );
}

export function createSeedSocialAccountsSummary(): SocialAccountsSummary {
  return {
    totalAccounts: 4,
    activeAccounts: 4,
    expiringAccounts: 0,
    totalFollowers: 29900,
    byPlatform: [
      { platform: 'linkedin', count: 1, followers: 12500, isConnected: true },
      { platform: 'twitter', count: 1, followers: 8200, isConnected: true },
      { platform: 'facebook', count: 1, followers: 5800, isConnected: true },
      { platform: 'instagram', count: 1, followers: 3400, isConnected: true },
    ],
    availablePlatforms: [
      { platform: 'linkedin', label: 'LinkedIn', icon: '/icons/linkedin.svg', isConnected: true },
      { platform: 'twitter', label: 'Twitter/X', icon: '/icons/twitter.svg', isConnected: true },
      { platform: 'facebook', label: 'Facebook', icon: '/icons/facebook.svg', isConnected: true },
      { platform: 'instagram', label: 'Instagram', icon: '/icons/instagram.svg', isConnected: true },
    ],
  };
}

export function createSeedAccountHealth(accountId: string): AccountHealth {
  return {
    accountId,
    isHealthy: true,
    tokenValid: true,
    tokenExpiresAt: daysFromNow(45),
    tokenExpiresInDays: 45,
    lastSuccessfulPost: daysAgo(1),
    failedPostsCount: 0,
    issues: [],
    recommendations: ['Consider posting more frequently for better engagement'],
  };
}

// ============================================
// Social Posts Seed Data
// ============================================

const postContentTemplates = [
  'Excited to share our latest blog post on SEO strategies for 2025! Check it out and let us know what you think.',
  'New case study: How we helped a client increase organic traffic by 150% in 6 months. #SEO #DigitalMarketing',
  'The future of content marketing is here. Here are 5 trends you need to know about.',
  'Thank you to all our amazing clients! Your success is our success.',
  'Join our free webinar next week on mastering Google Analytics 4. Register now!',
  'Content tip: Focus on quality over quantity. One great piece beats ten mediocre ones.',
];

export function createSeedSocialPost(index: number): SocialPost {
  const statuses: SocialPostStatus[] = ['published', 'scheduled', 'draft', 'published', 'published', 'scheduled'];
  const platforms: SocialPlatform[] = ['linkedin', 'twitter', 'facebook', 'instagram'];
  const status = statuses[index % statuses.length];
  const platform = platforms[index % platforms.length];

  const impressions = status === 'published' ? Math.floor(Math.random() * 5000) + 500 : 0;
  const engagements = Math.floor(impressions * (0.02 + Math.random() * 0.05));

  return {
    id: `post-${index + 1}`,
    organizationId: 'org-1',
    accountId: `account-${(index % 4) + 1}`,
    account: {
      id: `account-${(index % 4) + 1}`,
      platform,
      accountName: socialAccountData[(index % 4)].name,
      accountHandle: socialAccountData[(index % 4)].handle,
    },
    platform,
    content: postContentTemplates[index % postContentTemplates.length],
    mediaUrls: index % 3 === 0 ? ['https://example.com/images/post-image.jpg'] : [],
    mediaType: index % 3 === 0 ? 'image' : undefined,
    linkUrl: index % 2 === 0 ? 'https://acmedigital.com/blog/seo-strategies' : undefined,
    hashtags: ['#SEO', '#DigitalMarketing', '#ContentMarketing'],
    mentions: [],
    firstComment: undefined,
    status,
    scheduledAt: status === 'scheduled' ? hoursFromNow(24 + index * 12) : undefined,
    publishedAt: status === 'published' ? daysAgo(index) : undefined,
    platformPostId: status === 'published' ? `platform-post-${index}` : undefined,
    platformPostUrl: status === 'published' ? `https://${platform}.com/post/${index}` : undefined,
    impressions,
    engagements,
    clicks: Math.floor(engagements * 0.3),
    shares: Math.floor(engagements * 0.1),
    comments: Math.floor(engagements * 0.15),
    likes: Math.floor(engagements * 0.45),
    engagementRate: impressions > 0 ? (engagements / impressions) * 100 : 0,
    retryCount: 0,
    lastError: undefined,
    sourcePageId: undefined,
    sourceArticleId: undefined,
    repurposedContentId: undefined,
    createdBy: 'user-1',
    createdAt: daysAgo(index + 1),
    updatedAt: daysAgo(index),
  };
}

export function createSeedSocialPosts(count: number = 10): SocialPost[] {
  return Array.from({ length: count }, (_, i) => createSeedSocialPost(i));
}

export function createSeedPostCalendar(startDate: string, endDate: string): PostCalendarResponse {
  const days: PostCalendarDay[] = [];
  const start = new Date(startDate);
  const end = new Date(endDate);
  const posts = createSeedSocialPosts(20);

  for (let d = new Date(start); d <= end; d.setDate(d.getDate() + 1)) {
    const dateStr = d.toISOString().split('T')[0];
    const dayPosts = posts.filter((p) => {
      const postDate = (p.publishedAt || p.scheduledAt || '').split('T')[0];
      return postDate === dateStr;
    });

    days.push({
      date: dateStr,
      posts: dayPosts,
      count: dayPosts.length,
      hasScheduled: dayPosts.some((p) => p.status === 'scheduled'),
      hasPublished: dayPosts.some((p) => p.status === 'published'),
      hasFailed: dayPosts.some((p) => p.status === 'failed'),
    });
  }

  return {
    startDate,
    endDate,
    days,
    totalScheduled: posts.filter((p) => p.status === 'scheduled').length,
    totalPublished: posts.filter((p) => p.status === 'published').length,
    totalFailed: 0,
    byPlatform: [
      { platform: 'linkedin', scheduled: 3, published: 5 },
      { platform: 'twitter', scheduled: 2, published: 4 },
      { platform: 'facebook', scheduled: 2, published: 3 },
      { platform: 'instagram', scheduled: 1, published: 2 },
    ],
  };
}

// ============================================
// Optimal Times & Insights Seed Data
// ============================================

export function createSeedOptimalTimeSuggestions(): OptimalTimeSuggestion[] {
  return [
    { platform: 'linkedin', dayOfWeek: 'Tuesday', hour: 10, minute: 0, timezone: 'America/Los_Angeles', suggestedTime: '10:00 AM', engagementScore: 92, reason: 'Highest engagement for professional content' },
    { platform: 'linkedin', dayOfWeek: 'Wednesday', hour: 14, minute: 0, timezone: 'America/Los_Angeles', suggestedTime: '2:00 PM', engagementScore: 88, reason: 'Good afternoon engagement' },
    { platform: 'twitter', dayOfWeek: 'Tuesday', hour: 9, minute: 0, timezone: 'America/Los_Angeles', suggestedTime: '9:00 AM', engagementScore: 85, reason: 'Morning news cycle' },
    { platform: 'twitter', dayOfWeek: 'Thursday', hour: 12, minute: 0, timezone: 'America/Los_Angeles', suggestedTime: '12:00 PM', engagementScore: 82, reason: 'Lunch break browsing' },
    { platform: 'facebook', dayOfWeek: 'Wednesday', hour: 13, minute: 0, timezone: 'America/Los_Angeles', suggestedTime: '1:00 PM', engagementScore: 78, reason: 'Mid-day peak' },
    { platform: 'instagram', dayOfWeek: 'Monday', hour: 11, minute: 0, timezone: 'America/Los_Angeles', suggestedTime: '11:00 AM', engagementScore: 80, reason: 'Best visual content time' },
  ];
}

export function createSeedPostingInsights(): PostingInsights {
  return {
    optimalTimes: createSeedOptimalTimeSuggestions(),
    frequencyRecommendation: [
      { platform: 'linkedin', currentFrequency: 3, recommendedFrequency: 5, message: 'Consider posting 2 more times per week' },
      { platform: 'twitter', currentFrequency: 5, recommendedFrequency: 7, message: 'Good frequency, could increase slightly' },
      { platform: 'facebook', currentFrequency: 2, recommendedFrequency: 3, message: 'Try posting once more per week' },
      { platform: 'instagram', currentFrequency: 2, recommendedFrequency: 4, message: 'Double your posting frequency' },
    ],
    contentTypePerformance: [
      { type: 'image', avgEngagement: 4.5, count: 25 },
      { type: 'video', avgEngagement: 6.2, count: 8 },
      { type: 'text', avgEngagement: 2.8, count: 42 },
      { type: 'link', avgEngagement: 3.1, count: 35 },
    ],
    hashtagPerformance: [
      { hashtag: '#SEO', avgEngagement: 4.2, usageCount: 45 },
      { hashtag: '#DigitalMarketing', avgEngagement: 3.8, usageCount: 38 },
      { hashtag: '#ContentMarketing', avgEngagement: 3.5, usageCount: 32 },
      { hashtag: '#MarketingTips', avgEngagement: 3.2, usageCount: 28 },
    ],
  };
}

// ============================================
// Content Repurposing Seed Data
// ============================================

const repurposeTemplates = [
  { type: 'twitter_thread' as ContentTypeForRepurpose, platform: 'twitter' as SocialPlatform, title: 'SEO Guide 2025' },
  { type: 'linkedin_post' as ContentTypeForRepurpose, platform: 'linkedin' as SocialPlatform, title: 'Content Strategy Tips' },
  { type: 'instagram_carousel' as ContentTypeForRepurpose, platform: 'instagram' as SocialPlatform, title: '5 Marketing Hacks' },
  { type: 'facebook_post' as ContentTypeForRepurpose, platform: 'facebook' as SocialPlatform, title: 'Case Study Highlights' },
];

export function createSeedRepurposedContent(index: number): RepurposedContent {
  const template = repurposeTemplates[index % repurposeTemplates.length];
  const statuses: RepurposedContentStatus[] = ['suggested', 'approved', 'published', 'rejected', 'scheduled'];
  const status = statuses[index % statuses.length];

  return {
    id: `repurpose-${index + 1}`,
    organizationId: 'org-1',
    sourceType: 'page',
    sourceId: `page-${index + 1}`,
    sourceTitle: template.title,
    sourceUrl: `https://acmedigital.com/blog/${template.title.toLowerCase().replace(/\s+/g, '-')}`,
    targetContentType: template.type,
    targetPlatform: template.platform,
    generatedContent: `Great insights from our latest article on ${template.title}. Key takeaways:\n\n1. Focus on quality content\n2. Optimize for search intent\n3. Build topical authority\n\nRead the full article for more tips!`,
    threadParts: template.type === 'twitter_thread' ? [
      'Thread: Key insights from our latest article',
      '1/ Focus on quality content that provides real value',
      '2/ Optimize for search intent, not just keywords',
      '3/ Build topical authority in your niche',
      'Read more: [link]',
    ] : undefined,
    carouselSlides: template.type === 'instagram_carousel' ? [
      { text: 'Slide 1: Introduction', imagePrompt: 'Marketing strategy infographic' },
      { text: 'Slide 2: Key Tip 1', imagePrompt: 'Content creation visual' },
      { text: 'Slide 3: Key Tip 2', imagePrompt: 'SEO checklist' },
    ] : undefined,
    suggestedHashtags: ['#Marketing', '#ContentStrategy', '#SEO'],
    suggestedMediaPrompt: 'Professional marketing infographic with brand colors',
    status,
    approvedBy: status === 'approved' || status === 'published' ? 'user-1' : undefined,
    approvedAt: status === 'approved' || status === 'published' ? daysAgo(2) : undefined,
    rejectedReason: status === 'rejected' ? 'Content needs more editing' : undefined,
    scheduledPostId: status === 'scheduled' ? `post-${index + 100}` : undefined,
    publishedAt: status === 'published' ? daysAgo(1) : undefined,
    aiModel: 'gpt-4',
    aiPromptUsed: 'Transform blog content into engaging social media posts',
    createdAt: daysAgo(5),
    updatedAt: daysAgo(1),
  };
}

export function createSeedRepurposedContents(count: number = 8): RepurposedContent[] {
  return Array.from({ length: count }, (_, i) => createSeedRepurposedContent(i));
}

export function createSeedSuggestionsSummary(): SuggestionsSummary {
  return {
    pendingSuggestions: 5,
    approvedThisWeek: 3,
    publishedThisWeek: 2,
    rejectedThisWeek: 1,
    byContentType: {
      twitter_thread: 3,
      linkedin_post: 4,
      instagram_carousel: 2,
      facebook_post: 2,
      newsletter_section: 1,
      email_snippet: 0,
    },
    byPlatform: {
      twitter: 3,
      linkedin: 4,
      instagram: 2,
      facebook: 2,
      newsletter: 1,
    },
  };
}

// ============================================
// Social Analytics Seed Data
// ============================================

export function createSeedOverviewMetrics(): OverviewMetrics {
  return {
    totalPosts: 87,
    totalImpressions: 125000,
    totalEngagements: 4800,
    totalClicks: 1250,
    avgEngagementRate: 3.84,
    impressionsChange: 15.2,
    engagementsChange: 8.5,
    clicksChange: 12.3,
  };
}

export function createSeedPlatformMetrics(): PlatformMetrics[] {
  return [
    { platform: 'linkedin', posts: 28, impressions: 52000, engagements: 2100, clicks: 580, shares: 120, comments: 280, likes: 1700, avgEngagementRate: 4.04, followerGrowth: 350 },
    { platform: 'twitter', posts: 35, impressions: 38000, engagements: 1500, clicks: 420, shares: 180, comments: 95, likes: 1225, avgEngagementRate: 3.95, followerGrowth: 280 },
    { platform: 'facebook', posts: 15, impressions: 22000, engagements: 850, clicks: 180, shares: 45, comments: 120, likes: 685, avgEngagementRate: 3.86, followerGrowth: 120 },
    { platform: 'instagram', posts: 9, impressions: 13000, engagements: 350, clicks: 70, shares: 15, comments: 45, likes: 290, avgEngagementRate: 2.69, followerGrowth: 95 },
  ];
}

export function createSeedTimelineData(): TimelineDataPoint[] {
  return Array.from({ length: 30 }, (_, i) => ({
    date: daysAgo(29 - i).split('T')[0],
    impressions: Math.floor(3000 + Math.random() * 2000),
    engagements: Math.floor(100 + Math.random() * 100),
    clicks: Math.floor(30 + Math.random() * 30),
    posts: Math.floor(Math.random() * 4) + 1,
  }));
}

export function createSeedTopPosts(): TopPost[] {
  return [
    { id: 'post-1', platform: 'linkedin', content: 'Excited to share our latest SEO case study...', publishedAt: daysAgo(3), impressions: 8500, engagements: 420, engagementRate: 4.94, platformPostUrl: 'https://linkedin.com/post/1' },
    { id: 'post-2', platform: 'twitter', content: 'New blog post: 10 SEO trends for 2025...', publishedAt: daysAgo(5), impressions: 6200, engagements: 310, engagementRate: 5.0, platformPostUrl: 'https://twitter.com/post/2' },
    { id: 'post-3', platform: 'linkedin', content: 'Thank you to our 10,000 followers!', publishedAt: daysAgo(7), impressions: 5800, engagements: 285, engagementRate: 4.91, platformPostUrl: 'https://linkedin.com/post/3' },
    { id: 'post-4', platform: 'facebook', content: 'Join our free marketing webinar...', publishedAt: daysAgo(10), impressions: 4500, engagements: 220, engagementRate: 4.89, platformPostUrl: 'https://facebook.com/post/4' },
    { id: 'post-5', platform: 'instagram', content: '5 quick marketing tips for small businesses', publishedAt: daysAgo(12), impressions: 3200, engagements: 180, engagementRate: 5.63, platformPostUrl: 'https://instagram.com/post/5' },
  ];
}

export function createSeedHeatmapData(): HeatmapResponse {
  const cells: HeatmapCell[] = [];
  for (let day = 0; day < 7; day++) {
    for (let hour = 0; hour < 24; hour++) {
      const isPeak = (hour >= 9 && hour <= 12) || (hour >= 14 && hour <= 17);
      cells.push({
        dayOfWeek: day,
        hour,
        engagements: isPeak ? Math.floor(50 + Math.random() * 100) : Math.floor(10 + Math.random() * 30),
        posts: Math.floor(Math.random() * 3),
        avgEngagementRate: isPeak ? 3 + Math.random() * 2 : 1 + Math.random() * 1.5,
      });
    }
  }

  return {
    cells,
    bestTimes: [
      { dayOfWeek: 2, hour: 10, score: 95 },
      { dayOfWeek: 3, hour: 14, score: 92 },
      { dayOfWeek: 1, hour: 9, score: 88 },
    ],
  };
}

export function createSeedSocialAnalyticsDashboard(): SocialAnalyticsDashboard {
  return {
    overview: createSeedOverviewMetrics(),
    byPlatform: createSeedPlatformMetrics(),
    timeline: createSeedTimelineData(),
    topPosts: createSeedTopPosts(),
  };
}

// ============================================
// Email Integration Seed Data
// ============================================

export function createSeedEmailIntegration(index: number): EmailIntegration {
  const platforms: EmailPlatform[] = ['mailchimp', 'convertkit', 'activecampaign', 'klaviyo'];
  const platform = platforms[index % platforms.length];

  return {
    id: `email-int-${index + 1}`,
    organizationId: 'org-1',
    platform,
    platformLabel: platform.charAt(0).toUpperCase() + platform.slice(1),
    platformIcon: `/icons/${platform}.svg`,
    accountId: `${platform}-account-1`,
    accountName: `Acme Marketing (${platform})`,
    isActive: index === 0,
    syncStatus: 'synced',
    syncError: undefined,
    lastSyncAt: hoursAgo(1),
    lists: [
      { id: 'list-1', name: 'Newsletter Subscribers', memberCount: 12500, isDefault: true },
      { id: 'list-2', name: 'Product Updates', memberCount: 8200, isDefault: false },
      { id: 'list-3', name: 'Leads', memberCount: 3400, isDefault: false },
    ],
    defaultListId: 'list-1',
    totalSubscribers: 24100,
    createdAt: daysAgo(180),
    updatedAt: hoursAgo(1),
  };
}

export function createSeedEmailIntegrations(count: number = 2): EmailIntegration[] {
  return Array.from({ length: count }, (_, i) => createSeedEmailIntegration(i));
}

export function createSeedIntegrationSummary(): IntegrationSummary {
  const integrations = createSeedEmailIntegrations(2);
  return {
    connectedPlatforms: integrations.length,
    totalLists: 6,
    totalSubscribers: 24100,
    integrations,
    availablePlatforms: [
      { platform: 'mailchimp', label: 'Mailchimp', description: 'Email marketing platform', logoUrl: '/icons/mailchimp.svg', features: ['Automation', 'A/B Testing', 'Analytics'], requiresApiSecret: false, requiresServerPrefix: true },
      { platform: 'convertkit', label: 'ConvertKit', description: 'Creator email platform', logoUrl: '/icons/convertkit.svg', features: ['Sequences', 'Forms', 'Tags'], requiresApiSecret: true, requiresServerPrefix: false },
      { platform: 'activecampaign', label: 'ActiveCampaign', description: 'Marketing automation', logoUrl: '/icons/activecampaign.svg', features: ['CRM', 'Automation', 'Sales'], requiresApiSecret: false, requiresServerPrefix: true },
      { platform: 'klaviyo', label: 'Klaviyo', description: 'E-commerce email', logoUrl: '/icons/klaviyo.svg', features: ['Segmentation', 'Flows', 'SMS'], requiresApiSecret: true, requiresServerPrefix: false },
    ],
  };
}

// ============================================
// Newsletter Seed Data
// ============================================

export function createSeedNewsletterBlocks(): NewsletterBlock[] {
  return [
    { id: 'block-1', type: 'heading', content: 'Weekly Marketing Digest', settings: { level: 1, alignment: 'center' }, order: 0 },
    { id: 'block-2', type: 'paragraph', content: 'Welcome to this week\'s edition of our marketing newsletter. We have exciting updates to share!', settings: { alignment: 'left' }, order: 1 },
    { id: 'block-3', type: 'image', content: '', settings: { imageUrl: 'https://example.com/newsletter-header.jpg', imageAlt: 'Marketing tips header' }, order: 2 },
    { id: 'block-4', type: 'heading', content: 'Top SEO Tips This Week', settings: { level: 2, alignment: 'left' }, order: 3 },
    { id: 'block-5', type: 'list', content: '', settings: { listStyle: 'bullet', items: ['Optimize for Core Web Vitals', 'Focus on E-E-A-T', 'Create helpful content'] }, order: 4 },
    { id: 'block-6', type: 'button', content: 'Read Full Article', settings: { buttonUrl: 'https://acmedigital.com/blog', buttonStyle: 'primary', alignment: 'center' }, order: 5 },
    { id: 'block-7', type: 'divider', content: '', order: 6 },
    { id: 'block-8', type: 'paragraph', content: 'Thanks for reading! See you next week.', settings: { alignment: 'center' }, order: 7 },
  ];
}

export function createSeedNewsletter(index: number): Newsletter {
  const statuses: NewsletterStatus[] = ['sent', 'scheduled', 'draft', 'sent', 'draft'];
  const status = statuses[index % statuses.length];

  return {
    id: `newsletter-${index + 1}`,
    organizationId: 'org-1',
    integrationId: 'email-int-1',
    integration: {
      id: 'email-int-1',
      platform: 'mailchimp',
      accountName: 'Acme Marketing',
    },
    title: `Weekly Marketing Digest #${index + 1}`,
    subject: `Your Weekly Marketing Update - ${new Date().toLocaleDateString()}`,
    preheader: 'SEO tips, content strategies, and more...',
    fromName: 'Acme Digital Marketing',
    fromEmail: 'newsletter@acmedigital.com',
    replyTo: 'hello@acmedigital.com',
    content: createSeedNewsletterBlocks(),
    contentHtml: '<html>...</html>',
    templateId: 'template-1',
    listIds: ['list-1'],
    segmentIds: [],
    status,
    scheduledAt: status === 'scheduled' ? daysFromNow(2) : undefined,
    sentAt: status === 'sent' ? daysAgo(7 * index) : undefined,
    totalRecipients: status === 'sent' ? 12500 : 0,
    delivered: status === 'sent' ? 12200 : 0,
    opened: status === 'sent' ? 3800 : 0,
    clicked: status === 'sent' ? 920 : 0,
    unsubscribed: status === 'sent' ? 15 : 0,
    bounced: status === 'sent' ? 45 : 0,
    openRate: status === 'sent' ? 31.1 : undefined,
    clickRate: status === 'sent' ? 7.5 : undefined,
    sourcePageId: undefined,
    sourceArticleId: undefined,
    createdBy: 'user-1',
    createdAt: daysAgo(14 + index * 7),
    updatedAt: daysAgo(index),
  };
}

export function createSeedNewsletters(count: number = 5): Newsletter[] {
  return Array.from({ length: count }, (_, i) => createSeedNewsletter(i));
}

export function createSeedNewsletterAnalytics(newsletterId: string): NewsletterAnalytics {
  return {
    newsletterId,
    totalRecipients: 12500,
    delivered: 12200,
    deliveryRate: 97.6,
    opened: 3800,
    uniqueOpens: 3500,
    openRate: 31.1,
    clicked: 920,
    uniqueClicks: 750,
    clickRate: 7.5,
    unsubscribed: 15,
    unsubscribeRate: 0.12,
    bounced: 45,
    bounceRate: 0.36,
    topLinks: [
      { url: 'https://acmedigital.com/blog/seo-tips', clicks: 380 },
      { url: 'https://acmedigital.com/services', clicks: 210 },
      { url: 'https://acmedigital.com/contact', clicks: 150 },
    ],
    opensByHour: Array.from({ length: 24 }, (_, i) => ({
      hour: i,
      opens: i >= 8 && i <= 18 ? Math.floor(100 + Math.random() * 200) : Math.floor(Math.random() * 50),
    })),
    deviceBreakdown: [
      { device: 'Desktop', count: 2100 },
      { device: 'Mobile', count: 1200 },
      { device: 'Tablet', count: 200 },
    ],
  };
}

// ============================================
// Syndication Seed Data
// ============================================

const syndicationChannelData = [
  { name: 'Medium', type: 'medium' as SyndicationChannelType, da: 95 },
  { name: 'LinkedIn Articles', type: 'linkedin_article' as SyndicationChannelType, da: 98 },
  { name: 'Dev.to', type: 'dev_to' as SyndicationChannelType, da: 72 },
  { name: 'Hashnode', type: 'hashnode' as SyndicationChannelType, da: 68 },
  { name: 'HARO', type: 'haro' as SyndicationChannelType, da: 92 },
];

export function createSeedSyndicationChannel(index: number): SyndicationChannel {
  const data = syndicationChannelData[index % syndicationChannelData.length];

  return {
    id: `channel-${index + 1}`,
    organizationId: index < 3 ? undefined : 'org-1',
    name: data.name,
    channelType: data.type,
    description: `Syndicate content to ${data.name}`,
    websiteUrl: `https://${data.name.toLowerCase().replace(/\s+/g, '')}.com`,
    logoUrl: `/icons/${data.type}.svg`,
    isGlobal: index < 3,
    isActive: true,
    requiresAuth: index < 4,
    authConfigured: index < 2,
    submissionMethod: index < 2 ? 'api' : 'manual',
    estimatedReach: Math.floor(Math.random() * 100000) + 10000,
    domainAuthority: data.da,
    createdAt: daysAgo(90),
    updatedAt: daysAgo(5),
  };
}

export function createSeedSyndicationChannels(count: number = 5): SyndicationChannel[] {
  return Array.from({ length: Math.min(count, syndicationChannelData.length) }, (_, i) =>
    createSeedSyndicationChannel(i)
  );
}

export function createSeedSyndicationSubmission(index: number): SyndicationSubmission {
  const statuses: SyndicationSubmissionStatus[] = ['published', 'pending', 'submitted', 'rejected', 'published'];
  const status = statuses[index % statuses.length];
  const channels = createSeedSyndicationChannels();
  const channel = channels[index % channels.length];

  return {
    id: `submission-${index + 1}`,
    organizationId: 'org-1',
    channelId: channel.id,
    channel: {
      id: channel.id,
      name: channel.name,
      channelType: channel.channelType,
      logoUrl: channel.logoUrl,
    },
    sourceType: 'page',
    sourceId: `page-${index + 1}`,
    sourceTitle: `SEO Guide Part ${index + 1}`,
    sourceUrl: `https://acmedigital.com/blog/seo-guide-${index + 1}`,
    submittedContent: 'Full article content here...',
    customTitle: undefined,
    customExcerpt: undefined,
    tags: ['SEO', 'Marketing', 'Digital'],
    status,
    submittedAt: status !== 'pending' ? daysAgo(5 + index) : undefined,
    publishedAt: status === 'published' ? daysAgo(3 + index) : undefined,
    publishedUrl: status === 'published' ? `https://${channel.name.toLowerCase()}.com/article/${index}` : undefined,
    rejectionReason: status === 'rejected' ? 'Content does not meet guidelines' : undefined,
    trafficGenerated: status === 'published' ? Math.floor(Math.random() * 500) + 100 : 0,
    backlinksGained: status === 'published' ? Math.floor(Math.random() * 3) + 1 : 0,
    submittedBy: 'user-1',
    createdAt: daysAgo(10 + index),
    updatedAt: daysAgo(index),
  };
}

export function createSeedSyndicationSubmissions(count: number = 5): SyndicationSubmission[] {
  return Array.from({ length: count }, (_, i) => createSeedSyndicationSubmission(i));
}

export function createSeedSyndicationSummary(): SyndicationSummary {
  return {
    totalChannels: 5,
    activeChannels: 4,
    pendingSubmissions: 2,
    publishedSubmissions: 8,
    rejectedSubmissions: 1,
    totalTrafficGenerated: 2450,
    totalBacklinksGained: 12,
    recentSubmissions: createSeedSyndicationSubmissions(3),
  };
}

// ============================================
// Distribution Dashboard Seed Data
// ============================================

export function createSeedDistributionDashboard(): DistributionDashboard {
  return {
    social: {
      connectedAccounts: 4,
      totalFollowers: 29900,
      scheduledPosts: 8,
      publishedThisMonth: 32,
      totalImpressions: 125000,
      totalEngagements: 4800,
      avgEngagementRate: 3.84,
      postsByPlatform: { linkedin: 12, twitter: 10, facebook: 6, instagram: 4 },
      engagementsByPlatform: { linkedin: 2100, twitter: 1500, facebook: 850, instagram: 350 },
    },
    email: {
      connectedPlatforms: 1,
      totalSubscribers: 24100,
      newslettersSentThisMonth: 4,
      scheduledNewsletters: 1,
      avgOpenRate: 31.1,
      avgClickRate: 7.5,
      totalOpens: 15200,
      totalClicks: 3680,
    },
    syndication: {
      availableChannels: 5,
      pendingSubmissions: 2,
      publishedSubmissions: 8,
      totalTraffic: 2450,
      totalBacklinks: 12,
      haroOpportunities: 3,
    },
    repurposing: {
      pendingSuggestions: 5,
      approvedThisWeek: 3,
      publishedThisWeek: 2,
      byContentType: {
        twitter_thread: 3,
        linkedin_post: 4,
        instagram_carousel: 2,
        facebook_post: 2,
        newsletter_section: 1,
        email_snippet: 0,
      },
    },
    connectedAccounts: createSeedSocialAccounts(4),
    upcomingPosts: createSeedSocialPosts(5).filter((p) => p.status === 'scheduled'),
    pendingSuggestions: createSeedRepurposedContents(3).filter((c) => c.status === 'suggested'),
    optimalTimes: createSeedOptimalTimeSuggestions().slice(0, 3),
  };
}

// ============================================
// Export all seed data creators
// ============================================

export const distributionSeedData = {
  createSocialAccount: createSeedSocialAccount,
  createSocialAccounts: createSeedSocialAccounts,
  createSocialAccountsSummary: createSeedSocialAccountsSummary,
  createAccountHealth: createSeedAccountHealth,
  createSocialPost: createSeedSocialPost,
  createSocialPosts: createSeedSocialPosts,
  createPostCalendar: createSeedPostCalendar,
  createOptimalTimeSuggestions: createSeedOptimalTimeSuggestions,
  createPostingInsights: createSeedPostingInsights,
  createRepurposedContent: createSeedRepurposedContent,
  createRepurposedContents: createSeedRepurposedContents,
  createSuggestionsSummary: createSeedSuggestionsSummary,
  createOverviewMetrics: createSeedOverviewMetrics,
  createPlatformMetrics: createSeedPlatformMetrics,
  createTimelineData: createSeedTimelineData,
  createTopPosts: createSeedTopPosts,
  createHeatmapData: createSeedHeatmapData,
  createSocialAnalyticsDashboard: createSeedSocialAnalyticsDashboard,
  createEmailIntegration: createSeedEmailIntegration,
  createEmailIntegrations: createSeedEmailIntegrations,
  createIntegrationSummary: createSeedIntegrationSummary,
  createNewsletterBlocks: createSeedNewsletterBlocks,
  createNewsletter: createSeedNewsletter,
  createNewsletters: createSeedNewsletters,
  createNewsletterAnalytics: createSeedNewsletterAnalytics,
  createSyndicationChannel: createSeedSyndicationChannel,
  createSyndicationChannels: createSeedSyndicationChannels,
  createSyndicationSubmission: createSeedSyndicationSubmission,
  createSyndicationSubmissions: createSeedSyndicationSubmissions,
  createSyndicationSummary: createSeedSyndicationSummary,
  createDashboard: createSeedDistributionDashboard,
};

export default distributionSeedData;
