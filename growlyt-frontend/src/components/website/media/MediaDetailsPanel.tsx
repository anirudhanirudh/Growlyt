'use client';

import * as React from 'react';
import { motion } from 'framer-motion';
import {
  X,
  Image,
  Video,
  FileText,
  File,
  Copy,
  Trash2,
  Calendar,
  HardDrive,
  Maximize2,
  Link as LinkIcon,
  Tag,
  Check,
  Loader2,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Textarea } from '@/components/ui/textarea';
import { Badge } from '@/components/ui/badge';
import { Separator } from '@/components/ui/separator';
import {
  AlertDialog,
  AlertDialogAction,
  AlertDialogCancel,
  AlertDialogContent,
  AlertDialogDescription,
  AlertDialogFooter,
  AlertDialogHeader,
  AlertDialogTitle,
  AlertDialogTrigger,
} from '@/components/ui/alert-dialog';
import type { MediaAsset } from '@/types/models';
import { cn } from '@/lib/utils';
import { toast } from 'sonner';
import { formatFileSize } from './MediaGrid';

interface MediaDetailsPanelProps {
  asset: MediaAsset | null;
  isOpen: boolean;
  onClose: () => void;
  onUpdate: (data: { altText?: string; tags?: string[] }) => Promise<void>;
  onDelete: (asset: MediaAsset) => Promise<void>;
  onInsert?: (asset: MediaAsset) => void;
  isUpdating?: boolean;
  isDeleting?: boolean;
}

function getFileIcon(fileType: string, mimeType: string) {
  if (fileType === 'image' || mimeType.startsWith('image/')) return Image;
  if (fileType === 'video' || mimeType.startsWith('video/')) return Video;
  if (fileType === 'document' || mimeType.includes('pdf')) return FileText;
  return File;
}

export function MediaDetailsPanel({
  asset,
  isOpen,
  onClose,
  onUpdate,
  onDelete,
  onInsert,
  isUpdating = false,
  isDeleting = false,
}: MediaDetailsPanelProps) {
  const [altText, setAltText] = React.useState('');
  const [tagInput, setTagInput] = React.useState('');
  const [tags, setTags] = React.useState<string[]>([]);
  const [hasChanges, setHasChanges] = React.useState(false);
  const [showDeleteDialog, setShowDeleteDialog] = React.useState(false);

  // Reset state when asset changes
  React.useEffect(() => {
    if (asset) {
      setAltText(asset.altText || '');
      setTags(asset.tags || []);
      setHasChanges(false);
    }
  }, [asset?.id]);

  if (!asset || !isOpen) {
    return null;
  }

  const isImage = asset.fileType === 'image' || asset.mimeType.startsWith('image/');
  const isVideo = asset.fileType === 'video' || asset.mimeType.startsWith('video/');
  const FileIcon = getFileIcon(asset.fileType, asset.mimeType);
  const previewUrl = asset.url || asset.cdnUrl || asset.storageUrl;
  const cdnUrl = asset.cdnUrl || asset.url || asset.storageUrl;

  const handleCopyUrl = () => {
    navigator.clipboard.writeText(cdnUrl);
    toast.success('URL copied to clipboard');
  };

  const handleAltTextChange = (value: string) => {
    setAltText(value);
    setHasChanges(value !== (asset.altText || '') || JSON.stringify(tags) !== JSON.stringify(asset.tags || []));
  };

  const handleAddTag = () => {
    const trimmedTag = tagInput.trim().toLowerCase();
    if (trimmedTag && !tags.includes(trimmedTag)) {
      const newTags = [...tags, trimmedTag];
      setTags(newTags);
      setTagInput('');
      setHasChanges(altText !== (asset.altText || '') || JSON.stringify(newTags) !== JSON.stringify(asset.tags || []));
    }
  };

  const handleRemoveTag = (tagToRemove: string) => {
    const newTags = tags.filter((t) => t !== tagToRemove);
    setTags(newTags);
    setHasChanges(altText !== (asset.altText || '') || JSON.stringify(newTags) !== JSON.stringify(asset.tags || []));
  };

  const handleSave = async () => {
    await onUpdate({ altText, tags });
    setHasChanges(false);
  };

  const handleDelete = async () => {
    await onDelete(asset);
    setShowDeleteDialog(false);
    onClose();
  };

  return (
    <motion.div
      initial={{ x: '100%' }}
      animate={{ x: 0 }}
      exit={{ x: '100%' }}
      transition={{ type: 'spring', damping: 25, stiffness: 200 }}
      className="fixed inset-y-0 right-0 w-96 bg-background border-l shadow-xl z-50 flex flex-col"
    >
      {/* Header */}
      <div className="flex items-center justify-between px-4 py-3 border-b">
        <h3 className="font-semibold">Media Details</h3>
        <Button variant="ghost" size="icon" onClick={onClose}>
          <X className="h-4 w-4" />
        </Button>
      </div>

      {/* Content */}
      <div className="flex-1 overflow-auto p-4 space-y-6">
        {/* Preview */}
        <div className="aspect-video rounded-lg bg-muted overflow-hidden">
          {isImage && previewUrl ? (
            <img
              src={previewUrl}
              alt={asset.altText || asset.originalName}
              className="w-full h-full object-contain"
            />
          ) : isVideo && previewUrl ? (
            <video
              src={previewUrl}
              controls
              className="w-full h-full object-contain"
            />
          ) : (
            <div className="w-full h-full flex items-center justify-center">
              <FileIcon className="h-16 w-16 text-muted-foreground" />
            </div>
          )}
        </div>

        {/* File info */}
        <div className="space-y-3">
          <div>
            <Label className="text-xs text-muted-foreground">Filename</Label>
            <p className="text-sm font-medium break-all">{asset.originalName}</p>
          </div>

          <div className="grid grid-cols-2 gap-4">
            <div>
              <Label className="text-xs text-muted-foreground flex items-center gap-1">
                <HardDrive className="h-3 w-3" />
                Size
              </Label>
              <p className="text-sm">{formatFileSize(asset.fileSize)}</p>
            </div>
            {asset.width && asset.height && (
              <div>
                <Label className="text-xs text-muted-foreground flex items-center gap-1">
                  <Maximize2 className="h-3 w-3" />
                  Dimensions
                </Label>
                <p className="text-sm">{asset.width} x {asset.height}</p>
              </div>
            )}
          </div>

          <div>
            <Label className="text-xs text-muted-foreground flex items-center gap-1">
              <Calendar className="h-3 w-3" />
              Uploaded
            </Label>
            <p className="text-sm">
              {new Date(asset.createdAt).toLocaleDateString('en-US', {
                year: 'numeric',
                month: 'long',
                day: 'numeric',
              })}
            </p>
          </div>

          {asset.usageCount > 0 && (
            <div>
              <Label className="text-xs text-muted-foreground">Usage</Label>
              <p className="text-sm">
                Used in {asset.usageCount} {asset.usageCount === 1 ? 'page' : 'pages'}
              </p>
            </div>
          )}
        </div>

        <Separator />

        {/* URL */}
        <div className="space-y-2">
          <Label className="text-xs text-muted-foreground flex items-center gap-1">
            <LinkIcon className="h-3 w-3" />
            CDN URL
          </Label>
          <div className="flex items-center gap-2">
            <Input
              value={cdnUrl}
              readOnly
              className="text-xs font-mono"
            />
            <Button variant="outline" size="icon" onClick={handleCopyUrl}>
              <Copy className="h-4 w-4" />
            </Button>
          </div>
        </div>

        <Separator />

        {/* Alt text */}
        {isImage && (
          <div className="space-y-2">
            <Label htmlFor="altText">Alt Text</Label>
            <Textarea
              id="altText"
              value={altText}
              onChange={(e) => handleAltTextChange(e.target.value)}
              placeholder="Describe this image for accessibility"
              rows={3}
            />
            <p className="text-xs text-muted-foreground">
              Alt text helps screen readers describe images to users with visual impairments.
            </p>
          </div>
        )}

        {/* Tags */}
        <div className="space-y-2">
          <Label className="flex items-center gap-1">
            <Tag className="h-3 w-3" />
            Tags
          </Label>
          <div className="flex flex-wrap gap-2 mb-2">
            {tags.map((tag) => (
              <Badge
                key={tag}
                variant="secondary"
                className="cursor-pointer hover:bg-destructive hover:text-destructive-foreground"
                onClick={() => handleRemoveTag(tag)}
              >
                {tag}
                <X className="h-3 w-3 ml-1" />
              </Badge>
            ))}
          </div>
          <div className="flex items-center gap-2">
            <Input
              value={tagInput}
              onChange={(e) => setTagInput(e.target.value)}
              placeholder="Add a tag"
              onKeyDown={(e) => {
                if (e.key === 'Enter') {
                  e.preventDefault();
                  handleAddTag();
                }
              }}
            />
            <Button variant="outline" size="sm" onClick={handleAddTag}>
              Add
            </Button>
          </div>
        </div>
      </div>

      {/* Footer */}
      <div className="border-t p-4 space-y-2">
        {/* Save button */}
        {hasChanges && (
          <Button
            className="w-full"
            onClick={handleSave}
            disabled={isUpdating}
          >
            {isUpdating ? (
              <>
                <Loader2 className="h-4 w-4 mr-2 animate-spin" />
                Saving...
              </>
            ) : (
              <>
                <Check className="h-4 w-4 mr-2" />
                Save Changes
              </>
            )}
          </Button>
        )}

        {/* Insert button */}
        {onInsert && (
          <Button
            variant="outline"
            className="w-full"
            onClick={() => onInsert(asset)}
          >
            Insert into Editor
          </Button>
        )}

        {/* Delete button */}
        <AlertDialog open={showDeleteDialog} onOpenChange={setShowDeleteDialog}>
          <AlertDialogTrigger asChild>
            <Button variant="ghost" className="w-full text-destructive hover:text-destructive hover:bg-destructive/10">
              <Trash2 className="h-4 w-4 mr-2" />
              Delete Media
            </Button>
          </AlertDialogTrigger>
          <AlertDialogContent>
            <AlertDialogHeader>
              <AlertDialogTitle>Delete Media Asset</AlertDialogTitle>
              <AlertDialogDescription>
                {asset.usageCount > 0 ? (
                  <>
                    <span className="text-destructive font-medium">Warning: </span>
                    This media is used in {asset.usageCount} {asset.usageCount === 1 ? 'page' : 'pages'}.
                    Deleting it will break those references.
                  </>
                ) : (
                  'Are you sure you want to delete this media? This action cannot be undone.'
                )}
              </AlertDialogDescription>
            </AlertDialogHeader>
            <AlertDialogFooter>
              <AlertDialogCancel>Cancel</AlertDialogCancel>
              <AlertDialogAction
                onClick={handleDelete}
                className="bg-destructive text-destructive-foreground hover:bg-destructive/90"
                disabled={isDeleting}
              >
                {isDeleting ? (
                  <>
                    <Loader2 className="h-4 w-4 mr-2 animate-spin" />
                    Deleting...
                  </>
                ) : (
                  'Delete'
                )}
              </AlertDialogAction>
            </AlertDialogFooter>
          </AlertDialogContent>
        </AlertDialog>
      </div>
    </motion.div>
  );
}
