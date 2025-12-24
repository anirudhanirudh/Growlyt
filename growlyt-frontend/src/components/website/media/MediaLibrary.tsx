'use client';

import * as React from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import {
  Upload,
  Search,
  Grid,
  List,
  FolderPlus,
  Image,
  Video,
  FileText,
  X,
  Trash2,
  Download,
  ChevronDown,
  HardDrive,
  Loader2,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Tabs, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { Badge } from '@/components/ui/badge';
import { Progress } from '@/components/ui/progress';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuTrigger,
} from '@/components/ui/dropdown-menu';
import { Skeleton } from '@/components/ui/skeleton';
import { MediaGrid, formatFileSize } from './MediaGrid';
import { UploadModal, FileUploadItem } from './UploadModal';
import { MediaDetailsPanel } from './MediaDetailsPanel';
import {
  useMediaAssets,
  useUploadMedia,
  useUpdateMediaAsset,
  useDeleteMediaAsset,
  useStorageStats,
  useMediaFolders,
  useMediaTags,
} from '@/hooks/website';
import type { MediaAsset } from '@/types/models';
import { cn } from '@/lib/utils';
import { toast } from 'sonner';

interface MediaLibraryProps {
  websiteId?: string;
  onInsert?: (asset: MediaAsset) => void;
  selectionMode?: 'none' | 'single' | 'multiple';
  className?: string;
}

type FileTypeFilter = 'all' | 'image' | 'video' | 'document';
type ViewMode = 'grid' | 'list';
type SortOption = 'newest' | 'oldest' | 'name' | 'size';

export function MediaLibrary({
  websiteId,
  onInsert,
  selectionMode = 'none',
  className,
}: MediaLibraryProps) {
  // State
  const [fileType, setFileType] = React.useState<FileTypeFilter>('all');
  const [viewMode, setViewMode] = React.useState<ViewMode>('grid');
  const [sortBy, setSortBy] = React.useState<SortOption>('newest');
  const [searchQuery, setSearchQuery] = React.useState('');
  const [folder, setFolder] = React.useState<string | undefined>();
  const [selectedIds, setSelectedIds] = React.useState<Set<string>>(new Set());
  const [showUploadModal, setShowUploadModal] = React.useState(false);
  const [selectedAsset, setSelectedAsset] = React.useState<MediaAsset | null>(null);
  const [showDetailsPanel, setShowDetailsPanel] = React.useState(false);
  const [page, setPage] = React.useState(1);
  const pageSize = 24;

  // Queries
  const { data: assetsData, isLoading: isLoadingAssets, refetch: refetchAssets } = useMediaAssets({
    fileType: fileType === 'all' ? undefined : fileType,
    folder,
    search: searchQuery || undefined,
    page: page - 1, // Backend is 0-indexed
    size: pageSize,
  });
  const { data: stats, isLoading: isLoadingStats } = useStorageStats();
  const { data: folders } = useMediaFolders();
  const { data: tags } = useMediaTags();

  // Mutations
  const uploadMedia = useUploadMedia();
  const updateMedia = useUpdateMediaAsset(selectedAsset?.id || '');
  const deleteMedia = useDeleteMediaAsset();

  const assets = assetsData?.content || [];
  const totalPages = assetsData?.totalPages || 1;
  const totalAssets = assetsData?.totalElements || 0;

  // Handlers
  const handleSelect = (id: string) => {
    setSelectedIds((prev) => {
      const newSet = new Set(prev);
      if (newSet.has(id)) {
        newSet.delete(id);
      } else {
        if (selectionMode === 'single') {
          newSet.clear();
        }
        newSet.add(id);
      }
      return newSet;
    });
  };

  const handleSelectAll = () => {
    if (selectedIds.size === assets.length) {
      setSelectedIds(new Set());
    } else {
      setSelectedIds(new Set(assets.map((a) => a.id)));
    }
  };

  const handleClearSelection = () => {
    setSelectedIds(new Set());
  };

  const handleViewAsset = (asset: MediaAsset) => {
    setSelectedAsset(asset);
    setShowDetailsPanel(true);
  };

  const handleEditAsset = (asset: MediaAsset) => {
    setSelectedAsset(asset);
    setShowDetailsPanel(true);
  };

  const handleUpload = async (files: FileUploadItem[]) => {
    for (const fileItem of files) {
      await uploadMedia.mutateAsync({
        file: fileItem.file,
        data: {
          websiteId,
          altText: fileItem.altText,
        },
      });
    }
    refetchAssets();
  };

  const handleUpdateAsset = async (data: { altText?: string; tags?: string[] }) => {
    if (!selectedAsset) return;
    await updateMedia.mutateAsync(data);
    refetchAssets();
  };

  const handleDeleteAsset = async (asset: MediaAsset) => {
    await deleteMedia.mutateAsync(asset.id);
    setSelectedAsset(null);
    setShowDetailsPanel(false);
    refetchAssets();
  };

  const handleBulkDelete = async () => {
    const selectedAssets = assets.filter((a) => selectedIds.has(a.id));
    const hasUsedAssets = selectedAssets.some((a) => a.usageCount > 0);

    if (hasUsedAssets) {
      toast.error('Some selected assets are in use. Please remove them from pages first.');
      return;
    }

    const idsArray = Array.from(selectedIds);
    for (let i = 0; i < idsArray.length; i++) {
      await deleteMedia.mutateAsync(idsArray[i]);
    }
    setSelectedIds(new Set());
    refetchAssets();
  };

  const handleInsert = (asset: MediaAsset) => {
    if (onInsert) {
      onInsert(asset);
    }
  };

  return (
    <div className={cn('flex flex-col h-full', className)}>
      {/* Header */}
      <div className="flex flex-col sm:flex-row items-start sm:items-center justify-between gap-4 mb-6">
        <div>
          <h2 className="text-2xl font-bold tracking-tight">Media Library</h2>
          <p className="text-sm text-muted-foreground">
            Manage your images, videos, and documents
          </p>
        </div>
        <div className="flex items-center gap-2">
          <Button onClick={() => setShowUploadModal(true)}>
            <Upload className="h-4 w-4 mr-2" />
            Upload
          </Button>
        </div>
      </div>

      {/* Storage Stats */}
      {stats && (
        <motion.div
          initial={{ opacity: 0, y: -10 }}
          animate={{ opacity: 1, y: 0 }}
          className="mb-6 p-4 rounded-lg border bg-card"
        >
          <div className="flex items-center justify-between mb-2">
            <div className="flex items-center gap-2">
              <HardDrive className="h-4 w-4 text-muted-foreground" />
              <span className="text-sm font-medium">Storage Used</span>
            </div>
            <span className="text-sm text-muted-foreground">
              {stats.usedFormatted} of {stats.limitFormatted}
            </span>
          </div>
          <Progress value={stats.percentUsed} className="h-2" />
          <div className="flex items-center gap-4 mt-2 text-xs text-muted-foreground">
            <span>{stats.imageCount} images</span>
            <span>{stats.videoCount} videos</span>
            <span>{stats.documentCount} documents</span>
          </div>
        </motion.div>
      )}

      {/* Filters & Search */}
      <div className="flex flex-col sm:flex-row items-start sm:items-center gap-4 mb-4">
        {/* File type tabs */}
        <Tabs value={fileType} onValueChange={(v) => setFileType(v as FileTypeFilter)} className="w-full sm:w-auto">
          <TabsList>
            <TabsTrigger value="all">All</TabsTrigger>
            <TabsTrigger value="image" className="gap-1">
              <Image className="h-3 w-3" />
              Images
            </TabsTrigger>
            <TabsTrigger value="video" className="gap-1">
              <Video className="h-3 w-3" />
              Videos
            </TabsTrigger>
            <TabsTrigger value="document" className="gap-1">
              <FileText className="h-3 w-3" />
              Docs
            </TabsTrigger>
          </TabsList>
        </Tabs>

        {/* Search */}
        <div className="relative flex-1 max-w-md">
          <Search className="absolute left-3 top-1/2 -translate-y-1/2 h-4 w-4 text-muted-foreground" />
          <Input
            placeholder="Search by filename..."
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            className="pl-9"
          />
          {searchQuery && (
            <Button
              variant="ghost"
              size="icon"
              className="absolute right-1 top-1/2 -translate-y-1/2 h-6 w-6"
              onClick={() => setSearchQuery('')}
            >
              <X className="h-3 w-3" />
            </Button>
          )}
        </div>

        {/* Sort & View */}
        <div className="flex items-center gap-2">
          <Select value={sortBy} onValueChange={(v) => setSortBy(v as SortOption)}>
            <SelectTrigger className="w-32">
              <SelectValue />
            </SelectTrigger>
            <SelectContent>
              <SelectItem value="newest">Newest</SelectItem>
              <SelectItem value="oldest">Oldest</SelectItem>
              <SelectItem value="name">Name</SelectItem>
              <SelectItem value="size">Size</SelectItem>
            </SelectContent>
          </Select>

          <div className="flex items-center rounded-md border">
            <Button
              variant={viewMode === 'grid' ? 'secondary' : 'ghost'}
              size="icon"
              className="rounded-r-none h-9 w-9"
              onClick={() => setViewMode('grid')}
            >
              <Grid className="h-4 w-4" />
            </Button>
            <Button
              variant={viewMode === 'list' ? 'secondary' : 'ghost'}
              size="icon"
              className="rounded-l-none h-9 w-9"
              onClick={() => setViewMode('list')}
            >
              <List className="h-4 w-4" />
            </Button>
          </div>
        </div>
      </div>

      {/* Bulk actions bar */}
      <AnimatePresence>
        {selectedIds.size > 0 && (
          <motion.div
            initial={{ opacity: 0, height: 0 }}
            animate={{ opacity: 1, height: 'auto' }}
            exit={{ opacity: 0, height: 0 }}
            className="mb-4"
          >
            <div className="flex items-center justify-between p-3 rounded-lg bg-primary/10 border border-primary/20">
              <span className="text-sm font-medium">
                {selectedIds.size} {selectedIds.size === 1 ? 'item' : 'items'} selected
              </span>
              <div className="flex items-center gap-2">
                <Button
                  variant="ghost"
                  size="sm"
                  onClick={handleClearSelection}
                >
                  Clear
                </Button>
                <Button
                  variant="destructive"
                  size="sm"
                  onClick={handleBulkDelete}
                >
                  <Trash2 className="h-4 w-4 mr-1" />
                  Delete Selected
                </Button>
              </div>
            </div>
          </motion.div>
        )}
      </AnimatePresence>

      {/* Media grid */}
      <div className="flex-1 overflow-auto">
        <MediaGrid
          assets={assets}
          isLoading={isLoadingAssets}
          viewMode={viewMode}
          selectedIds={selectedIds}
          onSelect={selectionMode !== 'none' ? handleSelect : undefined}
          onSelectAll={handleSelectAll}
          onView={handleViewAsset}
          onEdit={handleEditAsset}
          onDelete={handleDeleteAsset}
          onInsert={onInsert ? handleInsert : undefined}
        />

        {/* Pagination */}
        {totalPages > 1 && (
          <div className="flex items-center justify-between mt-6 pt-4 border-t">
            <span className="text-sm text-muted-foreground">
              Showing {(page - 1) * pageSize + 1}-{Math.min(page * pageSize, totalAssets)} of {totalAssets}
            </span>
            <div className="flex items-center gap-2">
              <Button
                variant="outline"
                size="sm"
                disabled={page <= 1}
                onClick={() => setPage(page - 1)}
              >
                Previous
              </Button>
              <span className="text-sm text-muted-foreground px-2">
                Page {page} of {totalPages}
              </span>
              <Button
                variant="outline"
                size="sm"
                disabled={page >= totalPages}
                onClick={() => setPage(page + 1)}
              >
                Next
              </Button>
            </div>
          </div>
        )}
      </div>

      {/* Upload Modal */}
      <UploadModal
        isOpen={showUploadModal}
        onClose={() => setShowUploadModal(false)}
        onUpload={handleUpload}
        websiteId={websiteId}
      />

      {/* Details Panel */}
      <AnimatePresence>
        {showDetailsPanel && selectedAsset && (
          <MediaDetailsPanel
            asset={selectedAsset}
            isOpen={showDetailsPanel}
            onClose={() => {
              setShowDetailsPanel(false);
              setSelectedAsset(null);
            }}
            onUpdate={handleUpdateAsset}
            onDelete={handleDeleteAsset}
            onInsert={onInsert ? handleInsert : undefined}
            isUpdating={updateMedia.isPending}
            isDeleting={deleteMedia.isPending}
          />
        )}
      </AnimatePresence>
    </div>
  );
}
