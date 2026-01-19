'use client';

import { useState } from 'react';
import { useParams, useRouter } from 'next/navigation';
import Link from 'next/link';
import { motion, AnimatePresence } from 'framer-motion';
import {
  ArrowLeft,
  MoreVertical,
  Edit,
  Trash2,
  Pause,
  Play,
  RefreshCw,
  ExternalLink,
  TrendingUp,
  TrendingDown,
  Minus,
  Users,
  FileText,
  Link as LinkIcon,
  Target,
  Calendar,
  Clock,
  Star,
  Building2,
  Globe,
  ChevronDown,
  Search,
  Filter,
  ArrowUpDown,
  Zap,
  Award,
  BarChart3,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import { Avatar, AvatarFallback, AvatarImage } from '@/components/ui/avatar';
import { Progress } from '@/components/ui/progress';
import { Input } from '@/components/ui/input';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { Separator } from '@/components/ui/separator';
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from '@/components/ui/table';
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
  AlertDialog,
  AlertDialogAction,
  AlertDialogCancel,
  AlertDialogContent,
  AlertDialogDescription,
  AlertDialogFooter,
  AlertDialogHeader,
  AlertDialogTitle,
} from '@/components/ui/alert-dialog';
import {
  useCompetitor,
  useCompetitorMetrics,
  useCompetitorContent,
  useCompetitorKeywords,
  useCompetitorBacklinks,
  useUpdateCompetitor,
  useDeleteCompetitor,
  useTriggerCompetitorAnalysis,
  useCompetitorComparison,
} from '@/hooks/useCompetitor';
import { cn, formatNumber, formatPercent, formatRelativeTime } from '@/lib/utils';
import { AddCompetitorModal } from '@/components/competitor/AddCompetitorModal';
import type { CompetitorStatus, CompetitorContentType } from '@/types/competitor';

// ============================================
// Page Component
// ============================================

export default function CompetitorProfilePage() {
  const params = useParams();
  const router = useRouter();
  const competitorId = params.competitorId as string;

  const [activeTab, setActiveTab] = useState('overview');
  const [editModalOpen, setEditModalOpen] = useState(false);
  const [deleteDialogOpen, setDeleteDialogOpen] = useState(false);
  const [keywordSearch, setKeywordSearch] = useState('');
  const [contentTypeFilter, setContentTypeFilter] = useState<CompetitorContentType | 'all'>('all');
  const [contentPage, setContentPage] = useState(0);
  const [contentPageSize] = useState(50); // Show more items per page

  const { data: competitor, isLoading: competitorLoading } = useCompetitor(competitorId);
  const { data: metrics, isLoading: metricsLoading } = useCompetitorMetrics(competitorId);
  const { data: content, isLoading: contentLoading } = useCompetitorContent(competitorId, {
    contentType: contentTypeFilter === 'all' ? undefined : contentTypeFilter,
    page: contentPage,
    size: contentPageSize,
  });
  const { data: keywords, isLoading: keywordsLoading } = useCompetitorKeywords(competitorId, {
    search: keywordSearch || undefined,
  });
  const { data: backlinks, isLoading: backlinksLoading } = useCompetitorBacklinks(competitorId);
  const { data: comparison } = useCompetitorComparison(competitorId);

  const updateCompetitor = useUpdateCompetitor();
  const deleteCompetitor = useDeleteCompetitor();
  const triggerAnalysis = useTriggerCompetitorAnalysis();

  const handleStatusChange = (status: CompetitorStatus) => {
    updateCompetitor.mutate({
      competitorId,
      data: { domain: competitor?.domain || '' },
    });
  };

  const handleDelete = async () => {
    try {
      await deleteCompetitor.mutateAsync(competitorId);
      router.push('/competitors');
    } catch {
      // Error handled by mutation
    }
  };

  const handleRefreshAnalysis = () => {
    triggerAnalysis.mutate(competitorId);
  };

  if (competitorLoading) {
    return <CompetitorProfileSkeleton />;
  }

  if (!competitor) {
    return (
      <div className="flex flex-col items-center justify-center min-h-[400px] text-center">
        <Globe className="h-12 w-12 mb-4 text-muted-foreground opacity-50" />
        <h2 className="text-xl font-semibold mb-2">Competitor Not Found</h2>
        <p className="text-muted-foreground mb-4">
          The competitor you&apos;re looking for doesn&apos;t exist or has been deleted.
        </p>
        <Button asChild>
          <Link href="/competitors">
            <ArrowLeft className="h-4 w-4 mr-2" />
            Back to Competitors
          </Link>
        </Button>
      </div>
    );
  }

  const latestMetrics = metrics?.content?.[0];

  return (
    <div className="space-y-6">
      {/* Back Link */}
      <Link
        href="/competitors"
        className="inline-flex items-center text-sm text-muted-foreground hover:text-foreground transition-colors"
      >
        <ArrowLeft className="h-4 w-4 mr-2" />
        Back to Competitors
      </Link>

      {/* Header */}
      <div className="flex items-start justify-between">
        <div className="flex items-start gap-4">
          <Avatar className="h-16 w-16 border-2 border-border">
            <AvatarImage src={competitor.logoUrl} alt={competitor.name} />
            <AvatarFallback className="text-xl">
              {competitor.name.charAt(0).toUpperCase()}
            </AvatarFallback>
          </Avatar>
          <div className="space-y-1">
            <div className="flex items-center gap-2">
              <h1 className="text-2xl font-bold">{competitor.name}</h1>
              {competitor.isPrimary && (
                <Badge variant="secondary" className="gap-1">
                  <Star className="h-3 w-3 fill-yellow-500 text-yellow-500" />
                  Primary
                </Badge>
              )}
              <Badge
                variant={
                  competitor.status === 'ACTIVE'
                    ? 'default'
                    : competitor.status === 'PAUSED'
                    ? 'secondary'
                    : 'outline'
                }
              >
                {competitor.status}
              </Badge>
            </div>
            <div className="flex items-center gap-4 text-sm text-muted-foreground">
              <a
                href={`https://${competitor.domain}`}
                target="_blank"
                rel="noopener noreferrer"
                className="flex items-center gap-1 hover:text-foreground transition-colors"
              >
                <Globe className="h-4 w-4" />
                {competitor.domain}
                <ExternalLink className="h-3 w-3" />
              </a>
              {competitor.industry && (
                <span className="flex items-center gap-1">
                  <Building2 className="h-4 w-4" />
                  {competitor.industry}
                </span>
              )}
            </div>
            {competitor.description && (
              <p className="text-sm text-muted-foreground max-w-2xl">
                {competitor.description}
              </p>
            )}
          </div>
        </div>
        <div className="flex items-center gap-2">
          <Button
            variant="outline"
            size="sm"
            onClick={handleRefreshAnalysis}
            disabled={triggerAnalysis.isPending}
          >
            <RefreshCw
              className={cn('h-4 w-4 mr-2', triggerAnalysis.isPending && 'animate-spin')}
            />
            Refresh Data
          </Button>
          <DropdownMenu>
            <DropdownMenuTrigger asChild>
              <Button variant="outline" size="icon">
                <MoreVertical className="h-4 w-4" />
              </Button>
            </DropdownMenuTrigger>
            <DropdownMenuContent align="end">
              <DropdownMenuItem onClick={() => setEditModalOpen(true)}>
                <Edit className="h-4 w-4 mr-2" />
                Edit Competitor
              </DropdownMenuItem>
              {competitor.status === 'ACTIVE' ? (
                <DropdownMenuItem onClick={() => handleStatusChange('PAUSED')}>
                  <Pause className="h-4 w-4 mr-2" />
                  Pause Tracking
                </DropdownMenuItem>
              ) : competitor.status === 'PAUSED' ? (
                <DropdownMenuItem onClick={() => handleStatusChange('ACTIVE')}>
                  <Play className="h-4 w-4 mr-2" />
                  Resume Tracking
                </DropdownMenuItem>
              ) : null}
              <DropdownMenuSeparator />
              <DropdownMenuItem
                onClick={() => setDeleteDialogOpen(true)}
                className="text-destructive"
              >
                <Trash2 className="h-4 w-4 mr-2" />
                Delete Competitor
              </DropdownMenuItem>
            </DropdownMenuContent>
          </DropdownMenu>
        </div>
      </div>

      {/* Last Analyzed Info */}
      {competitor.lastAnalyzedAt && (
        <div className="flex items-center gap-2 text-sm text-muted-foreground">
          <Clock className="h-4 w-4" />
          Last analyzed {formatRelativeTime(competitor.lastAnalyzedAt)}
          {competitor.nextAnalysisAt && (
            <span className="ml-4">
              <Calendar className="h-4 w-4 inline mr-1" />
              Next update {formatRelativeTime(competitor.nextAnalysisAt)}
            </span>
          )}
        </div>
      )}

      {/* Quick Stats */}
      <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-4">
        <MetricCard
          title="Monthly Traffic"
          value={latestMetrics?.estimatedMonthlyTraffic}
          format={formatNumber}
          change={latestMetrics?.trafficChangePercent}
          icon={Users}
          loading={metricsLoading}
        />
        <MetricCard
          title="Domain Authority"
          value={latestMetrics?.domainAuthority}
          change={latestMetrics?.domainAuthorityChange}
          icon={Award}
          loading={metricsLoading}
        />
        <MetricCard
          title="Total Keywords"
          value={latestMetrics?.totalKeywords}
          format={formatNumber}
          subtitle={`${formatNumber(latestMetrics?.top10Keywords ?? 0)} in Top 10`}
          icon={Target}
          loading={metricsLoading}
        />
        <MetricCard
          title="Backlinks"
          value={latestMetrics?.totalBacklinks}
          format={formatNumber}
          subtitle={`${formatNumber(latestMetrics?.referringDomains ?? 0)} referring domains`}
          icon={LinkIcon}
          loading={metricsLoading}
        />
      </div>

      {/* Comparison Banner */}
      {comparison && (
        <Card
          className={cn(
            'border-2',
            comparison.overallPosition === 'AHEAD' && 'border-green-500/20 bg-green-50/50 dark:bg-green-900/10',
            comparison.overallPosition === 'BEHIND' && 'border-red-500/20 bg-red-50/50 dark:bg-red-900/10',
            comparison.overallPosition === 'TIED' && 'border-yellow-500/20 bg-yellow-50/50 dark:bg-yellow-900/10'
          )}
        >
          <CardContent className="py-4">
            <div className="flex items-center justify-between">
              <div className="flex items-center gap-4">
                <div
                  className={cn(
                    'p-2 rounded-lg',
                    comparison.overallPosition === 'AHEAD' && 'bg-green-100 dark:bg-green-900/30',
                    comparison.overallPosition === 'BEHIND' && 'bg-red-100 dark:bg-red-900/30',
                    comparison.overallPosition === 'TIED' && 'bg-yellow-100 dark:bg-yellow-900/30'
                  )}
                >
                  {comparison.overallPosition === 'AHEAD' ? (
                    <TrendingUp className="h-6 w-6 text-green-600" />
                  ) : comparison.overallPosition === 'BEHIND' ? (
                    <TrendingDown className="h-6 w-6 text-red-600" />
                  ) : (
                    <Minus className="h-6 w-6 text-yellow-600" />
                  )}
                </div>
                <div>
                  <p className="font-medium">
                    {comparison.overallPosition === 'AHEAD'
                      ? 'You are ahead of this competitor'
                      : comparison.overallPosition === 'BEHIND'
                      ? 'This competitor is ahead of you'
                      : 'You are neck and neck with this competitor'}
                  </p>
                  <p className="text-sm text-muted-foreground">
                    Based on traffic, keywords, and authority comparison
                  </p>
                </div>
              </div>
              <Button variant="outline" size="sm" asChild>
                <Link href={`/competitors?compare=${competitorId}`}>
                  <BarChart3 className="h-4 w-4 mr-2" />
                  Full Comparison
                </Link>
              </Button>
            </div>
          </CardContent>
        </Card>
      )}

      {/* Tabs */}
      <Tabs value={activeTab} onValueChange={setActiveTab}>
        <TabsList>
          <TabsTrigger value="overview" className="gap-2">
            <BarChart3 className="h-4 w-4" />
            Overview
          </TabsTrigger>
          <TabsTrigger value="content" className="gap-2">
            <FileText className="h-4 w-4" />
            Content ({content?.totalElements ?? 0})
          </TabsTrigger>
          <TabsTrigger value="keywords" className="gap-2">
            <Target className="h-4 w-4" />
            Keywords ({keywords?.totalElements ?? 0})
          </TabsTrigger>
          <TabsTrigger value="backlinks" className="gap-2">
            <LinkIcon className="h-4 w-4" />
            Backlinks ({backlinks?.totalElements ?? 0})
          </TabsTrigger>
        </TabsList>

        {/* Overview Tab */}
        <TabsContent value="overview" className="space-y-6 mt-6">
          <div className="grid gap-6 md:grid-cols-2">
            {/* Traffic Trends */}
            <Card>
              <CardHeader>
                <CardTitle className="text-lg">Traffic Overview</CardTitle>
                <CardDescription>Monthly estimated traffic</CardDescription>
              </CardHeader>
              <CardContent>
                <div className="space-y-4">
                  <div className="flex items-center justify-between">
                    <span className="text-2xl font-bold">
                      {formatNumber(latestMetrics?.estimatedMonthlyTraffic ?? 0)}
                    </span>
                    {latestMetrics?.trafficChangePercent !== undefined && (
                      <Badge
                        variant={latestMetrics.trafficChangePercent >= 0 ? 'default' : 'destructive'}
                      >
                        {latestMetrics.trafficChangePercent >= 0 ? '+' : ''}
                        {latestMetrics.trafficChangePercent.toFixed(1)}%
                      </Badge>
                    )}
                  </div>
                  <div className="h-[200px] flex items-center justify-center border rounded-lg bg-muted/20">
                    <p className="text-muted-foreground">Traffic chart coming soon</p>
                  </div>
                </div>
              </CardContent>
            </Card>

            {/* Keyword Distribution */}
            <Card>
              <CardHeader>
                <CardTitle className="text-lg">Keyword Rankings</CardTitle>
                <CardDescription>Distribution across positions</CardDescription>
              </CardHeader>
              <CardContent>
                <div className="space-y-4">
                  <div className="space-y-3">
                    <div className="flex items-center justify-between text-sm">
                      <span>Top 3</span>
                      <span className="font-medium">
                        {formatNumber(latestMetrics?.top3Keywords ?? 0)}
                      </span>
                    </div>
                    <Progress
                      value={
                        ((latestMetrics?.top3Keywords ?? 0) /
                          (latestMetrics?.totalKeywords ?? 1)) *
                        100
                      }
                      className="h-2"
                    />
                  </div>
                  <div className="space-y-3">
                    <div className="flex items-center justify-between text-sm">
                      <span>Top 10</span>
                      <span className="font-medium">
                        {formatNumber(latestMetrics?.top10Keywords ?? 0)}
                      </span>
                    </div>
                    <Progress
                      value={
                        ((latestMetrics?.top10Keywords ?? 0) /
                          (latestMetrics?.totalKeywords ?? 1)) *
                        100
                      }
                      className="h-2"
                    />
                  </div>
                  <Separator />
                  <div className="grid grid-cols-2 gap-4 text-sm">
                    <div>
                      <p className="text-muted-foreground">Keywords Gained</p>
                      <p className="text-lg font-semibold text-green-600">
                        +{formatNumber(latestMetrics?.keywordsGained ?? 0)}
                      </p>
                    </div>
                    <div>
                      <p className="text-muted-foreground">Keywords Lost</p>
                      <p className="text-lg font-semibold text-red-600">
                        -{formatNumber(latestMetrics?.keywordsLost ?? 0)}
                      </p>
                    </div>
                  </div>
                </div>
              </CardContent>
            </Card>

            {/* Content Publishing */}
            <Card>
              <CardHeader>
                <CardTitle className="text-lg">Content Activity</CardTitle>
                <CardDescription>Publishing frequency and volume</CardDescription>
              </CardHeader>
              <CardContent>
                <div className="space-y-4">
                  <div className="grid grid-cols-2 gap-4">
                    <div className="p-4 rounded-lg bg-muted/50">
                      <p className="text-sm text-muted-foreground">Total Content</p>
                      <p className="text-2xl font-bold">
                        {formatNumber(latestMetrics?.contentCount ?? 0)}
                      </p>
                    </div>
                    <div className="p-4 rounded-lg bg-muted/50">
                      <p className="text-sm text-muted-foreground">Published This Week</p>
                      <p className="text-2xl font-bold">
                        {latestMetrics?.contentPublishedThisWeek ?? 0}
                      </p>
                    </div>
                  </div>
                  <div className="flex items-center justify-between p-3 rounded-lg border">
                    <div className="flex items-center gap-2">
                      <Zap className="h-4 w-4 text-yellow-500" />
                      <span className="text-sm">Publishing Frequency</span>
                    </div>
                    <span className="font-medium">
                      {latestMetrics?.publishingFrequency?.toFixed(1) ?? '0'} / week
                    </span>
                  </div>
                </div>
              </CardContent>
            </Card>

            {/* Backlink Profile */}
            <Card>
              <CardHeader>
                <CardTitle className="text-lg">Backlink Profile</CardTitle>
                <CardDescription>Link building overview</CardDescription>
              </CardHeader>
              <CardContent>
                <div className="space-y-4">
                  <div className="grid grid-cols-2 gap-4">
                    <div className="p-4 rounded-lg bg-muted/50">
                      <p className="text-sm text-muted-foreground">Total Backlinks</p>
                      <p className="text-2xl font-bold">
                        {formatNumber(latestMetrics?.totalBacklinks ?? 0)}
                      </p>
                    </div>
                    <div className="p-4 rounded-lg bg-muted/50">
                      <p className="text-sm text-muted-foreground">Referring Domains</p>
                      <p className="text-2xl font-bold">
                        {formatNumber(latestMetrics?.referringDomains ?? 0)}
                      </p>
                    </div>
                  </div>
                  <div className="flex items-center justify-between p-3 rounded-lg border">
                    <span className="text-sm">Domain Authority</span>
                    <div className="flex items-center gap-2">
                      <Progress value={latestMetrics?.domainAuthority ?? 0} className="w-20 h-2" />
                      <span className="font-medium">{latestMetrics?.domainAuthority ?? 0}</span>
                    </div>
                  </div>
                </div>
              </CardContent>
            </Card>
          </div>
        </TabsContent>

        {/* Content Tab */}
        <TabsContent value="content" className="mt-6">
          <Card>
            <CardHeader>
              <div className="flex items-center justify-between">
                <div>
                  <CardTitle className="text-lg">Published Content</CardTitle>
                  <CardDescription>
                    All discovered content from {competitor.name}
                  </CardDescription>
                </div>
                <Select
                  value={contentTypeFilter}
                  onValueChange={(v) => {
                    setContentTypeFilter(v as CompetitorContentType | 'all');
                    setContentPage(0); // Reset to first page when filter changes
                  }}
                >
                  <SelectTrigger className="w-[150px]">
                    <Filter className="h-4 w-4 mr-2" />
                    <SelectValue placeholder="Filter" />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="all">All Types</SelectItem>
                    <SelectItem value="BLOG">Blog Posts</SelectItem>
                    <SelectItem value="LANDING_PAGE">Landing Pages</SelectItem>
                    <SelectItem value="PRODUCT">Product Pages</SelectItem>
                    <SelectItem value="DOCUMENTATION">Documentation</SelectItem>
                    <SelectItem value="RESOURCE">Resources</SelectItem>
                  </SelectContent>
                </Select>
              </div>
            </CardHeader>
            <CardContent>
              <div className="rounded-md border">
                <Table>
                  <TableHeader>
                    <TableRow>
                      <TableHead>Title</TableHead>
                      <TableHead>Type</TableHead>
                      <TableHead className="text-right">Traffic</TableHead>
                      <TableHead className="text-right">Keywords</TableHead>
                      <TableHead className="text-right">Backlinks</TableHead>
                      <TableHead>Published</TableHead>
                    </TableRow>
                  </TableHeader>
                  <TableBody>
                    {contentLoading ? (
                      Array(5)
                        .fill(0)
                        .map((_, i) => (
                          <TableRow key={i}>
                            <TableCell>
                              <Skeleton className="h-4 w-48" />
                            </TableCell>
                            <TableCell>
                              <Skeleton className="h-5 w-16" />
                            </TableCell>
                            <TableCell>
                              <Skeleton className="h-4 w-12" />
                            </TableCell>
                            <TableCell>
                              <Skeleton className="h-4 w-12" />
                            </TableCell>
                            <TableCell>
                              <Skeleton className="h-4 w-12" />
                            </TableCell>
                            <TableCell>
                              <Skeleton className="h-4 w-20" />
                            </TableCell>
                          </TableRow>
                        ))
                    ) : (content?.content?.length ?? 0) === 0 ? (
                      <TableRow>
                        <TableCell colSpan={6} className="h-24 text-center">
                          <div className="flex flex-col items-center text-muted-foreground">
                            <FileText className="h-8 w-8 mb-2 opacity-50" />
                            <p>No content discovered yet</p>
                          </div>
                        </TableCell>
                      </TableRow>
                    ) : (
                      content?.content?.map((item) => (
                        <TableRow key={item.id}>
                          <TableCell>
                            <a
                              href={item.url}
                              target="_blank"
                              rel="noopener noreferrer"
                              className="font-medium hover:text-primary transition-colors line-clamp-1 max-w-[300px]"
                            >
                              {item.title || item.url}
                            </a>
                          </TableCell>
                          <TableCell>
                            <Badge variant="outline" className="text-xs">
                              {item.contentType || 'Unknown'}
                            </Badge>
                          </TableCell>
                          <TableCell className="text-right font-mono">
                            {formatNumber(item.estimatedTraffic ?? 0)}
                          </TableCell>
                          <TableCell className="text-right font-mono">
                            {formatNumber(item.keywordsRanking ?? 0)}
                          </TableCell>
                          <TableCell className="text-right font-mono">
                            {formatNumber(item.backlinksCount ?? 0)}
                          </TableCell>
                          <TableCell className="text-muted-foreground">
                            {item.publishedAt
                              ? formatRelativeTime(item.publishedAt)
                              : 'Unknown'}
                          </TableCell>
                        </TableRow>
                      ))
                    )}
                  </TableBody>
                </Table>
              </div>
              {/* Pagination Controls */}
              {content && content.totalElements > 0 && (
                <div className="flex items-center justify-between mt-4">
                  <p className="text-sm text-muted-foreground">
                    Showing {content.content?.length ?? 0} of {content.totalElements} items
                    {content.totalPages > 1 && ` (Page ${contentPage + 1} of ${content.totalPages})`}
                  </p>
                  <div className="flex items-center gap-2">
                    <Button
                      variant="outline"
                      size="sm"
                      onClick={() => setContentPage(p => Math.max(0, p - 1))}
                      disabled={contentPage === 0 || contentLoading}
                    >
                      Previous
                    </Button>
                    <Button
                      variant="outline"
                      size="sm"
                      onClick={() => setContentPage(p => p + 1)}
                      disabled={content.last || contentLoading}
                    >
                      Next
                    </Button>
                  </div>
                </div>
              )}
            </CardContent>
          </Card>
        </TabsContent>

        {/* Keywords Tab */}
        <TabsContent value="keywords" className="mt-6">
          <Card>
            <CardHeader>
              <div className="flex items-center justify-between">
                <div>
                  <CardTitle className="text-lg">Keyword Rankings</CardTitle>
                  <CardDescription>
                    Keywords {competitor.name} is ranking for
                  </CardDescription>
                </div>
                <div className="relative w-64">
                  <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
                  <Input
                    placeholder="Search keywords..."
                    value={keywordSearch}
                    onChange={(e) => setKeywordSearch(e.target.value)}
                    className="pl-9"
                  />
                </div>
              </div>
            </CardHeader>
            <CardContent>
              <div className="rounded-md border">
                <Table>
                  <TableHeader>
                    <TableRow>
                      <TableHead>Keyword</TableHead>
                      <TableHead className="text-center">Position</TableHead>
                      <TableHead className="text-right">Volume</TableHead>
                      <TableHead className="text-center">KD</TableHead>
                      <TableHead>URL</TableHead>
                    </TableRow>
                  </TableHeader>
                  <TableBody>
                    {keywordsLoading ? (
                      Array(5)
                        .fill(0)
                        .map((_, i) => (
                          <TableRow key={i}>
                            <TableCell>
                              <Skeleton className="h-4 w-32" />
                            </TableCell>
                            <TableCell>
                              <Skeleton className="h-6 w-12 mx-auto" />
                            </TableCell>
                            <TableCell>
                              <Skeleton className="h-4 w-16" />
                            </TableCell>
                            <TableCell>
                              <Skeleton className="h-4 w-12 mx-auto" />
                            </TableCell>
                            <TableCell>
                              <Skeleton className="h-4 w-40" />
                            </TableCell>
                          </TableRow>
                        ))
                    ) : (keywords?.content?.length ?? 0) === 0 ? (
                      <TableRow>
                        <TableCell colSpan={5} className="h-24 text-center">
                          <div className="flex flex-col items-center text-muted-foreground">
                            <Target className="h-8 w-8 mb-2 opacity-50" />
                            <p>No keywords found</p>
                          </div>
                        </TableCell>
                      </TableRow>
                    ) : (
                      keywords?.content?.map((kw) => (
                        <TableRow key={kw.id}>
                          <TableCell className="font-medium">{kw.keyword}</TableCell>
                          <TableCell className="text-center">
                            <div className="flex items-center justify-center gap-1">
                              <Badge
                                variant={
                                  (kw.currentPosition ?? 100) <= 3
                                    ? 'default'
                                    : (kw.currentPosition ?? 100) <= 10
                                    ? 'secondary'
                                    : 'outline'
                                }
                              >
                                #{kw.currentPosition ?? '-'}
                              </Badge>
                              {kw.positionChange !== undefined && kw.positionChange !== 0 && (
                                <span
                                  className={cn(
                                    'text-xs',
                                    kw.positionChange < 0 ? 'text-green-600' : 'text-red-600'
                                  )}
                                >
                                  {kw.positionChange < 0 ? (
                                    <TrendingUp className="h-3 w-3 inline" />
                                  ) : (
                                    <TrendingDown className="h-3 w-3 inline" />
                                  )}
                                </span>
                              )}
                            </div>
                          </TableCell>
                          <TableCell className="text-right font-mono">
                            {formatNumber(kw.searchVolume ?? 0)}
                          </TableCell>
                          <TableCell className="text-center">
                            <div className="flex items-center justify-center gap-2">
                              <span className="font-mono">{kw.keywordDifficulty ?? '-'}</span>
                              <Progress value={kw.keywordDifficulty ?? 0} className="w-12 h-1.5" />
                            </div>
                          </TableCell>
                          <TableCell>
                            {kw.rankingUrl ? (
                              <a
                                href={kw.rankingUrl}
                                target="_blank"
                                rel="noopener noreferrer"
                                className="text-sm text-muted-foreground hover:text-foreground transition-colors truncate max-w-[200px] inline-block"
                              >
                                {new URL(kw.rankingUrl).pathname}
                              </a>
                            ) : (
                              <span className="text-muted-foreground">-</span>
                            )}
                          </TableCell>
                        </TableRow>
                      ))
                    )}
                  </TableBody>
                </Table>
              </div>
            </CardContent>
          </Card>
        </TabsContent>

        {/* Backlinks Tab */}
        <TabsContent value="backlinks" className="mt-6">
          <Card>
            <CardHeader>
              <CardTitle className="text-lg">Backlink Profile</CardTitle>
              <CardDescription>
                Inbound links pointing to {competitor.name}
              </CardDescription>
            </CardHeader>
            <CardContent>
              <div className="rounded-md border">
                <Table>
                  <TableHeader>
                    <TableRow>
                      <TableHead>Source</TableHead>
                      <TableHead>Anchor Text</TableHead>
                      <TableHead className="text-center">DR</TableHead>
                      <TableHead className="text-center">Type</TableHead>
                      <TableHead className="text-center">Score</TableHead>
                      <TableHead>Discovered</TableHead>
                    </TableRow>
                  </TableHeader>
                  <TableBody>
                    {backlinksLoading ? (
                      Array(5)
                        .fill(0)
                        .map((_, i) => (
                          <TableRow key={i}>
                            <TableCell>
                              <Skeleton className="h-4 w-40" />
                            </TableCell>
                            <TableCell>
                              <Skeleton className="h-4 w-24" />
                            </TableCell>
                            <TableCell>
                              <Skeleton className="h-4 w-8 mx-auto" />
                            </TableCell>
                            <TableCell>
                              <Skeleton className="h-5 w-16 mx-auto" />
                            </TableCell>
                            <TableCell>
                              <Skeleton className="h-4 w-12 mx-auto" />
                            </TableCell>
                            <TableCell>
                              <Skeleton className="h-4 w-20" />
                            </TableCell>
                          </TableRow>
                        ))
                    ) : (backlinks?.content?.length ?? 0) === 0 ? (
                      <TableRow>
                        <TableCell colSpan={6} className="h-24 text-center">
                          <div className="flex flex-col items-center text-muted-foreground">
                            <LinkIcon className="h-8 w-8 mb-2 opacity-50" />
                            <p>No backlinks discovered yet</p>
                          </div>
                        </TableCell>
                      </TableRow>
                    ) : (
                      backlinks?.content?.map((bl) => (
                        <TableRow key={bl.id}>
                          <TableCell>
                            <a
                              href={bl.sourceUrl}
                              target="_blank"
                              rel="noopener noreferrer"
                              className="font-medium hover:text-primary transition-colors line-clamp-1 max-w-[250px]"
                            >
                              {bl.sourceDomain}
                            </a>
                          </TableCell>
                          <TableCell className="text-muted-foreground truncate max-w-[150px]">
                            {bl.anchorText || '-'}
                          </TableCell>
                          <TableCell className="text-center font-mono">
                            {bl.domainRating ?? '-'}
                          </TableCell>
                          <TableCell className="text-center">
                            <Badge variant={bl.isDofollow ? 'default' : 'secondary'}>
                              {bl.isDofollow ? 'dofollow' : 'nofollow'}
                            </Badge>
                          </TableCell>
                          <TableCell className="text-center">
                            {bl.opportunityScore !== undefined && (
                              <span
                                className={cn(
                                  'font-medium',
                                  bl.opportunityScore >= 80
                                    ? 'text-green-600'
                                    : bl.opportunityScore >= 60
                                    ? 'text-yellow-600'
                                    : 'text-muted-foreground'
                                )}
                              >
                                {bl.opportunityScore}
                              </span>
                            )}
                          </TableCell>
                          <TableCell className="text-muted-foreground">
                            {formatRelativeTime(bl.firstSeenAt)}
                          </TableCell>
                        </TableRow>
                      ))
                    )}
                  </TableBody>
                </Table>
              </div>
            </CardContent>
          </Card>
        </TabsContent>
      </Tabs>

      {/* Edit Modal */}
      <AddCompetitorModal
        open={editModalOpen}
        onOpenChange={setEditModalOpen}
        canAdd={true}
        editingCompetitor={competitor}
      />

      {/* Delete Confirmation Dialog */}
      <AlertDialog open={deleteDialogOpen} onOpenChange={setDeleteDialogOpen}>
        <AlertDialogContent>
          <AlertDialogHeader>
            <AlertDialogTitle>Delete Competitor</AlertDialogTitle>
            <AlertDialogDescription>
              Are you sure you want to delete {competitor.name}? This action cannot be undone
              and all historical data will be lost.
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel>Cancel</AlertDialogCancel>
            <AlertDialogAction
              onClick={handleDelete}
              className="bg-destructive text-destructive-foreground hover:bg-destructive/90"
            >
              {deleteCompetitor.isPending ? (
                <>
                  <RefreshCw className="h-4 w-4 mr-2 animate-spin" />
                  Deleting...
                </>
              ) : (
                'Delete Competitor'
              )}
            </AlertDialogAction>
          </AlertDialogFooter>
        </AlertDialogContent>
      </AlertDialog>
    </div>
  );
}

// ============================================
// Sub-components
// ============================================

interface MetricCardProps {
  title: string;
  value?: number;
  format?: (val: number) => string;
  change?: number;
  subtitle?: string;
  icon: React.ComponentType<{ className?: string }>;
  loading?: boolean;
}

function MetricCard({
  title,
  value,
  format,
  change,
  subtitle,
  icon: Icon,
  loading,
}: MetricCardProps) {
  return (
    <Card>
      <CardContent className="pt-6">
        <div className="flex items-start justify-between">
          <div className="space-y-2">
            <p className="text-sm font-medium text-muted-foreground">{title}</p>
            {loading ? (
              <Skeleton className="h-8 w-20" />
            ) : (
              <div className="flex items-baseline gap-2">
                <span className="text-2xl font-bold">
                  {value !== undefined ? (format ? format(value) : value) : '-'}
                </span>
                {change !== undefined && (
                  <span
                    className={cn(
                      'text-sm font-medium',
                      change >= 0 ? 'text-green-600' : 'text-red-600'
                    )}
                  >
                    {change >= 0 ? '+' : ''}
                    {change.toFixed(1)}%
                  </span>
                )}
              </div>
            )}
            {subtitle && <p className="text-xs text-muted-foreground">{subtitle}</p>}
          </div>
          <div className="p-2 rounded-lg bg-primary/10">
            <Icon className="h-5 w-5 text-primary" />
          </div>
        </div>
      </CardContent>
    </Card>
  );
}

function CompetitorProfileSkeleton() {
  return (
    <div className="space-y-6">
      <Skeleton className="h-4 w-32" />
      <div className="flex items-start gap-4">
        <Skeleton className="h-16 w-16 rounded-full" />
        <div className="space-y-2">
          <Skeleton className="h-8 w-48" />
          <Skeleton className="h-4 w-32" />
        </div>
      </div>
      <div className="grid gap-4 md:grid-cols-4">
        {Array(4)
          .fill(0)
          .map((_, i) => (
            <Skeleton key={i} className="h-32" />
          ))}
      </div>
      <Skeleton className="h-64" />
    </div>
  );
}
