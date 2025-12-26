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
import { SeverityBadge } from '../shared/SeverityBadge';
import { IssueStatusBadge } from '../shared/IssueStatusBadge';
import { motion } from 'framer-motion';
import { ExternalLink, Wand2, ChevronRight } from 'lucide-react';
import type { SeoIssue } from '@/types/seo';
import { formatDistanceToNow } from 'date-fns';

interface IssueTableProps {
  issues: SeoIssue[];
  selectedIds: string[];
  onSelectIssue: (id: string) => void;
  onSelectAll: () => void;
  onIssueClick: (issue: SeoIssue) => void;
  isLoading?: boolean;
  className?: string;
}

export function IssueTable({
  issues,
  selectedIds,
  onSelectIssue,
  onSelectAll,
  onIssueClick,
  isLoading,
  className,
}: IssueTableProps) {
  if (isLoading) {
    return <IssueTableSkeleton />;
  }

  if (issues.length === 0) {
    return (
      <div className="text-center py-12 border rounded-lg bg-muted/20">
        <p className="text-muted-foreground">No issues found</p>
      </div>
    );
  }

  const allSelected = issues.length > 0 && selectedIds.length === issues.length;
  const someSelected = selectedIds.length > 0 && selectedIds.length < issues.length;

  return (
    <motion.div
      initial={{ opacity: 0 }}
      animate={{ opacity: 1 }}
      transition={{ duration: 0.2 }}
    >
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
              <TableHead className="w-24">Severity</TableHead>
              <TableHead>Issue</TableHead>
              <TableHead className="w-32">Category</TableHead>
              <TableHead className="w-28">Status</TableHead>
              <TableHead className="w-32">Detected</TableHead>
              <TableHead className="w-12"></TableHead>
            </TableRow>
          </TableHeader>
          <TableBody>
            {issues.map((issue, index) => {
              const isSelected = selectedIds.includes(issue.id);

              return (
                <motion.tr
                  key={issue.id}
                  initial={{ opacity: 0, y: 10 }}
                  animate={{ opacity: 1, y: 0 }}
                  transition={{ duration: 0.2, delay: index * 0.02 }}
                  className={cn(
                    'group cursor-pointer hover:bg-muted/50 transition-colors',
                    isSelected && 'bg-primary/5'
                  )}
                  onClick={() => onIssueClick(issue)}
                >
                  <TableCell onClick={(e) => e.stopPropagation()}>
                    <Checkbox
                      checked={isSelected}
                      onCheckedChange={() => onSelectIssue(issue.id)}
                      aria-label={`Select ${issue.title}`}
                    />
                  </TableCell>
                  <TableCell>
                    <SeverityBadge severity={issue.severity} size="sm" />
                  </TableCell>
                  <TableCell>
                    <div className="space-y-1">
                      <div className="flex items-center gap-2">
                        <span className="font-medium text-sm truncate max-w-md">
                          {issue.title}
                        </span>
                        {issue.autoFixable && (
                          <span className="flex items-center gap-1 text-xs text-purple-600 bg-purple-50 px-1.5 py-0.5 rounded">
                            <Wand2 className="h-3 w-3" />
                            Auto-fix
                          </span>
                        )}
                        {issue.occurrences > 1 && (
                          <span className="text-xs bg-gray-100 px-1.5 py-0.5 rounded text-gray-600">
                            {issue.occurrences}x
                          </span>
                        )}
                      </div>
                      {issue.affectedUrl && (
                        <div className="flex items-center gap-1 text-xs text-muted-foreground truncate max-w-md">
                          <ExternalLink className="h-3 w-3 flex-shrink-0" />
                          <span className="truncate">{issue.affectedUrl}</span>
                        </div>
                      )}
                    </div>
                  </TableCell>
                  <TableCell>
                    <span className="text-sm capitalize">
                      {issue.category.toLowerCase().replace('_', ' ')}
                    </span>
                  </TableCell>
                  <TableCell>
                    <IssueStatusBadge status={issue.status} size="sm" />
                  </TableCell>
                  <TableCell>
                    <span className="text-sm text-muted-foreground">
                      {formatDistanceToNow(new Date(issue.firstDetectedAt), {
                        addSuffix: true,
                      })}
                    </span>
                  </TableCell>
                  <TableCell>
                    <ChevronRight className="h-4 w-4 text-muted-foreground opacity-0 group-hover:opacity-100 transition-opacity" />
                  </TableCell>
                </motion.tr>
              );
            })}
          </TableBody>
        </Table>
      </div>
    </motion.div>
  );
}

export function IssueTableSkeleton() {
  return (
    <div className="border rounded-lg overflow-hidden">
      <Table>
        <TableHeader>
          <TableRow>
            <TableHead className="w-12">
              <Skeleton className="h-4 w-4" />
            </TableHead>
            <TableHead className="w-24">
              <Skeleton className="h-4 w-16" />
            </TableHead>
            <TableHead>
              <Skeleton className="h-4 w-24" />
            </TableHead>
            <TableHead className="w-32">
              <Skeleton className="h-4 w-20" />
            </TableHead>
            <TableHead className="w-28">
              <Skeleton className="h-4 w-16" />
            </TableHead>
            <TableHead className="w-32">
              <Skeleton className="h-4 w-20" />
            </TableHead>
            <TableHead className="w-12"></TableHead>
          </TableRow>
        </TableHeader>
        <TableBody>
          {Array.from({ length: 10 }).map((_, i) => (
            <TableRow key={i}>
              <TableCell>
                <Skeleton className="h-4 w-4" />
              </TableCell>
              <TableCell>
                <Skeleton className="h-5 w-16" />
              </TableCell>
              <TableCell>
                <div className="space-y-1">
                  <Skeleton className="h-4 w-64" />
                  <Skeleton className="h-3 w-48" />
                </div>
              </TableCell>
              <TableCell>
                <Skeleton className="h-4 w-20" />
              </TableCell>
              <TableCell>
                <Skeleton className="h-5 w-16" />
              </TableCell>
              <TableCell>
                <Skeleton className="h-4 w-20" />
              </TableCell>
              <TableCell>
                <Skeleton className="h-4 w-4" />
              </TableCell>
            </TableRow>
          ))}
        </TableBody>
      </Table>
    </div>
  );
}
