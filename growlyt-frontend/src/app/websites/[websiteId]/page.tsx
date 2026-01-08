'use client';

import * as React from 'react';
import { useParams, useRouter } from 'next/navigation';
import Link from 'next/link';
import { motion } from 'framer-motion';
import {
  ArrowLeft,
  Settings,
  Eye,
  Globe,
  ExternalLink,
  RefreshCw,
  Loader2,
  Palette,
  Search,
  ChevronDown,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuTrigger,
} from '@/components/ui/dropdown-menu';
import {
  PageList,
  PageListSkeleton,
  NavigationPreview,
  NavigationPreviewSkeleton,
  CreatePageModal,
  WebsiteStatusBadge,
} from '@/components/website';
import {
  useWebsite,
  useAllPages,
  useCreatePage,
  useDeletePage,
  useDuplicatePage,
  usePublishPage,
  useUnpublishPage,
  useReorderPages,
  usePreviewUrl,
} from '@/hooks/website';
import { Skeleton } from '@/components/ui/skeleton';
import type { PageListItem } from '@/types/models';
import { toast } from 'sonner';

export default function WebsiteDetailPage() {
  const params = useParams();
  const router = useRouter();
  const websiteId = params.websiteId as string;

  // State
  const [createPageOpen, setCreatePageOpen] = React.useState(false);
  const [activeTab, setActiveTab] = React.useState('pages');

  // Queries
  const { data: website, isLoading: isLoadingWebsite, refetch: refetchWebsite } = useWebsite(websiteId);
  const { data: pages, isLoading: isLoadingPages, refetch: refetchPages } = useAllPages(websiteId);
  const { data: previewUrlData } = usePreviewUrl(websiteId);

  // Mutations
  const createPage = useCreatePage(websiteId);
  const deletePage = useDeletePage(websiteId);
  const duplicatePage = useDuplicatePage(websiteId);
  const publishPage = usePublishPage(websiteId);
  const unpublishPage = useUnpublishPage(websiteId);
  const reorderPages = useReorderPages(websiteId);

  // Handlers
  const handleCreatePage = async (data: {
    title: string;
    slug: string;
    pageType: string;
    description?: string;
    isInNavigation?: boolean;
    navigationLabel?: string;
    metaTitle?: string;
    metaDescription?: string;
  }) => {
    try {
      await createPage.mutateAsync({
        title: data.title,
        slug: data.slug,
        pageType: data.pageType,
        isInNavigation: data.isInNavigation,
        navigationLabel: data.navigationLabel || undefined,
        seo: {
          metaTitle: data.metaTitle,
          metaDescription: data.metaDescription,
        },
      });
      setCreatePageOpen(false);
      refetchPages();
    } catch {
      // Error handled by mutation
    }
  };

  const handleEditPage = (page: PageListItem) => {
    router.push(`/websites/${websiteId}/pages/${page.id}`);
  };

  const handlePreviewPage = (page: PageListItem) => {
    const baseUrl = previewUrlData?.url || website?.previewUrl;
    if (baseUrl) {
      const pageUrl = page.slug === 'home' ? baseUrl : `${baseUrl}/${page.slug}`;
      window.open(pageUrl, '_blank');
    } else {
      toast.info('Preview URL not available yet');
    }
  };

  const handleDeletePage = async (page: PageListItem) => {
    try {
      await deletePage.mutateAsync(page.id);
      refetchPages();
    } catch {
      // Error handled by mutation
    }
  };

  const handleDuplicatePage = async (page: PageListItem) => {
    try {
      await duplicatePage.mutateAsync({ pageId: page.id });
      refetchPages();
    } catch {
      // Error handled by mutation
    }
  };

  const handlePublishPage = async (page: PageListItem) => {
    try {
      await publishPage.mutateAsync(page.id);
      refetchPages();
    } catch {
      // Error handled by mutation
    }
  };

  const handleUnpublishPage = async (page: PageListItem) => {
    try {
      await unpublishPage.mutateAsync(page.id);
      refetchPages();
    } catch {
      // Error handled by mutation
    }
  };

  const handleReorderPages = async (pageOrder: { id: string; sortOrder: number }[]) => {
    try {
      await reorderPages.mutateAsync(pageOrder);
    } catch {
      // Error handled by mutation
      refetchPages(); // Revert on error
    }
  };

  const handlePreviewWebsite = () => {
    const url = previewUrlData?.url || website?.previewUrl;
    if (url) {
      window.open(url, '_blank');
    } else {
      toast.info('Preview URL not available yet');
    }
  };

  if (isLoadingWebsite) {
    return <WebsiteDetailSkeleton />;
  }

  if (!website) {
    return (
      <div className="text-center py-12">
        <h2 className="text-xl font-semibold mb-2">Website not found</h2>
        <p className="text-muted-foreground mb-4">
          The website you're looking for doesn't exist or you don't have access to it.
        </p>
        <Button asChild>
          <Link href="/websites">
            <ArrowLeft className="h-4 w-4 mr-2" />
            Back to Websites
          </Link>
        </Button>
      </div>
    );
  }

  return (
    <div className="space-y-8">
      {/* Header */}
      <motion.div
        initial={{ opacity: 0, y: -10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ duration: 0.3 }}
      >
        <div className="flex items-center gap-2 text-sm text-muted-foreground mb-4">
          <Link href="/websites" className="hover:text-primary flex items-center gap-1">
            <ArrowLeft className="h-4 w-4" />
            Websites
          </Link>
          <span>/</span>
          <span className="text-foreground">{website.name}</span>
        </div>

        <div className="flex flex-col gap-4 md:flex-row md:items-start md:justify-between">
          <div>
            <div className="flex items-center gap-3 mb-2">
              <h1 className="text-3xl font-bold tracking-tight">{website.name}</h1>
              <WebsiteStatusBadge status={website.status} />
            </div>
            {(website.customDomain || website.subdomain) && (
              <a
                href={website.liveUrl || website.previewUrl || '#'}
                target="_blank"
                rel="noopener noreferrer"
                className="text-muted-foreground hover:text-primary flex items-center gap-1"
              >
                <Globe className="h-4 w-4" />
                {website.customDomain || `${website.subdomain}.growlyt.site`}
                <ExternalLink className="h-3 w-3" />
              </a>
            )}
          </div>

          <div className="flex flex-wrap gap-2">
            <Button variant="outline" onClick={() => refetchWebsite()}>
              <RefreshCw className="h-4 w-4 mr-2" />
              Refresh
            </Button>
            <Button variant="outline" onClick={handlePreviewWebsite}>
              <Eye className="h-4 w-4 mr-2" />
              Preview
            </Button>
            <DropdownMenu>
              <DropdownMenuTrigger asChild>
                <Button variant="outline">
                  <Settings className="h-4 w-4 mr-2" />
                  Settings
                  <ChevronDown className="h-4 w-4 ml-2" />
                </Button>
              </DropdownMenuTrigger>
              <DropdownMenuContent align="end">
                <DropdownMenuItem asChild>
                  <Link href={`/websites/${websiteId}/theme`}>
                    <Palette className="h-4 w-4 mr-2" />
                    Theme
                  </Link>
                </DropdownMenuItem>
                <DropdownMenuItem asChild>
                  <Link href={`/websites/${websiteId}/domains`}>
                    <Globe className="h-4 w-4 mr-2" />
                    Domains
                  </Link>
                </DropdownMenuItem>
                <DropdownMenuItem asChild>
                  <Link href={`/websites/${websiteId}/seo`}>
                    <Search className="h-4 w-4 mr-2" />
                    SEO
                  </Link>
                </DropdownMenuItem>
              </DropdownMenuContent>
            </DropdownMenu>
          </div>
        </div>
      </motion.div>

      {/* Tabs */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ duration: 0.3, delay: 0.1 }}
      >
        <Tabs value={activeTab} onValueChange={setActiveTab}>
          <TabsList>
            <TabsTrigger value="pages">Pages</TabsTrigger>
            <TabsTrigger value="navigation">Navigation</TabsTrigger>
          </TabsList>

          <TabsContent value="pages" className="mt-6">
            {isLoadingPages ? (
              <PageListSkeleton />
            ) : (
              <PageList
                pages={pages || []}
                websiteId={websiteId}
                onEdit={handleEditPage}
                onPreview={handlePreviewPage}
                onDelete={handleDeletePage}
                onDuplicate={handleDuplicatePage}
                onPublish={handlePublishPage}
                onUnpublish={handleUnpublishPage}
                onReorder={handleReorderPages}
                onAddPage={() => setCreatePageOpen(true)}
              />
            )}
          </TabsContent>

          <TabsContent value="navigation" className="mt-6">
            {isLoadingPages ? (
              <NavigationPreviewSkeleton />
            ) : (
              <NavigationPreview
                pages={pages || []}
                websiteName={website.name}
                previewUrl={previewUrlData?.url || website.previewUrl}
              />
            )}
          </TabsContent>
        </Tabs>
      </motion.div>

      {/* Create Page Modal */}
      <CreatePageModal
        open={createPageOpen}
        onOpenChange={setCreatePageOpen}
        onSubmit={handleCreatePage}
        isSubmitting={createPage.isPending}
      />
    </div>
  );
}

function WebsiteDetailSkeleton() {
  return (
    <div className="space-y-8">
      <div>
        <Skeleton className="h-4 w-32 mb-4" />
        <div className="flex items-center justify-between">
          <div>
            <div className="flex items-center gap-3 mb-2">
              <Skeleton className="h-9 w-64" />
              <Skeleton className="h-6 w-20" />
            </div>
            <Skeleton className="h-4 w-48" />
          </div>
          <div className="flex gap-2">
            <Skeleton className="h-10 w-24" />
            <Skeleton className="h-10 w-24" />
            <Skeleton className="h-10 w-24" />
          </div>
        </div>
      </div>
      <div>
        <Skeleton className="h-10 w-48 mb-6" />
        <PageListSkeleton />
      </div>
    </div>
  );
}
