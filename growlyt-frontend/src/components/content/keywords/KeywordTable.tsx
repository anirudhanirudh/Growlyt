'use client';

import { useState } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from '@/components/ui/table';
import { Button } from '@/components/ui/button';
import { Checkbox } from '@/components/ui/checkbox';
import { Input } from '@/components/ui/input';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from '@/components/ui/dropdown-menu';
import { Skeleton } from '@/components/ui/skeleton';
import { Badge } from '@/components/ui/badge';
import { IntentBadge } from '../shared/IntentBadge';
import { PriorityBadge } from '../shared/PriorityBadge';
import { DifficultyMeter } from '../shared/DifficultyMeter';
import { EmptyContentState } from '../shared/EmptyContentState';
import {
  Search,
  Filter,
  MoreHorizontal,
  TrendingUp,
  TrendingDown,
  Minus,
  Eye,
  FileText,
  Trash2,
  ArrowUpDown,
  ChevronUp,
  ChevronDown,
  Target,
  Star,
} from 'lucide-react';
import { formatNumber } from '@/lib/utils';
import { useContentStore } from '@/stores/contentStore';
import { useUpdateKeyword, useDeleteKeyword } from '@/hooks/useContent';
import type { Keyword, SearchIntent, KeywordPriority } from '@/types/content';

interface KeywordTableProps {
  keywords: Keyword[];
  isLoading?: boolean;
  onKeywordClick?: (keyword: Keyword) => void;
  onCreateBrief?: (keyword: Keyword) => void;
}

type SortField = 'keyword' | 'searchVolume' | 'keywordDifficulty' | 'cpc' | 'serpPosition';
type SortDirection = 'asc' | 'desc';

export function KeywordTable({
  keywords,
  isLoading,
  onKeywordClick,
  onCreateBrief,
}: KeywordTableProps) {
  const [sortField, setSortField] = useState<SortField>('searchVolume');
  const [sortDirection, setSortDirection] = useState<SortDirection>('desc');
  const [searchQuery, setSearchQuery] = useState('');
  const [intentFilter, setIntentFilter] = useState<SearchIntent | 'all'>('all');
  const [priorityFilter, setPriorityFilter] = useState<KeywordPriority | 'all'>('all');

  const selectedKeywords = useContentStore((s) => s.selectedKeywords);
  const setSelectedKeywords = useContentStore((s) => s.setSelectedKeywords);
  const toggleKeywordSelection = useContentStore((s) => s.toggleKeywordSelection);

  const updateKeyword = useUpdateKeyword();
  const deleteKeyword = useDeleteKeyword();

  const handleSort = (field: SortField) => {
    if (sortField === field) {
      setSortDirection(sortDirection === 'asc' ? 'desc' : 'asc');
    } else {
      setSortField(field);
      setSortDirection('desc');
    }
  };

  const filteredKeywords = keywords
    .filter((k) => {
      if (searchQuery && !k.keyword.toLowerCase().includes(searchQuery.toLowerCase())) {
        return false;
      }
      if (intentFilter !== 'all' && k.searchIntent !== intentFilter) {
        return false;
      }
      if (priorityFilter !== 'all' && k.priority !== priorityFilter) {
        return false;
      }
      return true;
    })
    .sort((a, b) => {
      let comparison = 0;
      switch (sortField) {
        case 'keyword':
          comparison = a.keyword.localeCompare(b.keyword);
          break;
        case 'searchVolume':
          comparison = (a.searchVolume ?? 0) - (b.searchVolume ?? 0);
          break;
        case 'keywordDifficulty':
          comparison = (a.keywordDifficulty ?? 0) - (b.keywordDifficulty ?? 0);
          break;
        case 'cpc':
          comparison = (a.cpc ?? 0) - (b.cpc ?? 0);
          break;
        case 'serpPosition':
          comparison = (a.serpPosition || 101) - (b.serpPosition || 101);
          break;
      }
      return sortDirection === 'asc' ? comparison : -comparison;
    });

  const allSelected = filteredKeywords.length > 0 && filteredKeywords.every((k) => selectedKeywords.includes(k.id));
  const someSelected = selectedKeywords.length > 0 && !allSelected;

  const handleSelectAll = () => {
    if (allSelected) {
      setSelectedKeywords([]);
    } else {
      setSelectedKeywords(filteredKeywords.map((k) => k.id));
    }
  };

  const handleToggleTracking = async (keyword: Keyword) => {
    await updateKeyword.mutateAsync({
      keywordId: keyword.id,
      data: { isTracked: !keyword.isTracked },
    });
  };

  const handleDelete = async (keyword: Keyword) => {
    await deleteKeyword.mutateAsync(keyword.id);
  };

  const getTrendIcon = (trend: string) => {
    switch (trend) {
      case 'UP':
        return <TrendingUp className="h-4 w-4 text-emerald-500" />;
      case 'DOWN':
        return <TrendingDown className="h-4 w-4 text-red-500" />;
      default:
        return <Minus className="h-4 w-4 text-gray-400" />;
    }
  };

  const SortButton = ({ field, children }: { field: SortField; children: React.ReactNode }) => (
    <Button
      variant="ghost"
      size="sm"
      className="-ml-3 h-8 data-[state=open]:bg-accent"
      onClick={() => handleSort(field)}
    >
      {children}
      {sortField === field ? (
        sortDirection === 'asc' ? (
          <ChevronUp className="ml-1 h-3 w-3" />
        ) : (
          <ChevronDown className="ml-1 h-3 w-3" />
        )
      ) : (
        <ArrowUpDown className="ml-1 h-3 w-3 opacity-50" />
      )}
    </Button>
  );

  if (isLoading) {
    return (
      <div className="space-y-4">
        {/* Filters skeleton */}
        <div className="flex gap-3">
          <Skeleton className="h-10 w-64" />
          <Skeleton className="h-10 w-32" />
          <Skeleton className="h-10 w-32" />
        </div>
        {/* Table skeleton */}
        <div className="rounded-lg border">
          <div className="p-4 space-y-3">
            {Array.from({ length: 5 }).map((_, i) => (
              <div key={i} className="flex items-center gap-4">
                <Skeleton className="h-5 w-5 rounded" />
                <Skeleton className="h-5 flex-1" />
                <Skeleton className="h-5 w-20" />
                <Skeleton className="h-5 w-16" />
                <Skeleton className="h-5 w-24" />
              </div>
            ))}
          </div>
        </div>
      </div>
    );
  }

  return (
    <div className="space-y-4">
      {/* Filters */}
      <div className="flex flex-wrap items-center gap-3">
        <div className="relative flex-1 min-w-[200px] max-w-sm">
          <Search className="absolute left-3 top-1/2 -translate-y-1/2 h-4 w-4 text-muted-foreground" />
          <Input
            placeholder="Search keywords..."
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            className="pl-9"
          />
        </div>
        <Select value={intentFilter} onValueChange={(v) => setIntentFilter(v as SearchIntent | 'all')}>
          <SelectTrigger className="w-[160px]">
            <Filter className="mr-2 h-4 w-4" />
            <SelectValue placeholder="Intent" />
          </SelectTrigger>
          <SelectContent>
            <SelectItem value="all">All Intents</SelectItem>
            <SelectItem value="INFORMATIONAL">Informational</SelectItem>
            <SelectItem value="COMMERCIAL">Commercial</SelectItem>
            <SelectItem value="TRANSACTIONAL">Transactional</SelectItem>
            <SelectItem value="NAVIGATIONAL">Navigational</SelectItem>
          </SelectContent>
        </Select>
        <Select value={priorityFilter} onValueChange={(v) => setPriorityFilter(v as KeywordPriority | 'all')}>
          <SelectTrigger className="w-[150px]">
            <Target className="mr-2 h-4 w-4" />
            <SelectValue placeholder="Priority" />
          </SelectTrigger>
          <SelectContent>
            <SelectItem value="all">All Priorities</SelectItem>
            <SelectItem value="QUICK_WIN">Quick Win</SelectItem>
            <SelectItem value="AUTHORITY_BUILDER">Authority</SelectItem>
            <SelectItem value="LONG_TERM">Long Term</SelectItem>
            <SelectItem value="MONITOR">Monitor</SelectItem>
          </SelectContent>
        </Select>
        {selectedKeywords.length > 0 && (
          <motion.div
            initial={{ opacity: 0, scale: 0.9 }}
            animate={{ opacity: 1, scale: 1 }}
            className="flex items-center gap-2"
          >
            <Badge variant="secondary">{selectedKeywords.length} selected</Badge>
            <Button variant="outline" size="sm" onClick={() => setSelectedKeywords([])}>
              Clear
            </Button>
          </motion.div>
        )}
      </div>

      {/* Table */}
      {filteredKeywords.length === 0 ? (
        <EmptyContentState
          icon={Search}
          title="No keywords found"
          description={searchQuery || intentFilter !== 'all' || priorityFilter !== 'all'
            ? "Try adjusting your filters or search query"
            : "Start by running keyword research to discover opportunities"
          }
        />
      ) : (
        <div className="rounded-lg border">
          <Table>
            <TableHeader>
              <TableRow>
                <TableHead className="w-12">
                  <Checkbox
                    checked={allSelected}
                    onCheckedChange={handleSelectAll}
                    aria-label="Select all"
                    className={someSelected ? 'data-[state=checked]:bg-primary/50' : ''}
                  />
                </TableHead>
                <TableHead>
                  <SortButton field="keyword">Keyword</SortButton>
                </TableHead>
                <TableHead className="text-right">
                  <SortButton field="searchVolume">Volume</SortButton>
                </TableHead>
                <TableHead>
                  <SortButton field="keywordDifficulty">Difficulty</SortButton>
                </TableHead>
                <TableHead className="text-right">
                  <SortButton field="cpc">CPC</SortButton>
                </TableHead>
                <TableHead>Intent</TableHead>
                <TableHead>Priority</TableHead>
                <TableHead className="text-center">Trend</TableHead>
                <TableHead className="text-center">
                  <SortButton field="serpPosition">Position</SortButton>
                </TableHead>
                <TableHead className="w-12"></TableHead>
              </TableRow>
            </TableHeader>
            <TableBody>
              <AnimatePresence>
                {filteredKeywords.map((keyword, index) => (
                  <motion.tr
                    key={keyword.id}
                    initial={{ opacity: 0, y: 10 }}
                    animate={{ opacity: 1, y: 0 }}
                    exit={{ opacity: 0, x: -10 }}
                    transition={{ delay: index * 0.02 }}
                    className="group cursor-pointer hover:bg-muted/50"
                    onClick={() => onKeywordClick?.(keyword)}
                  >
                    <TableCell onClick={(e) => e.stopPropagation()}>
                      <Checkbox
                        checked={selectedKeywords.includes(keyword.id)}
                        onCheckedChange={() => toggleKeywordSelection(keyword.id)}
                        aria-label={`Select ${keyword.keyword}`}
                      />
                    </TableCell>
                    <TableCell>
                      <div className="flex items-center gap-2">
                        <span className="font-medium">{keyword.keyword}</span>
                        {keyword.isTracked && (
                          <Star className="h-3.5 w-3.5 fill-amber-400 text-amber-400" />
                        )}
                        {keyword.clusterName && (
                          <Badge variant="outline" className="text-xs">
                            {keyword.clusterName}
                          </Badge>
                        )}
                      </div>
                    </TableCell>
                    <TableCell className="text-right font-medium tabular-nums">
                      {formatNumber(keyword.searchVolume)}
                    </TableCell>
                    <TableCell>
                      <DifficultyMeter value={keyword.keywordDifficulty} size="sm" />
                    </TableCell>
                    <TableCell className="text-right font-medium tabular-nums">
                      {keyword.cpc != null ? `$${keyword.cpc.toFixed(2)}` : '-'}
                    </TableCell>
                    <TableCell>
                      <IntentBadge intent={keyword.searchIntent} size="sm" />
                    </TableCell>
                    <TableCell>
                      <PriorityBadge priority={keyword.priority} size="sm" showIcon={false} />
                    </TableCell>
                    <TableCell className="text-center">
                      {getTrendIcon(keyword.trend)}
                    </TableCell>
                    <TableCell className="text-center">
                      {keyword.serpPosition ? (
                        <Badge
                          variant={keyword.serpPosition <= 10 ? 'default' : 'secondary'}
                          className="tabular-nums"
                        >
                          #{keyword.serpPosition}
                        </Badge>
                      ) : (
                        <span className="text-muted-foreground">-</span>
                      )}
                    </TableCell>
                    <TableCell onClick={(e) => e.stopPropagation()}>
                      <DropdownMenu>
                        <DropdownMenuTrigger asChild>
                          <Button variant="ghost" size="icon" className="opacity-0 group-hover:opacity-100">
                            <MoreHorizontal className="h-4 w-4" />
                          </Button>
                        </DropdownMenuTrigger>
                        <DropdownMenuContent align="end">
                          <DropdownMenuItem onClick={() => onKeywordClick?.(keyword)}>
                            <Eye className="mr-2 h-4 w-4" />
                            View Details
                          </DropdownMenuItem>
                          <DropdownMenuItem onClick={() => onCreateBrief?.(keyword)}>
                            <FileText className="mr-2 h-4 w-4" />
                            Create Brief
                          </DropdownMenuItem>
                          <DropdownMenuItem onClick={() => handleToggleTracking(keyword)}>
                            <Star className="mr-2 h-4 w-4" />
                            {keyword.isTracked ? 'Stop Tracking' : 'Track Keyword'}
                          </DropdownMenuItem>
                          <DropdownMenuSeparator />
                          <DropdownMenuItem
                            className="text-destructive focus:text-destructive"
                            onClick={() => handleDelete(keyword)}
                          >
                            <Trash2 className="mr-2 h-4 w-4" />
                            Delete
                          </DropdownMenuItem>
                        </DropdownMenuContent>
                      </DropdownMenu>
                    </TableCell>
                  </motion.tr>
                ))}
              </AnimatePresence>
            </TableBody>
          </Table>
        </div>
      )}
    </div>
  );
}
