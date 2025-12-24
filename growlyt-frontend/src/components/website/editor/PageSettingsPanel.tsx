'use client';

import * as React from 'react';
import { motion } from 'framer-motion';
import {
  Settings,
  Search,
  Link,
  Image,
  Code,
  ChevronDown,
  ChevronUp,
  Info,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Textarea } from '@/components/ui/textarea';
import { Checkbox } from '@/components/ui/checkbox';
import { Separator } from '@/components/ui/separator';
import { Skeleton } from '@/components/ui/skeleton';
import type { WebsitePage } from '@/types/models';
import { cn } from '@/lib/utils';

interface PageSettingsPanelProps {
  page?: WebsitePage | null;
  isLoading?: boolean;
  onChange?: (changes: Partial<WebsitePage>) => void;
  className?: string;
}

interface SettingsSectionProps {
  title: string;
  icon: React.ElementType;
  defaultOpen?: boolean;
  children: React.ReactNode;
}

function SettingsSection({
  title,
  icon: Icon,
  defaultOpen = false,
  children,
}: SettingsSectionProps) {
  const [isOpen, setIsOpen] = React.useState(defaultOpen);

  return (
    <div className="border rounded-lg">
      <button
        className="w-full flex items-center justify-between p-3 hover:bg-muted/50 transition-colors"
        onClick={() => setIsOpen(!isOpen)}
      >
        <div className="flex items-center gap-2">
          <Icon className="h-4 w-4 text-muted-foreground" />
          <span className="font-medium text-sm">{title}</span>
        </div>
        {isOpen ? (
          <ChevronUp className="h-4 w-4 text-muted-foreground" />
        ) : (
          <ChevronDown className="h-4 w-4 text-muted-foreground" />
        )}
      </button>
      {isOpen && (
        <motion.div
          initial={{ height: 0, opacity: 0 }}
          animate={{ height: 'auto', opacity: 1 }}
          exit={{ height: 0, opacity: 0 }}
          className="px-3 pb-3"
        >
          <Separator className="mb-3" />
          {children}
        </motion.div>
      )}
    </div>
  );
}

export function PageSettingsPanel({
  page,
  isLoading = false,
  onChange,
  className,
}: PageSettingsPanelProps) {
  const [localPage, setLocalPage] = React.useState<Partial<WebsitePage>>({});

  // Sync with external page
  React.useEffect(() => {
    if (page) {
      setLocalPage(page);
    }
  }, [page]);

  const handleChange = <K extends keyof WebsitePage>(
    field: K,
    value: WebsitePage[K]
  ) => {
    const updated = { ...localPage, [field]: value };
    setLocalPage(updated);
    onChange?.(updated);
  };

  const handleSeoChange = (
    field: keyof WebsitePage['seo'],
    value: unknown
  ) => {
    const updatedSeo = { ...localPage.seo, [field]: value };
    handleChange('seo', updatedSeo as WebsitePage['seo']);
  };

  const handleNavigationChange = (
    field: keyof WebsitePage['navigation'],
    value: unknown
  ) => {
    const updatedNav = { ...localPage.navigation, [field]: value };
    handleChange('navigation', updatedNav as WebsitePage['navigation']);
  };

  if (isLoading) {
    return <PageSettingsPanelSkeleton />;
  }

  return (
    <div className={cn('space-y-4', className)}>
      <div className="flex items-center gap-2">
        <Settings className="h-5 w-5 text-primary" />
        <h3 className="font-semibold">Page Settings</h3>
      </div>

      <div className="space-y-3">
        {/* Basic Settings */}
        <SettingsSection title="Basic Info" icon={Info} defaultOpen>
          <div className="space-y-4">
            <div className="space-y-2">
              <Label htmlFor="pageTitle">Page Title</Label>
              <Input
                id="pageTitle"
                value={localPage.title || ''}
                onChange={(e) => handleChange('title', e.target.value)}
                placeholder="Page title"
              />
            </div>

            <div className="space-y-2">
              <Label htmlFor="pageSlug">URL Slug</Label>
              <div className="flex items-center gap-2">
                <span className="text-sm text-muted-foreground">/</span>
                <Input
                  id="pageSlug"
                  value={localPage.slug || ''}
                  onChange={(e) => handleChange('slug', e.target.value)}
                  placeholder="page-slug"
                />
              </div>
            </div>

            <div className="space-y-2">
              <Label htmlFor="pageDescription">Description</Label>
              <Textarea
                id="pageDescription"
                value={localPage.description || ''}
                onChange={(e) => handleChange('description', e.target.value)}
                placeholder="Brief description..."
                rows={2}
              />
            </div>
          </div>
        </SettingsSection>

        {/* SEO Settings */}
        <SettingsSection title="SEO" icon={Search}>
          <div className="space-y-4">
            <div className="space-y-2">
              <Label htmlFor="metaTitle">Meta Title</Label>
              <Input
                id="metaTitle"
                value={localPage.seo?.metaTitle || ''}
                onChange={(e) => handleSeoChange('metaTitle', e.target.value)}
                placeholder="Meta title (60 chars)"
              />
              <p className="text-xs text-muted-foreground">
                {(localPage.seo?.metaTitle?.length || 0)}/60 characters
              </p>
            </div>

            <div className="space-y-2">
              <Label htmlFor="metaDescription">Meta Description</Label>
              <Textarea
                id="metaDescription"
                value={localPage.seo?.metaDescription || ''}
                onChange={(e) => handleSeoChange('metaDescription', e.target.value)}
                placeholder="Meta description (160 chars)"
                rows={3}
              />
              <p className="text-xs text-muted-foreground">
                {(localPage.seo?.metaDescription?.length || 0)}/160 characters
              </p>
            </div>

            <div className="flex items-center space-x-3">
              <Checkbox
                id="noIndex"
                checked={localPage.seo?.noIndex || false}
                onCheckedChange={(checked) => handleSeoChange('noIndex', checked)}
              />
              <Label htmlFor="noIndex" className="cursor-pointer text-sm">
                Hide from search engines (noindex)
              </Label>
            </div>
          </div>
        </SettingsSection>

        {/* Navigation Settings */}
        <SettingsSection title="Navigation" icon={Link}>
          <div className="space-y-4">
            <div className="flex items-center space-x-3">
              <Checkbox
                id="showInNav"
                checked={localPage.navigation?.isInNavigation || false}
                onCheckedChange={(checked) =>
                  handleNavigationChange('isInNavigation', checked)
                }
              />
              <Label htmlFor="showInNav" className="cursor-pointer text-sm">
                Show in website navigation
              </Label>
            </div>

            {localPage.navigation?.isInNavigation && (
              <div className="space-y-2 ml-6">
                <Label htmlFor="navLabel">Navigation Label</Label>
                <Input
                  id="navLabel"
                  value={localPage.navigation?.label || ''}
                  onChange={(e) => handleNavigationChange('label', e.target.value)}
                  placeholder="Leave empty to use page title"
                />
              </div>
            )}
          </div>
        </SettingsSection>

        {/* Open Graph Settings */}
        <SettingsSection title="Social Sharing" icon={Image}>
          <div className="space-y-4">
            <div className="space-y-2">
              <Label htmlFor="ogTitle">Social Title</Label>
              <Input
                id="ogTitle"
                value={localPage.seo?.ogTitle || ''}
                onChange={(e) => handleSeoChange('ogTitle', e.target.value)}
                placeholder="Title for social sharing"
              />
            </div>

            <div className="space-y-2">
              <Label htmlFor="ogDescription">Social Description</Label>
              <Textarea
                id="ogDescription"
                value={localPage.seo?.ogDescription || ''}
                onChange={(e) => handleSeoChange('ogDescription', e.target.value)}
                placeholder="Description for social sharing"
                rows={2}
              />
            </div>

            <div className="space-y-2">
              <Label htmlFor="ogImage">Social Image URL</Label>
              <Input
                id="ogImage"
                value={localPage.seo?.ogImageUrl || ''}
                onChange={(e) => handleSeoChange('ogImageUrl', e.target.value)}
                placeholder="https://..."
              />
              <p className="text-xs text-muted-foreground">
                Recommended: 1200x630 pixels
              </p>
            </div>
          </div>
        </SettingsSection>

        {/* Advanced Settings */}
        <SettingsSection title="Advanced" icon={Code}>
          <div className="space-y-4">
            <div className="space-y-2">
              <Label htmlFor="canonicalUrl">Canonical URL</Label>
              <Input
                id="canonicalUrl"
                value={localPage.seo?.canonicalUrl || ''}
                onChange={(e) => handleSeoChange('canonicalUrl', e.target.value)}
                placeholder="https://..."
              />
              <p className="text-xs text-muted-foreground">
                Leave empty to use default URL
              </p>
            </div>
          </div>
        </SettingsSection>
      </div>
    </div>
  );
}

export function PageSettingsPanelSkeleton() {
  return (
    <div className="space-y-4">
      <div className="flex items-center gap-2">
        <Skeleton className="h-5 w-5" />
        <Skeleton className="h-5 w-28" />
      </div>
      <div className="space-y-3">
        {[1, 2, 3].map((i) => (
          <div key={i} className="border rounded-lg p-3">
            <div className="flex items-center gap-2">
              <Skeleton className="h-4 w-4" />
              <Skeleton className="h-4 w-24" />
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
