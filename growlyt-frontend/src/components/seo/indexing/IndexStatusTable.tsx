'use client';

import { cn } from '@/lib/utils';
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from '@/components/ui/table';
import { Checkbox } from '@/components/ui/checkbox';
import { Button } from '@/components/ui/button';
import { Skeleton } from '@/components/ui/skeleton';
import { IndexStateBadge } from '../shared/IndexStateBadge';
import { motion } from 'framer-motion';
import { ExternalLink, Send, AlertCircle, Check, X } from 'lucide-react';
import type { IndexStatus } from '@/types/seo';
import { formatDistanceToNow, format } from 'date-fns';
import {
  Tooltip,
  TooltipContent,
  TooltipProvider,
  TooltipTrigger,
} from '@/components/ui/tooltip';

interface IndexStatusTableProps {
  statuses: IndexStatus[];
  selectedUrls: string[];
  onSelectUrl: (url: string) => void;
  onSelectAll: () => void;
  onRequestIndexing: (urls: string[]) => void;
  isLoading?: boolean;
  className?: string;
}

export function IndexStatusTable({
  statuses,
  selectedUrls,
  onSelectUrl,
  onSelectAll,
  onRequestIndexing,
  isLoading,
  className,
}: IndexStatusTableProps) {
  if (isLoading) {
    return <IndexStatusTableSkeleton />;
  }

  if (statuses.length === 0) {
    return (
      <div className="text-center py-12 border rounded-lg bg-muted/20">
        <p className="text-muted-foreground">No pages found</p>
      </div>
    );
  }

  const allSelected = statuses.length > 0 && selectedUrls.length === statuses.length;
  const someSelected = selectedUrls.length > 0 && selectedUrls.length < statuses.length;

  return (
    <TooltipProvider>
      <motion.div
        initial={{ opacity: 0 }}
        animate={{ opacity: 1 }}
        transition={{ duration: 0.2 }}
      >
        {selectedUrls.length > 0 && (
          <div className="flex items-center gap-3 p-3 bg-muted/50 rounded-lg border mb-4">
            <span className="text-sm font-medium">
              {selectedUrls.length} URL{selectedUrls.length > 1 ? 's' : ''} selected
            </span>
            <Button
              size="sm"
              onClick={() => onRequestIndexing(selectedUrls)}
              className="gap-2"
            >
              <Send className="h-4 w-4" />
              Request Indexing
            </Button>
          </div>
        )}

        <div className={cn('border rounded-lg overflow-hidden', className)}>
          <Table>
            <TableHeader>
              <TableRow>
                <TableHead className="w-12">
                  <Checkbox
                    checked={allSelected}
                    onCheckedChange={onSelectAll}
                    aria-label="Select all"
                    className={someSelected ? 'data-[state=checked]:bg-primary/50' : ''}
                  />
                </TableHead>
                <TableHead>URL</TableHead>
                <TableHead className="w-32">Status</TableHead>
                <TableHead className="w-28">Crawl</TableHead>
                <TableHead className="w-28">Index</TableHead>
                <TableHead className="w-36">Last Checked</TableHead>
                <TableHead className="w-20"></TableHead>
              </TableRow>
            </TableHeader>
            <TableBody>
              {statuses.map((status, index) => {
                const isSelected = selectedUrls.includes(status.url);
                const canRequestIndexing = status.indexState !== 'INDEXED' && status.indexingAllowed !== false;

                return (
                  <motion.tr
                    key={status.id}
                    initial={{ opacity: 0, y: 10 }}
                    animate={{ opacity: 1, y: 0 }}
                    transition={{ duration: 0.2, delay: index * 0.02 }}
                    className={cn(
                      'group hover:bg-muted/50 transition-colors',
                      isSelected && 'bg-primary/5'
                    )}
                  >
                    <TableCell>
                      <Checkbox
                        checked={isSelected}
                        onCheckedChange={() => onSelectUrl(status.url)}
                        aria-label={`Select ${status.url}`}
                      />
                    </TableCell>
                    <TableCell>
                      <div className="flex items-center gap-2">
                        <span className="text-sm truncate max-w-md">{status.url}</span>
                        <a
                          href={status.url}
                          target="_blank"
                          rel="noopener noreferrer"
                          className="text-muted-foreground hover:text-primary"
                        >
                          <ExternalLink className="h-3.5 w-3.5" />
                        </a>
                      </div>
                      {status.indexingIssues.length > 0 && (
                        <Tooltip>
                          <TooltipTrigger asChild>
                            <div className="flex items-center gap-1 text-xs text-amber-600 mt-1">
                              <AlertCircle className="h-3 w-3" />
                              {status.indexingIssues.length} issue{status.indexingIssues.length > 1 ? 's' : ''}
                            </div>
                          </TooltipTrigger>
                          <TooltipContent>
                            <ul className="text-sm">
                              {status.indexingIssues.map((issue, i) => (
                                <li key={i}>{issue}</li>
                              ))}
                            </ul>
                          </TooltipContent>
                        </Tooltip>
                      )}
                    </TableCell>
                    <TableCell>
                      <IndexStateBadge state={status.indexState} size="sm" />
                    </TableCell>
                    <TableCell>
                      <BooleanIndicator value={status.crawlAllowed} label="Crawl" />
                    </TableCell>
                    <TableCell>
                      <BooleanIndicator value={status.indexingAllowed} label="Index" />
                    </TableCell>
                    <TableCell>
                      <span className="text-sm text-muted-foreground">
                        {formatDistanceToNow(new Date(status.checkedAt), { addSuffix: true })}
                      </span>
                    </TableCell>
                    <TableCell>
                      {canRequestIndexing && (
                        <Tooltip>
                          <TooltipTrigger asChild>
                            <Button
                              variant="ghost"
                              size="icon"
                              onClick={() => onRequestIndexing([status.url])}
                              className="h-8 w-8 opacity-0 group-hover:opacity-100 transition-opacity"
                            >
                              <Send className="h-4 w-4" />
                            </Button>
                          </TooltipTrigger>
                          <TooltipContent>Request indexing</TooltipContent>
                        </Tooltip>
                      )}
                    </TableCell>
                  </motion.tr>
                );
              })}
            </TableBody>
          </Table>
        </div>
      </motion.div>
    </TooltipProvider>
  );
}

function BooleanIndicator({ value, label }: { value: boolean | null; label: string }) {
  if (value === null) {
    return <span className="text-xs text-muted-foreground">Unknown</span>;
  }

  return (
    <span
      className={cn(
        'inline-flex items-center gap-1 text-xs font-medium',
        value ? 'text-emerald-600' : 'text-red-600'
      )}
    >
      {value ? <Check className="h-3 w-3" /> : <X className="h-3 w-3" />}
      {value ? 'Allowed' : 'Blocked'}
    </span>
  );
}

export function IndexStatusTableSkeleton() {
  return (
    <div className="border rounded-lg overflow-hidden">
      <Table>
        <TableHeader>
          <TableRow>
            <TableHead className="w-12">
              <Skeleton className="h-4 w-4" />
            </TableHead>
            <TableHead>
              <Skeleton className="h-4 w-16" />
            </TableHead>
            <TableHead className="w-32">
              <Skeleton className="h-4 w-16" />
            </TableHead>
            <TableHead className="w-28">
              <Skeleton className="h-4 w-12" />
            </TableHead>
            <TableHead className="w-28">
              <Skeleton className="h-4 w-12" />
            </TableHead>
            <TableHead className="w-36">
              <Skeleton className="h-4 w-24" />
            </TableHead>
            <TableHead className="w-20"></TableHead>
          </TableRow>
        </TableHeader>
        <TableBody>
          {Array.from({ length: 10 }).map((_, i) => (
            <TableRow key={i}>
              <TableCell>
                <Skeleton className="h-4 w-4" />
              </TableCell>
              <TableCell>
                <Skeleton className="h-4 w-full max-w-md" />
              </TableCell>
              <TableCell>
                <Skeleton className="h-5 w-20" />
              </TableCell>
              <TableCell>
                <Skeleton className="h-4 w-16" />
              </TableCell>
              <TableCell>
                <Skeleton className="h-4 w-16" />
              </TableCell>
              <TableCell>
                <Skeleton className="h-4 w-24" />
              </TableCell>
              <TableCell>
                <Skeleton className="h-8 w-8" />
              </TableCell>
            </TableRow>
          ))}
        </TableBody>
      </Table>
    </div>
  );
}
