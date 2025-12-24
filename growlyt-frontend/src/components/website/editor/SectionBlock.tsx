'use client';

import * as React from 'react';
import { motion, useDragControls } from 'framer-motion';
import {
  GripVertical,
  Edit2,
  Trash2,
  Copy,
  ChevronUp,
  ChevronDown,
  Eye,
  EyeOff,
  MoreHorizontal,
  Settings,
  Type,
  Image,
  Video,
  FileText,
  Users,
  Star,
  MessageSquare,
  Mail,
  Phone,
  BarChart3,
  Grid,
  Columns,
  Layout,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Badge } from '@/components/ui/badge';
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from '@/components/ui/dropdown-menu';
import type { PageSection } from '@/types/models';
import { cn } from '@/lib/utils';

interface SectionBlockProps {
  section: PageSection;
  isSelected?: boolean;
  isDragging?: boolean;
  onSelect?: () => void;
  onEdit?: () => void;
  onDelete?: () => void;
  onDuplicate?: () => void;
  onMoveUp?: () => void;
  onMoveDown?: () => void;
  onToggleVisibility?: () => void;
  canMoveUp?: boolean;
  canMoveDown?: boolean;
  dragControls?: ReturnType<typeof useDragControls>;
}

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

export function SectionBlock({
  section,
  isSelected = false,
  isDragging = false,
  onSelect,
  onEdit,
  onDelete,
  onDuplicate,
  onMoveUp,
  onMoveDown,
  onToggleVisibility,
  canMoveUp = true,
  canMoveDown = true,
  dragControls,
}: SectionBlockProps) {
  const Icon = sectionTypeIcons[section.sectionType] || Layout;
  const sectionName = section.name || section.sectionType.replace(/_/g, ' ');

  return (
    <motion.div
      className={cn(
        'group relative rounded-lg border bg-card transition-all',
        isSelected && 'ring-2 ring-primary border-primary',
        isDragging && 'shadow-lg z-10',
        !section.isVisible && 'opacity-50'
      )}
      onClick={onSelect}
      whileHover={{ scale: 1.005 }}
      transition={{ duration: 0.1 }}
    >
      {/* Header */}
      <div className="flex items-center gap-2 px-3 py-2 border-b bg-muted/30">
        {/* Drag Handle */}
        <button
          className="cursor-grab active:cursor-grabbing touch-none text-muted-foreground hover:text-foreground"
          onPointerDown={(e) => dragControls?.start(e)}
        >
          <GripVertical className="h-4 w-4" />
        </button>

        {/* Section Icon & Name */}
        <div className="flex items-center gap-2 flex-1 min-w-0">
          <div className="h-7 w-7 rounded bg-primary/10 flex items-center justify-center flex-shrink-0">
            <Icon className="h-4 w-4 text-primary" />
          </div>
          <span className="font-medium text-sm truncate capitalize">
            {sectionName.toLowerCase()}
          </span>
          {!section.isVisible && (
            <Badge variant="secondary" className="text-xs">
              Hidden
            </Badge>
          )}
        </div>

        {/* Quick Actions */}
        <div className="flex items-center gap-1 opacity-0 group-hover:opacity-100 transition-opacity">
          <Button
            variant="ghost"
            size="icon"
            className="h-7 w-7"
            onClick={(e) => {
              e.stopPropagation();
              onMoveUp?.();
            }}
            disabled={!canMoveUp}
          >
            <ChevronUp className="h-4 w-4" />
          </Button>
          <Button
            variant="ghost"
            size="icon"
            className="h-7 w-7"
            onClick={(e) => {
              e.stopPropagation();
              onMoveDown?.();
            }}
            disabled={!canMoveDown}
          >
            <ChevronDown className="h-4 w-4" />
          </Button>
          <Button
            variant="ghost"
            size="icon"
            className="h-7 w-7"
            onClick={(e) => {
              e.stopPropagation();
              onEdit?.();
            }}
          >
            <Edit2 className="h-4 w-4" />
          </Button>

          <DropdownMenu>
            <DropdownMenuTrigger asChild>
              <Button
                variant="ghost"
                size="icon"
                className="h-7 w-7"
                onClick={(e) => e.stopPropagation()}
              >
                <MoreHorizontal className="h-4 w-4" />
              </Button>
            </DropdownMenuTrigger>
            <DropdownMenuContent align="end">
              <DropdownMenuItem onClick={onEdit}>
                <Edit2 className="h-4 w-4 mr-2" />
                Edit Section
              </DropdownMenuItem>
              <DropdownMenuItem onClick={onToggleVisibility}>
                {section.isVisible ? (
                  <>
                    <EyeOff className="h-4 w-4 mr-2" />
                    Hide Section
                  </>
                ) : (
                  <>
                    <Eye className="h-4 w-4 mr-2" />
                    Show Section
                  </>
                )}
              </DropdownMenuItem>
              <DropdownMenuItem onClick={onDuplicate}>
                <Copy className="h-4 w-4 mr-2" />
                Duplicate
              </DropdownMenuItem>
              <DropdownMenuSeparator />
              <DropdownMenuItem onClick={onDelete} className="text-destructive focus:text-destructive">
                <Trash2 className="h-4 w-4 mr-2" />
                Delete
              </DropdownMenuItem>
            </DropdownMenuContent>
          </DropdownMenu>
        </div>
      </div>

      {/* Section Preview */}
      <div className="p-4">
        <SectionPreview section={section} />
      </div>
    </motion.div>
  );
}

interface SectionPreviewProps {
  section: PageSection;
}

function SectionPreview({ section }: SectionPreviewProps) {
  // Render a simplified preview based on section type
  const content = section.content as Record<string, unknown>;

  switch (section.sectionType) {
    case 'HERO':
      return (
        <div className="space-y-2">
          <h3 className="text-lg font-bold truncate">
            {(content.headline as string) || 'Hero Headline'}
          </h3>
          <p className="text-sm text-muted-foreground line-clamp-2">
            {(content.subheadline as string) || 'Hero subheadline text goes here...'}
          </p>
          <div className="flex gap-2">
            <div className="h-8 px-4 rounded bg-primary/20 flex items-center text-xs">
              {(content.primaryButtonText as string) || 'Primary CTA'}
            </div>
            {typeof content.secondaryButtonText === 'string' && content.secondaryButtonText && (
              <div className="h-8 px-4 rounded bg-muted flex items-center text-xs">
                {content.secondaryButtonText}
              </div>
            )}
          </div>
        </div>
      );

    case 'TEXT':
      return (
        <div className="space-y-1">
          {typeof content.title === 'string' && content.title && (
            <h4 className="font-medium">{content.title}</h4>
          )}
          <p className="text-sm text-muted-foreground line-clamp-3">
            {(content.body as string) || 'Text content goes here...'}
          </p>
        </div>
      );

    case 'FEATURES':
    case 'VALUE_PROPS':
      const features = (content.items as unknown[]) || [];
      return (
        <div className="grid grid-cols-3 gap-2">
          {features.slice(0, 3).map((_, index) => (
            <div key={index} className="p-2 rounded bg-muted/50 text-center">
              <div className="h-6 w-6 rounded bg-primary/20 mx-auto mb-1" />
              <span className="text-xs text-muted-foreground">Feature {index + 1}</span>
            </div>
          ))}
          {features.length > 3 && (
            <span className="text-xs text-muted-foreground">+{features.length - 3} more</span>
          )}
        </div>
      );

    case 'TESTIMONIALS':
      return (
        <div className="flex items-center gap-3">
          <div className="h-10 w-10 rounded-full bg-muted flex-shrink-0" />
          <div className="flex-1 min-w-0">
            <p className="text-sm text-muted-foreground italic line-clamp-2">
              "Great service and amazing results..."
            </p>
            <p className="text-xs font-medium mt-1">Customer Name</p>
          </div>
        </div>
      );

    case 'CTA':
      return (
        <div className="text-center py-2">
          <h4 className="font-medium mb-2">
            {(content.headline as string) || 'Ready to get started?'}
          </h4>
          <div className="inline-block h-8 px-6 rounded bg-primary/20 text-xs">
            {(content.buttonText as string) || 'Get Started'}
          </div>
        </div>
      );

    case 'CONTACT':
      return (
        <div className="flex gap-4">
          <div className="flex-1 space-y-2">
            <div className="h-8 rounded bg-muted" />
            <div className="h-8 rounded bg-muted" />
            <div className="h-16 rounded bg-muted" />
          </div>
          <div className="w-1/3 space-y-1 text-xs text-muted-foreground">
            <div className="flex items-center gap-1">
              <Mail className="h-3 w-3" />
              Email
            </div>
            <div className="flex items-center gap-1">
              <Phone className="h-3 w-3" />
              Phone
            </div>
          </div>
        </div>
      );

    case 'PRICING':
      return (
        <div className="flex gap-2">
          {[1, 2, 3].map((i) => (
            <div key={i} className="flex-1 p-2 rounded bg-muted/50 text-center">
              <div className="text-xs font-medium">Plan {i}</div>
              <div className="text-sm font-bold mt-1">$XX</div>
            </div>
          ))}
        </div>
      );

    default:
      return (
        <div className="h-16 rounded bg-muted/30 flex items-center justify-center">
          <span className="text-sm text-muted-foreground">
            {section.sectionType.replace(/_/g, ' ')} Section
          </span>
        </div>
      );
  }
}
