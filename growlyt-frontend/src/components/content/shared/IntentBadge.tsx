'use client';

import { Badge } from '@/components/ui/badge';
import { cn } from '@/lib/utils';
import { Info, ShoppingCart, CreditCard, Navigation } from 'lucide-react';
import type { SearchIntent } from '@/types/content';

interface IntentBadgeProps {
  intent: SearchIntent | null | undefined;
  showIcon?: boolean;
  size?: 'sm' | 'default';
}

const intentConfig: Record<SearchIntent, { label: string; icon: typeof Info; className: string }> = {
  INFORMATIONAL: {
    label: 'Informational',
    icon: Info,
    className: 'bg-blue-100 text-blue-700 hover:bg-blue-100',
  },
  COMMERCIAL: {
    label: 'Commercial',
    icon: ShoppingCart,
    className: 'bg-purple-100 text-purple-700 hover:bg-purple-100',
  },
  TRANSACTIONAL: {
    label: 'Transactional',
    icon: CreditCard,
    className: 'bg-green-100 text-green-700 hover:bg-green-100',
  },
  NAVIGATIONAL: {
    label: 'Navigational',
    icon: Navigation,
    className: 'bg-amber-100 text-amber-700 hover:bg-amber-100',
  },
};

export function IntentBadge({ intent, showIcon = true, size = 'default' }: IntentBadgeProps) {
  if (!intent) {
    return (
      <Badge
        variant="secondary"
        className={cn(
          'bg-gray-100 text-gray-500 hover:bg-gray-100 gap-1',
          size === 'sm' && 'text-xs px-1.5 py-0'
        )}
      >
        Unknown
      </Badge>
    );
  }
  const config = intentConfig[intent];
  const Icon = config.icon;

  return (
    <Badge
      variant="secondary"
      className={cn(
        config.className,
        'gap-1',
        size === 'sm' && 'text-xs px-1.5 py-0'
      )}
    >
      {showIcon && <Icon className={cn('h-3 w-3', size === 'sm' && 'h-2.5 w-2.5')} />}
      {config.label}
    </Badge>
  );
}
