'use client';

import * as React from 'react';
import { useParams } from 'next/navigation';
import Link from 'next/link';
import { motion } from 'framer-motion';
import { ArrowLeft, Info } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Skeleton } from '@/components/ui/skeleton';
import { Alert, AlertDescription, AlertTitle } from '@/components/ui/alert';
import { GscConnectionCard, Ga4ConnectionCard } from '@/components/seo/integrations';
import {
  useGenerateGscOAuthUrl,
  useGenerateGa4OAuthUrl,
  useDisconnectGsc,
  useDisconnectGa4,
  useSyncGscData,
  useSyncGa4Data,
} from '@/hooks/useSeo';
import {
  useWebsiteWithSeedData,
  useGscConnectionWithSeedData,
  useGa4ConnectionWithSeedData,
} from '@/hooks/useSeoWithSeedData';
import { useModuleSeedData } from '@/contexts/SeedDataContext';
import { SampleDataIndicator } from '@/components/common/SeedDataBanner';
import { useSeoStore } from '@/stores/seoStore';

export default function IntegrationsPage() {
  const params = useParams();
  const websiteId = params.websiteId as string;

  // Register this module for seed data tracking
  useModuleSeedData('Integrations');

  // Store
  const gscConnecting = useSeoStore((s) => s.gscConnecting);
  const ga4Connecting = useSeoStore((s) => s.ga4Connecting);

  // Queries - Using seed data fallback hooks
  const { data: websiteResult, isLoading: isLoadingWebsite } = useWebsiteWithSeedData(websiteId);
  const { data: gscResult, isLoading: isLoadingGsc } = useGscConnectionWithSeedData(websiteId);
  const { data: ga4Result, isLoading: isLoadingGa4 } = useGa4ConnectionWithSeedData(websiteId);

  // Extract data and seed data flags
  const website = websiteResult?.data;
  const gscConnection = gscResult?.data;
  const ga4Connection = ga4Result?.data;
  const isUsingSeedData = websiteResult?.isFromSeedData || gscResult?.isFromSeedData || ga4Result?.isFromSeedData;

  // Mutations
  const generateGscOAuthUrl = useGenerateGscOAuthUrl();
  const generateGa4OAuthUrl = useGenerateGa4OAuthUrl();
  const disconnectGsc = useDisconnectGsc();
  const disconnectGa4 = useDisconnectGa4();
  const syncGscData = useSyncGscData();
  const syncGa4Data = useSyncGa4Data();

  const handleConnectGsc = async () => {
    const redirectUri = `${window.location.origin}/oauth/gsc/callback`;
    try {
      const result = await generateGscOAuthUrl.mutateAsync({
        websiteId,
        redirectUri,
      });
      if (result.authUrl) {
        // Open OAuth popup
        const width = 500;
        const height = 600;
        const left = window.screenX + (window.outerWidth - width) / 2;
        const top = window.screenY + (window.outerHeight - height) / 2;
        window.open(
          result.authUrl,
          'gsc_oauth',
          `width=${width},height=${height},left=${left},top=${top}`
        );
      }
    } catch {
      // Error handled by mutation
    }
  };

  const handleConnectGa4 = async () => {
    const redirectUri = `${window.location.origin}/oauth/ga4/callback`;
    try {
      const result = await generateGa4OAuthUrl.mutateAsync({
        websiteId,
        redirectUri,
      });
      if (result.authUrl) {
        // Open OAuth popup
        const width = 500;
        const height = 600;
        const left = window.screenX + (window.outerWidth - width) / 2;
        const top = window.screenY + (window.outerHeight - height) / 2;
        window.open(
          result.authUrl,
          'ga4_oauth',
          `width=${width},height=${height},left=${left},top=${top}`
        );
      }
    } catch {
      // Error handled by mutation
    }
  };

  const handleDisconnectGsc = () => {
    disconnectGsc.mutate(websiteId);
  };

  const handleDisconnectGa4 = () => {
    disconnectGa4.mutate(websiteId);
  };

  const handleSyncGsc = () => {
    syncGscData.mutate(websiteId);
  };

  const handleSyncGa4 = () => {
    syncGa4Data.mutate(websiteId);
  };

  if (isLoadingWebsite) {
    return <IntegrationsPageSkeleton />;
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
      >
        <div className="flex items-center gap-2">
          <h1 className="text-2xl font-bold tracking-tight">Integrations</h1>
          {isUsingSeedData && <SampleDataIndicator />}
        </div>
        <p className="text-muted-foreground">
          Connect your Google accounts to unlock powerful SEO insights
        </p>
      </motion.div>

      {/* Info Alert */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.05 }}
      >
        <Alert>
          <Info className="h-4 w-4" />
          <AlertTitle>About integrations</AlertTitle>
          <AlertDescription>
            Connecting your Google accounts allows Growlyt to fetch real-time data about your
            website's search performance and traffic. Your credentials are stored securely and
            you can disconnect at any time.
          </AlertDescription>
        </Alert>
      </motion.div>

      {/* Connection Cards */}
      <div className="grid gap-6 lg:grid-cols-2">
        <GscConnectionCard
          connection={gscConnection ?? null}
          isLoading={isLoadingGsc}
          isConnecting={gscConnecting || generateGscOAuthUrl.isPending}
          onConnect={handleConnectGsc}
          onDisconnect={handleDisconnectGsc}
          onSync={handleSyncGsc}
        />

        <Ga4ConnectionCard
          connection={ga4Connection ?? null}
          isLoading={isLoadingGa4}
          isConnecting={ga4Connecting || generateGa4OAuthUrl.isPending}
          onConnect={handleConnectGa4}
          onDisconnect={handleDisconnectGa4}
          onSync={handleSyncGa4}
        />
      </div>

      {/* Benefits Section */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.2 }}
        className="grid gap-4 md:grid-cols-3 mt-8"
      >
        <div className="p-4 border rounded-lg">
          <h3 className="font-medium mb-2">Search Performance</h3>
          <p className="text-sm text-muted-foreground">
            Track clicks, impressions, and average position for your pages in Google Search.
          </p>
        </div>
        <div className="p-4 border rounded-lg">
          <h3 className="font-medium mb-2">Traffic Analytics</h3>
          <p className="text-sm text-muted-foreground">
            Monitor visitor sessions, page views, and engagement metrics across your site.
          </p>
        </div>
        <div className="p-4 border rounded-lg">
          <h3 className="font-medium mb-2">Indexing Control</h3>
          <p className="text-sm text-muted-foreground">
            See which pages are indexed and request indexing for new or updated content.
          </p>
        </div>
      </motion.div>
    </div>
  );
}

function IntegrationsPageSkeleton() {
  return (
    <div className="space-y-6">
      <div>
        <Skeleton className="h-8 w-32 mb-2" />
        <Skeleton className="h-4 w-64" />
      </div>
      <Skeleton className="h-20 w-full" />
      <div className="grid gap-6 lg:grid-cols-2">
        <Skeleton className="h-80" />
        <Skeleton className="h-80" />
      </div>
    </div>
  );
}
