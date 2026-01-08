'use client';

import * as React from 'react';
import { cn } from '@/lib/utils';
import type { HostingType, PlatformType } from '@/types/unified-sites';

interface HostingTypeBadgeProps {
  type: HostingType;
  platform?: PlatformType | null;
  size?: 'sm' | 'md' | 'lg';
  showLabel?: boolean;
  className?: string;
}

// Platform configuration with colors and abbreviations
const platformConfig: Record<
  PlatformType | 'GROWLYT',
  {
    abbr: string;
    label: string;
    bgColor: string;
    textColor: string;
    borderColor: string;
    icon?: string;
  }
> = {
  GROWLYT: {
    abbr: 'G',
    label: 'Growlyt',
    bgColor: 'bg-primary/10',
    textColor: 'text-primary',
    borderColor: 'border-primary/30',
  },
  WORDPRESS: {
    abbr: 'WP',
    label: 'WordPress',
    bgColor: 'bg-blue-100 dark:bg-blue-900/30',
    textColor: 'text-blue-700 dark:text-blue-400',
    borderColor: 'border-blue-300 dark:border-blue-700',
  },
  WIX: {
    abbr: 'Wix',
    label: 'Wix',
    bgColor: 'bg-purple-100 dark:bg-purple-900/30',
    textColor: 'text-purple-700 dark:text-purple-400',
    borderColor: 'border-purple-300 dark:border-purple-700',
  },
  SHOPIFY: {
    abbr: 'Sh',
    label: 'Shopify',
    bgColor: 'bg-green-100 dark:bg-green-900/30',
    textColor: 'text-green-700 dark:text-green-400',
    borderColor: 'border-green-300 dark:border-green-700',
  },
  WEBFLOW: {
    abbr: 'Wf',
    label: 'Webflow',
    bgColor: 'bg-indigo-100 dark:bg-indigo-900/30',
    textColor: 'text-indigo-700 dark:text-indigo-400',
    borderColor: 'border-indigo-300 dark:border-indigo-700',
  },
  SQUARESPACE: {
    abbr: 'Sq',
    label: 'Squarespace',
    bgColor: 'bg-slate-100 dark:bg-slate-800/50',
    textColor: 'text-slate-700 dark:text-slate-300',
    borderColor: 'border-slate-300 dark:border-slate-600',
  },
  GHOST: {
    abbr: 'Gh',
    label: 'Ghost',
    bgColor: 'bg-gray-100 dark:bg-gray-800/50',
    textColor: 'text-gray-700 dark:text-gray-300',
    borderColor: 'border-gray-300 dark:border-gray-600',
  },
  CUSTOM: {
    abbr: 'C',
    label: 'Custom',
    bgColor: 'bg-amber-100 dark:bg-amber-900/30',
    textColor: 'text-amber-700 dark:text-amber-400',
    borderColor: 'border-amber-300 dark:border-amber-700',
  },
  HEADLESS: {
    abbr: 'H',
    label: 'Headless',
    bgColor: 'bg-cyan-100 dark:bg-cyan-900/30',
    textColor: 'text-cyan-700 dark:text-cyan-400',
    borderColor: 'border-cyan-300 dark:border-cyan-700',
  },
};

const sizeClasses = {
  sm: 'text-[10px] px-1.5 py-0.5 min-w-[20px]',
  md: 'text-xs px-2 py-0.5 min-w-[24px]',
  lg: 'text-sm px-2.5 py-1 min-w-[28px]',
};

export function HostingTypeBadge({
  type,
  platform,
  size = 'md',
  showLabel = false,
  className,
}: HostingTypeBadgeProps) {
  // Determine which config to use
  const configKey = type === 'GROWLYT' ? 'GROWLYT' : (platform || 'CUSTOM');
  const config = platformConfig[configKey];

  return (
    <span
      className={cn(
        'inline-flex items-center justify-center rounded-md border font-semibold transition-colors',
        config.bgColor,
        config.textColor,
        config.borderColor,
        sizeClasses[size],
        className
      )}
      title={config.label}
    >
      {showLabel ? config.label : config.abbr}
    </span>
  );
}

/**
 * Get the platform display name
 */
export function getPlatformDisplayName(
  type: HostingType,
  platform?: PlatformType | null
): string {
  if (type === 'GROWLYT') {
    return 'Growlyt Hosted';
  }
  return platform ? platformConfig[platform]?.label || platform : 'External';
}

/**
 * Get platform colors for charts/visualizations
 */
export function getPlatformColors(
  type: HostingType,
  platform?: PlatformType | null
): { bg: string; text: string; border: string } {
  const configKey = type === 'GROWLYT' ? 'GROWLYT' : (platform || 'CUSTOM');
  const config = platformConfig[configKey];
  return {
    bg: config.bgColor,
    text: config.textColor,
    border: config.borderColor,
  };
}

export default HostingTypeBadge;
