'use client';

import * as React from 'react';
import { useParams, useSearchParams, useRouter } from 'next/navigation';
import Link from 'next/link';
import { motion } from 'framer-motion';
import { ArrowLeft, Wand2, Download, RefreshCw } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Skeleton } from '@/components/ui/skeleton';
import {
  IssueFiltersBar,
  IssueTable,
  IssueDetailPanel,
} from '@/components/seo/issues';
import {
  useSeoIssue,
  useUpdateIssueStatus,
  useBulkUpdateIssues,
  useAutoFixIssues,
} from '@/hooks/useSeo';
import { useWebsiteWithSeedData, useSeoIssuesWithSeedData } from '@/hooks/useSeoWithSeedData';
import { useModuleSeedData } from '@/contexts/SeedDataContext';
import { SampleDataIndicator } from '@/components/common/SeedDataBanner';
import { useSeoStore } from '@/stores/seoStore';
import type { SeoIssue, SeoIssueStatus } from '@/types/seo';
import { toast } from 'sonner';

export default function SeoIssuesPage() {
  const params = useParams();
  const searchParams = useSearchParams();
  const router = useRouter();
  const websiteId = params.websiteId as string;
  const selectedIssueId = searchParams.get('selected');

  // Register this module for seed data tracking
  useModuleSeedData('SEO Issues');

  // Store
  const issueFilters = useSeoStore((s) => s.issueFilters);
  const selectedIssues = useSeoStore((s) => s.selectedIssues);
  const setIssueFilters = useSeoStore((s) => s.setIssueFilters);
  const clearIssueFilters = useSeoStore((s) => s.clearIssueFilters);
  const setSelectedIssues = useSeoStore((s) => s.setSelectedIssues);
  const toggleIssueSelection = useSeoStore((s) => s.toggleIssueSelection);
  const selectAllIssues = useSeoStore((s) => s.selectAllIssues);
  const clearIssueSelection = useSeoStore((s) => s.clearIssueSelection);
  const selectedIssue = useSeoStore((s) => s.selectedIssue);
  const setSelectedIssue = useSeoStore((s) => s.setSelectedIssue);
  const issuePanelOpen = useSeoStore((s) => s.issuePanelOpen);
  const setIssuePanelOpen = useSeoStore((s) => s.setIssuePanelOpen);

  // Queries - Using seed data fallback hooks
  const { data: websiteResult, isLoading: isLoadingWebsite } = useWebsiteWithSeedData(websiteId);
  const { data: issuesResult, isLoading: isLoadingIssues, refetch } = useSeoIssuesWithSeedData(websiteId, {
    severity: issueFilters.severity,
    status: issueFilters.status,
    category: issueFilters.category,
  });
  const { data: issueDetail } = useSeoIssue(selectedIssueId || '');

  // Extract data and seed data flag
  const website = websiteResult?.data;
  const issuesData = issuesResult?.data;
  const isUsingSeedData = websiteResult?.isFromSeedData || issuesResult?.isFromSeedData;

  // Mutations
  const updateStatusMutation = useUpdateIssueStatus();
  const bulkUpdateMutation = useBulkUpdateIssues();
  const autoFixMutation = useAutoFixIssues();

  // Load selected issue from URL
  React.useEffect(() => {
    if (selectedIssueId && issueDetail) {
      setSelectedIssue(issueDetail);
    }
  }, [selectedIssueId, issueDetail, setSelectedIssue]);

  // Filter issues client-side for search
  const filteredIssues = React.useMemo(() => {
    const issues = issuesData?.content || [];
    let filtered = issues;

    if (issueFilters.search) {
      const search = issueFilters.search.toLowerCase();
      filtered = filtered.filter(
        (issue: SeoIssue) =>
          issue.title.toLowerCase().includes(search) ||
          issue.description?.toLowerCase().includes(search) ||
          issue.affectedUrl?.toLowerCase().includes(search)
      );
    }

    if (issueFilters.autoFixable !== undefined) {
      filtered = filtered.filter((issue: SeoIssue) => issue.autoFixable === issueFilters.autoFixable);
    }

    return filtered;
  }, [issuesData, issueFilters.search, issueFilters.autoFixable]);

  const handleIssueClick = (issue: SeoIssue) => {
    setSelectedIssue(issue);
    router.push(`/websites/${websiteId}/seo/issues?selected=${issue.id}`);
  };

  const handleClosePanel = () => {
    setIssuePanelOpen(false);
    setSelectedIssue(null);
    router.push(`/websites/${websiteId}/seo/issues`);
  };

  const handleUpdateStatus = (status: SeoIssueStatus, notes?: string) => {
    if (selectedIssue) {
      updateStatusMutation.mutate(
        { issueId: selectedIssue.id, data: { status, notes } },
        {
          onSuccess: () => {
            refetch();
          },
        }
      );
    }
  };

  const handleBulkAction = (action: 'fix' | 'ignore' | 'wont_fix') => {
    const statusMap: Record<string, SeoIssueStatus> = {
      fix: 'FIXED',
      ignore: 'IGNORED',
      wont_fix: 'WONT_FIX',
    };

    bulkUpdateMutation.mutate(
      {
        issueIds: selectedIssues,
        status: statusMap[action],
      },
      {
        onSuccess: () => {
          refetch();
        },
      }
    );
  };

  const handleAutoFix = () => {
    autoFixMutation.mutate(websiteId, {
      onSuccess: () => {
        refetch();
      },
    });
  };

  const handleSelectAll = () => {
    if (selectedIssues.length === filteredIssues.length) {
      clearIssueSelection();
    } else {
      setSelectedIssues(filteredIssues.map((i: SeoIssue) => i.id));
    }
  };

  const autoFixableCount = filteredIssues.filter(
    (i: SeoIssue) => i.autoFixable && i.status === 'OPEN'
  ).length;

  if (isLoadingWebsite) {
    return <IssuesPageSkeleton />;
  }

  if (!website) {
    return (
      <div className="text-center py-12">
        <h2 className="text-xl font-semibold mb-2">Website not found</h2>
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
    <div className="space-y-6">
      {/* Page Header */}
      <motion.div
        initial={{ opacity: 0, y: -10 }}
        animate={{ opacity: 1, y: 0 }}
        className="flex flex-col gap-4 md:flex-row md:items-center md:justify-between"
      >
        <div>
          <div className="flex items-center gap-2">
            <h1 className="text-2xl font-bold tracking-tight">SEO Issues</h1>
            {isUsingSeedData && <SampleDataIndicator />}
          </div>
          <p className="text-muted-foreground">
            {issuesData?.totalElements || 0} issues found across your website
          </p>
        </div>

        <div className="flex items-center gap-2">
          {autoFixableCount > 0 && (
            <Button
              variant="outline"
              onClick={handleAutoFix}
              disabled={autoFixMutation.isPending}
              className="gap-2"
            >
              <Wand2 className="h-4 w-4" />
              Auto-fix {autoFixableCount} issues
            </Button>
          )}
          <Button variant="outline" onClick={() => refetch()} className="gap-2">
            <RefreshCw className="h-4 w-4" />
            Refresh
          </Button>
        </div>
      </motion.div>

      {/* Filters */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.05 }}
      >
        <IssueFiltersBar
          filters={issueFilters}
          onFilterChange={setIssueFilters}
          onClearFilters={clearIssueFilters}
          selectedCount={selectedIssues.length}
          onBulkAction={handleBulkAction}
        />
      </motion.div>

      {/* Issues Table */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.1 }}
      >
        <IssueTable
          issues={filteredIssues}
          selectedIds={selectedIssues}
          onSelectIssue={toggleIssueSelection}
          onSelectAll={handleSelectAll}
          onIssueClick={handleIssueClick}
          isLoading={isLoadingIssues}
        />
      </motion.div>

      {/* Issue Detail Panel */}
      <IssueDetailPanel
        issue={selectedIssue}
        isOpen={issuePanelOpen}
        onClose={handleClosePanel}
        onUpdateStatus={handleUpdateStatus}
        isUpdating={updateStatusMutation.isPending}
      />
    </div>
  );
}

function IssuesPageSkeleton() {
  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <Skeleton className="h-8 w-32 mb-2" />
          <Skeleton className="h-4 w-48" />
        </div>
        <div className="flex gap-2">
          <Skeleton className="h-10 w-36" />
          <Skeleton className="h-10 w-24" />
        </div>
      </div>
      <div className="flex gap-3">
        <Skeleton className="h-10 flex-1 max-w-md" />
        <Skeleton className="h-10 w-36" />
        <Skeleton className="h-10 w-36" />
        <Skeleton className="h-10 w-36" />
      </div>
      <Skeleton className="h-[500px] w-full" />
    </div>
  );
}
