'use client';

import * as React from 'react';
import { motion } from 'framer-motion';
import {
  Palette,
  Type,
  Layout,
  Boxes,
  Code2,
  Save,
  RotateCcw,
  Loader2,
  Check,
  Settings2,
  Sparkles,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Label } from '@/components/ui/label';
import { Input } from '@/components/ui/input';
import { Slider } from '@/components/ui/slider';
import { Separator } from '@/components/ui/separator';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import { Checkbox } from '@/components/ui/checkbox';
import { Badge } from '@/components/ui/badge';
import { toast } from 'sonner';
import { ColorPicker } from './ColorPicker';
import { FontSelector } from './FontSelector';
import { CSSEditor } from './CSSEditor';
import { ThemePreview } from './ThemePreview';
import type { WebsiteThemeCustomization as WebsiteTheme } from '@/types/models';
import { cn } from '@/lib/utils';

interface ThemeStudioProps {
  theme: WebsiteTheme;
  websiteId: string;
  onSave: (theme: WebsiteTheme) => Promise<void>;
  onReset: () => void;
  isSaving?: boolean;
  className?: string;
}

const defaultTheme: WebsiteTheme = {
  id: '',
  websiteId: '',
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
  createdAt: '',
  updatedAt: '',
};

type ThemeTab = 'colors' | 'typography' | 'layout' | 'components' | 'css';

export function ThemeStudio({
  theme,
  websiteId,
  onSave,
  onReset,
  isSaving = false,
  className,
}: ThemeStudioProps) {
  const [localTheme, setLocalTheme] = React.useState<WebsiteTheme>({
    ...defaultTheme,
    ...theme,
    colors: { ...defaultTheme.colors, ...theme.colors },
    typography: { ...defaultTheme.typography, ...theme.typography },
    layout: { ...defaultTheme.layout, ...theme.layout },
    components: { ...defaultTheme.components, ...theme.components },
  });
  const [activeTab, setActiveTab] = React.useState<ThemeTab>('colors');
  const [hasChanges, setHasChanges] = React.useState(false);

  // Track changes
  React.useEffect(() => {
    setHasChanges(JSON.stringify(theme) !== JSON.stringify(localTheme));
  }, [theme, localTheme]);

  const updateColors = (key: keyof WebsiteTheme['colors'], value: string) => {
    setLocalTheme((prev) => ({
      ...prev,
      colors: { ...prev.colors, [key]: value },
    }));
  };

  const updateTypography = <K extends keyof WebsiteTheme['typography']>(
    key: K,
    value: WebsiteTheme['typography'][K]
  ) => {
    setLocalTheme((prev) => ({
      ...prev,
      typography: { ...prev.typography, [key]: value },
    }));
  };

  const updateLayout = <K extends keyof WebsiteTheme['layout']>(
    key: K,
    value: WebsiteTheme['layout'][K]
  ) => {
    setLocalTheme((prev) => ({
      ...prev,
      layout: { ...prev.layout, [key]: value },
    }));
  };

  const updateComponents = <K extends keyof WebsiteTheme['components']>(
    key: K,
    value: WebsiteTheme['components'][K]
  ) => {
    setLocalTheme((prev) => ({
      ...prev,
      components: { ...prev.components, [key]: value },
    }));
  };

  const handleSave = async () => {
    try {
      await onSave(localTheme);
      toast.success('Theme saved successfully');
    } catch {
      toast.error('Failed to save theme');
    }
  };

  const handleReset = () => {
    setLocalTheme({
      ...theme,
      colors: { ...defaultTheme.colors, ...theme.colors },
      typography: { ...defaultTheme.typography, ...theme.typography },
      layout: { ...defaultTheme.layout, ...theme.layout },
      components: { ...defaultTheme.components, ...theme.components },
    });
    toast.info('Changes reverted');
  };

  const handleResetToDefaults = () => {
    setLocalTheme({
      ...localTheme,
      colors: defaultTheme.colors,
      typography: defaultTheme.typography,
      layout: defaultTheme.layout,
      components: defaultTheme.components,
      customCss: '',
    });
    toast.info('Reset to default theme');
  };

  return (
    <div className={cn('flex h-full', className)}>
      {/* Left Panel - Controls */}
      <div className="w-80 border-r bg-background flex flex-col">
        {/* Header */}
        <div className="flex items-center justify-between px-4 py-3 border-b">
          <div className="flex items-center gap-2">
            <Palette className="h-5 w-5 text-primary" />
            <h2 className="font-semibold">Theme Studio</h2>
          </div>
          {hasChanges && (
            <Badge variant="secondary" className="text-xs">
              Unsaved
            </Badge>
          )}
        </div>

        {/* Tabs */}
        <Tabs
          value={activeTab}
          onValueChange={(v) => setActiveTab(v as ThemeTab)}
          className="flex-1 flex flex-col"
        >
          <TabsList className="w-full grid grid-cols-5 rounded-none border-b h-auto p-0">
            <TabsTrigger
              value="colors"
              className="rounded-none border-b-2 border-transparent data-[state=active]:border-primary py-2"
            >
              <Palette className="h-4 w-4" />
            </TabsTrigger>
            <TabsTrigger
              value="typography"
              className="rounded-none border-b-2 border-transparent data-[state=active]:border-primary py-2"
            >
              <Type className="h-4 w-4" />
            </TabsTrigger>
            <TabsTrigger
              value="layout"
              className="rounded-none border-b-2 border-transparent data-[state=active]:border-primary py-2"
            >
              <Layout className="h-4 w-4" />
            </TabsTrigger>
            <TabsTrigger
              value="components"
              className="rounded-none border-b-2 border-transparent data-[state=active]:border-primary py-2"
            >
              <Boxes className="h-4 w-4" />
            </TabsTrigger>
            <TabsTrigger
              value="css"
              className="rounded-none border-b-2 border-transparent data-[state=active]:border-primary py-2"
            >
              <Code2 className="h-4 w-4" />
            </TabsTrigger>
          </TabsList>

          <div className="flex-1 overflow-y-auto p-4">
            {/* Colors Tab */}
            <TabsContent value="colors" className="mt-0 space-y-6">
              <div>
                <h3 className="text-sm font-medium mb-4 flex items-center gap-2">
                  <Palette className="h-4 w-4" />
                  Brand Colors
                </h3>
                <div className="space-y-4">
                  <ColorPicker
                    label="Primary"
                    value={localTheme.colors.primary}
                    onChange={(v) => updateColors('primary', v)}
                    description="Main brand color for buttons, links, accents"
                  />
                  <ColorPicker
                    label="Secondary"
                    value={localTheme.colors.secondary}
                    onChange={(v) => updateColors('secondary', v)}
                    description="Supporting color for secondary elements"
                  />
                  <ColorPicker
                    label="Accent"
                    value={localTheme.colors.accent}
                    onChange={(v) => updateColors('accent', v)}
                    description="Highlight color for CTAs and special elements"
                  />
                </div>
              </div>

              <Separator />

              <div>
                <h3 className="text-sm font-medium mb-4">Background & Text</h3>
                <div className="space-y-4">
                  <ColorPicker
                    label="Background"
                    value={localTheme.colors.background}
                    onChange={(v) => updateColors('background', v)}
                  />
                  <ColorPicker
                    label="Text"
                    value={localTheme.colors.text}
                    onChange={(v) => updateColors('text', v)}
                  />
                  <ColorPicker
                    label="Text Muted"
                    value={localTheme.colors.textMuted}
                    onChange={(v) => updateColors('textMuted', v)}
                  />
                </div>
              </div>
            </TabsContent>

            {/* Typography Tab */}
            <TabsContent value="typography" className="mt-0 space-y-6">
              <div>
                <h3 className="text-sm font-medium mb-4 flex items-center gap-2">
                  <Type className="h-4 w-4" />
                  Fonts
                </h3>
                <div className="space-y-4">
                  <FontSelector
                    label="Heading Font"
                    value={localTheme.typography.headingFont}
                    onChange={(v) => updateTypography('headingFont', v)}
                    description="Used for all headings (H1-H6)"
                  />
                  <FontSelector
                    label="Body Font"
                    value={localTheme.typography.bodyFont}
                    onChange={(v) => updateTypography('bodyFont', v)}
                    description="Used for paragraphs and body text"
                  />
                </div>
              </div>

              <Separator />

              <div>
                <h3 className="text-sm font-medium mb-4">Size & Scale</h3>
                <div className="space-y-4">
                  <div className="space-y-2">
                    <div className="flex items-center justify-between">
                      <Label>Base Font Size</Label>
                      <span className="text-sm font-mono">
                        {localTheme.typography.baseFontSize}px
                      </span>
                    </div>
                    <Slider
                      value={[localTheme.typography.baseFontSize]}
                      onValueChange={([v]) => updateTypography('baseFontSize', v)}
                      min={12}
                      max={20}
                      step={1}
                    />
                  </div>

                  <div className="space-y-2">
                    <div className="flex items-center justify-between">
                      <Label>Line Height</Label>
                      <span className="text-sm font-mono">
                        {localTheme.typography.lineHeight}
                      </span>
                    </div>
                    <Slider
                      value={[localTheme.typography.lineHeight * 10]}
                      onValueChange={([v]) => updateTypography('lineHeight', v / 10)}
                      min={12}
                      max={22}
                      step={1}
                    />
                  </div>

                  <div className="space-y-2">
                    <div className="flex items-center justify-between">
                      <Label>Type Scale Ratio</Label>
                      <span className="text-sm font-mono">
                        {localTheme.typography.scaleRatio}
                      </span>
                    </div>
                    <Select
                      value={String(localTheme.typography.scaleRatio)}
                      onValueChange={(v) => updateTypography('scaleRatio', parseFloat(v))}
                    >
                      <SelectTrigger>
                        <SelectValue />
                      </SelectTrigger>
                      <SelectContent>
                        <SelectItem value="1.125">Minor Second (1.125)</SelectItem>
                        <SelectItem value="1.2">Minor Third (1.2)</SelectItem>
                        <SelectItem value="1.25">Major Third (1.25)</SelectItem>
                        <SelectItem value="1.333">Perfect Fourth (1.333)</SelectItem>
                        <SelectItem value="1.414">Augmented Fourth (1.414)</SelectItem>
                        <SelectItem value="1.5">Perfect Fifth (1.5)</SelectItem>
                        <SelectItem value="1.618">Golden Ratio (1.618)</SelectItem>
                      </SelectContent>
                    </Select>
                  </div>
                </div>
              </div>
            </TabsContent>

            {/* Layout Tab */}
            <TabsContent value="layout" className="mt-0 space-y-6">
              <div>
                <h3 className="text-sm font-medium mb-4 flex items-center gap-2">
                  <Layout className="h-4 w-4" />
                  Container
                </h3>
                <div className="space-y-4">
                  <div className="space-y-2">
                    <Label htmlFor="maxWidth">Max Width</Label>
                    <Select
                      value={localTheme.layout.maxWidth}
                      onValueChange={(v) => updateLayout('maxWidth', v)}
                    >
                      <SelectTrigger>
                        <SelectValue />
                      </SelectTrigger>
                      <SelectContent>
                        <SelectItem value="960px">Narrow (960px)</SelectItem>
                        <SelectItem value="1024px">Medium (1024px)</SelectItem>
                        <SelectItem value="1200px">Standard (1200px)</SelectItem>
                        <SelectItem value="1440px">Wide (1440px)</SelectItem>
                        <SelectItem value="100%">Full Width</SelectItem>
                      </SelectContent>
                    </Select>
                  </div>

                  <div className="space-y-2">
                    <Label>Container Padding</Label>
                    <Select
                      value={localTheme.layout.containerPadding}
                      onValueChange={(v) => updateLayout('containerPadding', v)}
                    >
                      <SelectTrigger>
                        <SelectValue />
                      </SelectTrigger>
                      <SelectContent>
                        <SelectItem value="16px">Compact (16px)</SelectItem>
                        <SelectItem value="24px">Standard (24px)</SelectItem>
                        <SelectItem value="32px">Relaxed (32px)</SelectItem>
                        <SelectItem value="48px">Spacious (48px)</SelectItem>
                      </SelectContent>
                    </Select>
                  </div>
                </div>
              </div>

              <Separator />

              <div>
                <h3 className="text-sm font-medium mb-4">Spacing</h3>
                <div className="space-y-4">
                  <div className="space-y-2">
                    <Label>Section Spacing</Label>
                    <Select
                      value={localTheme.layout.sectionSpacing}
                      onValueChange={(v) => updateLayout('sectionSpacing', v)}
                    >
                      <SelectTrigger>
                        <SelectValue />
                      </SelectTrigger>
                      <SelectContent>
                        <SelectItem value="40px">Compact (40px)</SelectItem>
                        <SelectItem value="60px">Standard (60px)</SelectItem>
                        <SelectItem value="80px">Relaxed (80px)</SelectItem>
                        <SelectItem value="100px">Spacious (100px)</SelectItem>
                        <SelectItem value="120px">Very Spacious (120px)</SelectItem>
                      </SelectContent>
                    </Select>
                  </div>

                  <div className="space-y-2">
                    <Label>Border Radius</Label>
                    <Select
                      value={localTheme.layout.borderRadius}
                      onValueChange={(v) => updateLayout('borderRadius', v)}
                    >
                      <SelectTrigger>
                        <SelectValue />
                      </SelectTrigger>
                      <SelectContent>
                        <SelectItem value="0px">None (0px)</SelectItem>
                        <SelectItem value="4px">Small (4px)</SelectItem>
                        <SelectItem value="8px">Medium (8px)</SelectItem>
                        <SelectItem value="12px">Large (12px)</SelectItem>
                        <SelectItem value="16px">Extra Large (16px)</SelectItem>
                        <SelectItem value="24px">Pill (24px)</SelectItem>
                      </SelectContent>
                    </Select>
                  </div>
                </div>
              </div>
            </TabsContent>

            {/* Components Tab */}
            <TabsContent value="components" className="mt-0 space-y-6">
              <div>
                <h3 className="text-sm font-medium mb-4 flex items-center gap-2">
                  <Boxes className="h-4 w-4" />
                  Component Styles
                </h3>
                <div className="space-y-4">
                  <div className="space-y-2">
                    <Label>Button Style</Label>
                    <Select
                      value={localTheme.components.buttonStyle}
                      onValueChange={(v) => updateComponents('buttonStyle', v)}
                    >
                      <SelectTrigger>
                        <SelectValue />
                      </SelectTrigger>
                      <SelectContent>
                        <SelectItem value="square">Square</SelectItem>
                        <SelectItem value="rounded">Rounded</SelectItem>
                        <SelectItem value="pill">Pill</SelectItem>
                      </SelectContent>
                    </Select>

                    {/* Button Preview */}
                    <div className="flex gap-2 mt-3">
                      <button
                        className={cn(
                          'px-4 py-2 text-sm font-medium text-white transition-transform hover:scale-105',
                          localTheme.components.buttonStyle === 'square' && 'rounded-none',
                          localTheme.components.buttonStyle === 'rounded' && 'rounded-lg',
                          localTheme.components.buttonStyle === 'pill' && 'rounded-full'
                        )}
                        style={{ backgroundColor: localTheme.colors.primary }}
                      >
                        Primary
                      </button>
                      <button
                        className={cn(
                          'px-4 py-2 text-sm font-medium border-2 transition-transform hover:scale-105',
                          localTheme.components.buttonStyle === 'square' && 'rounded-none',
                          localTheme.components.buttonStyle === 'rounded' && 'rounded-lg',
                          localTheme.components.buttonStyle === 'pill' && 'rounded-full'
                        )}
                        style={{
                          borderColor: localTheme.colors.primary,
                          color: localTheme.colors.primary,
                        }}
                      >
                        Secondary
                      </button>
                    </div>
                  </div>

                  <Separator />

                  <div className="space-y-2">
                    <Label>Card Style</Label>
                    <Select
                      value={localTheme.components.cardStyle}
                      onValueChange={(v) => updateComponents('cardStyle', v)}
                    >
                      <SelectTrigger>
                        <SelectValue />
                      </SelectTrigger>
                      <SelectContent>
                        <SelectItem value="flat">Flat</SelectItem>
                        <SelectItem value="shadow">Shadow</SelectItem>
                        <SelectItem value="border">Border</SelectItem>
                        <SelectItem value="glass">Glass</SelectItem>
                      </SelectContent>
                    </Select>

                    {/* Card Preview */}
                    <div
                      className={cn(
                        'p-4 mt-3',
                        localTheme.components.cardStyle === 'flat' && 'bg-muted/50',
                        localTheme.components.cardStyle === 'shadow' && 'bg-card shadow-lg',
                        localTheme.components.cardStyle === 'border' && 'bg-card border-2',
                        localTheme.components.cardStyle === 'glass' && 'bg-card/50 backdrop-blur border'
                      )}
                      style={{ borderRadius: localTheme.layout.borderRadius }}
                    >
                      <p className="font-medium mb-1">Card Title</p>
                      <p className="text-sm text-muted-foreground">
                        This is a preview of the card style.
                      </p>
                    </div>
                  </div>

                  <Separator />

                  <div className="space-y-2">
                    <Label>Input Style</Label>
                    <Select
                      value={localTheme.components.inputStyle}
                      onValueChange={(v) => updateComponents('inputStyle', v)}
                    >
                      <SelectTrigger>
                        <SelectValue />
                      </SelectTrigger>
                      <SelectContent>
                        <SelectItem value="outline">Outline</SelectItem>
                        <SelectItem value="filled">Filled</SelectItem>
                        <SelectItem value="underline">Underline</SelectItem>
                      </SelectContent>
                    </Select>

                    {/* Input Preview */}
                    <input
                      type="text"
                      placeholder="Email address"
                      className={cn(
                        'w-full px-3 py-2 mt-3 text-sm transition-colors',
                        localTheme.components.inputStyle === 'outline' && 'border rounded-lg bg-background',
                        localTheme.components.inputStyle === 'filled' && 'bg-muted rounded-lg border-0',
                        localTheme.components.inputStyle === 'underline' && 'border-0 border-b-2 rounded-none bg-transparent'
                      )}
                    />
                  </div>
                </div>
              </div>
            </TabsContent>

            {/* Custom CSS Tab */}
            <TabsContent value="css" className="mt-0">
              <CSSEditor
                label="Custom CSS"
                description="Add custom styles to override or extend the theme"
                value={localTheme.customCss || ''}
                onChange={(v) => setLocalTheme((prev) => ({ ...prev, customCss: v }))}
                maxHeight="300px"
              />
            </TabsContent>
          </div>

          {/* Actions */}
          <div className="p-4 border-t space-y-2">
            <div className="flex gap-2">
              <Button
                variant="outline"
                className="flex-1"
                onClick={handleReset}
                disabled={!hasChanges}
              >
                <RotateCcw className="h-4 w-4 mr-2" />
                Revert
              </Button>
              <Button
                className="flex-1"
                onClick={handleSave}
                disabled={isSaving || !hasChanges}
              >
                {isSaving ? (
                  <Loader2 className="h-4 w-4 mr-2 animate-spin" />
                ) : (
                  <Save className="h-4 w-4 mr-2" />
                )}
                Save
              </Button>
            </div>
            <Button
              variant="ghost"
              className="w-full text-muted-foreground"
              onClick={handleResetToDefaults}
            >
              Reset to Defaults
            </Button>
          </div>
        </Tabs>
      </div>

      {/* Right Panel - Preview */}
      <div className="flex-1 bg-muted/20">
        <ThemePreview theme={localTheme} websiteId={websiteId} />
      </div>
    </div>
  );
}
