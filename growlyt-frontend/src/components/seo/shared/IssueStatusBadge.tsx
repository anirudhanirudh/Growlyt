'use client';

import { cn } from '@/lib/utils';
import { Badge } from '@/components/ui/badge';
import { Check, Clock, AlertCircle, Ban, XCircle } from 'lucide-react';
import type { SeoIssueStatus } from '@/types/seo';

interface IssueStatusBadgeProps {
  status: SeoIssueStatus;
  size?: 'sm' | 'default';
  showIcon?: boolean;
  className?: string;
}

const statusConfig: Record<
  SeoIssueStatus,
  { label: string; color: string; bgColor: string; Icon: typeof Check }
> = {
  OPEN: {
    label: 'Open',
    color: 'text-red-700',
    bgColor: 'bg-red-100 hover:bg-red-200',
    Icon: AlertCircle,
  },
  IN_PROGRESS: {
    label: 'In Progress',
    color: 'text-blue-700',
    bgColor: 'bg-blue-100 hover:bg-blue-200',
    Icon: Clock,
  },
  FIXED: {
    label: 'Fixed',
    color: 'text-emerald-700',
    bgColor: 'bg-emerald-100 hover:bg-emerald-200',
    Icon: Check,
  },
  IGNORED: {
    label: 'Ignored',
    color: 'text-gray-700',
    bgColor: 'bg-gray-100 hover:bg-gray-200',
    Icon: Ban,
  },
  WONT_FIX: {
    label: "Won't Fix",
    color: 'text-slate-700',
    bgColor: 'bg-slate-100 hover:bg-slate-200',
    Icon: XCircle,
  },
};

export function IssueStatusBadge({
  status,
  size = 'default',
  showIcon = true,
  className,
}: IssueStatusBadgeProps) {
  const config = statusConfig[status];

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
