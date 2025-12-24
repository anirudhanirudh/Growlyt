'use client';

import * as React from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import {
  Upload,
  X,
  Cloud,
  CheckCircle2,
  AlertCircle,
  Loader2,
  Image,
  Video,
  FileText,
  File,
} from 'lucide-react';
import {
  Dialog,
  DialogContent,
  DialogHeader,
  DialogTitle,
} from '@/components/ui/dialog';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Progress } from '@/components/ui/progress';
import { cn } from '@/lib/utils';
import { formatFileSize } from './MediaGrid';

interface UploadModalProps {
  isOpen: boolean;
  onClose: () => void;
  onUpload: (files: FileUploadItem[]) => Promise<void>;
  websiteId?: string;
  folder?: string;
  accept?: string;
  maxSize?: number;
  maxFiles?: number;
}

interface FileUploadItem {
  id: string;
  file: File;
  status: 'pending' | 'uploading' | 'success' | 'error';
  progress: number;
  altText?: string;
  error?: string;
}

function getFileIcon(mimeType: string) {
  if (mimeType.startsWith('image/')) return Image;
  if (mimeType.startsWith('video/')) return Video;
  if (mimeType.includes('pdf') || mimeType.includes('document')) return FileText;
  return File;
}

export function UploadModal({
  isOpen,
  onClose,
  onUpload,
  websiteId,
  folder,
  accept = 'image/*,video/*,application/pdf',
  maxSize = 10 * 1024 * 1024, // 10MB default for images
  maxFiles = 20,
}: UploadModalProps) {
  const [files, setFiles] = React.useState<FileUploadItem[]>([]);
  const [isDragging, setIsDragging] = React.useState(false);
  const [isUploading, setIsUploading] = React.useState(false);
  const fileInputRef = React.useRef<HTMLInputElement>(null);

  const handleDragOver = (e: React.DragEvent) => {
    e.preventDefault();
    setIsDragging(true);
  };

  const handleDragLeave = (e: React.DragEvent) => {
    e.preventDefault();
    setIsDragging(false);
  };

  const handleDrop = (e: React.DragEvent) => {
    e.preventDefault();
    setIsDragging(false);

    const droppedFiles = Array.from(e.dataTransfer.files);
    addFiles(droppedFiles);
  };

  const handleFileSelect = (e: React.ChangeEvent<HTMLInputElement>) => {
    const selectedFiles = Array.from(e.target.files || []);
    addFiles(selectedFiles);
  };

  const addFiles = (newFiles: File[]) => {
    const validFiles = newFiles.filter((file) => {
      // Check file size based on type
      const sizeLimit = file.type.startsWith('video/') ? 100 * 1024 * 1024 : maxSize;
      if (file.size > sizeLimit) {
        return false;
      }
      return true;
    });

    const fileItems: FileUploadItem[] = validFiles.slice(0, maxFiles - files.length).map((file) => ({
      id: `${file.name}-${Date.now()}-${Math.random().toString(36).substr(2, 9)}`,
      file,
      status: 'pending',
      progress: 0,
      altText: '',
    }));

    setFiles((prev) => [...prev, ...fileItems]);
  };

  const removeFile = (id: string) => {
    setFiles((prev) => prev.filter((f) => f.id !== id));
  };

  const updateFileAltText = (id: string, altText: string) => {
    setFiles((prev) =>
      prev.map((f) => (f.id === id ? { ...f, altText } : f))
    );
  };

  const handleUpload = async () => {
    if (files.length === 0 || isUploading) return;

    setIsUploading(true);

    // Update all pending files to uploading
    setFiles((prev) =>
      prev.map((f) => (f.status === 'pending' ? { ...f, status: 'uploading' } : f))
    );

    try {
      await onUpload(files);

      // Mark all as success
      setFiles((prev) =>
        prev.map((f) => ({ ...f, status: 'success', progress: 100 }))
      );

      // Auto-close after success
      setTimeout(() => {
        onClose();
        setFiles([]);
      }, 1500);
    } catch (error) {
      // Mark as error
      setFiles((prev) =>
        prev.map((f) => ({
          ...f,
          status: 'error',
          error: 'Upload failed',
        }))
      );
    } finally {
      setIsUploading(false);
    }
  };

  const handleClose = () => {
    if (!isUploading) {
      setFiles([]);
      onClose();
    }
  };

  const pendingCount = files.filter((f) => f.status === 'pending').length;
  const uploadingCount = files.filter((f) => f.status === 'uploading').length;
  const successCount = files.filter((f) => f.status === 'success').length;

  return (
    <Dialog open={isOpen} onOpenChange={handleClose}>
      <DialogContent className="max-w-2xl max-h-[90vh] flex flex-col">
        <DialogHeader>
          <DialogTitle>Upload Media</DialogTitle>
        </DialogHeader>

        <div className="flex-1 overflow-auto">
          {/* Drop zone */}
          <div
            className={cn(
              'relative border-2 border-dashed rounded-lg p-8 transition-colors mb-4',
              isDragging
                ? 'border-primary bg-primary/5'
                : 'border-muted-foreground/25 hover:border-muted-foreground/50'
            )}
            onDragOver={handleDragOver}
            onDragLeave={handleDragLeave}
            onDrop={handleDrop}
            onClick={() => fileInputRef.current?.click()}
          >
            <input
              ref={fileInputRef}
              type="file"
              multiple
              accept={accept}
              className="hidden"
              onChange={handleFileSelect}
            />

            <div className="flex flex-col items-center justify-center text-center">
              <motion.div
                animate={{
                  scale: isDragging ? 1.1 : 1,
                  y: isDragging ? -5 : 0,
                }}
              >
                <Cloud className="h-12 w-12 text-muted-foreground mb-4" />
              </motion.div>
              <p className="text-lg font-medium mb-1">
                {isDragging ? 'Drop files here' : 'Drag and drop files here'}
              </p>
              <p className="text-sm text-muted-foreground mb-4">
                or click to browse
              </p>
              <div className="flex items-center gap-4 text-xs text-muted-foreground">
                <span>Max file size: 10MB (images), 100MB (videos)</span>
                <span>-</span>
                <span>Up to {maxFiles} files</span>
              </div>
            </div>
          </div>

          {/* File list */}
          {files.length > 0 && (
            <div className="space-y-2">
              <div className="flex items-center justify-between mb-2">
                <span className="text-sm font-medium">
                  {files.length} {files.length === 1 ? 'file' : 'files'} selected
                </span>
                {successCount > 0 && (
                  <span className="text-sm text-green-600">
                    {successCount} uploaded
                  </span>
                )}
              </div>

              <AnimatePresence mode="popLayout">
                {files.map((fileItem) => (
                  <FileUploadRow
                    key={fileItem.id}
                    fileItem={fileItem}
                    onRemove={() => removeFile(fileItem.id)}
                    onAltTextChange={(text) => updateFileAltText(fileItem.id, text)}
                    disabled={isUploading || fileItem.status === 'success'}
                  />
                ))}
              </AnimatePresence>
            </div>
          )}
        </div>

        {/* Footer */}
        <div className="flex items-center justify-between pt-4 border-t">
          <Button variant="outline" onClick={handleClose} disabled={isUploading}>
            Cancel
          </Button>
          <Button
            onClick={handleUpload}
            disabled={pendingCount === 0 || isUploading}
          >
            {isUploading ? (
              <>
                <Loader2 className="h-4 w-4 mr-2 animate-spin" />
                Uploading...
              </>
            ) : (
              <>
                <Upload className="h-4 w-4 mr-2" />
                Upload {pendingCount > 0 && `(${pendingCount})`}
              </>
            )}
          </Button>
        </div>
      </DialogContent>
    </Dialog>
  );
}

interface FileUploadRowProps {
  fileItem: FileUploadItem;
  onRemove: () => void;
  onAltTextChange: (text: string) => void;
  disabled?: boolean;
}

function FileUploadRow({
  fileItem,
  onRemove,
  onAltTextChange,
  disabled,
}: FileUploadRowProps) {
  const { file, status, progress, error, altText } = fileItem;
  const FileIcon = getFileIcon(file.type);
  const isImage = file.type.startsWith('image/');

  // Create preview for images
  const [preview, setPreview] = React.useState<string | null>(null);
  React.useEffect(() => {
    if (isImage) {
      const url = URL.createObjectURL(file);
      setPreview(url);
      return () => URL.revokeObjectURL(url);
    }
  }, [file, isImage]);

  return (
    <motion.div
      layout
      initial={{ opacity: 0, y: -10 }}
      animate={{ opacity: 1, y: 0 }}
      exit={{ opacity: 0, x: -20 }}
      className={cn(
        'flex items-start gap-3 p-3 rounded-lg border bg-card',
        status === 'error' && 'border-destructive/50 bg-destructive/5',
        status === 'success' && 'border-green-500/50 bg-green-500/5'
      )}
    >
      {/* Preview */}
      <div className="h-12 w-12 rounded bg-muted flex-shrink-0 overflow-hidden">
        {preview ? (
          <img src={preview} alt="" className="w-full h-full object-cover" />
        ) : (
          <div className="w-full h-full flex items-center justify-center">
            <FileIcon className="h-6 w-6 text-muted-foreground" />
          </div>
        )}
      </div>

      {/* Info */}
      <div className="flex-1 min-w-0">
        <div className="flex items-center gap-2 mb-1">
          <p className="text-sm font-medium truncate">{file.name}</p>
          <span className="text-xs text-muted-foreground flex-shrink-0">
            {formatFileSize(file.size)}
          </span>
        </div>

        {/* Alt text for images */}
        {isImage && status === 'pending' && (
          <div className="mt-2">
            <Input
              placeholder="Alt text (recommended for accessibility)"
              value={altText || ''}
              onChange={(e) => onAltTextChange(e.target.value)}
              disabled={disabled}
              className="h-8 text-sm"
            />
          </div>
        )}

        {/* Progress */}
        {status === 'uploading' && (
          <div className="mt-2">
            <Progress value={progress} className="h-1" />
          </div>
        )}

        {/* Error */}
        {status === 'error' && error && (
          <p className="text-xs text-destructive mt-1">{error}</p>
        )}
      </div>

      {/* Status icon or remove button */}
      <div className="flex-shrink-0">
        {status === 'success' ? (
          <CheckCircle2 className="h-5 w-5 text-green-600" />
        ) : status === 'error' ? (
          <AlertCircle className="h-5 w-5 text-destructive" />
        ) : status === 'uploading' ? (
          <Loader2 className="h-5 w-5 animate-spin text-primary" />
        ) : (
          <Button
            variant="ghost"
            size="icon"
            className="h-7 w-7"
            onClick={onRemove}
            disabled={disabled}
          >
            <X className="h-4 w-4" />
          </Button>
        )}
      </div>
    </motion.div>
  );
}

export type { FileUploadItem };
