'use client';

import { useState } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import {
  Target,
  Search,
  Filter,
  RefreshCw,
  CheckCircle,
  XCircle,
  FileText,
  TrendingUp,
  ChevronDown,
  ArrowUpDown,
  Zap,
  ExternalLink,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import { Checkbox } from '@/components/ui/checkbox';
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from '@/components/ui/table';
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from '@/components/ui/dropdown-menu';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import {
  Collapsible,
  CollapsibleContent,
  CollapsibleTrigger,
} from '@/components/ui/collapsible';
import { Progress } from '@/components/ui/progress';
import {
  useContentGaps,
  useContentGapAction,
  useRefreshContentGaps,
} from '@/hooks/useCompetitor';
import { useCompetitorStore } from '@/stores/competitorStore';
import { cn, formatNumber } from '@/lib/utils';
import type { ContentGap, ContentGapStatus } from '@/types/competitor';

// ============================================
// Component
// ============================================

export function ContentGapsTable() {
  const [searchQuery, setSearchQuery] = useState('');
  const [statusFilter, setStatusFilter] = useState<ContentGapStatus | 'all'>('all');
  const [minScore, setMinScore] = useState<number | undefined>(undefined);
  const [expandedGap, setExpandedGap] = useState<string | null>(null);

  const {
    selectedContentGaps,
    toggleContentGapSelection,
    clearContentGapSelection,
    contentGapFilters,
    setContentGapFilters,
  } = useCompetitorStore();

  const { data: gaps, isLoading } = useContentGaps({
    status: statusFilter === 'all' ? undefined : statusFilter,
    minOpportunityScore: minScore,
  });

  const gapAction = useContentGapAction();
  const refreshGaps = useRefreshContentGaps();

  const handleAction = (gap: ContentGap, action: ContentGapStatus) => {
    gapAction.mutate({
      gapId: gap.id,
      data: { action, generateBrief: action === 'PLANNED' },
    });
  };

  const handleBulkAction = (action: ContentGapStatus) => {
    selectedContentGaps.forEach((gap) => {
      gapAction.mutate({
        gapId: gap.id,
        data: { action },
      });
    });
    clearContentGapSelection();
  };

  const filteredGaps = gaps?.content?.filter((gap) =>
    gap.keyword.toLowerCase().includes(searchQuery.toLowerCase())
  );

  const getStatusBadge = (status: ContentGapStatus) => {
    const variants: Record<ContentGapStatus, { variant: 'default' | 'secondary' | 'outline' | 'destructive'; label: string }> = {
      IDENTIFIED: { variant: 'outline', label: 'Identified' },
      PLANNED: { variant: 'secondary', label: 'Planned' },
      TARGETED: { variant: 'default', label: 'Targeted' },
      IN_PROGRESS: { variant: 'default', label: 'In Progress' },
      COMPLETED: { variant: 'secondary', label: 'Completed' },
      DISMISSED: { variant: 'destructive', label: 'Dismissed' },
    };
    const config = variants[status] || variants.IDENTIFIED;
    return <Badge variant={config.variant}>{config.label}</Badge>;
  };

  const getOpportunityColor = (score: number) => {
    if (score >= 80) return 'text-green-600 dark:text-green-400';
    if (score >= 60) return 'text-yellow-600 dark:text-yellow-400';
    return 'text-muted-foreground';
  };

  return (
    <Card>
      <CardHeader>
        <div className="flex items-center justify-between">
          <div>
            <CardTitle className="flex items-center gap-2">
              <Target className="h-5 w-5" />
              Content Gap Analysis
            </CardTitle>
            <CardDescription>
              Keywords your competitors rank for that you don&apos;t
            </CardDescription>
          </div>
          <div className="flex items-center gap-2">
            {selectedContentGaps.length > 0 && (
              <DropdownMenu>
                <DropdownMenuTrigger asChild>
                  <Button variant="outline" size="sm">
                    Actions ({selectedContentGaps.length})
                    <ChevronDown className="h-4 w-4 ml-1" />
                  </Button>
                </DropdownMenuTrigger>
                <DropdownMenuContent align="end">
                  <DropdownMenuItem onClick={() => handleBulkAction('TARGETED')}>
                    <Target className="h-4 w-4 mr-2" />
                    Mark as Targeted
                  </DropdownMenuItem>
                  <DropdownMenuItem onClick={() => handleBulkAction('PLANNED')}>
                    <FileText className="h-4 w-4 mr-2" />
                    Create Content Brief
                  </DropdownMenuItem>
                  <DropdownMenuSeparator />
                  <DropdownMenuItem onClick={() => handleBulkAction('DISMISSED')} className="text-destructive">
                    <XCircle className="h-4 w-4 mr-2" />
                    Dismiss
                  </DropdownMenuItem>
                </DropdownMenuContent>
              </DropdownMenu>
            )}
            <Button
              variant="outline"
              size="sm"
              onClick={() => refreshGaps.mutate()}
              disabled={refreshGaps.isPending}
            >
              <RefreshCw className={cn("h-4 w-4 mr-2", refreshGaps.isPending && "animate-spin")} />
              Refresh
            </Button>
          </div>
        </div>
      </CardHeader>
      <CardContent className="space-y-4">
        {/* Filters */}
        <div className="flex flex-wrap items-center gap-4">
          <div className="relative flex-1 max-w-sm">
            <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
            <Input
              placeholder="Search keywords..."
              value={searchQuery}
              onChange={(e) => setSearchQuery(e.target.value)}
              className="pl-9"
            />
          </div>
          <Select value={statusFilter} onValueChange={(v) => setStatusFilter(v as ContentGapStatus | 'all')}>
            <SelectTrigger className="w-[150px]">
              <Filter className="h-4 w-4 mr-2" />
              <SelectValue placeholder="Status" />
            </SelectTrigger>
            <SelectContent>
              <SelectItem value="all">All Status</SelectItem>
              <SelectItem value="IDENTIFIED">Identified</SelectItem>
              <SelectItem value="PLANNED">Planned</SelectItem>
              <SelectItem value="TARGETED">Targeted</SelectItem>
              <SelectItem value="IN_PROGRESS">In Progress</SelectItem>
            </SelectContent>
          </Select>
          <Select
            value={minScore?.toString() || 'all'}
            onValueChange={(v) => setMinScore(v === 'all' ? undefined : parseInt(v))}
          >
            <SelectTrigger className="w-[150px]">
              <Zap className="h-4 w-4 mr-2" />
              <SelectValue placeholder="Min Score" />
            </SelectTrigger>
            <SelectContent>
              <SelectItem value="all">Any Score</SelectItem>
              <SelectItem value="80">80+ (High)</SelectItem>
              <SelectItem value="60">60+ (Medium)</SelectItem>
              <SelectItem value="40">40+ (Low)</SelectItem>
            </SelectContent>
          </Select>
        </div>

        {/* Table */}
        <div className="rounded-md border">
          <Table>
            <TableHeader>
              <TableRow>
                <TableHead className="w-[40px]">
                  <Checkbox
                    checked={
                      filteredGaps &&
                      filteredGaps.length > 0 &&
                      selectedContentGaps.length === filteredGaps.length
                    }
                    onCheckedChange={(checked) => {
                      if (checked && filteredGaps) {
                        filteredGaps.forEach(toggleContentGapSelection);
                      } else {
                        clearContentGapSelection();
                      }
                    }}
                  />
                </TableHead>
                <TableHead>Keyword</TableHead>
                <TableHead className="text-right">
                  <Button variant="ghost" size="sm" className="-ml-3 h-8">
                    Volume
                    <ArrowUpDown className="ml-2 h-4 w-4" />
                  </Button>
                </TableHead>
                <TableHead className="text-center">KD</TableHead>
                <TableHead className="text-center">Score</TableHead>
                <TableHead>Top Competitor</TableHead>
                <TableHead>Status</TableHead>
                <TableHead className="text-right">Actions</TableHead>
              </TableRow>
            </TableHeader>
            <TableBody>
              {isLoading ? (
                Array(5).fill(0).map((_, i) => (
                  <TableRow key={i}>
                    <TableCell><Skeleton className="h-4 w-4" /></TableCell>
                    <TableCell><Skeleton className="h-4 w-32" /></TableCell>
                    <TableCell><Skeleton className="h-4 w-16" /></TableCell>
                    <TableCell><Skeleton className="h-4 w-8" /></TableCell>
                    <TableCell><Skeleton className="h-4 w-12" /></TableCell>
                    <TableCell><Skeleton className="h-4 w-24" /></TableCell>
                    <TableCell><Skeleton className="h-5 w-16" /></TableCell>
                    <TableCell><Skeleton className="h-8 w-20" /></TableCell>
                  </TableRow>
                ))
              ) : filteredGaps?.length === 0 ? (
                <TableRow>
                  <TableCell colSpan={8} className="h-24 text-center">
                    <div className="flex flex-col items-center justify-center text-muted-foreground">
                      <Target className="h-8 w-8 mb-2 opacity-50" />
                      <p>No content gaps found</p>
                      <p className="text-sm">Try adjusting your filters</p>
                    </div>
                  </TableCell>
                </TableRow>
              ) : (
                <AnimatePresence mode="popLayout">
                  {filteredGaps?.map((gap) => (
                    <Collapsible
                      key={gap.id}
                      open={expandedGap === gap.id}
                      onOpenChange={(open) => setExpandedGap(open ? gap.id : null)}
                    >
                      <motion.tr
                        initial={{ opacity: 0 }}
                        animate={{ opacity: 1 }}
                        exit={{ opacity: 0 }}
                        className={cn(
                          "border-b transition-colors hover:bg-muted/50",
                          selectedContentGaps.find((g) => g.id === gap.id) && "bg-muted/30"
                        )}
                      >
                        <TableCell>
                          <Checkbox
                            checked={!!selectedContentGaps.find((g) => g.id === gap.id)}
                            onCheckedChange={() => toggleContentGapSelection(gap)}
                          />
                        </TableCell>
                        <TableCell>
                          <CollapsibleTrigger asChild>
                            <button className="flex items-center gap-2 font-medium hover:text-primary transition-colors">
                              <ChevronDown
                                className={cn(
                                  "h-4 w-4 transition-transform",
                                  expandedGap === gap.id && "rotate-180"
                                )}
                              />
                              {gap.keyword}
                            </button>
                          </CollapsibleTrigger>
                        </TableCell>
                        <TableCell className="text-right font-mono">
                          {formatNumber(gap.searchVolume ?? 0)}
                        </TableCell>
                        <TableCell className="text-center">
                          <div className="flex items-center justify-center gap-2">
                            <span className="font-mono">{gap.keywordDifficulty ?? '-'}</span>
                            <Progress
                              value={gap.keywordDifficulty ?? 0}
                              className="w-12 h-1.5"
                            />
                          </div>
                        </TableCell>
                        <TableCell className="text-center">
                          <span className={cn("font-bold text-lg", getOpportunityColor(gap.opportunityScore))}>
                            {gap.opportunityScore}
                          </span>
                        </TableCell>
                        <TableCell>
                          {gap.topCompetitorName ? (
                            <div className="flex items-center gap-2">
                              <span className="truncate max-w-[100px]">{gap.topCompetitorName}</span>
                              <Badge variant="outline" className="text-xs">
                                #{gap.topCompetitorPosition}
                              </Badge>
                            </div>
                          ) : (
                            <span className="text-muted-foreground">-</span>
                          )}
                        </TableCell>
                        <TableCell>{getStatusBadge(gap.status)}</TableCell>
                        <TableCell className="text-right">
                          <DropdownMenu>
                            <DropdownMenuTrigger asChild>
                              <Button variant="ghost" size="sm">
                                Actions
                                <ChevronDown className="h-4 w-4 ml-1" />
                              </Button>
                            </DropdownMenuTrigger>
                            <DropdownMenuContent align="end">
                              <DropdownMenuItem onClick={() => handleAction(gap, 'TARGETED')}>
                                <Target className="h-4 w-4 mr-2" />
                                Target Keyword
                              </DropdownMenuItem>
                              <DropdownMenuItem onClick={() => handleAction(gap, 'PLANNED')}>
                                <FileText className="h-4 w-4 mr-2" />
                                Create Content Brief
                              </DropdownMenuItem>
                              <DropdownMenuSeparator />
                              <DropdownMenuItem onClick={() => handleAction(gap, 'DISMISSED')} className="text-destructive">
                                <XCircle className="h-4 w-4 mr-2" />
                                Dismiss
                              </DropdownMenuItem>
                            </DropdownMenuContent>
                          </DropdownMenu>
                        </TableCell>
                      </motion.tr>
                      <CollapsibleContent asChild>
                        <motion.tr
                          initial={{ opacity: 0, height: 0 }}
                          animate={{ opacity: 1, height: 'auto' }}
                          exit={{ opacity: 0, height: 0 }}
                          className="bg-muted/20"
                        >
                          <TableCell colSpan={8} className="p-4">
                            <div className="grid gap-4 md:grid-cols-3">
                              {/* Opportunity Details */}
                              <div className="space-y-2">
                                <h4 className="text-sm font-medium">Opportunity</h4>
                                <p className="text-sm text-muted-foreground">
                                  {gap.opportunityReason || 'High potential keyword gap'}
                                </p>
                                {gap.estimatedTrafficPotential && (
                                  <div className="flex items-center gap-2 text-sm">
                                    <TrendingUp className="h-4 w-4 text-green-500" />
                                    <span>Est. {formatNumber(gap.estimatedTrafficPotential)} monthly visits</span>
                                  </div>
                                )}
                              </div>

                              {/* Competitor Rankings */}
                              <div className="space-y-2">
                                <h4 className="text-sm font-medium">Competitor Rankings</h4>
                                {gap.competitorRankings && gap.competitorRankings.length > 0 ? (
                                  <div className="space-y-1">
                                    {gap.competitorRankings.slice(0, 3).map((ranking) => (
                                      <div key={ranking.competitorId} className="flex items-center justify-between text-sm">
                                        <span className="truncate">{ranking.competitorName}</span>
                                        <Badge variant="outline">#{ranking.position}</Badge>
                                      </div>
                                    ))}
                                  </div>
                                ) : (
                                  <p className="text-sm text-muted-foreground">No ranking data</p>
                                )}
                              </div>

                              {/* Search Intent */}
                              <div className="space-y-2">
                                <h4 className="text-sm font-medium">Search Intent</h4>
                                <Badge variant="secondary" className="capitalize">
                                  {gap.searchIntent || 'Informational'}
                                </Badge>
                                <div className="flex gap-2 mt-2">
                                  <Button
                                    size="sm"
                                    variant="outline"
                                    onClick={() => window.open(`https://www.google.com/search?q=${encodeURIComponent(gap.keyword)}`, '_blank')}
                                  >
                                    <ExternalLink className="h-4 w-4 mr-1" />
                                    View SERP
                                  </Button>
                                </div>
                              </div>
                            </div>
                          </TableCell>
                        </motion.tr>
                      </CollapsibleContent>
                    </Collapsible>
                  ))}
                </AnimatePresence>
              )}
            </TableBody>
          </Table>
        </div>

        {/* Pagination would go here */}
      </CardContent>
    </Card>
  );
}
