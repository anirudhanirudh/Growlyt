'use client';

import * as React from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import {
  Plus,
  Search,
  Layout,
  Type,
  Image,
  Video,
  Grid,
  BarChart3,
  MessageSquare,
  Users,
  Star,
  Mail,
  Phone,
  Columns,
  FileText,
  X,
  Sparkles,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { Skeleton } from '@/components/ui/skeleton';
import type { SectionType } from '@/types/models';
import { cn } from '@/lib/utils';

interface AddSectionPanelProps {
  sectionTypes?: SectionType[];
  groupedSectionTypes?: Record<string, SectionType[]>;
  isLoading?: boolean;
  onAddSection?: (typeKey: string) => void;
  className?: string;
}

const categoryIcons: Record<string, React.ElementType> = {
  HEADER: Layout,
  CONTENT: FileText,
  MEDIA: Image,
  SOCIAL_PROOF: MessageSquare,
  CONVERSION: Mail,
  FOOTER: Columns,
};

const sectionTypeIcons: Record<string, React.ElementType> = {
  HERO: Layout,
  HEADER: Type,
  TEXT: FileText,
  IMAGE: Image,
  VIDEO: Video,
  GALLERY: Grid,
  FEATURES: Grid,
  VALUE_PROPS: BarChart3,
  TESTIMONIALS: MessageSquare,
  TEAM: Users,
  PRICING: Star,
  CTA: Mail,
  CONTACT: Phone,
  FOOTER: Columns,
  STATS: BarChart3,
  FAQ: MessageSquare,
  LOGO_CLOUD: Grid,
};

// Default section types for when API isn't available
const defaultSectionTypes: SectionType[] = [
  { id: '1', typeKey: 'HERO', name: 'Hero', description: 'Hero banner with headline', category: 'HEADER', icon: 'Layout', contentSchema: {}, settingsSchema: {}, defaultContent: {}, defaultSettings: {}, isActive: true, sortOrder: 0 },
  { id: '2', typeKey: 'TEXT', name: 'Text Block', description: 'Rich text content', category: 'CONTENT', icon: 'FileText', contentSchema: {}, settingsSchema: {}, defaultContent: {}, defaultSettings: {}, isActive: true, sortOrder: 1 },
  { id: '3', typeKey: 'IMAGE', name: 'Image', description: 'Single image', category: 'MEDIA', icon: 'Image', contentSchema: {}, settingsSchema: {}, defaultContent: {}, defaultSettings: {}, isActive: true, sortOrder: 2 },
  { id: '4', typeKey: 'FEATURES', name: 'Features', description: 'Feature grid', category: 'CONTENT', icon: 'Grid', contentSchema: {}, settingsSchema: {}, defaultContent: {}, defaultSettings: {}, isActive: true, sortOrder: 3 },
  { id: '5', typeKey: 'VALUE_PROPS', name: 'Value Props', description: 'Why choose us', category: 'CONTENT', icon: 'BarChart3', contentSchema: {}, settingsSchema: {}, defaultContent: {}, defaultSettings: {}, isActive: true, sortOrder: 4 },
  { id: '6', typeKey: 'TESTIMONIALS', name: 'Testimonials', description: 'Customer reviews', category: 'SOCIAL_PROOF', icon: 'MessageSquare', contentSchema: {}, settingsSchema: {}, defaultContent: {}, defaultSettings: {}, isActive: true, sortOrder: 5 },
  { id: '7', typeKey: 'TEAM', name: 'Team', description: 'Team members', category: 'SOCIAL_PROOF', icon: 'Users', contentSchema: {}, settingsSchema: {}, defaultContent: {}, defaultSettings: {}, isActive: true, sortOrder: 6 },
  { id: '8', typeKey: 'PRICING', name: 'Pricing', description: 'Pricing plans', category: 'CONVERSION', icon: 'Star', contentSchema: {}, settingsSchema: {}, defaultContent: {}, defaultSettings: {}, isActive: true, sortOrder: 7 },
  { id: '9', typeKey: 'CTA', name: 'Call to Action', description: 'Conversion CTA', category: 'CONVERSION', icon: 'Mail', contentSchema: {}, settingsSchema: {}, defaultContent: {}, defaultSettings: {}, isActive: true, sortOrder: 8 },
  { id: '10', typeKey: 'CONTACT', name: 'Contact Form', description: 'Contact section', category: 'CONVERSION', icon: 'Phone', contentSchema: {}, settingsSchema: {}, defaultContent: {}, defaultSettings: {}, isActive: true, sortOrder: 9 },
  { id: '11', typeKey: 'FAQ', name: 'FAQ', description: 'Frequently asked questions', category: 'CONTENT', icon: 'MessageSquare', contentSchema: {}, settingsSchema: {}, defaultContent: {}, defaultSettings: {}, isActive: true, sortOrder: 10 },
  { id: '12', typeKey: 'GALLERY', name: 'Gallery', description: 'Image gallery', category: 'MEDIA', icon: 'Grid', contentSchema: {}, settingsSchema: {}, defaultContent: {}, defaultSettings: {}, isActive: true, sortOrder: 11 },
  { id: '13', typeKey: 'VIDEO', name: 'Video', description: 'Embedded video', category: 'MEDIA', icon: 'Video', contentSchema: {}, settingsSchema: {}, defaultContent: {}, defaultSettings: {}, isActive: true, sortOrder: 12 },
  { id: '14', typeKey: 'STATS', name: 'Statistics', description: 'Key numbers', category: 'SOCIAL_PROOF', icon: 'BarChart3', contentSchema: {}, settingsSchema: {}, defaultContent: {}, defaultSettings: {}, isActive: true, sortOrder: 13 },
  { id: '15', typeKey: 'LOGO_CLOUD', name: 'Logo Cloud', description: 'Partner/client logos', category: 'SOCIAL_PROOF', icon: 'Grid', contentSchema: {}, settingsSchema: {}, defaultContent: {}, defaultSettings: {}, isActive: true, sortOrder: 14 },
];

export function AddSectionPanel({
  sectionTypes,
  groupedSectionTypes,
  isLoading = false,
  onAddSection,
  className,
}: AddSectionPanelProps) {
  const [searchQuery, setSearchQuery] = React.useState('');
  const [selectedCategory, setSelectedCategory] = React.useState('all');

  // Use provided types or defaults
  const types = sectionTypes || defaultSectionTypes;

  // Group by category if not provided
  const grouped = React.useMemo(() => {
    if (groupedSectionTypes) return groupedSectionTypes;

    return types.reduce((acc, type) => {
      const category = type.category || 'OTHER';
      if (!acc[category]) acc[category] = [];
      acc[category].push(type);
      return acc;
    }, {} as Record<string, SectionType[]>);
  }, [types, groupedSectionTypes]);

  // Get all categories
  const categories = Object.keys(grouped);

  // Filter by search
  const filteredTypes = React.useMemo(() => {
    if (!searchQuery) return types;

    const query = searchQuery.toLowerCase();
    return types.filter(
      (type) =>
        type.name.toLowerCase().includes(query) ||
        type.description?.toLowerCase().includes(query) ||
        type.typeKey.toLowerCase().includes(query)
    );
  }, [types, searchQuery]);

  // Filter by category
  const displayTypes = React.useMemo(() => {
    if (selectedCategory === 'all') return filteredTypes;
    return filteredTypes.filter((type) => type.category === selectedCategory);
  }, [filteredTypes, selectedCategory]);

  if (isLoading) {
    return <AddSectionPanelSkeleton />;
  }

  return (
    <div className={cn('space-y-4', className)}>
      <div className="flex items-center gap-2">
        <Plus className="h-5 w-5 text-primary" />
        <h3 className="font-semibold">Add Section</h3>
      </div>

      {/* Search */}
      <div className="relative">
        <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
        <Input
          placeholder="Search sections..."
          value={searchQuery}
          onChange={(e) => setSearchQuery(e.target.value)}
          className="pl-9"
        />
        {searchQuery && (
          <button
            className="absolute right-3 top-1/2 -translate-y-1/2 text-muted-foreground hover:text-foreground"
            onClick={() => setSearchQuery('')}
          >
            <X className="h-4 w-4" />
          </button>
        )}
      </div>

      {/* Category Tabs */}
      <Tabs value={selectedCategory} onValueChange={setSelectedCategory}>
        <TabsList className="w-full flex-wrap h-auto gap-1 p-1">
          <TabsTrigger value="all" className="text-xs">
            All
          </TabsTrigger>
          {categories.map((category) => {
            const CategoryIcon = categoryIcons[category] || FileText;
            return (
              <TabsTrigger key={category} value={category} className="text-xs gap-1">
                <CategoryIcon className="h-3 w-3" />
                {category.charAt(0) + category.slice(1).toLowerCase().replace('_', ' ')}
              </TabsTrigger>
            );
          })}
        </TabsList>
      </Tabs>

      {/* Section Type Grid */}
      <div className="grid grid-cols-2 gap-2 max-h-[400px] overflow-y-auto pr-1">
        {displayTypes.map((type) => {
          const TypeIcon = sectionTypeIcons[type.typeKey] || Layout;

          return (
            <motion.button
              key={type.id}
              className={cn(
                'flex flex-col items-center p-3 rounded-lg border bg-card text-card-foreground',
                'hover:bg-accent hover:text-accent-foreground hover:border-primary/50 transition-all',
                'focus:outline-none focus:ring-2 focus:ring-ring focus:ring-offset-2'
              )}
              onClick={() => onAddSection?.(type.typeKey)}
              whileHover={{ scale: 1.02 }}
              whileTap={{ scale: 0.98 }}
            >
              <div className="h-8 w-8 rounded bg-primary/10 flex items-center justify-center mb-2">
                <TypeIcon className="h-4 w-4 text-primary" />
              </div>
              <span className="text-sm font-medium text-center">{type.name}</span>
              {type.description && (
                <span className="text-[10px] text-muted-foreground text-center line-clamp-1 mt-0.5">
                  {type.description}
                </span>
              )}
            </motion.button>
          );
        })}
      </div>

      {displayTypes.length === 0 && (
        <div className="text-center py-8 text-muted-foreground">
          <FileText className="h-8 w-8 mx-auto mb-2 opacity-30" />
          <p className="text-sm">No sections found</p>
        </div>
      )}

      {/* AI Generate Button */}
      <div className="pt-2 border-t">
        <Button variant="outline" className="w-full gap-2">
          <Sparkles className="h-4 w-4" />
          Generate with AI
        </Button>
      </div>
    </div>
  );
}

function AddSectionPanelSkeleton() {
  return (
    <div className="space-y-4">
      <div className="flex items-center gap-2">
        <Skeleton className="h-5 w-5" />
        <Skeleton className="h-5 w-24" />
      </div>
      <Skeleton className="h-10 w-full" />
      <div className="flex gap-1">
        <Skeleton className="h-8 w-12" />
        <Skeleton className="h-8 w-16" />
        <Skeleton className="h-8 w-20" />
      </div>
      <div className="grid grid-cols-2 gap-2">
        {[1, 2, 3, 4, 5, 6].map((i) => (
          <Skeleton key={i} className="h-20" />
        ))}
      </div>
    </div>
  );
}
