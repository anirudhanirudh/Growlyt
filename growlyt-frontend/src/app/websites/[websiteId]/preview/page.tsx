'use client';

import * as React from 'react';
import { useParams, useRouter } from 'next/navigation';
import Link from 'next/link';
import { motion } from 'framer-motion';
import { ArrowLeft } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Skeleton } from '@/components/ui/skeleton';
import { WebsitePreview } from '@/components/website/preview';
import { useWebsite, useAllPages, usePreviewUrl } from '@/hooks/website';

export default function WebsitePreviewPage() {
  const params = useParams();
  const router = useRouter();
  const websiteId = params.websiteId as string;

  const { data: website, isLoading: isLoadingWebsite } = useWebsite(websiteId);
  const { data: pages, isLoading: isLoadingPages } = useAllPages(websiteId);
  const { data: previewUrlData, isLoading: isLoadingPreviewUrl } = usePreviewUrl(websiteId);

  const isLoading = isLoadingWebsite || isLoadingPages || isLoadingPreviewUrl;

  if (isLoading) {
    return <PreviewPageSkeleton />;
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

  // Construct preview base URL
  const previewBaseUrl = previewUrlData?.url ||
    (website.subdomain ? `https://${website.subdomain}.growlyt.site` : '') ||
    (website.customDomain ? `https://${website.customDomain}` : '') ||
    `https://preview.growlyt.site/${websiteId}`;

  return (
    <div className="flex flex-col h-[calc(100vh-4rem)]">
      {/* Header */}
      <motion.div
        initial={{ opacity: 0, y: -10 }}
        animate={{ opacity: 1, y: 0 }}
        className="flex items-center gap-4 px-4 py-3 border-b bg-background"
      >
        <Button variant="ghost" size="sm" asChild>
          <Link href={`/websites/${websiteId}`}>
            <ArrowLeft className="h-4 w-4" />
          </Link>
        </Button>
        <div>
          <h1 className="text-lg font-semibold">{website.name}</h1>
          <p className="text-sm text-muted-foreground">Website Preview</p>
        </div>
      </motion.div>

      {/* Preview */}
      <div className="flex-1 overflow-hidden">
        <WebsitePreview
          websiteId={websiteId}
          websiteName={website.name}
          previewBaseUrl={previewBaseUrl}
          pages={pages || []}
          className="h-full"
        />
      </div>
    </div>
  );
}

function PreviewPageSkeleton() {
  return (
    <div className="flex flex-col h-[calc(100vh-4rem)]">
      <div className="flex items-center gap-4 px-4 py-3 border-b">
        <Skeleton className="h-8 w-8" />
        <div>
          <Skeleton className="h-5 w-48 mb-1" />
          <Skeleton className="h-4 w-32" />
        </div>
      </div>
      <div className="flex-1 flex flex-col">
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
        <div className="flex-1 flex items-center justify-center">
          <Skeleton className="w-3/4 h-3/4 rounded-lg" />
        </div>
        <div className="px-4 py-3 border-t">
          <Skeleton className="h-8 w-72" />
        </div>
      </div>
    </div>
  );
}
