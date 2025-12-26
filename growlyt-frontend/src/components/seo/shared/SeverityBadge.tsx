'use client';

import { cn } from '@/lib/utils';
import { Badge } from '@/components/ui/badge';
import { AlertCircle, AlertTriangle, Info, MinusCircle } from 'lucide-react';
import type { SeoIssueSeverity } from '@/types/seo';

interface SeverityBadgeProps {
  severity: SeoIssueSeverity;
  size?: 'sm' | 'default';
  showIcon?: boolean;
  className?: string;
}

const severityConfig: Record<
  SeoIssueSeverity,
  { label: string; color: string; bgColor: string; Icon: typeof AlertCircle }
> = {
  CRITICAL: {
    label: 'Critical',
    color: 'text-red-700',
    bgColor: 'bg-red-100 hover:bg-red-200',
    Icon: AlertCircle,
  },
  HIGH: {
    label: 'High',
    color: 'text-orange-700',
    bgColor: 'bg-orange-100 hover:bg-orange-200',
    Icon: AlertTriangle,
  },
  MEDIUM: {
    label: 'Medium',
    color: 'text-amber-700',
    bgColor: 'bg-amber-100 hover:bg-amber-200',
    Icon: MinusCircle,
  },
  LOW: {
    label: 'Low',
    color: 'text-blue-700',
    bgColor: 'bg-blue-100 hover:bg-blue-200',
    Icon: Info,
  },
  INFO: {
    label: 'Info',
    color: 'text-gray-700',
    bgColor: 'bg-gray-100 hover:bg-gray-200',
    Icon: Info,
  },
};

export function SeverityBadge({
  severity,
  size = 'default',
  showIcon = true,
  className,
}: SeverityBadgeProps) {
  const config = severityConfig[severity];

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

export function SeverityDot({ severity, className }: { severity: SeoIssueSeverity; className?: string }) {
  const dotColors: Record<SeoIssueSeverity, string> = {
    CRITICAL: 'bg-red-500',
    HIGH: 'bg-orange-500',
    MEDIUM: 'bg-amber-500',
    LOW: 'bg-blue-500',
    INFO: 'bg-gray-400',
  };

  return (
    <span
      className={cn('inline-block h-2 w-2 rounded-full', dotColors[severity], className)}
      title={severityConfig[severity].label}
    />
  );
}
