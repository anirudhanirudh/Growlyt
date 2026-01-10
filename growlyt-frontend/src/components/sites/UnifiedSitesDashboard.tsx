'use client';

import * as React from 'react';
import { useRouter } from 'next/navigation';
import { motion, AnimatePresence } from 'framer-motion';
import { RefreshCw, AlertCircle } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Alert, AlertDescription } from '@/components/ui/alert';
import { SiteTypeFilterTabs } from './SiteTypeFilterTabs';
import { UnifiedSiteCard, UnifiedSiteCardSkeleton } from './UnifiedSiteCard';
import { AddSiteDropdown } from './AddSiteDropdown';
import { SiteSearchBar } from './SiteSearchBar';
import { EmptySitesState } from './EmptySitesState';
import { AddExternalSiteModal } from './AddExternalSiteModal';
import { useUnifiedSites, useSitesSummary, useDeleteExternalSite } from '@/lib/hooks/useUnifiedSites';
import type { UnifiedSite, HostingType } from '@/types/unified-sites';
import { cn } from '@/lib/utils';
import { toast } from 'sonner';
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

type FilterType = 'ALL' | HostingType;

interface UnifiedSitesDashboardProps {
  className?: string;
}

export function UnifiedSitesDashboard({ className }: UnifiedSitesDashboardProps) {
  const router = useRouter();
  const [activeFilter, setActiveFilter] = React.useState<FilterType>('ALL');
  const [searchQuery, setSearchQuery] = React.useState('');
  const [showAddExternalModal, setShowAddExternalModal] = React.useState(false);
  const [siteToDelete, setSiteToDelete] = React.useState<UnifiedSite | null>(null);
  const [siteToConnect, setSiteToConnect] = React.useState<UnifiedSite | null>(null);

  // Fetch data
  const {
    data: sitesData,
    isLoading: isLoadingSites,
    error: sitesError,
    refetch: refetchSites,
  } = useUnifiedSites({
    hostingType: activeFilter === 'ALL' ? undefined : activeFilter,
    search: searchQuery || undefined,
  });

  const { data: summary } = useSitesSummary();
  const deleteMutation = useDeleteExternalSite();

  // Filter sites client-side for search (API also filters, but this is for instant feedback)
  const filteredSites = React.useMemo(() => {
    if (!sitesData?.content) return [];
    if (!searchQuery) return sitesData.content;

    const query = searchQuery.toLowerCase();
    return sitesData.content.filter(
      (site) =>
        site.name.toLowerCase().includes(query) ||
        site.domain?.toLowerCase().includes(query) ||
        site.url?.toLowerCase().includes(query)
    );
  }, [sitesData?.content, searchQuery]);

  // Tab counts
  const counts = {
    all: summary?.totalSites || 0,
    growlyt: summary?.growlytSites || 0,
    external: summary?.externalSites || 0,
  };

  // Navigation handlers
  const handleSeoClick = (site: UnifiedSite) => {
    router.push(`/seo?siteId=${site.id}`);
  };

  const handleContentClick = (site: UnifiedSite) => {
    router.push(`/content?siteId=${site.id}`);
  };

  const handleLeadsClick = (site: UnifiedSite) => {
    router.push(`/leads?siteId=${site.id}`);
  };

  const handleAnalyticsClick = (site: UnifiedSite) => {
    router.push(`/analytics?siteId=${site.id}`);
  };

  const handleSettingsClick = (site: UnifiedSite) => {
    if (site.hostingType === 'GROWLYT') {
      router.push(`/websites/${site.id}/settings`);
    } else {
      // External site settings - could be a modal or separate page
      router.push(`/sites/${site.id}/settings`);
    }
  };

  const handleAddGrowlytSite = () => {
    router.push('/websites/generate');
  };

  const handleAddExternalSite = () => {
    setShowAddExternalModal(true);
  };

  const handleExternalSiteAdded = (siteId: string) => {
    setShowAddExternalModal(false);
    refetchSites();
    // Optionally navigate to connect CMS
    setSiteToConnect(filteredSites.find((s) => s.id === siteId) || null);
  };

  const handleDeleteSite = async () => {
    if (!siteToDelete) return;

    try {
      await deleteMutation.mutateAsync(siteToDelete.id);
      toast.success('Site deleted successfully');
      setSiteToDelete(null);
      refetchSites();
    } catch (error) {
      toast.error('Failed to delete site');
    }
  };

  const handleConnectCms = (site: UnifiedSite) => {
    // Navigate to CMS connection page/modal
    router.push(`/sites/${site.id}/connect`);
  };

  return (
    <div className={cn('space-y-6', className)}>
      {/* Header */}
      <div className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <h1 className="text-2xl font-bold tracking-tight">Sites</h1>
          <p className="text-muted-foreground">
            Manage all your websites in one place
          </p>
        </div>
        <AddSiteDropdown
          onAddGrowlytSite={handleAddGrowlytSite}
          onAddExternalSite={handleAddExternalSite}
        />
      </div>

      {/* Filters and Search */}
      <div className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
        <SiteTypeFilterTabs
          activeFilter={activeFilter}
          onFilterChange={setActiveFilter}
          counts={counts}
        />
        <div className="flex items-center gap-3">
          <SiteSearchBar
            value={searchQuery}
            onChange={setSearchQuery}
            placeholder="Search sites..."
            className="w-full sm:w-64"
          />
          <Button
            variant="outline"
            size="icon"
            onClick={() => refetchSites()}
            disabled={isLoadingSites}
          >
            <RefreshCw
              className={cn('h-4 w-4', isLoadingSites && 'animate-spin')}
            />
          </Button>
        </div>
      </div>

      {/* Error State */}
      {sitesError && (
        <Alert variant="destructive">
          <AlertCircle className="h-4 w-4" />
          <AlertDescription>
            Failed to load sites. Please try again.
            <Button
              variant="link"
              className="ml-2 h-auto p-0"
              onClick={() => refetchSites()}
            >
              Retry
            </Button>
          </AlertDescription>
        </Alert>
      )}

      {/* Loading State */}
      {isLoadingSites && !sitesData && (
        <div className="grid gap-6 sm:grid-cols-2 lg:grid-cols-3">
          {[...Array(6)].map((_, i) => (
            <UnifiedSiteCardSkeleton key={i} />
          ))}
        </div>
      )}

      {/* Empty State */}
      {!isLoadingSites && filteredSites.length === 0 && (
        <EmptySitesState
          filter={activeFilter}
          searchQuery={searchQuery}
          onAddGrowlytSite={handleAddGrowlytSite}
          onAddExternalSite={handleAddExternalSite}
          onClearSearch={() => setSearchQuery('')}
        />
      )}

      {/* Sites Grid */}
      {filteredSites.length > 0 && (
        <motion.div
          className="grid gap-6 sm:grid-cols-2 lg:grid-cols-3"
          initial="hidden"
          animate="visible"
          variants={{
            hidden: { opacity: 0 },
            visible: {
              opacity: 1,
              transition: {
                staggerChildren: 0.05,
              },
            },
          }}
        >
          <AnimatePresence mode="popLayout">
            {filteredSites.map((site) => (
              <motion.div
                key={site.id}
                layout
                initial={{ opacity: 0, scale: 0.9 }}
                animate={{ opacity: 1, scale: 1 }}
                exit={{ opacity: 0, scale: 0.9 }}
                transition={{ duration: 0.2 }}
              >
                <UnifiedSiteCard
                  site={site}
                  onSeoClick={handleSeoClick}
                  onContentClick={handleContentClick}
                  onLeadsClick={handleLeadsClick}
                  onAnalyticsClick={handleAnalyticsClick}
                  onSettingsClick={handleSettingsClick}
                  onDelete={setSiteToDelete}
                  onConnectCms={handleConnectCms}
                />
              </motion.div>
            ))}
          </AnimatePresence>
        </motion.div>
      )}

      {/* Add External Site Modal */}
      <AddExternalSiteModal
        open={showAddExternalModal}
        onOpenChange={setShowAddExternalModal}
        onSuccess={handleExternalSiteAdded}
      />

      {/* Delete Confirmation Dialog */}
      <AlertDialog
        open={!!siteToDelete}
        onOpenChange={(open) => !open && setSiteToDelete(null)}
      >
        <AlertDialogContent>
          <AlertDialogHeader>
            <AlertDialogTitle>Delete Site</AlertDialogTitle>
            <AlertDialogDescription>
              Are you sure you want to delete "{siteToDelete?.name}"? This action
              cannot be undone.
              {siteToDelete?.hostingType === 'EXTERNAL' && (
                <span className="block mt-2 text-sm">
                  This will remove the site from Growlyt but will not affect your
                  actual website.
                </span>
              )}
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel>Cancel</AlertDialogCancel>
            <AlertDialogAction
              onClick={handleDeleteSite}
              className="bg-destructive text-destructive-foreground hover:bg-destructive/90"
            >
              Delete
            </AlertDialogAction>
          </AlertDialogFooter>
        </AlertDialogContent>
      </AlertDialog>
    </div>
  );
}

export default UnifiedSitesDashboard;
