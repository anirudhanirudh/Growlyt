'use client';

import * as React from 'react';
import { motion } from 'framer-motion';
import { RefreshCcw, Settings } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Separator } from '@/components/ui/separator';
import { Skeleton } from '@/components/ui/skeleton';
import { DeviceSwitcher, DeviceType } from './DeviceSwitcher';
import { PreviewFrame, PreviewFrameSkeleton } from './PreviewFrame';
import { PageNavigator } from './PageNavigator';
import { PreviewToolbar } from './PreviewToolbar';
import type { PageListItem } from '@/types/models';
import { cn } from '@/lib/utils';

interface WebsitePreviewProps {
  websiteId: string;
  websiteName: string;
  previewBaseUrl: string;
  pages: PageListItem[];
  initialPageId?: string;
  isLoading?: boolean;
  className?: string;
}

export function WebsitePreview({
  websiteId,
  websiteName,
  previewBaseUrl,
  pages,
  initialPageId,
  isLoading = false,
  className,
}: WebsitePreviewProps) {
  const [device, setDevice] = React.useState<DeviceType>('desktop');
  const [currentPageId, setCurrentPageId] = React.useState(
    initialPageId || pages[0]?.id || ''
  );
  const [refreshKey, setRefreshKey] = React.useState(0);

  // Find current page
  const currentPage = pages.find((p) => p.id === currentPageId);
  const currentPageSlug = currentPage?.slug || '';

  // Build preview URL
  const previewUrl = `${previewBaseUrl}/${currentPageSlug}`.replace(/\/$/, '');

  const handleRefresh = () => {
    setRefreshKey((prev) => prev + 1);
  };

  const handlePageChange = (pageId: string) => {
    setCurrentPageId(pageId);
  };

  if (isLoading) {
    return <WebsitePreviewSkeleton />;
  }

  if (pages.length === 0) {
    return (
      <div className={cn('flex flex-col h-full', className)}>
        <div className="flex-1 flex flex-col items-center justify-center text-center p-8">
          <div className="h-16 w-16 rounded-full bg-muted flex items-center justify-center mb-4">
            <Settings className="h-8 w-8 text-muted-foreground" />
          </div>
          <h3 className="font-semibold text-lg mb-2">No pages to preview</h3>
          <p className="text-sm text-muted-foreground max-w-sm">
            This website doesn't have any pages yet. Create a page to see the preview.
          </p>
        </div>
      </div>
    );
  }

  return (
    <div className={cn('flex flex-col h-full', className)}>
      {/* Header */}
      <motion.div
        initial={{ opacity: 0, y: -10 }}
        animate={{ opacity: 1, y: 0 }}
        className="flex flex-col sm:flex-row sm:items-center justify-between gap-4 px-4 py-3 border-b bg-background"
      >
        <div className="flex items-center gap-4">
          <h2 className="font-semibold">Preview: {websiteName}</h2>
          <DeviceSwitcher value={device} onChange={setDevice} />
        </div>

        <div className="flex items-center gap-2">
          <Button
            variant="ghost"
            size="icon"
            className="h-8 w-8"
            onClick={handleRefresh}
          >
            <RefreshCcw className="h-4 w-4" />
          </Button>
        </div>
      </motion.div>

      {/* URL bar */}
      <div className="px-4 py-2 border-b bg-muted/30">
        <PreviewToolbar url={previewUrl} />
      </div>

      {/* Preview frame */}
      <div className="flex-1 overflow-hidden">
        <PreviewFrame
          key={refreshKey}
          url={previewUrl}
          device={device}
          className="h-full"
        />
      </div>

      {/* Page navigator */}
      <div className="flex items-center justify-between px-4 py-3 border-t bg-background">
        <PageNavigator
          pages={pages}
          currentPageId={currentPageId}
          onChange={handlePageChange}
        />
      </div>
    </div>
  );
}

function WebsitePreviewSkeleton() {
  return (
    <div className="flex flex-col h-full">
      <div className="flex items-center justify-between px-4 py-3 border-b">
        <div className="flex items-center gap-4">
          <Skeleton className="h-6 w-48" />
          <Skeleton className="h-10 w-48" />
        </div>
        <Skeleton className="h-8 w-8" />
      </div>
      <div className="px-4 py-2 border-b bg-muted/30">
        <Skeleton className="h-8 w-full" />
      </div>
      <div className="flex-1">
        <PreviewFrameSkeleton />
      </div>
      <div className="px-4 py-3 border-t">
        <Skeleton className="h-8 w-72" />
      </div>
    </div>
  );
}
