'use client';

import { cn } from '@/lib/utils';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Skeleton } from '@/components/ui/skeleton';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import { motion } from 'framer-motion';
import { useState } from 'react';
import type { CoreWebVitals } from '@/types/seo';
import { format } from 'date-fns';

interface VitalsHistoryChartProps {
  history: CoreWebVitals[];
  isLoading?: boolean;
  className?: string;
}

type MetricType = 'lcp' | 'fid' | 'cls' | 'inp' | 'ttfb';

const metricConfig: Record<MetricType, { label: string; color: string; unit: string; maxValue: number }> = {
  lcp: { label: 'LCP (ms)', color: 'bg-blue-500', unit: 'ms', maxValue: 5000 },
  fid: { label: 'FID (ms)', color: 'bg-purple-500', unit: 'ms', maxValue: 500 },
  cls: { label: 'CLS', color: 'bg-amber-500', unit: '', maxValue: 0.5 },
  inp: { label: 'INP (ms)', color: 'bg-emerald-500', unit: 'ms', maxValue: 700 },
  ttfb: { label: 'TTFB (ms)', color: 'bg-rose-500', unit: 'ms', maxValue: 2500 },
};

const getMetricValue = (vital: CoreWebVitals, metric: MetricType): number | null => {
  switch (metric) {
    case 'lcp':
      return vital.lcpValue;
    case 'fid':
      return vital.fidValue;
    case 'cls':
      return vital.clsValue;
    case 'inp':
      return vital.inpValue;
    case 'ttfb':
      return vital.ttfbValue;
    default:
      return null;
  }
};

export function VitalsHistoryChart({
  history,
  isLoading,
  className,
}: VitalsHistoryChartProps) {
  const [selectedMetric, setSelectedMetric] = useState<MetricType>('lcp');

  if (isLoading) {
    return <VitalsHistoryChartSkeleton />;
  }

  if (history.length === 0) {
    return (
      <Card className={className}>
        <CardHeader>
          <CardTitle className="text-base font-semibold">Performance History</CardTitle>
        </CardHeader>
        <CardContent>
          <div className="text-center py-8">
            <p className="text-sm text-muted-foreground">
              No historical data available. Measure your Core Web Vitals to start tracking.
            </p>
          </div>
        </CardContent>
      </Card>
    );
  }

  const config = metricConfig[selectedMetric];
  const sortedHistory = [...history].sort(
    (a, b) => new Date(a.measuredAt).getTime() - new Date(b.measuredAt).getTime()
  );
  const displayData = sortedHistory.slice(-30);
  const chartHeight = 200;

  const maxValue = Math.max(
    config.maxValue,
    ...displayData.map((h) => getMetricValue(h, selectedMetric) || 0)
  );

  return (
    <motion.div
      initial={{ opacity: 0, y: 10 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.3 }}
    >
      <Card className={cn('hover:shadow-md transition-shadow', className)}>
        <CardHeader className="pb-2">
          <div className="flex items-center justify-between">
            <CardTitle className="text-base font-semibold">Performance History</CardTitle>
            <Select
              value={selectedMetric}
              onValueChange={(v) => setSelectedMetric(v as MetricType)}
            >
              <SelectTrigger className="w-[140px] h-8">
                <SelectValue />
              </SelectTrigger>
              <SelectContent>
                {Object.entries(metricConfig).map(([key, c]) => (
                  <SelectItem key={key} value={key}>
                    {c.label}
                  </SelectItem>
                ))}
              </SelectContent>
            </Select>
          </div>
        </CardHeader>
        <CardContent>
          <div className="relative" style={{ height: chartHeight }}>
            {/* Y-axis labels */}
            <div className="absolute left-0 top-0 bottom-0 flex flex-col justify-between text-xs text-muted-foreground w-12">
              <span>{config.unit === '' ? maxValue.toFixed(2) : Math.round(maxValue)}{config.unit}</span>
              <span>{config.unit === '' ? (maxValue / 2).toFixed(2) : Math.round(maxValue / 2)}{config.unit}</span>
              <span>0</span>
            </div>

            {/* Chart area */}
            <div className="ml-14 h-full relative">
              {/* Grid lines */}
              <div className="absolute inset-0 flex flex-col justify-between pointer-events-none">
                {[0, 1, 2].map((i) => (
                  <div key={i} className="border-t border-gray-100" />
                ))}
              </div>

              {/* Line chart with points */}
              <svg className="absolute inset-0 w-full h-full overflow-visible">
                {/* Line */}
                <motion.path
                  d={displayData
                    .map((item, index) => {
                      const value = getMetricValue(item, selectedMetric);
                      if (value === null) return '';
                      const x = (index / (displayData.length - 1 || 1)) * 100;
                      const y = 100 - (value / maxValue) * 100;
                      return `${index === 0 ? 'M' : 'L'} ${x}% ${y}%`;
                    })
                    .join(' ')}
                  fill="none"
                  stroke="currentColor"
                  strokeWidth="2"
                  className={cn('text-blue-500', config.color.replace('bg-', 'text-'))}
                  initial={{ pathLength: 0 }}
                  animate={{ pathLength: 1 }}
                  transition={{ duration: 1, ease: 'easeInOut' }}
                />

                {/* Points */}
                {displayData.map((item, index) => {
                  const value = getMetricValue(item, selectedMetric);
                  if (value === null) return null;
                  const x = (index / (displayData.length - 1 || 1)) * 100;
                  const y = 100 - (value / maxValue) * 100;

                  return (
                    <motion.circle
                      key={item.id}
                      cx={`${x}%`}
                      cy={`${y}%`}
                      r="4"
                      className={cn(
                        'fill-current',
                        config.color.replace('bg-', 'text-')
                      )}
                      initial={{ scale: 0 }}
                      animate={{ scale: 1 }}
                      transition={{ duration: 0.3, delay: index * 0.02 }}
                    >
                      <title>
                        {format(new Date(item.measuredAt), 'MMM d, yyyy HH:mm')}
                        {'\n'}
                        {config.unit === '' ? value.toFixed(3) : Math.round(value)}{config.unit}
                      </title>
                    </motion.circle>
                  );
                })}
              </svg>

              {/* X-axis labels */}
              <div className="absolute -bottom-6 left-0 right-0 flex justify-between text-xs text-muted-foreground">
                {displayData.length > 0 && (
                  <>
                    <span>{format(new Date(displayData[0].measuredAt), 'MMM d')}</span>
                    {displayData.length > 1 && (
                      <span>
                        {format(new Date(displayData[displayData.length - 1].measuredAt), 'MMM d')}
                      </span>
                    )}
                  </>
                )}
              </div>
            </div>
          </div>
        </CardContent>
      </Card>
    </motion.div>
  );
}

export function VitalsHistoryChartSkeleton() {
  return (
    <Card>
      <CardHeader className="pb-2">
        <div className="flex items-center justify-between">
          <Skeleton className="h-5 w-36" />
          <Skeleton className="h-8 w-32" />
        </div>
      </CardHeader>
      <CardContent>
        <Skeleton className="h-52 w-full" />
      </CardContent>
    </Card>
  );
}
