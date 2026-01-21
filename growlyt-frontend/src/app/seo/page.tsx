'use client';

import * as React from 'react';
import { useRouter } from 'next/navigation';
import Link from 'next/link';
import { motion, AnimatePresence } from 'framer-motion';
import {
  Search,
  Globe,
  ArrowRight,
  Loader2,
  BarChart3,
  AlertCircle,
  CheckCircle2,
  ExternalLink,
  TrendingUp,
  RefreshCw,
  Clock,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import { PageLayout } from '@/components/layouts/page-layout';
import { EmptyState } from '@/components/ui/empty-state';
import { SiteSelector, HostingTypeBadge, InlineSiteSelector } from '@/components/sites';
import { useSelectedSite, useSiteContext } from '@/lib/hooks/useSelectedSite';
import { useUnifiedSites, useLatestExternalSeoAudit, useExternalSeoHealthHistory, useStartExternalSeoAudit, useCancelExternalSeoAudit } from '@/lib/hooks/useUnifiedSites';
import { toast } from 'sonner';
import { useAllWebsites } from '@/hooks/website';
import type { UnifiedSite } from '@/types/unified-sites';
import { cn } from '@/lib/utils';
import { formatDistanceToNow } from 'date-fns';

export default function SeoPage() {
  const router = useRouter();
  const {
    selectedSiteId,
    setSelectedSite,
    selectedSite,
    isAllSites,
    isLoading: isSiteLoading,
    sites,
  } = useSelectedSite({
    showAllSitesOption: true,
    defaultToFirst: false,
  });

  // If a site is selected, show that site's SEO dashboard
  if (selectedSiteId && selectedSite) {
    return (
      <PageLayout
        title="SEO"
        description="Monitor and improve your site's search engine optimization"
        actions={
          <InlineSiteSelector
            selectedSiteId={selectedSiteId}
            onSiteChange={setSelectedSite}
          />
        }
      >
        <SiteSeoView site={selectedSite} />
      </PageLayout>
    );
  }

  // Show all sites overview
  return (
    <PageLayout
      title="SEO"
      description="Select a site to monitor and improve its search engine optimization"
      actions={
        <InlineSiteSelector
          selectedSiteId={selectedSiteId}
          onSiteChange={setSelectedSite}
        />
      }
    >
      {isSiteLoading ? (
        <div className="grid gap-6 md:grid-cols-2 lg:grid-cols-3">
          {Array.from({ length: 6 }).map((_, i) => (
            <Card key={i}>
              <CardHeader>
                <Skeleton className="h-6 w-3/4" />
                <Skeleton className="h-4 w-1/2" />
              </CardHeader>
              <CardContent>
                <Skeleton className="h-20 w-full" />
              </CardContent>
            </Card>
          ))}
        </div>
      ) : sites.length === 0 ? (
        <Card className="py-12">
          <EmptyState
            icon={Globe}
            title="No Sites Found"
            description="Add a site to start monitoring and improving your SEO performance."
            action={{
              label: 'Go to Sites',
              href: '/sites',
            }}
          />
        </Card>
      ) : (
        <div className="space-y-8">
          {/* Sites Grid */}
          <div className="grid gap-6 md:grid-cols-2 lg:grid-cols-3">
            <AnimatePresence>
              {sites.map((site) => (
                <motion.div
                  key={site.id}
                  initial={{ opacity: 0, y: 10 }}
                  animate={{ opacity: 1, y: 0 }}
                  exit={{ opacity: 0, y: -10 }}
                >
                  <SiteCard
                    site={site}
                    onClick={() => setSelectedSite(site.id)}
                  />
                </motion.div>
              ))}
            </AnimatePresence>
          </div>

          {/* Quick Info */}
          <Card className="bg-muted/50">
            <CardContent className="py-4">
              <div className="flex items-start gap-3">
                <Search className="h-5 w-5 text-muted-foreground mt-0.5" />
                <div>
                  <p className="text-sm font-medium">Unified SEO Monitoring</p>
                  <p className="text-sm text-muted-foreground">
                    Monitor SEO health for all your sites - both Growlyt-hosted and external.
                    Run audits, track Core Web Vitals, and integrate with Google Search Console.
                  </p>
                </div>
              </div>
            </CardContent>
          </Card>
        </div>
      )}
    </PageLayout>
  );
}

/**
 * Site Card for SEO list view
 */
function SiteCard({
  site,
  onClick,
}: {
  site: UnifiedSite;
  onClick: () => void;
}) {
  const isExternal = site.hostingType === 'EXTERNAL';

  return (
    <Card
      variant="interactive"
      className="h-full group cursor-pointer"
      onClick={onClick}
    >
      <CardHeader className="pb-3">
        <div className="flex items-start justify-between">
          <div className="flex items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-primary/10 group-hover:bg-primary/20 transition-colors">
              {isExternal ? (
                <ExternalLink className="h-5 w-5 text-primary" />
              ) : (
                <Globe className="h-5 w-5 text-primary" />
              )}
            </div>
            <div>
              <CardTitle className="text-lg group-hover:text-primary transition-colors flex items-center gap-2">
                {site.name}
                <HostingTypeBadge
                  type={site.hostingType}
                  platform={site.platformType}
                  size="sm"
                />
              </CardTitle>
              <CardDescription className="text-xs">
                {site.domain || site.url}
              </CardDescription>
            </div>
          </div>
          <ArrowRight className="h-5 w-5 text-muted-foreground opacity-0 group-hover:opacity-100 group-hover:translate-x-1 transition-all" />
        </div>
      </CardHeader>
      <CardContent>
        <div className="space-y-3">
          {/* SEO Score */}
          <div className="flex items-center justify-between">
            <span className="text-sm text-muted-foreground">SEO Score</span>
            <div className="flex items-center gap-2">
              {site.seoScore !== null && site.seoScore !== undefined ? (
                <>
                  <div
                    className={cn(
                      'w-20 h-2 rounded-full bg-muted overflow-hidden'
                    )}
                  >
                    <div
                      className={cn(
                        'h-full rounded-full transition-all',
                        site.seoScore >= 80
                          ? 'bg-green-500'
                          : site.seoScore >= 60
                          ? 'bg-yellow-500'
                          : 'bg-red-500'
                      )}
                      style={{ width: `${site.seoScore}%` }}
                    />
                  </div>
                  <span
                    className={cn(
                      'text-sm font-semibold',
                      site.seoScore >= 80
                        ? 'text-green-600 dark:text-green-400'
                        : site.seoScore >= 60
                        ? 'text-yellow-600 dark:text-yellow-400'
                        : 'text-red-600 dark:text-red-400'
                    )}
                  >
                    {site.seoScore}/100
                  </span>
                </>
              ) : (
                <span className="text-sm text-muted-foreground">Not audited</span>
              )}
            </div>
          </div>

          {/* Status */}
          <div className="flex items-center gap-2">
            {isExternal ? (
              <Badge
                variant={site.isCmsConnected ? 'default' : 'secondary'}
                className="text-xs"
              >
                {site.isCmsConnected ? 'CMS Connected' : 'Not Connected'}
              </Badge>
            ) : (
              <Badge
                variant={site.isActive ? 'default' : 'secondary'}
                className="text-xs"
              >
                {site.isActive ? 'Published' : 'Draft'}
              </Badge>
            )}
            {site.lastAuditAt && (
              <span className="text-xs text-muted-foreground">
                Last audit{' '}
                {formatDistanceToNow(new Date(site.lastAuditAt), {
                  addSuffix: true,
                })}
              </span>
            )}
          </div>

          {/* Features */}
          <div className="grid grid-cols-2 gap-2 text-xs">
            <div className="flex items-center gap-1.5 text-muted-foreground">
              <BarChart3 className="h-3.5 w-3.5" />
              <span>Health Monitoring</span>
            </div>
            <div className="flex items-center gap-1.5 text-muted-foreground">
              <AlertCircle className="h-3.5 w-3.5" />
              <span>Issue Tracking</span>
            </div>
            <div className="flex items-center gap-1.5 text-muted-foreground">
              <CheckCircle2 className="h-3.5 w-3.5" />
              <span>Core Web Vitals</span>
            </div>
            <div className="flex items-center gap-1.5 text-muted-foreground">
              <Search className="h-3.5 w-3.5" />
              <span>GSC Integration</span>
            </div>
          </div>
        </div>

        {/* Action hint */}
        <div className="mt-4 pt-3 border-t flex items-center justify-end">
          <span className="text-xs text-primary font-medium group-hover:underline">
            View SEO Dashboard
          </span>
        </div>
      </CardContent>
    </Card>
  );
}

/**
 * Site-specific SEO View
 */
function SiteSeoView({ site }: { site: UnifiedSite }) {
  const router = useRouter();
  const isExternal = site.hostingType === 'EXTERNAL';

  // For Growlyt sites, redirect to the existing detailed SEO page
  React.useEffect(() => {
    if (!isExternal) {
      router.push(`/websites/${site.id}/seo`);
    }
  }, [isExternal, site.id, router]);

  // For external sites, show the SEO dashboard here
  if (!isExternal) {
    return (
      <div className="flex items-center justify-center py-24">
        <Loader2 className="h-8 w-8 animate-spin text-muted-foreground" />
      </div>
    );
  }

  // External site SEO dashboard
  return <ExternalSiteSeoView site={site} />;
}

/**
 * External Site SEO Dashboard
 */
function ExternalSiteSeoView({ site }: { site: UnifiedSite }) {
  const router = useRouter();
  const { data: latestAudit, isLoading: isLoadingAudit, refetch } = useLatestExternalSeoAudit(
    site.id
  );
  const { data: healthHistory } = useExternalSeoHealthHistory(site.id, { days: 30 });
  const startAuditMutation = useStartExternalSeoAudit(site.id);
  const cancelAuditMutation = useCancelExternalSeoAudit(site.id);

  const isAuditInProgress = latestAudit?.status === 'IN_PROGRESS' || latestAudit?.status === 'PENDING';
  const isAuditCompleted = latestAudit?.status === 'COMPLETED';

  // Auto-refresh when audit is in progress
  React.useEffect(() => {
    if (isAuditInProgress) {
      const interval = setInterval(() => {
        refetch();
      }, 5000); // Refresh every 5 seconds
      return () => clearInterval(interval);
    }
  }, [isAuditInProgress, refetch]);

  const handleRunAudit = () => {
    startAuditMutation.mutate(
      { auditType: 'FULL' },
      {
        onSuccess: () => {
          toast.success('SEO audit started', {
            description: 'The audit is running in the background. Results will appear shortly.',
          });
          refetch();
        },
        onError: (error: Error & { code?: string }) => {
          if (error.code === 'AUDIT_IN_PROGRESS' || error.message?.includes('already in progress')) {
            toast.info('Audit already running', {
              description: 'An SEO audit is already in progress for this site. Please wait for it to complete.',
            });
          } else {
            toast.error('Failed to start audit', {
              description: error.message || 'Please try again later.',
            });
          }
        },
      }
    );
  };

  const handleCancelAudit = () => {
    if (!latestAudit?.id) return;
    cancelAuditMutation.mutate(latestAudit.id, {
      onSuccess: () => {
        toast.success('Audit cancelled', {
          description: 'The audit has been cancelled. You can start a new one.',
        });
        refetch();
      },
      onError: (error: Error) => {
        toast.error('Failed to cancel audit', {
          description: error.message || 'Please try again later.',
        });
      },
    });
  };

  return (
    <div className="space-y-6">
      {/* Site Header */}
      <Card>
        <CardContent className="py-4">
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-4">
              <div className="h-12 w-12 rounded-lg bg-primary/10 flex items-center justify-center">
                <ExternalLink className="h-6 w-6 text-primary" />
              </div>
              <div>
                <h2 className="font-semibold flex items-center gap-2">
                  {site.name}
                  <HostingTypeBadge
                    type={site.hostingType}
                    platform={site.platformType}
                  />
                </h2>
                <a
                  href={site.url}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="text-sm text-muted-foreground hover:text-primary"
                >
                  {site.domain || site.url}
                </a>
              </div>
            </div>
            <Button
              onClick={handleRunAudit}
              disabled={startAuditMutation.isPending || isAuditInProgress}
              className="gap-2"
            >
              <RefreshCw className={`h-4 w-4 ${(startAuditMutation.isPending || isAuditInProgress) ? 'animate-spin' : ''}`} />
              {startAuditMutation.isPending ? 'Starting...' : isAuditInProgress ? 'Audit Running...' : 'Run Audit'}
            </Button>
          </div>
        </CardContent>
      </Card>

      {/* Audit In Progress Banner */}
      {isAuditInProgress && (
        <Card className="border-blue-200 bg-blue-50 dark:border-blue-900 dark:bg-blue-950/30">
          <CardContent className="py-4">
            <div className="flex items-center gap-3">
              <div className="h-10 w-10 rounded-full bg-blue-100 dark:bg-blue-900/50 flex items-center justify-center">
                <RefreshCw className="h-5 w-5 text-blue-600 animate-spin" />
              </div>
              <div className="flex-1">
                <p className="font-medium text-blue-900 dark:text-blue-100">SEO Audit in Progress</p>
                <p className="text-sm text-blue-700 dark:text-blue-300">
                  {latestAudit?.progress?.pagesCrawled !== undefined && latestAudit?.progress?.pagesDiscovered !== undefined
                    ? `Crawled ${latestAudit.progress.pagesCrawled} of ${latestAudit.progress.pagesDiscovered} pages`
                    : 'Analyzing your website...'}
                </p>
              </div>
              {latestAudit?.progress?.pagesDiscovered !== undefined && latestAudit?.progress?.pagesDiscovered > 0 && (
                <div className="text-right mr-4">
                  <p className="text-2xl font-bold text-blue-600">
                    {Math.round((latestAudit.progress.pagesCrawled / latestAudit.progress.pagesDiscovered) * 100)}%
                  </p>
                </div>
              )}
              <Button
                variant="outline"
                size="sm"
                onClick={handleCancelAudit}
                disabled={cancelAuditMutation.isPending}
                className="text-blue-700 border-blue-300 hover:bg-blue-100"
              >
                {cancelAuditMutation.isPending ? 'Cancelling...' : 'Cancel'}
              </Button>
            </div>
          </CardContent>
        </Card>
      )}

      {/* Score Cards */}
      <div className="grid gap-4 md:grid-cols-4">
        <ScoreCard
          title="Overall Score"
          score={isAuditCompleted ? latestAudit?.scores?.overall : undefined}
          isLoading={isLoadingAudit || isAuditInProgress}
          icon={TrendingUp}
        />
        <ScoreCard
          title="Technical"
          score={isAuditCompleted ? latestAudit?.scores?.technical : undefined}
          isLoading={isLoadingAudit || isAuditInProgress}
          icon={Globe}
        />
        <ScoreCard
          title="Content"
          score={isAuditCompleted ? latestAudit?.scores?.content : undefined}
          isLoading={isLoadingAudit || isAuditInProgress}
          icon={Search}
        />
        <ScoreCard
          title="Performance"
          score={isAuditCompleted ? latestAudit?.scores?.performance : undefined}
          isLoading={isLoadingAudit || isAuditInProgress}
          icon={Clock}
        />
      </div>

      {/* Issues Summary */}
      {isAuditCompleted && latestAudit && (
        <Card>
          <CardHeader>
            <CardTitle className="text-base">Issues Found</CardTitle>
            <CardDescription>
              {latestAudit.stats?.totalIssues || 0} total issues detected in your latest audit
            </CardDescription>
          </CardHeader>
          <CardContent>
            <div className="grid grid-cols-4 gap-4">
              <IssueCount
                severity="Critical"
                count={latestAudit.stats?.criticalIssues || 0}
                color="bg-red-100 text-red-700 dark:bg-red-900/30 dark:text-red-400"
              />
              <IssueCount
                severity="High"
                count={latestAudit.stats?.highIssues || 0}
                color="bg-orange-100 text-orange-700 dark:bg-orange-900/30 dark:text-orange-400"
              />
              <IssueCount
                severity="Medium"
                count={latestAudit.stats?.mediumIssues || 0}
                color="bg-yellow-100 text-yellow-700 dark:bg-yellow-900/30 dark:text-yellow-400"
              />
              <IssueCount
                severity="Low"
                count={latestAudit.stats?.lowIssues || 0}
                color="bg-blue-100 text-blue-700 dark:bg-blue-900/30 dark:text-blue-400"
              />
            </div>
            <Button
              variant="outline"
              className="w-full mt-4"
              onClick={() => router.push(`/sites/${site.id}/seo/issues`)}
            >
              View All Issues
              <ArrowRight className="h-4 w-4 ml-2" />
            </Button>
          </CardContent>
        </Card>
      )}

      {/* Quick Actions */}
      <div className="grid gap-4 md:grid-cols-3">
        <ActionCard
          title="View Issues"
          description="See detailed list of SEO issues"
          icon={AlertCircle}
          onClick={() => router.push(`/sites/${site.id}/seo/issues`)}
        />
        <ActionCard
          title="Core Web Vitals"
          description="Check performance metrics"
          icon={BarChart3}
          onClick={() => router.push(`/sites/${site.id}/seo/vitals`)}
        />
        <ActionCard
          title="GSC Integration"
          description="Connect Google Search Console"
          icon={Search}
          onClick={() => router.push(`/sites/${site.id}/seo/integrations`)}
        />
      </div>
    </div>
  );
}

function ScoreCard({
  title,
  score,
  isLoading,
  icon: Icon,
}: {
  title: string;
  score?: number;
  isLoading?: boolean;
  icon: React.ElementType;
}) {
  return (
    <Card>
      <CardContent className="pt-6">
        <div className="flex items-center justify-between mb-2">
          <span className="text-sm text-muted-foreground">{title}</span>
          <Icon className="h-4 w-4 text-muted-foreground" />
        </div>
        {isLoading ? (
          <Skeleton className="h-8 w-16" />
        ) : score !== undefined ? (
          <div className="flex items-end gap-1">
            <span
              className={cn(
                'text-3xl font-bold',
                score >= 80
                  ? 'text-green-600 dark:text-green-400'
                  : score >= 60
                  ? 'text-yellow-600 dark:text-yellow-400'
                  : 'text-red-600 dark:text-red-400'
              )}
            >
              {score}
            </span>
            <span className="text-muted-foreground mb-1">/100</span>
          </div>
        ) : (
          <span className="text-muted-foreground">--</span>
        )}
      </CardContent>
    </Card>
  );
}

function IssueCount({
  severity,
  count,
  color,
}: {
  severity: string;
  count: number;
  color: string;
}) {
  return (
    <div className={cn('rounded-lg p-3 text-center', color)}>
      <p className="text-2xl font-bold">{count}</p>
      <p className="text-xs">{severity}</p>
    </div>
  );
}

function ActionCard({
  title,
  description,
  icon: Icon,
  onClick,
}: {
  title: string;
  description: string;
  icon: React.ElementType;
  onClick: () => void;
}) {
  return (
    <Card
      variant="interactive"
      className="cursor-pointer group"
      onClick={onClick}
    >
      <CardContent className="py-4 flex items-center gap-4">
        <div className="h-10 w-10 rounded-lg bg-primary/10 flex items-center justify-center group-hover:bg-primary/20 transition-colors">
          <Icon className="h-5 w-5 text-primary" />
        </div>
        <div className="flex-1">
          <h4 className="font-medium group-hover:text-primary transition-colors">
            {title}
          </h4>
          <p className="text-sm text-muted-foreground">{description}</p>
        </div>
        <ArrowRight className="h-5 w-5 text-muted-foreground opacity-0 group-hover:opacity-100 transition-opacity" />
      </CardContent>
    </Card>
  );
}
