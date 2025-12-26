'use client';

import { cn } from '@/lib/utils';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import { Search, X, Filter, Wand2 } from 'lucide-react';
import type { SeoIssueSeverity, SeoIssueStatus } from '@/types/seo';
import type { IssueFilters } from '@/stores/seoStore';

interface IssueFiltersBarProps {
  filters: IssueFilters;
  onFilterChange: (filters: Partial<IssueFilters>) => void;
  onClearFilters: () => void;
  selectedCount?: number;
  onBulkAction?: (action: 'fix' | 'ignore' | 'wont_fix') => void;
  className?: string;
}

const severityOptions: { value: SeoIssueSeverity | 'ALL'; label: string }[] = [
  { value: 'ALL', label: 'All Severities' },
  { value: 'CRITICAL', label: 'Critical' },
  { value: 'HIGH', label: 'High' },
  { value: 'MEDIUM', label: 'Medium' },
  { value: 'LOW', label: 'Low' },
  { value: 'INFO', label: 'Info' },
];

const statusOptions: { value: SeoIssueStatus | 'ALL'; label: string }[] = [
  { value: 'ALL', label: 'All Statuses' },
  { value: 'OPEN', label: 'Open' },
  { value: 'IN_PROGRESS', label: 'In Progress' },
  { value: 'FIXED', label: 'Fixed' },
  { value: 'IGNORED', label: 'Ignored' },
  { value: 'WONT_FIX', label: "Won't Fix" },
];

const categoryOptions = [
  { value: 'ALL', label: 'All Categories' },
  { value: 'TECHNICAL', label: 'Technical' },
  { value: 'CONTENT', label: 'Content' },
  { value: 'PERFORMANCE', label: 'Performance' },
  { value: 'MOBILE', label: 'Mobile' },
  { value: 'SECURITY', label: 'Security' },
  { value: 'ACCESSIBILITY', label: 'Accessibility' },
];

export function IssueFiltersBar({
  filters,
  onFilterChange,
  onClearFilters,
  selectedCount = 0,
  onBulkAction,
  className,
}: IssueFiltersBarProps) {
  const hasActiveFilters =
    filters.search ||
    filters.severity ||
    filters.status ||
    filters.category ||
    filters.autoFixable !== undefined;

  return (
    <div className={cn('space-y-4', className)}>
      {/* Search and Filters Row */}
      <div className="flex flex-col gap-3 md:flex-row md:items-center">
        {/* Search */}
        <div className="relative flex-1 max-w-md">
          <Search className="absolute left-3 top-1/2 transform -translate-y-1/2 h-4 w-4 text-muted-foreground" />
          <Input
            placeholder="Search issues..."
            value={filters.search}
            onChange={(e) => onFilterChange({ search: e.target.value })}
            className="pl-9"
          />
        </div>

        {/* Severity Filter */}
        <Select
          value={filters.severity || 'ALL'}
          onValueChange={(value) =>
            onFilterChange({
              severity: value === 'ALL' ? undefined : (value as SeoIssueSeverity),
            })
          }
        >
          <SelectTrigger className="w-[150px]">
            <SelectValue placeholder="Severity" />
          </SelectTrigger>
          <SelectContent>
            {severityOptions.map((option) => (
              <SelectItem key={option.value} value={option.value}>
                {option.label}
              </SelectItem>
            ))}
          </SelectContent>
        </Select>

        {/* Status Filter */}
        <Select
          value={filters.status || 'ALL'}
          onValueChange={(value) =>
            onFilterChange({
              status: value === 'ALL' ? undefined : (value as SeoIssueStatus),
            })
          }
        >
          <SelectTrigger className="w-[150px]">
            <SelectValue placeholder="Status" />
          </SelectTrigger>
          <SelectContent>
            {statusOptions.map((option) => (
              <SelectItem key={option.value} value={option.value}>
                {option.label}
              </SelectItem>
            ))}
          </SelectContent>
        </Select>

        {/* Category Filter */}
        <Select
          value={filters.category || 'ALL'}
          onValueChange={(value) =>
            onFilterChange({
              category: value === 'ALL' ? undefined : value,
            })
          }
        >
          <SelectTrigger className="w-[150px]">
            <SelectValue placeholder="Category" />
          </SelectTrigger>
          <SelectContent>
            {categoryOptions.map((option) => (
              <SelectItem key={option.value} value={option.value}>
                {option.label}
              </SelectItem>
            ))}
          </SelectContent>
        </Select>

        {/* Auto-fixable Toggle */}
        <Button
          variant={filters.autoFixable ? 'secondary' : 'outline'}
          size="sm"
          onClick={() =>
            onFilterChange({
              autoFixable: filters.autoFixable ? undefined : true,
            })
          }
          className="gap-2"
        >
          <Wand2 className="h-4 w-4" />
          Auto-fixable
        </Button>

        {/* Clear Filters */}
        {hasActiveFilters && (
          <Button
            variant="ghost"
            size="sm"
            onClick={onClearFilters}
            className="gap-1"
          >
            <X className="h-4 w-4" />
            Clear
          </Button>
        )}
      </div>

      {/* Bulk Actions Row (when items selected) */}
      {selectedCount > 0 && onBulkAction && (
        <div className="flex items-center gap-3 p-3 bg-muted/50 rounded-lg border">
          <span className="text-sm font-medium">
            {selectedCount} issue{selectedCount > 1 ? 's' : ''} selected
          </span>
          <div className="flex gap-2">
            <Button
              variant="outline"
              size="sm"
              onClick={() => onBulkAction('fix')}
            >
              Mark as Fixed
            </Button>
            <Button
              variant="outline"
              size="sm"
              onClick={() => onBulkAction('ignore')}
            >
              Ignore
            </Button>
            <Button
              variant="outline"
              size="sm"
              onClick={() => onBulkAction('wont_fix')}
            >
              Won't Fix
            </Button>
          </div>
        </div>
      )}
    </div>
  );
}
