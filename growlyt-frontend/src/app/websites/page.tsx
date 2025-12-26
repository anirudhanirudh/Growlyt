'use client';

import * as React from 'react';
import { useRouter } from 'next/navigation';
import { motion } from 'framer-motion';
import { Plus, Wand2, RefreshCw } from 'lucide-react';
import { Button } from '@/components/ui/button';
import {
  WebsiteCard,
  WebsiteCardSkeleton,
  EmptyWebsiteState,
  QuickActionsGrid,
  ActivityFeed,
  GenerateWebsiteModal,
} from '@/components/website';
import {
  useAllWebsites,
  useWebsiteCount,
  useThemes,
  useDeleteWebsite,
  useWebsiteGeneration,
} from '@/hooks/website';
import { useBusinessProfile } from '@/contexts/BusinessProfileContext';
import type { WebsiteListItem, WebsiteType } from '@/types/models';
import {
  AlertDialog,
  AlertDialogAction,
  AlertDialogCancel,
  AlertDialogContent,
  AlertDialogDescription,
  AlertDialogFooter,
  AlertDialogHeader,
  AlertDialogTitle,
} from '@/components/ui/alert-dialog';
import { toast } from 'sonner';

export default function WebsitesPage() {
  const router = useRouter();
  const { profile: businessProfile } = useBusinessProfile();

  // State
  const [generateModalOpen, setGenerateModalOpen] = React.useState(false);
  const [deleteWebsite, setDeleteWebsite] = React.useState<WebsiteListItem | null>(null);

  // Queries
  const { data: websites, isLoading: isLoadingWebsites, refetch: refetchWebsites } = useAllWebsites();
  const { data: websiteCount, isLoading: isLoadingCount, isError: isCountError } = useWebsiteCount();
  const { data: themes } = useThemes();

  // Website generation with smart polling and redirect
  const {
    task: generationTask,
    isGenerating,
    startGeneration,
    cancelGeneration,
    reset: resetGeneration,
  } = useWebsiteGeneration({
    redirectOnComplete: true,
    onComplete: (task) => {
      refetchWebsites();
      setGenerateModalOpen(false);
    },
    onError: () => {
      // Keep modal open to show error and allow retry
    },
  });

  // Mutations
  const deleteWebsiteMutation = useDeleteWebsite();

  // Calculate limits - allow creation if loading, error, or under limit
  const canCreateMore = isLoadingCount || isCountError || !websiteCount || (websiteCount.total < 2);
  const websiteLimit = 2; // Would come from subscription info

  // Handlers
  const handleGenerate = async (config: {
    websiteType: WebsiteType;
    themeId?: string;
    generateImages: boolean;
    imageStyle: 'STOCK' | 'AI_GENERATED' | 'ILLUSTRATIONS';
    generateTestimonials: boolean;
    testimonialCount: number;
  }) => {
    if (!businessProfile?.id) {
      toast.error('Please complete your business profile first');
      return;
    }

    try {
      await startGeneration({
        websiteType: config.websiteType,
        businessProfileId: businessProfile.id,
        themeId: config.themeId,
        generateImages: config.generateImages,
        imageStyle: config.imageStyle,
        generateTestimonials: config.generateTestimonials,
        testimonialCount: config.testimonialCount,
      });
    } catch {
      // Error handled by hook
    }
  };

  const handleCancelGeneration = async () => {
    try {
      await cancelGeneration();
      setGenerateModalOpen(false);
    } catch {
      // Error handled by hook
    }
  };

  const handleEditWebsite = (website: WebsiteListItem) => {
    router.push(`/websites/${website.id}`);
  };

  const handlePreviewWebsite = (website: WebsiteListItem) => {
    const previewUrl = website.previewUrl || website.liveUrl;
    if (previewUrl) {
      window.open(previewUrl, '_blank');
    } else {
      router.push(`/websites/${website.id}/preview`);
    }
  };

  const handleDeleteWebsite = async () => {
    if (deleteWebsite) {
      try {
        await deleteWebsiteMutation.mutateAsync(deleteWebsite.id);
        setDeleteWebsite(null);
      } catch {
        // Error handled by mutation
      }
    }
  };

  const handleSettingsWebsite = (website: WebsiteListItem) => {
    router.push(`/websites/${website.id}/settings`);
  };

  // Check for any website currently generating
  const generatingWebsite = websites?.find((w) => w.status === 'GENERATING');

  return (
    <div className="space-y-8">
      {/* Page Header */}
      <motion.div
        initial={{ opacity: 0, y: -10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ duration: 0.3 }}
        className="flex flex-col gap-4 md:flex-row md:items-center md:justify-between"
      >
        <div>
          <h1 className="text-3xl font-bold tracking-tight">Websites</h1>
          <p className="text-muted-foreground">
            Manage your company and blog websites. Generate, edit, and publish with ease.
          </p>
        </div>
        <div className="flex gap-2">
          <Button variant="outline" onClick={() => refetchWebsites()}>
            <RefreshCw className="h-4 w-4 mr-2" />
            Refresh
          </Button>
          <Button onClick={() => setGenerateModalOpen(true)} disabled={!canCreateMore}>
            <Wand2 className="h-4 w-4 mr-2" />
            Generate Website
          </Button>
        </div>
      </motion.div>

      {/* Website Count Summary */}
      {websiteCount && (
        <motion.div
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.3, delay: 0.1 }}
          className="flex items-center gap-4 text-sm text-muted-foreground"
        >
          <span>{websiteCount.total} of {websiteLimit} websites used</span>
          {websiteCount.company > 0 && (
            <span className="flex items-center gap-1">
              <div className="h-2 w-2 rounded-full bg-blue-500" />
              {websiteCount.company} Company
            </span>
          )}
          {websiteCount.blog > 0 && (
            <span className="flex items-center gap-1">
              <div className="h-2 w-2 rounded-full bg-purple-500" />
              {websiteCount.blog} Blog
            </span>
          )}
        </motion.div>
      )}

      {/* Website Grid */}
      {isLoadingWebsites ? (
        <motion.div
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.3, delay: 0.2 }}
          className="grid gap-6 md:grid-cols-2 lg:grid-cols-3"
        >
          <WebsiteCardSkeleton />
          <WebsiteCardSkeleton />
        </motion.div>
      ) : websites && websites.length > 0 ? (
        <motion.div
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.3, delay: 0.2 }}
          className="grid gap-6 md:grid-cols-2 lg:grid-cols-3"
        >
          {websites.map((website, index) => (
            <motion.div
              key={website.id}
              initial={{ opacity: 0, y: 10 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ delay: index * 0.05, duration: 0.3 }}
            >
              <WebsiteCard
                website={website}
                onEdit={handleEditWebsite}
                onPreview={handlePreviewWebsite}
                onDelete={(w) => setDeleteWebsite(w)}
                onSettings={handleSettingsWebsite}
              />
            </motion.div>
          ))}

          {/* Add Website Card */}
          {canCreateMore && (
            <motion.div
              initial={{ opacity: 0, y: 10 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ delay: websites.length * 0.05, duration: 0.3 }}
            >
              <button
                onClick={() => setGenerateModalOpen(true)}
                className="w-full h-full min-h-[300px] rounded-lg border-2 border-dashed border-muted-foreground/25 hover:border-primary/50 transition-colors flex flex-col items-center justify-center gap-3 text-muted-foreground hover:text-primary"
              >
                <div className="h-12 w-12 rounded-full bg-muted flex items-center justify-center">
                  <Plus className="h-6 w-6" />
                </div>
                <span className="font-medium">Create New Website</span>
              </button>
            </motion.div>
          )}
        </motion.div>
      ) : (
        <EmptyWebsiteState
          onGenerateCompany={() => {
            setGenerateModalOpen(true);
          }}
          onGenerateBlog={() => {
            setGenerateModalOpen(true);
          }}
          canCreateMore={canCreateMore}
          websiteLimit={websiteLimit}
          currentCount={websiteCount?.total || 0}
        />
      )}

      {/* Quick Actions */}
      {websites && websites.length > 0 && (
        <motion.div
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ duration: 0.3, delay: 0.3 }}
        >
          <QuickActionsGrid
            websiteId={websites[0]?.id}
            onAddPage={() => router.push(`/websites/${websites[0]?.id}/pages/new`)}
            onUploadMedia={() => router.push('/media')}
            onViewAnalytics={() => router.push(`/websites/${websites[0]?.id}/analytics`)}
            onSeoSettings={() => router.push(`/websites/${websites[0]?.id}/settings/seo`)}
            onThemeSettings={() => router.push(`/websites/${websites[0]?.id}/settings/theme`)}
            onDomainSettings={() => router.push(`/websites/${websites[0]?.id}/settings/domains`)}
          />
        </motion.div>
      )}

      {/* Activity Feed */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ duration: 0.3, delay: 0.4 }}
      >
        <ActivityFeed onViewAll={() => router.push('/activity')} />
      </motion.div>

      {/* Generate Website Modal */}
      <GenerateWebsiteModal
        open={generateModalOpen}
        onOpenChange={setGenerateModalOpen}
        themes={themes || []}
        generationTask={generationTask}
        onGenerate={handleGenerate}
        onCancel={handleCancelGeneration}
        businessProfileId={businessProfile?.id}
      />

      {/* Delete Confirmation Dialog */}
      <AlertDialog open={!!deleteWebsite} onOpenChange={(open) => !open && setDeleteWebsite(null)}>
        <AlertDialogContent>
          <AlertDialogHeader>
            <AlertDialogTitle>Delete Website</AlertDialogTitle>
            <AlertDialogDescription>
              Are you sure you want to delete "{deleteWebsite?.name}"? This action cannot be undone
              and will remove all pages, content, and settings.
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel>Cancel</AlertDialogCancel>
            <AlertDialogAction
              onClick={handleDeleteWebsite}
              className="bg-destructive text-destructive-foreground hover:bg-destructive/90"
            >
              Delete Website
            </AlertDialogAction>
          </AlertDialogFooter>
        </AlertDialogContent>
      </AlertDialog>
    </div>
  );
}
