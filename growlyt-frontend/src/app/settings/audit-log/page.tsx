'use client';

import { useState, useEffect } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { useQuery, useMutation } from '@tanstack/react-query';
import {
  ScrollText,
  Search,
  Filter,
  Download,
  Calendar,
  User,
  Activity,
  CheckCircle2,
  XCircle,
  AlertTriangle,
  ChevronDown,
  RefreshCw,
  FileJson,
  FileSpreadsheet,
  Clock,
  Globe,
  Settings,
} from 'lucide-react';
import { format, subDays, parseISO } from 'date-fns';
import { toast } from 'sonner';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import { PageLayout } from '@/components/layouts/page-layout';
import { UserAvatar } from '@/components/ui/avatar';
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
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from '@/components/ui/dialog';
import {
  Popover,
  PopoverContent,
  PopoverTrigger,
} from '@/components/ui/popover';
import { Label } from '@/components/ui/label';
import { auditApi, type AuditLogEntry, type AuditLogFilters } from '@/lib/api/enterprise';

const actionColors: Record<string, string> = {
  CREATE: 'bg-green-100 text-green-700 dark:bg-green-900/30 dark:text-green-400',
  UPDATE: 'bg-blue-100 text-blue-700 dark:bg-blue-900/30 dark:text-blue-400',
  DELETE: 'bg-red-100 text-red-700 dark:bg-red-900/30 dark:text-red-400',
  LOGIN: 'bg-purple-100 text-purple-700 dark:bg-purple-900/30 dark:text-purple-400',
  LOGOUT: 'bg-gray-100 text-gray-700 dark:bg-gray-900/30 dark:text-gray-400',
  EXPORT: 'bg-orange-100 text-orange-700 dark:bg-orange-900/30 dark:text-orange-400',
  INVITE: 'bg-cyan-100 text-cyan-700 dark:bg-cyan-900/30 dark:text-cyan-400',
  PERMISSION_CHANGE: 'bg-yellow-100 text-yellow-700 dark:bg-yellow-900/30 dark:text-yellow-400',
};

const resourceTypeIcons: Record<string, React.ReactNode> = {
  USER: <User className="h-4 w-4" />,
  ORGANIZATION: <Settings className="h-4 w-4" />,
  LEAD: <Activity className="h-4 w-4" />,
  SITE: <Globe className="h-4 w-4" />,
};

export default function AuditLogPage() {
  const [page, setPage] = useState(0);
  const [searchQuery, setSearchQuery] = useState('');
  const [filters, setFilters] = useState<AuditLogFilters>({});
  const [dateRange, setDateRange] = useState<{ start: string; end: string }>({
    start: format(subDays(new Date(), 30), 'yyyy-MM-dd'),
    end: format(new Date(), 'yyyy-MM-dd'),
  });
  const [showExportDialog, setShowExportDialog] = useState(false);
  const [showFilters, setShowFilters] = useState(false);
  const [selectedEntry, setSelectedEntry] = useState<AuditLogEntry | null>(null);

  // Fetch audit logs
  const {
    data: logsData,
    isLoading,
    refetch,
  } = useQuery({
    queryKey: ['audit-logs', page, filters, dateRange, searchQuery],
    queryFn: () =>
      auditApi.getLogs(
        {
          ...filters,
          startDate: dateRange.start,
          endDate: dateRange.end,
          query: searchQuery || undefined,
        },
        { page, size: 20 }
      ),
  });

  // Fetch filter options
  const { data: filterOptions } = useQuery({
    queryKey: ['audit-log-filters'],
    queryFn: () => auditApi.getFilters(),
  });

  // Export mutation
  const exportMutation = useMutation({
    mutationFn: (format: 'csv' | 'json') =>
      auditApi.exportLogs({
        startDate: dateRange.start,
        endDate: dateRange.end,
        format,
        filters,
      }),
    onSuccess: (data) => {
      toast.success('Export completed', {
        description: `Exported ${data.totalRecords} records`,
      });
      setShowExportDialog(false);
    },
    onError: () => {
      toast.error('Export failed', {
        description: 'Please try again later',
      });
    },
  });

  const logs = logsData?.content || [];
  const totalElements = logsData?.totalElements || 0;
  const totalPages = logsData?.totalPages || 0;

  const formatTimestamp = (timestamp: string) => {
    try {
      return format(parseISO(timestamp), 'MMM d, yyyy h:mm a');
    } catch {
      return timestamp;
    }
  };

  const handleExport = (format: 'csv' | 'json') => {
    exportMutation.mutate(format);
  };

  const clearFilters = () => {
    setFilters({});
    setSearchQuery('');
    setDateRange({
      start: format(subDays(new Date(), 30), 'yyyy-MM-dd'),
      end: format(new Date(), 'yyyy-MM-dd'),
    });
    setPage(0);
  };

  const hasActiveFilters = Object.keys(filters).length > 0 || searchQuery;

  if (isLoading && !logsData) {
    return <AuditLogSkeleton />;
  }

  return (
    <PageLayout
      title="Audit Log"
      description="Track all activity and changes in your organization"
    >
      {/* Header Actions */}
      <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
        <div className="flex items-center gap-2">
          <Badge variant="outline" className="text-muted-foreground">
            {totalElements.toLocaleString()} entries
          </Badge>
          {hasActiveFilters && (
            <Button variant="ghost" size="sm" onClick={clearFilters}>
              Clear filters
            </Button>
          )}
        </div>
        <div className="flex items-center gap-2">
          <Button variant="outline" size="sm" onClick={() => refetch()}>
            <RefreshCw className="h-4 w-4 mr-2" />
            Refresh
          </Button>
          <DropdownMenu>
            <DropdownMenuTrigger asChild>
              <Button variant="outline" size="sm">
                <Download className="h-4 w-4 mr-2" />
                Export
              </Button>
            </DropdownMenuTrigger>
            <DropdownMenuContent align="end">
              <DropdownMenuItem onClick={() => handleExport('csv')}>
                <FileSpreadsheet className="h-4 w-4 mr-2" />
                Export as CSV
              </DropdownMenuItem>
              <DropdownMenuItem onClick={() => handleExport('json')}>
                <FileJson className="h-4 w-4 mr-2" />
                Export as JSON
              </DropdownMenuItem>
            </DropdownMenuContent>
          </DropdownMenu>
        </div>
      </div>

      {/* Search and Filters */}
      <Card>
        <CardContent className="p-4">
          <div className="flex flex-col lg:flex-row gap-4">
            {/* Search */}
            <div className="relative flex-1">
              <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
              <Input
                placeholder="Search by user, action, or resource..."
                value={searchQuery}
                onChange={(e) => {
                  setSearchQuery(e.target.value);
                  setPage(0);
                }}
                className="pl-9"
              />
            </div>

            {/* Date Range */}
            <div className="flex items-center gap-2">
              <div className="flex items-center gap-2">
                <Input
                  type="date"
                  value={dateRange.start}
                  onChange={(e) => {
                    setDateRange((prev) => ({ ...prev, start: e.target.value }));
                    setPage(0);
                  }}
                  className="w-[140px]"
                />
                <span className="text-muted-foreground">to</span>
                <Input
                  type="date"
                  value={dateRange.end}
                  onChange={(e) => {
                    setDateRange((prev) => ({ ...prev, end: e.target.value }));
                    setPage(0);
                  }}
                  className="w-[140px]"
                />
              </div>
            </div>

            {/* Filter Toggle */}
            <Button
              variant={showFilters ? 'secondary' : 'outline'}
              onClick={() => setShowFilters(!showFilters)}
            >
              <Filter className="h-4 w-4 mr-2" />
              Filters
              {hasActiveFilters && (
                <Badge className="ml-2" variant="secondary">
                  {Object.keys(filters).length}
                </Badge>
              )}
            </Button>
          </div>

          {/* Expanded Filters */}
          <AnimatePresence>
            {showFilters && (
              <motion.div
                initial={{ height: 0, opacity: 0 }}
                animate={{ height: 'auto', opacity: 1 }}
                exit={{ height: 0, opacity: 0 }}
                className="overflow-hidden"
              >
                <div className="grid grid-cols-1 sm:grid-cols-3 gap-4 pt-4 mt-4 border-t">
                  {/* Action Filter */}
                  <div className="space-y-2">
                    <Label>Action</Label>
                    <Select
                      value={filters.action || ''}
                      onValueChange={(value) => {
                        setFilters((prev) => ({
                          ...prev,
                          action: value || undefined,
                        }));
                        setPage(0);
                      }}
                    >
                      <SelectTrigger>
                        <SelectValue placeholder="All actions" />
                      </SelectTrigger>
                      <SelectContent>
                        <SelectItem value="">All actions</SelectItem>
                        {filterOptions?.actions?.map((action) => (
                          <SelectItem key={action} value={action}>
                            {action.replace(/_/g, ' ')}
                          </SelectItem>
                        ))}
                      </SelectContent>
                    </Select>
                  </div>

                  {/* Resource Type Filter */}
                  <div className="space-y-2">
                    <Label>Resource Type</Label>
                    <Select
                      value={filters.resourceType || ''}
                      onValueChange={(value) => {
                        setFilters((prev) => ({
                          ...prev,
                          resourceType: value || undefined,
                        }));
                        setPage(0);
                      }}
                    >
                      <SelectTrigger>
                        <SelectValue placeholder="All types" />
                      </SelectTrigger>
                      <SelectContent>
                        <SelectItem value="">All types</SelectItem>
                        {filterOptions?.resourceTypes?.map((type) => (
                          <SelectItem key={type} value={type}>
                            {type.replace(/_/g, ' ')}
                          </SelectItem>
                        ))}
                      </SelectContent>
                    </Select>
                  </div>

                  {/* Status Filter */}
                  <div className="space-y-2">
                    <Label>Status</Label>
                    <Select
                      value={filters.success === undefined ? '' : String(filters.success)}
                      onValueChange={(value) => {
                        setFilters((prev) => ({
                          ...prev,
                          success: value === '' ? undefined : value === 'true',
                        }));
                        setPage(0);
                      }}
                    >
                      <SelectTrigger>
                        <SelectValue placeholder="All statuses" />
                      </SelectTrigger>
                      <SelectContent>
                        <SelectItem value="">All statuses</SelectItem>
                        <SelectItem value="true">Success</SelectItem>
                        <SelectItem value="false">Failed</SelectItem>
                      </SelectContent>
                    </Select>
                  </div>
                </div>
              </motion.div>
            )}
          </AnimatePresence>
        </CardContent>
      </Card>

      {/* Audit Log List */}
      <Card>
        <CardContent className="p-0">
          {logs.length > 0 ? (
            <div className="divide-y">
              {logs.map((entry, index) => (
                <motion.div
                  key={entry.id}
                  initial={{ opacity: 0, y: 10 }}
                  animate={{ opacity: 1, y: 0 }}
                  transition={{ delay: index * 0.02 }}
                  className="p-4 hover:bg-muted/50 cursor-pointer transition-colors"
                  onClick={() => setSelectedEntry(entry)}
                >
                  <div className="flex items-start justify-between gap-4">
                    <div className="flex items-start gap-4 flex-1 min-w-0">
                      {/* User Avatar */}
                      <div className="shrink-0">
                        {entry.user ? (
                          <UserAvatar
                            user={{
                              name: entry.user.name,
                              avatarUrl: entry.user.avatarUrl,
                            }}
                            size="sm"
                          />
                        ) : (
                          <div className="h-8 w-8 rounded-full bg-muted flex items-center justify-center">
                            <Settings className="h-4 w-4 text-muted-foreground" />
                          </div>
                        )}
                      </div>

                      {/* Entry Details */}
                      <div className="flex-1 min-w-0">
                        <div className="flex items-center gap-2 flex-wrap">
                          <span className="font-medium">
                            {entry.user?.name || 'System'}
                          </span>
                          <Badge
                            variant="secondary"
                            className={actionColors[entry.action] || ''}
                          >
                            {entry.action.replace(/_/g, ' ')}
                          </Badge>
                          <span className="text-muted-foreground">
                            {entry.resourceType?.toLowerCase().replace(/_/g, ' ')}
                          </span>
                          {entry.resourceName && (
                            <span className="text-muted-foreground truncate max-w-[200px]">
                              &quot;{entry.resourceName}&quot;
                            </span>
                          )}
                        </div>

                        <div className="flex items-center gap-3 mt-1 text-xs text-muted-foreground">
                          <span className="flex items-center gap-1">
                            <Clock className="h-3 w-3" />
                            {formatTimestamp(entry.timestamp)}
                          </span>
                          {entry.ipAddress && (
                            <span className="flex items-center gap-1">
                              <Globe className="h-3 w-3" />
                              {entry.ipAddress}
                            </span>
                          )}
                        </div>
                      </div>
                    </div>

                    {/* Status */}
                    <div className="shrink-0">
                      {entry.success ? (
                        <CheckCircle2 className="h-5 w-5 text-green-500" />
                      ) : (
                        <XCircle className="h-5 w-5 text-red-500" />
                      )}
                    </div>
                  </div>
                </motion.div>
              ))}
            </div>
          ) : (
            <div className="p-12 text-center">
              <ScrollText className="h-12 w-12 mx-auto text-muted-foreground/50 mb-4" />
              <h3 className="text-lg font-medium mb-2">No audit logs found</h3>
              <p className="text-sm text-muted-foreground">
                {hasActiveFilters
                  ? 'Try adjusting your filters or search query'
                  : 'Activity will appear here when actions are performed'}
              </p>
            </div>
          )}
        </CardContent>
      </Card>

      {/* Pagination */}
      {totalPages > 1 && (
        <div className="flex items-center justify-between">
          <p className="text-sm text-muted-foreground">
            Page {page + 1} of {totalPages}
          </p>
          <div className="flex items-center gap-2">
            <Button
              variant="outline"
              size="sm"
              onClick={() => setPage((p) => Math.max(0, p - 1))}
              disabled={page === 0}
            >
              Previous
            </Button>
            <Button
              variant="outline"
              size="sm"
              onClick={() => setPage((p) => Math.min(totalPages - 1, p + 1))}
              disabled={page >= totalPages - 1}
            >
              Next
            </Button>
          </div>
        </div>
      )}

      {/* Entry Detail Dialog */}
      <Dialog open={!!selectedEntry} onOpenChange={() => setSelectedEntry(null)}>
        <DialogContent className="max-w-2xl">
          <DialogHeader>
            <DialogTitle className="flex items-center gap-2">
              <Activity className="h-5 w-5" />
              Audit Log Entry
            </DialogTitle>
            <DialogDescription>
              Detailed information about this activity
            </DialogDescription>
          </DialogHeader>

          {selectedEntry && (
            <div className="space-y-4">
              {/* Basic Info */}
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <Label className="text-muted-foreground">User</Label>
                  <div className="flex items-center gap-2 mt-1">
                    {selectedEntry.user ? (
                      <>
                        <UserAvatar
                          user={{
                            name: selectedEntry.user.name,
                            avatarUrl: selectedEntry.user.avatarUrl,
                          }}
                          size="sm"
                        />
                        <span className="font-medium">{selectedEntry.user.name}</span>
                      </>
                    ) : (
                      <span className="text-muted-foreground">System</span>
                    )}
                  </div>
                </div>
                <div>
                  <Label className="text-muted-foreground">Timestamp</Label>
                  <p className="font-medium mt-1">
                    {formatTimestamp(selectedEntry.timestamp)}
                  </p>
                </div>
                <div>
                  <Label className="text-muted-foreground">Action</Label>
                  <Badge
                    className={`mt-1 ${actionColors[selectedEntry.action] || ''}`}
                  >
                    {selectedEntry.action.replace(/_/g, ' ')}
                  </Badge>
                </div>
                <div>
                  <Label className="text-muted-foreground">Status</Label>
                  <div className="flex items-center gap-2 mt-1">
                    {selectedEntry.success ? (
                      <>
                        <CheckCircle2 className="h-4 w-4 text-green-500" />
                        <span className="text-green-600">Success</span>
                      </>
                    ) : (
                      <>
                        <XCircle className="h-4 w-4 text-red-500" />
                        <span className="text-red-600">Failed</span>
                      </>
                    )}
                  </div>
                </div>
                <div>
                  <Label className="text-muted-foreground">Resource Type</Label>
                  <p className="font-medium mt-1">
                    {selectedEntry.resourceType?.replace(/_/g, ' ') || '-'}
                  </p>
                </div>
                <div>
                  <Label className="text-muted-foreground">Resource</Label>
                  <p className="font-medium mt-1">
                    {selectedEntry.resourceName || selectedEntry.resourceId || '-'}
                  </p>
                </div>
                <div>
                  <Label className="text-muted-foreground">IP Address</Label>
                  <p className="font-medium mt-1">{selectedEntry.ipAddress || '-'}</p>
                </div>
                <div>
                  <Label className="text-muted-foreground">User Agent</Label>
                  <p className="font-medium mt-1 text-xs truncate">
                    {selectedEntry.userAgent || '-'}
                  </p>
                </div>
              </div>

              {/* Changes */}
              {selectedEntry.changes && Object.keys(selectedEntry.changes).length > 0 && (
                <div>
                  <Label className="text-muted-foreground">Changes</Label>
                  <pre className="mt-2 p-3 bg-muted rounded-lg text-xs overflow-x-auto">
                    {JSON.stringify(selectedEntry.changes, null, 2)}
                  </pre>
                </div>
              )}

              {/* Failure Reason */}
              {!selectedEntry.success && selectedEntry.failureReason && (
                <div className="p-3 bg-red-50 dark:bg-red-950/30 border border-red-200 dark:border-red-900 rounded-lg">
                  <div className="flex items-center gap-2">
                    <AlertTriangle className="h-4 w-4 text-red-500" />
                    <Label className="text-red-700 dark:text-red-400">
                      Failure Reason
                    </Label>
                  </div>
                  <p className="text-sm text-red-600 dark:text-red-300 mt-1">
                    {selectedEntry.failureReason}
                  </p>
                </div>
              )}
            </div>
          )}

          <DialogFooter>
            <Button variant="outline" onClick={() => setSelectedEntry(null)}>
              Close
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>
    </PageLayout>
  );
}

function AuditLogSkeleton() {
  return (
    <PageLayout
      title="Audit Log"
      description="Track all activity and changes in your organization"
    >
      <div className="space-y-6">
        <div className="flex justify-between items-center">
          <Skeleton className="h-6 w-24" />
          <div className="flex gap-2">
            <Skeleton className="h-9 w-24" />
            <Skeleton className="h-9 w-24" />
          </div>
        </div>

        <Card>
          <CardContent className="p-4">
            <div className="flex gap-4">
              <Skeleton className="h-10 flex-1" />
              <Skeleton className="h-10 w-[320px]" />
              <Skeleton className="h-10 w-24" />
            </div>
          </CardContent>
        </Card>

        <Card>
          <CardContent className="p-0">
            {[1, 2, 3, 4, 5].map((i) => (
              <div key={i} className="flex items-center gap-4 p-4 border-b last:border-0">
                <Skeleton className="h-8 w-8 rounded-full" />
                <div className="flex-1 space-y-2">
                  <Skeleton className="h-4 w-3/4" />
                  <Skeleton className="h-3 w-1/2" />
                </div>
                <Skeleton className="h-5 w-5 rounded-full" />
              </div>
            ))}
          </CardContent>
        </Card>
      </div>
    </PageLayout>
  );
}
