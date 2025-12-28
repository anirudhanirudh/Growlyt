'use client';

import * as React from 'react';
import { motion } from 'framer-motion';
import Link from 'next/link';
import {
  MapPin,
  Star,
  Building2,
  MessageSquare,
  Globe,
  FileText,
  TrendingUp,
  TrendingDown,
  ArrowRight,
  CheckCircle2,
  AlertCircle,
  Clock,
  RefreshCw,
  ExternalLink,
  Sparkles,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import { Progress } from '@/components/ui/progress';
import { Avatar, AvatarFallback, AvatarImage } from '@/components/ui/avatar';
import { Separator } from '@/components/ui/separator';
import {
  useLocalSeoDashboard,
  useGbpProfiles,
  useSyncGbpProfile,
} from '@/hooks/local-seo/useLocalSeo';
import { cn, formatNumber } from '@/lib/utils';
import type { RecentReview, GbpProfileSummary } from '@/types/local-seo';

export default function LocalSeoPage() {
  // TODO: Replace with actual org ID from auth context
  const orgId = 'demo-org';

  const { data: dashboard, isLoading: dashboardLoading } = useLocalSeoDashboard(orgId);
  const { data: profiles, isLoading: profilesLoading } = useGbpProfiles(orgId);
  const syncProfile = useSyncGbpProfile(orgId);

  const isLoading = dashboardLoading || profilesLoading;

  if (isLoading) {
    return <LocalSeoDashboardSkeleton />;
  }

  const overview = dashboard?.overview;
  const gbpProfile = dashboard?.gbpProfile;
  const reviewsSummary = dashboard?.reviewsSummary;
  const citationsSummary = dashboard?.citationsSummary;
  const localContent = dashboard?.localContent;

  return (
    <div className="flex-1 space-y-6 p-6">
      {/* Header */}
      <motion.div
        initial={{ opacity: 0, y: -10 }}
        animate={{ opacity: 1, y: 0 }}
        className="flex items-center justify-between"
      >
        <div>
          <div className="flex items-center gap-3 mb-2">
            <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-primary/10">
              <MapPin className="h-5 w-5 text-primary" />
            </div>
            <h1 className="text-2xl font-bold tracking-tight">Local SEO</h1>
          </div>
          <p className="text-muted-foreground">
            Manage your local presence, Google Business Profile, reviews, and citations
          </p>
        </div>
        <div className="flex items-center gap-3">
          {gbpProfile && (
            <Button
              variant="outline"
              onClick={() => syncProfile.mutate(gbpProfile.id)}
              disabled={syncProfile.isPending}
            >
              <RefreshCw className={cn("h-4 w-4 mr-2", syncProfile.isPending && "animate-spin")} />
              Sync GBP
            </Button>
          )}
          <Button asChild>
            <Link href="/local-seo/gbp">
              <Building2 className="h-4 w-4 mr-2" />
              Manage GBP
            </Link>
          </Button>
        </div>
      </motion.div>

      {/* Stats Overview */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.1 }}
        className="grid gap-4 md:grid-cols-2 lg:grid-cols-4"
      >
        <StatsCard
          title="GBP Optimization"
          value={`${overview?.gbpOptimizationScore ?? 0}%`}
          icon={Building2}
          description="Profile completeness"
          progress={overview?.gbpOptimizationScore}
          progressColor={getScoreColor(overview?.gbpOptimizationScore ?? 0)}
        />
        <StatsCard
          title="Average Rating"
          value={overview?.averageRating?.toFixed(1) ?? '0.0'}
          icon={Star}
          description={`${formatNumber(overview?.totalReviews ?? 0)} total reviews`}
          trend={overview?.reviewsThisMonth ?? 0}
          trendLabel="this month"
        />
        <StatsCard
          title="Citation Score"
          value={`${overview?.citationScore ?? 0}%`}
          icon={Globe}
          description="NAP consistency"
          progress={overview?.citationScore}
          progressColor={getScoreColor(overview?.citationScore ?? 0)}
        />
        <StatsCard
          title="Local Rankings"
          value={`${overview?.localRankings?.top3 ?? 0} / ${overview?.localRankings?.top10 ?? 0}`}
          icon={TrendingUp}
          description="Top 3 / Top 10 keywords"
        />
      </motion.div>

      {/* Main Content Grid */}
      <div className="grid gap-6 lg:grid-cols-3">
        {/* Left Column - GBP Status */}
        <motion.div
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.15 }}
          className="lg:col-span-2 space-y-6"
        >
          {/* GBP Profile Card */}
          <GbpStatusCard profile={gbpProfile} />

          {/* Recent Reviews */}
          <Card>
            <CardHeader className="flex flex-row items-center justify-between">
              <div>
                <CardTitle className="flex items-center gap-2">
                  <MessageSquare className="h-5 w-5" />
                  Recent Reviews
                </CardTitle>
                <CardDescription>
                  {reviewsSummary?.pendingResponses ?? 0} reviews need responses
                </CardDescription>
              </div>
              <Button variant="ghost" size="sm" asChild>
                <Link href="/local-seo/reviews">
                  View All
                  <ArrowRight className="h-4 w-4 ml-1" />
                </Link>
              </Button>
            </CardHeader>
            <CardContent>
              {reviewsSummary?.recentReviews && reviewsSummary.recentReviews.length > 0 ? (
                <div className="space-y-4">
                  {reviewsSummary.recentReviews.slice(0, 5).map((review, index) => (
                    <motion.div
                      key={review.id}
                      initial={{ opacity: 0, x: -10 }}
                      animate={{ opacity: 1, x: 0 }}
                      transition={{ delay: 0.2 + index * 0.05 }}
                    >
                      <ReviewItem review={review} />
                    </motion.div>
                  ))}
                </div>
              ) : (
                <EmptyState
                  icon={MessageSquare}
                  title="No reviews yet"
                  description="Reviews will appear here once they are synced"
                />
              )}
            </CardContent>
          </Card>
        </motion.div>

        {/* Right Column - Citations & Content */}
        <motion.div
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.2 }}
          className="space-y-6"
        >
          {/* Citation Summary */}
          <Card>
            <CardHeader className="flex flex-row items-center justify-between">
              <div>
                <CardTitle className="flex items-center gap-2">
                  <Globe className="h-5 w-5" />
                  Citations
                </CardTitle>
                <CardDescription>NAP consistency score</CardDescription>
              </div>
              <Button variant="ghost" size="sm" asChild>
                <Link href="/local-seo/citations">
                  Manage
                  <ArrowRight className="h-4 w-4 ml-1" />
                </Link>
              </Button>
            </CardHeader>
            <CardContent className="space-y-4">
              {/* NAP Score */}
              <div className="text-center py-4">
                <div className="inline-flex items-center justify-center h-24 w-24 rounded-full bg-gradient-to-br from-primary/20 to-primary/5 mb-3">
                  <span className="text-3xl font-bold text-primary">
                    {citationsSummary?.napScore ?? 0}%
                  </span>
                </div>
                <p className="text-sm text-muted-foreground">NAP Consistency</p>
              </div>

              <Separator />

              {/* Citation Stats */}
              <div className="grid grid-cols-2 gap-4">
                <div className="text-center p-3 rounded-lg bg-muted/50">
                  <p className="text-2xl font-semibold">{citationsSummary?.totalCitations ?? 0}</p>
                  <p className="text-xs text-muted-foreground">Total Citations</p>
                </div>
                <div className="text-center p-3 rounded-lg bg-muted/50">
                  <p className="text-2xl font-semibold text-green-600">
                    {citationsSummary?.consistentCitations ?? 0}
                  </p>
                  <p className="text-xs text-muted-foreground">Consistent</p>
                </div>
              </div>

              {citationsSummary?.issuesCitations && citationsSummary.issuesCitations > 0 ? (
                <div className="flex items-center gap-2 p-3 rounded-lg bg-amber-50 dark:bg-amber-950/20 text-amber-700 dark:text-amber-400">
                  <AlertCircle className="h-4 w-4" />
                  <span className="text-sm">
                    {citationsSummary.issuesCitations} citations have issues
                  </span>
                </div>
              ) : null}
            </CardContent>
          </Card>

          {/* Local Content Summary */}
          <Card>
            <CardHeader className="flex flex-row items-center justify-between">
              <div>
                <CardTitle className="flex items-center gap-2">
                  <FileText className="h-5 w-5" />
                  Location Pages
                </CardTitle>
                <CardDescription>Local landing pages</CardDescription>
              </div>
              <Button variant="ghost" size="sm" asChild>
                <Link href="/local-seo/locations">
                  Manage
                  <ArrowRight className="h-4 w-4 ml-1" />
                </Link>
              </Button>
            </CardHeader>
            <CardContent className="space-y-4">
              <div className="grid grid-cols-2 gap-4">
                <div className="text-center p-3 rounded-lg bg-muted/50">
                  <p className="text-2xl font-semibold">{localContent?.locationPages ?? 0}</p>
                  <p className="text-xs text-muted-foreground">Total Pages</p>
                </div>
                <div className="text-center p-3 rounded-lg bg-muted/50">
                  <p className="text-2xl font-semibold text-green-600">
                    {localContent?.publishedPages ?? 0}
                  </p>
                  <p className="text-xs text-muted-foreground">Published</p>
                </div>
              </div>

              {localContent?.avgLocalTraffic !== undefined && localContent.avgLocalTraffic > 0 && (
                <div className="flex items-center gap-2 p-3 rounded-lg bg-green-50 dark:bg-green-950/20 text-green-700 dark:text-green-400">
                  <TrendingUp className="h-4 w-4" />
                  <span className="text-sm">
                    {formatNumber(localContent.avgLocalTraffic)} avg monthly traffic
                  </span>
                </div>
              )}

              <Button className="w-full" variant="outline" asChild>
                <Link href="/local-seo/locations">
                  <Sparkles className="h-4 w-4 mr-2" />
                  Create Location Page
                </Link>
              </Button>
            </CardContent>
          </Card>

          {/* Quick Actions */}
          <Card>
            <CardHeader>
              <CardTitle className="text-base">Quick Actions</CardTitle>
            </CardHeader>
            <CardContent className="space-y-2">
              <Button variant="outline" className="w-full justify-start" asChild>
                <Link href="/local-seo/reviews">
                  <MessageSquare className="h-4 w-4 mr-2" />
                  Respond to Reviews
                  {reviewsSummary?.pendingResponses ? (
                    <Badge variant="destructive" className="ml-auto">
                      {reviewsSummary.pendingResponses}
                    </Badge>
                  ) : null}
                </Link>
              </Button>
              <Button variant="outline" className="w-full justify-start" asChild>
                <Link href="/local-seo/citations">
                  <Globe className="h-4 w-4 mr-2" />
                  Run NAP Audit
                </Link>
              </Button>
              <Button variant="outline" className="w-full justify-start" asChild>
                <Link href="/local-seo/gbp">
                  <Building2 className="h-4 w-4 mr-2" />
                  Optimize GBP Profile
                </Link>
              </Button>
            </CardContent>
          </Card>
        </motion.div>
      </div>
    </div>
  );
}

// ============================================
// Sub-components
// ============================================

function getScoreColor(score: number): string {
  if (score >= 80) return 'bg-green-500';
  if (score >= 60) return 'bg-yellow-500';
  return 'bg-red-500';
}

interface StatsCardProps {
  title: string;
  value: string;
  icon: React.ComponentType<{ className?: string }>;
  description?: string;
  progress?: number;
  progressColor?: string;
  trend?: number;
  trendLabel?: string;
}

function StatsCard({
  title,
  value,
  icon: Icon,
  description,
  progress,
  progressColor,
  trend,
  trendLabel,
}: StatsCardProps) {
  return (
    <Card>
      <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
        <CardTitle className="text-sm font-medium">{title}</CardTitle>
        <Icon className="h-4 w-4 text-muted-foreground" />
      </CardHeader>
      <CardContent>
        <div className="text-2xl font-bold">{value}</div>
        {progress !== undefined && (
          <Progress
            value={progress}
            className={cn("h-1.5 mt-2", progressColor)}
          />
        )}
        {description && (
          <p className="text-xs text-muted-foreground mt-1">{description}</p>
        )}
        {trend !== undefined && (
          <div className="flex items-center gap-1 mt-1">
            <TrendingUp className="h-3 w-3 text-green-500" />
            <span className="text-xs text-green-500">+{trend}</span>
            {trendLabel && (
              <span className="text-xs text-muted-foreground">{trendLabel}</span>
            )}
          </div>
        )}
      </CardContent>
    </Card>
  );
}

interface GbpStatusCardProps {
  profile: GbpProfileSummary | null | undefined;
}

function GbpStatusCard({ profile }: GbpStatusCardProps) {
  if (!profile) {
    return (
      <Card>
        <CardContent className="py-12">
          <EmptyState
            icon={Building2}
            title="No Google Business Profile"
            description="Connect your Google Business Profile to manage your local presence"
            action={
              <Button asChild>
                <Link href="/local-seo/gbp">
                  Connect GBP
                  <ArrowRight className="h-4 w-4 ml-2" />
                </Link>
              </Button>
            }
          />
        </CardContent>
      </Card>
    );
  }

  return (
    <Card>
      <CardHeader className="flex flex-row items-center justify-between">
        <div>
          <CardTitle className="flex items-center gap-2">
            <Building2 className="h-5 w-5" />
            Google Business Profile
          </CardTitle>
          <CardDescription>{profile.businessName}</CardDescription>
        </div>
        <Button variant="ghost" size="sm" asChild>
          <Link href="/local-seo/gbp">
            Edit Profile
            <ArrowRight className="h-4 w-4 ml-1" />
          </Link>
        </Button>
      </CardHeader>
      <CardContent className="space-y-4">
        {/* Verification Status */}
        <div className="flex items-center gap-3">
          <Badge
            variant={profile.verificationStatus === 'verified' ? 'default' : 'secondary'}
            className={cn(
              profile.verificationStatus === 'verified' && 'bg-green-500 hover:bg-green-600',
              profile.verificationStatus === 'pending' && 'bg-yellow-500 hover:bg-yellow-600',
              profile.verificationStatus === 'suspended' && 'bg-red-500 hover:bg-red-600'
            )}
          >
            {profile.verificationStatus === 'verified' && <CheckCircle2 className="h-3 w-3 mr-1" />}
            {profile.verificationStatus === 'pending' && <Clock className="h-3 w-3 mr-1" />}
            {profile.verificationStatus === 'suspended' && <AlertCircle className="h-3 w-3 mr-1" />}
            {profile.verificationStatus.charAt(0).toUpperCase() + profile.verificationStatus.slice(1)}
          </Badge>
          {profile.lastSynced && (
            <span className="text-xs text-muted-foreground">
              Last synced: {new Date(profile.lastSynced).toLocaleDateString()}
            </span>
          )}
        </div>

        {/* Optimization Score */}
        <div className="space-y-2">
          <div className="flex items-center justify-between text-sm">
            <span>Optimization Score</span>
            <span className="font-medium">{profile.optimizationScore}%</span>
          </div>
          <Progress
            value={profile.optimizationScore}
            className={cn("h-2", getScoreColor(profile.optimizationScore))}
          />
        </div>

        {/* Issues */}
        {profile.issues && profile.issues.length > 0 && (
          <div className="space-y-2">
            <p className="text-sm font-medium">Issues to Fix</p>
            <div className="space-y-1">
              {profile.issues.slice(0, 3).map((issue, index) => (
                <div
                  key={index}
                  className="flex items-center gap-2 text-sm text-amber-600 dark:text-amber-400"
                >
                  <AlertCircle className="h-3 w-3 flex-shrink-0" />
                  <span>{issue}</span>
                </div>
              ))}
              {profile.issues.length > 3 && (
                <Button variant="link" size="sm" className="p-0 h-auto" asChild>
                  <Link href="/local-seo/gbp">
                    +{profile.issues.length - 3} more issues
                  </Link>
                </Button>
              )}
            </div>
          </div>
        )}
      </CardContent>
    </Card>
  );
}

interface ReviewItemProps {
  review: RecentReview;
}

function ReviewItem({ review }: ReviewItemProps) {
  return (
    <div className="flex items-start gap-3 p-3 rounded-lg border bg-card hover:bg-accent/50 transition-colors">
      <Avatar className="h-9 w-9">
        <AvatarFallback>{review.reviewerName.charAt(0).toUpperCase()}</AvatarFallback>
      </Avatar>
      <div className="flex-1 min-w-0">
        <div className="flex items-center gap-2">
          <span className="font-medium text-sm">{review.reviewerName}</span>
          <div className="flex items-center">
            {Array.from({ length: 5 }).map((_, i) => (
              <Star
                key={i}
                className={cn(
                  "h-3 w-3",
                  i < review.rating
                    ? "text-yellow-400 fill-yellow-400"
                    : "text-muted-foreground"
                )}
              />
            ))}
          </div>
          <Badge variant="outline" className="text-xs capitalize">
            {review.platform}
          </Badge>
        </div>
        <p className="text-sm text-muted-foreground line-clamp-2 mt-1">
          {review.excerpt}
        </p>
        <div className="flex items-center gap-2 mt-2">
          <span className="text-xs text-muted-foreground">
            {new Date(review.date).toLocaleDateString()}
          </span>
          {review.status === 'new' && (
            <Badge variant="destructive" className="text-xs">
              Needs Response
            </Badge>
          )}
          {review.status === 'responded' && (
            <Badge variant="secondary" className="text-xs">
              Responded
            </Badge>
          )}
        </div>
      </div>
    </div>
  );
}

interface EmptyStateProps {
  icon: React.ComponentType<{ className?: string }>;
  title: string;
  description: string;
  action?: React.ReactNode;
}

function EmptyState({ icon: Icon, title, description, action }: EmptyStateProps) {
  return (
    <div className="flex flex-col items-center justify-center text-center py-8">
      <div className="h-12 w-12 rounded-full bg-muted flex items-center justify-center mb-4">
        <Icon className="h-6 w-6 text-muted-foreground" />
      </div>
      <h3 className="text-lg font-semibold mb-1">{title}</h3>
      <p className="text-sm text-muted-foreground mb-4 max-w-sm">{description}</p>
      {action}
    </div>
  );
}

function LocalSeoDashboardSkeleton() {
  return (
    <div className="flex-1 space-y-6 p-6">
      {/* Header */}
      <div className="flex items-center justify-between">
        <div>
          <div className="flex items-center gap-3 mb-2">
            <Skeleton className="h-10 w-10 rounded-lg" />
            <Skeleton className="h-8 w-32" />
          </div>
          <Skeleton className="h-4 w-64" />
        </div>
        <div className="flex items-center gap-3">
          <Skeleton className="h-9 w-28" />
          <Skeleton className="h-9 w-28" />
        </div>
      </div>

      {/* Stats */}
      <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-4">
        {Array.from({ length: 4 }).map((_, i) => (
          <Card key={i}>
            <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
              <Skeleton className="h-4 w-24" />
              <Skeleton className="h-4 w-4" />
            </CardHeader>
            <CardContent>
              <Skeleton className="h-8 w-20 mb-2" />
              <Skeleton className="h-1.5 w-full" />
              <Skeleton className="h-3 w-32 mt-1" />
            </CardContent>
          </Card>
        ))}
      </div>

      {/* Content Grid */}
      <div className="grid gap-6 lg:grid-cols-3">
        <div className="lg:col-span-2 space-y-6">
          <Card>
            <CardHeader>
              <Skeleton className="h-6 w-48" />
              <Skeleton className="h-4 w-32" />
            </CardHeader>
            <CardContent>
              <div className="space-y-4">
                {Array.from({ length: 4 }).map((_, i) => (
                  <Skeleton key={i} className="h-20 w-full" />
                ))}
              </div>
            </CardContent>
          </Card>
        </div>
        <div className="space-y-6">
          <Card>
            <CardHeader>
              <Skeleton className="h-6 w-32" />
            </CardHeader>
            <CardContent>
              <Skeleton className="h-32 w-full" />
            </CardContent>
          </Card>
          <Card>
            <CardHeader>
              <Skeleton className="h-6 w-32" />
            </CardHeader>
            <CardContent>
              <Skeleton className="h-24 w-full" />
            </CardContent>
          </Card>
        </div>
      </div>
    </div>
  );
}
