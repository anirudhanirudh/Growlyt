'use client';

import * as React from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { Loader2, AlertCircle, RefreshCcw } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Skeleton } from '@/components/ui/skeleton';
import type { DeviceType, DeviceConfig } from './DeviceSwitcher';
import { deviceConfigs } from './DeviceSwitcher';
import { cn } from '@/lib/utils';

interface PreviewFrameProps {
  url: string;
  device: DeviceType;
  className?: string;
}

export function PreviewFrame({
  url,
  device,
  className,
}: PreviewFrameProps) {
  const [isLoading, setIsLoading] = React.useState(true);
  const [hasError, setHasError] = React.useState(false);
  const [iframeKey, setIframeKey] = React.useState(0);
  const iframeRef = React.useRef<HTMLIFrameElement>(null);

  const config = deviceConfigs[device];

  React.useEffect(() => {
    setIsLoading(true);
    setHasError(false);
  }, [url, device]);

  const handleLoad = () => {
    setIsLoading(false);
    setHasError(false);
  };

  const handleError = () => {
    setIsLoading(false);
    setHasError(true);
  };

  const handleRefresh = () => {
    setIsLoading(true);
    setHasError(false);
    setIframeKey((prev) => prev + 1);
  };

  // Calculate scale to fit the preview within the container
  const containerRef = React.useRef<HTMLDivElement>(null);
  const [scale, setScale] = React.useState(1);

  React.useEffect(() => {
    const calculateScale = () => {
      if (!containerRef.current) return;

      const containerWidth = containerRef.current.clientWidth - 48; // padding
      const containerHeight = containerRef.current.clientHeight - 48;

      const scaleX = containerWidth / config.width;
      const scaleY = containerHeight / config.height;
      const newScale = Math.min(scaleX, scaleY, 1); // Don't scale up, only down

      setScale(newScale);
    };

    calculateScale();
    window.addEventListener('resize', calculateScale);
    return () => window.removeEventListener('resize', calculateScale);
  }, [config.width, config.height]);

  return (
    <div
      ref={containerRef}
      className={cn(
        'flex items-center justify-center bg-muted/30 overflow-hidden p-6',
        className
      )}
    >
      <motion.div
        layout
        transition={{ type: 'spring', damping: 25, stiffness: 200 }}
        className="relative"
        style={{
          width: config.width * scale,
          height: config.height * scale,
        }}
      >
        {/* Device frame */}
        <div
          className={cn(
            'relative bg-white rounded-lg shadow-2xl overflow-hidden border-4 border-gray-800',
            device === 'mobile' && 'rounded-3xl border-8',
            device === 'tablet' && 'rounded-2xl border-6'
          )}
          style={{
            width: '100%',
            height: '100%',
          }}
        >
          {/* Device notch for mobile */}
          {device === 'mobile' && (
            <div className="absolute top-0 left-1/2 -translate-x-1/2 w-1/3 h-6 bg-gray-800 rounded-b-xl z-10" />
          )}

          {/* Loading state */}
          <AnimatePresence>
            {isLoading && (
              <motion.div
                initial={{ opacity: 0 }}
                animate={{ opacity: 1 }}
                exit={{ opacity: 0 }}
                className="absolute inset-0 flex flex-col items-center justify-center bg-muted z-20"
              >
                <Loader2 className="h-8 w-8 animate-spin text-primary mb-2" />
                <p className="text-sm text-muted-foreground">Loading preview...</p>
              </motion.div>
            )}
          </AnimatePresence>

          {/* Error state */}
          <AnimatePresence>
            {hasError && !isLoading && (
              <motion.div
                initial={{ opacity: 0 }}
                animate={{ opacity: 1 }}
                exit={{ opacity: 0 }}
                className="absolute inset-0 flex flex-col items-center justify-center bg-muted z-20"
              >
                <AlertCircle className="h-8 w-8 text-destructive mb-2" />
                <p className="text-sm text-muted-foreground mb-4">
                  Failed to load preview
                </p>
                <Button size="sm" variant="outline" onClick={handleRefresh}>
                  <RefreshCcw className="h-4 w-4 mr-2" />
                  Retry
                </Button>
              </motion.div>
            )}
          </AnimatePresence>

          {/* Iframe */}
          <iframe
            key={iframeKey}
            ref={iframeRef}
            src={url}
            title="Website Preview"
            className={cn(
              'w-full h-full border-none bg-white',
              (isLoading || hasError) && 'invisible'
            )}
            style={{
              transform: `scale(${1})`,
              transformOrigin: 'top left',
              pointerEvents: device === 'desktop' ? 'auto' : 'none', // Disable interactions on mobile/tablet
            }}
            onLoad={handleLoad}
            onError={handleError}
            sandbox="allow-scripts allow-same-origin allow-forms"
          />
        </div>

        {/* Device size indicator */}
        <div className="absolute -bottom-8 left-1/2 -translate-x-1/2 text-xs text-muted-foreground whitespace-nowrap">
          {config.width} x {config.height}
        </div>
      </motion.div>
    </div>
  );
}

export function PreviewFrameSkeleton() {
  return (
    <div className="flex items-center justify-center bg-muted/30 h-full p-6">
      <Skeleton className="w-full max-w-4xl aspect-video rounded-lg" />
    </div>
  );
}
