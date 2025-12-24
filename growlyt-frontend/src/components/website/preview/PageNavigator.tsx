'use client';

import * as React from 'react';
import { ChevronLeft, ChevronRight, FileText } from 'lucide-react';
import { Button } from '@/components/ui/button';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import type { PageListItem } from '@/types/models';
import { cn } from '@/lib/utils';

interface PageNavigatorProps {
  pages: PageListItem[];
  currentPageId: string;
  onChange: (pageId: string) => void;
  className?: string;
}

export function PageNavigator({
  pages,
  currentPageId,
  onChange,
  className,
}: PageNavigatorProps) {
  const currentIndex = pages.findIndex((p) => p.id === currentPageId);
  const currentPage = pages[currentIndex];
  const hasPrev = currentIndex > 0;
  const hasNext = currentIndex < pages.length - 1;

  const handlePrev = () => {
    if (hasPrev) {
      onChange(pages[currentIndex - 1].id);
    }
  };

  const handleNext = () => {
    if (hasNext) {
      onChange(pages[currentIndex + 1].id);
    }
  };

  return (
    <div className={cn('flex items-center gap-2', className)}>
      <Button
        variant="outline"
        size="icon"
        className="h-8 w-8"
        disabled={!hasPrev}
        onClick={handlePrev}
      >
        <ChevronLeft className="h-4 w-4" />
      </Button>

      <Select value={currentPageId} onValueChange={onChange}>
        <SelectTrigger className="w-48">
          <SelectValue>
            <div className="flex items-center gap-2">
              <FileText className="h-4 w-4 text-muted-foreground" />
              <span className="truncate">{currentPage?.title || 'Select page'}</span>
            </div>
          </SelectValue>
        </SelectTrigger>
        <SelectContent>
          {pages.map((page) => (
            <SelectItem key={page.id} value={page.id}>
              <div className="flex items-center gap-2">
                <FileText className="h-4 w-4 text-muted-foreground" />
                <span>{page.title}</span>
                {page.status === 'DRAFT' && (
                  <span className="text-xs text-muted-foreground">(Draft)</span>
                )}
              </div>
            </SelectItem>
          ))}
        </SelectContent>
      </Select>

      <Button
        variant="outline"
        size="icon"
        className="h-8 w-8"
        disabled={!hasNext}
        onClick={handleNext}
      >
        <ChevronRight className="h-4 w-4" />
      </Button>

      <span className="text-xs text-muted-foreground ml-2">
        {currentIndex + 1} / {pages.length}
      </span>
    </div>
  );
}
