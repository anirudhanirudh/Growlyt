'use client';

import * as React from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import {
  Image,
  Video,
  FileText,
  File,
  Check,
  MoreVertical,
  Eye,
  Trash2,
  Copy,
  Edit,
  Download,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Checkbox } from '@/components/ui/checkbox';
import { Skeleton } from '@/components/ui/skeleton';
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from '@/components/ui/dropdown-menu';
import type { MediaAsset } from '@/types/models';
import { cn } from '@/lib/utils';
import { toast } from 'sonner';

interface MediaGridProps {
  assets: MediaAsset[];
  isLoading?: boolean;
  viewMode?: 'grid' | 'list';
  selectedIds?: Set<string>;
  onSelect?: (id: string) => void;
  onSelectAll?: () => void;
  onView?: (asset: MediaAsset) => void;
  onEdit?: (asset: MediaAsset) => void;
  onDelete?: (asset: MediaAsset) => void;
  onInsert?: (asset: MediaAsset) => void;
  className?: string;
}

function getFileIcon(fileType: string, mimeType: string) {
  if (fileType === 'image' || mimeType.startsWith('image/')) {
    return Image;
  }
  if (fileType === 'video' || mimeType.startsWith('video/')) {
    return Video;
  }
  if (fileType === 'document' || mimeType.includes('pdf') || mimeType.includes('document')) {
    return FileText;
  }
  return File;
}

function formatFileSize(bytes: number): string {
  if (bytes < 1024) return `${bytes} B`;
  if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(1)} KB`;
  if (bytes < 1024 * 1024 * 1024) return `${(bytes / (1024 * 1024)).toFixed(1)} MB`;
  return `${(bytes / (1024 * 1024 * 1024)).toFixed(1)} GB`;
}

export function MediaGrid({
  assets,
  isLoading = false,
  viewMode = 'grid',
  selectedIds = new Set(),
  onSelect,
  onView,
  onEdit,
  onDelete,
  onInsert,
  className,
}: MediaGridProps) {
  const handleCopyUrl = (asset: MediaAsset) => {
    const url = asset.cdnUrl || asset.url || asset.storageUrl;
    navigator.clipboard.writeText(url);
    toast.success('URL copied to clipboard');
  };

  if (isLoading) {
    return (
      <div className={cn(
        viewMode === 'grid'
          ? 'grid grid-cols-2 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-6 gap-4'
          : 'flex flex-col gap-2',
        className
      )}>
        {Array.from({ length: 12 }).map((_, i) => (
          <MediaItemSkeleton key={i} viewMode={viewMode} />
        ))}
      </div>
    );
  }

  if (assets.length === 0) {
    return (
      <div className="flex flex-col items-center justify-center py-16 text-center">
        <div className="h-16 w-16 rounded-full bg-muted flex items-center justify-center mb-4">
          <Image className="h-8 w-8 text-muted-foreground" />
        </div>
        <h3 className="font-semibold text-lg mb-2">No media found</h3>
        <p className="text-sm text-muted-foreground max-w-sm">
          Upload images, videos, or documents to use across your website.
        </p>
      </div>
    );
  }

  if (viewMode === 'list') {
    return (
      <div className={cn('flex flex-col gap-2', className)}>
        <AnimatePresence mode="popLayout">
          {assets.map((asset) => (
            <MediaListItem
              key={asset.id}
              asset={asset}
              isSelected={selectedIds.has(asset.id)}
              onSelect={onSelect}
              onView={onView}
              onEdit={onEdit}
              onDelete={onDelete}
              onInsert={onInsert}
              onCopyUrl={handleCopyUrl}
            />
          ))}
        </AnimatePresence>
      </div>
    );
  }

  return (
    <div className={cn(
      'grid grid-cols-2 sm:grid-cols-3 md:grid-cols-4 lg:grid-cols-6 gap-4',
      className
    )}>
      <AnimatePresence mode="popLayout">
        {assets.map((asset) => (
          <MediaGridItem
            key={asset.id}
            asset={asset}
            isSelected={selectedIds.has(asset.id)}
            onSelect={onSelect}
            onView={onView}
            onEdit={onEdit}
            onDelete={onDelete}
            onInsert={onInsert}
            onCopyUrl={handleCopyUrl}
          />
        ))}
      </AnimatePresence>
    </div>
  );
}

interface MediaGridItemProps {
  asset: MediaAsset;
  isSelected: boolean;
  onSelect?: (id: string) => void;
  onView?: (asset: MediaAsset) => void;
  onEdit?: (asset: MediaAsset) => void;
  onDelete?: (asset: MediaAsset) => void;
  onInsert?: (asset: MediaAsset) => void;
  onCopyUrl: (asset: MediaAsset) => void;
}

function MediaGridItem({
  asset,
  isSelected,
  onSelect,
  onView,
  onEdit,
  onDelete,
  onInsert,
  onCopyUrl,
}: MediaGridItemProps) {
  const [isHovered, setIsHovered] = React.useState(false);
  const isImage = asset.fileType === 'image' || asset.mimeType.startsWith('image/');
  const isVideo = asset.fileType === 'video' || asset.mimeType.startsWith('video/');
  const FileIcon = getFileIcon(asset.fileType, asset.mimeType);
  const thumbnailUrl = asset.thumbnailUrl || (isImage ? asset.url : null);

  return (
    <motion.div
      layout
      initial={{ opacity: 0, scale: 0.9 }}
      animate={{ opacity: 1, scale: 1 }}
      exit={{ opacity: 0, scale: 0.9 }}
      transition={{ duration: 0.2 }}
      className={cn(
        'group relative rounded-lg border bg-card overflow-hidden transition-all',
        isSelected && 'ring-2 ring-primary',
        isHovered && 'shadow-md'
      )}
      onMouseEnter={() => setIsHovered(true)}
      onMouseLeave={() => setIsHovered(false)}
    >
      {/* Thumbnail */}
      <div
        className="relative aspect-square bg-muted cursor-pointer"
        onClick={() => onView?.(asset)}
      >
        {thumbnailUrl ? (
          <img
            src={thumbnailUrl}
            alt={asset.altText || asset.originalName}
            className="w-full h-full object-cover"
          />
        ) : (
          <div className="w-full h-full flex items-center justify-center">
            <FileIcon className="h-12 w-12 text-muted-foreground" />
          </div>
        )}

        {/* Video play indicator */}
        {isVideo && (
          <div className="absolute inset-0 flex items-center justify-center">
            <div className="h-12 w-12 rounded-full bg-black/50 flex items-center justify-center">
              <Video className="h-6 w-6 text-white" />
            </div>
          </div>
        )}

        {/* Selection checkbox */}
        {onSelect && (
          <div
            className={cn(
              'absolute top-2 left-2 transition-opacity',
              isHovered || isSelected ? 'opacity-100' : 'opacity-0'
            )}
            onClick={(e) => {
              e.stopPropagation();
              onSelect(asset.id);
            }}
          >
            <div
              className={cn(
                'h-5 w-5 rounded border-2 flex items-center justify-center transition-colors',
                isSelected
                  ? 'bg-primary border-primary text-primary-foreground'
                  : 'bg-white/80 border-gray-300'
              )}
            >
              {isSelected && <Check className="h-3 w-3" />}
            </div>
          </div>
        )}

        {/* Quick actions */}
        <div
          className={cn(
            'absolute top-2 right-2 transition-opacity',
            isHovered ? 'opacity-100' : 'opacity-0'
          )}
          onClick={(e) => e.stopPropagation()}
        >
          <DropdownMenu>
            <DropdownMenuTrigger asChild>
              <Button variant="secondary" size="icon" className="h-7 w-7">
                <MoreVertical className="h-4 w-4" />
              </Button>
            </DropdownMenuTrigger>
            <DropdownMenuContent align="end">
              <DropdownMenuItem onClick={() => onView?.(asset)}>
                <Eye className="h-4 w-4 mr-2" />
                View Details
              </DropdownMenuItem>
              <DropdownMenuItem onClick={() => onEdit?.(asset)}>
                <Edit className="h-4 w-4 mr-2" />
                Edit
              </DropdownMenuItem>
              <DropdownMenuItem onClick={() => onCopyUrl(asset)}>
                <Copy className="h-4 w-4 mr-2" />
                Copy URL
              </DropdownMenuItem>
              {onInsert && (
                <DropdownMenuItem onClick={() => onInsert(asset)}>
                  <Download className="h-4 w-4 mr-2" />
                  Insert
                </DropdownMenuItem>
              )}
              <DropdownMenuSeparator />
              <DropdownMenuItem
                className="text-destructive focus:text-destructive"
                onClick={() => onDelete?.(asset)}
              >
                <Trash2 className="h-4 w-4 mr-2" />
                Delete
              </DropdownMenuItem>
            </DropdownMenuContent>
          </DropdownMenu>
        </div>
      </div>

      {/* Info */}
      <div className="p-2">
        <p className="text-sm font-medium truncate" title={asset.originalName}>
          {asset.originalName}
        </p>
        <p className="text-xs text-muted-foreground">
          {formatFileSize(asset.fileSize)}
          {asset.width && asset.height && ` - ${asset.width}x${asset.height}`}
        </p>
      </div>
    </motion.div>
  );
}

function MediaListItem({
  asset,
  isSelected,
  onSelect,
  onView,
  onEdit,
  onDelete,
  onInsert,
  onCopyUrl,
}: MediaGridItemProps) {
  const isImage = asset.fileType === 'image' || asset.mimeType.startsWith('image/');
  const FileIcon = getFileIcon(asset.fileType, asset.mimeType);
  const thumbnailUrl = asset.thumbnailUrl || (isImage ? asset.url : null);

  return (
    <motion.div
      layout
      initial={{ opacity: 0, x: -10 }}
      animate={{ opacity: 1, x: 0 }}
      exit={{ opacity: 0, x: 10 }}
      transition={{ duration: 0.2 }}
      className={cn(
        'group flex items-center gap-4 p-3 rounded-lg border bg-card transition-colors hover:bg-muted/50',
        isSelected && 'ring-2 ring-primary'
      )}
    >
      {/* Checkbox */}
      {onSelect && (
        <Checkbox
          checked={isSelected}
          onCheckedChange={() => onSelect(asset.id)}
        />
      )}

      {/* Thumbnail */}
      <div
        className="h-12 w-12 rounded bg-muted flex-shrink-0 overflow-hidden cursor-pointer"
        onClick={() => onView?.(asset)}
      >
        {thumbnailUrl ? (
          <img
            src={thumbnailUrl}
            alt={asset.altText || asset.originalName}
            className="w-full h-full object-cover"
          />
        ) : (
          <div className="w-full h-full flex items-center justify-center">
            <FileIcon className="h-6 w-6 text-muted-foreground" />
          </div>
        )}
      </div>

      {/* Info */}
      <div className="flex-1 min-w-0">
        <p className="text-sm font-medium truncate">{asset.originalName}</p>
        <div className="flex items-center gap-2 text-xs text-muted-foreground">
          <span>{formatFileSize(asset.fileSize)}</span>
          {asset.width && asset.height && (
            <>
              <span>-</span>
              <span>{asset.width}x{asset.height}</span>
            </>
          )}
          <span>-</span>
          <span>{new Date(asset.createdAt).toLocaleDateString()}</span>
        </div>
      </div>

      {/* Usage count */}
      {asset.usageCount > 0 && (
        <span className="text-xs text-muted-foreground bg-muted px-2 py-1 rounded">
          Used in {asset.usageCount} {asset.usageCount === 1 ? 'page' : 'pages'}
        </span>
      )}

      {/* Actions */}
      <div className="flex items-center gap-1 opacity-0 group-hover:opacity-100 transition-opacity">
        <Button variant="ghost" size="icon" className="h-8 w-8" onClick={() => onView?.(asset)}>
          <Eye className="h-4 w-4" />
        </Button>
        <Button variant="ghost" size="icon" className="h-8 w-8" onClick={() => onEdit?.(asset)}>
          <Edit className="h-4 w-4" />
        </Button>
        <Button variant="ghost" size="icon" className="h-8 w-8" onClick={() => onCopyUrl(asset)}>
          <Copy className="h-4 w-4" />
        </Button>
        <Button
          variant="ghost"
          size="icon"
          className="h-8 w-8 text-destructive hover:text-destructive"
          onClick={() => onDelete?.(asset)}
        >
          <Trash2 className="h-4 w-4" />
        </Button>
      </div>
    </motion.div>
  );
}

function MediaItemSkeleton({ viewMode }: { viewMode: 'grid' | 'list' }) {
  if (viewMode === 'list') {
    return (
      <div className="flex items-center gap-4 p-3 rounded-lg border">
        <Skeleton className="h-4 w-4 rounded" />
        <Skeleton className="h-12 w-12 rounded" />
        <div className="flex-1">
          <Skeleton className="h-4 w-32 mb-1" />
          <Skeleton className="h-3 w-24" />
        </div>
      </div>
    );
  }

  return (
    <div className="rounded-lg border overflow-hidden">
      <Skeleton className="aspect-square" />
      <div className="p-2">
        <Skeleton className="h-4 w-full mb-1" />
        <Skeleton className="h-3 w-16" />
      </div>
    </div>
  );
}

export { formatFileSize };
