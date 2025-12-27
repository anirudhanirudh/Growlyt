'use client';

import { useState } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Badge } from '@/components/ui/badge';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import {
  Popover,
  PopoverContent,
  PopoverTrigger,
} from '@/components/ui/popover';
import {
  Search,
  Filter,
  X,
  Flame,
  Thermometer,
  Snowflake,
  Tag,
} from 'lucide-react';
import type { LeadStatus, LeadSourceType, LeadTemperature, NurtureStatus } from '@/types/lead';

export interface LeadFiltersState {
  search: string;
  status?: LeadStatus;
  source?: LeadSourceType;
  temperature?: LeadTemperature;
  nurtureStatus?: NurtureStatus;
  tag?: string;
  dateFrom?: string;
  dateTo?: string;
}

interface LeadFiltersProps {
  filters: LeadFiltersState;
  onFiltersChange: (filters: LeadFiltersState) => void;
  availableTags?: string[];
}

const statusOptions: { value: LeadStatus; label: string }[] = [
  { value: 'NEW', label: 'New' },
  { value: 'CONTACTED', label: 'Contacted' },
  { value: 'ENGAGED', label: 'Engaged' },
  { value: 'QUALIFIED', label: 'Qualified' },
  { value: 'CONVERTED', label: 'Converted' },
  { value: 'LOST', label: 'Lost' },
  { value: 'WON', label: 'Won' },
];

const sourceOptions: { value: LeadSourceType; label: string }[] = [
  { value: 'ORGANIC', label: 'Organic' },
  { value: 'PAID_SEARCH', label: 'Paid Search' },
  { value: 'SOCIAL_MEDIA', label: 'Social Media' },
  { value: 'REFERRAL', label: 'Referral' },
  { value: 'EMAIL', label: 'Email' },
  { value: 'DIRECT', label: 'Direct' },
  { value: 'FORM', label: 'Form' },
  { value: 'IMPORT', label: 'Import' },
  { value: 'API', label: 'API' },
];

const temperatureOptions: { value: LeadTemperature; label: string; icon: typeof Flame }[] = [
  { value: 'HOT', label: 'Hot', icon: Flame },
  { value: 'WARM', label: 'Warm', icon: Thermometer },
  { value: 'COLD', label: 'Cold', icon: Snowflake },
];

const nurtureStatusOptions: { value: NurtureStatus; label: string }[] = [
  { value: 'NONE', label: 'Not Enrolled' },
  { value: 'ACTIVE', label: 'Active' },
  { value: 'PAUSED', label: 'Paused' },
  { value: 'COMPLETED', label: 'Completed' },
  { value: 'EXITED', label: 'Exited' },
];

export function LeadFilters({ filters, onFiltersChange, availableTags = [] }: LeadFiltersProps) {
  const [showAdvanced, setShowAdvanced] = useState(false);

  const updateFilter = (key: keyof LeadFiltersState, value: string | undefined) => {
    onFiltersChange({ ...filters, [key]: value });
  };

  const clearAllFilters = () => {
    onFiltersChange({ search: '' });
  };

  const activeFilterCount = [
    filters.status,
    filters.source,
    filters.temperature,
    filters.nurtureStatus,
    filters.tag,
    filters.dateFrom,
    filters.dateTo,
  ].filter(Boolean).length;

  return (
    <div className="space-y-4">
      <div className="flex flex-col sm:flex-row gap-3">
        {/* Search */}
        <div className="relative flex-1">
          <Search className="absolute left-3 top-1/2 -translate-y-1/2 h-4 w-4 text-muted-foreground" />
          <Input
            placeholder="Search leads by name, email, or company..."
            value={filters.search}
            onChange={(e) => updateFilter('search', e.target.value)}
            className="pl-9"
          />
        </div>

        {/* Status */}
        <Select
          value={filters.status || 'all'}
          onValueChange={(value) => updateFilter('status', value === 'all' ? undefined : value as LeadStatus)}
        >
          <SelectTrigger className="w-[140px]">
            <SelectValue placeholder="Status" />
          </SelectTrigger>
          <SelectContent>
            <SelectItem value="all">All Status</SelectItem>
            {statusOptions.map((option) => (
              <SelectItem key={option.value} value={option.value}>
                {option.label}
              </SelectItem>
            ))}
          </SelectContent>
        </Select>

        {/* Temperature */}
        <Select
          value={filters.temperature || 'all'}
          onValueChange={(value) => updateFilter('temperature', value === 'all' ? undefined : value as LeadTemperature)}
        >
          <SelectTrigger className="w-[140px]">
            <SelectValue placeholder="Temperature" />
          </SelectTrigger>
          <SelectContent>
            <SelectItem value="all">All Temps</SelectItem>
            {temperatureOptions.map((option) => {
              const Icon = option.icon;
              return (
                <SelectItem key={option.value} value={option.value}>
                  <div className="flex items-center gap-2">
                    <Icon className="h-4 w-4" />
                    {option.label}
                  </div>
                </SelectItem>
              );
            })}
          </SelectContent>
        </Select>

        {/* Advanced Filters */}
        <Popover open={showAdvanced} onOpenChange={setShowAdvanced}>
          <PopoverTrigger asChild>
            <Button variant="outline" className="gap-2">
              <Filter className="h-4 w-4" />
              Filters
              {activeFilterCount > 0 && (
                <Badge variant="secondary" className="ml-1 h-5 w-5 rounded-full p-0 text-xs">
                  {activeFilterCount}
                </Badge>
              )}
            </Button>
          </PopoverTrigger>
          <PopoverContent className="w-80" align="end">
            <div className="space-y-4">
              <h4 className="font-medium">Advanced Filters</h4>

              {/* Source */}
              <div className="space-y-2">
                <label className="text-sm font-medium">Source</label>
                <Select
                  value={filters.source || 'all'}
                  onValueChange={(value) => updateFilter('source', value === 'all' ? undefined : value as LeadSourceType)}
                >
                  <SelectTrigger>
                    <SelectValue placeholder="All Sources" />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="all">All Sources</SelectItem>
                    {sourceOptions.map((option) => (
                      <SelectItem key={option.value} value={option.value}>
                        {option.label}
                      </SelectItem>
                    ))}
                  </SelectContent>
                </Select>
              </div>

              {/* Nurture Status */}
              <div className="space-y-2">
                <label className="text-sm font-medium">Nurture Status</label>
                <Select
                  value={filters.nurtureStatus || 'all'}
                  onValueChange={(value) => updateFilter('nurtureStatus', value === 'all' ? undefined : value as NurtureStatus)}
                >
                  <SelectTrigger>
                    <SelectValue placeholder="All Statuses" />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="all">All Statuses</SelectItem>
                    {nurtureStatusOptions.map((option) => (
                      <SelectItem key={option.value} value={option.value}>
                        {option.label}
                      </SelectItem>
                    ))}
                  </SelectContent>
                </Select>
              </div>

              {/* Tags */}
              {availableTags.length > 0 && (
                <div className="space-y-2">
                  <label className="text-sm font-medium">Tag</label>
                  <Select
                    value={filters.tag || 'all'}
                    onValueChange={(value) => updateFilter('tag', value === 'all' ? undefined : value)}
                  >
                    <SelectTrigger>
                      <SelectValue placeholder="All Tags" />
                    </SelectTrigger>
                    <SelectContent>
                      <SelectItem value="all">All Tags</SelectItem>
                      {availableTags.map((tag) => (
                        <SelectItem key={tag} value={tag}>
                          <div className="flex items-center gap-2">
                            <Tag className="h-3 w-3" />
                            {tag}
                          </div>
                        </SelectItem>
                      ))}
                    </SelectContent>
                  </Select>
                </div>
              )}

              {/* Date Range */}
              <div className="space-y-2">
                <label className="text-sm font-medium">Created Date</label>
                <div className="grid grid-cols-2 gap-2">
                  <Input
                    type="date"
                    placeholder="From"
                    value={filters.dateFrom || ''}
                    onChange={(e) => updateFilter('dateFrom', e.target.value || undefined)}
                  />
                  <Input
                    type="date"
                    placeholder="To"
                    value={filters.dateTo || ''}
                    onChange={(e) => updateFilter('dateTo', e.target.value || undefined)}
                  />
                </div>
              </div>

              <div className="flex justify-end gap-2 pt-2 border-t">
                <Button variant="ghost" size="sm" onClick={clearAllFilters}>
                  Clear All
                </Button>
                <Button size="sm" onClick={() => setShowAdvanced(false)}>
                  Apply
                </Button>
              </div>
            </div>
          </PopoverContent>
        </Popover>
      </div>

      {/* Active Filters */}
      <AnimatePresence>
        {activeFilterCount > 0 && (
          <motion.div
            initial={{ opacity: 0, height: 0 }}
            animate={{ opacity: 1, height: 'auto' }}
            exit={{ opacity: 0, height: 0 }}
            className="flex flex-wrap gap-2"
          >
            {filters.status && (
              <Badge variant="secondary" className="gap-1">
                Status: {statusOptions.find(s => s.value === filters.status)?.label}
                <button onClick={() => updateFilter('status', undefined)}>
                  <X className="h-3 w-3" />
                </button>
              </Badge>
            )}
            {filters.source && (
              <Badge variant="secondary" className="gap-1">
                Source: {sourceOptions.find(s => s.value === filters.source)?.label}
                <button onClick={() => updateFilter('source', undefined)}>
                  <X className="h-3 w-3" />
                </button>
              </Badge>
            )}
            {filters.temperature && (
              <Badge variant="secondary" className="gap-1">
                Temp: {filters.temperature}
                <button onClick={() => updateFilter('temperature', undefined)}>
                  <X className="h-3 w-3" />
                </button>
              </Badge>
            )}
            {filters.nurtureStatus && (
              <Badge variant="secondary" className="gap-1">
                Nurture: {nurtureStatusOptions.find(s => s.value === filters.nurtureStatus)?.label}
                <button onClick={() => updateFilter('nurtureStatus', undefined)}>
                  <X className="h-3 w-3" />
                </button>
              </Badge>
            )}
            {filters.tag && (
              <Badge variant="secondary" className="gap-1">
                Tag: {filters.tag}
                <button onClick={() => updateFilter('tag', undefined)}>
                  <X className="h-3 w-3" />
                </button>
              </Badge>
            )}
            {(filters.dateFrom || filters.dateTo) && (
              <Badge variant="secondary" className="gap-1">
                Date: {filters.dateFrom || '*'} - {filters.dateTo || '*'}
                <button onClick={() => { updateFilter('dateFrom', undefined); updateFilter('dateTo', undefined); }}>
                  <X className="h-3 w-3" />
                </button>
              </Badge>
            )}
            <Button variant="ghost" size="sm" className="h-6 px-2" onClick={clearAllFilters}>
              Clear all
            </Button>
          </motion.div>
        )}
      </AnimatePresence>
    </div>
  );
}
