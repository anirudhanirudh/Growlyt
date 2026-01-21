'use client';

import { motion } from 'framer-motion';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Skeleton } from '@/components/ui/skeleton';
import { Badge } from '@/components/ui/badge';
import { Progress } from '@/components/ui/progress';
import {
  Share2,
  Users,
  Calendar,
  Repeat2,
  Mail,
  Newspaper,
  ExternalLink,
  TrendingUp,
  ArrowRight,
  Sparkles,
  Clock,
  CheckCircle2,
  AlertCircle,
  Linkedin,
  Twitter,
  Facebook,
  Instagram,
  PlusCircle,
  Eye,
  MousePointerClick,
  MessageSquare,
} from 'lucide-react';
import { useDistributionDashboard, useSocialAccountsSummary, useUpcomingPosts } from '@/hooks/useDistribution';
import { formatNumber, cn } from '@/lib/utils';
import { PageLayout } from '@/components/layouts/page-layout';
import Link from 'next/link';
import { InlineSiteSelector } from '@/components/sites';
import { useSelectedSite } from '@/lib/hooks/useSelectedSite';

const quickActions = [
  {
    name: 'Create Post',
    description: 'Compose and schedule',
    href: '/distribution/compose',
    icon: Share2,
    color: 'bg-gradient-to-br from-blue-500 to-cyan-600',
  },
  {
    name: 'Social Calendar',
    description: 'View schedule',
    href: '/distribution/calendar',
    icon: Calendar,
    color: 'bg-gradient-to-br from-violet-500 to-purple-600',
  },
  {
    name: 'Repurpose Content',
    description: 'Transform content',
    href: '/distribution/repurpose',
    icon: Repeat2,
    color: 'bg-gradient-to-br from-emerald-500 to-teal-600',
  },
  {
    name: 'Create Newsletter',
    description: 'Email campaign',
    href: '/distribution/newsletters/new',
    icon: Mail,
    color: 'bg-gradient-to-br from-amber-500 to-orange-600',
  },
];

const distributionSections = [
  {
    name: 'Social Accounts',
    description: 'Connect and manage social media profiles',
    href: '/distribution/accounts',
    icon: Users,
    stats: 'connected accounts',
  },
  {
    name: 'Post Composer',
    description: 'Create multi-platform posts with AI assistance',
    href: '/distribution/compose',
    icon: Share2,
    stats: 'posts & scheduling',
  },
  {
    name: 'Content Calendar',
    description: 'Schedule and visualize your posting timeline',
    href: '/distribution/calendar',
    icon: Calendar,
    stats: 'social calendar',
  },
  {
    name: 'Repurposing',
    description: 'Transform content for multiple platforms',
    href: '/distribution/repurpose',
    icon: Repeat2,
    stats: 'AI suggestions',
  },
  {
    name: 'Newsletters',
    description: 'Create and send email newsletters',
    href: '/distribution/newsletters',
    icon: Mail,
    stats: 'email campaigns',
  },
  {
    name: 'Syndication',
    description: 'Publish to Medium, LinkedIn, and more',
    href: '/distribution/syndication',
    icon: ExternalLink,
    stats: 'content distribution',
  },
  {
    name: 'Analytics',
    description: 'Track performance across all channels',
    href: '/distribution/analytics',
    icon: TrendingUp,
    stats: 'engagement insights',
  },
];

const platformIcons: Record<string, React.ComponentType<{ className?: string }>> = {
  linkedin: Linkedin,
  twitter: Twitter,
  facebook: Facebook,
  instagram: Instagram,
};

const platformColors: Record<string, string> = {
  linkedin: 'text-[#0A66C2]',
  twitter: 'text-[#1DA1F2]',
  facebook: 'text-[#1877F2]',
  instagram: 'text-[#E4405F]',
};

export default function DistributionDashboardPage() {
  const { selectedSiteId, selectedSite, setSelectedSite, isAllSites } = useSelectedSite({
    showAllSitesOption: true,
  });

  const { data: dashboard, isLoading: isLoadingDashboard } = useDistributionDashboard();
  const { data: accountsSummary, isLoading: isLoadingAccounts } = useSocialAccountsSummary();
  const { data: upcomingPosts, isLoading: isLoadingPosts } = useUpcomingPosts(5);

  return (
    <PageLayout
      title="Distribution Hub"
      description="Distribute your content across social media, email, and syndication channels"
      actions={
        <div className="flex items-center gap-2">
          <InlineSiteSelector
            selectedSiteId={selectedSiteId}
            onSiteChange={setSelectedSite}
            showAllSitesOption={true}
          />
          <Button variant="outline" asChild>
            <Link href="/distribution/accounts">
              <Users className="mr-2 h-4 w-4" />
              Manage Accounts
            </Link>
          </Button>
          <Button asChild>
            <Link href="/distribution/compose">
              <PlusCircle className="mr-2 h-4 w-4" />
              Create Post
            </Link>
          </Button>
        </div>
      }
    >

      {/* Stats Overview */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.05 }}
        className="grid gap-4 md:grid-cols-2 lg:grid-cols-4"
      >
        {isLoadingDashboard ? (
          Array.from({ length: 4 }).map((_, i) => (
            <Skeleton key={i} className="h-28" />
          ))
        ) : (
          [
            {
              label: 'Total Followers',
              value: dashboard?.social?.totalFollowers || 0,
              icon: Users,
              color: 'text-blue-600',
              bg: 'bg-blue-100',
              subtitle: `${dashboard?.social?.connectedAccounts || 0} accounts connected`,
            },
            {
              label: 'Posts This Month',
              value: dashboard?.social?.publishedThisMonth || 0,
              icon: Share2,
              color: 'text-emerald-600',
              bg: 'bg-emerald-100',
              subtitle: `${dashboard?.social?.scheduledPosts || 0} scheduled`,
            },
            {
              label: 'Total Impressions',
              value: dashboard?.social?.totalImpressions || 0,
              icon: Eye,
              color: 'text-purple-600',
              bg: 'bg-purple-100',
              subtitle: 'Last 30 days',
            },
            {
              label: 'Engagement Rate',
              value: `${((dashboard?.social?.avgEngagementRate || 0) * 100).toFixed(1)}%`,
              icon: TrendingUp,
              color: 'text-amber-600',
              bg: 'bg-amber-100',
              subtitle: `${formatNumber(dashboard?.social?.totalEngagements || 0)} engagements`,
            },
          ].map((stat) => (
            <Card key={stat.label}>
              <CardContent className="p-4">
                <div className="flex items-center gap-3">
                  <div className={cn('flex h-12 w-12 items-center justify-center rounded-lg', stat.bg)}>
                    <stat.icon className={cn('h-6 w-6', stat.color)} />
                  </div>
                  <div className="flex-1">
                    <p className="text-xs text-muted-foreground">{stat.label}</p>
                    <p className="text-2xl font-bold">
                      {typeof stat.value === 'number' ? formatNumber(stat.value) : stat.value}
                    </p>
                    <p className="text-xs text-muted-foreground">{stat.subtitle}</p>
                  </div>
                </div>
              </CardContent>
            </Card>
          ))
        )}
      </motion.div>

      {/* Main Grid */}
      <div className="grid gap-6 lg:grid-cols-3">
        {/* Left Column - Connected Accounts & Quick Actions */}
        <div className="space-y-6 lg:col-span-2">
          {/* Connected Platforms */}
          <motion.div
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: 0.1 }}
          >
            <Card>
              <CardHeader className="flex flex-row items-center justify-between pb-2">
                <div>
                  <CardTitle className="text-base">Connected Platforms</CardTitle>
                  <CardDescription>Your social media accounts</CardDescription>
                </div>
                <Button variant="ghost" size="sm" asChild>
                  <Link href="/distribution/accounts">
                    Manage <ArrowRight className="ml-1 h-4 w-4" />
                  </Link>
                </Button>
              </CardHeader>
              <CardContent>
                {isLoadingAccounts ? (
                  <div className="grid gap-3 md:grid-cols-2">
                    {Array.from({ length: 4 }).map((_, i) => (
                      <Skeleton key={i} className="h-16" />
                    ))}
                  </div>
                ) : (
                  <div className="grid gap-3 md:grid-cols-2">
                    {['linkedin', 'twitter', 'facebook', 'instagram'].map((platform) => {
                      const byPlatformArray = Array.isArray(accountsSummary?.byPlatform)
                        ? accountsSummary.byPlatform
                        : [];
                      const platformData = byPlatformArray.find(
                        (p) => p.platform === platform
                      );
                      const Icon = platformIcons[platform] || Share2;
                      const isConnected = platformData?.isConnected;

                      return (
                        <div
                          key={platform}
                          className={cn(
                            'flex items-center justify-between rounded-lg border p-3 transition-colors',
                            isConnected ? 'bg-card' : 'bg-muted/50'
                          )}
                        >
                          <div className="flex items-center gap-3">
                            <div
                              className={cn(
                                'flex h-10 w-10 items-center justify-center rounded-lg',
                                isConnected ? 'bg-background' : 'bg-muted'
                              )}
                            >
                              <Icon
                                className={cn(
                                  'h-5 w-5',
                                  isConnected ? platformColors[platform] : 'text-muted-foreground'
                                )}
                              />
                            </div>
                            <div>
                              <p className="font-medium capitalize">{platform}</p>
                              {isConnected ? (
                                <p className="text-xs text-muted-foreground">
                                  {formatNumber(platformData?.followers || 0)} followers
                                </p>
                              ) : (
                                <p className="text-xs text-muted-foreground">Not connected</p>
                              )}
                            </div>
                          </div>
                          {isConnected ? (
                            <Badge variant="outline" className="bg-emerald-50 text-emerald-700 border-emerald-200">
                              <CheckCircle2 className="mr-1 h-3 w-3" />
                              Active
                            </Badge>
                          ) : (
                            <Button variant="outline" size="sm" asChild>
                              <Link href="/distribution/accounts">Connect</Link>
                            </Button>
                          )}
                        </div>
                      );
                    })}
                  </div>
                )}
              </CardContent>
            </Card>
          </motion.div>

          {/* Quick Actions */}
          <motion.div
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: 0.15 }}
          >
            <h2 className="text-lg font-semibold mb-4">Quick Actions</h2>
            <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-4">
              {quickActions.map((action, index) => (
                <motion.div
                  key={action.name}
                  initial={{ opacity: 0, scale: 0.95 }}
                  animate={{ opacity: 1, scale: 1 }}
                  transition={{ delay: 0.15 + index * 0.05 }}
                >
                  <Link href={action.href}>
                    <Card className="group cursor-pointer hover:shadow-lg transition-all duration-300 overflow-hidden h-full">
                      <CardContent className="p-0">
                        <div className={cn(action.color, 'p-4 text-white')}>
                          <action.icon className="h-8 w-8 mb-2" />
                          <h3 className="font-semibold">{action.name}</h3>
                          <p className="text-white/80 text-sm">{action.description}</p>
                        </div>
                      </CardContent>
                    </Card>
                  </Link>
                </motion.div>
              ))}
            </div>
          </motion.div>

          {/* Email & Syndication Stats */}
          <motion.div
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: 0.2 }}
            className="grid gap-4 md:grid-cols-2"
          >
            {/* Email Stats */}
            <Card>
              <CardHeader className="pb-2">
                <div className="flex items-center justify-between">
                  <CardTitle className="text-base flex items-center gap-2">
                    <Mail className="h-4 w-4" />
                    Email Marketing
                  </CardTitle>
                  <Button variant="ghost" size="sm" asChild>
                    <Link href="/distribution/newsletters">View All</Link>
                  </Button>
                </div>
              </CardHeader>
              <CardContent>
                {isLoadingDashboard ? (
                  <Skeleton className="h-20" />
                ) : (
                  <div className="space-y-3">
                    <div className="flex justify-between text-sm">
                      <span className="text-muted-foreground">Total Subscribers</span>
                      <span className="font-medium">
                        {formatNumber(dashboard?.email?.totalSubscribers || 0)}
                      </span>
                    </div>
                    <div className="flex justify-between text-sm">
                      <span className="text-muted-foreground">Sent This Month</span>
                      <span className="font-medium">
                        {dashboard?.email?.newslettersSentThisMonth || 0}
                      </span>
                    </div>
                    <div className="flex justify-between text-sm">
                      <span className="text-muted-foreground">Avg Open Rate</span>
                      <span className="font-medium">
                        {((dashboard?.email?.avgOpenRate || 0) * 100).toFixed(1)}%
                      </span>
                    </div>
                    <div className="flex justify-between text-sm">
                      <span className="text-muted-foreground">Avg Click Rate</span>
                      <span className="font-medium">
                        {((dashboard?.email?.avgClickRate || 0) * 100).toFixed(1)}%
                      </span>
                    </div>
                  </div>
                )}
              </CardContent>
            </Card>

            {/* Syndication Stats */}
            <Card>
              <CardHeader className="pb-2">
                <div className="flex items-center justify-between">
                  <CardTitle className="text-base flex items-center gap-2">
                    <ExternalLink className="h-4 w-4" />
                    Syndication
                  </CardTitle>
                  <Button variant="ghost" size="sm" asChild>
                    <Link href="/distribution/syndication">View All</Link>
                  </Button>
                </div>
              </CardHeader>
              <CardContent>
                {isLoadingDashboard ? (
                  <Skeleton className="h-20" />
                ) : (
                  <div className="space-y-3">
                    <div className="flex justify-between text-sm">
                      <span className="text-muted-foreground">Available Channels</span>
                      <span className="font-medium">
                        {dashboard?.syndication?.availableChannels || 0}
                      </span>
                    </div>
                    <div className="flex justify-between text-sm">
                      <span className="text-muted-foreground">Pending</span>
                      <span className="font-medium">
                        {dashboard?.syndication?.pendingSubmissions || 0}
                      </span>
                    </div>
                    <div className="flex justify-between text-sm">
                      <span className="text-muted-foreground">Published</span>
                      <span className="font-medium">
                        {dashboard?.syndication?.publishedSubmissions || 0}
                      </span>
                    </div>
                    <div className="flex justify-between text-sm">
                      <span className="text-muted-foreground">HARO Opportunities</span>
                      <Badge variant="secondary" className="text-xs">
                        {dashboard?.syndication?.haroOpportunities || 0} new
                      </Badge>
                    </div>
                  </div>
                )}
              </CardContent>
            </Card>
          </motion.div>
        </div>

        {/* Right Column - Upcoming Posts & Suggestions */}
        <div className="space-y-6">
          {/* Upcoming Posts */}
          <motion.div
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: 0.1 }}
          >
            <Card>
              <CardHeader className="flex flex-row items-center justify-between pb-2">
                <div>
                  <CardTitle className="text-base">Upcoming Posts</CardTitle>
                  <CardDescription>Scheduled content</CardDescription>
                </div>
                <Button variant="ghost" size="sm" asChild>
                  <Link href="/distribution/calendar">
                    <Calendar className="mr-1 h-4 w-4" />
                    Calendar
                  </Link>
                </Button>
              </CardHeader>
              <CardContent>
                {isLoadingPosts ? (
                  <div className="space-y-3">
                    {Array.from({ length: 3 }).map((_, i) => (
                      <Skeleton key={i} className="h-16" />
                    ))}
                  </div>
                ) : upcomingPosts && upcomingPosts.length > 0 ? (
                  <div className="space-y-3">
                    {upcomingPosts.slice(0, 5).map((post) => {
                      const Icon = platformIcons[post.platform] || Share2;
                      return (
                        <div
                          key={post.id}
                          className="flex items-start gap-3 rounded-lg border p-3"
                        >
                          <div
                            className={cn(
                              'flex h-8 w-8 items-center justify-center rounded-lg bg-muted flex-shrink-0'
                            )}
                          >
                            <Icon className={cn('h-4 w-4', platformColors[post.platform])} />
                          </div>
                          <div className="flex-1 min-w-0">
                            <p className="text-sm font-medium truncate">{post.content.slice(0, 50)}...</p>
                            <div className="flex items-center gap-2 mt-1">
                              <Clock className="h-3 w-3 text-muted-foreground" />
                              <span className="text-xs text-muted-foreground">
                                {post.scheduledAt
                                  ? new Date(post.scheduledAt).toLocaleString()
                                  : 'Not scheduled'}
                              </span>
                            </div>
                          </div>
                        </div>
                      );
                    })}
                  </div>
                ) : (
                  <div className="flex flex-col items-center justify-center py-6 text-center">
                    <Calendar className="h-8 w-8 text-muted-foreground mb-2" />
                    <p className="text-sm text-muted-foreground">No upcoming posts</p>
                    <Button variant="link" size="sm" asChild className="mt-1">
                      <Link href="/distribution/compose">Schedule a post</Link>
                    </Button>
                  </div>
                )}
              </CardContent>
            </Card>
          </motion.div>

          {/* Repurposing Suggestions */}
          <motion.div
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: 0.15 }}
          >
            <Card>
              <CardHeader className="flex flex-row items-center justify-between pb-2">
                <div>
                  <CardTitle className="text-base flex items-center gap-2">
                    <Sparkles className="h-4 w-4 text-primary" />
                    AI Suggestions
                  </CardTitle>
                  <CardDescription>Content to repurpose</CardDescription>
                </div>
                <Button variant="ghost" size="sm" asChild>
                  <Link href="/distribution/repurpose">View All</Link>
                </Button>
              </CardHeader>
              <CardContent>
                {isLoadingDashboard ? (
                  <div className="space-y-3">
                    {Array.from({ length: 3 }).map((_, i) => (
                      <Skeleton key={i} className="h-14" />
                    ))}
                  </div>
                ) : dashboard?.pendingSuggestions && dashboard.pendingSuggestions.length > 0 ? (
                  <div className="space-y-3">
                    {dashboard.pendingSuggestions.slice(0, 3).map((suggestion) => (
                      <div
                        key={suggestion.id}
                        className="flex items-start gap-3 rounded-lg border p-3 hover:bg-muted/50 cursor-pointer transition-colors"
                      >
                        <div className="flex-1 min-w-0">
                          <p className="text-sm font-medium">{suggestion.sourceTitle}</p>
                          <div className="flex items-center gap-2 mt-1">
                            <Badge variant="secondary" className="text-xs">
                              {suggestion.targetContentType.replace('_', ' ')}
                            </Badge>
                            <span className="text-xs text-muted-foreground capitalize">
                              {suggestion.targetPlatform}
                            </span>
                          </div>
                        </div>
                        <Button variant="ghost" size="icon" className="h-8 w-8 flex-shrink-0">
                          <ArrowRight className="h-4 w-4" />
                        </Button>
                      </div>
                    ))}
                  </div>
                ) : (
                  <div className="flex flex-col items-center justify-center py-6 text-center">
                    <Repeat2 className="h-8 w-8 text-muted-foreground mb-2" />
                    <p className="text-sm text-muted-foreground">No pending suggestions</p>
                    <Button variant="link" size="sm" asChild className="mt-1">
                      <Link href="/distribution/repurpose">Generate content</Link>
                    </Button>
                  </div>
                )}
              </CardContent>
            </Card>
          </motion.div>

          {/* Optimal Posting Times */}
          <motion.div
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: 0.2 }}
          >
            <Card>
              <CardHeader className="pb-2">
                <CardTitle className="text-base flex items-center gap-2">
                  <Clock className="h-4 w-4" />
                  Best Times to Post
                </CardTitle>
                <CardDescription>Based on your audience</CardDescription>
              </CardHeader>
              <CardContent>
                {isLoadingDashboard ? (
                  <div className="space-y-2">
                    {Array.from({ length: 3 }).map((_, i) => (
                      <Skeleton key={i} className="h-10" />
                    ))}
                  </div>
                ) : dashboard?.optimalTimes && dashboard.optimalTimes.length > 0 ? (
                  <div className="space-y-2">
                    {dashboard.optimalTimes.slice(0, 3).map((time, index) => {
                      const Icon = platformIcons[time.platform] || Share2;
                      return (
                        <div
                          key={index}
                          className="flex items-center justify-between rounded-lg bg-muted/50 p-2"
                        >
                          <div className="flex items-center gap-2">
                            <Icon className={cn('h-4 w-4', platformColors[time.platform])} />
                            <span className="text-sm capitalize">{time.platform}</span>
                          </div>
                          <div className="text-right">
                            <p className="text-sm font-medium">{time.suggestedTime}</p>
                            <p className="text-xs text-muted-foreground">{time.dayOfWeek}</p>
                          </div>
                        </div>
                      );
                    })}
                  </div>
                ) : (
                  <p className="text-sm text-muted-foreground text-center py-4">
                    Connect accounts to see optimal times
                  </p>
                )}
              </CardContent>
            </Card>
          </motion.div>
        </div>
      </div>

      {/* All Distribution Sections */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.25 }}
      >
        <h2 className="text-lg font-semibold mb-4">Distribution Sections</h2>
        <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-4">
          {distributionSections.map((section, index) => (
            <motion.div
              key={section.name}
              initial={{ opacity: 0, y: 10 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ delay: 0.25 + index * 0.03 }}
            >
              <Link href={section.href}>
                <Card className="group cursor-pointer hover:shadow-md hover:border-primary/50 transition-all duration-200 h-full">
                  <CardHeader className="pb-2">
                    <div className="flex items-center gap-3">
                      <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-primary/10 text-primary group-hover:bg-primary group-hover:text-primary-foreground transition-colors">
                        <section.icon className="h-5 w-5" />
                      </div>
                      <div>
                        <CardTitle className="text-base">{section.name}</CardTitle>
                        <CardDescription className="text-xs">{section.stats}</CardDescription>
                      </div>
                    </div>
                  </CardHeader>
                  <CardContent>
                    <p className="text-sm text-muted-foreground">{section.description}</p>
                  </CardContent>
                </Card>
              </Link>
            </motion.div>
          ))}
        </div>
      </motion.div>

      {/* Workflow Guide */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.3 }}
      >
        <Card className="bg-gradient-to-r from-primary/5 to-primary/10 border-primary/20">
          <CardHeader>
            <CardTitle className="flex items-center gap-2">
              <Sparkles className="h-5 w-5 text-primary" />
              Content Distribution Workflow
            </CardTitle>
            <CardDescription>Follow these steps to maximize your reach</CardDescription>
          </CardHeader>
          <CardContent>
            <div className="grid gap-4 md:grid-cols-4">
              {[
                { step: 1, title: 'Connect Accounts', description: 'Link your social profiles' },
                { step: 2, title: 'Repurpose Content', description: 'Transform blogs into posts' },
                { step: 3, title: 'Schedule Posts', description: 'Use optimal posting times' },
                { step: 4, title: 'Track Performance', description: 'Analyze and optimize' },
              ].map((item) => (
                <div key={item.step} className="flex gap-3">
                  <div className="flex h-8 w-8 items-center justify-center rounded-full bg-primary text-primary-foreground font-bold text-sm flex-shrink-0">
                    {item.step}
                  </div>
                  <div>
                    <h4 className="font-medium text-sm">{item.title}</h4>
                    <p className="text-xs text-muted-foreground">{item.description}</p>
                  </div>
                </div>
              ))}
            </div>
          </CardContent>
        </Card>
      </motion.div>
    </PageLayout>
  );
}
