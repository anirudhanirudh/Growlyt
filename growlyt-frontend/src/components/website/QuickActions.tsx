'use client';

import * as React from 'react';
import { motion } from 'framer-motion';
import {
  Plus,
  Upload,
  BarChart3,
  Search,
  Settings,
  Palette,
  Globe,
  FileText,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { cn } from '@/lib/utils';

interface QuickAction {
  id: string;
  label: string;
  description?: string;
  icon: React.ElementType;
  onClick: () => void;
  variant?: 'default' | 'outline' | 'secondary';
  disabled?: boolean;
}

interface QuickActionsProps {
  websiteId?: string;
  onAddPage?: () => void;
  onUploadMedia?: () => void;
  onViewAnalytics?: () => void;
  onSeoSettings?: () => void;
  onThemeSettings?: () => void;
  onDomainSettings?: () => void;
  className?: string;
}

export function QuickActions({
  websiteId,
  onAddPage,
  onUploadMedia,
  onViewAnalytics,
  onSeoSettings,
  onThemeSettings,
  onDomainSettings,
  className,
}: QuickActionsProps) {
  const actions: QuickAction[] = [
    {
      id: 'add-page',
      label: 'Add Page',
      icon: Plus,
      onClick: onAddPage || (() => {}),
      variant: 'default',
      disabled: !websiteId,
    },
    {
      id: 'upload-media',
      label: 'Upload Media',
      icon: Upload,
      onClick: onUploadMedia || (() => {}),
      variant: 'outline',
    },
    {
      id: 'analytics',
      label: 'View Analytics',
      icon: BarChart3,
      onClick: onViewAnalytics || (() => {}),
      variant: 'outline',
      disabled: !websiteId,
    },
    {
      id: 'seo',
      label: 'SEO Settings',
      icon: Search,
      onClick: onSeoSettings || (() => {}),
      variant: 'outline',
      disabled: !websiteId,
    },
  ];

  return (
    <motion.div
      initial={{ opacity: 0, y: 10 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.3 }}
      className={cn('space-y-3', className)}
    >
      <h3 className="text-sm font-semibold text-muted-foreground uppercase tracking-wide">
        Quick Actions
      </h3>
      <div className="flex flex-wrap gap-2">
        {actions.map((action, index) => {
          const Icon = action.icon;
          return (
            <motion.div
              key={action.id}
              initial={{ opacity: 0, scale: 0.95 }}
              animate={{ opacity: 1, scale: 1 }}
              transition={{ delay: index * 0.05, duration: 0.2 }}
            >
              <Button
                variant={action.variant}
                size="sm"
                onClick={action.onClick}
                disabled={action.disabled}
                className="gap-2"
              >
                <Icon className="h-4 w-4" />
                {action.label}
              </Button>
            </motion.div>
          );
        })}
      </div>
    </motion.div>
  );
}

interface QuickActionsGridProps {
  websiteId?: string;
  onAddPage?: () => void;
  onUploadMedia?: () => void;
  onViewAnalytics?: () => void;
  onSeoSettings?: () => void;
  onThemeSettings?: () => void;
  onDomainSettings?: () => void;
  className?: string;
}

export function QuickActionsGrid({
  websiteId,
  onAddPage,
  onUploadMedia,
  onViewAnalytics,
  onSeoSettings,
  onThemeSettings,
  onDomainSettings,
  className,
}: QuickActionsGridProps) {
  const actions = [
    {
      id: 'add-page',
      label: 'Add Page',
      description: 'Create a new page',
      icon: FileText,
      onClick: onAddPage,
      color: 'text-blue-600 dark:text-blue-400',
      bgColor: 'bg-blue-100 dark:bg-blue-900/30',
      disabled: !websiteId,
    },
    {
      id: 'upload-media',
      label: 'Upload Media',
      description: 'Add images and files',
      icon: Upload,
      onClick: onUploadMedia,
      color: 'text-green-600 dark:text-green-400',
      bgColor: 'bg-green-100 dark:bg-green-900/30',
    },
    {
      id: 'analytics',
      label: 'Analytics',
      description: 'View site performance',
      icon: BarChart3,
      onClick: onViewAnalytics,
      color: 'text-purple-600 dark:text-purple-400',
      bgColor: 'bg-purple-100 dark:bg-purple-900/30',
      disabled: !websiteId,
    },
    {
      id: 'seo',
      label: 'SEO Settings',
      description: 'Optimize for search',
      icon: Search,
      onClick: onSeoSettings,
      color: 'text-orange-600 dark:text-orange-400',
      bgColor: 'bg-orange-100 dark:bg-orange-900/30',
      disabled: !websiteId,
    },
    {
      id: 'theme',
      label: 'Theme',
      description: 'Customize design',
      icon: Palette,
      onClick: onThemeSettings,
      color: 'text-pink-600 dark:text-pink-400',
      bgColor: 'bg-pink-100 dark:bg-pink-900/30',
      disabled: !websiteId,
    },
    {
      id: 'domains',
      label: 'Domains',
      description: 'Manage custom domains',
      icon: Globe,
      onClick: onDomainSettings,
      color: 'text-cyan-600 dark:text-cyan-400',
      bgColor: 'bg-cyan-100 dark:bg-cyan-900/30',
      disabled: !websiteId,
    },
  ];

  return (
    <motion.div
      initial={{ opacity: 0, y: 10 }}
      animate={{ opacity: 1, y: 0 }}
      transition={{ duration: 0.3 }}
      className={cn('space-y-3', className)}
    >
      <h3 className="text-sm font-semibold text-muted-foreground uppercase tracking-wide">
        Quick Actions
      </h3>
      <div className="grid grid-cols-2 md:grid-cols-3 lg:grid-cols-6 gap-3">
        {actions.map((action, index) => {
          const Icon = action.icon;
          return (
            <motion.button
              key={action.id}
              initial={{ opacity: 0, scale: 0.95 }}
              animate={{ opacity: 1, scale: 1 }}
              transition={{ delay: index * 0.05, duration: 0.2 }}
              onClick={action.onClick}
              disabled={action.disabled}
              className={cn(
                'flex flex-col items-center p-4 rounded-lg border bg-card text-card-foreground',
                'hover:bg-accent hover:text-accent-foreground transition-colors',
                'focus:outline-none focus:ring-2 focus:ring-ring focus:ring-offset-2',
                action.disabled && 'opacity-50 cursor-not-allowed'
              )}
            >
              <div className={cn('h-10 w-10 rounded-lg flex items-center justify-center mb-2', action.bgColor)}>
                <Icon className={cn('h-5 w-5', action.color)} />
              </div>
              <span className="text-sm font-medium">{action.label}</span>
              <span className="text-xs text-muted-foreground">{action.description}</span>
            </motion.button>
          );
        })}
      </div>
    </motion.div>
  );
}
