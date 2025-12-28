'use client';

import * as React from 'react';
import { useState } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import Link from 'next/link';
import {
  FileText,
  ArrowLeft,
  Plus,
  Search,
  Filter,
  RefreshCw,
  CheckCircle2,
  AlertCircle,
  Clock,
  ExternalLink,
  MoreVertical,
  Trash2,
  Edit,
  Eye,
  Archive,
  Send,
  Sparkles,
  MapPin,
  TrendingUp,
  Globe,
  BarChart3,
  Building2,
  Map,
  Store,
  Home,
  Copy,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import { Progress } from '@/components/ui/progress';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { Separator } from '@/components/ui/separator';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Textarea } from '@/components/ui/textarea';
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
  DialogTrigger,
} from '@/components/ui/dialog';
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from '@/components/ui/dropdown-menu';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import {
  useLocationPages,
  useLocationPageStats,
  useCreateLocationPage,
  useUpdateLocationPage,
  useDeleteLocationPage,
  usePublishLocationPage,
  useUnpublishLocationPage,
  useArchiveLocationPage,
  useGenerateLocationContent,
} from '@/hooks/local-seo/useLocalSeo';
import { cn, formatNumber } from '@/lib/utils';
import type {
  LocationPage,
  LocationPageStatus,
  PageType,
  CreateLocationPageRequest,
} from '@/types/local-seo';

const PAGE_TYPE_ICONS: Record<PageType, typeof MapPin> = {
  city: Map,
  neighborhood: Home,
  service_area: Globe,
  store: Store,
};

const PAGE_TYPE_LABELS: Record<PageType, string> = {
  city: 'City',
  neighborhood: 'Neighborhood',
  service_area: 'Service Area',
  store: 'Store Location',
};

const STATUS_CONFIG: Record<LocationPageStatus, { label: string; variant: 'default' | 'secondary' | 'destructive'; icon: typeof CheckCircle2 }> = {
  draft: { label: 'Draft', variant: 'secondary', icon: Clock },
  published: { label: 'Published', variant: 'default', icon: CheckCircle2 },
  archived: { label: 'Archived', variant: 'secondary', icon: Archive },
};

export default function LocationPagesPage() {
  const orgId = 'demo-org';
  const [statusFilter, setStatusFilter] = useState<string>('');
  const [pageTypeFilter, setPageTypeFilter] = useState<string>('');
  const [searchQuery, setSearchQuery] = useState('');
  const [isCreateOpen, setIsCreateOpen] = useState(false);
  const [selectedPage, setSelectedPage] = useState<LocationPage | null>(null);

  const { data: pagesData, isLoading: pagesLoading } = useLocationPages(orgId, {
    status: statusFilter || undefined,
    pageType: pageTypeFilter || undefined,
    page: 0,
    size: 50,
  });
  const { data: stats, isLoading: statsLoading } = useLocationPageStats(orgId);

  const createPage = useCreateLocationPage(orgId);
  const deletePage = useDeleteLocationPage(orgId);
  const publishPage = usePublishLocationPage(orgId);
  const unpublishPage = useUnpublishLocationPage(orgId);
  const archivePage = useArchiveLocationPage(orgId);
  const generateContent = useGenerateLocationContent(orgId);

  const pages = pagesData?.content ?? [];

  const isLoading = pagesLoading || statsLoading;

  if (isLoading) {
    return <LocationPagesSkeleton />;
  }

  return (
    <div className="flex-1 space-y-6 p-6">
      {/* Header */}
      <motion.div
        initial={{ opacity: 0, y: -10 }}
        animate={{ opacity: 1, y: 0 }}
        className="flex items-center justify-between"
      >
        <div className="flex items-center gap-4">
          <Button variant="ghost" size="icon" asChild>
            <Link href="/local-seo">
              <ArrowLeft className="h-4 w-4" />
            </Link>
          </Button>
          <div>
            <h1 className="text-2xl font-bold tracking-tight flex items-center gap-2">
              <FileText className="h-6 w-6" />
              Location Pages
            </h1>
            <p className="text-muted-foreground">
              Create SEO-optimized local landing pages
            </p>
          </div>
        </div>
        <Dialog open={isCreateOpen} onOpenChange={setIsCreateOpen}>
          <DialogTrigger asChild>
            <Button>
              <Plus className="h-4 w-4 mr-2" />
              Create Location Page
            </Button>
          </DialogTrigger>
          <CreateLocationPageDialog
            onSubmit={(data) => {
              createPage.mutate(data, {
                onSuccess: () => setIsCreateOpen(false),
              });
            }}
            isLoading={createPage.isPending}
          />
        </Dialog>
      </motion.div>

      {/* Stats */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.1 }}
        className="grid gap-4 md:grid-cols-2 lg:grid-cols-4"
      >
        <StatsCard
          title="Total Pages"
          value={stats?.totalPages ?? 0}
          icon={FileText}
        />
        <StatsCard
          title="Published"
          value={stats?.publishedPages ?? 0}
          icon={CheckCircle2}
        />
        <StatsCard
          title="Draft"
          value={stats?.draftPages ?? 0}
          icon={Clock}
        />
        <StatsCard
          title="Total Traffic"
          value={formatNumber(stats?.totalTraffic ?? 0)}
          icon={TrendingUp}
          subtitle="last 30 days"
        />
      </motion.div>

      {/* Filters */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.15 }}
        className="flex flex-wrap items-center gap-4"
      >
        <div className="relative flex-1 max-w-md">
          <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
          <Input
            placeholder="Search pages..."
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            className="pl-9"
          />
        </div>
        <Select value={statusFilter || 'all'} onValueChange={(v) => setStatusFilter(v === 'all' ? '' : v)}>
          <SelectTrigger className="w-[140px]">
            <SelectValue placeholder="All Status" />
          </SelectTrigger>
          <SelectContent>
            <SelectItem value="all">All Status</SelectItem>
            <SelectItem value="draft">Draft</SelectItem>
            <SelectItem value="published">Published</SelectItem>
            <SelectItem value="archived">Archived</SelectItem>
          </SelectContent>
        </Select>
        <Select value={pageTypeFilter || 'all'} onValueChange={(v) => setPageTypeFilter(v === 'all' ? '' : v)}>
          <SelectTrigger className="w-[160px]">
            <SelectValue placeholder="All Types" />
          </SelectTrigger>
          <SelectContent>
            <SelectItem value="all">All Types</SelectItem>
            <SelectItem value="city">City</SelectItem>
            <SelectItem value="neighborhood">Neighborhood</SelectItem>
            <SelectItem value="service_area">Service Area</SelectItem>
            <SelectItem value="store">Store Location</SelectItem>
          </SelectContent>
        </Select>
      </motion.div>

      {/* Page Type Distribution */}
      {stats?.pagesByType && Object.keys(stats.pagesByType).length > 0 && (
        <motion.div
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.2 }}
        >
          <Card>
            <CardHeader className="pb-2">
              <CardTitle className="text-base">Pages by Type</CardTitle>
            </CardHeader>
            <CardContent>
              <div className="flex flex-wrap gap-4">
                {Object.entries(stats.pagesByType).map(([type, count]) => {
                  const Icon = PAGE_TYPE_ICONS[type as PageType] || MapPin;
                  return (
                    <div key={type} className="flex items-center gap-2 px-3 py-2 rounded-lg bg-muted/50">
                      <Icon className="h-4 w-4 text-muted-foreground" />
                      <span className="text-sm font-medium">
                        {PAGE_TYPE_LABELS[type as PageType] || type}:
                      </span>
                      <span className="text-sm text-muted-foreground">{count}</span>
                    </div>
                  );
                })}
              </div>
            </CardContent>
          </Card>
        </motion.div>
      )}

      {/* Pages Grid */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.25 }}
      >
        {pages.length === 0 ? (
          <Card>
            <CardContent className="py-12">
              <EmptyState
                icon={FileText}
                title="No location pages yet"
                description="Create your first location page to improve local SEO"
                action={
                  <Button onClick={() => setIsCreateOpen(true)}>
                    <Plus className="h-4 w-4 mr-2" />
                    Create First Page
                  </Button>
                }
              />
            </CardContent>
          </Card>
        ) : (
          <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
            <AnimatePresence mode="popLayout">
              {pages.map((page, index) => (
                <motion.div
                  key={page.id}
                  initial={{ opacity: 0, y: 10 }}
                  animate={{ opacity: 1, y: 0 }}
                  exit={{ opacity: 0, scale: 0.95 }}
                  transition={{ delay: index * 0.03 }}
                >
                  <LocationPageCard
                    page={page}
                    onPublish={() => publishPage.mutate(page.id)}
                    onUnpublish={() => unpublishPage.mutate(page.id)}
                    onArchive={() => archivePage.mutate(page.id)}
                    onDelete={() => deletePage.mutate(page.id)}
                    onGenerateContent={() => generateContent.mutate(page.id)}
                    isGenerating={generateContent.isPending}
                  />
                </motion.div>
              ))}
            </AnimatePresence>
          </div>
        )}
      </motion.div>
    </div>
  );
}

// ============================================
// Sub-components
// ============================================

interface StatsCardProps {
  title: string;
  value: string | number;
  icon: React.ComponentType<{ className?: string }>;
  subtitle?: string;
}

function StatsCard({ title, value, icon: Icon, subtitle }: StatsCardProps) {
  return (
    <Card>
      <CardHeader className="flex flex-row items-center justify-between space-y-0 pb-2">
        <CardTitle className="text-sm font-medium">{title}</CardTitle>
        <Icon className="h-4 w-4 text-muted-foreground" />
      </CardHeader>
      <CardContent>
        <div className="text-2xl font-bold">{value}</div>
        {subtitle && (
          <p className="text-xs text-muted-foreground mt-1">{subtitle}</p>
        )}
      </CardContent>
    </Card>
  );
}

interface LocationPageCardProps {
  page: LocationPage;
  onPublish: () => void;
  onUnpublish: () => void;
  onArchive: () => void;
  onDelete: () => void;
  onGenerateContent: () => void;
  isGenerating: boolean;
}

function LocationPageCard({
  page,
  onPublish,
  onUnpublish,
  onArchive,
  onDelete,
  onGenerateContent,
  isGenerating,
}: LocationPageCardProps) {
  const statusConfig = STATUS_CONFIG[page.status] || STATUS_CONFIG.draft;
  const StatusIcon = statusConfig.icon;
  const TypeIcon = PAGE_TYPE_ICONS[page.pageType] || MapPin;

  return (
    <Card className="h-full hover:shadow-md transition-all group">
      <CardHeader className="pb-3">
        <div className="flex items-start justify-between">
          <div className="flex items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-primary/10">
              <TypeIcon className="h-5 w-5 text-primary" />
            </div>
            <div>
              <CardTitle className="text-base line-clamp-1">{page.title}</CardTitle>
              <CardDescription className="text-xs">
                {page.locationName}
                {page.city && `, ${page.city}`}
                {page.state && `, ${page.state}`}
              </CardDescription>
            </div>
          </div>
          <DropdownMenu>
            <DropdownMenuTrigger asChild>
              <Button variant="ghost" size="icon" className="h-8 w-8 opacity-0 group-hover:opacity-100 transition-opacity">
                <MoreVertical className="h-4 w-4" />
              </Button>
            </DropdownMenuTrigger>
            <DropdownMenuContent align="end">
              {page.publishedUrl && (
                <DropdownMenuItem asChild>
                  <a href={page.publishedUrl} target="_blank" rel="noopener noreferrer">
                    <ExternalLink className="h-4 w-4 mr-2" />
                    View Live Page
                  </a>
                </DropdownMenuItem>
              )}
              <DropdownMenuItem>
                <Edit className="h-4 w-4 mr-2" />
                Edit Page
              </DropdownMenuItem>
              <DropdownMenuItem onClick={onGenerateContent} disabled={isGenerating}>
                <Sparkles className="h-4 w-4 mr-2" />
                Generate Content
              </DropdownMenuItem>
              <DropdownMenuSeparator />
              {page.status === 'draft' && (
                <DropdownMenuItem onClick={onPublish}>
                  <Send className="h-4 w-4 mr-2" />
                  Publish
                </DropdownMenuItem>
              )}
              {page.status === 'published' && (
                <DropdownMenuItem onClick={onUnpublish}>
                  <Clock className="h-4 w-4 mr-2" />
                  Unpublish
                </DropdownMenuItem>
              )}
              {page.status !== 'archived' && (
                <DropdownMenuItem onClick={onArchive}>
                  <Archive className="h-4 w-4 mr-2" />
                  Archive
                </DropdownMenuItem>
              )}
              <DropdownMenuSeparator />
              <DropdownMenuItem onClick={onDelete} className="text-destructive">
                <Trash2 className="h-4 w-4 mr-2" />
                Delete
              </DropdownMenuItem>
            </DropdownMenuContent>
          </DropdownMenu>
        </div>
      </CardHeader>
      <CardContent className="space-y-3">
        {/* Status and Type */}
        <div className="flex items-center gap-2">
          <Badge variant={statusConfig.variant} className={cn(
            statusConfig.variant === 'default' && page.status === 'published' && 'bg-green-500 hover:bg-green-600'
          )}>
            <StatusIcon className="h-3 w-3 mr-1" />
            {statusConfig.label}
          </Badge>
          <Badge variant="outline" className="text-xs">
            {PAGE_TYPE_LABELS[page.pageType]}
          </Badge>
        </div>

        {/* URL Slug */}
        <div className="flex items-center gap-2 text-sm text-muted-foreground">
          <Globe className="h-3 w-3" />
          <span className="truncate">/{page.slug}</span>
        </div>

        {/* Traffic Stats */}
        {page.trafficLast30Days > 0 && (
          <div className="flex items-center gap-2 text-sm">
            <TrendingUp className="h-3 w-3 text-green-500" />
            <span>{formatNumber(page.trafficLast30Days)} visits (30d)</span>
          </div>
        )}

        {/* Keywords & Rankings */}
        {page.targetKeywords && page.targetKeywords.length > 0 && (
          <div className="space-y-1">
            <p className="text-xs text-muted-foreground">Target Keywords:</p>
            <div className="flex flex-wrap gap-1">
              {page.targetKeywords.slice(0, 3).map((kw, i) => (
                <Badge key={i} variant="secondary" className="text-xs">
                  {kw}
                </Badge>
              ))}
              {page.targetKeywords.length > 3 && (
                <Badge variant="outline" className="text-xs">
                  +{page.targetKeywords.length - 3}
                </Badge>
              )}
            </div>
          </div>
        )}

        {/* Rankings Preview */}
        {page.rankings && page.rankings.length > 0 && (
          <div className="space-y-1">
            <p className="text-xs text-muted-foreground">Rankings:</p>
            <div className="space-y-1">
              {page.rankings.slice(0, 2).map((rank, i) => (
                <div key={i} className="flex items-center justify-between text-xs">
                  <span className="truncate max-w-[150px]">{rank.keyword}</span>
                  <div className="flex items-center gap-1">
                    <span className="font-medium">#{rank.position}</span>
                    {rank.change !== 0 && (
                      <span className={cn(
                        rank.change > 0 ? "text-green-500" : "text-red-500"
                      )}>
                        {rank.change > 0 ? '+' : ''}{rank.change}
                      </span>
                    )}
                  </div>
                </div>
              ))}
            </div>
          </div>
        )}

        {/* Published Date */}
        {page.publishedAt && (
          <p className="text-xs text-muted-foreground">
            Published: {new Date(page.publishedAt).toLocaleDateString()}
          </p>
        )}
      </CardContent>
    </Card>
  );
}

interface CreateLocationPageDialogProps {
  onSubmit: (data: CreateLocationPageRequest) => void;
  isLoading: boolean;
}

function CreateLocationPageDialog({ onSubmit, isLoading }: CreateLocationPageDialogProps) {
  const [pageType, setPageType] = useState<PageType>('city');
  const [title, setTitle] = useState('');
  const [slug, setSlug] = useState('');
  const [locationName, setLocationName] = useState('');
  const [city, setCity] = useState('');
  const [state, setState] = useState('');
  const [zip, setZip] = useState('');
  const [metaTitle, setMetaTitle] = useState('');
  const [metaDescription, setMetaDescription] = useState('');
  const [targetKeywords, setTargetKeywords] = useState('');

  const handleSubmit = () => {
    onSubmit({
      pageType,
      title,
      slug: slug || title.toLowerCase().replace(/\s+/g, '-'),
      locationName,
      city: city || undefined,
      state: state || undefined,
      zip: zip || undefined,
      metaTitle: metaTitle || undefined,
      metaDescription: metaDescription || undefined,
      targetKeywords: targetKeywords ? targetKeywords.split(',').map((k) => k.trim()) : undefined,
    });
  };

  // Auto-generate slug from title
  React.useEffect(() => {
    if (title && !slug) {
      setSlug(title.toLowerCase().replace(/\s+/g, '-').replace(/[^a-z0-9-]/g, ''));
    }
  }, [title]);

  return (
    <DialogContent className="sm:max-w-[600px] max-h-[90vh] overflow-y-auto">
      <DialogHeader>
        <DialogTitle>Create Location Page</DialogTitle>
        <DialogDescription>
          Create an SEO-optimized page for a specific location
        </DialogDescription>
      </DialogHeader>
      <div className="space-y-4 py-4">
        {/* Page Type */}
        <div className="space-y-2">
          <Label>Page Type</Label>
          <Select value={pageType} onValueChange={(v) => setPageType(v as PageType)}>
            <SelectTrigger>
              <SelectValue />
            </SelectTrigger>
            <SelectContent>
              {Object.entries(PAGE_TYPE_LABELS).map(([value, label]) => {
                const Icon = PAGE_TYPE_ICONS[value as PageType];
                return (
                  <SelectItem key={value} value={value}>
                    <div className="flex items-center gap-2">
                      <Icon className="h-4 w-4" />
                      {label}
                    </div>
                  </SelectItem>
                );
              })}
            </SelectContent>
          </Select>
        </div>

        <Separator />

        {/* Basic Info */}
        <div className="space-y-2">
          <Label htmlFor="title">Page Title *</Label>
          <Input
            id="title"
            value={title}
            onChange={(e) => setTitle(e.target.value)}
            placeholder="e.g., Plumber Services in Austin, TX"
          />
        </div>

        <div className="space-y-2">
          <Label htmlFor="slug">URL Slug</Label>
          <div className="flex items-center gap-2">
            <span className="text-sm text-muted-foreground">/locations/</span>
            <Input
              id="slug"
              value={slug}
              onChange={(e) => setSlug(e.target.value)}
              placeholder="austin-tx-plumber"
            />
          </div>
        </div>

        <div className="space-y-2">
          <Label htmlFor="locationName">Location Name *</Label>
          <Input
            id="locationName"
            value={locationName}
            onChange={(e) => setLocationName(e.target.value)}
            placeholder="e.g., Austin"
          />
        </div>

        <div className="grid gap-4 md:grid-cols-3">
          <div className="space-y-2">
            <Label htmlFor="city">City</Label>
            <Input
              id="city"
              value={city}
              onChange={(e) => setCity(e.target.value)}
              placeholder="Austin"
            />
          </div>
          <div className="space-y-2">
            <Label htmlFor="state">State</Label>
            <Input
              id="state"
              value={state}
              onChange={(e) => setState(e.target.value)}
              placeholder="TX"
            />
          </div>
          <div className="space-y-2">
            <Label htmlFor="zip">ZIP</Label>
            <Input
              id="zip"
              value={zip}
              onChange={(e) => setZip(e.target.value)}
              placeholder="78701"
            />
          </div>
        </div>

        <Separator />

        {/* SEO */}
        <div className="space-y-2">
          <Label htmlFor="metaTitle">Meta Title</Label>
          <Input
            id="metaTitle"
            value={metaTitle}
            onChange={(e) => setMetaTitle(e.target.value)}
            placeholder="Custom meta title for search engines"
          />
          <p className="text-xs text-muted-foreground">
            {metaTitle.length}/60 characters
          </p>
        </div>

        <div className="space-y-2">
          <Label htmlFor="metaDescription">Meta Description</Label>
          <Textarea
            id="metaDescription"
            value={metaDescription}
            onChange={(e) => setMetaDescription(e.target.value)}
            placeholder="Custom meta description for search engines"
            rows={2}
          />
          <p className="text-xs text-muted-foreground">
            {metaDescription.length}/160 characters
          </p>
        </div>

        <div className="space-y-2">
          <Label htmlFor="keywords">Target Keywords</Label>
          <Input
            id="keywords"
            value={targetKeywords}
            onChange={(e) => setTargetKeywords(e.target.value)}
            placeholder="plumber austin, emergency plumber, etc. (comma separated)"
          />
        </div>
      </div>
      <DialogFooter>
        <Button
          onClick={handleSubmit}
          disabled={!title || !locationName || isLoading}
        >
          {isLoading ? (
            <>
              <RefreshCw className="h-4 w-4 mr-2 animate-spin" />
              Creating...
            </>
          ) : (
            <>
              <Plus className="h-4 w-4 mr-2" />
              Create Page
            </>
          )}
        </Button>
      </DialogFooter>
    </DialogContent>
  );
}

interface EmptyStateProps {
  icon: React.ComponentType<{ className?: string }>;
  title: string;
  description: string;
  action?: React.ReactNode;
}

function EmptyState({ icon: Icon, title, description, action }: EmptyStateProps) {
  return (
    <div className="flex flex-col items-center justify-center text-center py-12">
      <div className="h-12 w-12 rounded-full bg-muted flex items-center justify-center mb-4">
        <Icon className="h-6 w-6 text-muted-foreground" />
      </div>
      <h3 className="text-lg font-semibold mb-1">{title}</h3>
      <p className="text-sm text-muted-foreground mb-4 max-w-sm">{description}</p>
      {action}
    </div>
  );
}

function LocationPagesSkeleton() {
  return (
    <div className="flex-1 space-y-6 p-6">
      <div className="flex items-center justify-between">
        <div className="flex items-center gap-4">
          <Skeleton className="h-10 w-10" />
          <div>
            <Skeleton className="h-8 w-48 mb-2" />
            <Skeleton className="h-4 w-64" />
          </div>
        </div>
        <Skeleton className="h-9 w-40" />
      </div>
      <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-4">
        {Array.from({ length: 4 }).map((_, i) => (
          <Card key={i}>
            <CardHeader className="pb-2">
              <Skeleton className="h-4 w-24" />
            </CardHeader>
            <CardContent>
              <Skeleton className="h-8 w-16" />
            </CardContent>
          </Card>
        ))}
      </div>
      <div className="flex items-center gap-4">
        <Skeleton className="h-10 flex-1 max-w-md" />
        <Skeleton className="h-10 w-32" />
        <Skeleton className="h-10 w-32" />
      </div>
      <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
        {Array.from({ length: 6 }).map((_, i) => (
          <Card key={i}>
            <CardHeader>
              <Skeleton className="h-6 w-48" />
              <Skeleton className="h-4 w-32" />
            </CardHeader>
            <CardContent>
              <div className="space-y-3">
                <Skeleton className="h-4 w-full" />
                <Skeleton className="h-4 w-3/4" />
                <Skeleton className="h-4 w-1/2" />
              </div>
            </CardContent>
          </Card>
        ))}
      </div>
    </div>
  );
}
