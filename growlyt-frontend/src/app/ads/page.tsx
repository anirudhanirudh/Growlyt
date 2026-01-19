'use client';

import { useState } from 'react';
import { motion } from 'framer-motion';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { PageLayout } from '@/components/layouts/page-layout';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import {
  Megaphone,
  DollarSign,
  TrendingUp,
  Target,
  Plus,
  ArrowRight,
  ArrowUpRight,
  ArrowDownRight,
  Sparkles,
  Users,
  Image,
  Eye,
  MousePointerClick,
  ShoppingCart,
  BarChart3,
  Zap,
  Settings,
  Wallet,
  PieChart,
} from 'lucide-react';
import { useRouter } from 'next/navigation';
import {
  useAdsDashboard,
  useAdCampaignStats,
  useAdCampaigns,
} from '@/hooks/useAds';

export default function AdsDashboardPage() {
  const router = useRouter();
  const [dateRange] = useState<{ start?: string; end?: string }>({});

  const { data: dashboard, isLoading: dashboardLoading } = useAdsDashboard(
    dateRange.start,
    dateRange.end
  );
  const { data: stats, isLoading: statsLoading } = useAdCampaignStats();
  const { data: campaignsData, isLoading: campaignsLoading } = useAdCampaigns({
    status: 'ACTIVE',
    size: 5,
  });

  const campaigns = campaignsData?.content || [];

  const quickActions = [
    {
      id: 'create-campaign',
      title: 'Create Campaign',
      description: 'Launch a new ad campaign with AI assistance',
      icon: Megaphone,
      color: 'from-blue-500 to-indigo-500',
      bgColor: 'bg-gradient-to-br from-blue-50 to-indigo-50 dark:from-blue-950/30 dark:to-indigo-950/30',
      href: '/ads/campaigns/new',
      recommended: true,
    },
    {
      id: 'creative-studio',
      title: 'Creative Studio',
      description: 'Generate ad copy & images with AI',
      icon: Sparkles,
      color: 'from-purple-500 to-pink-500',
      bgColor: 'bg-gradient-to-br from-purple-50 to-pink-50 dark:from-purple-950/30 dark:to-pink-950/30',
      href: '/ads/creatives',
    },
    {
      id: 'audience-builder',
      title: 'Audience Builder',
      description: 'Create and manage target audiences',
      icon: Users,
      color: 'from-emerald-500 to-teal-500',
      bgColor: 'bg-gradient-to-br from-emerald-50 to-teal-50 dark:from-emerald-950/30 dark:to-teal-950/30',
      href: '/ads/audiences',
    },
    {
      id: 'budget-optimizer',
      title: 'Budget Optimizer',
      description: 'AI-powered budget recommendations',
      icon: Wallet,
      color: 'from-orange-500 to-amber-500',
      bgColor: 'bg-gradient-to-br from-orange-50 to-amber-50 dark:from-orange-950/30 dark:to-amber-950/30',
      href: '/ads/optimizer',
    },
  ];

  const statusColors: Record<string, string> = {
    DRAFT: 'bg-gray-100 text-gray-700 dark:bg-gray-800 dark:text-gray-300',
    PENDING_REVIEW: 'bg-yellow-100 text-yellow-700 dark:bg-yellow-900/30 dark:text-yellow-400',
    ACTIVE: 'bg-green-100 text-green-700 dark:bg-green-900/30 dark:text-green-400',
    PAUSED: 'bg-orange-100 text-orange-700 dark:bg-orange-900/30 dark:text-orange-400',
    COMPLETED: 'bg-blue-100 text-blue-700 dark:bg-blue-900/30 dark:text-blue-400',
    REJECTED: 'bg-red-100 text-red-700 dark:bg-red-900/30 dark:text-red-400',
  };

  const platformIcons: Record<string, string> = {
    GOOGLE_ADS: '/icons/google-ads.svg',
    META: '/icons/meta.svg',
    LINKEDIN: '/icons/linkedin.svg',
    TWITTER: '/icons/twitter.svg',
    TIKTOK: '/icons/tiktok.svg',
  };

  const formatCurrency = (value: number) => {
    return new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency: 'USD',
      minimumFractionDigits: 0,
      maximumFractionDigits: 0,
    }).format(value);
  };

  const formatNumber = (value: number) => {
    if (value >= 1000000) {
      return `${(value / 1000000).toFixed(1)}M`;
    }
    if (value >= 1000) {
      return `${(value / 1000).toFixed(1)}K`;
    }
    return value.toLocaleString();
  };

  const formatPercent = (value: number) => {
    return `${value.toFixed(1)}%`;
  };

  return (
    <PageLayout
      title="Paid Ads Manager"
      description="AI-powered advertising across Google, Meta, LinkedIn and more"
      actions={
        <Button
          onClick={() => router.push('/ads/campaigns/new')}
          className="gap-2 bg-gradient-to-r from-blue-500 to-indigo-500 hover:from-blue-600 hover:to-indigo-600"
        >
          <Plus className="h-4 w-4" />
          New Campaign
        </Button>
      }
    >
      {/* Stats Overview */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        className="grid gap-4 md:grid-cols-4"
      >
        {dashboardLoading || statsLoading ? (
          Array.from({ length: 4 }).map((_, i) => (
            <Card key={i}>
              <CardContent className="p-4">
                <Skeleton className="h-8 w-24 mb-2" />
                <Skeleton className="h-4 w-16" />
              </CardContent>
            </Card>
          ))
        ) : (
          <>
            <Card>
              <CardContent className="p-4">
                <div className="flex items-center justify-between">
                  <div>
                    <p className="text-sm text-muted-foreground">Total Spend</p>
                    <p className="text-2xl font-bold">
                      {formatCurrency(dashboard?.totalSpend || 0)}
                    </p>
                    {dashboard?.spendChange !== undefined && (
                      <div className={`flex items-center gap-1 text-xs mt-1 ${dashboard.spendChange >= 0 ? 'text-red-500' : 'text-green-500'}`}>
                        {dashboard.spendChange >= 0 ? (
                          <ArrowUpRight className="h-3 w-3" />
                        ) : (
                          <ArrowDownRight className="h-3 w-3" />
                        )}
                        {Math.abs(dashboard.spendChange).toFixed(1)}% vs last period
                      </div>
                    )}
                  </div>
                  <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-blue-100 dark:bg-blue-900/30">
                    <DollarSign className="h-5 w-5 text-blue-600 dark:text-blue-400" />
                  </div>
                </div>
              </CardContent>
            </Card>
            <Card>
              <CardContent className="p-4">
                <div className="flex items-center justify-between">
                  <div>
                    <p className="text-sm text-muted-foreground">Revenue</p>
                    <p className="text-2xl font-bold">
                      {formatCurrency(dashboard?.totalRevenue || 0)}
                    </p>
                    {dashboard?.revenueChange !== undefined && (
                      <div className={`flex items-center gap-1 text-xs mt-1 ${dashboard.revenueChange >= 0 ? 'text-green-500' : 'text-red-500'}`}>
                        {dashboard.revenueChange >= 0 ? (
                          <ArrowUpRight className="h-3 w-3" />
                        ) : (
                          <ArrowDownRight className="h-3 w-3" />
                        )}
                        {Math.abs(dashboard.revenueChange).toFixed(1)}% vs last period
                      </div>
                    )}
                  </div>
                  <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-green-100 dark:bg-green-900/30">
                    <TrendingUp className="h-5 w-5 text-green-600 dark:text-green-400" />
                  </div>
                </div>
              </CardContent>
            </Card>
            <Card>
              <CardContent className="p-4">
                <div className="flex items-center justify-between">
                  <div>
                    <p className="text-sm text-muted-foreground">ROAS</p>
                    <p className="text-2xl font-bold">
                      {(dashboard?.overallRoas || 0).toFixed(2)}x
                    </p>
                    {dashboard?.roasChange !== undefined && (
                      <div className={`flex items-center gap-1 text-xs mt-1 ${dashboard.roasChange >= 0 ? 'text-green-500' : 'text-red-500'}`}>
                        {dashboard.roasChange >= 0 ? (
                          <ArrowUpRight className="h-3 w-3" />
                        ) : (
                          <ArrowDownRight className="h-3 w-3" />
                        )}
                        {Math.abs(dashboard.roasChange).toFixed(1)}% vs last period
                      </div>
                    )}
                  </div>
                  <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-purple-100 dark:bg-purple-900/30">
                    <Target className="h-5 w-5 text-purple-600 dark:text-purple-400" />
                  </div>
                </div>
              </CardContent>
            </Card>
            <Card>
              <CardContent className="p-4">
                <div className="flex items-center justify-between">
                  <div>
                    <p className="text-sm text-muted-foreground">Conversions</p>
                    <p className="text-2xl font-bold">
                      {formatNumber(dashboard?.totalConversions || 0)}
                    </p>
                    {dashboard?.conversionsChange !== undefined && (
                      <div className={`flex items-center gap-1 text-xs mt-1 ${dashboard.conversionsChange >= 0 ? 'text-green-500' : 'text-red-500'}`}>
                        {dashboard.conversionsChange >= 0 ? (
                          <ArrowUpRight className="h-3 w-3" />
                        ) : (
                          <ArrowDownRight className="h-3 w-3" />
                        )}
                        {Math.abs(dashboard.conversionsChange).toFixed(1)}% vs last period
                      </div>
                    )}
                  </div>
                  <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-orange-100 dark:bg-orange-900/30">
                    <ShoppingCart className="h-5 w-5 text-orange-600 dark:text-orange-400" />
                  </div>
                </div>
              </CardContent>
            </Card>
          </>
        )}
      </motion.div>

      {/* Quick Actions */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.1 }}
        className="grid gap-4 md:grid-cols-4"
      >
        {quickActions.map((action, index) => (
          <motion.div
            key={action.id}
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: 0.1 + index * 0.05 }}
          >
            <Card
              className={`cursor-pointer hover:shadow-lg transition-all duration-300 ${action.bgColor} border-0 group relative overflow-hidden`}
              onClick={() => router.push(action.href)}
            >
              {action.recommended && (
                <div className="absolute top-2 right-2">
                  <Badge className="bg-gradient-to-r from-blue-500 to-indigo-500 text-white border-0">
                    <Sparkles className="h-3 w-3 mr-1" />
                    Recommended
                  </Badge>
                </div>
              )}
              <CardContent className="p-5">
                <div className={`flex h-12 w-12 items-center justify-center rounded-xl bg-gradient-to-br ${action.color} mb-3 shadow-lg shadow-black/10`}>
                  <action.icon className="h-6 w-6 text-white" />
                </div>
                <h3 className="font-semibold text-lg mb-1">{action.title}</h3>
                <p className="text-sm text-muted-foreground">{action.description}</p>
                <div className="flex items-center mt-3 text-sm font-medium text-primary opacity-0 group-hover:opacity-100 transition-opacity">
                  Get started
                  <ArrowRight className="h-4 w-4 ml-1 group-hover:translate-x-1 transition-transform" />
                </div>
              </CardContent>
            </Card>
          </motion.div>
        ))}
      </motion.div>

      {/* Active Campaigns & Performance */}
      <div className="grid gap-6 lg:grid-cols-3">
        {/* Active Campaigns */}
        <motion.div
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.2 }}
          className="lg:col-span-2"
        >
          <Card>
            <CardHeader className="flex flex-row items-center justify-between">
              <div>
                <CardTitle className="flex items-center gap-2">
                  <Megaphone className="h-5 w-5" />
                  Active Campaigns
                </CardTitle>
                <CardDescription>Your running ad campaigns</CardDescription>
              </div>
              <Button variant="outline" size="sm" onClick={() => router.push('/ads/campaigns')}>
                View All
              </Button>
            </CardHeader>
            <CardContent>
              {campaignsLoading ? (
                <div className="space-y-4">
                  {Array.from({ length: 3 }).map((_, i) => (
                    <div key={i} className="flex items-center gap-4">
                      <Skeleton className="h-10 w-10 rounded-lg" />
                      <div className="flex-1 space-y-2">
                        <Skeleton className="h-4 w-48" />
                        <Skeleton className="h-3 w-24" />
                      </div>
                      <Skeleton className="h-6 w-20" />
                    </div>
                  ))}
                </div>
              ) : campaigns.length > 0 ? (
                <div className="space-y-4">
                  {campaigns.map((campaign) => (
                    <div
                      key={campaign.id}
                      className="flex items-center gap-4 p-3 rounded-lg hover:bg-muted/50 cursor-pointer transition-colors"
                      onClick={() => router.push(`/ads/campaigns/${campaign.id}`)}
                    >
                      <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-muted">
                        <Megaphone className="h-5 w-5 text-muted-foreground" />
                      </div>
                      <div className="flex-1 min-w-0">
                        <div className="flex items-center gap-2">
                          <h4 className="font-medium truncate">{campaign.name}</h4>
                          <Badge className={statusColors[campaign.status] || statusColors.DRAFT}>
                            {campaign.status.replace('_', ' ')}
                          </Badge>
                        </div>
                        <div className="flex items-center gap-4 mt-1 text-sm text-muted-foreground">
                          <span className="flex items-center gap-1">
                            <Eye className="h-3 w-3" />
                            {formatNumber(campaign.impressions)}
                          </span>
                          <span className="flex items-center gap-1">
                            <MousePointerClick className="h-3 w-3" />
                            {formatNumber(campaign.clicks)}
                          </span>
                          <span className="flex items-center gap-1">
                            <ShoppingCart className="h-3 w-3" />
                            {campaign.conversions}
                          </span>
                        </div>
                      </div>
                      <div className="text-right">
                        <p className="font-semibold">{formatCurrency(campaign.spend)}</p>
                        <p className="text-xs text-muted-foreground">
                          {campaign.roas.toFixed(2)}x ROAS
                        </p>
                      </div>
                    </div>
                  ))}
                </div>
              ) : (
                <div className="text-center py-8">
                  <Megaphone className="h-12 w-12 text-muted-foreground mx-auto mb-3" />
                  <p className="text-muted-foreground mb-4">No active campaigns</p>
                  <Button onClick={() => router.push('/ads/campaigns/new')}>
                    <Plus className="h-4 w-4 mr-2" />
                    Create Your First Campaign
                  </Button>
                </div>
              )}
            </CardContent>
          </Card>
        </motion.div>

        {/* Performance by Platform */}
        <motion.div
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.3 }}
        >
          <Card>
            <CardHeader>
              <CardTitle className="flex items-center gap-2">
                <PieChart className="h-5 w-5" />
                By Platform
              </CardTitle>
              <CardDescription>Spend distribution</CardDescription>
            </CardHeader>
            <CardContent>
              {dashboardLoading ? (
                <div className="space-y-4">
                  {Array.from({ length: 4 }).map((_, i) => (
                    <div key={i} className="flex items-center justify-between">
                      <Skeleton className="h-4 w-24" />
                      <Skeleton className="h-6 w-16" />
                    </div>
                  ))}
                </div>
              ) : dashboard?.byPlatform && dashboard.byPlatform.length > 0 ? (
                <div className="space-y-4">
                  {dashboard.byPlatform.map((platform) => (
                    <div key={platform.platform} className="space-y-2">
                      <div className="flex items-center justify-between">
                        <div className="flex items-center gap-2">
                          <span className="text-sm font-medium">
                            {platform.platform.replace('_', ' ')}
                          </span>
                        </div>
                        <span className="text-sm font-semibold">
                          {formatCurrency(platform.spend)}
                        </span>
                      </div>
                      <div className="h-2 rounded-full bg-muted overflow-hidden">
                        <div
                          className="h-full bg-gradient-to-r from-blue-500 to-indigo-500 rounded-full transition-all duration-500"
                          style={{ width: `${platform.percentage}%` }}
                        />
                      </div>
                      <div className="flex items-center justify-between text-xs text-muted-foreground">
                        <span>{platform.campaignCount} campaigns</span>
                        <span>{platform.roas.toFixed(2)}x ROAS</span>
                      </div>
                    </div>
                  ))}
                </div>
              ) : (
                <div className="text-center py-6">
                  <PieChart className="h-8 w-8 text-muted-foreground mx-auto mb-2" />
                  <p className="text-sm text-muted-foreground">No platform data yet</p>
                </div>
              )}
            </CardContent>
          </Card>
        </motion.div>
      </div>

      {/* Bottom Actions */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.4 }}
        className="grid gap-4 md:grid-cols-3"
      >
        <Card
          className="cursor-pointer hover:shadow-md transition-all group"
          onClick={() => router.push('/ads/analytics')}
        >
          <CardContent className="p-4 flex items-center gap-4">
            <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-indigo-100 dark:bg-indigo-900/30">
              <BarChart3 className="h-5 w-5 text-indigo-600 dark:text-indigo-400" />
            </div>
            <div className="flex-1">
              <h4 className="font-medium group-hover:text-primary transition-colors">
                Ad Analytics
              </h4>
              <p className="text-sm text-muted-foreground">
                Deep dive into performance metrics
              </p>
            </div>
            <ArrowRight className="h-4 w-4 text-muted-foreground group-hover:translate-x-1 transition-transform" />
          </CardContent>
        </Card>

        <Card
          className="cursor-pointer hover:shadow-md transition-all group"
          onClick={() => router.push('/ads/competitors')}
        >
          <CardContent className="p-4 flex items-center gap-4">
            <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-rose-100 dark:bg-rose-900/30">
              <Eye className="h-5 w-5 text-rose-600 dark:text-rose-400" />
            </div>
            <div className="flex-1">
              <h4 className="font-medium group-hover:text-primary transition-colors">
                Competitor Ads
              </h4>
              <p className="text-sm text-muted-foreground">
                Spy on competitor ad strategies
              </p>
            </div>
            <ArrowRight className="h-4 w-4 text-muted-foreground group-hover:translate-x-1 transition-transform" />
          </CardContent>
        </Card>

        <Card
          className="cursor-pointer hover:shadow-md transition-all group"
          onClick={() => router.push('/ads/settings')}
        >
          <CardContent className="p-4 flex items-center gap-4">
            <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-gray-100 dark:bg-gray-800">
              <Settings className="h-5 w-5 text-gray-600 dark:text-gray-400" />
            </div>
            <div className="flex-1">
              <h4 className="font-medium group-hover:text-primary transition-colors">
                Settings
              </h4>
              <p className="text-sm text-muted-foreground">
                Platform connections & AI providers
              </p>
            </div>
            <ArrowRight className="h-4 w-4 text-muted-foreground group-hover:translate-x-1 transition-transform" />
          </CardContent>
        </Card>
      </motion.div>
    </PageLayout>
  );
}
