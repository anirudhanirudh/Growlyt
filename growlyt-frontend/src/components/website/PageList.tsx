'use client';

import * as React from 'react';
import { motion, Reorder, useDragControls } from 'framer-motion';
import {
  GripVertical,
  FileText,
  Eye,
  Edit2,
  MoreHorizontal,
  Trash2,
  Copy,
  ArrowUpRight,
  ChevronRight,
  ChevronDown,
  Home,
  Info,
  Phone,
  Briefcase,
  DollarSign,
  Users,
  BookOpen,
  Plus,
  CheckCircle2,
  Clock,
  Archive,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from '@/components/ui/dropdown-menu';
import {
  AlertDialog,
  AlertDialogAction,
  AlertDialogCancel,
  AlertDialogContent,
  AlertDialogDescription,
  AlertDialogFooter,
  AlertDialogHeader,
  AlertDialogTitle,
} from '@/components/ui/alert-dialog';
import type { PageListItem, PageStatus } from '@/types/models';
import { cn } from '@/lib/utils';

interface PageListProps {
  pages: PageListItem[];
  isLoading?: boolean;
  websiteId: string;
  onEdit?: (page: PageListItem) => void;
  onPreview?: (page: PageListItem) => void;
  onDelete?: (page: PageListItem) => void;
  onDuplicate?: (page: PageListItem) => void;
  onPublish?: (page: PageListItem) => void;
  onUnpublish?: (page: PageListItem) => void;
  onReorder?: (pageOrder: { id: string; sortOrder: number }[]) => void;
  onAddPage?: () => void;
  className?: string;
}

const pageTypeIcons: Record<string, React.ElementType> = {
  HOME: Home,
  ABOUT: Info,
  CONTACT: Phone,
  SERVICES: Briefcase,
  PRICING: DollarSign,
  TEAM: Users,
  BLOG: BookOpen,
  BLOG_POST: FileText,
  CUSTOM: FileText,
};

const statusConfig: Record<PageStatus, { label: string; icon: React.ElementType; className: string }> = {
  DRAFT: {
    label: 'Draft',
    icon: Clock,
    className: 'bg-muted text-muted-foreground',
  },
  PUBLISHED: {
    label: 'Published',
    icon: CheckCircle2,
    className: 'bg-green-100 text-green-700 dark:bg-green-900/30 dark:text-green-400',
  },
  ARCHIVED: {
    label: 'Archived',
    icon: Archive,
    className: 'bg-muted text-muted-foreground',
  },
};

interface PageRowProps {
  page: PageListItem;
  websiteId: string;
  onEdit?: (page: PageListItem) => void;
  onPreview?: (page: PageListItem) => void;
  onDelete?: (page: PageListItem) => void;
  onDuplicate?: (page: PageListItem) => void;
  onPublish?: (page: PageListItem) => void;
  onUnpublish?: (page: PageListItem) => void;
  isDragging?: boolean;
  dragControls?: ReturnType<typeof useDragControls>;
}

function PageRow({
  page,
  websiteId,
  onEdit,
  onPreview,
  onDelete,
  onDuplicate,
  onPublish,
  onUnpublish,
  isDragging,
  dragControls,
}: PageRowProps) {
  const status = statusConfig[page.status];
  const StatusIcon = status.icon;
  const TypeIcon = pageTypeIcons[page.pageType] || FileText;

  return (
    <motion.div
      className={cn(
        'flex items-center gap-4 px-4 py-3 bg-card border rounded-lg transition-all',
        isDragging && 'shadow-lg ring-2 ring-primary'
      )}
      whileHover={{ scale: 1.005 }}
      transition={{ duration: 0.1 }}
    >
      {/* Drag Handle */}
      <button
        className="cursor-grab active:cursor-grabbing touch-none text-muted-foreground hover:text-foreground"
        onPointerDown={(e) => dragControls?.start(e)}
      >
        <GripVertical className="h-5 w-5" />
      </button>

      {/* Page Type Icon */}
      <div className="h-10 w-10 rounded-lg bg-muted flex items-center justify-center flex-shrink-0">
        <TypeIcon className="h-5 w-5 text-muted-foreground" />
      </div>

      {/* Page Info */}
      <div className="flex-1 min-w-0">
        <div className="flex items-center gap-2">
          <h3 className="font-medium truncate">{page.title}</h3>
          {page.isInNavigation && (
            <Badge variant="outline" className="text-xs">
              In Nav
            </Badge>
          )}
        </div>
        <p className="text-sm text-muted-foreground truncate">/{page.slug}</p>
      </div>

      {/* Page Type */}
      <div className="hidden md:block w-24">
        <span className="text-sm text-muted-foreground capitalize">
          {page.pageType.toLowerCase().replace('_', ' ')}
        </span>
      </div>

      {/* Status */}
      <div className="hidden sm:block">
        <Badge className={cn('gap-1', status.className)}>
          <StatusIcon className="h-3 w-3" />
          {status.label}
        </Badge>
      </div>

      {/* Section Count */}
      <div className="hidden lg:block w-20 text-right">
        <span className="text-sm text-muted-foreground">
          {page.sectionCount || 0} sections
        </span>
      </div>

      {/* Actions */}
      <div className="flex items-center gap-1">
        <Button
          variant="ghost"
          size="icon"
          className="h-8 w-8"
          onClick={() => onEdit?.(page)}
        >
          <Edit2 className="h-4 w-4" />
        </Button>
        <Button
          variant="ghost"
          size="icon"
          className="h-8 w-8"
          onClick={() => onPreview?.(page)}
        >
          <Eye className="h-4 w-4" />
        </Button>

        <DropdownMenu>
          <DropdownMenuTrigger asChild>
            <Button variant="ghost" size="icon" className="h-8 w-8">
              <MoreHorizontal className="h-4 w-4" />
            </Button>
          </DropdownMenuTrigger>
          <DropdownMenuContent align="end" className="w-48">
            <DropdownMenuItem onClick={() => onEdit?.(page)}>
              <Edit2 className="h-4 w-4 mr-2" />
              Edit Page
            </DropdownMenuItem>
            <DropdownMenuItem onClick={() => onPreview?.(page)}>
              <Eye className="h-4 w-4 mr-2" />
              Preview
            </DropdownMenuItem>
            <DropdownMenuSeparator />
            {page.status === 'DRAFT' ? (
              <DropdownMenuItem onClick={() => onPublish?.(page)}>
                <CheckCircle2 className="h-4 w-4 mr-2" />
                Publish
              </DropdownMenuItem>
            ) : page.status === 'PUBLISHED' ? (
              <DropdownMenuItem onClick={() => onUnpublish?.(page)}>
                <Clock className="h-4 w-4 mr-2" />
                Unpublish
              </DropdownMenuItem>
            ) : null}
            <DropdownMenuItem onClick={() => onDuplicate?.(page)}>
              <Copy className="h-4 w-4 mr-2" />
              Duplicate
            </DropdownMenuItem>
            <DropdownMenuSeparator />
            <DropdownMenuItem
              onClick={() => onDelete?.(page)}
              className="text-destructive focus:text-destructive"
            >
              <Trash2 className="h-4 w-4 mr-2" />
              Delete
            </DropdownMenuItem>
          </DropdownMenuContent>
        </DropdownMenu>
      </div>
    </motion.div>
  );
}

function DraggablePageItem({
  page,
  ...props
}: Omit<PageRowProps, 'dragControls'>) {
  const controls = useDragControls();

  return (
    <Reorder.Item value={page} dragControls={controls} dragListener={false}>
      <PageRow page={page} {...props} dragControls={controls} />
    </Reorder.Item>
  );
}

export function PageList({
  pages,
  isLoading = false,
  websiteId,
  onEdit,
  onPreview,
  onDelete,
  onDuplicate,
  onPublish,
  onUnpublish,
  onReorder,
  onAddPage,
  className,
}: PageListProps) {
  const [orderedPages, setOrderedPages] = React.useState(pages);
  const [deleteConfirm, setDeleteConfirm] = React.useState<PageListItem | null>(null);

  // Sync with external pages
  React.useEffect(() => {
    setOrderedPages(pages);
  }, [pages]);

  const handleReorder = (newOrder: PageListItem[]) => {
    setOrderedPages(newOrder);
    // Create the page order array with updated sort orders
    const pageOrder = newOrder.map((page, index) => ({
      id: page.id,
      sortOrder: index,
    }));
    onReorder?.(pageOrder);
  };

  const handleDelete = (page: PageListItem) => {
    setDeleteConfirm(page);
  };

  const confirmDelete = () => {
    if (deleteConfirm) {
      onDelete?.(deleteConfirm);
      setDeleteConfirm(null);
    }
  };

  if (isLoading) {
    return <PageListSkeleton />;
  }

  return (
    <div className={cn('space-y-4', className)}>
      {/* Header */}
      <div className="flex items-center justify-between">
        <div>
          <h2 className="text-lg font-semibold">Pages</h2>
          <p className="text-sm text-muted-foreground">
            {pages.length} page{pages.length !== 1 ? 's' : ''} - Drag to reorder
          </p>
        </div>
        <Button onClick={onAddPage}>
          <Plus className="h-4 w-4 mr-2" />
          Add Page
        </Button>
      </div>

      {/* Page List */}
      {orderedPages.length > 0 ? (
        <Reorder.Group axis="y" values={orderedPages} onReorder={handleReorder} className="space-y-2">
          {orderedPages.map((page) => (
            <DraggablePageItem
              key={page.id}
              page={page}
              websiteId={websiteId}
              onEdit={onEdit}
              onPreview={onPreview}
              onDelete={handleDelete}
              onDuplicate={onDuplicate}
              onPublish={onPublish}
              onUnpublish={onUnpublish}
            />
          ))}
        </Reorder.Group>
      ) : (
        <div className="text-center py-12 border rounded-lg">
          <FileText className="h-12 w-12 mx-auto text-muted-foreground/30 mb-4" />
          <h3 className="text-lg font-medium mb-2">No pages yet</h3>
          <p className="text-muted-foreground mb-4">
            Get started by creating your first page.
          </p>
          <Button onClick={onAddPage}>
            <Plus className="h-4 w-4 mr-2" />
            Create First Page
          </Button>
        </div>
      )}

      {/* Delete Confirmation Dialog */}
      <AlertDialog open={!!deleteConfirm} onOpenChange={(open) => !open && setDeleteConfirm(null)}>
        <AlertDialogContent>
          <AlertDialogHeader>
            <AlertDialogTitle>Delete Page</AlertDialogTitle>
            <AlertDialogDescription>
              Are you sure you want to delete "{deleteConfirm?.title}"? This action cannot be undone.
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel>Cancel</AlertDialogCancel>
            <AlertDialogAction
              onClick={confirmDelete}
              className="bg-destructive text-destructive-foreground hover:bg-destructive/90"
            >
              Delete Page
            </AlertDialogAction>
          </AlertDialogFooter>
        </AlertDialogContent>
      </AlertDialog>
    </div>
  );
}

export function PageListSkeleton() {
  return (
    <div className="space-y-4">
      <div className="flex items-center justify-between">
        <div>
          <Skeleton className="h-6 w-20 mb-1" />
          <Skeleton className="h-4 w-32" />
        </div>
        <Skeleton className="h-10 w-28" />
      </div>
      <div className="space-y-2">
        {[1, 2, 3, 4, 5].map((i) => (
          <div key={i} className="flex items-center gap-4 px-4 py-3 border rounded-lg">
            <Skeleton className="h-5 w-5" />
            <Skeleton className="h-10 w-10 rounded-lg" />
            <div className="flex-1">
              <Skeleton className="h-5 w-3/4 mb-1" />
              <Skeleton className="h-4 w-1/3" />
            </div>
            <Skeleton className="h-5 w-16" />
            <Skeleton className="h-5 w-20" />
            <div className="flex gap-1">
              <Skeleton className="h-8 w-8" />
              <Skeleton className="h-8 w-8" />
              <Skeleton className="h-8 w-8" />
            </div>
          </div>
        ))}
      </div>
    </div>
  );
}
