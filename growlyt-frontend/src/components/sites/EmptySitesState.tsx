'use client';

import * as React from 'react';
import { motion } from 'framer-motion';
import { Globe, Plus, ExternalLink, Search, FileText } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { cn } from '@/lib/utils';
import type { HostingType } from '@/types/unified-sites';

interface EmptySitesStateProps {
  filter: 'ALL' | HostingType;
  searchQuery?: string;
  onAddGrowlytSite?: () => void;
  onAddExternalSite?: () => void;
  onClearSearch?: () => void;
  className?: string;
}

export function EmptySitesState({
  filter,
  searchQuery,
  onAddGrowlytSite,
  onAddExternalSite,
  onClearSearch,
  className,
}: EmptySitesStateProps) {
  // If there's a search query, show "no results" state
  if (searchQuery) {
    return (
      <motion.div
        initial={{ opacity: 0, y: 20 }}
        animate={{ opacity: 1, y: 0 }}
        className={cn(
          'flex flex-col items-center justify-center rounded-xl border-2 border-dashed p-12 text-center',
          className
        )}
      >
        <div className="flex h-16 w-16 items-center justify-center rounded-full bg-muted">
          <Search className="h-8 w-8 text-muted-foreground" />
        </div>
        <h3 className="mt-4 text-lg font-semibold">No sites found</h3>
        <p className="mt-2 max-w-sm text-sm text-muted-foreground">
          No sites match your search "{searchQuery}". Try adjusting your search or filters.
        </p>
        {onClearSearch && (
          <Button variant="outline" className="mt-4" onClick={onClearSearch}>
            Clear Search
          </Button>
        )}
      </motion.div>
    );
  }

  // Content based on filter type
  const content = {
    ALL: {
      icon: Globe,
      title: 'No sites yet',
      description:
        'Get started by creating a new Growlyt website or connecting an external site to manage all your web presence in one place.',
      showBothButtons: true,
    },
    GROWLYT: {
      icon: Globe,
      title: 'No Growlyt sites',
      description:
        'Create your first AI-powered website with Growlyt. Get a professional site with built-in SEO optimization.',
      showBothButtons: false,
    },
    EXTERNAL: {
      icon: ExternalLink,
      title: 'No external sites connected',
      description:
        'Connect your WordPress, Wix, Shopify, or other external sites to manage content, track SEO, and capture leads from one dashboard.',
      showBothButtons: false,
    },
  };

  const currentContent = content[filter];
  const Icon = currentContent.icon;

  return (
    <motion.div
      initial={{ opacity: 0, y: 20 }}
      animate={{ opacity: 1, y: 0 }}
      className={cn(
        'flex flex-col items-center justify-center rounded-xl border-2 border-dashed p-12 text-center',
        className
      )}
    >
      <div className="flex h-16 w-16 items-center justify-center rounded-full bg-primary/10">
        <Icon className="h-8 w-8 text-primary" />
      </div>
      <h3 className="mt-4 text-lg font-semibold">{currentContent.title}</h3>
      <p className="mt-2 max-w-md text-sm text-muted-foreground">
        {currentContent.description}
      </p>

      <div className="mt-6 flex flex-wrap items-center justify-center gap-3">
        {(filter === 'ALL' || filter === 'GROWLYT') && onAddGrowlytSite && (
          <Button onClick={onAddGrowlytSite} className="gap-2">
            <Plus className="h-4 w-4" />
            Create Growlyt Site
          </Button>
        )}
        {(filter === 'ALL' || filter === 'EXTERNAL') && onAddExternalSite && (
          <Button
            variant={filter === 'ALL' ? 'outline' : 'default'}
            onClick={onAddExternalSite}
            className="gap-2"
          >
            <ExternalLink className="h-4 w-4" />
            Connect External Site
          </Button>
        )}
      </div>

      {/* Feature highlights */}
      <div className="mt-8 grid max-w-xl grid-cols-1 gap-4 sm:grid-cols-3">
        <FeatureHighlight
          icon={Search}
          title="SEO Tracking"
          description="Monitor health scores and rankings"
        />
        <FeatureHighlight
          icon={FileText}
          title="Content Hub"
          description="Generate and publish content"
        />
        <FeatureHighlight
          icon={Globe}
          title="Unified Dashboard"
          description="Manage all sites in one place"
        />
      </div>
    </motion.div>
  );
}

function FeatureHighlight({
  icon: Icon,
  title,
  description,
}: {
  icon: React.ElementType;
  title: string;
  description: string;
}) {
  return (
    <div className="flex flex-col items-center gap-2 rounded-lg bg-muted/50 p-4">
      <Icon className="h-5 w-5 text-muted-foreground" />
      <span className="text-sm font-medium">{title}</span>
      <span className="text-xs text-muted-foreground text-center">{description}</span>
    </div>
  );
}

export default EmptySitesState;
