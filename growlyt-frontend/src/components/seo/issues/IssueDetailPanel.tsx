'use client';

import { cn } from '@/lib/utils';
import { Button } from '@/components/ui/button';
import { Textarea } from '@/components/ui/textarea';
import { Separator } from '@/components/ui/separator';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import { SeverityBadge } from '../shared/SeverityBadge';
import { IssueStatusBadge } from '../shared/IssueStatusBadge';
import { motion, AnimatePresence } from 'framer-motion';
import {
  X,
  ExternalLink,
  Wand2,
  Clock,
  Calendar,
  AlertCircle,
  Lightbulb,
  CheckCircle,
  User,
  FileText,
} from 'lucide-react';
import type { SeoIssue, SeoIssueStatus } from '@/types/seo';
import { format, formatDistanceToNow } from 'date-fns';
import { useState } from 'react';

interface IssueDetailPanelProps {
  issue: SeoIssue | null;
  isOpen: boolean;
  onClose: () => void;
  onUpdateStatus: (status: SeoIssueStatus, notes?: string) => void;
  isUpdating?: boolean;
  className?: string;
}

export function IssueDetailPanel({
  issue,
  isOpen,
  onClose,
  onUpdateStatus,
  isUpdating,
  className,
}: IssueDetailPanelProps) {
  const [notes, setNotes] = useState('');
  const [selectedStatus, setSelectedStatus] = useState<SeoIssueStatus | null>(null);

  const handleUpdateStatus = () => {
    if (selectedStatus) {
      onUpdateStatus(selectedStatus, notes || undefined);
      setNotes('');
      setSelectedStatus(null);
    }
  };

  return (
    <AnimatePresence>
      {isOpen && issue && (
        <>
          {/* Backdrop */}
          <motion.div
            initial={{ opacity: 0 }}
            animate={{ opacity: 0.5 }}
            exit={{ opacity: 0 }}
            className="fixed inset-0 bg-black z-40 lg:hidden"
            onClick={onClose}
          />

          {/* Panel */}
          <motion.div
            initial={{ x: '100%' }}
            animate={{ x: 0 }}
            exit={{ x: '100%' }}
            transition={{ type: 'spring', damping: 30, stiffness: 300 }}
            className={cn(
              'fixed top-0 right-0 h-full w-full max-w-lg bg-background border-l shadow-xl z-50 overflow-hidden flex flex-col',
              className
            )}
          >
            {/* Header */}
            <div className="flex items-center justify-between p-4 border-b">
              <h2 className="text-lg font-semibold">Issue Details</h2>
              <Button variant="ghost" size="icon" onClick={onClose}>
                <X className="h-4 w-4" />
              </Button>
            </div>

            {/* Content */}
            <div className="flex-1 overflow-y-auto p-4 space-y-6">
              {/* Severity and Status */}
              <div className="flex items-center gap-3">
                <SeverityBadge severity={issue.severity} />
                <IssueStatusBadge status={issue.status} />
                {issue.autoFixable && (
                  <span className="flex items-center gap-1 text-sm text-purple-600 bg-purple-50 px-2 py-1 rounded-full">
                    <Wand2 className="h-4 w-4" />
                    Auto-fixable
                  </span>
                )}
              </div>

              {/* Title */}
              <div>
                <h3 className="text-xl font-semibold mb-2">{issue.title}</h3>
                {issue.description && (
                  <p className="text-muted-foreground">{issue.description}</p>
                )}
              </div>

              {/* Affected URL */}
              {issue.affectedUrl && (
                <div className="p-3 bg-muted/50 rounded-lg">
                  <div className="flex items-center gap-2 text-sm text-muted-foreground mb-1">
                    <ExternalLink className="h-4 w-4" />
                    Affected URL
                  </div>
                  <a
                    href={issue.affectedUrl}
                    target="_blank"
                    rel="noopener noreferrer"
                    className="text-sm text-primary hover:underline break-all"
                  >
                    {issue.affectedUrl}
                  </a>
                </div>
              )}

              {/* Affected Element */}
              {issue.affectedElement && (
                <div className="p-3 bg-muted/50 rounded-lg">
                  <div className="flex items-center gap-2 text-sm text-muted-foreground mb-1">
                    <FileText className="h-4 w-4" />
                    Affected Element
                  </div>
                  <code className="text-sm bg-background px-2 py-1 rounded border block overflow-x-auto">
                    {issue.affectedElement}
                  </code>
                </div>
              )}

              <Separator />

              {/* Recommendation */}
              {issue.recommendation && (
                <div className="p-4 bg-emerald-50 border border-emerald-200 rounded-lg">
                  <div className="flex items-center gap-2 text-emerald-700 mb-2">
                    <Lightbulb className="h-5 w-5" />
                    <span className="font-medium">Recommendation</span>
                  </div>
                  <p className="text-sm text-emerald-800">{issue.recommendation}</p>
                </div>
              )}

              {/* Fix Info */}
              <div className="grid grid-cols-2 gap-4">
                {issue.fixEffort && (
                  <div>
                    <p className="text-sm text-muted-foreground">Fix Effort</p>
                    <p className="font-medium capitalize">{issue.fixEffort.toLowerCase()}</p>
                  </div>
                )}
                {issue.fixImpact && (
                  <div>
                    <p className="text-sm text-muted-foreground">Impact</p>
                    <p className="font-medium capitalize">{issue.fixImpact.toLowerCase()}</p>
                  </div>
                )}
              </div>

              <Separator />

              {/* Timeline */}
              <div className="space-y-3">
                <h4 className="font-medium flex items-center gap-2">
                  <Clock className="h-4 w-4" />
                  Timeline
                </h4>
                <div className="space-y-2 text-sm">
                  <div className="flex justify-between">
                    <span className="text-muted-foreground">First detected</span>
                    <span>{format(new Date(issue.firstDetectedAt), 'MMM d, yyyy')}</span>
                  </div>
                  <div className="flex justify-between">
                    <span className="text-muted-foreground">Last seen</span>
                    <span>
                      {formatDistanceToNow(new Date(issue.lastDetectedAt), { addSuffix: true })}
                    </span>
                  </div>
                  <div className="flex justify-between">
                    <span className="text-muted-foreground">Occurrences</span>
                    <span>{issue.occurrences}</span>
                  </div>
                  {issue.fixedAt && (
                    <div className="flex justify-between text-emerald-600">
                      <span>Fixed</span>
                      <span>{format(new Date(issue.fixedAt), 'MMM d, yyyy')}</span>
                    </div>
                  )}
                </div>
              </div>

              {/* Fix Notes */}
              {issue.fixNotes && (
                <div className="p-3 bg-muted/50 rounded-lg">
                  <div className="flex items-center gap-2 text-sm text-muted-foreground mb-1">
                    <User className="h-4 w-4" />
                    {issue.fixedByName && <span>Fixed by {issue.fixedByName}</span>}
                  </div>
                  <p className="text-sm">{issue.fixNotes}</p>
                </div>
              )}
            </div>

            {/* Footer - Status Update */}
            <div className="border-t p-4 space-y-3">
              <div className="flex gap-2">
                <Select
                  value={selectedStatus || ''}
                  onValueChange={(v) => setSelectedStatus(v as SeoIssueStatus)}
                >
                  <SelectTrigger className="flex-1">
                    <SelectValue placeholder="Update status..." />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="OPEN">Open</SelectItem>
                    <SelectItem value="IN_PROGRESS">In Progress</SelectItem>
                    <SelectItem value="FIXED">Fixed</SelectItem>
                    <SelectItem value="IGNORED">Ignored</SelectItem>
                    <SelectItem value="WONT_FIX">Won't Fix</SelectItem>
                  </SelectContent>
                </Select>
                <Button
                  onClick={handleUpdateStatus}
                  disabled={!selectedStatus || isUpdating}
                >
                  {isUpdating ? 'Updating...' : 'Update'}
                </Button>
              </div>
              <Textarea
                placeholder="Add notes (optional)..."
                value={notes}
                onChange={(e) => setNotes(e.target.value)}
                rows={2}
              />
            </div>
          </motion.div>
        </>
      )}
    </AnimatePresence>
  );
}
