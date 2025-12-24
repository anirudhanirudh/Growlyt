'use client';

import * as React from 'react';
import { motion, Reorder, useDragControls } from 'framer-motion';
import { Plus, FileText } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Skeleton } from '@/components/ui/skeleton';
import { SectionBlock } from './SectionBlock';
import type { PageSection } from '@/types/models';
import { cn } from '@/lib/utils';

interface PageEditorCanvasProps {
  sections: PageSection[];
  isLoading?: boolean;
  selectedSectionId?: string | null;
  viewportMode?: 'desktop' | 'tablet' | 'mobile';
  onSelectSection?: (sectionId: string | null) => void;
  onEditSection?: (section: PageSection) => void;
  onDeleteSection?: (sectionId: string) => void;
  onDuplicateSection?: (section: PageSection) => void;
  onToggleSectionVisibility?: (sectionId: string) => void;
  onReorderSections?: (sectionOrder: { id: string; sortOrder: number }[]) => void;
  onAddSection?: () => void;
  className?: string;
}

interface DraggableSectionProps {
  section: PageSection;
  index: number;
  total: number;
  isSelected: boolean;
  onSelect: () => void;
  onEdit: () => void;
  onDelete: () => void;
  onDuplicate: () => void;
  onToggleVisibility: () => void;
  onMoveUp: () => void;
  onMoveDown: () => void;
}

function DraggableSection({
  section,
  index,
  total,
  isSelected,
  onSelect,
  onEdit,
  onDelete,
  onDuplicate,
  onToggleVisibility,
  onMoveUp,
  onMoveDown,
}: DraggableSectionProps) {
  const controls = useDragControls();

  return (
    <Reorder.Item value={section} dragControls={controls} dragListener={false}>
      <SectionBlock
        section={section}
        isSelected={isSelected}
        onSelect={onSelect}
        onEdit={onEdit}
        onDelete={onDelete}
        onDuplicate={onDuplicate}
        onToggleVisibility={onToggleVisibility}
        onMoveUp={onMoveUp}
        onMoveDown={onMoveDown}
        canMoveUp={index > 0}
        canMoveDown={index < total - 1}
        dragControls={controls}
      />
    </Reorder.Item>
  );
}

export function PageEditorCanvas({
  sections,
  isLoading = false,
  selectedSectionId,
  viewportMode = 'desktop',
  onSelectSection,
  onEditSection,
  onDeleteSection,
  onDuplicateSection,
  onToggleSectionVisibility,
  onReorderSections,
  onAddSection,
  className,
}: PageEditorCanvasProps) {
  const [orderedSections, setOrderedSections] = React.useState(sections);

  // Sync with external sections
  React.useEffect(() => {
    setOrderedSections(sections);
  }, [sections]);

  const handleReorder = (newOrder: PageSection[]) => {
    setOrderedSections(newOrder);
    const sectionOrder = newOrder.map((section, index) => ({
      id: section.id,
      sortOrder: index,
    }));
    onReorderSections?.(sectionOrder);
  };

  const handleMoveUp = (index: number) => {
    if (index === 0) return;
    const newOrder = [...orderedSections];
    [newOrder[index - 1], newOrder[index]] = [newOrder[index], newOrder[index - 1]];
    handleReorder(newOrder);
  };

  const handleMoveDown = (index: number) => {
    if (index === orderedSections.length - 1) return;
    const newOrder = [...orderedSections];
    [newOrder[index], newOrder[index + 1]] = [newOrder[index + 1], newOrder[index]];
    handleReorder(newOrder);
  };

  // Viewport width classes
  const viewportClasses = {
    desktop: 'max-w-full',
    tablet: 'max-w-2xl',
    mobile: 'max-w-sm',
  };

  if (isLoading) {
    return <PageEditorCanvasSkeleton viewportMode={viewportMode} />;
  }

  return (
    <div
      className={cn(
        'min-h-[600px] rounded-lg border bg-background transition-all duration-300',
        viewportClasses[viewportMode],
        'mx-auto',
        className
      )}
      onClick={() => onSelectSection?.(null)}
    >
      {/* Canvas Header */}
      <div className="flex items-center justify-between px-4 py-2 border-b bg-muted/30">
        <span className="text-sm text-muted-foreground">
          {orderedSections.length} section{orderedSections.length !== 1 ? 's' : ''}
        </span>
        <span className="text-xs text-muted-foreground capitalize">
          {viewportMode} Preview
        </span>
      </div>

      {/* Sections */}
      <div className="p-4">
        {orderedSections.length > 0 ? (
          <Reorder.Group
            axis="y"
            values={orderedSections}
            onReorder={handleReorder}
            className="space-y-3"
          >
            {orderedSections.map((section, index) => (
              <DraggableSection
                key={section.id}
                section={section}
                index={index}
                total={orderedSections.length}
                isSelected={selectedSectionId === section.id}
                onSelect={() => onSelectSection?.(section.id)}
                onEdit={() => onEditSection?.(section)}
                onDelete={() => onDeleteSection?.(section.id)}
                onDuplicate={() => onDuplicateSection?.(section)}
                onToggleVisibility={() => onToggleSectionVisibility?.(section.id)}
                onMoveUp={() => handleMoveUp(index)}
                onMoveDown={() => handleMoveDown(index)}
              />
            ))}
          </Reorder.Group>
        ) : (
          <div className="flex flex-col items-center justify-center py-16 text-center">
            <div className="h-16 w-16 rounded-full bg-muted flex items-center justify-center mb-4">
              <FileText className="h-8 w-8 text-muted-foreground/50" />
            </div>
            <h3 className="text-lg font-medium mb-2">No sections yet</h3>
            <p className="text-muted-foreground mb-4 max-w-sm">
              Start building your page by adding sections from the panel on the left.
            </p>
            <Button onClick={onAddSection}>
              <Plus className="h-4 w-4 mr-2" />
              Add First Section
            </Button>
          </div>
        )}

        {/* Add Section Button */}
        {orderedSections.length > 0 && (
          <motion.button
            className={cn(
              'w-full mt-4 py-3 border-2 border-dashed rounded-lg',
              'text-muted-foreground hover:text-primary hover:border-primary/50',
              'transition-colors flex items-center justify-center gap-2'
            )}
            onClick={(e) => {
              e.stopPropagation();
              onAddSection?.();
            }}
            whileHover={{ scale: 1.01 }}
            whileTap={{ scale: 0.99 }}
          >
            <Plus className="h-4 w-4" />
            Add Section
          </motion.button>
        )}
      </div>
    </div>
  );
}

interface PageEditorCanvasSkeletonProps {
  viewportMode?: 'desktop' | 'tablet' | 'mobile';
}

export function PageEditorCanvasSkeleton({ viewportMode = 'desktop' }: PageEditorCanvasSkeletonProps) {
  const viewportClasses = {
    desktop: 'max-w-full',
    tablet: 'max-w-2xl',
    mobile: 'max-w-sm',
  };

  return (
    <div className={cn('min-h-[600px] rounded-lg border bg-background', viewportClasses[viewportMode], 'mx-auto')}>
      <div className="flex items-center justify-between px-4 py-2 border-b bg-muted/30">
        <Skeleton className="h-4 w-24" />
        <Skeleton className="h-3 w-20" />
      </div>
      <div className="p-4 space-y-3">
        {[1, 2, 3].map((i) => (
          <div key={i} className="rounded-lg border p-4">
            <div className="flex items-center gap-2 mb-3">
              <Skeleton className="h-4 w-4" />
              <Skeleton className="h-7 w-7 rounded" />
              <Skeleton className="h-5 w-32" />
            </div>
            <Skeleton className="h-24 w-full" />
          </div>
        ))}
      </div>
    </div>
  );
}
