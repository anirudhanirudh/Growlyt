'use client';

import { cn } from '@/lib/utils';
import { Badge } from '@/components/ui/badge';
import { Check, Search, Clock, XCircle, HelpCircle, Ban } from 'lucide-react';
import type { IndexState } from '@/types/seo';

interface IndexStateBadgeProps {
  state: IndexState;
  size?: 'sm' | 'default';
  showIcon?: boolean;
  className?: string;
}

const stateConfig: Record<
  IndexState,
  { label: string; color: string; bgColor: string; Icon: typeof Check }
> = {
  INDEXED: {
    label: 'Indexed',
    color: 'text-emerald-700',
    bgColor: 'bg-emerald-100 hover:bg-emerald-200',
    Icon: Check,
  },
  DISCOVERED: {
    label: 'Discovered',
    color: 'text-blue-700',
    bgColor: 'bg-blue-100 hover:bg-blue-200',
    Icon: Search,
  },
  CRAWLED: {
    label: 'Crawled',
    color: 'text-cyan-700',
    bgColor: 'bg-cyan-100 hover:bg-cyan-200',
    Icon: Search,
  },
  NOT_INDEXED: {
    label: 'Not Indexed',
    color: 'text-red-700',
    bgColor: 'bg-red-100 hover:bg-red-200',
    Icon: XCircle,
  },
  PENDING: {
    label: 'Pending',
    color: 'text-amber-700',
    bgColor: 'bg-amber-100 hover:bg-amber-200',
    Icon: Clock,
  },
  EXCLUDED: {
    label: 'Excluded',
    color: 'text-gray-700',
    bgColor: 'bg-gray-100 hover:bg-gray-200',
    Icon: Ban,
  },
};

export function IndexStateBadge({
  state,
  size = 'default',
  showIcon = true,
  className,
}: IndexStateBadgeProps) {
  const config = stateConfig[state];

  return (
    <Badge
      variant="secondary"
      className={cn(
        'gap-1 font-medium',
        config.color,
        config.bgColor,
        size === 'sm' && 'text-xs px-1.5 py-0',
        className
      )}
    >
      {showIcon && <config.Icon className={cn('h-3 w-3', size === 'sm' && 'h-2.5 w-2.5')} />}
      {config.label}
    </Badge>
  );
}
