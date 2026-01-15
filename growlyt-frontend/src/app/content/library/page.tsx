'use client';

import { useState, useEffect } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Card, CardContent } from '@/components/ui/card';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { Skeleton } from '@/components/ui/skeleton';
import { PageLayout } from '@/components/layouts/page-layout';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import {
  FileText,
  Plus,
  Search,
  Filter,
  Grid,
  List,
  Globe,
  Clock,
  Edit3,
  Archive,
  Calendar,
  TrendingUp,
  Eye,
  BarChart3,
  Sparkles,
  PenLine,
  ChevronDown,
} from 'lucide-react';
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuTrigger,
} from '@/components/ui/dropdown-menu';
import { ArticleCard } from '@/components/content/articles/ArticleCard';
import { EmptyContentState } from '@/components/content/shared/EmptyContentState';
import { ContentStatusBadge } from '@/components/content/shared/ContentStatusBadge';
import { SEOScoreRing } from '@/components/content/shared/SEOScoreRing';
import { useArticles, useArticleStats, usePublishArticle, useUnpublishArticle, useDeleteArticle } from '@/hooks/useContent';
import { formatRelativeTime, formatNumber, truncate } from '@/lib/utils';
import type { Article, ContentStatus, ContentType } from '@/types/content';

export default function ContentLibraryPage() {
  // Mounted state to prevent hydration mismatch between server and client
  const [mounted, setMounted] = useState(false);
  const [searchQuery, setSearchQuery] = useState('');
  const [statusFilter, setStatusFilter] = useState<ContentStatus | 'all'>('all');
  const [typeFilter, setTypeFilter] = useState<ContentType | 'all'>('all');
  const [viewMode, setViewMode] = useState<'grid' | 'list'>('grid');
  const [activeTab, setActiveTab] = useState<'all' | 'published' | 'drafts' | 'scheduled'>('all');

  // Set mounted to true after hydration completes
  useEffect(() => {
    setMounted(true);
  }, []);

  const { data: articlesData, isLoading } = useArticles({
    search: searchQuery || undefined,
    status: statusFilter !== 'all' ? statusFilter : undefined,
    contentType: typeFilter !== 'all' ? typeFilter : undefined,
    size: 50,
  });
  const { data: stats } = useArticleStats();
  const publishArticle = usePublishArticle();
  const unpublishArticle = useUnpublishArticle();
  const deleteArticle = useDeleteArticle();

  const articles = articlesData?.content || [];

  const filteredArticles = articles.filter((article) => {
    if (activeTab === 'published' && article.status !== 'PUBLISHED') return false;
    if (activeTab === 'drafts' && article.status !== 'DRAFT' && article.status !== 'REVIEW') return false;
    if (activeTab === 'scheduled' && article.status !== 'SCHEDULED') return false;
    return true;
  });

  const statusCounts = {
    all: articles.length,
    published: articles.filter((a) => a.status === 'PUBLISHED').length,
    drafts: articles.filter((a) => a.status === 'DRAFT' || a.status === 'REVIEW').length,
    scheduled: articles.filter((a) => a.status === 'SCHEDULED').length,
  };

  const handleEdit = (article: Article) => {
    window.location.href = `/content/articles/${article.id}/edit`;
  };

  const handlePublish = async (article: Article) => {
    await publishArticle.mutateAsync(article.id);
  };

  const handleUnpublish = async (article: Article) => {
    await unpublishArticle.mutateAsync(article.id);
  };

  const handleDelete = async (article: Article) => {
    if (confirm('Are you sure you want to delete this article?')) {
      await deleteArticle.mutateAsync(article.id);
    }
  };

  return (
    <PageLayout
      title="Content Library"
      description="Manage all your articles and content in one place"
      actions={
        <DropdownMenu>
          <DropdownMenuTrigger asChild>
            <Button className="gap-2">
              <Plus className="h-4 w-4" />
              New Article
              <ChevronDown className="h-4 w-4" />
            </Button>
          </DropdownMenuTrigger>
          <DropdownMenuContent align="end">
            <DropdownMenuItem onClick={() => window.location.href = '/content/create'}>
              <Sparkles className="mr-2 h-4 w-4" />
              Generate with AI
            </DropdownMenuItem>
            <DropdownMenuItem onClick={() => window.location.href = '/content/articles/new'}>
              <PenLine className="mr-2 h-4 w-4" />
              Write manually
            </DropdownMenuItem>
          </DropdownMenuContent>
        </DropdownMenu>
      }
    >

      {/* Stats Cards */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.05 }}
        className="grid gap-4 md:grid-cols-5"
      >
        {[
          { label: 'Total Articles', value: stats?.totalArticles || 0, icon: FileText, color: 'text-blue-600', bg: 'bg-blue-100' },
          { label: 'Published', value: stats?.publishedArticles || 0, icon: Globe, color: 'text-emerald-600', bg: 'bg-emerald-100' },
          { label: 'Drafts', value: stats?.draftArticles || 0, icon: Edit3, color: 'text-amber-600', bg: 'bg-amber-100' },
          { label: 'Total Views', value: stats?.totalViews || 0, icon: Eye, color: 'text-purple-600', bg: 'bg-purple-100' },
          { label: 'Avg SEO Score', value: stats?.avgSeoScore || 0, icon: TrendingUp, color: 'text-rose-600', bg: 'bg-rose-100' },
        ].map((stat, i) => (
          <Card key={stat.label}>
            <CardContent className="p-4">
              <div className="flex items-center gap-3">
                <div className={`flex h-10 w-10 items-center justify-center rounded-lg ${stat.bg}`}>
                  <stat.icon className={`h-5 w-5 ${stat.color}`} />
                </div>
                <div>
                  <p className="text-xs text-muted-foreground">{stat.label}</p>
                  <p className="text-2xl font-bold">{formatNumber(stat.value)}</p>
                </div>
              </div>
            </CardContent>
          </Card>
        ))}
      </motion.div>

      {/* Filters and Search */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.1 }}
        className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between"
      >
        <div className="flex flex-1 gap-3">
          <div className="relative flex-1 max-w-md">
            <Search className="absolute left-3 top-1/2 -translate-y-1/2 h-4 w-4 text-muted-foreground" />
            <Input
              placeholder="Search articles..."
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
              className="pl-9"
            />
          </div>
          <Select value={typeFilter} onValueChange={(v) => setTypeFilter(v as ContentType | 'all')}>
            <SelectTrigger className="w-[150px]">
              <Filter className="mr-2 h-4 w-4" />
              <SelectValue placeholder="Type" />
            </SelectTrigger>
            <SelectContent>
              <SelectItem value="all">All Types</SelectItem>
              <SelectItem value="BLOG_POST">Blog Post</SelectItem>
              <SelectItem value="GUIDE">Guide</SelectItem>
              <SelectItem value="LISTICLE">Listicle</SelectItem>
              <SelectItem value="HOW_TO">How-To</SelectItem>
              <SelectItem value="COMPARISON">Comparison</SelectItem>
              <SelectItem value="CASE_STUDY">Case Study</SelectItem>
              <SelectItem value="FAQ">FAQ</SelectItem>
            </SelectContent>
          </Select>
        </div>
        <div className="flex gap-2">
          <Button
            variant={viewMode === 'grid' ? 'secondary' : 'ghost'}
            size="icon"
            onClick={() => setViewMode('grid')}
          >
            <Grid className="h-4 w-4" />
          </Button>
          <Button
            variant={viewMode === 'list' ? 'secondary' : 'ghost'}
            size="icon"
            onClick={() => setViewMode('list')}
          >
            <List className="h-4 w-4" />
          </Button>
        </div>
      </motion.div>

      {/* Tabs */}
      <Tabs value={activeTab} onValueChange={(v) => setActiveTab(v as typeof activeTab)}>
        <TabsList>
          <TabsTrigger value="all" className="gap-2">
            <FileText className="h-4 w-4" />
            All Articles
            {statusCounts.all > 0 && (
              <span className="ml-1 rounded-full bg-primary/10 px-2 py-0.5 text-xs">
                {statusCounts.all}
              </span>
            )}
          </TabsTrigger>
          <TabsTrigger value="published" className="gap-2">
            <Globe className="h-4 w-4" />
            Published
            {statusCounts.published > 0 && (
              <span className="ml-1 rounded-full bg-emerald-100 text-emerald-700 px-2 py-0.5 text-xs">
                {statusCounts.published}
              </span>
            )}
          </TabsTrigger>
          <TabsTrigger value="drafts" className="gap-2">
            <Edit3 className="h-4 w-4" />
            Drafts
            {statusCounts.drafts > 0 && (
              <span className="ml-1 rounded-full bg-amber-100 text-amber-700 px-2 py-0.5 text-xs">
                {statusCounts.drafts}
              </span>
            )}
          </TabsTrigger>
          <TabsTrigger value="scheduled" className="gap-2">
            <Calendar className="h-4 w-4" />
            Scheduled
            {statusCounts.scheduled > 0 && (
              <span className="ml-1 rounded-full bg-cyan-100 text-cyan-700 px-2 py-0.5 text-xs">
                {statusCounts.scheduled}
              </span>
            )}
          </TabsTrigger>
        </TabsList>

        <TabsContent value={activeTab} className="mt-6">
          {/* Show loading skeleton until mounted and data is loaded */}
          {!mounted || isLoading ? (
            viewMode === 'grid' ? (
              <div className="grid gap-6 md:grid-cols-2 lg:grid-cols-3">
                {Array.from({ length: 6 }).map((_, i) => (
                  <Skeleton key={i} className="h-80" />
                ))}
              </div>
            ) : (
              <div className="space-y-3">
                {Array.from({ length: 5 }).map((_, i) => (
                  <Skeleton key={i} className="h-24" />
                ))}
              </div>
            )
          ) : filteredArticles.length === 0 ? (
            <Card>
              <CardContent className="py-0">
                <EmptyContentState
                  icon={FileText}
                  title={activeTab === 'all' ? 'No articles yet' : `No ${activeTab} articles`}
                  description={activeTab === 'all'
                    ? 'Start creating content to build your library. Use AI to generate articles quickly.'
                    : `You don't have any ${activeTab === 'drafts' ? 'draft' : activeTab} articles.`
                  }
                  action={activeTab === 'all' ? {
                    label: 'Create Article',
                    onClick: () => window.location.href = '/content/create',
                    icon: Plus,
                  } : undefined}
                />
              </CardContent>
            </Card>
          ) : viewMode === 'grid' ? (
            <div className="grid gap-6 md:grid-cols-2 lg:grid-cols-3">
              <AnimatePresence>
                {filteredArticles.map((article, index) => (
                  <ArticleCard
                    key={article.id}
                    article={article}
                    index={index}
                    onClick={() => handleEdit(article)}
                    onEdit={() => handleEdit(article)}
                    onPublish={() => handlePublish(article)}
                    onUnpublish={() => handleUnpublish(article)}
                    onDelete={() => handleDelete(article)}
                  />
                ))}
              </AnimatePresence>
            </div>
          ) : (
            <div className="space-y-3">
              <AnimatePresence>
                {filteredArticles.map((article, index) => (
                  <motion.div
                    key={article.id}
                    initial={{ opacity: 0, x: -10 }}
                    animate={{ opacity: 1, x: 0 }}
                    exit={{ opacity: 0, x: 10 }}
                    transition={{ delay: index * 0.02 }}
                  >
                    <Card
                      className="hover:shadow-md transition-all cursor-pointer group"
                      onClick={() => handleEdit(article)}
                    >
                      <CardContent className="p-4">
                        <div className="flex items-center gap-4">
                          {/* Thumbnail */}
                          {article.featuredImage ? (
                            <div className="h-16 w-24 rounded-lg overflow-hidden bg-muted flex-shrink-0">
                              <img
                                src={article.featuredImage.url}
                                alt=""
                                className="h-full w-full object-cover"
                              />
                            </div>
                          ) : (
                            <div className="h-16 w-24 rounded-lg bg-muted flex items-center justify-center flex-shrink-0">
                              <FileText className="h-6 w-6 text-muted-foreground" />
                            </div>
                          )}

                          {/* Content */}
                          <div className="flex-1 min-w-0">
                            <div className="flex items-center gap-2 mb-1">
                              <ContentStatusBadge status={article.status} size="sm" />
                              <span className="text-xs text-muted-foreground">
                                {article.contentType.replace('_', ' ')}
                              </span>
                            </div>
                            <h3 className="font-semibold line-clamp-1 group-hover:text-primary transition-colors">
                              {article.title}
                            </h3>
                            <div className="flex items-center gap-4 mt-1 text-sm text-muted-foreground">
                              <span>{formatNumber(article.wordCount)} words</span>
                              <span>{article.readingTimeMinutes} min read</span>
                              <span>{formatRelativeTime(article.updatedAt)}</span>
                            </div>
                          </div>

                          {/* Stats */}
                          <div className="flex items-center gap-6 flex-shrink-0">
                            {article.status === 'PUBLISHED' && (
                              <div className="text-center">
                                <div className="flex items-center gap-1 text-sm">
                                  <Eye className="h-4 w-4 text-muted-foreground" />
                                  <span className="font-medium">{formatNumber(article.totalViews)}</span>
                                </div>
                                <p className="text-xs text-muted-foreground">views</p>
                              </div>
                            )}
                            <SEOScoreRing score={article.seoScore} size="sm" />
                          </div>
                        </div>
                      </CardContent>
                    </Card>
                  </motion.div>
                ))}
              </AnimatePresence>
            </div>
          )}
        </TabsContent>
      </Tabs>
    </PageLayout>
  );
}
