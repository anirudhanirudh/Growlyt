'use client';

import { cn } from '@/lib/utils';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Skeleton } from '@/components/ui/skeleton';
import { VitalsRatingBadge } from '../shared/VitalsRatingBadge';
import { motion } from 'framer-motion';
import { Tooltip, TooltipContent, TooltipProvider, TooltipTrigger } from '@/components/ui/tooltip';
import { Info } from 'lucide-react';
import type { CoreWebVitals, WebVitalsRating } from '@/types/seo';

interface VitalsOverviewCardsProps {
  vitals: CoreWebVitals | null;
  isLoading?: boolean;
  className?: string;
}

interface VitalMetric {
  key: string;
  label: string;
  description: string;
  getValue: (v: CoreWebVitals) => number | null;
  getRating: (v: CoreWebVitals) => WebVitalsRating | null;
  unit: string;
  thresholds: { good: string; needsImprovement: string; poor: string };
}

const vitalMetrics: VitalMetric[] = [
  {
    key: 'lcp',
    label: 'LCP',
    description: 'Largest Contentful Paint - measures loading performance',
    getValue: (v) => v.lcpValue,
    getRating: (v) => v.lcpRating,
    unit: 's',
    thresholds: { good: '< 2.5s', needsImprovement: '2.5-4s', poor: '> 4s' },
  },
  {
    key: 'fid',
    label: 'FID',
    description: 'First Input Delay - measures interactivity',
    getValue: (v) => v.fidValue,
    getRating: (v) => v.fidRating,
    unit: 'ms',
    thresholds: { good: '< 100ms', needsImprovement: '100-300ms', poor: '> 300ms' },
  },
  {
    key: 'cls',
    label: 'CLS',
    description: 'Cumulative Layout Shift - measures visual stability',
    getValue: (v) => v.clsValue,
    getRating: (v) => v.clsRating,
    unit: '',
    thresholds: { good: '< 0.1', needsImprovement: '0.1-0.25', poor: '> 0.25' },
  },
  {
    key: 'inp',
    label: 'INP',
    description: 'Interaction to Next Paint - measures responsiveness',
    getValue: (v) => v.inpValue,
    getRating: (v) => v.inpRating,
    unit: 'ms',
    thresholds: { good: '< 200ms', needsImprovement: '200-500ms', poor: '> 500ms' },
  },
  {
    key: 'ttfb',
    label: 'TTFB',
    description: 'Time to First Byte - measures server response time',
    getValue: (v) => v.ttfbValue,
    getRating: (v) => v.ttfbRating,
    unit: 'ms',
    thresholds: { good: '< 800ms', needsImprovement: '800-1800ms', poor: '> 1800ms' },
  },
];

function formatValue(value: number | null, unit: string): string {
  if (value === null) return '-';
  if (unit === 's') return `${(value / 1000).toFixed(2)}${unit}`;
  if (unit === 'ms') return `${Math.round(value)}${unit}`;
  return value.toFixed(3);
}

export function VitalsOverviewCards({
  vitals,
  isLoading,
  className,
}: VitalsOverviewCardsProps) {
  if (isLoading) {
    return (
      <div className={cn('grid gap-4 md:grid-cols-3 lg:grid-cols-5', className)}>
        {Array.from({ length: 5 }).map((_, i) => (
          <VitalsCardSkeleton key={i} />
        ))}
      </div>
    );
  }

  if (!vitals) {
    return (
      <div className={cn('grid gap-4 md:grid-cols-3 lg:grid-cols-5', className)}>
        {vitalMetrics.map((metric) => (
          <VitalCard key={metric.key} metric={metric} value={null} rating={null} />
        ))}
      </div>
    );
  }

  return (
    <div className={cn('grid gap-4 md:grid-cols-3 lg:grid-cols-5', className)}>
      {vitalMetrics.map((metric, index) => (
        <motion.div
          key={metric.key}
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.3, delay: index * 0.05 }}
        >
          <VitalCard
            metric={metric}
            value={metric.getValue(vitals)}
            rating={metric.getRating(vitals)}
          />
        </motion.div>
      ))}
    </div>
  );
}

function VitalCard({
  metric,
  value,
  rating,
}: {
  metric: VitalMetric;
  value: number | null;
  rating: WebVitalsRating | null;
}) {
  const ratingColors: Record<WebVitalsRating, string> = {
    GOOD: 'border-l-emerald-500',
    NEEDS_IMPROVEMENT: 'border-l-amber-500',
    POOR: 'border-l-red-500',
  };

  return (
    <TooltipProvider>
      <Card
        className={cn(
          'border-l-4 hover:shadow-md transition-shadow',
          rating ? ratingColors[rating] : 'border-l-gray-300'
        )}
      >
        <CardHeader className="pb-2">
          <div className="flex items-center justify-between">
            <CardTitle className="text-sm font-medium flex items-center gap-2">
              {metric.label}
              <Tooltip>
                <TooltipTrigger>
                  <Info className="h-3.5 w-3.5 text-muted-foreground" />
                </TooltipTrigger>
                <TooltipContent className="max-w-xs">
                  <p className="font-medium mb-1">{metric.description}</p>
                  <div className="text-xs space-y-0.5">
                    <p className="text-emerald-600">Good: {metric.thresholds.good}</p>
                    <p className="text-amber-600">Needs Improvement: {metric.thresholds.needsImprovement}</p>
                    <p className="text-red-600">Poor: {metric.thresholds.poor}</p>
                  </div>
                </TooltipContent>
              </Tooltip>
            </CardTitle>
          </div>
        </CardHeader>
        <CardContent>
          <div className="space-y-2">
            <p className="text-2xl font-bold tabular-nums">
              {formatValue(value, metric.unit)}
            </p>
            <VitalsRatingBadge rating={rating} size="sm" />
          </div>
        </CardContent>
      </Card>
    </TooltipProvider>
  );
}

function VitalsCardSkeleton() {
  return (
    <Card className="border-l-4 border-l-gray-200">
      <CardHeader className="pb-2">
        <Skeleton className="h-4 w-12" />
      </CardHeader>
      <CardContent>
        <Skeleton className="h-8 w-20 mb-2" />
        <Skeleton className="h-5 w-16" />
      </CardContent>
    </Card>
  );
}
