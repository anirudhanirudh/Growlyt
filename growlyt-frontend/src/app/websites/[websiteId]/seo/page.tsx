'use client';

import * as React from 'react';
import { useParams, useRouter } from 'next/navigation';
import Link from 'next/link';
import { motion } from 'framer-motion';
import { ArrowLeft, RefreshCw, Settings } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Skeleton } from '@/components/ui/skeleton';
import { SeoScoreGauge } from '@/components/seo/shared/SeoScoreGauge';
import {
  HealthScoreCard,
  IssueSummaryCard,
  TopIssuesList,
  HealthHistoryChart,
  AuditStatusCard,
} from '@/components/seo/health';
import {
  useStartAudit,
  useAuditStatus,
  useAutoFixIssues,
} from '@/hooks/useSeo';
import {
  useWebsiteWithSeedData,
  useSeoHealthWithSeedData,
  useSeoHealthHistoryWithSeedData,
  useLatestAuditWithSeedData,
} from '@/hooks/useSeoWithSeedData';
import { useModuleSeedData } from '@/contexts/SeedDataContext';
import { SampleDataIndicator } from '@/components/common/SeedDataBanner';
import { useSeoStore } from '@/stores/seoStore';
import type { StartAuditRequest } from '@/types/seo';

export default function SeoOverviewPage() {
  const params = useParams();
  const router = useRouter();
  const websiteId = params.websiteId as string;

  // Register this module for seed data tracking
  useModuleSeedData('SEO Health');

  // Store
  const auditInProgress = useSeoStore((s) => s.auditInProgress);
  const setCurrentWebsiteId = useSeoStore((s) => s.setCurrentWebsiteId);

  // Set current website context
  React.useEffect(() => {
    setCurrentWebsiteId(websiteId);
    return () => setCurrentWebsiteId(null);
  }, [websiteId, setCurrentWebsiteId]);

  // Queries - Using seed data fallback hooks
  const { data: websiteResult, isLoading: isLoadingWebsite } = useWebsiteWithSeedData(websiteId);
  const { data: healthResult, isLoading: isLoadingHealth } = useSeoHealthWithSeedData(websiteId);
  const { data: historyResult, isLoading: isLoadingHistory } = useSeoHealthHistoryWithSeedData(websiteId);
  const { data: auditResult, isLoading: isLoadingAudit } = useLatestAuditWithSeedData(websiteId);

  // Extract data and seed data flags
  const website = websiteResult?.data;
  const health = healthResult?.data;
  const history = historyResult?.data;
  const latestAudit = auditResult?.data;
  const isUsingSeedData = websiteResult?.isFromSeedData || healthResult?.isFromSeedData || historyResult?.isFromSeedData || auditResult?.isFromSeedData;

  // Mutations
  const startAuditMutation = useStartAudit();
  const autoFixMutation = useAutoFixIssues();

  // Poll for audit status if in progress
  const { data: auditStatus } = useAuditStatus(
    latestAudit?.status === 'IN_PROGRESS' || latestAudit?.status === 'PENDING'
      ? latestAudit.id
      : null
  );

  const handleStartAudit = (type: 'FULL' | 'QUICK') => {
    const request: StartAuditRequest = {
      websiteId,
      auditType: type,
    };
    startAuditMutation.mutate(request);
  };

  const handleViewIssues = () => {
    router.push(`/websites/${websiteId}/seo/issues`);
  };

  const handleAutoFix = () => {
    autoFixMutation.mutate(websiteId);
  };

  const handleIssueClick = (issue: { id: string }) => {
    router.push(`/websites/${websiteId}/seo/issues?selected=${issue.id}`);
  };

  if (isLoadingWebsite) {
    return <SeoOverviewSkeleton />;
  }

  if (!website) {
    return (
      <div className="text-center py-12">
        <h2 className="text-xl font-semibold mb-2">Website not found</h2>
        <p className="text-muted-foreground mb-4">
          The website you're looking for doesn't exist or you don't have access to it.
        </p>
        <Button asChild>
          <Link href="/websites">
            <ArrowLeft className="h-4 w-4 mr-2" />
            Back to Websites
          </Link>
        </Button>
      </div>
    );
  }

  return (
    <div className="space-y-8">
      {/* Page Header */}
      <motion.div
        initial={{ opacity: 0, y: -10 }}
        animate={{ opacity: 1, y: 0 }}
        className="flex flex-col gap-4 md:flex-row md:items-start md:justify-between"
      >
        <div>
          <div className="flex items-center gap-2 text-sm text-muted-foreground mb-2">
            <Link href={`/websites/${websiteId}`} className="hover:text-primary flex items-center gap-1">
              <ArrowLeft className="h-4 w-4" />
              {website.name}
            </Link>
            <span>/</span>
            <span className="text-foreground">SEO</span>
          </div>
          <div className="flex items-center gap-2">
            <h1 className="text-3xl font-bold tracking-tight">SEO Health</h1>
            {isUsingSeedData && <SampleDataIndicator />}
          </div>
          <p className="text-muted-foreground">
            Monitor and improve your website's search engine optimization
          </p>
        </div>

        <div className="flex items-center gap-4">
          {/* Overall Score */}
          <div className="flex items-center gap-3 bg-card border rounded-lg px-4 py-2">
            <SeoScoreGauge score={health?.overallScore ?? null} size="md" />
            <div>
              <p className="text-sm text-muted-foreground">Overall Score</p>
              <p className="text-lg font-semibold">
                {health?.overallScore !== null ? `${health?.overallScore}/100` : 'No data'}
              </p>
            </div>
          </div>
        </div>
      </motion.div>

      {/* Score Cards */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.05 }}
        className="grid gap-4 md:grid-cols-2 lg:grid-cols-5"
      >
        <HealthScoreCard
          title="Technical"
          score={health?.technicalScore ?? null}
          change={health?.technicalScoreChange ?? null}
          isLoading={isLoadingHealth}
          description="Site structure & crawlability"
        />
        <HealthScoreCard
          title="Content"
          score={health?.contentScore ?? null}
          change={health?.contentScoreChange ?? null}
          isLoading={isLoadingHealth}
          description="Meta tags & headings"
        />
        <HealthScoreCard
          title="Performance"
          score={health?.performanceScore ?? null}
          change={health?.performanceScoreChange ?? null}
          isLoading={isLoadingHealth}
          description="Page speed & vitals"
        />
        <HealthScoreCard
          title="Mobile"
          score={health?.mobileScore ?? null}
          change={health?.mobileScoreChange ?? null}
          isLoading={isLoadingHealth}
          description="Mobile friendliness"
        />
        <HealthScoreCard
          title="Security"
          score={health?.securityScore ?? null}
          change={health?.securityScoreChange ?? null}
          isLoading={isLoadingHealth}
          description="HTTPS & security headers"
        />
      </motion.div>

      {/* Main Content Grid */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.1 }}
        className="grid gap-6 lg:grid-cols-3"
      >
        {/* Left Column - Audit & Issues */}
        <div className="lg:col-span-2 space-y-6">
          <div className="grid gap-6 md:grid-cols-2">
            <AuditStatusCard
              audit={auditStatus ?? latestAudit ?? null}
              isLoading={isLoadingAudit}
              isAuditInProgress={auditInProgress || startAuditMutation.isPending}
              onStartAudit={handleStartAudit}
            />
            <IssueSummaryCard
              summary={health?.issueSummary ?? null}
              isLoading={isLoadingHealth}
              onViewIssues={handleViewIssues}
              onAutoFix={health?.issueSummary?.autoFixable ? handleAutoFix : undefined}
            />
          </div>

          <HealthHistoryChart
            history={history ?? []}
            isLoading={isLoadingHistory}
          />
        </div>

        {/* Right Column - Top Issues */}
        <div className="space-y-6">
          <TopIssuesList
            issues={health?.topIssues ?? []}
            isLoading={isLoadingHealth}
            onViewAll={handleViewIssues}
            onIssueClick={handleIssueClick}
          />

          {/* Quick Links */}
          <motion.div
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: 0.2 }}
            className="grid grid-cols-2 gap-3"
          >
            <Link href={`/websites/${websiteId}/seo/vitals`}>
              <div className="p-4 border rounded-lg hover:bg-muted/50 transition-colors cursor-pointer">
                <p className="font-medium text-sm">Core Web Vitals</p>
                <p className="text-xs text-muted-foreground mt-1">
                  {health?.coreWebVitals?.overallRating || 'Not measured'}
                </p>
              </div>
            </Link>
            <Link href={`/websites/${websiteId}/seo/indexing`}>
              <div className="p-4 border rounded-lg hover:bg-muted/50 transition-colors cursor-pointer">
                <p className="font-medium text-sm">Index Status</p>
                <p className="text-xs text-muted-foreground mt-1">
                  {health?.indexStatus
                    ? `${health.indexStatus.indexedPages}/${health.indexStatus.totalPages} indexed`
                    : 'Not connected'}
                </p>
              </div>
            </Link>
          </motion.div>
        </div>
      </motion.div>
    </div>
  );
}

function SeoOverviewSkeleton() {
  return (
    <div className="space-y-8">
      <div>
        <Skeleton className="h-4 w-32 mb-2" />
        <Skeleton className="h-9 w-48 mb-1" />
        <Skeleton className="h-4 w-64" />
      </div>
      <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-5">
        {Array.from({ length: 5 }).map((_, i) => (
          <Skeleton key={i} className="h-32" />
        ))}
      </div>
      <div className="grid gap-6 lg:grid-cols-3">
        <div className="lg:col-span-2 space-y-6">
          <div className="grid gap-6 md:grid-cols-2">
            <Skeleton className="h-48" />
            <Skeleton className="h-48" />
          </div>
          <Skeleton className="h-64" />
        </div>
        <div>
          <Skeleton className="h-96" />
        </div>
      </div>
    </div>
  );
}
