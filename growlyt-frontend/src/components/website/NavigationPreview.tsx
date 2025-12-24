'use client';

import * as React from 'react';
import { motion } from 'framer-motion';
import { ChevronDown, ExternalLink, Eye, EyeOff, Menu, X } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import type { PageListItem } from '@/types/models';
import { cn } from '@/lib/utils';

interface NavigationPreviewProps {
  pages: PageListItem[];
  isLoading?: boolean;
  websiteName?: string;
  previewUrl?: string;
  className?: string;
}

interface NavigationItem {
  id: string;
  label: string;
  slug: string;
  children?: NavigationItem[];
  status: PageListItem['status'];
}

export function NavigationPreview({
  pages,
  isLoading = false,
  websiteName = 'Your Website',
  previewUrl,
  className,
}: NavigationPreviewProps) {
  const [mobileMenuOpen, setMobileMenuOpen] = React.useState(false);
  const [expandedItems, setExpandedItems] = React.useState<Set<string>>(new Set());

  // Build navigation tree from pages
  const navigationItems = React.useMemo(() => {
    const navPages = pages.filter((p) => p.isInNavigation);

    // Sort by sortOrder
    navPages.sort((a, b) => a.sortOrder - b.sortOrder);

    // For now, create flat list (hierarchical would need parent info)
    return navPages.map((page) => ({
      id: page.id,
      label: page.navigationLabel || page.title,
      slug: page.slug,
      status: page.status,
      children: [], // Would be populated from children
    }));
  }, [pages]);

  const toggleExpanded = (id: string) => {
    const newExpanded = new Set(expandedItems);
    if (newExpanded.has(id)) {
      newExpanded.delete(id);
    } else {
      newExpanded.add(id);
    }
    setExpandedItems(newExpanded);
  };

  if (isLoading) {
    return <NavigationPreviewSkeleton />;
  }

  return (
    <Card className={className}>
      <CardHeader className="pb-3">
        <div className="flex items-center justify-between">
          <div>
            <CardTitle className="text-lg">Navigation Preview</CardTitle>
            <CardDescription>
              Preview how your navigation menu will appear on the website
            </CardDescription>
          </div>
          {previewUrl && (
            <Button variant="outline" size="sm" asChild>
              <a href={previewUrl} target="_blank" rel="noopener noreferrer">
                <ExternalLink className="h-4 w-4 mr-2" />
                Live Preview
              </a>
            </Button>
          )}
        </div>
      </CardHeader>
      <CardContent className="space-y-4">
        {/* Desktop Navigation Preview */}
        <div className="border rounded-lg overflow-hidden">
          <div className="bg-muted/50 px-4 py-2 text-xs text-muted-foreground border-b">
            Desktop View
          </div>
          <div className="bg-background p-4">
            <div className="flex items-center justify-between">
              <span className="font-semibold text-lg">{websiteName}</span>
              <nav className="flex items-center gap-1">
                {navigationItems.map((item) => (
                  <NavigationItemDesktop
                    key={item.id}
                    item={item}
                    isExpanded={expandedItems.has(item.id)}
                    onToggle={() => toggleExpanded(item.id)}
                  />
                ))}
                {navigationItems.length === 0 && (
                  <span className="text-muted-foreground text-sm italic">
                    No pages in navigation
                  </span>
                )}
              </nav>
            </div>
          </div>
        </div>

        {/* Mobile Navigation Preview */}
        <div className="border rounded-lg overflow-hidden">
          <div className="bg-muted/50 px-4 py-2 text-xs text-muted-foreground border-b">
            Mobile View
          </div>
          <div className="bg-background p-4">
            <div className="max-w-xs mx-auto border rounded-lg overflow-hidden">
              {/* Mobile Header */}
              <div className="flex items-center justify-between p-3 border-b">
                <span className="font-semibold">{websiteName}</span>
                <Button
                  variant="ghost"
                  size="icon"
                  className="h-8 w-8"
                  onClick={() => setMobileMenuOpen(!mobileMenuOpen)}
                >
                  {mobileMenuOpen ? (
                    <X className="h-5 w-5" />
                  ) : (
                    <Menu className="h-5 w-5" />
                  )}
                </Button>
              </div>

              {/* Mobile Menu */}
              <motion.div
                initial={false}
                animate={{ height: mobileMenuOpen ? 'auto' : 0 }}
                className="overflow-hidden"
              >
                <nav className="p-2 space-y-1">
                  {navigationItems.map((item) => (
                    <NavigationItemMobile
                      key={item.id}
                      item={item}
                      isExpanded={expandedItems.has(item.id)}
                      onToggle={() => toggleExpanded(item.id)}
                    />
                  ))}
                  {navigationItems.length === 0 && (
                    <div className="text-center py-4 text-muted-foreground text-sm italic">
                      No pages in navigation
                    </div>
                  )}
                </nav>
              </motion.div>
            </div>
          </div>
        </div>

        {/* Navigation Stats */}
        <div className="flex items-center gap-4 pt-2 text-sm">
          <div className="flex items-center gap-2">
            <Eye className="h-4 w-4 text-muted-foreground" />
            <span className="text-muted-foreground">
              {navigationItems.length} visible in navigation
            </span>
          </div>
          <div className="flex items-center gap-2">
            <EyeOff className="h-4 w-4 text-muted-foreground" />
            <span className="text-muted-foreground">
              {pages.filter((p) => !p.isInNavigation).length} hidden
            </span>
          </div>
        </div>
      </CardContent>
    </Card>
  );
}

interface NavigationItemDesktopProps {
  item: NavigationItem;
  isExpanded: boolean;
  onToggle: () => void;
}

function NavigationItemDesktop({ item, isExpanded, onToggle }: NavigationItemDesktopProps) {
  const hasChildren = item.children && item.children.length > 0;
  const isDraft = item.status === 'DRAFT';

  return (
    <div className="relative group">
      <button
        className={cn(
          'px-3 py-2 text-sm font-medium rounded-md transition-colors',
          'hover:bg-muted',
          isDraft && 'opacity-60'
        )}
        onClick={hasChildren ? onToggle : undefined}
      >
        <span className="flex items-center gap-1">
          {item.label}
          {isDraft && (
            <Badge variant="secondary" className="text-[10px] px-1 py-0">
              Draft
            </Badge>
          )}
          {hasChildren && (
            <ChevronDown
              className={cn(
                'h-3 w-3 transition-transform',
                isExpanded && 'rotate-180'
              )}
            />
          )}
        </span>
      </button>

      {/* Dropdown for children */}
      {hasChildren && isExpanded && (
        <motion.div
          initial={{ opacity: 0, y: -10 }}
          animate={{ opacity: 1, y: 0 }}
          exit={{ opacity: 0, y: -10 }}
          className="absolute top-full left-0 mt-1 w-48 bg-popover border rounded-md shadow-lg py-1 z-10"
        >
          {item.children?.map((child) => (
            <a
              key={child.id}
              className="block px-3 py-2 text-sm hover:bg-muted"
            >
              {child.label}
            </a>
          ))}
        </motion.div>
      )}
    </div>
  );
}

interface NavigationItemMobileProps {
  item: NavigationItem;
  isExpanded: boolean;
  onToggle: () => void;
}

function NavigationItemMobile({ item, isExpanded, onToggle }: NavigationItemMobileProps) {
  const hasChildren = item.children && item.children.length > 0;
  const isDraft = item.status === 'DRAFT';

  return (
    <div>
      <button
        className={cn(
          'w-full px-3 py-2 text-sm font-medium rounded-md transition-colors text-left',
          'hover:bg-muted flex items-center justify-between',
          isDraft && 'opacity-60'
        )}
        onClick={hasChildren ? onToggle : undefined}
      >
        <span className="flex items-center gap-2">
          {item.label}
          {isDraft && (
            <Badge variant="secondary" className="text-[10px] px-1 py-0">
              Draft
            </Badge>
          )}
        </span>
        {hasChildren && (
          <ChevronDown
            className={cn(
              'h-4 w-4 transition-transform',
              isExpanded && 'rotate-180'
            )}
          />
        )}
      </button>

      {hasChildren && isExpanded && (
        <motion.div
          initial={{ opacity: 0, height: 0 }}
          animate={{ opacity: 1, height: 'auto' }}
          exit={{ opacity: 0, height: 0 }}
          className="ml-4 border-l pl-2 mt-1 space-y-1"
        >
          {item.children?.map((child) => (
            <a
              key={child.id}
              className="block px-3 py-2 text-sm hover:bg-muted rounded-md"
            >
              {child.label}
            </a>
          ))}
        </motion.div>
      )}
    </div>
  );
}

export function NavigationPreviewSkeleton() {
  return (
    <Card>
      <CardHeader className="pb-3">
        <div className="flex items-center justify-between">
          <div>
            <Skeleton className="h-6 w-40 mb-2" />
            <Skeleton className="h-4 w-64" />
          </div>
          <Skeleton className="h-9 w-28" />
        </div>
      </CardHeader>
      <CardContent className="space-y-4">
        <div className="border rounded-lg overflow-hidden">
          <div className="bg-muted/50 px-4 py-2">
            <Skeleton className="h-4 w-20" />
          </div>
          <div className="p-4">
            <div className="flex items-center justify-between">
              <Skeleton className="h-6 w-32" />
              <div className="flex gap-2">
                <Skeleton className="h-8 w-16" />
                <Skeleton className="h-8 w-16" />
                <Skeleton className="h-8 w-16" />
              </div>
            </div>
          </div>
        </div>
        <div className="flex items-center gap-4">
          <Skeleton className="h-4 w-32" />
          <Skeleton className="h-4 w-24" />
        </div>
      </CardContent>
    </Card>
  );
}
