'use client';

import { useState, useEffect, useCallback } from 'react';
import { useParams, useRouter } from 'next/navigation';
import { motion } from 'framer-motion';
import { useForm, Controller } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Textarea } from '@/components/ui/textarea';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Skeleton } from '@/components/ui/skeleton';
import { Badge } from '@/components/ui/badge';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import {
  Tabs,
  TabsContent,
  TabsList,
  TabsTrigger,
} from '@/components/ui/tabs';
import { Separator } from '@/components/ui/separator';
import {
  Sheet,
  SheetContent,
  SheetDescription,
  SheetHeader,
  SheetTitle,
} from '@/components/ui/sheet';
import { ScrollArea } from '@/components/ui/scroll-area';
import { ContentStatusBadge } from '@/components/content/shared/ContentStatusBadge';
import { SEOScoreRing } from '@/components/content/shared/SEOScoreRing';
import { PublishToWordPressDialog, PublishStatusBadge } from '@/components/content/publish';
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuTrigger,
} from '@/components/ui/dropdown-menu';
import {
  Save,
  ArrowLeft,
  Eye,
  Send,
  Clock,
  Wand2,
  FileText,
  Settings,
  Search,
  CheckCircle2,
  AlertCircle,
  Loader2,
  Image as ImageIcon,
  Link2,
  BarChart3,
  History,
  ChevronRight,
  Globe,
  ChevronDown,
} from 'lucide-react';
import { useArticle, useUpdateArticle, usePublishArticle, useArticleVersions } from '@/hooks/useContent';
import { formatRelativeTime, debounce } from '@/lib/utils';
import type { Article, ContentStatus } from '@/types/content';

const articleSchema = z.object({
  title: z.string().min(1, 'Title is required').max(200, 'Title too long'),
  slug: z.string().min(1, 'Slug is required').regex(/^[a-z0-9-]+$/, 'Invalid slug format'),
  content: z.string().min(100, 'Content must be at least 100 characters'),
  excerpt: z.string().max(300, 'Excerpt too long').optional(),
  metaTitle: z.string().max(60, 'Meta title should be under 60 characters').optional(),
  metaDescription: z.string().max(160, 'Meta description should be under 160 characters').optional(),
  focusKeyphrase: z.string().optional(),
  category: z.string().optional(),
  tags: z.array(z.string()).optional(),
});

type ArticleFormData = z.infer<typeof articleSchema>;

export default function ArticleEditorPage() {
  const params = useParams();
  const router = useRouter();
  const articleId = params.articleId as string;

  // Mounted state to prevent hydration mismatch between server and client
  const [mounted, setMounted] = useState(false);
  const [activeTab, setActiveTab] = useState('content');
  const [isSaving, setIsSaving] = useState(false);
  const [lastSaved, setLastSaved] = useState<Date | null>(null);
  const [showPreview, setShowPreview] = useState(false);
  const [wordCount, setWordCount] = useState(0);
  const [readingTime, setReadingTime] = useState(0);
  const [showWordPressDialog, setShowWordPressDialog] = useState(false);

  // Set mounted to true after hydration completes
  useEffect(() => {
    setMounted(true);
  }, []);

  const { data: article, isLoading: articleLoading } = useArticle(articleId);
  const { data: versions } = useArticleVersions(articleId);
  const updateArticle = useUpdateArticle();
  const publishArticle = usePublishArticle();

  const {
    register,
    control,
    handleSubmit,
    watch,
    setValue,
    formState: { errors, isDirty },
    reset,
  } = useForm<ArticleFormData>({
    resolver: zodResolver(articleSchema),
    defaultValues: {
      title: '',
      slug: '',
      content: '',
      excerpt: '',
      metaTitle: '',
      metaDescription: '',
      focusKeyphrase: '',
      category: '',
      tags: [],
    },
  });

  const content = watch('content');
  const title = watch('title');

  // Populate form when article loads
  useEffect(() => {
    if (article) {
      reset({
        title: article.title,
        slug: article.slug,
        content: article.content,
        excerpt: article.excerpt || '',
        metaTitle: article.metaTitle || '',
        metaDescription: article.metaDescription || '',
        focusKeyphrase: article.focusKeyphrase || '',
        category: article.category || '',
        tags: article.tags || [],
      });
    }
  }, [article, reset]);

  // Calculate word count and reading time
  useEffect(() => {
    if (content) {
      const words = content.trim().split(/\s+/).filter(Boolean).length;
      setWordCount(words);
      setReadingTime(Math.ceil(words / 200));
    } else {
      setWordCount(0);
      setReadingTime(0);
    }
  }, [content]);

  // Auto-generate slug from title
  useEffect(() => {
    if (title && !article?.slug) {
      const slug = title
        .toLowerCase()
        .replace(/[^a-z0-9\s-]/g, '')
        .replace(/\s+/g, '-')
        .replace(/-+/g, '-')
        .substring(0, 100);
      setValue('slug', slug);
    }
  }, [title, article, setValue]);

  // Debounced auto-save
  const debouncedSave = useCallback(
    debounce(async (data: ArticleFormData) => {
      if (!isDirty) return;
      setIsSaving(true);
      try {
        await updateArticle.mutateAsync({
          articleId,
          data: {
            title: data.title,
            slug: data.slug,
            content: data.content,
            excerpt: data.excerpt,
            metaTitle: data.metaTitle,
            metaDescription: data.metaDescription,
            focusKeyphrase: data.focusKeyphrase,
            category: data.category,
            tags: data.tags,
          },
        });
        setLastSaved(new Date());
      } catch (error) {
        console.error('Auto-save failed:', error);
      } finally {
        setIsSaving(false);
      }
    }, 3000),
    [articleId, isDirty, updateArticle]
  );

  // Watch for changes and auto-save
  useEffect(() => {
    const subscription = watch((data) => {
      if (isDirty) {
        debouncedSave(data as ArticleFormData);
      }
    });
    return () => subscription.unsubscribe();
  }, [watch, isDirty, debouncedSave]);

  const onSubmit = async (data: ArticleFormData) => {
    setIsSaving(true);
    try {
      await updateArticle.mutateAsync({
        articleId,
        data: {
          title: data.title,
          slug: data.slug,
          content: data.content,
          excerpt: data.excerpt,
          metaTitle: data.metaTitle,
          metaDescription: data.metaDescription,
          focusKeyphrase: data.focusKeyphrase,
          category: data.category,
          tags: data.tags,
        },
      });
      setLastSaved(new Date());
    } catch (error) {
      console.error('Save failed:', error);
    } finally {
      setIsSaving(false);
    }
  };

  const handlePublish = async () => {
    await handleSubmit(onSubmit)();
    await publishArticle.mutateAsync(articleId);
  };

  const getSEOCheckStatus = (check: string): 'OK' | 'WARNING' | 'ERROR' => {
    if (!article?.seoAnalysis?.checks?.[check]) return 'OK';
    return article.seoAnalysis.checks[check].status;
  };

  // Show loading skeleton until mounted and data is loaded
  // This prevents hydration mismatch between server (no cache) and client (with cache)
  if (!mounted || articleLoading) {
    return (
      <div className="p-6 space-y-6">
        <Skeleton className="h-12 w-full" />
        <Skeleton className="h-96 w-full" />
      </div>
    );
  }

  if (!article) {
    return (
      <div className="p-6 text-center">
        <h2 className="text-xl font-semibold">Article not found</h2>
        <Button variant="link" onClick={() => router.back()}>
          Go back
        </Button>
      </div>
    );
  }

  return (
    <div className="flex h-full">
      {/* Main Editor Area */}
      <div className="flex-1 flex flex-col min-w-0">
        {/* Top Bar */}
        <motion.div
          initial={{ opacity: 0, y: -10 }}
          animate={{ opacity: 1, y: 0 }}
          className="flex items-center justify-between px-6 py-4 border-b bg-background sticky top-0 z-10"
        >
          <div className="flex items-center gap-4">
            <Button variant="ghost" size="icon" onClick={() => router.back()}>
              <ArrowLeft className="h-4 w-4" />
            </Button>
            <div>
              <div className="flex items-center gap-2">
                <h1 className="text-lg font-semibold truncate max-w-md">
                  {title || 'Untitled Article'}
                </h1>
                <ContentStatusBadge status={article.status} size="sm" />
                <PublishStatusBadge articleId={articleId} variant="compact" />
              </div>
              <div className="flex items-center gap-3 text-sm text-muted-foreground">
                <span>{wordCount} words</span>
                <span>{readingTime} min read</span>
                {lastSaved && (
                  <span className="flex items-center gap-1">
                    <CheckCircle2 className="h-3 w-3 text-emerald-500" />
                    Saved {formatRelativeTime(lastSaved)}
                  </span>
                )}
                {isSaving && (
                  <span className="flex items-center gap-1">
                    <Loader2 className="h-3 w-3 animate-spin" />
                    Saving...
                  </span>
                )}
              </div>
            </div>
          </div>

          <div className="flex items-center gap-2">
            <Button variant="outline" size="sm" onClick={() => setShowPreview(!showPreview)}>
              <Eye className="mr-2 h-4 w-4" />
              Preview
            </Button>
            <Button
              variant="outline"
              size="sm"
              onClick={handleSubmit(onSubmit)}
              disabled={!isDirty || isSaving}
            >
              <Save className="mr-2 h-4 w-4" />
              Save
            </Button>
            {article.status !== 'PUBLISHED' && (
              <Button
                size="sm"
                onClick={handlePublish}
                disabled={publishArticle.isPending}
              >
                {publishArticle.isPending ? (
                  <Loader2 className="mr-2 h-4 w-4 animate-spin" />
                ) : (
                  <Send className="mr-2 h-4 w-4" />
                )}
                Publish
              </Button>
            )}
            {/* External Publishing Dropdown */}
            <DropdownMenu>
              <DropdownMenuTrigger asChild>
                <Button variant="outline" size="sm" className="gap-1">
                  <Globe className="h-4 w-4" />
                  External
                  <ChevronDown className="h-3 w-3" />
                </Button>
              </DropdownMenuTrigger>
              <DropdownMenuContent align="end">
                <DropdownMenuItem onClick={() => setShowWordPressDialog(true)}>
                  <Globe className="mr-2 h-4 w-4" />
                  Publish to WordPress
                </DropdownMenuItem>
              </DropdownMenuContent>
            </DropdownMenu>
          </div>
        </motion.div>

        {/* Editor Content */}
        <div className="flex-1 overflow-y-auto">
          <form onSubmit={handleSubmit(onSubmit)} className="max-w-4xl mx-auto p-6 space-y-6">
            {/* Title */}
            <div className="space-y-2">
              <Input
                {...register('title')}
                placeholder="Article title..."
                className="text-3xl font-bold border-0 px-0 focus-visible:ring-0 placeholder:text-muted-foreground/50"
              />
              {errors.title && (
                <p className="text-sm text-destructive">{errors.title.message}</p>
              )}
            </div>

            {/* URL Slug */}
            <div className="flex items-center gap-2 text-sm text-muted-foreground">
              <span>yourdomain.com/blog/</span>
              <Input
                {...register('slug')}
                className="h-7 w-48 text-sm"
              />
              {errors.slug && (
                <p className="text-sm text-destructive">{errors.slug.message}</p>
              )}
            </div>

            {/* Content Tabs */}
            <Tabs value={activeTab} onValueChange={setActiveTab}>
              <TabsList>
                <TabsTrigger value="content" className="gap-2">
                  <FileText className="h-4 w-4" />
                  Content
                </TabsTrigger>
                <TabsTrigger value="seo" className="gap-2">
                  <Search className="h-4 w-4" />
                  SEO
                </TabsTrigger>
                <TabsTrigger value="settings" className="gap-2">
                  <Settings className="h-4 w-4" />
                  Settings
                </TabsTrigger>
              </TabsList>

              <TabsContent value="content" className="mt-6 space-y-6">
                {/* Excerpt */}
                <div className="space-y-2">
                  <Label>Excerpt</Label>
                  <Textarea
                    {...register('excerpt')}
                    placeholder="Brief summary of your article..."
                    rows={2}
                    className="resize-none"
                  />
                  <p className="text-xs text-muted-foreground">
                    {watch('excerpt')?.length || 0}/300 characters
                  </p>
                </div>

                {/* Main Content */}
                <div className="space-y-2">
                  <Label>Content</Label>
                  <Textarea
                    {...register('content')}
                    placeholder="Start writing your article..."
                    rows={25}
                    className="font-mono text-sm"
                  />
                  {errors.content && (
                    <p className="text-sm text-destructive">{errors.content.message}</p>
                  )}
                </div>
              </TabsContent>

              <TabsContent value="seo" className="mt-6 space-y-6">
                {/* Focus Keyphrase */}
                <div className="space-y-2">
                  <Label>Focus Keyphrase</Label>
                  <Input
                    {...register('focusKeyphrase')}
                    placeholder="Primary keyword for this article"
                  />
                </div>

                {/* Meta Title */}
                <div className="space-y-2">
                  <Label>Meta Title</Label>
                  <Input
                    {...register('metaTitle')}
                    placeholder={title || 'Enter meta title...'}
                  />
                  <p className="text-xs text-muted-foreground">
                    {watch('metaTitle')?.length || 0}/60 characters
                  </p>
                </div>

                {/* Meta Description */}
                <div className="space-y-2">
                  <Label>Meta Description</Label>
                  <Textarea
                    {...register('metaDescription')}
                    placeholder="Brief description for search results..."
                    rows={3}
                  />
                  <p className="text-xs text-muted-foreground">
                    {watch('metaDescription')?.length || 0}/160 characters
                  </p>
                </div>

                {/* SEO Preview */}
                <Card>
                  <CardHeader>
                    <CardTitle className="text-sm">Search Preview</CardTitle>
                  </CardHeader>
                  <CardContent className="space-y-1">
                    <p className="text-blue-600 text-lg hover:underline cursor-pointer">
                      {watch('metaTitle') || title || 'Article Title'}
                    </p>
                    <p className="text-emerald-700 text-sm">
                      yourdomain.com/blog/{watch('slug') || 'article-slug'}
                    </p>
                    <p className="text-sm text-muted-foreground line-clamp-2">
                      {watch('metaDescription') || watch('excerpt') || 'Article description will appear here...'}
                    </p>
                  </CardContent>
                </Card>
              </TabsContent>

              <TabsContent value="settings" className="mt-6 space-y-6">
                {/* Category */}
                <div className="space-y-2">
                  <Label>Category</Label>
                  <Input
                    {...register('category')}
                    placeholder="e.g., Marketing, Technology"
                  />
                </div>

                {/* Tags */}
                <div className="space-y-2">
                  <Label>Tags</Label>
                  <Input
                    placeholder="Enter tags separated by commas"
                    defaultValue={article.tags?.join(', ')}
                    onChange={(e) => {
                      const tags = e.target.value.split(',').map((t) => t.trim()).filter(Boolean);
                      setValue('tags', tags);
                    }}
                  />
                  <div className="flex flex-wrap gap-2">
                    {watch('tags')?.map((tag, i) => (
                      <Badge key={i} variant="secondary">
                        {tag}
                      </Badge>
                    ))}
                  </div>
                </div>

                {/* Version History */}
                {versions && versions.length > 0 && (
                  <div className="space-y-2">
                    <Label className="flex items-center gap-2">
                      <History className="h-4 w-4" />
                      Version History
                    </Label>
                    <Card>
                      <CardContent className="divide-y p-0">
                        {versions.slice(0, 5).map((version) => (
                          <div
                            key={version.id}
                            className="flex items-center justify-between p-3 hover:bg-muted/50 cursor-pointer"
                          >
                            <div>
                              <p className="font-medium">Version {version.version}</p>
                              <p className="text-sm text-muted-foreground">
                                {formatRelativeTime(version.createdAt)}
                              </p>
                            </div>
                            <ChevronRight className="h-4 w-4 text-muted-foreground" />
                          </div>
                        ))}
                      </CardContent>
                    </Card>
                  </div>
                )}
              </TabsContent>
            </Tabs>
          </form>
        </div>
      </div>

      {/* Right Sidebar - SEO Analysis */}
      <motion.div
        initial={{ opacity: 0, x: 20 }}
        animate={{ opacity: 1, x: 0 }}
        className="w-80 border-l bg-muted/30 overflow-y-auto"
      >
        <div className="p-4 space-y-6">
          {/* SEO Score */}
          <div className="text-center">
            <SEOScoreRing score={article.seoScore} size="lg" showLabel />
            <p className="text-sm text-muted-foreground mt-2">SEO Score</p>
          </div>

          <Separator />

          {/* Quick Stats */}
          <div className="grid grid-cols-2 gap-4">
            <div className="text-center">
              <p className="text-2xl font-bold">{wordCount}</p>
              <p className="text-xs text-muted-foreground">Words</p>
            </div>
            <div className="text-center">
              <p className="text-2xl font-bold">{readingTime}</p>
              <p className="text-xs text-muted-foreground">Min Read</p>
            </div>
          </div>

          <Separator />

          {/* SEO Checks */}
          <div className="space-y-3">
            <h3 className="font-medium text-sm">SEO Analysis</h3>
            {article.seoAnalysis?.recommendations?.slice(0, 5).map((rec: { priority?: string; message?: string }, i: number) => (
              <div key={i} className="flex items-start gap-2 text-sm">
                {rec.priority === 'HIGH' ? (
                  <AlertCircle className="h-4 w-4 text-red-500 mt-0.5 flex-shrink-0" />
                ) : rec.priority === 'MEDIUM' ? (
                  <AlertCircle className="h-4 w-4 text-amber-500 mt-0.5 flex-shrink-0" />
                ) : (
                  <CheckCircle2 className="h-4 w-4 text-emerald-500 mt-0.5 flex-shrink-0" />
                )}
                <span className="text-muted-foreground">{rec.message}</span>
              </div>
            ))}
          </div>

          <Separator />

          {/* AI Assistant */}
          <div className="space-y-3">
            <h3 className="font-medium text-sm">AI Assistant</h3>
            <Button variant="outline" size="sm" className="w-full gap-2">
              <Wand2 className="h-4 w-4" />
              Improve Content
            </Button>
            <Button variant="outline" size="sm" className="w-full gap-2">
              <ImageIcon className="h-4 w-4" />
              Generate Images
            </Button>
            <Button variant="outline" size="sm" className="w-full gap-2">
              <Link2 className="h-4 w-4" />
              Add Internal Links
            </Button>
          </div>

          {/* Section Images Panel */}
          {article.sections && article.sections.length > 0 && (
            <>
              <Separator />
              <div className="space-y-3">
                <h3 className="font-medium text-sm flex items-center gap-2">
                  <ImageIcon className="h-4 w-4" />
                  Section Images
                </h3>
                <p className="text-xs text-muted-foreground">
                  {article.sections.length} sections with image prompts
                </p>
                <div className="space-y-3">
                  {article.sections.map((section: { id?: string | number; heading?: string; imageUrl?: string; imagePrompt?: string }) => (
                    <div
                      key={section.id}
                      className="rounded-lg border bg-background p-3 space-y-2"
                    >
                      <p className="font-medium text-sm line-clamp-1">
                        {section.heading}
                      </p>
                      {section.imageUrl ? (
                        <div className="relative rounded overflow-hidden">
                          <img
                            src={section.imageUrl}
                            alt={section.heading}
                            className="w-full h-20 object-cover"
                          />
                          <div className="absolute inset-0 bg-black/50 opacity-0 hover:opacity-100 transition-opacity flex items-center justify-center">
                            <Button size="sm" variant="secondary" className="gap-1">
                              <Wand2 className="h-3 w-3" />
                              Regenerate
                            </Button>
                          </div>
                        </div>
                      ) : section.imagePrompt ? (
                        <div className="space-y-2">
                          <p className="text-xs text-muted-foreground line-clamp-2">
                            {section.imagePrompt}
                          </p>
                          <Button size="sm" variant="outline" className="w-full gap-1">
                            <Wand2 className="h-3 w-3" />
                            Generate Image
                          </Button>
                        </div>
                      ) : (
                        <p className="text-xs text-muted-foreground italic">
                          No image prompt available
                        </p>
                      )}
                    </div>
                  ))}
                </div>
              </div>
            </>
          )}

          {/* Target Keyword */}
          {article.targetKeyword && (
            <>
              <Separator />
              <div className="space-y-2">
                <h3 className="font-medium text-sm">Target Keyword</h3>
                <Badge variant="secondary" className="text-sm">
                  {article.targetKeyword.keyword}
                </Badge>
                <div className="grid grid-cols-2 gap-2 text-xs text-muted-foreground">
                  <div>Vol: {article.targetKeyword.searchVolume}</div>
                  <div>KD: {article.targetKeyword.keywordDifficulty}</div>
                </div>
              </div>
            </>
          )}
        </div>
      </motion.div>

      {/* Publish to WordPress Dialog */}
      <PublishToWordPressDialog
        open={showWordPressDialog}
        onOpenChange={setShowWordPressDialog}
        article={{
          id: articleId,
          title: watch('title') || article.title,
          content: watch('content') || article.content,
          excerpt: watch('excerpt') || article.excerpt,
          slug: watch('slug') || article.slug,
          featuredImageUrl: article.featuredImage?.url,
        }}
        onSuccess={(url) => {
          // Optionally refresh article status after publishing
        }}
      />

      {/* Article Preview Sheet */}
      <Sheet open={showPreview} onOpenChange={setShowPreview}>
        <SheetContent side="right" className="w-full sm:max-w-2xl p-0">
          <SheetHeader className="px-6 py-4 border-b">
            <SheetTitle className="flex items-center gap-2">
              <Eye className="h-5 w-5" />
              Article Preview
            </SheetTitle>
            <SheetDescription>
              Preview how your article will appear when published
            </SheetDescription>
          </SheetHeader>
          <ScrollArea className="h-[calc(100vh-100px)]">
            <div className="p-6">
              {/* Featured Image */}
              {article.featuredImage?.url && (
                <div className="mb-6 rounded-lg overflow-hidden">
                  <img
                    src={article.featuredImage.url}
                    alt={article.featuredImage.alt || watch('title') || article.title}
                    className="w-full h-48 object-cover"
                  />
                </div>
              )}

              {/* Article Header */}
              <div className="mb-6 space-y-3">
                <div className="flex items-center gap-2">
                  <ContentStatusBadge status={article.status} />
                  {article.category && (
                    <Badge variant="outline">{article.category}</Badge>
                  )}
                </div>
                <h1 className="text-3xl font-bold leading-tight">
                  {watch('title') || article.title || 'Untitled Article'}
                </h1>
                {(watch('excerpt') || article.excerpt) && (
                  <p className="text-lg text-muted-foreground">
                    {watch('excerpt') || article.excerpt}
                  </p>
                )}
                <div className="flex items-center gap-4 text-sm text-muted-foreground">
                  <span>{wordCount} words</span>
                  <span>{readingTime} min read</span>
                </div>
              </div>

              <Separator className="my-6" />

              {/* Article Content */}
              <div
                className="prose prose-sm sm:prose max-w-none dark:prose-invert"
                dangerouslySetInnerHTML={{
                  __html: watch('content') || article.content || '<p class="text-muted-foreground">No content yet...</p>'
                }}
              />

              {/* Tags */}
              {article.tags && article.tags.length > 0 && (
                <>
                  <Separator className="my-6" />
                  <div className="flex flex-wrap gap-2">
                    {article.tags.map((tag: string) => (
                      <Badge key={tag} variant="secondary">
                        {tag}
                      </Badge>
                    ))}
                  </div>
                </>
              )}
            </div>
          </ScrollArea>
        </SheetContent>
      </Sheet>
    </div>
  );
}
