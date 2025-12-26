'use client';

import * as React from 'react';
import { useParams } from 'next/navigation';
import Link from 'next/link';
import { motion } from 'framer-motion';
import { ArrowLeft, RefreshCw, Smartphone, Monitor, Play } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Skeleton } from '@/components/ui/skeleton';
import { Tabs, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { VitalsOverviewCards, VitalsHistoryChart } from '@/components/seo/vitals';
import { VitalsRatingBadge } from '@/components/seo/shared/VitalsRatingBadge';
import {
  useLatestVitals,
  useVitalsHistory,
  useMeasureVitals,
  useMeasureAllVitals,
} from '@/hooks/useSeo';
import { useWebsite } from '@/hooks/website';
import type { DeviceType } from '@/types/seo';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';

export default function CoreWebVitalsPage() {
  const params = useParams();
  const websiteId = params.websiteId as string;
  const [deviceType, setDeviceType] = React.useState<DeviceType>('MOBILE');

  // Queries
  const { data: website, isLoading: isLoadingWebsite } = useWebsite(websiteId);
  const { data: vitals, isLoading: isLoadingVitals, refetch: refetchVitals } = useLatestVitals(
    websiteId,
    deviceType
  );
  const { data: history, isLoading: isLoadingHistory } = useVitalsHistory(
    websiteId,
    deviceType,
    30
  );

  // Mutations
  const measureVitalsMutation = useMeasureVitals();
  const measureAllMutation = useMeasureAllVitals();

  const handleMeasure = () => {
    measureVitalsMutation.mutate(
      { websiteId, deviceType },
      {
        onSuccess: () => {
          refetchVitals();
        },
      }
    );
  };

  const handleMeasureAll = () => {
    measureAllMutation.mutate(websiteId);
  };

  if (isLoadingWebsite) {
    return <VitalsPageSkeleton />;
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
          <h1 className="text-2xl font-bold tracking-tight">Core Web Vitals</h1>
          <p className="text-muted-foreground">
            Monitor your website's performance metrics
          </p>
        </div>

        <div className="flex items-center gap-3">
          {/* Device Toggle */}
          <Tabs value={deviceType} onValueChange={(v) => setDeviceType(v as DeviceType)}>
            <TabsList>
              <TabsTrigger value="MOBILE" className="gap-2">
                <Smartphone className="h-4 w-4" />
                Mobile
              </TabsTrigger>
              <TabsTrigger value="DESKTOP" className="gap-2">
                <Monitor className="h-4 w-4" />
                Desktop
              </TabsTrigger>
            </TabsList>
          </Tabs>

          <Button
            variant="outline"
            onClick={handleMeasure}
            disabled={measureVitalsMutation.isPending}
            className="gap-2"
          >
            {measureVitalsMutation.isPending ? (
              <RefreshCw className="h-4 w-4 animate-spin" />
            ) : (
              <Play className="h-4 w-4" />
            )}
            Measure Now
          </Button>
        </div>
      </motion.div>

      {/* Overall Rating Card */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.05 }}
      >
        <Card className="bg-gradient-to-r from-primary/5 to-primary/10 border-primary/20">
          <CardContent className="py-6">
            <div className="flex items-center justify-between">
              <div>
                <p className="text-sm text-muted-foreground mb-1">Overall Assessment</p>
                <div className="flex items-center gap-3">
                  <VitalsRatingBadge rating={vitals?.overallRating ?? null} size="lg" />
                  <p className="text-sm text-muted-foreground">
                    Based on {deviceType.toLowerCase()} field data
                  </p>
                </div>
              </div>
              {vitals?.measuredAt && (
                <div className="text-right">
                  <p className="text-xs text-muted-foreground">Last measured</p>
                  <p className="text-sm font-medium">
                    {new Date(vitals.measuredAt).toLocaleDateString('en-US', {
                      month: 'short',
                      day: 'numeric',
                      hour: '2-digit',
                      minute: '2-digit',
                    })}
                  </p>
                </div>
              )}
            </div>
          </CardContent>
        </Card>
      </motion.div>

      {/* Vitals Cards */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.1 }}
      >
        <VitalsOverviewCards vitals={vitals ?? null} isLoading={isLoadingVitals} />
      </motion.div>

      {/* History Chart */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.15 }}
      >
        <VitalsHistoryChart history={history ?? []} isLoading={isLoadingHistory} />
      </motion.div>

      {/* Info Section */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.2 }}
        className="grid gap-4 md:grid-cols-3"
      >
        <Card>
          <CardHeader className="pb-2">
            <CardTitle className="text-sm font-medium text-emerald-700">Good</CardTitle>
          </CardHeader>
          <CardContent>
            <p className="text-sm text-muted-foreground">
              Your page provides a great user experience. Keep monitoring to maintain performance.
            </p>
          </CardContent>
        </Card>
        <Card>
          <CardHeader className="pb-2">
            <CardTitle className="text-sm font-medium text-amber-700">Needs Improvement</CardTitle>
          </CardHeader>
          <CardContent>
            <p className="text-sm text-muted-foreground">
              Performance could be better. Review recommendations to optimize loading and interactivity.
            </p>
          </CardContent>
        </Card>
        <Card>
          <CardHeader className="pb-2">
            <CardTitle className="text-sm font-medium text-red-700">Poor</CardTitle>
          </CardHeader>
          <CardContent>
            <p className="text-sm text-muted-foreground">
              Significant improvements needed. Users may experience frustration. Prioritize optimization.
            </p>
          </CardContent>
        </Card>
      </motion.div>
    </div>
  );
}

function VitalsPageSkeleton() {
  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <Skeleton className="h-8 w-40 mb-2" />
          <Skeleton className="h-4 w-56" />
        </div>
        <div className="flex gap-3">
          <Skeleton className="h-10 w-48" />
          <Skeleton className="h-10 w-32" />
        </div>
      </div>
      <Skeleton className="h-24 w-full" />
      <div className="grid gap-4 md:grid-cols-3 lg:grid-cols-5">
        {Array.from({ length: 5 }).map((_, i) => (
          <Skeleton key={i} className="h-32" />
        ))}
      </div>
      <Skeleton className="h-64 w-full" />
    </div>
  );
}
