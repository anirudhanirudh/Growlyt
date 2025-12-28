'use client';

import * as React from 'react';
import { useState } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import Link from 'next/link';
import {
  MessageSquare,
  ArrowLeft,
  Star,
  Filter,
  Search,
  TrendingUp,
  TrendingDown,
  AlertCircle,
  CheckCircle2,
  Clock,
  Flag,
  Heart,
  RefreshCw,
  Sparkles,
  Send,
  ThumbsUp,
  ThumbsDown,
  Minus,
  ExternalLink,
  MoreVertical,
  Eye,
  Copy,
  ChevronDown,
  BarChart3,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import { Progress } from '@/components/ui/progress';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { Separator } from '@/components/ui/separator';
import { Avatar, AvatarFallback, AvatarImage } from '@/components/ui/avatar';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Textarea } from '@/components/ui/textarea';
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from '@/components/ui/dialog';
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from '@/components/ui/dropdown-menu';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import {
  useReviews,
  useReviewAnalytics,
  useReviewsNeedsAttention,
  useGenerateReviewResponse,
  useRespondToReview,
  useMarkReviewAsRead,
  useToggleFeaturedReview,
  useFlagReview,
} from '@/hooks/local-seo/useLocalSeo';
import { cn, formatNumber } from '@/lib/utils';
import type {
  Review,
  ReviewSentiment,
  ReviewStatus,
  ResponseTone,
  ReviewPlatform,
} from '@/types/local-seo';

const SENTIMENT_ICONS = {
  positive: ThumbsUp,
  neutral: Minus,
  negative: ThumbsDown,
};

const PLATFORM_COLORS: Record<string, string> = {
  google: 'bg-blue-100 text-blue-700 dark:bg-blue-900/30 dark:text-blue-400',
  yelp: 'bg-red-100 text-red-700 dark:bg-red-900/30 dark:text-red-400',
  facebook: 'bg-indigo-100 text-indigo-700 dark:bg-indigo-900/30 dark:text-indigo-400',
  tripadvisor: 'bg-green-100 text-green-700 dark:bg-green-900/30 dark:text-green-400',
  trustpilot: 'bg-emerald-100 text-emerald-700 dark:bg-emerald-900/30 dark:text-emerald-400',
};

const TONE_OPTIONS: { value: ResponseTone; label: string }[] = [
  { value: 'professional', label: 'Professional' },
  { value: 'friendly', label: 'Friendly' },
  { value: 'apologetic', label: 'Apologetic' },
  { value: 'empathetic', label: 'Empathetic' },
];

export default function ReviewDashboardPage() {
  const orgId = 'demo-org';
  const [activeTab, setActiveTab] = useState('all');
  const [searchQuery, setSearchQuery] = useState('');
  const [platformFilter, setPlatformFilter] = useState<string>('');
  const [sentimentFilter, setSentimentFilter] = useState<string>('');
  const [statusFilter, setStatusFilter] = useState<string>('');
  const [selectedReview, setSelectedReview] = useState<Review | null>(null);

  const { data: reviewsData, isLoading: reviewsLoading } = useReviews(orgId, {
    platform: platformFilter || undefined,
    sentiment: sentimentFilter || undefined,
    status: statusFilter || undefined,
    page: 0,
    size: 20,
  });
  const { data: analytics, isLoading: analyticsLoading } = useReviewAnalytics(orgId);
  const { data: needsAttention } = useReviewsNeedsAttention(orgId);

  const reviews = reviewsData?.items ?? [];
  const summary = reviewsData?.summary;

  const isLoading = reviewsLoading || analyticsLoading;

  if (isLoading) {
    return <ReviewDashboardSkeleton />;
  }

  return (
    <div className="flex-1 space-y-6 p-6">
      {/* Header */}
      <motion.div
        initial={{ opacity: 0, y: -10 }}
        animate={{ opacity: 1, y: 0 }}
        className="flex items-center justify-between"
      >
        <div className="flex items-center gap-4">
          <Button variant="ghost" size="icon" asChild>
            <Link href="/local-seo">
              <ArrowLeft className="h-4 w-4" />
            </Link>
          </Button>
          <div>
            <h1 className="text-2xl font-bold tracking-tight flex items-center gap-2">
              <MessageSquare className="h-6 w-6" />
              Review Management
            </h1>
            <p className="text-muted-foreground">
              Monitor and respond to customer reviews across platforms
            </p>
          </div>
        </div>
        <div className="flex items-center gap-3">
          {needsAttention && needsAttention.length > 0 && (
            <Badge variant="destructive" className="px-3 py-1">
              <AlertCircle className="h-3 w-3 mr-1" />
              {needsAttention.length} need attention
            </Badge>
          )}
        </div>
      </motion.div>

      {/* Stats Cards */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.1 }}
        className="grid gap-4 md:grid-cols-2 lg:grid-cols-5"
      >
        <StatsCard
          title="Average Rating"
          value={analytics?.overview?.averageRating?.toFixed(1) ?? '0.0'}
          icon={Star}
          trend={analytics?.overview?.ratingTrend}
        />
        <StatsCard
          title="Total Reviews"
          value={formatNumber(analytics?.overview?.totalReviews ?? 0)}
          icon={MessageSquare}
          subtitle={`+${analytics?.overview?.reviewsThisMonth ?? 0} this month`}
        />
        <StatsCard
          title="Response Rate"
          value={`${analytics?.overview?.responseRate ?? 0}%`}
          icon={CheckCircle2}
        />
        <StatsCard
          title="Avg Response Time"
          value={analytics?.overview?.avgResponseTime ?? 'N/A'}
          icon={Clock}
        />
        <StatsCard
          title="Pending Responses"
          value={summary?.pendingResponses ?? 0}
          icon={AlertCircle}
          highlight={Boolean(summary?.pendingResponses && summary.pendingResponses > 0)}
        />
      </motion.div>

      {/* Tabs */}
      <Tabs value={activeTab} onValueChange={setActiveTab}>
        <TabsList>
          <TabsTrigger value="all">All Reviews</TabsTrigger>
          <TabsTrigger value="needs-response">
            Needs Response
            {summary?.pendingResponses ? (
              <Badge variant="destructive" className="ml-2 h-5 px-1.5">
                {summary.pendingResponses}
              </Badge>
            ) : null}
          </TabsTrigger>
          <TabsTrigger value="analytics">Analytics</TabsTrigger>
        </TabsList>

        {/* All Reviews Tab */}
        <TabsContent value="all" className="space-y-6 mt-6">
          {/* Filters */}
          <motion.div
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            className="flex flex-wrap items-center gap-4"
          >
            <div className="relative flex-1 max-w-md">
              <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
              <Input
                placeholder="Search reviews..."
                value={searchQuery}
                onChange={(e) => setSearchQuery(e.target.value)}
                className="pl-9"
              />
            </div>
            <Select value={platformFilter || 'all'} onValueChange={(v) => setPlatformFilter(v === 'all' ? '' : v)}>
              <SelectTrigger className="w-[140px]">
                <SelectValue placeholder="Platform" />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="all">All Platforms</SelectItem>
                <SelectItem value="google">Google</SelectItem>
                <SelectItem value="yelp">Yelp</SelectItem>
                <SelectItem value="facebook">Facebook</SelectItem>
                <SelectItem value="tripadvisor">TripAdvisor</SelectItem>
                <SelectItem value="trustpilot">Trustpilot</SelectItem>
              </SelectContent>
            </Select>
            <Select value={sentimentFilter || 'all'} onValueChange={(v) => setSentimentFilter(v === 'all' ? '' : v)}>
              <SelectTrigger className="w-[140px]">
                <SelectValue placeholder="Sentiment" />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="all">All Sentiments</SelectItem>
                <SelectItem value="positive">Positive</SelectItem>
                <SelectItem value="neutral">Neutral</SelectItem>
                <SelectItem value="negative">Negative</SelectItem>
              </SelectContent>
            </Select>
            <Select value={statusFilter || 'all'} onValueChange={(v) => setStatusFilter(v === 'all' ? '' : v)}>
              <SelectTrigger className="w-[140px]">
                <SelectValue placeholder="Status" />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="all">All Status</SelectItem>
                <SelectItem value="new">New</SelectItem>
                <SelectItem value="read">Read</SelectItem>
                <SelectItem value="responded">Responded</SelectItem>
                <SelectItem value="ignored">Ignored</SelectItem>
              </SelectContent>
            </Select>
          </motion.div>

          {/* Reviews List */}
          <motion.div
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: 0.15 }}
          >
            <Card>
              <CardContent className="p-0">
                {reviews.length === 0 ? (
                  <EmptyState
                    icon={MessageSquare}
                    title="No reviews found"
                    description="Reviews will appear here once they are synced from your platforms"
                  />
                ) : (
                  <div className="divide-y">
                    <AnimatePresence mode="popLayout">
                      {reviews.map((review, index) => (
                        <motion.div
                          key={review.id}
                          initial={{ opacity: 0, y: 10 }}
                          animate={{ opacity: 1, y: 0 }}
                          exit={{ opacity: 0, x: -10 }}
                          transition={{ delay: index * 0.03 }}
                        >
                          <ReviewListItem
                            review={review}
                            onClick={() => setSelectedReview(review)}
                          />
                        </motion.div>
                      ))}
                    </AnimatePresence>
                  </div>
                )}
              </CardContent>
            </Card>
          </motion.div>
        </TabsContent>

        {/* Needs Response Tab */}
        <TabsContent value="needs-response" className="space-y-6 mt-6">
          <Card>
            <CardHeader>
              <CardTitle>Reviews Needing Response</CardTitle>
              <CardDescription>
                These reviews need your attention. Respond quickly to maintain good customer relations.
              </CardDescription>
            </CardHeader>
            <CardContent>
              {needsAttention && needsAttention.length > 0 ? (
                <div className="space-y-4">
                  {needsAttention.map((review, index) => (
                    <motion.div
                      key={review.id}
                      initial={{ opacity: 0, x: -10 }}
                      animate={{ opacity: 1, x: 0 }}
                      transition={{ delay: index * 0.05 }}
                    >
                      <ReviewListItem
                        review={review}
                        onClick={() => setSelectedReview(review)}
                        showUrgency
                      />
                    </motion.div>
                  ))}
                </div>
              ) : (
                <EmptyState
                  icon={CheckCircle2}
                  title="All caught up!"
                  description="No reviews need your response right now"
                />
              )}
            </CardContent>
          </Card>
        </TabsContent>

        {/* Analytics Tab */}
        <TabsContent value="analytics" className="space-y-6 mt-6">
          <AnalyticsSection analytics={analytics} />
        </TabsContent>
      </Tabs>

      {/* Review Response Modal */}
      <ReviewResponseModal
        review={selectedReview}
        open={!!selectedReview}
        onClose={() => setSelectedReview(null)}
        orgId={orgId}
      />
    </div>
  );
}

// ============================================
// Sub-components
// ============================================

interface StatsCardProps {
  title: string;
  value: string | number;
  icon: React.ComponentType<{ className?: string }>;
  subtitle?: string;
  trend?: string;
  highlight?: boolean;
}

function StatsCard({ title, value, icon: Icon, subtitle, trend, highlight }: StatsCardProps) {
  const isPositiveTrend = trend === 'up' || trend === 'stable';

  return (
    <Card className={cn(highlight && 'border-destructive bg-destructive/5')}>
      <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
        <CardTitle className="text-sm font-medium">{title}</CardTitle>
        <Icon className={cn("h-4 w-4 text-muted-foreground", highlight && "text-destructive")} />
      </CardHeader>
      <CardContent>
        <div className="text-2xl font-bold">{value}</div>
        {subtitle && <p className="text-xs text-muted-foreground mt-1">{subtitle}</p>}
        {trend && (
          <div className={cn(
            "flex items-center gap-1 text-xs mt-1",
            isPositiveTrend ? "text-green-600" : "text-red-600"
          )}>
            {isPositiveTrend ? (
              <TrendingUp className="h-3 w-3" />
            ) : (
              <TrendingDown className="h-3 w-3" />
            )}
            <span className="capitalize">{trend}</span>
          </div>
        )}
      </CardContent>
    </Card>
  );
}

interface ReviewListItemProps {
  review: Review;
  onClick: () => void;
  showUrgency?: boolean;
}

function ReviewListItem({ review, onClick, showUrgency }: ReviewListItemProps) {
  const SentimentIcon = SENTIMENT_ICONS[review.sentiment as ReviewSentiment] || Minus;

  return (
    <div
      className={cn(
        "p-4 hover:bg-accent/50 transition-colors cursor-pointer",
        review.status === 'new' && "bg-primary/5"
      )}
      onClick={onClick}
    >
      <div className="flex items-start gap-4">
        {/* Avatar */}
        <Avatar className="h-10 w-10 flex-shrink-0">
          <AvatarImage src={review.reviewerAvatarUrl ?? undefined} />
          <AvatarFallback>
            {review.reviewerName.charAt(0).toUpperCase()}
          </AvatarFallback>
        </Avatar>

        {/* Content */}
        <div className="flex-1 min-w-0">
          <div className="flex items-center flex-wrap gap-2 mb-1">
            <span className="font-medium">{review.reviewerName}</span>
            <div className="flex items-center">
              {Array.from({ length: 5 }).map((_, i) => (
                <Star
                  key={i}
                  className={cn(
                    "h-3.5 w-3.5",
                    i < review.rating
                      ? "text-yellow-400 fill-yellow-400"
                      : "text-muted-foreground"
                  )}
                />
              ))}
            </div>
            <Badge
              variant="outline"
              className={cn("text-xs capitalize", PLATFORM_COLORS[review.platform] || '')}
            >
              {review.platform}
            </Badge>
            {review.sentiment && (
              <Badge
                variant="outline"
                className={cn(
                  "text-xs",
                  review.sentiment === 'positive' && "text-green-600 border-green-200",
                  review.sentiment === 'neutral' && "text-gray-600 border-gray-200",
                  review.sentiment === 'negative' && "text-red-600 border-red-200"
                )}
              >
                <SentimentIcon className="h-3 w-3 mr-1" />
                {review.sentiment}
              </Badge>
            )}
            {review.isFeatured && (
              <Badge variant="secondary" className="text-xs">
                <Heart className="h-3 w-3 mr-1 fill-current" />
                Featured
              </Badge>
            )}
          </div>

          <p className="text-sm text-muted-foreground line-clamp-2">
            {review.reviewText || 'No review text'}
          </p>

          <div className="flex items-center gap-4 mt-2 text-xs text-muted-foreground">
            <span>{new Date(review.reviewDate).toLocaleDateString()}</span>
            {review.hasResponse ? (
              <span className="flex items-center gap-1 text-green-600">
                <CheckCircle2 className="h-3 w-3" />
                Responded
              </span>
            ) : showUrgency ? (
              <span className="flex items-center gap-1 text-amber-600">
                <AlertCircle className="h-3 w-3" />
                {review.attentionReason || 'Needs response'}
              </span>
            ) : review.status === 'new' ? (
              <Badge variant="destructive" className="text-xs h-5">
                New
              </Badge>
            ) : null}
          </div>

          {/* Keywords */}
          {review.keywords && review.keywords.length > 0 && (
            <div className="flex flex-wrap gap-1 mt-2">
              {review.keywords.slice(0, 5).map((keyword, i) => (
                <Badge key={i} variant="secondary" className="text-xs">
                  {keyword}
                </Badge>
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  );
}

interface ReviewResponseModalProps {
  review: Review | null;
  open: boolean;
  onClose: () => void;
  orgId: string;
}

function ReviewResponseModal({ review, open, onClose, orgId }: ReviewResponseModalProps) {
  const [responseText, setResponseText] = useState('');
  const [selectedTone, setSelectedTone] = useState<ResponseTone>('professional');
  const [isGenerating, setIsGenerating] = useState(false);

  const generateResponse = useGenerateReviewResponse(orgId);
  const respondToReview = useRespondToReview(orgId);
  const markAsRead = useMarkReviewAsRead(orgId);
  const toggleFeatured = useToggleFeaturedReview(orgId);
  const flagReview = useFlagReview(orgId);

  React.useEffect(() => {
    if (review && review.status === 'new') {
      markAsRead.mutate(review.id);
    }
    if (review?.draftedResponse) {
      setResponseText(review.draftedResponse);
    } else if (review?.responseText) {
      setResponseText(review.responseText);
    } else {
      setResponseText('');
    }
  }, [review]);

  if (!review) return null;

  const handleGenerate = async () => {
    setIsGenerating(true);
    generateResponse.mutate(
      { reviewId: review.id, data: { tone: selectedTone, includeCallToAction: true, mentionSpecifics: true } },
      {
        onSuccess: (data) => {
          setResponseText(data.suggestedResponse);
          setIsGenerating(false);
        },
        onError: () => {
          setIsGenerating(false);
        },
      }
    );
  };

  const handleRespond = () => {
    respondToReview.mutate(
      { reviewId: review.id, data: { responseText, publishImmediately: true } },
      {
        onSuccess: () => {
          onClose();
        },
      }
    );
  };

  const SentimentIcon = SENTIMENT_ICONS[review.sentiment as ReviewSentiment] || Minus;

  return (
    <Dialog open={open} onOpenChange={onClose}>
      <DialogContent className="max-w-2xl max-h-[90vh] overflow-y-auto">
        <DialogHeader>
          <DialogTitle className="flex items-center gap-2">
            Respond to Review
            {review.isFlagged && (
              <Badge variant="destructive">
                <Flag className="h-3 w-3 mr-1" />
                Flagged
              </Badge>
            )}
          </DialogTitle>
          <DialogDescription>
            Respond professionally to maintain your reputation
          </DialogDescription>
        </DialogHeader>

        <div className="space-y-6">
          {/* Review Content */}
          <div className="p-4 rounded-lg border bg-muted/30">
            <div className="flex items-start gap-4">
              <Avatar className="h-12 w-12">
                <AvatarImage src={review.reviewerAvatarUrl ?? undefined} />
                <AvatarFallback>
                  {review.reviewerName.charAt(0).toUpperCase()}
                </AvatarFallback>
              </Avatar>
              <div className="flex-1">
                <div className="flex items-center flex-wrap gap-2 mb-2">
                  <span className="font-semibold">{review.reviewerName}</span>
                  <div className="flex items-center">
                    {Array.from({ length: 5 }).map((_, i) => (
                      <Star
                        key={i}
                        className={cn(
                          "h-4 w-4",
                          i < review.rating
                            ? "text-yellow-400 fill-yellow-400"
                            : "text-muted-foreground"
                        )}
                      />
                    ))}
                  </div>
                  <Badge
                    variant="outline"
                    className={cn("capitalize", PLATFORM_COLORS[review.platform] || '')}
                  >
                    {review.platform}
                  </Badge>
                </div>
                <p className="text-sm">{review.reviewText || 'No review text provided.'}</p>
                <div className="flex items-center gap-4 mt-3 text-xs text-muted-foreground">
                  <span>{new Date(review.reviewDate).toLocaleDateString()}</span>
                  {review.sentiment && (
                    <span className={cn(
                      "flex items-center gap-1",
                      review.sentiment === 'positive' && "text-green-600",
                      review.sentiment === 'negative' && "text-red-600"
                    )}>
                      <SentimentIcon className="h-3 w-3" />
                      {review.sentiment}
                    </span>
                  )}
                </div>
              </div>
            </div>
          </div>

          {/* Existing Response */}
          {review.hasResponse && review.responseText && (
            <div className="p-4 rounded-lg border border-green-200 bg-green-50 dark:bg-green-950/20">
              <div className="flex items-center gap-2 mb-2">
                <CheckCircle2 className="h-4 w-4 text-green-600" />
                <span className="text-sm font-medium text-green-700 dark:text-green-400">
                  Previous Response
                </span>
                {review.responseDate && (
                  <span className="text-xs text-muted-foreground">
                    {new Date(review.responseDate).toLocaleDateString()}
                  </span>
                )}
              </div>
              <p className="text-sm text-muted-foreground">{review.responseText}</p>
            </div>
          )}

          <Separator />

          {/* AI Generation */}
          <div className="space-y-4">
            <div className="flex items-center justify-between">
              <Label>Generate Response with AI</Label>
              <Select value={selectedTone} onValueChange={(v) => setSelectedTone(v as ResponseTone)}>
                <SelectTrigger className="w-[140px]">
                  <SelectValue />
                </SelectTrigger>
                <SelectContent>
                  {TONE_OPTIONS.map((tone) => (
                    <SelectItem key={tone.value} value={tone.value}>
                      {tone.label}
                    </SelectItem>
                  ))}
                </SelectContent>
              </Select>
            </div>
            <Button
              variant="outline"
              onClick={handleGenerate}
              disabled={isGenerating}
              className="w-full"
            >
              {isGenerating ? (
                <>
                  <RefreshCw className="h-4 w-4 mr-2 animate-spin" />
                  Generating...
                </>
              ) : (
                <>
                  <Sparkles className="h-4 w-4 mr-2" />
                  Generate AI Response
                </>
              )}
            </Button>
          </div>

          {/* Response Input */}
          <div className="space-y-2">
            <Label htmlFor="response">Your Response</Label>
            <Textarea
              id="response"
              value={responseText}
              onChange={(e) => setResponseText(e.target.value)}
              placeholder="Write your response here..."
              rows={5}
            />
            <p className="text-xs text-muted-foreground">
              {responseText.length} characters
            </p>
          </div>

          {/* Quick Actions */}
          <div className="flex items-center gap-2">
            <Button
              variant="outline"
              size="sm"
              onClick={() => toggleFeatured.mutate(review.id)}
            >
              <Heart className={cn("h-4 w-4 mr-1", review.isFeatured && "fill-current")} />
              {review.isFeatured ? 'Unfavorite' : 'Favorite'}
            </Button>
            <Button
              variant="outline"
              size="sm"
              onClick={() => navigator.clipboard.writeText(review.reviewText || '')}
            >
              <Copy className="h-4 w-4 mr-1" />
              Copy Review
            </Button>
            {review.reviewerProfileUrl && (
              <Button variant="outline" size="sm" asChild>
                <a href={review.reviewerProfileUrl} target="_blank" rel="noopener noreferrer">
                  <ExternalLink className="h-4 w-4 mr-1" />
                  View Profile
                </a>
              </Button>
            )}
          </div>
        </div>

        <DialogFooter className="gap-2">
          <Button variant="outline" onClick={onClose}>
            Cancel
          </Button>
          <Button
            onClick={handleRespond}
            disabled={!responseText || respondToReview.isPending}
          >
            {respondToReview.isPending ? (
              <>
                <RefreshCw className="h-4 w-4 mr-2 animate-spin" />
                Sending...
              </>
            ) : (
              <>
                <Send className="h-4 w-4 mr-2" />
                Send Response
              </>
            )}
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  );
}

interface AnalyticsSectionProps {
  analytics: ReturnType<typeof useReviewAnalytics>['data'];
}

function AnalyticsSection({ analytics }: AnalyticsSectionProps) {
  if (!analytics) {
    return (
      <Card>
        <CardContent className="py-12">
          <EmptyState
            icon={BarChart3}
            title="No analytics data"
            description="Analytics will be available once you have reviews"
          />
        </CardContent>
      </Card>
    );
  }

  return (
    <div className="space-y-6">
      {/* Rating Distribution */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
      >
        <Card>
          <CardHeader>
            <CardTitle>Rating Distribution</CardTitle>
            <CardDescription>Breakdown of ratings across all reviews</CardDescription>
          </CardHeader>
          <CardContent>
            <div className="space-y-3">
              {[5, 4, 3, 2, 1].map((rating) => {
                const count = analytics.ratingDistribution?.[rating] ?? 0;
                const total = Object.values(analytics.ratingDistribution || {}).reduce((a, b) => a + b, 0);
                const percentage = total > 0 ? (count / total) * 100 : 0;

                return (
                  <div key={rating} className="flex items-center gap-3">
                    <div className="flex items-center gap-1 w-16">
                      <span className="text-sm font-medium">{rating}</span>
                      <Star className="h-4 w-4 text-yellow-400 fill-yellow-400" />
                    </div>
                    <Progress value={percentage} className="flex-1" />
                    <span className="text-sm text-muted-foreground w-16 text-right">
                      {count} ({percentage.toFixed(0)}%)
                    </span>
                  </div>
                );
              })}
            </div>
          </CardContent>
        </Card>
      </motion.div>

      {/* Platform Breakdown */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.1 }}
      >
        <Card>
          <CardHeader>
            <CardTitle>Reviews by Platform</CardTitle>
            <CardDescription>Performance across different review platforms</CardDescription>
          </CardHeader>
          <CardContent>
            <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
              {analytics.byPlatform?.map((platform) => (
                <div
                  key={platform.platform}
                  className="p-4 rounded-lg border bg-card"
                >
                  <div className="flex items-center justify-between mb-2">
                    <Badge
                      variant="outline"
                      className={cn("capitalize", PLATFORM_COLORS[platform.platform] || '')}
                    >
                      {platform.platform}
                    </Badge>
                    {platform.trend && (
                      <span className={cn(
                        "text-xs",
                        platform.trend === 'up' ? "text-green-600" : "text-red-600"
                      )}>
                        {platform.trend === 'up' ? (
                          <TrendingUp className="h-3 w-3 inline" />
                        ) : (
                          <TrendingDown className="h-3 w-3 inline" />
                        )}
                      </span>
                    )}
                  </div>
                  <div className="flex items-baseline gap-2">
                    <span className="text-2xl font-bold">
                      {platform.averageRating?.toFixed(1) ?? 'N/A'}
                    </span>
                    <div className="flex items-center">
                      <Star className="h-4 w-4 text-yellow-400 fill-yellow-400" />
                    </div>
                  </div>
                  <p className="text-sm text-muted-foreground">
                    {platform.count} reviews
                  </p>
                </div>
              ))}
            </div>
          </CardContent>
        </Card>
      </motion.div>

      {/* Sentiment Trend */}
      {analytics.sentimentTrend && analytics.sentimentTrend.length > 0 && (
        <motion.div
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.2 }}
        >
          <Card>
            <CardHeader>
              <CardTitle>Sentiment Over Time</CardTitle>
              <CardDescription>Monthly breakdown of review sentiments</CardDescription>
            </CardHeader>
            <CardContent>
              <div className="space-y-4">
                {analytics.sentimentTrend.slice(-6).map((month) => (
                  <div key={month.month} className="space-y-2">
                    <div className="flex items-center justify-between text-sm">
                      <span className="font-medium">{month.month}</span>
                      <span className="text-muted-foreground">
                        {month.positive + month.neutral + month.negative} reviews
                      </span>
                    </div>
                    <div className="flex h-2 rounded-full overflow-hidden">
                      <div
                        className="bg-green-500"
                        style={{ width: `${(month.positive / (month.positive + month.neutral + month.negative)) * 100}%` }}
                      />
                      <div
                        className="bg-gray-400"
                        style={{ width: `${(month.neutral / (month.positive + month.neutral + month.negative)) * 100}%` }}
                      />
                      <div
                        className="bg-red-500"
                        style={{ width: `${(month.negative / (month.positive + month.neutral + month.negative)) * 100}%` }}
                      />
                    </div>
                  </div>
                ))}
              </div>
              <div className="flex items-center justify-center gap-6 mt-4 text-sm">
                <div className="flex items-center gap-2">
                  <div className="h-3 w-3 rounded-full bg-green-500" />
                  <span>Positive</span>
                </div>
                <div className="flex items-center gap-2">
                  <div className="h-3 w-3 rounded-full bg-gray-400" />
                  <span>Neutral</span>
                </div>
                <div className="flex items-center gap-2">
                  <div className="h-3 w-3 rounded-full bg-red-500" />
                  <span>Negative</span>
                </div>
              </div>
            </CardContent>
          </Card>
        </motion.div>
      )}

      {/* Top Keywords */}
      {analytics.topKeywords && analytics.topKeywords.length > 0 && (
        <motion.div
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.3 }}
        >
          <Card>
            <CardHeader>
              <CardTitle>Top Keywords</CardTitle>
              <CardDescription>Most mentioned topics in reviews</CardDescription>
            </CardHeader>
            <CardContent>
              <div className="flex flex-wrap gap-2">
                {analytics.topKeywords.map((kw, i) => (
                  <Badge
                    key={i}
                    variant="outline"
                    className={cn(
                      "px-3 py-1",
                      kw.sentiment === 'positive' && "border-green-200 bg-green-50 text-green-700 dark:bg-green-950/20",
                      kw.sentiment === 'negative' && "border-red-200 bg-red-50 text-red-700 dark:bg-red-950/20"
                    )}
                  >
                    {kw.keyword}
                    <span className="ml-2 text-xs opacity-60">{kw.count}</span>
                  </Badge>
                ))}
              </div>
            </CardContent>
          </Card>
        </motion.div>
      )}

      {/* Competitor Comparison */}
      {analytics.competitorComparison && (
        <motion.div
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.4 }}
        >
          <Card>
            <CardHeader>
              <CardTitle>How You Compare</CardTitle>
              <CardDescription>Your rating vs local and industry averages</CardDescription>
            </CardHeader>
            <CardContent>
              <div className="grid gap-4 md:grid-cols-3">
                <div className="text-center p-4 rounded-lg bg-primary/5">
                  <p className="text-3xl font-bold text-primary">
                    {analytics.competitorComparison.yourRating.toFixed(1)}
                  </p>
                  <p className="text-sm text-muted-foreground mt-1">Your Rating</p>
                </div>
                <div className="text-center p-4 rounded-lg bg-muted/50">
                  <p className="text-3xl font-bold">
                    {analytics.competitorComparison.localAverage.toFixed(1)}
                  </p>
                  <p className="text-sm text-muted-foreground mt-1">Local Average</p>
                </div>
                <div className="text-center p-4 rounded-lg bg-muted/50">
                  <p className="text-3xl font-bold">
                    {analytics.competitorComparison.industryAverage.toFixed(1)}
                  </p>
                  <p className="text-sm text-muted-foreground mt-1">Industry Average</p>
                </div>
              </div>
            </CardContent>
          </Card>
        </motion.div>
      )}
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
    <div className="flex flex-col items-center justify-center text-center py-12">
      <div className="h-12 w-12 rounded-full bg-muted flex items-center justify-center mb-4">
        <Icon className="h-6 w-6 text-muted-foreground" />
      </div>
      <h3 className="text-lg font-semibold mb-1">{title}</h3>
      <p className="text-sm text-muted-foreground mb-4 max-w-sm">{description}</p>
      {action}
    </div>
  );
}

function ReviewDashboardSkeleton() {
  return (
    <div className="flex-1 space-y-6 p-6">
      <div className="flex items-center justify-between">
        <div className="flex items-center gap-4">
          <Skeleton className="h-10 w-10" />
          <div>
            <Skeleton className="h-8 w-64 mb-2" />
            <Skeleton className="h-4 w-48" />
          </div>
        </div>
      </div>
      <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-5">
        {Array.from({ length: 5 }).map((_, i) => (
          <Card key={i}>
            <CardHeader className="pb-2">
              <Skeleton className="h-4 w-24" />
            </CardHeader>
            <CardContent>
              <Skeleton className="h-8 w-16" />
            </CardContent>
          </Card>
        ))}
      </div>
      <Skeleton className="h-10 w-64" />
      <Card>
        <CardContent className="p-0">
          <div className="divide-y">
            {Array.from({ length: 5 }).map((_, i) => (
              <div key={i} className="p-4">
                <Skeleton className="h-20 w-full" />
              </div>
            ))}
          </div>
        </CardContent>
      </Card>
    </div>
  );
}
