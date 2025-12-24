'use client';

import * as React from 'react';
import { motion } from 'framer-motion';
import { Monitor, Tablet, Smartphone, RefreshCcw } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Skeleton } from '@/components/ui/skeleton';
import type { WebsiteThemeCustomization as WebsiteTheme } from '@/types/models';
import { cn } from '@/lib/utils';

interface ThemePreviewProps {
  theme: Partial<WebsiteTheme>;
  websiteId?: string;
  className?: string;
}

type ViewportMode = 'desktop' | 'tablet' | 'mobile';

const viewportWidths: Record<ViewportMode, string> = {
  desktop: '100%',
  tablet: '768px',
  mobile: '375px',
};

export function ThemePreview({
  theme,
  websiteId,
  className,
}: ThemePreviewProps) {
  const [viewportMode, setViewportMode] = React.useState<ViewportMode>('desktop');
  const [isRefreshing, setIsRefreshing] = React.useState(false);

  const handleRefresh = () => {
    setIsRefreshing(true);
    setTimeout(() => setIsRefreshing(false), 500);
  };

  // Generate CSS custom properties from theme
  const themeStyles = React.useMemo(() => {
    const colors = (theme.colors || {}) as Record<string, string>;
    const typography = (theme.typography || {}) as Record<string, unknown>;

    return {
      '--color-primary': colors.primary || '#0ea5e9',
      '--color-secondary': colors.secondary || '#64748b',
      '--color-accent': colors.accent || '#f59e0b',
      '--color-background': colors.background || '#ffffff',
      '--color-text': colors.text || '#1e293b',
      '--color-text-muted': colors.textMuted || '#64748b',
      '--font-heading': (typography.headingFont as string) || 'Plus Jakarta Sans',
      '--font-body': (typography.bodyFont as string) || 'Inter',
      '--font-size-base': `${(typography.baseFontSize as number) || 16}px`,
    } as React.CSSProperties;
  }, [theme]);

  return (
    <div className={cn('flex flex-col h-full', className)}>
      {/* Preview Header */}
      <div className="flex items-center justify-between px-4 py-2 border-b bg-muted/30">
        <span className="text-sm font-medium">Live Preview</span>

        <div className="flex items-center gap-2">
          {/* Viewport Toggle */}
          <div className="flex items-center rounded-md border p-1">
            <Button
              variant={viewportMode === 'desktop' ? 'secondary' : 'ghost'}
              size="icon"
              className="h-6 w-6"
              onClick={() => setViewportMode('desktop')}
            >
              <Monitor className="h-3 w-3" />
            </Button>
            <Button
              variant={viewportMode === 'tablet' ? 'secondary' : 'ghost'}
              size="icon"
              className="h-6 w-6"
              onClick={() => setViewportMode('tablet')}
            >
              <Tablet className="h-3 w-3" />
            </Button>
            <Button
              variant={viewportMode === 'mobile' ? 'secondary' : 'ghost'}
              size="icon"
              className="h-6 w-6"
              onClick={() => setViewportMode('mobile')}
            >
              <Smartphone className="h-3 w-3" />
            </Button>
          </div>

          <Button
            variant="ghost"
            size="icon"
            className="h-7 w-7"
            onClick={handleRefresh}
          >
            <RefreshCcw className={cn('h-4 w-4', isRefreshing && 'animate-spin')} />
          </Button>
        </div>
      </div>

      {/* Preview Content */}
      <div className="flex-1 overflow-auto p-4 bg-muted/10">
        <motion.div
          className="mx-auto border rounded-lg shadow-sm overflow-hidden bg-white transition-all duration-300"
          style={{
            width: viewportWidths[viewportMode],
            maxWidth: '100%',
            ...themeStyles,
          }}
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: isRefreshing ? 0.5 : 1, y: 0 }}
        >
          {/* Mock Website Preview */}
          <PreviewContent theme={theme} />
        </motion.div>
      </div>
    </div>
  );
}

interface PreviewContentProps {
  theme: Partial<WebsiteTheme>;
}

function PreviewContent({ theme }: PreviewContentProps) {
  const colors = (theme.colors || {}) as Record<string, string>;
  const typography = (theme.typography || {}) as Record<string, unknown>;
  const headingFont = ((typography.headingFont as string) || 'Plus Jakarta Sans');
  const bodyFont = ((typography.bodyFont as string) || 'Inter');

  return (
    <div
      style={{
        fontFamily: bodyFont,
        backgroundColor: colors.background || '#ffffff',
        color: colors.text || '#1e293b',
      }}
    >
      {/* Header */}
      <header
        className="px-6 py-4 border-b flex items-center justify-between"
        style={{
          borderColor: `${colors.text || '#1e293b'}20`,
        }}
      >
        <div className="flex items-center gap-2">
          <div
            className="h-8 w-8 rounded"
            style={{ backgroundColor: colors.primary || '#0ea5e9' }}
          />
          <span
            className="font-bold text-lg"
            style={{ fontFamily: headingFont }}
          >
            Your Brand
          </span>
        </div>
        <nav className="flex items-center gap-6 text-sm">
          <a href="#" className="hover:opacity-70">Home</a>
          <a href="#" className="hover:opacity-70">About</a>
          <a href="#" className="hover:opacity-70">Services</a>
          <a href="#" className="hover:opacity-70">Contact</a>
        </nav>
      </header>

      {/* Hero Section */}
      <section
        className="px-6 py-16 text-center"
        style={{ backgroundColor: colors.primary || '#0ea5e9' }}
      >
        <h1
          className="text-4xl font-bold mb-4"
          style={{
            fontFamily: headingFont,
            color: '#ffffff',
          }}
        >
          Welcome to Our Platform
        </h1>
        <p
          className="text-lg mb-8 opacity-90 max-w-2xl mx-auto"
          style={{ color: '#ffffff' }}
        >
          The best solution for your business needs. Get started today and see the difference.
        </p>
        <div className="flex items-center justify-center gap-4">
          <button
            className="px-6 py-2 rounded-lg font-medium transition-transform hover:scale-105"
            style={{
              backgroundColor: '#ffffff',
              color: colors.primary || '#0ea5e9',
            }}
          >
            Get Started
          </button>
          <button
            className="px-6 py-2 rounded-lg font-medium border-2 transition-transform hover:scale-105"
            style={{
              borderColor: '#ffffff',
              color: '#ffffff',
              backgroundColor: 'transparent',
            }}
          >
            Learn More
          </button>
        </div>
      </section>

      {/* Features Section */}
      <section className="px-6 py-12">
        <h2
          className="text-2xl font-bold text-center mb-8"
          style={{ fontFamily: headingFont }}
        >
          Why Choose Us?
        </h2>
        <div className="grid grid-cols-3 gap-6">
          {[1, 2, 3].map((i) => (
            <div key={i} className="text-center">
              <div
                className="h-12 w-12 rounded-lg mx-auto mb-4 flex items-center justify-center"
                style={{ backgroundColor: `${colors.primary || '#0ea5e9'}20` }}
              >
                <div
                  className="h-6 w-6 rounded"
                  style={{ backgroundColor: colors.primary || '#0ea5e9' }}
                />
              </div>
              <h3
                className="font-semibold mb-2"
                style={{ fontFamily: headingFont }}
              >
                Feature {i}
              </h3>
              <p
                className="text-sm"
                style={{ color: colors.textMuted || '#64748b' }}
              >
                A brief description of this amazing feature and how it helps.
              </p>
            </div>
          ))}
        </div>
      </section>

      {/* CTA Section */}
      <section
        className="px-6 py-12 text-center"
        style={{ backgroundColor: `${colors.secondary || '#64748b'}10` }}
      >
        <h2
          className="text-2xl font-bold mb-4"
          style={{ fontFamily: headingFont }}
        >
          Ready to Get Started?
        </h2>
        <p
          className="mb-6"
          style={{ color: colors.textMuted || '#64748b' }}
        >
          Join thousands of satisfied customers today.
        </p>
        <button
          className="px-8 py-3 rounded-lg font-medium transition-transform hover:scale-105"
          style={{
            backgroundColor: colors.accent || '#f59e0b',
            color: '#ffffff',
          }}
        >
          Sign Up Now
        </button>
      </section>

      {/* Footer */}
      <footer
        className="px-6 py-8 border-t"
        style={{
          backgroundColor: colors.text || '#1e293b',
          color: '#ffffff',
        }}
      >
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-2">
            <div
              className="h-6 w-6 rounded"
              style={{ backgroundColor: colors.primary || '#0ea5e9' }}
            />
            <span className="font-semibold">Your Brand</span>
          </div>
          <p className="text-sm opacity-60">
            2024 Your Brand. All rights reserved.
          </p>
        </div>
      </footer>
    </div>
  );
}

export function ThemePreviewSkeleton() {
  return (
    <div className="flex flex-col h-full">
      <div className="flex items-center justify-between px-4 py-2 border-b bg-muted/30">
        <Skeleton className="h-4 w-24" />
        <Skeleton className="h-8 w-32" />
      </div>
      <div className="flex-1 p-4">
        <Skeleton className="w-full h-full rounded-lg" />
      </div>
    </div>
  );
}
