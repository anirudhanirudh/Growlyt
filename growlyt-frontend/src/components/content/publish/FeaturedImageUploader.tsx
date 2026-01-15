'use client';

import * as React from 'react';
import { ImagePlus, X, Link as LinkIcon, Loader2 } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { cn } from '@/lib/utils';

interface FeaturedImageUploaderProps {
  imageUrl: string | undefined;
  onChange: (url: string | undefined) => void;
  disabled?: boolean;
}

export function FeaturedImageUploader({
  imageUrl,
  onChange,
  disabled = false,
}: FeaturedImageUploaderProps) {
  const [urlInput, setUrlInput] = React.useState('');
  const [isValidating, setIsValidating] = React.useState(false);
  const [error, setError] = React.useState<string | null>(null);

  // Validate image URL by trying to load it
  const validateAndSetUrl = async () => {
    const url = urlInput.trim();
    if (!url) {
      setError('Please enter a URL');
      return;
    }

    // Basic URL validation
    try {
      new URL(url);
    } catch {
      setError('Invalid URL format');
      return;
    }

    setIsValidating(true);
    setError(null);

    try {
      // Try to load the image to validate it
      await new Promise<void>((resolve, reject) => {
        const img = new Image();
        img.onload = () => resolve();
        img.onerror = () => reject(new Error('Failed to load image'));
        img.src = url;
      });

      onChange(url);
      setUrlInput('');
    } catch {
      setError('Could not load image from URL');
    } finally {
      setIsValidating(false);
    }
  };

  // Handle file upload (for future implementation)
  const handleFileUpload = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (file) {
      // For now, create a local preview URL
      // In production, this would upload to a media server
      const localUrl = URL.createObjectURL(file);
      onChange(localUrl);
    }
  };

  // Remove current image
  const removeImage = () => {
    onChange(undefined);
    setUrlInput('');
  };

  return (
    <div className="space-y-3">
      {/* Current image preview */}
      {imageUrl ? (
        <div className="relative group">
          <div className="aspect-video rounded-lg border overflow-hidden bg-muted">
            <img
              src={imageUrl}
              alt="Featured image preview"
              className="w-full h-full object-cover"
              onError={(e) => {
                (e.target as HTMLImageElement).src = '/placeholder-image.png';
              }}
            />
          </div>
          {!disabled && (
            <Button
              variant="destructive"
              size="icon"
              className="absolute top-2 right-2 opacity-0 group-hover:opacity-100 transition-opacity"
              onClick={removeImage}
            >
              <X className="h-4 w-4" />
            </Button>
          )}
          <p className="text-xs text-muted-foreground mt-1 truncate">
            {imageUrl}
          </p>
        </div>
      ) : (
        <Tabs defaultValue="url" className="w-full">
          <TabsList className="grid w-full grid-cols-2">
            <TabsTrigger value="url" disabled={disabled}>
              <LinkIcon className="h-4 w-4 mr-2" />
              URL
            </TabsTrigger>
            <TabsTrigger value="upload" disabled={disabled}>
              <ImagePlus className="h-4 w-4 mr-2" />
              Upload
            </TabsTrigger>
          </TabsList>

          <TabsContent value="url" className="space-y-2">
            <div className="flex gap-2">
              <Input
                placeholder="Enter image URL..."
                value={urlInput}
                onChange={(e) => {
                  setUrlInput(e.target.value);
                  setError(null);
                }}
                onKeyDown={(e) => {
                  if (e.key === 'Enter') {
                    e.preventDefault();
                    validateAndSetUrl();
                  }
                }}
                disabled={disabled || isValidating}
                className={cn(error && 'border-destructive')}
              />
              <Button
                onClick={validateAndSetUrl}
                disabled={disabled || isValidating || !urlInput.trim()}
              >
                {isValidating ? (
                  <Loader2 className="h-4 w-4 animate-spin" />
                ) : (
                  'Add'
                )}
              </Button>
            </div>
            {error && <p className="text-xs text-destructive">{error}</p>}
            <p className="text-xs text-muted-foreground">
              Enter the URL of an image. Supports JPG, PNG, GIF, WebP.
            </p>
          </TabsContent>

          <TabsContent value="upload" className="space-y-2">
            <div
              className={cn(
                'border-2 border-dashed rounded-lg p-6 text-center',
                disabled ? 'opacity-50 cursor-not-allowed' : 'cursor-pointer hover:border-primary'
              )}
            >
              <Label
                htmlFor="featured-image-upload"
                className={cn(
                  'flex flex-col items-center gap-2',
                  disabled ? 'cursor-not-allowed' : 'cursor-pointer'
                )}
              >
                <ImagePlus className="h-8 w-8 text-muted-foreground" />
                <span className="text-sm text-muted-foreground">
                  Click to upload or drag and drop
                </span>
                <span className="text-xs text-muted-foreground">
                  PNG, JPG, GIF up to 10MB
                </span>
              </Label>
              <Input
                id="featured-image-upload"
                type="file"
                accept="image/*"
                onChange={handleFileUpload}
                disabled={disabled}
                className="hidden"
              />
            </div>
          </TabsContent>
        </Tabs>
      )}
    </div>
  );
}

export default FeaturedImageUploader;
