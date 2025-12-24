'use client';

import * as React from 'react';
import { useParams, useRouter } from 'next/navigation';
import Link from 'next/link';
import { motion } from 'framer-motion';
import { ArrowLeft, Loader2 } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Skeleton } from '@/components/ui/skeleton';
import { ThemeStudio } from '@/components/website/theme';
import { useWebsite, useWebsiteTheme, useUpdateWebsiteTheme } from '@/hooks/website';
import type { WebsiteThemeCustomization as WebsiteTheme } from '@/types/models';

export default function ThemeCustomizationPage() {
  const params = useParams();
  const router = useRouter();
  const websiteId = params.websiteId as string;

  // Queries
  const { data: website, isLoading: isLoadingWebsite } = useWebsite(websiteId);
  const { data: theme, isLoading: isLoadingTheme, refetch: refetchTheme } = useWebsiteTheme(websiteId);

  // Mutations
  const updateTheme = useUpdateWebsiteTheme(websiteId);

  const handleSave = async (updatedTheme: WebsiteTheme) => {
    // Convert WebsiteTheme to UpdateThemeSettingsRequest format
    await updateTheme.mutateAsync({
      colors: updatedTheme.colors as unknown as Record<string, string>,
      typography: updatedTheme.typography as unknown as Record<string, unknown>,
      layout: updatedTheme.layout as unknown as Record<string, unknown>,
      components: updatedTheme.components as unknown as Record<string, unknown>,
      customCss: updatedTheme.customCss,
    });
    refetchTheme();
  };

  const handleReset = () => {
    refetchTheme();
  };

  const isLoading = isLoadingWebsite || isLoadingTheme;

  if (isLoading) {
    return <ThemePageSkeleton />;
  }

  if (!website) {
    return (
      <div className="flex flex-col items-center justify-center h-[calc(100vh-4rem)] text-center">
        <h2 className="text-xl font-semibold mb-2">Website not found</h2>
        <p className="text-muted-foreground mb-4">
          The website you're looking for doesn't exist.
        </p>
        <Button asChild>
          <Link href="/websites">
            <ArrowLeft className="h-4 w-4 mr-2" />
            Back to Websites
          </Link>
        </Button>
      </div>
    );
  }

  // Default theme values
  const defaultTheme: WebsiteTheme = {
    id: '',
    websiteId,
    templateId: null,
    colors: {
      primary: '#0ea5e9',
      secondary: '#64748b',
      accent: '#f59e0b',
      background: '#ffffff',
      text: '#1e293b',
      textMuted: '#64748b',
    },
    typography: {
      headingFont: 'Plus Jakarta Sans',
      bodyFont: 'Inter',
      baseFontSize: 16,
      lineHeight: 1.6,
      scaleRatio: 1.25,
    },
    layout: {
      maxWidth: '1200px',
      containerPadding: '24px',
      sectionSpacing: '80px',
      borderRadius: '8px',
    },
    components: {
      buttonStyle: 'rounded',
      cardStyle: 'shadow',
      inputStyle: 'outline',
    },
    customCss: '',
    createdAt: new Date().toISOString(),
    updatedAt: new Date().toISOString(),
  };

  // Transform ThemeSettings from API to WebsiteTheme format
  const currentTheme: WebsiteTheme = theme
    ? {
        id: '',
        websiteId,
        templateId: null,
        colors: {
          primary: theme.colors?.primary || defaultTheme.colors.primary,
          secondary: theme.colors?.secondary || defaultTheme.colors.secondary,
          accent: theme.colors?.accent || defaultTheme.colors.accent,
          background: theme.colors?.background || defaultTheme.colors.background,
          text: theme.colors?.text || defaultTheme.colors.text,
          textMuted: theme.colors?.textMuted || defaultTheme.colors.textMuted,
        },
        typography: {
          headingFont: (theme.typography?.headingFont as string) || defaultTheme.typography.headingFont,
          bodyFont: (theme.typography?.bodyFont as string) || defaultTheme.typography.bodyFont,
          baseFontSize: (theme.typography?.baseFontSize as number) || defaultTheme.typography.baseFontSize,
          lineHeight: (theme.typography?.lineHeight as number) || defaultTheme.typography.lineHeight,
          scaleRatio: (theme.typography?.scaleRatio as number) || defaultTheme.typography.scaleRatio,
        },
        layout: {
          maxWidth: (theme.layout?.maxWidth as string) || defaultTheme.layout.maxWidth,
          containerPadding: (theme.layout?.containerPadding as string) || defaultTheme.layout.containerPadding,
          sectionSpacing: (theme.layout?.sectionSpacing as string) || defaultTheme.layout.sectionSpacing,
          borderRadius: (theme.layout?.borderRadius as string) || defaultTheme.layout.borderRadius,
        },
        components: {
          buttonStyle: (theme.components?.buttonStyle as string) || defaultTheme.components.buttonStyle,
          cardStyle: (theme.components?.cardStyle as string) || defaultTheme.components.cardStyle,
          inputStyle: (theme.components?.inputStyle as string) || defaultTheme.components.inputStyle,
        },
        customCss: theme.customCss || '',
        createdAt: new Date().toISOString(),
        updatedAt: new Date().toISOString(),
      }
    : defaultTheme;

  return (
    <div className="flex flex-col h-[calc(100vh-4rem)]">
      {/* Header */}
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
          <div>
            <h1 className="text-lg font-semibold">{website.name}</h1>
            <p className="text-sm text-muted-foreground">Theme Customization</p>
          </div>
        </div>
      </motion.div>

      {/* Theme Studio */}
      <div className="flex-1 overflow-hidden">
        <ThemeStudio
          theme={currentTheme}
          websiteId={websiteId}
          onSave={handleSave}
          onReset={handleReset}
          isSaving={updateTheme.isPending}
        />
      </div>
    </div>
  );
}

function ThemePageSkeleton() {
  return (
    <div className="flex flex-col h-[calc(100vh-4rem)]">
      <div className="flex items-center justify-between px-4 py-3 border-b">
        <div className="flex items-center gap-4">
          <Skeleton className="h-8 w-8" />
          <div>
            <Skeleton className="h-5 w-48 mb-1" />
            <Skeleton className="h-4 w-32" />
          </div>
        </div>
      </div>
      <div className="flex-1 flex">
        <div className="w-80 border-r p-4 space-y-4">
          <Skeleton className="h-8 w-full" />
          <Skeleton className="h-10 w-full" />
          <div className="space-y-3">
            {[1, 2, 3, 4, 5].map((i) => (
              <Skeleton key={i} className="h-16 w-full" />
            ))}
          </div>
        </div>
        <div className="flex-1 p-4">
          <Skeleton className="h-full w-full rounded-lg" />
        </div>
      </div>
    </div>
  );
}
