'use client';

import { useState, useRef, useEffect } from 'react';
import { useRouter } from 'next/navigation';
import { motion } from 'framer-motion';
import {
  MousePointer2,
  Scroll,
  Move,
  Eye,
  Monitor,
  Tablet,
  Smartphone,
  Calendar,
  RefreshCw,
  Download,
  Settings,
  ChevronDown,
  ExternalLink,
  Info,
  Layers,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import { Slider } from '@/components/ui/slider';
import { Label } from '@/components/ui/label';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import {
  Popover,
  PopoverContent,
  PopoverTrigger,
} from '@/components/ui/popover';
import { useCroStore } from '@/stores/croStore';
import { useHeatmapData, useHeatmapPages } from '@/hooks/useCro';
import { cn, formatNumber, formatDate } from '@/lib/utils';
import type { HeatmapType, DeviceType, HeatmapPoint } from '@/types/cro';

// Seed data
const SEED_PAGES = [
  'https://example.com/',
  'https://example.com/pricing',
  'https://example.com/features',
  'https://example.com/about',
  'https://example.com/contact',
];

const generateHeatmapPoints = (type: HeatmapType, count: number): HeatmapPoint[] => {
  return Array.from({ length: count }, (_, i) => ({
    x: Math.random() * 1200,
    y: type === 'SCROLL' ? i * 100 : Math.random() * 2000,
    value: Math.floor(Math.random() * 100),
    element: type === 'CLICK' ? `button.cta-${i % 5}` : undefined,
  }));
};

const SEED_SCROLL_DATA = {
  depths: [100, 95, 85, 70, 50, 35, 20, 10],
  percentages: [0, 12.5, 25, 37.5, 50, 62.5, 75, 87.5],
  avgScrollDepth: 62,
  foldLocation: 800,
};

export default function HeatmapsPage() {
  const router = useRouter();
  const { heatmapSettings, setHeatmapSettings, selectedWebsiteId } = useCroStore();
  const [selectedPage, setSelectedPage] = useState(SEED_PAGES[0]);
  const [heatmapType, setHeatmapType] = useState<HeatmapType>('CLICK');
  const [deviceType, setDeviceType] = useState<DeviceType>('DESKTOP');
  const [opacity, setOpacity] = useState(70);
  const containerRef = useRef<HTMLDivElement>(null);

  // Use seed data
  const pages = SEED_PAGES;
  const heatmapData = {
    dataPoints: generateHeatmapPoints(heatmapType, heatmapType === 'SCROLL' ? 8 : 150),
    scrollDepthData: SEED_SCROLL_DATA,
    totalSessions: 3420,
  };
  const isLoading = false;

  const deviceWidth = deviceType === 'MOBILE' ? 375 : deviceType === 'TABLET' ? 768 : 1200;
  const deviceHeight = deviceType === 'MOBILE' ? 667 : deviceType === 'TABLET' ? 1024 : 800;

  return (
    <div className="flex-1 space-y-6 p-6">
      {/* Header */}
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold tracking-tight">Heatmaps</h1>
          <p className="text-muted-foreground">
            Visualize where users click, scroll, and focus their attention
          </p>
        </div>
        <div className="flex items-center gap-2">
          <Button variant="outline">
            <Download className="h-4 w-4 mr-2" />
            Export
          </Button>
          <Button variant="outline">
            <RefreshCw className="h-4 w-4 mr-2" />
            Refresh
          </Button>
        </div>
      </div>

      {/* Controls */}
      <Card>
        <CardContent className="p-4">
          <div className="flex flex-wrap items-center gap-4">
            {/* Page Selector */}
            <div className="flex-1 min-w-[200px]">
              <Label className="text-xs text-muted-foreground mb-1 block">Page</Label>
              <Select value={selectedPage} onValueChange={setSelectedPage}>
                <SelectTrigger>
                  <SelectValue />
                </SelectTrigger>
                <SelectContent>
                  {pages.map((page) => (
                    <SelectItem key={page} value={page}>
                      {page}
                    </SelectItem>
                  ))}
                </SelectContent>
              </Select>
            </div>

            {/* Heatmap Type */}
            <div>
              <Label className="text-xs text-muted-foreground mb-1 block">Type</Label>
              <Tabs value={heatmapType} onValueChange={(v) => setHeatmapType(v as HeatmapType)}>
                <TabsList>
                  <TabsTrigger value="CLICK" className="gap-2">
                    <MousePointer2 className="h-4 w-4" />
                    Click
                  </TabsTrigger>
                  <TabsTrigger value="SCROLL" className="gap-2">
                    <Scroll className="h-4 w-4" />
                    Scroll
                  </TabsTrigger>
                  <TabsTrigger value="MOVE" className="gap-2">
                    <Move className="h-4 w-4" />
                    Move
                  </TabsTrigger>
                  <TabsTrigger value="ATTENTION" className="gap-2">
                    <Eye className="h-4 w-4" />
                    Attention
                  </TabsTrigger>
                </TabsList>
              </Tabs>
            </div>

            {/* Device Type */}
            <div>
              <Label className="text-xs text-muted-foreground mb-1 block">Device</Label>
              <Tabs value={deviceType} onValueChange={(v) => setDeviceType(v as DeviceType)}>
                <TabsList>
                  <TabsTrigger value="DESKTOP">
                    <Monitor className="h-4 w-4" />
                  </TabsTrigger>
                  <TabsTrigger value="TABLET">
                    <Tablet className="h-4 w-4" />
                  </TabsTrigger>
                  <TabsTrigger value="MOBILE">
                    <Smartphone className="h-4 w-4" />
                  </TabsTrigger>
                </TabsList>
              </Tabs>
            </div>

            {/* Opacity Control */}
            <Popover>
              <PopoverTrigger asChild>
                <Button variant="outline" size="icon">
                  <Settings className="h-4 w-4" />
                </Button>
              </PopoverTrigger>
              <PopoverContent className="w-64">
                <div className="space-y-4">
                  <div>
                    <Label className="text-sm">Heatmap Opacity</Label>
                    <div className="flex items-center gap-3 mt-2">
                      <Slider
                        value={[opacity]}
                        onValueChange={([v]) => setOpacity(v)}
                        max={100}
                        min={10}
                        step={5}
                      />
                      <span className="text-sm w-10">{opacity}%</span>
                    </div>
                  </div>
                </div>
              </PopoverContent>
            </Popover>
          </div>
        </CardContent>
      </Card>

      {/* Heatmap View */}
      <div className="grid gap-6 lg:grid-cols-4">
        {/* Main Heatmap */}
        <div className="lg:col-span-3">
          <Card>
            <CardHeader className="pb-2">
              <div className="flex items-center justify-between">
                <div>
                  <CardTitle className="text-lg">
                    {heatmapType === 'CLICK' && 'Click Heatmap'}
                    {heatmapType === 'SCROLL' && 'Scroll Depth'}
                    {heatmapType === 'MOVE' && 'Mouse Movement'}
                    {heatmapType === 'ATTENTION' && 'Attention Map'}
                  </CardTitle>
                  <CardDescription>
                    Based on {formatNumber(heatmapData.totalSessions)} sessions
                  </CardDescription>
                </div>
                <Button variant="ghost" size="sm" onClick={() => window.open(selectedPage, '_blank')}>
                  <ExternalLink className="h-4 w-4 mr-2" />
                  View Live
                </Button>
              </div>
            </CardHeader>
            <CardContent>
              <div
                ref={containerRef}
                className="relative mx-auto overflow-hidden rounded-lg border bg-white"
                style={{
                  width: deviceWidth,
                  height: deviceHeight,
                  maxWidth: '100%',
                }}
              >
                {/* Simulated page content */}
                <div className="absolute inset-0 bg-gradient-to-b from-gray-50 to-white">
                  {/* Header */}
                  <div className="h-16 bg-white border-b flex items-center px-6">
                    <div className="h-8 w-24 bg-gray-200 rounded" />
                    <div className="ml-auto flex gap-4">
                      {Array(4).fill(0).map((_, i) => (
                        <div key={i} className="h-4 w-16 bg-gray-100 rounded" />
                      ))}
                    </div>
                  </div>

                  {/* Hero */}
                  <div className="p-6 text-center">
                    <div className="h-8 w-64 bg-gray-200 rounded mx-auto mb-4" />
                    <div className="h-4 w-96 bg-gray-100 rounded mx-auto mb-2" />
                    <div className="h-4 w-72 bg-gray-100 rounded mx-auto mb-6" />
                    <div className="h-12 w-40 bg-primary/20 rounded mx-auto" />
                  </div>

                  {/* Content blocks */}
                  <div className="p-6 grid grid-cols-3 gap-4">
                    {Array(6).fill(0).map((_, i) => (
                      <div key={i} className="h-32 bg-gray-50 rounded border" />
                    ))}
                  </div>
                </div>

                {/* Heatmap overlay */}
                <div
                  className="absolute inset-0 pointer-events-none"
                  style={{ opacity: opacity / 100 }}
                >
                  {heatmapType === 'CLICK' && (
                    <ClickHeatmapOverlay
                      points={heatmapData.dataPoints}
                      width={deviceWidth}
                      height={deviceHeight}
                    />
                  )}
                  {heatmapType === 'SCROLL' && (
                    <ScrollHeatmapOverlay
                      data={heatmapData.scrollDepthData}
                      height={deviceHeight}
                    />
                  )}
                  {heatmapType === 'MOVE' && (
                    <MoveHeatmapOverlay
                      points={heatmapData.dataPoints}
                      width={deviceWidth}
                      height={deviceHeight}
                    />
                  )}
                  {heatmapType === 'ATTENTION' && (
                    <AttentionHeatmapOverlay
                      height={deviceHeight}
                    />
                  )}
                </div>
              </div>
            </CardContent>
          </Card>
        </div>

        {/* Stats Panel */}
        <div className="space-y-4">
          <Card>
            <CardHeader className="pb-2">
              <CardTitle className="text-sm">Session Stats</CardTitle>
            </CardHeader>
            <CardContent className="space-y-3">
              <div className="flex justify-between">
                <span className="text-sm text-muted-foreground">Total Sessions</span>
                <span className="font-medium">{formatNumber(heatmapData.totalSessions)}</span>
              </div>
              <div className="flex justify-between">
                <span className="text-sm text-muted-foreground">Avg. Scroll Depth</span>
                <span className="font-medium">{heatmapData.scrollDepthData.avgScrollDepth}%</span>
              </div>
              <div className="flex justify-between">
                <span className="text-sm text-muted-foreground">Data Points</span>
                <span className="font-medium">{formatNumber(heatmapData.dataPoints.length)}</span>
              </div>
            </CardContent>
          </Card>

          {heatmapType === 'SCROLL' && (
            <Card>
              <CardHeader className="pb-2">
                <CardTitle className="text-sm">Scroll Depth Breakdown</CardTitle>
              </CardHeader>
              <CardContent>
                <div className="space-y-2">
                  {heatmapData.scrollDepthData.percentages.map((pct, i) => (
                    <div key={i} className="flex items-center gap-2">
                      <div
                        className="h-3 rounded"
                        style={{
                          width: `${heatmapData.scrollDepthData.depths[i]}%`,
                          backgroundColor: `hsl(${120 - i * 15}, 70%, 50%)`,
                        }}
                      />
                      <span className="text-xs text-muted-foreground w-12">
                        {pct}%
                      </span>
                      <span className="text-xs font-medium">
                        {heatmapData.scrollDepthData.depths[i]}%
                      </span>
                    </div>
                  ))}
                </div>
              </CardContent>
            </Card>
          )}

          {heatmapType === 'CLICK' && (
            <Card>
              <CardHeader className="pb-2">
                <CardTitle className="text-sm">Top Click Targets</CardTitle>
              </CardHeader>
              <CardContent>
                <div className="space-y-2">
                  {['Primary CTA', 'Navigation Menu', 'Pricing Link', 'Feature Card', 'Footer Link'].map((target, i) => (
                    <div key={i} className="flex items-center justify-between p-2 rounded bg-muted/50">
                      <span className="text-sm">{target}</span>
                      <Badge variant="secondary">{Math.floor(Math.random() * 500 + 100)}</Badge>
                    </div>
                  ))}
                </div>
              </CardContent>
            </Card>
          )}

          <Card className="bg-muted/50">
            <CardContent className="p-4">
              <div className="flex items-start gap-3">
                <Info className="h-4 w-4 text-muted-foreground mt-0.5" />
                <p className="text-sm text-muted-foreground">
                  Heatmap data is aggregated from the last 30 days. Click patterns may vary by device and traffic source.
                </p>
              </div>
            </CardContent>
          </Card>
        </div>
      </div>
    </div>
  );
}

// ============================================
// Heatmap Overlay Components
// ============================================

interface ClickHeatmapOverlayProps {
  points: HeatmapPoint[];
  width: number;
  height: number;
}

function ClickHeatmapOverlay({ points, width, height }: ClickHeatmapOverlayProps) {
  return (
    <svg width={width} height={height} className="absolute inset-0">
      <defs>
        <radialGradient id="heatGradient">
          <stop offset="0%" stopColor="rgba(255, 0, 0, 0.8)" />
          <stop offset="50%" stopColor="rgba(255, 165, 0, 0.5)" />
          <stop offset="100%" stopColor="rgba(255, 255, 0, 0)" />
        </radialGradient>
      </defs>
      {points.map((point, i) => (
        <circle
          key={i}
          cx={point.x * (width / 1200)}
          cy={point.y * (height / 2000)}
          r={20 + (point.value / 10)}
          fill="url(#heatGradient)"
          style={{ mixBlendMode: 'multiply' }}
        />
      ))}
    </svg>
  );
}

interface ScrollHeatmapOverlayProps {
  data: {
    depths: number[];
    percentages: number[];
    foldLocation: number;
  };
  height: number;
}

function ScrollHeatmapOverlay({ data, height }: ScrollHeatmapOverlayProps) {
  return (
    <div className="absolute inset-0">
      {data.percentages.map((pct, i) => {
        const sectionHeight = height / data.percentages.length;
        const opacity = data.depths[i] / 100;
        const hue = 120 - (i / data.percentages.length) * 120;

        return (
          <div
            key={i}
            className="absolute w-full"
            style={{
              top: i * sectionHeight,
              height: sectionHeight,
              backgroundColor: `hsla(${hue}, 70%, 50%, ${opacity * 0.6})`,
            }}
          />
        );
      })}
      {/* Fold line */}
      <div
        className="absolute w-full border-t-2 border-dashed border-red-500"
        style={{ top: data.foldLocation * (height / 2000) }}
      >
        <span className="absolute -top-3 right-2 text-xs bg-red-500 text-white px-2 py-0.5 rounded">
          Fold
        </span>
      </div>
    </div>
  );
}

interface MoveHeatmapOverlayProps {
  points: HeatmapPoint[];
  width: number;
  height: number;
}

function MoveHeatmapOverlay({ points, width, height }: MoveHeatmapOverlayProps) {
  return (
    <svg width={width} height={height} className="absolute inset-0">
      <defs>
        <radialGradient id="moveGradient">
          <stop offset="0%" stopColor="rgba(100, 100, 255, 0.6)" />
          <stop offset="100%" stopColor="rgba(100, 100, 255, 0)" />
        </radialGradient>
      </defs>
      {points.map((point, i) => (
        <circle
          key={i}
          cx={point.x * (width / 1200)}
          cy={point.y * (height / 2000)}
          r={15 + (point.value / 15)}
          fill="url(#moveGradient)"
          style={{ mixBlendMode: 'multiply' }}
        />
      ))}
    </svg>
  );
}

interface AttentionHeatmapOverlayProps {
  height: number;
}

function AttentionHeatmapOverlay({ height }: AttentionHeatmapOverlayProps) {
  const sections = [
    { start: 0, end: 0.1, attention: 95 },
    { start: 0.1, end: 0.25, attention: 85 },
    { start: 0.25, end: 0.4, attention: 70 },
    { start: 0.4, end: 0.6, attention: 45 },
    { start: 0.6, end: 0.8, attention: 25 },
    { start: 0.8, end: 1, attention: 10 },
  ];

  return (
    <div className="absolute inset-0">
      {sections.map((section, i) => {
        const hue = 60 + (section.attention / 100) * 60;
        return (
          <div
            key={i}
            className="absolute w-full transition-colors"
            style={{
              top: `${section.start * 100}%`,
              height: `${(section.end - section.start) * 100}%`,
              backgroundColor: `hsla(${hue}, 80%, 50%, ${section.attention / 150})`,
            }}
          />
        );
      })}
    </div>
  );
}
