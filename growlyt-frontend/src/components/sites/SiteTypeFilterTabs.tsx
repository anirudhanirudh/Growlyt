'use client';

import * as React from 'react';
import { motion } from 'framer-motion';
import { cn } from '@/lib/utils';
import type { HostingType } from '@/types/unified-sites';

type FilterType = 'ALL' | HostingType;

interface SiteTypeFilterTabsProps {
  activeFilter: FilterType;
  onFilterChange: (filter: FilterType) => void;
  counts: {
    all: number;
    growlyt: number;
    external: number;
  };
  className?: string;
}

interface TabConfig {
  value: FilterType;
  label: string;
  getCount: (counts: SiteTypeFilterTabsProps['counts']) => number;
}

const tabs: TabConfig[] = [
  { value: 'ALL', label: 'All Sites', getCount: (c) => c.all },
  { value: 'GROWLYT', label: 'Growlyt Hosted', getCount: (c) => c.growlyt },
  { value: 'EXTERNAL', label: 'External', getCount: (c) => c.external },
];

export function SiteTypeFilterTabs({
  activeFilter,
  onFilterChange,
  counts,
  className,
}: SiteTypeFilterTabsProps) {
  return (
    <div
      className={cn(
        'inline-flex h-10 items-center justify-center rounded-lg bg-muted p-1 text-muted-foreground',
        className
      )}
      role="tablist"
      aria-label="Filter sites by type"
    >
      {tabs.map((tab) => {
        const isActive = activeFilter === tab.value;
        const count = tab.getCount(counts);

        return (
          <button
            key={tab.value}
            role="tab"
            aria-selected={isActive}
            aria-controls={`${tab.value.toLowerCase()}-panel`}
            onClick={() => onFilterChange(tab.value)}
            className={cn(
              'relative inline-flex items-center justify-center whitespace-nowrap rounded-md px-3 py-1.5 text-sm font-medium ring-offset-background transition-all focus-visible:outline-none focus-visible:ring-2 focus-visible:ring-ring focus-visible:ring-offset-2 disabled:pointer-events-none disabled:opacity-50',
              isActive
                ? 'text-foreground'
                : 'hover:bg-background/50 hover:text-foreground'
            )}
          >
            {isActive && (
              <motion.div
                layoutId="activeFilterTab"
                className="absolute inset-0 rounded-md bg-background shadow-sm"
                transition={{ type: 'spring', bounce: 0.2, duration: 0.5 }}
              />
            )}
            <span className="relative z-10 flex items-center gap-1.5">
              {tab.label}
              <span
                className={cn(
                  'flex h-5 min-w-[20px] items-center justify-center rounded-full px-1.5 text-xs font-semibold',
                  isActive
                    ? 'bg-primary/10 text-primary'
                    : 'bg-muted-foreground/10 text-muted-foreground'
                )}
              >
                {count}
              </span>
            </span>
          </button>
        );
      })}
    </div>
  );
}

/**
 * Compact version for smaller spaces
 */
export function SiteTypeFilterTabsCompact({
  activeFilter,
  onFilterChange,
  counts,
  className,
}: SiteTypeFilterTabsProps) {
  return (
    <div
      className={cn(
        'inline-flex items-center gap-1 rounded-lg border bg-background p-1',
        className
      )}
      role="tablist"
    >
      {tabs.map((tab) => {
        const isActive = activeFilter === tab.value;
        const count = tab.getCount(counts);

        return (
          <button
            key={tab.value}
            role="tab"
            aria-selected={isActive}
            onClick={() => onFilterChange(tab.value)}
            className={cn(
              'rounded-md px-2.5 py-1 text-xs font-medium transition-colors',
              isActive
                ? 'bg-primary text-primary-foreground'
                : 'text-muted-foreground hover:bg-muted hover:text-foreground'
            )}
          >
            {tab.label} ({count})
          </button>
        );
      })}
    </div>
  );
}

export default SiteTypeFilterTabs;
