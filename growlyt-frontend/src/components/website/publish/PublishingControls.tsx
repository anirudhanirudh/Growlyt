'use client';

import * as React from 'react';
import { motion } from 'framer-motion';
import { Loader2 } from 'lucide-react';
import { Skeleton } from '@/components/ui/skeleton';
import { PublishStatus } from './PublishStatus';
import { UnpublishedChanges } from './UnpublishedChanges';
import { PublishHistory } from './PublishHistory';
import { PublishConfirmModal } from './PublishConfirmModal';
import type {
  WebsiteStatus,
  PageListItem,
  PublishHistoryItem,
} from '@/types/models';
import { cn } from '@/lib/utils';

interface PublishingControlsProps {
  websiteId: string;
  websiteStatus: WebsiteStatus;
  publishedAt?: string;
  lastPublishedAt?: string;
  publishedBy?: string;
  unpublishedPages: PageListItem[];
  publishHistory: PublishHistoryItem[];
  isLoadingHistory?: boolean;
  onPublish: (options: { purgeCache: boolean }) => Promise<void>;
  onRollback?: (version: number) => Promise<void>;
  onPreview: () => void;
  isPublishing?: boolean;
  className?: string;
}

export function PublishingControls({
  websiteId,
  websiteStatus,
  publishedAt,
  lastPublishedAt,
  publishedBy,
  unpublishedPages,
  publishHistory,
  isLoadingHistory = false,
  onPublish,
  onRollback,
  onPreview,
  isPublishing = false,
  className,
}: PublishingControlsProps) {
  const [showPublishModal, setShowPublishModal] = React.useState(false);

  const handlePublish = async (options: { purgeCache: boolean }) => {
    await onPublish(options);
    setShowPublishModal(false);
  };

  return (
    <div className={cn('space-y-6', className)}>
      {/* Header */}
      <div>
        <h2 className="text-2xl font-bold tracking-tight">Publishing</h2>
        <p className="text-sm text-muted-foreground">
          Manage your website's published state
        </p>
      </div>

      {/* Current Status */}
      <PublishStatus
        status={websiteStatus}
        publishedAt={publishedAt}
        lastPublishedAt={lastPublishedAt}
        publishedBy={publishedBy}
      />

      {/* Unpublished Changes */}
      <UnpublishedChanges
        pages={unpublishedPages}
        onPreview={onPreview}
        onPublish={() => setShowPublishModal(true)}
        isPublishing={isPublishing}
      />

      {/* Publishing History */}
      <PublishHistory
        history={publishHistory}
        isLoading={isLoadingHistory}
        onRollback={onRollback}
      />

      {/* Publish Modal */}
      <PublishConfirmModal
        isOpen={showPublishModal}
        onClose={() => setShowPublishModal(false)}
        pages={unpublishedPages}
        onPublish={handlePublish}
      />
    </div>
  );
}

export function PublishingControlsSkeleton() {
  return (
    <div className="space-y-6">
      <div>
        <Skeleton className="h-8 w-32 mb-1" />
        <Skeleton className="h-4 w-64" />
      </div>
      <Skeleton className="h-24 w-full rounded-lg" />
      <Skeleton className="h-32 w-full rounded-lg" />
      <div className="space-y-2">
        <Skeleton className="h-4 w-40" />
        <Skeleton className="h-20 w-full rounded-lg" />
        <Skeleton className="h-20 w-full rounded-lg" />
        <Skeleton className="h-20 w-full rounded-lg" />
      </div>
    </div>
  );
}
