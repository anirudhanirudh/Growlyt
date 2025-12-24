'use client';

import * as React from 'react';
import { useParams, useRouter } from 'next/navigation';
import Link from 'next/link';
import { motion } from 'framer-motion';
import { ArrowLeft } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Skeleton } from '@/components/ui/skeleton';
import { PublishingControls, PublishingControlsSkeleton } from '@/components/website/publish';
import {
  useWebsite,
  useUnpublishedPages,
  usePublishHistory,
  usePublishWebsite,
  useRollback,
} from '@/hooks/website';

export default function WebsitePublishPage() {
  const params = useParams();
  const router = useRouter();
  const websiteId = params.websiteId as string;

  // Queries
  const { data: website, isLoading: isLoadingWebsite } = useWebsite(websiteId);
  const {
    data: unpublishedPages,
    isLoading: isLoadingUnpublished,
    refetch: refetchUnpublished,
  } = useUnpublishedPages(websiteId);
  const {
    data: historyData,
    isLoading: isLoadingHistory,
    refetch: refetchHistory,
  } = usePublishHistory(websiteId);

  // Mutations
  const publishWebsite = usePublishWebsite(websiteId);
  const rollback = useRollback(websiteId);

  const isLoading = isLoadingWebsite;

  const handlePublish = async (options: { purgeCache: boolean }) => {
    await publishWebsite.mutateAsync({
      publishType: 'FULL',
      includeUnpublishedPages: true,
      purgeCache: options.purgeCache,
    });
    refetchUnpublished();
    refetchHistory();
  };

  const handleRollback = async (version: number) => {
    await rollback.mutateAsync(version);
    refetchUnpublished();
    refetchHistory();
  };

  const handlePreview = () => {
    router.push(`/websites/${websiteId}/preview`);
  };

  if (isLoading) {
    return <PublishPageSkeleton />;
  }

  if (!website) {
    return (
      <div className="flex flex-col items-center justify-center h-[calc(100vh-4rem)] text-center">
        <h2 className="text-xl font-semibold mb-2">Website not found</h2>
        <p className="text-muted-foreground mb-4">
          The website you're looking for doesn't exist.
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
    <div className="flex flex-col h-[calc(100vh-4rem)]">
      {/* Header */}
      <motion.div
        initial={{ opacity: 0, y: -10 }}
        animate={{ opacity: 1, y: 0 }}
        className="flex items-center gap-4 px-6 py-4 border-b bg-background"
      >
        <Button variant="ghost" size="sm" asChild>
          <Link href={`/websites/${websiteId}`}>
            <ArrowLeft className="h-4 w-4" />
          </Link>
        </Button>
        <div>
          <h1 className="text-lg font-semibold">{website.name}</h1>
          <p className="text-sm text-muted-foreground">Publishing</p>
        </div>
      </motion.div>

      {/* Content */}
      <div className="flex-1 overflow-auto p-6">
        <div className="max-w-3xl mx-auto">
          <PublishingControls
            websiteId={websiteId}
            websiteStatus={website.status}
            publishedAt={website.publishedAt}
            lastPublishedAt={website.lastPublishedAt}
            unpublishedPages={unpublishedPages || []}
            publishHistory={historyData?.content || []}
            isLoadingHistory={isLoadingHistory}
            onPublish={handlePublish}
            onRollback={handleRollback}
            onPreview={handlePreview}
            isPublishing={publishWebsite.isPending}
          />
        </div>
      </div>
    </div>
  );
}

function PublishPageSkeleton() {
  return (
    <div className="flex flex-col h-[calc(100vh-4rem)]">
      <div className="flex items-center gap-4 px-6 py-4 border-b">
        <Skeleton className="h-8 w-8" />
        <div>
          <Skeleton className="h-5 w-48 mb-1" />
          <Skeleton className="h-4 w-24" />
        </div>
      </div>
      <div className="flex-1 p-6">
        <div className="max-w-3xl mx-auto">
          <PublishingControlsSkeleton />
        </div>
      </div>
    </div>
  );
}
