'use client';

import { cn } from '@/lib/utils';
import { Button } from '@/components/ui/button';
import { motion } from 'framer-motion';
import {
  Search,
  AlertCircle,
  Activity,
  FileSearch,
  Link2,
  BarChart3,
  type LucideIcon,
} from 'lucide-react';

interface EmptySeoStateProps {
  type: 'audit' | 'issues' | 'vitals' | 'indexing' | 'gsc' | 'ga4' | 'default';
  title?: string;
  description?: string;
  action?: {
    label: string;
    onClick: () => void;
  };
  className?: string;
}

const stateConfig: Record<
  string,
  { icon: LucideIcon; defaultTitle: string; defaultDescription: string; color: string }
> = {
  audit: {
    icon: Search,
    defaultTitle: 'No SEO Audit Yet',
    defaultDescription: 'Run your first SEO audit to discover issues and opportunities for improvement.',
    color: 'text-blue-500',
  },
  issues: {
    icon: AlertCircle,
    defaultTitle: 'No Issues Found',
    defaultDescription: "Great news! Your website doesn't have any SEO issues. Keep up the good work!",
    color: 'text-emerald-500',
  },
  vitals: {
    icon: Activity,
    defaultTitle: 'No Vitals Data',
    defaultDescription: 'Measure your Core Web Vitals to track your website performance.',
    color: 'text-purple-500',
  },
  indexing: {
    icon: FileSearch,
    defaultTitle: 'No Indexing Data',
    defaultDescription: 'Connect Google Search Console to track your page indexing status.',
    color: 'text-amber-500',
  },
  gsc: {
    icon: Link2,
    defaultTitle: 'Google Search Console Not Connected',
    defaultDescription: 'Connect your Google Search Console to view search performance data.',
    color: 'text-blue-500',
  },
  ga4: {
    icon: BarChart3,
    defaultTitle: 'Google Analytics Not Connected',
    defaultDescription: 'Connect Google Analytics 4 to view traffic and engagement data.',
    color: 'text-orange-500',
  },
  default: {
    icon: Search,
    defaultTitle: 'No Data Available',
    defaultDescription: 'There is no data to display at this time.',
    color: 'text-gray-500',
  },
};

export function EmptySeoState({
  type,
  title,
  description,
  action,
  className,
}: EmptySeoStateProps) {
  const config = stateConfig[type] || stateConfig.default;
  const Icon = config.icon;

  return (
    <motion.div
      initial={{ opacity: 0, y: 10 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.3 }}
      className={cn(
        'flex flex-col items-center justify-center py-12 px-4 text-center',
        className
      )}
    >
      <div
        className={cn(
          'flex h-16 w-16 items-center justify-center rounded-full bg-gray-100 mb-4',
          config.color
        )}
      >
        <Icon className="h-8 w-8" />
      </div>
      <h3 className="text-lg font-semibold text-gray-900 mb-2">
        {title || config.defaultTitle}
      </h3>
      <p className="text-sm text-muted-foreground max-w-md mb-6">
        {description || config.defaultDescription}
      </p>
      {action && (
        <Button onClick={action.onClick}>
          {action.label}
        </Button>
      )}
    </motion.div>
  );
}
