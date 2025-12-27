'use client';

import * as React from 'react';
import { useParams } from 'next/navigation';
import Link from 'next/link';
import { motion } from 'framer-motion';
import { ArrowLeft, RefreshCw, Link2, Filter, Search } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Skeleton } from '@/components/ui/skeleton';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import { IndexSummaryCards, IndexStatusTable } from '@/components/seo/indexing';
import { EmptySeoState } from '@/components/seo/shared';
import {
  useRequestIndexing,
  useSyncIndexStatus,
} from '@/hooks/useSeo';
import {
  useWebsiteWithSeedData,
  useIndexStatusesWithSeedData,
  useIndexSummaryWithSeedData,
  useGscConnectionWithSeedData,
} from '@/hooks/useSeoWithSeedData';
import { useModuleSeedData } from '@/contexts/SeedDataContext';
import { SampleDataIndicator } from '@/components/common/SeedDataBanner';
import { useSeoStore } from '@/stores/seoStore';
import type { IndexState } from '@/types/seo';

export default function IndexingPage() {
  const params = useParams();
  const websiteId = params.websiteId as string;
  const [searchQuery, setSearchQuery] = React.useState('');
  const [stateFilter, setStateFilter] = React.useState<IndexState | 'ALL'>('ALL');
  const [selectedUrls, setSelectedUrls] = React.useState<string[]>([]);

  // Register this module for seed data tracking
  useModuleSeedData('Index Status');

  // Queries - Using seed data fallback hooks
  const { data: websiteResult, isLoading: isLoadingWebsite } = useWebsiteWithSeedData(websiteId);
  const { data: gscResult, isLoading: isLoadingGsc } = useGscConnectionWithSeedData(websiteId);
  const { data: summaryResult, isLoading: isLoadingSummary } = useIndexSummaryWithSeedData(websiteId);
  const {
    data: indexResult,
    isLoading: isLoadingStatuses,
    refetch: refetchStatuses,
  } = useIndexStatusesWithSeedData(websiteId, {
    state: stateFilter === 'ALL' ? undefined : stateFilter,
  });

  // Extract data and seed data flags
  const website = websiteResult?.data;
  const gscConnection = gscResult?.data;
  const indexSummary = summaryResult?.data;
  const indexData = indexResult?.data;
  const isUsingSeedData = websiteResult?.isFromSeedData || gscResult?.isFromSeedData || summaryResult?.isFromSeedData || indexResult?.isFromSeedData;

  // Mutations
  const requestIndexingMutation = useRequestIndexing();
  const syncMutation = useSyncIndexStatus();

  // Filter statuses client-side for search
  const filteredStatuses = React.useMemo(() => {
    const statuses = indexData?.content || [];
    if (!searchQuery) return statuses;

    const query = searchQuery.toLowerCase();
    return statuses.filter((status: { url: string }) => status.url.toLowerCase().includes(query));
  }, [indexData, searchQuery]);

  const handleSelectUrl = (url: string) => {
    setSelectedUrls((prev) =>
      prev.includes(url) ? prev.filter((u) => u !== url) : [...prev, url]
    );
  };

  const handleSelectAll = () => {
    if (selectedUrls.length === filteredStatuses.length) {
      setSelectedUrls([]);
    } else {
      setSelectedUrls(filteredStatuses.map((s: { url: string }) => s.url));
    }
  };

  const handleRequestIndexing = (urls: string[]) => {
    requestIndexingMutation.mutate(
      { websiteId, urls },
      {
        onSuccess: () => {
          setSelectedUrls([]);
          refetchStatuses();
        },
      }
    );
  };

  const handleSync = () => {
    syncMutation.mutate(websiteId, {
      onSuccess: () => {
        refetchStatuses();
      },
    });
  };

  if (isLoadingWebsite) {
    return <IndexingPageSkeleton />;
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

  // Show connect prompt if GSC not connected
  if (!isLoadingGsc && !gscConnection?.isConnected) {
    return (
      <div className="space-y-6">
        <motion.div
          initial={{ opacity: 0, y: -10 }}
          animate={{ opacity: 1, y: 0 }}
        >
          <h1 className="text-2xl font-bold tracking-tight">Index Status</h1>
          <p className="text-muted-foreground">
            Track which pages are indexed by Google
          </p>
        </motion.div>

        <EmptySeoState
          type="gsc"
          title="Connect Google Search Console"
          description="To track page indexing status and request indexing, you need to connect your Google Search Console account."
          action={{
            label: 'Connect GSC',
            onClick: () => {
              window.location.href = `/websites/${websiteId}/seo/integrations`;
            },
          }}
        />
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
            <h1 className="text-2xl font-bold tracking-tight">Index Status</h1>
            {isUsingSeedData && <SampleDataIndicator />}
          </div>
          <p className="text-muted-foreground">
            Track which pages are indexed by Google
          </p>
        </div>

        <div className="flex items-center gap-2">
          <Button
            variant="outline"
            onClick={handleSync}
            disabled={syncMutation.isPending}
            className="gap-2"
          >
            <RefreshCw className={syncMutation.isPending ? 'h-4 w-4 animate-spin' : 'h-4 w-4'} />
            Sync from GSC
          </Button>
        </div>
      </motion.div>

      {/* Summary Cards */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.05 }}
      >
        <IndexSummaryCards summary={indexSummary as { totalPages: number; indexedPages: number; notIndexedPages: number; indexRate: number; } | null} isLoading={isLoadingSummary} />
      </motion.div>

      {/* Filters */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.1 }}
        className="flex flex-col gap-3 md:flex-row md:items-center"
      >
        <div className="relative flex-1 max-w-md">
          <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 h-4 w-4 text-muted-foreground" />
          <Input
            placeholder="Search URLs..."
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            className="pl-9"
          />
        </div>

        <Select
          value={stateFilter}
          onValueChange={(v) => setStateFilter(v as IndexState | 'ALL')}
        >
          <SelectTrigger className="w-[180px]">
            <SelectValue placeholder="All statuses" />
          </SelectTrigger>
          <SelectContent>
            <SelectItem value="ALL">All Statuses</SelectItem>
            <SelectItem value="INDEXED">Indexed</SelectItem>
            <SelectItem value="NOT_INDEXED">Not Indexed</SelectItem>
            <SelectItem value="DISCOVERED">Discovered</SelectItem>
            <SelectItem value="CRAWLED">Crawled</SelectItem>
            <SelectItem value="PENDING">Pending</SelectItem>
            <SelectItem value="EXCLUDED">Excluded</SelectItem>
          </SelectContent>
        </Select>
      </motion.div>

      {/* Status Table */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.15 }}
      >
        <IndexStatusTable
          statuses={filteredStatuses}
          selectedUrls={selectedUrls}
          onSelectUrl={handleSelectUrl}
          onSelectAll={handleSelectAll}
          onRequestIndexing={handleRequestIndexing}
          isLoading={isLoadingStatuses}
        />
      </motion.div>
    </div>
  );
}

function IndexingPageSkeleton() {
  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <Skeleton className="h-8 w-32 mb-2" />
          <Skeleton className="h-4 w-48" />
        </div>
        <Skeleton className="h-10 w-36" />
      </div>
      <div className="grid gap-4 md:grid-cols-4">
        {Array.from({ length: 4 }).map((_, i) => (
          <Skeleton key={i} className="h-24" />
        ))}
      </div>
      <div className="flex gap-3">
        <Skeleton className="h-10 flex-1 max-w-md" />
        <Skeleton className="h-10 w-44" />
      </div>
      <Skeleton className="h-[500px] w-full" />
    </div>
  );
}
