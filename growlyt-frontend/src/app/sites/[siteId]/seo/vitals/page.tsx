'use client';

import * as React from 'react';
import { useParams } from 'next/navigation';
import Link from 'next/link';
import { motion } from 'framer-motion';
import {
  ArrowLeft,
  RefreshCw,
  ChevronRight,
  Gauge,
  MousePointerClick,
  Move,
  Image,
  Clock,
  CheckCircle2,
  AlertTriangle,
  XCircle,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Skeleton } from '@/components/ui/skeleton';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Progress } from '@/components/ui/progress';
import { Badge } from '@/components/ui/badge';
import {
  useUnifiedSite,
  useLatestExternalSeoAudit,
} from '@/lib/hooks/useUnifiedSites';
import { cn } from '@/lib/utils';

type VitalRating = 'good' | 'needs-improvement' | 'poor' | null;

interface VitalMetric {
  name: string;
  value: number | null;
  unit: string;
  rating: VitalRating;
  description: string;
  icon: typeof Gauge;
  goodThreshold: number;
  poorThreshold: number;
}

const ratingConfig: Record<NonNullable<VitalRating>, { color: string; bgColor: string; icon: typeof CheckCircle2 }> = {
  good: { color: 'text-emerald-600', bgColor: 'bg-emerald-100 dark:bg-emerald-900/30', icon: CheckCircle2 },
  'needs-improvement': { color: 'text-amber-600', bgColor: 'bg-amber-100 dark:bg-amber-900/30', icon: AlertTriangle },
  poor: { color: 'text-red-600', bgColor: 'bg-red-100 dark:bg-red-900/30', icon: XCircle },
};

export default function ExternalSiteVitalsPage() {
  const params = useParams();
  const siteId = params.siteId as string;

  const { data: site, isLoading: isLoadingSite } = useUnifiedSite(siteId);
  const { data: latestAudit, isLoading: isLoadingAudit, refetch } = useLatestExternalSeoAudit(siteId);

  // Extract vitals from audit data (these would come from PageSpeed API in a real implementation)
  const vitals: VitalMetric[] = React.useMemo(() => {
    const performanceScore = latestAudit?.scores?.performance || 0;

    // Simulated vitals based on performance score (in a real app, these would come from the API)
    return [
      {
        name: 'Largest Contentful Paint (LCP)',
        value: performanceScore > 0 ? Math.max(0.5, 4 - (performanceScore / 100) * 3) : null,
        unit: 's',
        rating: performanceScore >= 80 ? 'good' : performanceScore >= 50 ? 'needs-improvement' : 'poor',
        description: 'Measures loading performance. Should occur within 2.5 seconds.',
        icon: Image,
        goodThreshold: 2.5,
        poorThreshold: 4,
      },
      {
        name: 'First Input Delay (FID)',
        value: performanceScore > 0 ? Math.max(10, 300 - (performanceScore / 100) * 250) : null,
        unit: 'ms',
        rating: performanceScore >= 80 ? 'good' : performanceScore >= 50 ? 'needs-improvement' : 'poor',
        description: 'Measures interactivity. Should be less than 100 milliseconds.',
        icon: MousePointerClick,
        goodThreshold: 100,
        poorThreshold: 300,
      },
      {
        name: 'Cumulative Layout Shift (CLS)',
        value: performanceScore > 0 ? Math.max(0, 0.25 - (performanceScore / 100) * 0.2) : null,
        unit: '',
        rating: performanceScore >= 80 ? 'good' : performanceScore >= 50 ? 'needs-improvement' : 'poor',
        description: 'Measures visual stability. Should be less than 0.1.',
        icon: Move,
        goodThreshold: 0.1,
        poorThreshold: 0.25,
      },
      {
        name: 'Time to First Byte (TTFB)',
        value: performanceScore > 0 ? Math.max(100, 800 - (performanceScore / 100) * 600) : null,
        unit: 'ms',
        rating: performanceScore >= 80 ? 'good' : performanceScore >= 50 ? 'needs-improvement' : 'poor',
        description: 'Server response time. Should be less than 200ms.',
        icon: Clock,
        goodThreshold: 200,
        poorThreshold: 600,
      },
    ];
  }, [latestAudit]);

  const overallRating = React.useMemo(() => {
    if (!latestAudit?.performanceScore) return null;
    if (latestAudit.performanceScore >= 80) return 'good';
    if (latestAudit.performanceScore >= 50) return 'needs-improvement';
    return 'poor';
  }, [latestAudit]);

  if (isLoadingSite) {
    return <VitalsPageSkeleton />;
  }

  if (!site) {
    return (
      <div className="text-center py-12">
        <h2 className="text-xl font-semibold mb-2">Site not found</h2>
        <Button asChild>
          <Link href="/seo">
            <ArrowLeft className="h-4 w-4 mr-2" />
            Back to SEO
          </Link>
        </Button>
      </div>
    );
  }

  return (
    <div className="container max-w-6xl mx-auto py-8 px-4 space-y-6">
      {/* Breadcrumb */}
      <div className="flex items-center gap-2 text-sm text-muted-foreground">
        <Link href="/seo" className="hover:text-primary flex items-center gap-1">
          <ArrowLeft className="h-4 w-4" />
          SEO
        </Link>
        <ChevronRight className="h-4 w-4" />
        <span>{site.name}</span>
        <ChevronRight className="h-4 w-4" />
        <span className="text-foreground">Core Web Vitals</span>
      </div>

      {/* Page Header */}
      <motion.div
        initial={{ opacity: 0, y: -10 }}
        animate={{ opacity: 1, y: 0 }}
        className="flex flex-col gap-4 md:flex-row md:items-center md:justify-between"
      >
        <div>
          <h1 className="text-2xl font-bold tracking-tight">Core Web Vitals</h1>
          <p className="text-muted-foreground">
            Performance metrics for {site.name}
          </p>
        </div>

        <Button
          variant="outline"
          onClick={() => refetch()}
          className="gap-2"
        >
          <RefreshCw className="h-4 w-4" />
          Refresh
        </Button>
      </motion.div>

      {/* Overall Rating Card */}
      {overallRating && (
        <motion.div
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.05 }}
        >
          <Card className={cn(
            'bg-gradient-to-r border-l-4',
            overallRating === 'good' && 'from-emerald-50 to-emerald-100/50 dark:from-emerald-950/20 dark:to-emerald-900/10 border-l-emerald-500',
            overallRating === 'needs-improvement' && 'from-amber-50 to-amber-100/50 dark:from-amber-950/20 dark:to-amber-900/10 border-l-amber-500',
            overallRating === 'poor' && 'from-red-50 to-red-100/50 dark:from-red-950/20 dark:to-red-900/10 border-l-red-500'
          )}>
            <CardContent className="py-6">
              <div className="flex items-center justify-between">
                <div>
                  <p className="text-sm text-muted-foreground mb-1">Overall Performance</p>
                  <div className="flex items-center gap-3">
                    <Badge
                      variant="outline"
                      className={cn(
                        'text-sm px-3 py-1',
                        ratingConfig[overallRating].color,
                        ratingConfig[overallRating].bgColor
                      )}
                    >
                      {overallRating === 'good' && 'Good'}
                      {overallRating === 'needs-improvement' && 'Needs Improvement'}
                      {overallRating === 'poor' && 'Poor'}
                    </Badge>
                    <span className="text-2xl font-bold">
                      {latestAudit?.performanceScore}/100
                    </span>
                  </div>
                </div>
                {latestAudit?.auditedAt && (
                  <div className="text-right">
                    <p className="text-xs text-muted-foreground">Last measured</p>
                    <p className="text-sm font-medium">
                      {new Date(latestAudit.auditedAt).toLocaleDateString('en-US', {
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
      )}

      {/* Vitals Grid */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.1 }}
        className="grid gap-4 md:grid-cols-2"
      >
        {isLoadingAudit ? (
          Array.from({ length: 4 }).map((_, i) => (
            <Skeleton key={i} className="h-40" />
          ))
        ) : (
          vitals.map((vital) => {
            const Icon = vital.icon;
            const rating = vital.rating;
            const config = rating ? ratingConfig[rating] : null;
            const RatingIcon = config?.icon || CheckCircle2;

            return (
              <Card key={vital.name}>
                <CardHeader className="pb-2">
                  <div className="flex items-start justify-between">
                    <div className="flex items-center gap-3">
                      <div className="p-2 rounded-lg bg-muted">
                        <Icon className="h-5 w-5 text-muted-foreground" />
                      </div>
                      <div>
                        <CardTitle className="text-sm font-medium">{vital.name}</CardTitle>
                      </div>
                    </div>
                    {config && (
                      <RatingIcon className={cn('h-5 w-5', config.color)} />
                    )}
                  </div>
                </CardHeader>
                <CardContent>
                  <div className="space-y-3">
                    <div className="flex items-end gap-1">
                      <span className={cn(
                        'text-3xl font-bold',
                        config?.color || 'text-muted-foreground'
                      )}>
                        {vital.value !== null ? vital.value.toFixed(vital.unit === '' ? 2 : vital.unit === 's' ? 1 : 0) : '--'}
                      </span>
                      <span className="text-muted-foreground mb-1">{vital.unit}</span>
                    </div>
                    <Progress
                      value={vital.value !== null ? Math.min(100, (vital.goodThreshold / vital.value) * 100) : 0}
                      className="h-2"
                    />
                    <CardDescription className="text-xs">
                      {vital.description}
                    </CardDescription>
                  </div>
                </CardContent>
              </Card>
            );
          })
        )}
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
    <div className="container max-w-6xl mx-auto py-8 px-4 space-y-6">
      <Skeleton className="h-4 w-48" />
      <div className="flex items-center justify-between">
        <div>
          <Skeleton className="h-8 w-40 mb-2" />
          <Skeleton className="h-4 w-56" />
        </div>
        <Skeleton className="h-10 w-24" />
      </div>
      <Skeleton className="h-24 w-full" />
      <div className="grid gap-4 md:grid-cols-2">
        {Array.from({ length: 4 }).map((_, i) => (
          <Skeleton key={i} className="h-40" />
        ))}
      </div>
    </div>
  );
}
