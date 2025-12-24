'use client';

import * as React from 'react';
import { useParams, useRouter } from 'next/navigation';
import Link from 'next/link';
import { motion } from 'framer-motion';
import {
  ArrowLeft,
  Save,
  Eye,
  Globe,
  Monitor,
  Tablet,
  Smartphone,
  Settings,
  Loader2,
  CheckCircle2,
  MoreHorizontal,
  Undo,
  Redo,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { Separator } from '@/components/ui/separator';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from '@/components/ui/dropdown-menu';
import {
  AddSectionPanel,
  PageEditorCanvas,
  PageSettingsPanel,
  SectionEditorModal,
  SaveIndicator,
} from '@/components/website/editor';
import {
  usePage,
  useSections,
  useCreateSection,
  useUpdateSection,
  useDeleteSection,
  useReorderSections,
  useSectionTypesGrouped,
  usePublishPage,
  useAutoSave,
} from '@/hooks/website';
import { TooltipProvider } from '@/components/ui/tooltip';
import { toast } from 'sonner';
import type { PageSection, WebsitePage } from '@/types/models';
import type { UpdatePageRequest } from '@/lib/api/website';
import { cn } from '@/lib/utils';

type ViewportMode = 'desktop' | 'tablet' | 'mobile';
type SidebarTab = 'sections' | 'settings';

export default function PageEditorPage() {
  const params = useParams();
  const router = useRouter();
  const websiteId = params.websiteId as string;
  const pageId = params.pageId as string;

  // State
  const [viewportMode, setViewportMode] = React.useState<ViewportMode>('desktop');
  const [sidebarTab, setSidebarTab] = React.useState<SidebarTab>('sections');
  const [selectedSectionId, setSelectedSectionId] = React.useState<string | null>(null);
  const [editingSection, setEditingSection] = React.useState<PageSection | null>(null);
  const [isSavingSection, setIsSavingSection] = React.useState(false);

  // Queries
  const { data: page, isLoading: isLoadingPage, refetch: refetchPage } = usePage(websiteId, pageId);
  const { data: sections, isLoading: isLoadingSections, refetch: refetchSections } = useSections(websiteId, pageId);
  const { data: groupedSectionTypes, isLoading: isLoadingTypes } = useSectionTypesGrouped();

  // Page data with local changes
  const [localPage, setLocalPage] = React.useState<WebsitePage | null>(null);

  React.useEffect(() => {
    if (page) {
      setLocalPage(page);
    }
  }, [page]);

  // Auto-save hook
  const getPageContent = React.useCallback((): UpdatePageRequest => {
    if (!localPage) return {};
    return {
      title: localPage.title,
      slug: localPage.slug,
      description: localPage.description,
      seo: localPage.seo,
      isInNavigation: localPage.navigation?.isInNavigation,
      navigationLabel: localPage.navigation?.label,
    };
  }, [localPage]);

  const {
    status: saveStatus,
    lastSavedAt,
    hasUnsavedChanges,
    markChanged,
    save: handleSave,
    forceSave,
    isSaving,
  } = useAutoSave(websiteId, pageId, getPageContent, {
    enabled: true,
    onSave: () => {
      refetchPage();
    },
    onConflict: (serverVersion, localVersion) => {
      console.log('Conflict detected:', { serverVersion, localVersion });
    },
  });

  // Mutations
  const createSection = useCreateSection(websiteId, pageId);
  const updateSection = useUpdateSection(websiteId, pageId, selectedSectionId || '');
  const deleteSection = useDeleteSection(websiteId, pageId);
  const reorderSections = useReorderSections(websiteId, pageId);
  const publishPage = usePublishPage(websiteId);

  // Handlers
  const handlePageChange = (changes: Partial<WebsitePage>) => {
    if (localPage) {
      setLocalPage({ ...localPage, ...changes });
      markChanged();
    }
  };

  const handleAddSection = async (typeKey: string) => {
    try {
      await createSection.mutateAsync({
        sectionType: typeKey,
        sortOrder: (sections?.length || 0),
      });
      refetchSections();
    } catch {
      // Error handled by mutation
    }
  };

  const handleEditSection = (section: PageSection) => {
    setSelectedSectionId(section.id);
    setEditingSection(section);
  };

  const handleSaveSection = async (
    sectionId: string,
    content: Record<string, unknown>,
    settings: Record<string, unknown>
  ) => {
    setIsSavingSection(true);
    try {
      // Create a new mutation for the specific section being edited
      await fetch(`/api/websites/${websiteId}/pages/${pageId}/sections/${sectionId}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ content, settings }),
      });
      refetchSections();
      setEditingSection(null);
      toast.success('Section updated successfully');
    } catch {
      toast.error('Failed to update section');
    } finally {
      setIsSavingSection(false);
    }
  };

  const handleCloseSectionEditor = () => {
    setEditingSection(null);
  };

  const handleDeleteSection = async (sectionId: string) => {
    try {
      await deleteSection.mutateAsync(sectionId);
      refetchSections();
      if (selectedSectionId === sectionId) {
        setSelectedSectionId(null);
      }
    } catch {
      // Error handled by mutation
    }
  };

  const handleDuplicateSection = async (section: PageSection) => {
    try {
      await createSection.mutateAsync({
        sectionType: section.sectionType,
        name: `${section.name || section.sectionType} Copy`,
        content: section.content,
        settings: section.settings,
        sortOrder: (sections?.length || 0),
      });
      refetchSections();
    } catch {
      // Error handled by mutation
    }
  };

  const handleToggleSectionVisibility = async (sectionId: string) => {
    const section = sections?.find((s) => s.id === sectionId);
    if (!section) return;

    try {
      await updateSection.mutateAsync({
        isVisible: !section.isVisible,
      });
      refetchSections();
    } catch {
      // Error handled by mutation
    }
  };

  const handleReorderSections = async (sectionOrder: { id: string; sortOrder: number }[]) => {
    try {
      await reorderSections.mutateAsync(sectionOrder);
    } catch {
      refetchSections(); // Revert on error
    }
  };

  const handlePublish = async () => {
    try {
      await publishPage.mutateAsync(pageId);
      refetchPage();
    } catch {
      // Error handled by mutation
    }
  };

  const handlePreview = () => {
    // Open preview in new tab
    toast.info('Preview functionality coming soon');
  };

  const isLoading = isLoadingPage || isLoadingSections;

  if (isLoading) {
    return <PageEditorSkeleton />;
  }

  if (!page) {
    return (
      <div className="text-center py-12">
        <h2 className="text-xl font-semibold mb-2">Page not found</h2>
        <p className="text-muted-foreground mb-4">
          The page you're looking for doesn't exist.
        </p>
        <Button asChild>
          <Link href={`/websites/${websiteId}`}>
            <ArrowLeft className="h-4 w-4 mr-2" />
            Back to Website
          </Link>
        </Button>
      </div>
    );
  }

  return (
    <div className="flex flex-col h-[calc(100vh-4rem)]">
      {/* Editor Header */}
      <motion.div
        initial={{ opacity: 0, y: -10 }}
        animate={{ opacity: 1, y: 0 }}
        className="flex items-center justify-between px-4 py-3 border-b bg-background"
      >
        <div className="flex items-center gap-4">
          <Button variant="ghost" size="sm" asChild>
            <Link href={`/websites/${websiteId}`}>
              <ArrowLeft className="h-4 w-4" />
            </Link>
          </Button>
          <Separator orientation="vertical" className="h-6" />
          <div>
            <h1 className="text-lg font-semibold flex items-center gap-2">
              {page.title}
              <Badge variant={page.status === 'PUBLISHED' ? 'default' : 'secondary'}>
                {page.status}
              </Badge>
            </h1>
            <p className="text-sm text-muted-foreground">/{page.slug}</p>
          </div>
        </div>

        {/* Viewport Toggle */}
        <div className="flex items-center gap-2">
          <div className="flex items-center rounded-md border p-1">
            <Button
              variant={viewportMode === 'desktop' ? 'secondary' : 'ghost'}
              size="icon"
              className="h-7 w-7"
              onClick={() => setViewportMode('desktop')}
            >
              <Monitor className="h-4 w-4" />
            </Button>
            <Button
              variant={viewportMode === 'tablet' ? 'secondary' : 'ghost'}
              size="icon"
              className="h-7 w-7"
              onClick={() => setViewportMode('tablet')}
            >
              <Tablet className="h-4 w-4" />
            </Button>
            <Button
              variant={viewportMode === 'mobile' ? 'secondary' : 'ghost'}
              size="icon"
              className="h-7 w-7"
              onClick={() => setViewportMode('mobile')}
            >
              <Smartphone className="h-4 w-4" />
            </Button>
          </div>
        </div>

        {/* Actions */}
        <div className="flex items-center gap-2">
          <TooltipProvider>
            <SaveIndicator
              status={saveStatus}
              lastSavedAt={lastSavedAt}
              hasUnsavedChanges={hasUnsavedChanges}
              onSave={handleSave}
              onForceSave={forceSave}
              isSaving={isSaving}
            />
          </TooltipProvider>
          <Separator orientation="vertical" className="h-6" />
          <Button variant="outline" size="sm" onClick={handlePreview}>
            <Eye className="h-4 w-4 mr-2" />
            Preview
          </Button>
          <Button
            variant="outline"
            size="sm"
            onClick={handleSave}
            disabled={isSaving || !hasUnsavedChanges}
          >
            {isSaving ? (
              <Loader2 className="h-4 w-4 mr-2 animate-spin" />
            ) : (
              <Save className="h-4 w-4 mr-2" />
            )}
            Save
          </Button>
          <Button size="sm" onClick={handlePublish} disabled={publishPage.isPending}>
            {publishPage.isPending ? (
              <Loader2 className="h-4 w-4 mr-2 animate-spin" />
            ) : (
              <Globe className="h-4 w-4 mr-2" />
            )}
            Publish
          </Button>

          <DropdownMenu>
            <DropdownMenuTrigger asChild>
              <Button variant="ghost" size="icon">
                <MoreHorizontal className="h-4 w-4" />
              </Button>
            </DropdownMenuTrigger>
            <DropdownMenuContent align="end">
              <DropdownMenuItem>
                <Undo className="h-4 w-4 mr-2" />
                Undo
              </DropdownMenuItem>
              <DropdownMenuItem>
                <Redo className="h-4 w-4 mr-2" />
                Redo
              </DropdownMenuItem>
              <DropdownMenuSeparator />
              <DropdownMenuItem>
                View Page History
              </DropdownMenuItem>
            </DropdownMenuContent>
          </DropdownMenu>
        </div>
      </motion.div>

      {/* Editor Body */}
      <div className="flex-1 flex overflow-hidden">
        {/* Left Sidebar */}
        <motion.aside
          initial={{ opacity: 0, x: -20 }}
          animate={{ opacity: 1, x: 0 }}
          className="w-72 border-r bg-muted/30 overflow-y-auto flex-shrink-0"
        >
          <Tabs value={sidebarTab} onValueChange={(v) => setSidebarTab(v as SidebarTab)}>
            <TabsList className="w-full rounded-none border-b">
              <TabsTrigger value="sections" className="flex-1">
                Sections
              </TabsTrigger>
              <TabsTrigger value="settings" className="flex-1">
                Settings
              </TabsTrigger>
            </TabsList>

            <TabsContent value="sections" className="p-4 mt-0">
              <AddSectionPanel
                groupedSectionTypes={groupedSectionTypes}
                isLoading={isLoadingTypes}
                onAddSection={handleAddSection}
              />
            </TabsContent>

            <TabsContent value="settings" className="p-4 mt-0">
              <PageSettingsPanel
                page={localPage}
                onChange={handlePageChange}
              />
            </TabsContent>
          </Tabs>
        </motion.aside>

        {/* Canvas */}
        <motion.main
          initial={{ opacity: 0 }}
          animate={{ opacity: 1 }}
          className="flex-1 overflow-y-auto bg-muted/20 p-6"
        >
          <PageEditorCanvas
            sections={sections || []}
            selectedSectionId={selectedSectionId}
            viewportMode={viewportMode}
            onSelectSection={setSelectedSectionId}
            onEditSection={handleEditSection}
            onDeleteSection={handleDeleteSection}
            onDuplicateSection={handleDuplicateSection}
            onToggleSectionVisibility={handleToggleSectionVisibility}
            onReorderSections={handleReorderSections}
            onAddSection={() => setSidebarTab('sections')}
          />
        </motion.main>
      </div>

      {/* Section Editor Modal */}
      <SectionEditorModal
        section={editingSection}
        isOpen={!!editingSection}
        onClose={handleCloseSectionEditor}
        onSave={handleSaveSection}
        isSaving={isSavingSection}
      />
    </div>
  );
}

function PageEditorSkeleton() {
  return (
    <div className="flex flex-col h-[calc(100vh-4rem)]">
      <div className="flex items-center justify-between px-4 py-3 border-b">
        <div className="flex items-center gap-4">
          <Skeleton className="h-8 w-8" />
          <Skeleton className="h-6 w-px" />
          <div>
            <Skeleton className="h-6 w-48 mb-1" />
            <Skeleton className="h-4 w-24" />
          </div>
        </div>
        <div className="flex items-center gap-2">
          <Skeleton className="h-9 w-24" />
          <Skeleton className="h-9 w-20" />
          <Skeleton className="h-9 w-24" />
        </div>
      </div>
      <div className="flex-1 flex overflow-hidden">
        <aside className="w-72 border-r bg-muted/30 p-4">
          <Skeleton className="h-10 w-full mb-4" />
          <div className="space-y-3">
            {[1, 2, 3, 4, 5, 6].map((i) => (
              <Skeleton key={i} className="h-16 w-full" />
            ))}
          </div>
        </aside>
        <main className="flex-1 p-6">
          <div className="max-w-4xl mx-auto space-y-4">
            {[1, 2, 3].map((i) => (
              <Skeleton key={i} className="h-32 w-full" />
            ))}
          </div>
        </main>
      </div>
    </div>
  );
}
