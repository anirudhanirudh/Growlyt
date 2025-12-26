'use client';

import { cn } from '@/lib/utils';
import { Badge } from '@/components/ui/badge';
import { CheckCircle, AlertTriangle, XCircle } from 'lucide-react';
import type { WebVitalsRating } from '@/types/seo';

interface VitalsRatingBadgeProps {
  rating: WebVitalsRating | null;
  size?: 'sm' | 'default' | 'lg';
  showIcon?: boolean;
  className?: string;
}

const ratingConfig: Record<
  WebVitalsRating,
  { label: string; color: string; bgColor: string; Icon: typeof CheckCircle }
> = {
  GOOD: {
    label: 'Good',
    color: 'text-emerald-700',
    bgColor: 'bg-emerald-100 hover:bg-emerald-200',
    Icon: CheckCircle,
  },
  NEEDS_IMPROVEMENT: {
    label: 'Needs Improvement',
    color: 'text-amber-700',
    bgColor: 'bg-amber-100 hover:bg-amber-200',
    Icon: AlertTriangle,
  },
  POOR: {
    label: 'Poor',
    color: 'text-red-700',
    bgColor: 'bg-red-100 hover:bg-red-200',
    Icon: XCircle,
  },
};

export function VitalsRatingBadge({
  rating,
  size = 'default',
  showIcon = true,
  className,
}: VitalsRatingBadgeProps) {
  if (!rating) {
    return (
      <Badge variant="secondary" className={cn('text-gray-500 bg-gray-100', className)}>
        No data
      </Badge>
    );
  }

  const config = ratingConfig[rating];

  return (
    <Badge
      variant="secondary"
      className={cn(
        'gap-1 font-medium',
        config.color,
        config.bgColor,
        size === 'sm' && 'text-xs px-1.5 py-0',
        size === 'lg' && 'text-sm px-3 py-1',
        className
      )}
    >
      {showIcon && <config.Icon className={cn('h-3.5 w-3.5', size === 'sm' && 'h-3 w-3')} />}
      {config.label}
    </Badge>
  );
}

export function VitalsRatingDot({ rating }: { rating: WebVitalsRating | null }) {
  const dotColors: Record<WebVitalsRating, string> = {
    GOOD: 'bg-emerald-500',
    NEEDS_IMPROVEMENT: 'bg-amber-500',
    POOR: 'bg-red-500',
  };

  return (
    <span
      className={cn(
        'inline-block h-2.5 w-2.5 rounded-full',
        rating ? dotColors[rating] : 'bg-gray-300'
      )}
    />
  );
}
