'use client';

import * as React from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { formatDistanceToNow, format, startOfWeek, addDays, isSameDay } from 'date-fns';
import {
  Facebook,
  Instagram,
  Linkedin,
  Twitter,
  Youtube,
  Plus,
  Clock,
  Calendar,
  Edit2,
  Trash2,
  MoreHorizontal,
  Eye,
  Image,
  Video,
  FileText,
  Send,
  CheckCircle2,
  AlertCircle,
  RefreshCw,
  TrendingUp,
  Users,
  Heart,
  MessageCircle,
  Share2,
  ArrowRight,
  Sparkles,
  ChevronLeft,
  ChevronRight,
} from 'lucide-react';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import { Avatar, AvatarFallback, AvatarImage } from '@/components/ui/avatar';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from '@/components/ui/dropdown-menu';
import { InlineSiteSelector } from '@/components/sites';
import { useSelectedSite } from '@/lib/hooks/useSelectedSite';
import { cn } from '@/lib/utils';

// Platform configuration
const platformConfig = {
  FACEBOOK: {
    icon: Facebook,
    color: 'text-[#1877F2]',
    bgColor: 'bg-[#1877F2]/10',
    name: 'Facebook',
  },
  INSTAGRAM: {
    icon: Instagram,
    color: 'text-[#E4405F]',
    bgColor: 'bg-[#E4405F]/10',
    name: 'Instagram',
  },
  TWITTER: {
    icon: Twitter,
    color: 'text-[#1DA1F2]',
    bgColor: 'bg-[#1DA1F2]/10',
    name: 'Twitter / X',
  },
  LINKEDIN: {
    icon: Linkedin,
    color: 'text-[#0A66C2]',
    bgColor: 'bg-[#0A66C2]/10',
    name: 'LinkedIn',
  },
  YOUTUBE: {
    icon: Youtube,
    color: 'text-[#FF0000]',
    bgColor: 'bg-[#FF0000]/10',
    name: 'YouTube',
  },
  TIKTOK: {
    icon: Video,
    color: 'text-[#000000] dark:text-white',
    bgColor: 'bg-[#000000]/10 dark:bg-white/10',
    name: 'TikTok',
  },
  PINTEREST: {
    icon: Image,
    color: 'text-[#E60023]',
    bgColor: 'bg-[#E60023]/10',
    name: 'Pinterest',
  },
};

type PlatformType = keyof typeof platformConfig;

interface ConnectedAccount {
  id: string;
  platform: PlatformType;
  accountName: string;
  profileUrl?: string;
  profileImage?: string;
  followers: number;
  isConnected: boolean;
  lastSyncedAt?: string;
}

interface ScheduledPost {
  id: string;
  content: string;
  platforms: PlatformType[];
  scheduledAt: string;
  status: 'DRAFT' | 'SCHEDULED' | 'PUBLISHED' | 'FAILED';
  mediaUrls?: string[];
  sourceArticleId?: string;
  externalSiteId?: string;
  engagement?: {
    likes: number;
    comments: number;
    shares: number;
    reach: number;
  };
}

// Sample data
const sampleAccounts: ConnectedAccount[] = [
  { id: '1', platform: 'FACEBOOK', accountName: 'Business Page', followers: 12500, isConnected: true },
  { id: '2', platform: 'INSTAGRAM', accountName: '@mybusiness', followers: 8900, isConnected: true },
  { id: '3', platform: 'TWITTER', accountName: '@mybusiness', followers: 5600, isConnected: true },
  { id: '4', platform: 'LINKEDIN', accountName: 'Company Page', followers: 3200, isConnected: true },
  { id: '5', platform: 'YOUTUBE', accountName: 'My Channel', followers: 1500, isConnected: false },
  { id: '6', platform: 'TIKTOK', accountName: '@mybusiness', followers: 0, isConnected: false },
];

const samplePosts: ScheduledPost[] = [
  {
    id: '1',
    content: '5 Tips for Better SEO in 2025! Check out our latest blog post...',
    platforms: ['FACEBOOK', 'INSTAGRAM', 'LINKEDIN'],
    scheduledAt: new Date(Date.now() + 2 * 60 * 60 * 1000).toISOString(),
    status: 'SCHEDULED',
    mediaUrls: ['/images/seo-tips.jpg'],
  },
  {
    id: '2',
    content: 'Announcing our new feature launch! Excited to share...',
    platforms: ['TWITTER', 'LINKEDIN'],
    scheduledAt: new Date(Date.now() + 24 * 60 * 60 * 1000).toISOString(),
    status: 'SCHEDULED',
  },
  {
    id: '3',
    content: 'Behind the scenes of our product development...',
    platforms: ['INSTAGRAM', 'TIKTOK'],
    scheduledAt: new Date(Date.now() + 48 * 60 * 60 * 1000).toISOString(),
    status: 'DRAFT',
    mediaUrls: ['/images/bts.mp4'],
  },
  {
    id: '4',
    content: 'Thank you for 10K followers! Here is a special offer...',
    platforms: ['FACEBOOK', 'INSTAGRAM'],
    scheduledAt: new Date(Date.now() - 24 * 60 * 60 * 1000).toISOString(),
    status: 'PUBLISHED',
    engagement: { likes: 450, comments: 32, shares: 28, reach: 8500 },
  },
];

interface SocialPublishingHubProps {
  onCreatePost?: () => void;
}

export function SocialPublishingHub({ onCreatePost }: SocialPublishingHubProps) {
  const { selectedSiteId, setSelectedSite, isAllSites } = useSelectedSite({
    showAllSitesOption: true,
  });

  const [activeTab, setActiveTab] = React.useState('overview');
  const [calendarWeek, setCalendarWeek] = React.useState(startOfWeek(new Date()));
  const [isLoading, setIsLoading] = React.useState(false);

  const accounts = sampleAccounts;
  const posts = samplePosts;

  const connectedAccounts = accounts.filter((a) => a.isConnected);
  const scheduledPosts = posts.filter((p) => p.status === 'SCHEDULED');
  const publishedPosts = posts.filter((p) => p.status === 'PUBLISHED');

  const totalFollowers = connectedAccounts.reduce((sum, a) => sum + a.followers, 0);
  const totalEngagement = publishedPosts.reduce(
    (sum, p) => sum + (p.engagement?.likes || 0) + (p.engagement?.comments || 0) + (p.engagement?.shares || 0),
    0
  );

  // Generate calendar days
  const calendarDays = Array.from({ length: 7 }, (_, i) => addDays(calendarWeek, i));

  const getPostsForDay = (date: Date) => {
    return posts.filter((post) => isSameDay(new Date(post.scheduledAt), date));
  };

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <h1 className="text-2xl font-bold tracking-tight">Social Publishing Hub</h1>
          <p className="text-muted-foreground">
            Manage and schedule content across all your social platforms
          </p>
        </div>
        <div className="flex items-center gap-3">
          <InlineSiteSelector
            selectedSiteId={selectedSiteId}
            onSiteChange={setSelectedSite}
            showAllSitesOption={true}
          />
          <Button onClick={onCreatePost}>
            <Plus className="h-4 w-4 mr-2" />
            Create Post
          </Button>
        </div>
      </div>

      {/* Connected Accounts Bar */}
      <Card>
        <CardContent className="p-4">
          <div className="flex items-center justify-between mb-3">
            <h3 className="text-sm font-medium">Connected Platforms</h3>
            <Button variant="ghost" size="sm">
              <Plus className="h-4 w-4 mr-1" />
              Connect
            </Button>
          </div>
          <div className="flex flex-wrap gap-2">
            {Object.entries(platformConfig).map(([key, config]) => {
              const account = accounts.find((a) => a.platform === key);
              const Icon = config.icon;
              const isConnected = account?.isConnected;

              return (
                <div
                  key={key}
                  className={cn(
                    'flex items-center gap-2 px-3 py-2 rounded-lg border transition-colors',
                    isConnected
                      ? 'bg-card border-border'
                      : 'bg-muted/50 border-dashed border-muted-foreground/30 opacity-60'
                  )}
                >
                  <div className={cn('p-1.5 rounded-md', config.bgColor)}>
                    <Icon className={cn('h-4 w-4', config.color)} />
                  </div>
                  <div className="text-sm">
                    <p className="font-medium">{config.name}</p>
                    {isConnected && account && (
                      <p className="text-xs text-muted-foreground">
                        {account.followers.toLocaleString()} followers
                      </p>
                    )}
                    {!isConnected && (
                      <p className="text-xs text-muted-foreground">Not connected</p>
                    )}
                  </div>
                  {isConnected && (
                    <CheckCircle2 className="h-4 w-4 text-green-500 ml-1" />
                  )}
                </div>
              );
            })}
          </div>
        </CardContent>
      </Card>

      {/* Stats Overview */}
      <div className="grid gap-4 md:grid-cols-4">
        <StatsCard
          title="Connected Accounts"
          value={connectedAccounts.length}
          icon={Users}
          description={`${Object.keys(platformConfig).length - connectedAccounts.length} available to connect`}
        />
        <StatsCard
          title="Total Followers"
          value={totalFollowers.toLocaleString()}
          icon={Heart}
          description="Across all platforms"
        />
        <StatsCard
          title="Scheduled Posts"
          value={scheduledPosts.length}
          icon={Clock}
          description="Ready to publish"
        />
        <StatsCard
          title="Total Engagement"
          value={totalEngagement.toLocaleString()}
          icon={TrendingUp}
          description="Last 30 days"
        />
      </div>

      {/* Tabs */}
      <Tabs value={activeTab} onValueChange={setActiveTab}>
        <TabsList>
          <TabsTrigger value="overview">Overview</TabsTrigger>
          <TabsTrigger value="calendar">Calendar</TabsTrigger>
          <TabsTrigger value="scheduled">Scheduled</TabsTrigger>
          <TabsTrigger value="published">Published</TabsTrigger>
        </TabsList>

        {/* Overview Tab */}
        <TabsContent value="overview" className="space-y-6">
          <div className="grid gap-6 lg:grid-cols-2">
            {/* Upcoming Posts */}
            <Card>
              <CardHeader className="flex flex-row items-center justify-between pb-2">
                <div>
                  <CardTitle className="text-base">Upcoming Posts</CardTitle>
                  <CardDescription>Next scheduled content</CardDescription>
                </div>
                <Button variant="ghost" size="sm" onClick={() => setActiveTab('scheduled')}>
                  View All
                  <ArrowRight className="ml-1 h-4 w-4" />
                </Button>
              </CardHeader>
              <CardContent>
                <div className="space-y-3">
                  {scheduledPosts.slice(0, 4).map((post) => (
                    <PostCard key={post.id} post={post} compact />
                  ))}
                  {scheduledPosts.length === 0 && (
                    <EmptyState
                      icon={Calendar}
                      title="No scheduled posts"
                      description="Create and schedule your first post"
                    />
                  )}
                </div>
              </CardContent>
            </Card>

            {/* Recent Performance */}
            <Card>
              <CardHeader className="flex flex-row items-center justify-between pb-2">
                <div>
                  <CardTitle className="text-base">Recent Performance</CardTitle>
                  <CardDescription>Published post engagement</CardDescription>
                </div>
                <Button variant="ghost" size="sm" onClick={() => setActiveTab('published')}>
                  View All
                  <ArrowRight className="ml-1 h-4 w-4" />
                </Button>
              </CardHeader>
              <CardContent>
                <div className="space-y-3">
                  {publishedPosts.slice(0, 4).map((post) => (
                    <PostCard key={post.id} post={post} compact showEngagement />
                  ))}
                  {publishedPosts.length === 0 && (
                    <EmptyState
                      icon={TrendingUp}
                      title="No published posts"
                      description="Publish your first post to see engagement"
                    />
                  )}
                </div>
              </CardContent>
            </Card>
          </div>

          {/* AI Suggestions */}
          <Card className="border-primary/20 bg-primary/5">
            <CardHeader>
              <CardTitle className="flex items-center gap-2 text-base">
                <Sparkles className="h-5 w-5 text-primary" />
                AI Content Suggestions
              </CardTitle>
              <CardDescription>
                Content ideas based on your best performing posts
              </CardDescription>
            </CardHeader>
            <CardContent>
              <div className="grid gap-3 md:grid-cols-3">
                {[
                  { type: 'Thread', topic: 'Industry trends for 2025', platform: 'TWITTER' },
                  { type: 'Carousel', topic: 'Step-by-step guide', platform: 'INSTAGRAM' },
                  { type: 'Video', topic: 'Quick tips series', platform: 'TIKTOK' },
                ].map((suggestion, i) => (
                  <div
                    key={i}
                    className="p-3 rounded-lg border bg-card hover:bg-muted/50 cursor-pointer transition-colors"
                  >
                    <div className="flex items-center gap-2 mb-2">
                      <Badge variant="secondary" className="text-xs">
                        {suggestion.type}
                      </Badge>
                      {(() => {
                        const config = platformConfig[suggestion.platform as PlatformType];
                        const Icon = config.icon;
                        return <Icon className={cn('h-4 w-4', config.color)} />;
                      })()}
                    </div>
                    <p className="text-sm font-medium">{suggestion.topic}</p>
                    <Button variant="link" size="sm" className="p-0 h-auto mt-1">
                      Generate draft
                      <ArrowRight className="ml-1 h-3 w-3" />
                    </Button>
                  </div>
                ))}
              </div>
            </CardContent>
          </Card>
        </TabsContent>

        {/* Calendar Tab */}
        <TabsContent value="calendar" className="space-y-4">
          <Card>
            <CardHeader className="flex flex-row items-center justify-between pb-2">
              <div className="flex items-center gap-4">
                <Button
                  variant="ghost"
                  size="icon"
                  onClick={() => setCalendarWeek(addDays(calendarWeek, -7))}
                >
                  <ChevronLeft className="h-4 w-4" />
                </Button>
                <h3 className="text-lg font-semibold">
                  {format(calendarWeek, 'MMM d')} - {format(addDays(calendarWeek, 6), 'MMM d, yyyy')}
                </h3>
                <Button
                  variant="ghost"
                  size="icon"
                  onClick={() => setCalendarWeek(addDays(calendarWeek, 7))}
                >
                  <ChevronRight className="h-4 w-4" />
                </Button>
              </div>
              <Button variant="outline" onClick={() => setCalendarWeek(startOfWeek(new Date()))}>
                Today
              </Button>
            </CardHeader>
            <CardContent>
              <div className="grid grid-cols-7 gap-2">
                {calendarDays.map((day) => {
                  const dayPosts = getPostsForDay(day);
                  const isToday = isSameDay(day, new Date());

                  return (
                    <div
                      key={day.toISOString()}
                      className={cn(
                        'min-h-[120px] p-2 rounded-lg border',
                        isToday && 'border-primary bg-primary/5'
                      )}
                    >
                      <p
                        className={cn(
                          'text-sm font-medium mb-2',
                          isToday && 'text-primary'
                        )}
                      >
                        {format(day, 'EEE d')}
                      </p>
                      <div className="space-y-1">
                        {dayPosts.slice(0, 3).map((post) => (
                          <div
                            key={post.id}
                            className="p-1.5 rounded bg-muted/50 text-xs truncate flex items-center gap-1"
                          >
                            {post.platforms.slice(0, 2).map((platform) => {
                              const config = platformConfig[platform];
                              const Icon = config.icon;
                              return (
                                <Icon
                                  key={platform}
                                  className={cn('h-3 w-3', config.color)}
                                />
                              );
                            })}
                            <span className="truncate">{post.content.slice(0, 20)}...</span>
                          </div>
                        ))}
                        {dayPosts.length > 3 && (
                          <p className="text-xs text-muted-foreground text-center">
                            +{dayPosts.length - 3} more
                          </p>
                        )}
                      </div>
                    </div>
                  );
                })}
              </div>
            </CardContent>
          </Card>
        </TabsContent>

        {/* Scheduled Tab */}
        <TabsContent value="scheduled" className="space-y-4">
          {scheduledPosts.length === 0 ? (
            <Card className="py-12">
              <CardContent className="flex flex-col items-center text-center">
                <Clock className="h-12 w-12 text-muted-foreground/50 mb-4" />
                <h3 className="text-lg font-semibold mb-2">No scheduled posts</h3>
                <p className="text-sm text-muted-foreground mb-4 max-w-sm">
                  Create and schedule posts to publish across your social platforms.
                </p>
                <Button onClick={onCreatePost}>
                  <Plus className="h-4 w-4 mr-2" />
                  Create Post
                </Button>
              </CardContent>
            </Card>
          ) : (
            <div className="space-y-3">
              {scheduledPosts.map((post) => (
                <PostCard key={post.id} post={post} />
              ))}
            </div>
          )}
        </TabsContent>

        {/* Published Tab */}
        <TabsContent value="published" className="space-y-4">
          {publishedPosts.length === 0 ? (
            <Card className="py-12">
              <CardContent className="flex flex-col items-center text-center">
                <CheckCircle2 className="h-12 w-12 text-muted-foreground/50 mb-4" />
                <h3 className="text-lg font-semibold mb-2">No published posts</h3>
                <p className="text-sm text-muted-foreground mb-4 max-w-sm">
                  Your published posts and their engagement will appear here.
                </p>
              </CardContent>
            </Card>
          ) : (
            <div className="space-y-3">
              {publishedPosts.map((post) => (
                <PostCard key={post.id} post={post} showEngagement />
              ))}
            </div>
          )}
        </TabsContent>
      </Tabs>
    </div>
  );
}

function StatsCard({
  title,
  value,
  icon: Icon,
  description,
}: {
  title: string;
  value: string | number;
  icon: React.ElementType;
  description: string;
}) {
  return (
    <Card>
      <CardContent className="pt-6">
        <div className="flex items-center justify-between">
          <div>
            <p className="text-sm text-muted-foreground">{title}</p>
            <p className="text-2xl font-bold mt-1">{value}</p>
            <p className="text-xs text-muted-foreground mt-1">{description}</p>
          </div>
          <div className="h-10 w-10 rounded-full bg-primary/10 flex items-center justify-center">
            <Icon className="h-5 w-5 text-primary" />
          </div>
        </div>
      </CardContent>
    </Card>
  );
}

function PostCard({
  post,
  compact = false,
  showEngagement = false,
}: {
  post: ScheduledPost;
  compact?: boolean;
  showEngagement?: boolean;
}) {
  const statusConfig = {
    DRAFT: { color: 'bg-gray-100 text-gray-700', label: 'Draft' },
    SCHEDULED: { color: 'bg-blue-100 text-blue-700', label: 'Scheduled' },
    PUBLISHED: { color: 'bg-green-100 text-green-700', label: 'Published' },
    FAILED: { color: 'bg-red-100 text-red-700', label: 'Failed' },
  };

  const status = statusConfig[post.status];

  return (
    <motion.div
      initial={{ opacity: 0, y: 10 }}
      animate={{ opacity: 1, y: 0 }}
      className={cn(
        'p-3 rounded-lg border bg-card hover:bg-muted/30 transition-colors',
        compact && 'p-2'
      )}
    >
      <div className="flex items-start gap-3">
        <div className="flex gap-1">
          {post.platforms.slice(0, 3).map((platform) => {
            const config = platformConfig[platform];
            const Icon = config.icon;
            return (
              <div key={platform} className={cn('p-1.5 rounded', config.bgColor)}>
                <Icon className={cn('h-3.5 w-3.5', config.color)} />
              </div>
            );
          })}
          {post.platforms.length > 3 && (
            <div className="p-1.5 rounded bg-muted text-xs">+{post.platforms.length - 3}</div>
          )}
        </div>

        <div className="flex-1 min-w-0">
          <p className={cn('text-sm', compact ? 'line-clamp-1' : 'line-clamp-2')}>
            {post.content}
          </p>
          <div className="flex items-center gap-2 mt-1">
            <Badge variant="secondary" className={cn('text-xs', status.color)}>
              {status.label}
            </Badge>
            <span className="text-xs text-muted-foreground flex items-center gap-1">
              <Clock className="h-3 w-3" />
              {post.status === 'PUBLISHED'
                ? formatDistanceToNow(new Date(post.scheduledAt), { addSuffix: true })
                : format(new Date(post.scheduledAt), 'MMM d, h:mm a')}
            </span>
          </div>

          {showEngagement && post.engagement && (
            <div className="flex items-center gap-4 mt-2 text-xs text-muted-foreground">
              <span className="flex items-center gap-1">
                <Heart className="h-3 w-3" />
                {post.engagement.likes}
              </span>
              <span className="flex items-center gap-1">
                <MessageCircle className="h-3 w-3" />
                {post.engagement.comments}
              </span>
              <span className="flex items-center gap-1">
                <Share2 className="h-3 w-3" />
                {post.engagement.shares}
              </span>
              <span className="flex items-center gap-1">
                <Eye className="h-3 w-3" />
                {post.engagement.reach.toLocaleString()} reach
              </span>
            </div>
          )}
        </div>

        {!compact && (
          <DropdownMenu>
            <DropdownMenuTrigger asChild>
              <Button variant="ghost" size="icon" className="h-8 w-8">
                <MoreHorizontal className="h-4 w-4" />
              </Button>
            </DropdownMenuTrigger>
            <DropdownMenuContent align="end">
              <DropdownMenuItem>
                <Eye className="h-4 w-4 mr-2" />
                Preview
              </DropdownMenuItem>
              <DropdownMenuItem>
                <Edit2 className="h-4 w-4 mr-2" />
                Edit
              </DropdownMenuItem>
              <DropdownMenuSeparator />
              <DropdownMenuItem className="text-destructive">
                <Trash2 className="h-4 w-4 mr-2" />
                Delete
              </DropdownMenuItem>
            </DropdownMenuContent>
          </DropdownMenu>
        )}
      </div>
    </motion.div>
  );
}

function EmptyState({
  icon: Icon,
  title,
  description,
}: {
  icon: React.ElementType;
  title: string;
  description: string;
}) {
  return (
    <div className="flex flex-col items-center justify-center py-8 text-center">
      <Icon className="h-10 w-10 text-muted-foreground/50 mb-3" />
      <h4 className="text-sm font-medium">{title}</h4>
      <p className="text-xs text-muted-foreground">{description}</p>
    </div>
  );
}
