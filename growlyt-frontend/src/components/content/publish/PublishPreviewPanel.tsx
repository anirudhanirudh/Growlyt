'use client';

import * as React from 'react';
import { Monitor, Smartphone, Calendar, Tag } from 'lucide-react';
import { Badge } from '@/components/ui/badge';
import { Button } from '@/components/ui/button';
import { ScrollArea } from '@/components/ui/scroll-area';
import { Separator } from '@/components/ui/separator';
import { cn } from '@/lib/utils';
import type { CmsPostStatus } from '@/types/cms-publish';

interface PublishPreviewPanelProps {
  title?: string;
  excerpt?: string;
  content?: string;
  featuredImageUrl?: string;
  siteUrl?: string;
  slug?: string;
  categories?: string[];
  tags?: string[];
  status: CmsPostStatus;
  scheduledAt?: Date | null;
}

export function PublishPreviewPanel({
  title = '',
  excerpt,
  content = '',
  featuredImageUrl,
  siteUrl,
  slug,
  categories = [],
  tags = [],
  status,
  scheduledAt,
}: PublishPreviewPanelProps) {
  const [previewMode, setPreviewMode] = React.useState<'desktop' | 'mobile'>('desktop');

  // Generate preview URL
  const previewUrl = React.useMemo(() => {
    if (!siteUrl) return '';
    const finalSlug = slug || (title ? title.toLowerCase().replace(/[^a-z0-9]+/g, '-').replace(/-+/g, '-').replace(/^-|-$/g, '') : 'untitled');
    return `${siteUrl.replace(/\/$/, '')}/${finalSlug}`;
  }, [siteUrl, slug, title]);

  // Format scheduled date
  const formattedSchedule = React.useMemo(() => {
    if (!scheduledAt) return null;
    return scheduledAt.toLocaleString('en-US', {
      weekday: 'short',
      month: 'short',
      day: 'numeric',
      hour: 'numeric',
      minute: '2-digit',
    });
  }, [scheduledAt]);

  // Strip HTML tags for plain text preview
  const plainTextExcerpt = React.useMemo(() => {
    if (excerpt) return excerpt;
    if (!content) return '';
    // Generate excerpt from content (browser-only)
    if (typeof document === 'undefined') {
      // SSR fallback - basic HTML strip
      const text = content.replace(/<[^>]*>/g, '');
      return text.substring(0, 160) + (text.length > 160 ? '...' : '');
    }
    const div = document.createElement('div');
    div.innerHTML = content;
    const text = div.textContent || div.innerText || '';
    return text.substring(0, 160) + (text.length > 160 ? '...' : '');
  }, [excerpt, content]);

  return (
    <div className="h-full flex flex-col bg-muted/30 rounded-lg border">
      {/* Preview header */}
      <div className="flex items-center justify-between p-3 border-b bg-background rounded-t-lg">
        <h4 className="font-medium text-sm">Live Preview</h4>
        <div className="flex items-center gap-1">
          <Button
            variant={previewMode === 'desktop' ? 'secondary' : 'ghost'}
            size="icon"
            className="h-8 w-8"
            onClick={() => setPreviewMode('desktop')}
          >
            <Monitor className="h-4 w-4" />
          </Button>
          <Button
            variant={previewMode === 'mobile' ? 'secondary' : 'ghost'}
            size="icon"
            className="h-8 w-8"
            onClick={() => setPreviewMode('mobile')}
          >
            <Smartphone className="h-4 w-4" />
          </Button>
        </div>
      </div>

      {/* Preview content */}
      <ScrollArea className="flex-1 p-4">
        <div
          className={cn(
            'mx-auto bg-background rounded-lg shadow-sm border transition-all',
            previewMode === 'mobile' ? 'max-w-[375px]' : 'max-w-full'
          )}
        >
          {/* Featured image */}
          {featuredImageUrl && (
            <div className="aspect-video bg-muted overflow-hidden rounded-t-lg">
              <img
                src={featuredImageUrl}
                alt="Featured"
                className="w-full h-full object-cover"
                onError={(e) => {
                  (e.target as HTMLImageElement).style.display = 'none';
                }}
              />
            </div>
          )}

          {/* Post content */}
          <div className="p-4 space-y-3">
            {/* Status badge */}
            <div className="flex items-center gap-2">
              <Badge
                variant={
                  status === 'publish' ? 'default' :
                  status === 'draft' ? 'secondary' : 'outline'
                }
              >
                {status === 'publish' ? 'Public' :
                 status === 'draft' ? 'Draft' : 'Scheduled'}
              </Badge>
              {status === 'scheduled' && formattedSchedule && (
                <span className="text-xs text-muted-foreground flex items-center gap-1">
                  <Calendar className="h-3 w-3" />
                  {formattedSchedule}
                </span>
              )}
            </div>

            {/* Title */}
            <h1 className={cn(
              'font-bold leading-tight',
              previewMode === 'mobile' ? 'text-xl' : 'text-2xl'
            )}>
              {title || 'Untitled Post'}
            </h1>

            {/* URL preview */}
            {previewUrl && (
              <p className="text-xs text-green-600 truncate">
                {previewUrl}
              </p>
            )}

            {/* Excerpt */}
            {plainTextExcerpt && (
              <p className={cn(
                'text-muted-foreground',
                previewMode === 'mobile' ? 'text-sm' : 'text-base'
              )}>
                {plainTextExcerpt}
              </p>
            )}

            <Separator className="my-3" />

            {/* Categories and Tags */}
            <div className="space-y-2">
              {categories.length > 0 && (
                <div className="flex flex-wrap items-center gap-1">
                  <span className="text-xs text-muted-foreground">Categories:</span>
                  {categories.map((cat) => (
                    <Badge key={cat} variant="outline" className="text-xs">
                      {cat}
                    </Badge>
                  ))}
                </div>
              )}
              {tags.length > 0 && (
                <div className="flex flex-wrap items-center gap-1">
                  <Tag className="h-3 w-3 text-muted-foreground" />
                  {tags.map((tag) => (
                    <Badge key={tag} variant="secondary" className="text-xs">
                      {tag}
                    </Badge>
                  ))}
                </div>
              )}
            </div>

            <Separator className="my-3" />

            {/* Content preview */}
            <div
              className={cn(
                'prose prose-sm max-w-none',
                previewMode === 'mobile' && 'text-sm'
              )}
              dangerouslySetInnerHTML={{
                __html: content ? (content.substring(0, 500) + (content.length > 500 ? '...' : '')) : '<p class="text-muted-foreground">No content to preview</p>'
              }}
            />
          </div>
        </div>
      </ScrollArea>

      {/* Preview footer */}
      <div className="p-3 border-t bg-background rounded-b-lg">
        <p className="text-xs text-muted-foreground text-center">
          This is a preview. Actual appearance may vary based on your WordPress theme.
        </p>
      </div>
    </div>
  );
}

export default PublishPreviewPanel;
