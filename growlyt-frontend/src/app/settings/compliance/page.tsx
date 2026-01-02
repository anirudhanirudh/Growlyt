'use client';

import { useState } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import {
  FileCheck,
  Shield,
  Download,
  Trash2,
  Clock,
  CheckCircle2,
  AlertTriangle,
  XCircle,
  Plus,
  RefreshCw,
  AlertCircle,
  Calendar,
  User,
  Mail,
  FileText,
  Cookie,
  Database,
  TrendingUp,
} from 'lucide-react';
import { format, parseISO, differenceInDays } from 'date-fns';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { toast } from 'sonner';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import { PageLayout } from '@/components/layouts/page-layout';
import { Label } from '@/components/ui/label';
import { Textarea } from '@/components/ui/textarea';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from '@/components/ui/dialog';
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
import { gdprApi, type GdprRequest, type GdprDashboard } from '@/lib/api/enterprise';

const statusColors: Record<string, string> = {
  PENDING: 'bg-yellow-100 text-yellow-700 dark:bg-yellow-900/30 dark:text-yellow-400',
  IN_PROGRESS: 'bg-blue-100 text-blue-700 dark:bg-blue-900/30 dark:text-blue-400',
  COMPLETED: 'bg-green-100 text-green-700 dark:bg-green-900/30 dark:text-green-400',
  CANCELLED: 'bg-gray-100 text-gray-700 dark:bg-gray-900/30 dark:text-gray-400',
  OVERDUE: 'bg-red-100 text-red-700 dark:bg-red-900/30 dark:text-red-400',
};

const requestTypeIcons: Record<string, React.ReactNode> = {
  DATA_EXPORT: <Download className="h-4 w-4" />,
  DATA_DELETE: <Trash2 className="h-4 w-4" />,
  ACCESS_REQUEST: <FileText className="h-4 w-4" />,
  RECTIFICATION: <FileCheck className="h-4 w-4" />,
};

const exportRequestSchema = z.object({
  subjectEmail: z.string().email('Please enter a valid email'),
  subjectName: z.string().optional(),
  notes: z.string().optional(),
});

const deleteRequestSchema = z.object({
  subjectEmail: z.string().email('Please enter a valid email'),
  subjectName: z.string().optional(),
  scope: z.string().optional(),
  reason: z.string().optional(),
  confirmation: z.string().refine((val) => val === 'DELETE', {
    message: 'Please type DELETE to confirm',
  }),
  notes: z.string().optional(),
});

type ExportRequestFormData = z.infer<typeof exportRequestSchema>;
type DeleteRequestFormData = z.infer<typeof deleteRequestSchema>;

export default function CompliancePage() {
  const queryClient = useQueryClient();
  const [activeTab, setActiveTab] = useState('overview');
  const [requestFilter, setRequestFilter] = useState<string>('');
  const [showExportDialog, setShowExportDialog] = useState(false);
  const [showDeleteDialog, setShowDeleteDialog] = useState(false);
  const [selectedRequest, setSelectedRequest] = useState<GdprRequest | null>(null);
  const [page, setPage] = useState(0);

  // Fetch GDPR dashboard
  const { data: dashboard, isLoading: isDashboardLoading } = useQuery({
    queryKey: ['gdpr-dashboard'],
    queryFn: () => gdprApi.getDashboard(),
  });

  // Fetch requests
  const { data: requestsData, isLoading: isRequestsLoading } = useQuery({
    queryKey: ['gdpr-requests', requestFilter, page],
    queryFn: () => gdprApi.getRequests(requestFilter || undefined, { page, size: 20 }),
  });

  // Create export request mutation
  const createExportMutation = useMutation({
    mutationFn: (data: ExportRequestFormData) => gdprApi.createExportRequest(data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['gdpr-requests'] });
      queryClient.invalidateQueries({ queryKey: ['gdpr-dashboard'] });
      toast.success('Export request created', {
        description: 'The data export request has been submitted',
      });
      setShowExportDialog(false);
    },
    onError: () => {
      toast.error('Failed to create request', {
        description: 'Please try again later',
      });
    },
  });

  // Create delete request mutation
  const createDeleteMutation = useMutation({
    mutationFn: (data: DeleteRequestFormData) =>
      gdprApi.createDeleteRequest({
        subjectEmail: data.subjectEmail,
        subjectName: data.subjectName,
        scope: data.scope,
        reason: data.reason,
        confirmation: data.confirmation,
        notes: data.notes,
      }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['gdpr-requests'] });
      queryClient.invalidateQueries({ queryKey: ['gdpr-dashboard'] });
      toast.success('Deletion request created', {
        description: 'The data deletion request has been submitted',
      });
      setShowDeleteDialog(false);
    },
    onError: () => {
      toast.error('Failed to create request', {
        description: 'Please try again later',
      });
    },
  });

  // Update request mutation
  const updateRequestMutation = useMutation({
    mutationFn: ({ id, status, notes }: { id: string; status: string; notes?: string }) =>
      gdprApi.updateRequest(id, status, notes),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['gdpr-requests'] });
      queryClient.invalidateQueries({ queryKey: ['gdpr-dashboard'] });
      toast.success('Request updated');
      setSelectedRequest(null);
    },
    onError: () => {
      toast.error('Failed to update request');
    },
  });

  const requests = requestsData?.content || [];
  const totalElements = requestsData?.totalElements || 0;

  const formatDate = (dateString: string) => {
    try {
      return format(parseISO(dateString), 'MMM d, yyyy');
    } catch {
      return dateString;
    }
  };

  const getStatusDisplay = (request: GdprRequest) => {
    if (request.isOverdue) {
      return { status: 'OVERDUE', label: 'Overdue' };
    }
    return {
      status: request.status,
      label: request.status.replace(/_/g, ' '),
    };
  };

  if (isDashboardLoading) {
    return <ComplianceSkeleton />;
  }

  return (
    <PageLayout
      title="GDPR Compliance"
      description="Manage data privacy and compliance requests"
    >
      <Tabs value={activeTab} onValueChange={setActiveTab}>
        <TabsList className="mb-6">
          <TabsTrigger value="overview">Overview</TabsTrigger>
          <TabsTrigger value="requests">
            Requests
            {dashboard?.summary?.pendingRequests ? (
              <Badge variant="secondary" className="ml-2">
                {dashboard.summary.pendingRequests}
              </Badge>
            ) : null}
          </TabsTrigger>
          <TabsTrigger value="settings">Settings</TabsTrigger>
        </TabsList>

        {/* Overview Tab */}
        <TabsContent value="overview" className="space-y-6">
          {/* Compliance Status */}
          <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
            <Card
              className={
                dashboard?.complianceStatus?.gdprCompliant
                  ? 'border-green-200 bg-green-50 dark:border-green-900 dark:bg-green-950/20'
                  : 'border-red-200 bg-red-50 dark:border-red-900 dark:bg-red-950/20'
              }
            >
              <CardContent className="p-4">
                <div className="flex items-center justify-between">
                  <div className="flex items-center gap-3">
                    {dashboard?.complianceStatus?.gdprCompliant ? (
                      <CheckCircle2 className="h-8 w-8 text-green-600" />
                    ) : (
                      <AlertTriangle className="h-8 w-8 text-red-600" />
                    )}
                    <div>
                      <p className="font-semibold text-lg">GDPR Status</p>
                      <p
                        className={
                          dashboard?.complianceStatus?.gdprCompliant
                            ? 'text-green-700 dark:text-green-400'
                            : 'text-red-700 dark:text-red-400'
                        }
                      >
                        {dashboard?.complianceStatus?.gdprCompliant
                          ? 'Compliant'
                          : 'Action Required'}
                      </p>
                    </div>
                  </div>
                </div>
              </CardContent>
            </Card>

            <Card
              className={
                dashboard?.complianceStatus?.ccpaCompliant
                  ? 'border-green-200 bg-green-50 dark:border-green-900 dark:bg-green-950/20'
                  : 'border-yellow-200 bg-yellow-50 dark:border-yellow-900 dark:bg-yellow-950/20'
              }
            >
              <CardContent className="p-4">
                <div className="flex items-center justify-between">
                  <div className="flex items-center gap-3">
                    {dashboard?.complianceStatus?.ccpaCompliant ? (
                      <CheckCircle2 className="h-8 w-8 text-green-600" />
                    ) : (
                      <AlertCircle className="h-8 w-8 text-yellow-600" />
                    )}
                    <div>
                      <p className="font-semibold text-lg">CCPA Status</p>
                      <p
                        className={
                          dashboard?.complianceStatus?.ccpaCompliant
                            ? 'text-green-700 dark:text-green-400'
                            : 'text-yellow-700 dark:text-yellow-400'
                        }
                      >
                        {dashboard?.complianceStatus?.ccpaCompliant
                          ? 'Compliant'
                          : 'Review Needed'}
                      </p>
                    </div>
                  </div>
                </div>
              </CardContent>
            </Card>
          </div>

          {/* Stats Cards */}
          <div className="grid grid-cols-2 md:grid-cols-4 gap-4">
            <Card>
              <CardContent className="p-4">
                <div className="flex items-center gap-3">
                  <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-blue-100 dark:bg-blue-900/30">
                    <FileText className="h-5 w-5 text-blue-600 dark:text-blue-400" />
                  </div>
                  <div>
                    <p className="text-2xl font-bold">{dashboard?.summary?.totalRequests || 0}</p>
                    <p className="text-sm text-muted-foreground">Total Requests</p>
                  </div>
                </div>
              </CardContent>
            </Card>

            <Card>
              <CardContent className="p-4">
                <div className="flex items-center gap-3">
                  <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-yellow-100 dark:bg-yellow-900/30">
                    <Clock className="h-5 w-5 text-yellow-600 dark:text-yellow-400" />
                  </div>
                  <div>
                    <p className="text-2xl font-bold">{dashboard?.summary?.pendingRequests || 0}</p>
                    <p className="text-sm text-muted-foreground">Pending</p>
                  </div>
                </div>
              </CardContent>
            </Card>

            <Card>
              <CardContent className="p-4">
                <div className="flex items-center gap-3">
                  <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-red-100 dark:bg-red-900/30">
                    <AlertTriangle className="h-5 w-5 text-red-600 dark:text-red-400" />
                  </div>
                  <div>
                    <p className="text-2xl font-bold">{dashboard?.summary?.overdueRequests || 0}</p>
                    <p className="text-sm text-muted-foreground">Overdue</p>
                  </div>
                </div>
              </CardContent>
            </Card>

            <Card>
              <CardContent className="p-4">
                <div className="flex items-center gap-3">
                  <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-green-100 dark:bg-green-900/30">
                    <TrendingUp className="h-5 w-5 text-green-600 dark:text-green-400" />
                  </div>
                  <div>
                    <p className="text-2xl font-bold">
                      {dashboard?.summary?.averageResponseTimeDays?.toFixed(1) || '0'} days
                    </p>
                    <p className="text-sm text-muted-foreground">Avg Response</p>
                  </div>
                </div>
              </CardContent>
            </Card>
          </div>

          {/* Warnings and Recommendations */}
          {(dashboard?.complianceStatus?.warnings?.length ||
            dashboard?.complianceStatus?.recommendations?.length) && (
            <Card>
              <CardHeader>
                <CardTitle className="flex items-center gap-2">
                  <AlertCircle className="h-5 w-5" />
                  Compliance Alerts
                </CardTitle>
              </CardHeader>
              <CardContent className="space-y-4">
                {dashboard?.complianceStatus?.warnings?.map((warning, index) => (
                  <div
                    key={index}
                    className="flex items-start gap-3 p-3 bg-red-50 dark:bg-red-950/30 rounded-lg"
                  >
                    <AlertTriangle className="h-5 w-5 text-red-500 shrink-0 mt-0.5" />
                    <p className="text-sm text-red-700 dark:text-red-300">{warning}</p>
                  </div>
                ))}
                {dashboard?.complianceStatus?.recommendations?.map((rec, index) => (
                  <div
                    key={index}
                    className="flex items-start gap-3 p-3 bg-yellow-50 dark:bg-yellow-950/30 rounded-lg"
                  >
                    <AlertCircle className="h-5 w-5 text-yellow-500 shrink-0 mt-0.5" />
                    <p className="text-sm text-yellow-700 dark:text-yellow-300">{rec}</p>
                  </div>
                ))}
              </CardContent>
            </Card>
          )}

          {/* Recent Requests */}
          <Card>
            <CardHeader>
              <div className="flex items-center justify-between">
                <CardTitle>Recent Requests</CardTitle>
                <Button variant="outline" size="sm" onClick={() => setActiveTab('requests')}>
                  View All
                </Button>
              </div>
            </CardHeader>
            <CardContent>
              {dashboard?.recentRequests?.length ? (
                <div className="space-y-3">
                  {dashboard.recentRequests.slice(0, 5).map((request) => {
                    const statusDisplay = getStatusDisplay(request);
                    return (
                      <div
                        key={request.id}
                        className="flex items-center justify-between p-3 border rounded-lg"
                      >
                        <div className="flex items-center gap-3">
                          <div className="flex h-8 w-8 items-center justify-center rounded-full bg-muted">
                            {requestTypeIcons[request.requestType] || (
                              <FileText className="h-4 w-4" />
                            )}
                          </div>
                          <div>
                            <p className="font-medium text-sm">{request.subjectEmail}</p>
                            <p className="text-xs text-muted-foreground">
                              {request.requestType.replace(/_/g, ' ')} - Due{' '}
                              {formatDate(request.dueDate)}
                            </p>
                          </div>
                        </div>
                        <Badge className={statusColors[statusDisplay.status] || ''}>
                          {statusDisplay.label}
                        </Badge>
                      </div>
                    );
                  })}
                </div>
              ) : (
                <p className="text-center text-muted-foreground py-8">
                  No recent requests
                </p>
              )}
            </CardContent>
          </Card>
        </TabsContent>

        {/* Requests Tab */}
        <TabsContent value="requests" className="space-y-6">
          {/* Actions */}
          <div className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4">
            <Select value={requestFilter} onValueChange={setRequestFilter}>
              <SelectTrigger className="w-[200px]">
                <SelectValue placeholder="All requests" />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="">All requests</SelectItem>
                <SelectItem value="PENDING">Pending</SelectItem>
                <SelectItem value="IN_PROGRESS">In Progress</SelectItem>
                <SelectItem value="COMPLETED">Completed</SelectItem>
              </SelectContent>
            </Select>

            <div className="flex items-center gap-2">
              <Button variant="outline" onClick={() => setShowExportDialog(true)}>
                <Download className="h-4 w-4 mr-2" />
                Data Export Request
              </Button>
              <Button variant="outline" onClick={() => setShowDeleteDialog(true)}>
                <Trash2 className="h-4 w-4 mr-2" />
                Deletion Request
              </Button>
            </div>
          </div>

          {/* Requests List */}
          <Card>
            <CardContent className="p-0">
              {isRequestsLoading ? (
                <div className="p-4 space-y-4">
                  {[1, 2, 3].map((i) => (
                    <Skeleton key={i} className="h-20 w-full" />
                  ))}
                </div>
              ) : requests.length > 0 ? (
                <div className="divide-y">
                  {requests.map((request, index) => {
                    const statusDisplay = getStatusDisplay(request);
                    return (
                      <motion.div
                        key={request.id}
                        initial={{ opacity: 0, y: 10 }}
                        animate={{ opacity: 1, y: 0 }}
                        transition={{ delay: index * 0.02 }}
                        className="p-4 hover:bg-muted/50 cursor-pointer transition-colors"
                        onClick={() => setSelectedRequest(request)}
                      >
                        <div className="flex items-start justify-between gap-4">
                          <div className="flex items-start gap-4">
                            <div className="flex h-10 w-10 items-center justify-center rounded-full bg-muted">
                              {requestTypeIcons[request.requestType] || (
                                <FileText className="h-5 w-5" />
                              )}
                            </div>
                            <div>
                              <div className="flex items-center gap-2">
                                <p className="font-medium">{request.subjectEmail}</p>
                                <Badge className={statusColors[statusDisplay.status] || ''}>
                                  {statusDisplay.label}
                                </Badge>
                              </div>
                              <p className="text-sm text-muted-foreground mt-1">
                                {request.requestType.replace(/_/g, ' ')}
                                {request.subjectName && ` - ${request.subjectName}`}
                              </p>
                              <div className="flex items-center gap-4 mt-2 text-xs text-muted-foreground">
                                <span className="flex items-center gap-1">
                                  <Calendar className="h-3 w-3" />
                                  Requested {formatDate(request.requestedAt)}
                                </span>
                                <span
                                  className={`flex items-center gap-1 ${
                                    request.isOverdue
                                      ? 'text-red-600'
                                      : request.daysRemaining <= 7
                                      ? 'text-yellow-600'
                                      : ''
                                  }`}
                                >
                                  <Clock className="h-3 w-3" />
                                  {request.isOverdue
                                    ? `Overdue by ${Math.abs(request.daysRemaining)} days`
                                    : `${request.daysRemaining} days remaining`}
                                </span>
                              </div>
                            </div>
                          </div>
                        </div>
                      </motion.div>
                    );
                  })}
                </div>
              ) : (
                <div className="p-12 text-center">
                  <FileCheck className="h-12 w-12 mx-auto text-muted-foreground/50 mb-4" />
                  <h3 className="text-lg font-medium mb-2">No requests found</h3>
                  <p className="text-sm text-muted-foreground">
                    Data subject requests will appear here
                  </p>
                </div>
              )}
            </CardContent>
          </Card>
        </TabsContent>

        {/* Settings Tab */}
        <TabsContent value="settings" className="space-y-6">
          {/* Cookie Settings */}
          <Card>
            <CardHeader>
              <div className="flex items-center gap-3">
                <Cookie className="h-5 w-5" />
                <div>
                  <CardTitle>Cookie Consent</CardTitle>
                  <CardDescription>Configure cookie consent banner settings</CardDescription>
                </div>
              </div>
            </CardHeader>
            <CardContent className="space-y-4">
              <div className="flex items-center justify-between p-4 border rounded-lg">
                <div>
                  <p className="font-medium">Cookie Banner</p>
                  <p className="text-sm text-muted-foreground">
                    Show cookie consent banner to visitors
                  </p>
                </div>
                <Badge
                  variant={dashboard?.cookieSettings?.enabled ? 'default' : 'secondary'}
                >
                  {dashboard?.cookieSettings?.enabled ? 'Enabled' : 'Disabled'}
                </Badge>
              </div>
              <div className="flex items-center justify-between p-4 border rounded-lg">
                <div>
                  <p className="font-medium">Explicit Consent</p>
                  <p className="text-sm text-muted-foreground">
                    Require explicit consent before setting cookies
                  </p>
                </div>
                <Badge
                  variant={dashboard?.cookieSettings?.requireExplicitConsent ? 'default' : 'secondary'}
                >
                  {dashboard?.cookieSettings?.requireExplicitConsent ? 'Required' : 'Not Required'}
                </Badge>
              </div>
            </CardContent>
          </Card>

          {/* Data Retention */}
          <Card>
            <CardHeader>
              <div className="flex items-center gap-3">
                <Database className="h-5 w-5" />
                <div>
                  <CardTitle>Data Retention</CardTitle>
                  <CardDescription>Configure how long data is retained</CardDescription>
                </div>
              </div>
            </CardHeader>
            <CardContent className="space-y-4">
              <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
                <div className="p-4 border rounded-lg">
                  <p className="font-medium">Audit Logs</p>
                  <p className="text-2xl font-bold mt-1">
                    {dashboard?.dataRetention?.auditLogRetentionDays || 90} days
                  </p>
                </div>
                <div className="p-4 border rounded-lg">
                  <p className="font-medium">Session Logs</p>
                  <p className="text-2xl font-bold mt-1">
                    {dashboard?.dataRetention?.sessionLogRetentionDays || 30} days
                  </p>
                </div>
                <div className="p-4 border rounded-lg">
                  <p className="font-medium">Lead Data</p>
                  <p className="text-2xl font-bold mt-1">
                    {dashboard?.dataRetention?.leadDataRetentionDays || 365} days
                  </p>
                </div>
              </div>
              {dashboard?.dataRetention?.nextCleanupAt && (
                <p className="text-sm text-muted-foreground">
                  Next scheduled cleanup: {formatDate(dashboard.dataRetention.nextCleanupAt)}
                </p>
              )}
            </CardContent>
          </Card>
        </TabsContent>
      </Tabs>

      {/* Export Request Dialog */}
      <Dialog open={showExportDialog} onOpenChange={setShowExportDialog}>
        <DialogContent>
          <DialogHeader>
            <DialogTitle>Create Data Export Request</DialogTitle>
            <DialogDescription>
              Submit a request to export all data for a data subject
            </DialogDescription>
          </DialogHeader>
          <ExportRequestForm
            onSubmit={(data) => createExportMutation.mutate(data)}
            isLoading={createExportMutation.isPending}
            onCancel={() => setShowExportDialog(false)}
          />
        </DialogContent>
      </Dialog>

      {/* Delete Request Dialog */}
      <Dialog open={showDeleteDialog} onOpenChange={setShowDeleteDialog}>
        <DialogContent>
          <DialogHeader>
            <DialogTitle>Create Data Deletion Request</DialogTitle>
            <DialogDescription>
              Submit a request to delete all data for a data subject
            </DialogDescription>
          </DialogHeader>
          <DeleteRequestForm
            onSubmit={(data) => createDeleteMutation.mutate(data)}
            isLoading={createDeleteMutation.isPending}
            onCancel={() => setShowDeleteDialog(false)}
          />
        </DialogContent>
      </Dialog>

      {/* Request Detail Dialog */}
      <Dialog open={!!selectedRequest} onOpenChange={() => setSelectedRequest(null)}>
        <DialogContent className="max-w-lg">
          <DialogHeader>
            <DialogTitle>Request Details</DialogTitle>
          </DialogHeader>

          {selectedRequest && (
            <div className="space-y-4">
              <div className="grid grid-cols-2 gap-4">
                <div>
                  <Label className="text-muted-foreground">Subject Email</Label>
                  <p className="font-medium mt-1">{selectedRequest.subjectEmail}</p>
                </div>
                <div>
                  <Label className="text-muted-foreground">Type</Label>
                  <p className="font-medium mt-1">
                    {selectedRequest.requestType.replace(/_/g, ' ')}
                  </p>
                </div>
                <div>
                  <Label className="text-muted-foreground">Status</Label>
                  <div className="mt-1">
                    <Badge className={statusColors[selectedRequest.status] || ''}>
                      {selectedRequest.status.replace(/_/g, ' ')}
                    </Badge>
                  </div>
                </div>
                <div>
                  <Label className="text-muted-foreground">Due Date</Label>
                  <p className="font-medium mt-1">{formatDate(selectedRequest.dueDate)}</p>
                </div>
                <div>
                  <Label className="text-muted-foreground">Requested</Label>
                  <p className="font-medium mt-1">{formatDate(selectedRequest.requestedAt)}</p>
                </div>
                {selectedRequest.completedAt && (
                  <div>
                    <Label className="text-muted-foreground">Completed</Label>
                    <p className="font-medium mt-1">{formatDate(selectedRequest.completedAt)}</p>
                  </div>
                )}
              </div>

              {selectedRequest.notes && (
                <div>
                  <Label className="text-muted-foreground">Notes</Label>
                  <p className="mt-1 text-sm">{selectedRequest.notes}</p>
                </div>
              )}

              {selectedRequest.status !== 'COMPLETED' && selectedRequest.status !== 'CANCELLED' && (
                <div className="flex gap-2 pt-4 border-t">
                  {selectedRequest.status === 'PENDING' && (
                    <Button
                      onClick={() =>
                        updateRequestMutation.mutate({
                          id: selectedRequest.id,
                          status: 'IN_PROGRESS',
                        })
                      }
                      disabled={updateRequestMutation.isPending}
                    >
                      Start Processing
                    </Button>
                  )}
                  {selectedRequest.status === 'IN_PROGRESS' && (
                    <Button
                      onClick={() =>
                        updateRequestMutation.mutate({
                          id: selectedRequest.id,
                          status: 'COMPLETED',
                        })
                      }
                      disabled={updateRequestMutation.isPending}
                    >
                      Mark Complete
                    </Button>
                  )}
                  <Button
                    variant="outline"
                    onClick={() =>
                      updateRequestMutation.mutate({
                        id: selectedRequest.id,
                        status: 'CANCELLED',
                      })
                    }
                    disabled={updateRequestMutation.isPending}
                  >
                    Cancel Request
                  </Button>
                </div>
              )}
            </div>
          )}

          <DialogFooter>
            <Button variant="outline" onClick={() => setSelectedRequest(null)}>
              Close
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>
    </PageLayout>
  );
}

function ExportRequestForm({
  onSubmit,
  isLoading,
  onCancel,
}: {
  onSubmit: (data: ExportRequestFormData) => void;
  isLoading: boolean;
  onCancel: () => void;
}) {
  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm<ExportRequestFormData>({
    resolver: zodResolver(exportRequestSchema),
  });

  return (
    <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
      <div className="space-y-2">
        <Label htmlFor="subjectEmail" required>
          Subject Email
        </Label>
        <Input
          id="subjectEmail"
          type="email"
          placeholder="user@example.com"
          leftIcon={<Mail className="h-4 w-4" />}
          error={!!errors.subjectEmail}
          {...register('subjectEmail')}
        />
        {errors.subjectEmail && (
          <p className="text-xs text-destructive">{errors.subjectEmail.message}</p>
        )}
      </div>

      <div className="space-y-2">
        <Label htmlFor="subjectName">Subject Name (optional)</Label>
        <Input
          id="subjectName"
          placeholder="John Doe"
          leftIcon={<User className="h-4 w-4" />}
          {...register('subjectName')}
        />
      </div>

      <div className="space-y-2">
        <Label htmlFor="notes">Notes (optional)</Label>
        <Textarea id="notes" placeholder="Additional context..." {...register('notes')} />
      </div>

      <DialogFooter>
        <Button type="button" variant="outline" onClick={onCancel}>
          Cancel
        </Button>
        <Button type="submit" loading={isLoading}>
          <Download className="h-4 w-4 mr-2" />
          Create Request
        </Button>
      </DialogFooter>
    </form>
  );
}

function DeleteRequestForm({
  onSubmit,
  isLoading,
  onCancel,
}: {
  onSubmit: (data: DeleteRequestFormData) => void;
  isLoading: boolean;
  onCancel: () => void;
}) {
  const {
    register,
    handleSubmit,
    formState: { errors },
  } = useForm<DeleteRequestFormData>({
    resolver: zodResolver(deleteRequestSchema),
  });

  return (
    <form onSubmit={handleSubmit(onSubmit)} className="space-y-4">
      <div className="p-3 bg-red-50 dark:bg-red-950/30 border border-red-200 dark:border-red-900 rounded-lg">
        <div className="flex items-center gap-2">
          <AlertTriangle className="h-4 w-4 text-red-500" />
          <p className="text-sm text-red-700 dark:text-red-300 font-medium">
            This action is irreversible
          </p>
        </div>
        <p className="text-xs text-red-600 dark:text-red-400 mt-1">
          Data deletion requests permanently remove all user data and cannot be undone.
        </p>
      </div>

      <div className="space-y-2">
        <Label htmlFor="deleteSubjectEmail" required>
          Subject Email
        </Label>
        <Input
          id="deleteSubjectEmail"
          type="email"
          placeholder="user@example.com"
          leftIcon={<Mail className="h-4 w-4" />}
          error={!!errors.subjectEmail}
          {...register('subjectEmail')}
        />
        {errors.subjectEmail && (
          <p className="text-xs text-destructive">{errors.subjectEmail.message}</p>
        )}
      </div>

      <div className="space-y-2">
        <Label htmlFor="deleteSubjectName">Subject Name (optional)</Label>
        <Input
          id="deleteSubjectName"
          placeholder="John Doe"
          leftIcon={<User className="h-4 w-4" />}
          {...register('subjectName')}
        />
      </div>

      <div className="space-y-2">
        <Label htmlFor="reason">Reason (optional)</Label>
        <Input id="reason" placeholder="Reason for deletion" {...register('reason')} />
      </div>

      <div className="space-y-2">
        <Label htmlFor="deleteNotes">Notes (optional)</Label>
        <Textarea id="deleteNotes" placeholder="Additional context..." {...register('notes')} />
      </div>

      <div className="space-y-2">
        <Label htmlFor="confirmation" required>
          Type DELETE to confirm
        </Label>
        <Input
          id="confirmation"
          placeholder="DELETE"
          error={!!errors.confirmation}
          {...register('confirmation')}
        />
        {errors.confirmation && (
          <p className="text-xs text-destructive">{errors.confirmation.message}</p>
        )}
      </div>

      <DialogFooter>
        <Button type="button" variant="outline" onClick={onCancel}>
          Cancel
        </Button>
        <Button type="submit" variant="destructive" loading={isLoading}>
          <Trash2 className="h-4 w-4 mr-2" />
          Create Deletion Request
        </Button>
      </DialogFooter>
    </form>
  );
}

function ComplianceSkeleton() {
  return (
    <PageLayout
      title="GDPR Compliance"
      description="Manage data privacy and compliance requests"
    >
      <div className="space-y-6">
        <Skeleton className="h-10 w-64" />
        <div className="grid grid-cols-2 gap-4">
          <Skeleton className="h-24" />
          <Skeleton className="h-24" />
        </div>
        <div className="grid grid-cols-4 gap-4">
          <Skeleton className="h-20" />
          <Skeleton className="h-20" />
          <Skeleton className="h-20" />
          <Skeleton className="h-20" />
        </div>
        <Skeleton className="h-64" />
      </div>
    </PageLayout>
  );
}
