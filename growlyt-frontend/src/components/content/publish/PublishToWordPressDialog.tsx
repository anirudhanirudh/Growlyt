'use client';

import * as React from 'react';
import { Loader2, ExternalLink, CheckCircle2, AlertCircle, Globe, Calendar } from 'lucide-react';
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogHeader,
  DialogTitle,
  DialogFooter,
} from '@/components/ui/dialog';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import { Badge } from '@/components/ui/badge';
import { Separator } from '@/components/ui/separator';
import { RadioGroup, RadioGroupItem } from '@/components/ui/radio-group';
import { Switch } from '@/components/ui/switch';
import { toast } from 'sonner';
import { useUnifiedSites } from '@/lib/hooks/useUnifiedSites';
import { usePublishToWordPress, useSchedulePublish, useArticlePublishStatus } from '@/lib/hooks/useCmsPublish';
import { WordPressCategorySelect } from './WordPressCategorySelect';
import { WordPressTagInput } from './WordPressTagInput';
import { FeaturedImageUploader } from './FeaturedImageUploader';
import { PublishPreviewPanel } from './PublishPreviewPanel';
import type { UnifiedSite } from '@/types/unified-sites';
import type { CmsPostStatus } from '@/types/cms-publish';
import { cn } from '@/lib/utils';

interface Article {
  id: string;
  title: string;
  content: string;
  excerpt?: string;
  slug?: string;
  featuredImageUrl?: string;
}

interface PublishToWordPressDialogProps {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  article: Article;
  onSuccess?: (publishedUrl: string) => void;
}

export function PublishToWordPressDialog({
  open,
  onOpenChange,
  article,
  onSuccess,
}: PublishToWordPressDialogProps) {
  // State
  const [selectedSiteId, setSelectedSiteId] = React.useState<string>('');
  const [postStatus, setPostStatus] = React.useState<CmsPostStatus>('publish');
  const [categories, setCategories] = React.useState<string[]>([]);
  const [tags, setTags] = React.useState<string[]>([]);
  const [customSlug, setCustomSlug] = React.useState<string>('');
  const [featuredImageUrl, setFeaturedImageUrl] = React.useState<string | undefined>(
    article.featuredImageUrl
  );
  const [allowComments, setAllowComments] = React.useState(true);
  const [scheduledDate, setScheduledDate] = React.useState<Date | null>(null);
  const [publishResult, setPublishResult] = React.useState<{
    success: boolean;
    url?: string;
    message?: string;
  } | null>(null);

  // Fetch connected external sites
  const { data: sitesResponse, isLoading: sitesLoading } = useUnifiedSites({
    hostingType: 'EXTERNAL',
  });

  // Get article publish status
  const { data: publishStatus } = useArticlePublishStatus(article.id);

  // Publish mutations
  const publishMutation = usePublishToWordPress();
  const scheduleMutation = useSchedulePublish();

  // Filter to only CMS-connected sites
  const connectedSites = React.useMemo(() => {
    if (!sitesResponse?.content) return [];
    return sitesResponse.content.filter(
      (site: UnifiedSite) => site.isCmsConnected && site.hostingType === 'EXTERNAL'
    );
  }, [sitesResponse]);

  // Selected site details
  const selectedSite = React.useMemo(() => {
    return connectedSites.find((site: UnifiedSite) => site.id === selectedSiteId);
  }, [connectedSites, selectedSiteId]);

  // Check if already published to selected site
  const alreadyPublished = React.useMemo(() => {
    if (!publishStatus?.sites || !selectedSiteId) return null;
    return publishStatus.sites.find(
      (s) => s.siteId === selectedSiteId && s.isPublished
    );
  }, [publishStatus, selectedSiteId]);

  // Reset state when dialog opens
  React.useEffect(() => {
    if (open) {
      setPublishResult(null);
      setPostStatus('publish');
      setCategories([]);
      setTags([]);
      setCustomSlug('');
      setFeaturedImageUrl(article.featuredImageUrl);
      setAllowComments(true);
      setScheduledDate(null);
      // Auto-select first connected site
      if (connectedSites.length > 0 && !selectedSiteId) {
        setSelectedSiteId(connectedSites[0].id);
      }
    }
  }, [open, connectedSites, selectedSiteId, article.featuredImageUrl]);

  // Handle publish
  const handlePublish = async () => {
    if (!selectedSiteId) {
      toast.error('Please select a site');
      return;
    }

    try {
      const baseRequest = {
        externalSiteId: selectedSiteId,
        sourceArticleId: article.id,
        sourceType: 'ARTICLE' as const,
        title: article.title,
        content: article.content,
        excerpt: article.excerpt,
        slug: customSlug || article.slug,
        featuredImageUrl: featuredImageUrl,
        categories: categories.length > 0 ? categories : undefined,
        tags: tags.length > 0 ? tags : undefined,
        meta: {
          comment_status: allowComments ? 'open' : 'closed',
        },
      };

      let result;

      if (postStatus === 'scheduled' && scheduledDate) {
        // Schedule publish
        result = await scheduleMutation.mutateAsync({
          ...baseRequest,
          scheduledAt: scheduledDate.toISOString(),
          publishOptions: {
            status: 'scheduled',
            categories: baseRequest.categories,
            tags: baseRequest.tags,
            featuredImageUrl: baseRequest.featuredImageUrl,
            excerpt: baseRequest.excerpt,
            slug: baseRequest.slug,
            meta: baseRequest.meta,
          },
        });
      } else {
        // Immediate publish
        result = await publishMutation.mutateAsync({
          ...baseRequest,
          status: postStatus,
        });
      }

      if (result.status === 'PUBLISHED' || result.status === 'PENDING' || result.status === 'SCHEDULED') {
        setPublishResult({
          success: true,
          url: result.publishedUrl,
          message: result.message || 'Successfully published!',
        });
        toast.success(
          postStatus === 'scheduled'
            ? 'Article scheduled successfully!'
            : 'Article published successfully!'
        );
        if (result.publishedUrl && onSuccess) {
          onSuccess(result.publishedUrl);
        }
      } else {
        setPublishResult({
          success: false,
          message: result.errorMessage || 'Publish failed',
        });
        toast.error(result.errorMessage || 'Failed to publish article');
      }
    } catch (error) {
      const errorMessage =
        error instanceof Error ? error.message : 'Failed to publish article';
      setPublishResult({
        success: false,
        message: errorMessage,
      });
      toast.error(errorMessage);
    }
  };

  // Is any mutation pending
  const isPending = publishMutation.isPending || scheduleMutation.isPending;

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="max-w-[900px] h-[80vh] p-0 gap-0">
        <DialogHeader className="px-6 py-4 border-b">
          <DialogTitle className="flex items-center gap-2">
            <Globe className="h-5 w-5" />
            Publish to WordPress
          </DialogTitle>
          <DialogDescription>
            Configure and preview your post before publishing to WordPress.
          </DialogDescription>
        </DialogHeader>

        {publishResult ? (
          // Result state
          <div className="flex-1 flex items-center justify-center py-12">
            {publishResult.success ? (
              <div className="text-center space-y-4">
                <CheckCircle2 className="h-16 w-16 text-green-500 mx-auto" />
                <div>
                  <h3 className="text-xl font-semibold mb-2">
                    {postStatus === 'scheduled' ? 'Scheduled!' : 'Published!'}
                  </h3>
                  <p className="text-muted-foreground">{publishResult.message}</p>
                </div>
                {publishResult.url && (
                  <Button asChild variant="outline">
                    <a
                      href={publishResult.url}
                      target="_blank"
                      rel="noopener noreferrer"
                    >
                      <ExternalLink className="h-4 w-4 mr-2" />
                      View on WordPress
                    </a>
                  </Button>
                )}
                <Button onClick={() => onOpenChange(false)}>Done</Button>
              </div>
            ) : (
              <div className="text-center space-y-4">
                <AlertCircle className="h-16 w-16 text-destructive mx-auto" />
                <div>
                  <h3 className="text-xl font-semibold mb-2">Publish Failed</h3>
                  <p className="text-muted-foreground">{publishResult.message}</p>
                </div>
                <Button onClick={() => setPublishResult(null)}>Try Again</Button>
              </div>
            )}
          </div>
        ) : (
          // Form state - 2 panel layout
          <div className="flex-1 flex overflow-hidden">
            {/* Left panel - Settings */}
            <div className="w-[380px] border-r overflow-y-auto">
              <div className="p-4 space-y-5">
                {/* Site Selector */}
                <div className="space-y-2">
                  <Label htmlFor="site">WordPress Site</Label>
                  {sitesLoading ? (
                    <div className="flex items-center gap-2 text-muted-foreground">
                      <Loader2 className="h-4 w-4 animate-spin" />
                      Loading sites...
                    </div>
                  ) : connectedSites.length === 0 ? (
                    <div className="p-4 rounded-lg border border-dashed text-center">
                      <p className="text-sm text-muted-foreground mb-2">
                        No connected WordPress sites.
                      </p>
                      <Button variant="outline" size="sm" asChild>
                        <a href="/sites">Connect a Site</a>
                      </Button>
                    </div>
                  ) : (
                    <Select value={selectedSiteId} onValueChange={setSelectedSiteId}>
                      <SelectTrigger>
                        <SelectValue placeholder="Select WordPress site" />
                      </SelectTrigger>
                      <SelectContent>
                        {connectedSites.map((site: UnifiedSite) => (
                          <SelectItem key={site.id} value={site.id}>
                            <div className="flex items-center gap-2">
                              <span>{site.name}</span>
                              <Badge variant="outline" className="text-xs">
                                {site.platformType}
                              </Badge>
                            </div>
                          </SelectItem>
                        ))}
                      </SelectContent>
                    </Select>
                  )}
                </div>

                {/* Already published warning */}
                {alreadyPublished && (
                  <div className="p-3 rounded-lg bg-yellow-50 border border-yellow-200 text-yellow-800 text-sm">
                    <strong>Note:</strong> Already published to this site.
                    {alreadyPublished.publishedUrl && (
                      <a
                        href={alreadyPublished.publishedUrl}
                        target="_blank"
                        rel="noopener noreferrer"
                        className="ml-1 underline"
                      >
                        View post
                      </a>
                    )}
                  </div>
                )}

                <Separator />

                {/* Post Status */}
                <div className="space-y-3">
                  <Label>Publish Status</Label>
                  <RadioGroup
                    value={postStatus}
                    onValueChange={(v: string) => setPostStatus(v as CmsPostStatus)}
                    className="space-y-2"
                  >
                    <div className="flex items-center space-x-2">
                      <RadioGroupItem value="publish" id="publish" />
                      <Label htmlFor="publish" className="font-normal cursor-pointer">
                        Publish Now
                      </Label>
                    </div>
                    <div className="flex items-center space-x-2">
                      <RadioGroupItem value="draft" id="draft" />
                      <Label htmlFor="draft" className="font-normal cursor-pointer">
                        Save as Draft
                      </Label>
                    </div>
                    <div className="flex items-center space-x-2">
                      <RadioGroupItem value="scheduled" id="scheduled" />
                      <Label htmlFor="scheduled" className="font-normal cursor-pointer">
                        Schedule
                      </Label>
                    </div>
                  </RadioGroup>

                  {/* Schedule date picker */}
                  {postStatus === 'scheduled' && (
                    <div className="pl-6 space-y-2">
                      <Label htmlFor="schedule-date" className="text-sm">
                        Schedule Date & Time
                      </Label>
                      <div className="flex items-center gap-2">
                        <Calendar className="h-4 w-4 text-muted-foreground" />
                        <Input
                          id="schedule-date"
                          type="datetime-local"
                          min={new Date().toISOString().slice(0, 16)}
                          onChange={(e) =>
                            setScheduledDate(e.target.value ? new Date(e.target.value) : null)
                          }
                          className="flex-1"
                        />
                      </div>
                    </div>
                  )}
                </div>

                <Separator />

                {/* Featured Image */}
                <div className="space-y-2">
                  <Label>Featured Image</Label>
                  <FeaturedImageUploader
                    imageUrl={featuredImageUrl}
                    onChange={setFeaturedImageUrl}
                    disabled={!selectedSiteId}
                  />
                </div>

                <Separator />

                {/* Categories */}
                <div className="space-y-2">
                  <Label>Categories</Label>
                  <WordPressCategorySelect
                    siteId={selectedSiteId}
                    selectedCategories={categories}
                    onChange={setCategories}
                    disabled={!selectedSiteId}
                  />
                </div>

                {/* Tags */}
                <div className="space-y-2">
                  <Label>Tags</Label>
                  <WordPressTagInput
                    siteId={selectedSiteId}
                    selectedTags={tags}
                    onChange={setTags}
                    disabled={!selectedSiteId}
                  />
                </div>

                <Separator />

                {/* Custom Slug */}
                <div className="space-y-2">
                  <Label htmlFor="slug">Custom Slug (optional)</Label>
                  <Input
                    id="slug"
                    placeholder={article.slug || 'auto-generated-from-title'}
                    value={customSlug}
                    onChange={(e) => setCustomSlug(e.target.value)}
                  />
                </div>

                {/* Allow Comments */}
                <div className="flex items-center justify-between">
                  <Label htmlFor="comments" className="cursor-pointer">
                    Allow Comments
                  </Label>
                  <Switch
                    id="comments"
                    checked={allowComments}
                    onCheckedChange={setAllowComments}
                  />
                </div>
              </div>
            </div>

            {/* Right panel - Preview */}
            <div className="flex-1 overflow-hidden">
              <PublishPreviewPanel
                title={article.title}
                excerpt={article.excerpt}
                content={article.content}
                featuredImageUrl={featuredImageUrl}
                siteUrl={selectedSite?.url}
                slug={customSlug || article.slug}
                categories={categories}
                tags={tags}
                status={postStatus}
                scheduledAt={scheduledDate}
              />
            </div>
          </div>
        )}

        {!publishResult && (
          <DialogFooter className="px-6 py-4 border-t">
            <Button variant="outline" onClick={() => onOpenChange(false)}>
              Cancel
            </Button>
            <Button
              onClick={handlePublish}
              disabled={
                !selectedSiteId ||
                isPending ||
                connectedSites.length === 0 ||
                (postStatus === 'scheduled' && !scheduledDate)
              }
            >
              {isPending ? (
                <>
                  <Loader2 className="h-4 w-4 mr-2 animate-spin" />
                  {postStatus === 'scheduled' ? 'Scheduling...' : 'Publishing...'}
                </>
              ) : postStatus === 'scheduled' ? (
                'Schedule Post'
              ) : postStatus === 'draft' ? (
                'Save as Draft'
              ) : (
                'Publish to WordPress'
              )}
            </Button>
          </DialogFooter>
        )}
      </DialogContent>
    </Dialog>
  );
}

export default PublishToWordPressDialog;
