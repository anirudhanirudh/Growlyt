'use client';

import { useState } from 'react';
import { useRouter } from 'next/navigation';
import { motion, AnimatePresence } from 'framer-motion';
import {
  ArrowLeft,
  Plus,
  FileText,
  Calendar,
  Clock,
  Send,
  Download,
  Trash2,
  Edit2,
  Play,
  Pause,
  ChevronRight,
  Mail,
  Settings,
  LayoutTemplate,
  Eye,
} from 'lucide-react';
import { format } from 'date-fns';

import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
  DialogTrigger,
} from '@/components/ui/dialog';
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
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Textarea } from '@/components/ui/textarea';
import { Checkbox } from '@/components/ui/checkbox';

import {
  useReports,
  useReportTemplates,
  useCreateReport,
  useGenerateReport,
  useReportDeliveries,
  useScheduledReports,
  useCreateScheduledReport,
  usePauseScheduledReport,
  useResumeScheduledReport,
} from '@/hooks/useAnalytics';
import type { Report, ReportRequest, ScheduledReport, GenerateReportRequest, ReportType, ScheduleType, DateRangeType } from '@/types/analytics';

const REPORT_TYPES: { value: ReportType; label: string; description: string }[] = [
  { value: 'PERFORMANCE', label: 'Performance Report', description: 'Overall marketing performance metrics' },
  { value: 'SEO', label: 'SEO Report', description: 'Search engine optimization analytics' },
  { value: 'CONTENT', label: 'Content Report', description: 'Content performance and engagement' },
  { value: 'LEADS', label: 'Leads Report', description: 'Lead generation and conversion metrics' },
  { value: 'EXECUTIVE', label: 'Executive Summary', description: 'High-level overview for stakeholders' },
  { value: 'CUSTOM', label: 'Custom Report', description: 'Build your own report' },
];

const DATE_RANGES: { value: DateRangeType; label: string }[] = [
  { value: 'LAST_7_DAYS', label: 'Last 7 days' },
  { value: 'LAST_30_DAYS', label: 'Last 30 days' },
  { value: 'LAST_90_DAYS', label: 'Last 90 days' },
  { value: 'LAST_QUARTER', label: 'Last quarter' },
  { value: 'CUSTOM', label: 'Custom range' },
];

const SCHEDULE_TYPES: { value: ScheduleType; label: string }[] = [
  { value: 'DAILY', label: 'Daily' },
  { value: 'WEEKLY', label: 'Weekly' },
  { value: 'MONTHLY', label: 'Monthly' },
  { value: 'QUARTERLY', label: 'Quarterly' },
];

interface ReportCardProps {
  report: Report;
  onGenerate: () => void;
  onEdit: () => void;
  onDelete: () => void;
}

function ReportCard({ report, onGenerate, onEdit, onDelete }: ReportCardProps) {
  return (
    <Card className="hover:shadow-md transition-shadow">
      <CardContent className="p-4">
        <div className="flex items-start justify-between mb-3">
          <div className="flex items-center gap-3">
            <div className="p-2 rounded-lg bg-primary/10">
              <FileText className="h-5 w-5 text-primary" />
            </div>
            <div>
              <h3 className="font-medium">{report.name}</h3>
              <p className="text-xs text-muted-foreground">{report.description || 'No description'}</p>
            </div>
          </div>
          <DropdownMenu>
            <DropdownMenuTrigger asChild>
              <Button variant="ghost" size="icon" className="h-8 w-8">
                <ChevronRight className="h-4 w-4" />
              </Button>
            </DropdownMenuTrigger>
            <DropdownMenuContent align="end">
              <DropdownMenuItem onClick={onGenerate}>
                <Send className="h-4 w-4 mr-2" />
                Generate Now
              </DropdownMenuItem>
              <DropdownMenuItem onClick={onEdit}>
                <Edit2 className="h-4 w-4 mr-2" />
                Edit Report
              </DropdownMenuItem>
              <DropdownMenuSeparator />
              <DropdownMenuItem onClick={onDelete} className="text-destructive">
                <Trash2 className="h-4 w-4 mr-2" />
                Delete
              </DropdownMenuItem>
            </DropdownMenuContent>
          </DropdownMenu>
        </div>

        <div className="flex items-center gap-3 text-xs text-muted-foreground">
          <Badge variant="outline">{report.reportType}</Badge>
          <span className="flex items-center gap-1">
            <Calendar className="h-3 w-3" />
            {DATE_RANGES.find(d => d.value === report.dateRangeType)?.label || report.dateRangeType}
          </span>
          <span className="flex items-center gap-1">
            <LayoutTemplate className="h-3 w-3" />
            {report.sections?.length || 0} sections
          </span>
        </div>

        <div className="mt-3 pt-3 border-t flex items-center justify-between">
          <span className="text-xs text-muted-foreground">
            Created {format(new Date(report.createdAt), 'MMM d, yyyy')}
          </span>
          <Button size="sm" variant="outline" onClick={onGenerate}>
            <Send className="h-3.5 w-3.5 mr-1.5" />
            Generate
          </Button>
        </div>
      </CardContent>
    </Card>
  );
}

interface ScheduledReportCardProps {
  schedule: ScheduledReport;
  onPause: () => void;
  onResume: () => void;
  onDelete: () => void;
}

function ScheduledReportCard({ schedule, onPause, onResume, onDelete }: ScheduledReportCardProps) {
  return (
    <Card className={`hover:shadow-md transition-shadow ${!schedule.isActive ? 'opacity-60' : ''}`}>
      <CardContent className="p-4">
        <div className="flex items-start justify-between mb-3">
          <div className="flex items-center gap-3">
            <div className={`p-2 rounded-lg ${schedule.isActive ? 'bg-green-500/10' : 'bg-muted'}`}>
              <Clock className={`h-5 w-5 ${schedule.isActive ? 'text-green-500' : 'text-muted-foreground'}`} />
            </div>
            <div>
              <h3 className="font-medium">{schedule.reportName || 'Scheduled Report'}</h3>
              <p className="text-xs text-muted-foreground">
                {schedule.scheduleType} at {schedule.scheduleTime}
              </p>
            </div>
          </div>
          <div className="flex items-center gap-2">
            <Badge variant={schedule.isActive ? 'default' : 'secondary'}>
              {schedule.isActive ? 'Active' : 'Paused'}
            </Badge>
            <DropdownMenu>
              <DropdownMenuTrigger asChild>
                <Button variant="ghost" size="icon" className="h-8 w-8">
                  <ChevronRight className="h-4 w-4" />
                </Button>
              </DropdownMenuTrigger>
              <DropdownMenuContent align="end">
                {schedule.isActive ? (
                  <DropdownMenuItem onClick={onPause}>
                    <Pause className="h-4 w-4 mr-2" />
                    Pause Schedule
                  </DropdownMenuItem>
                ) : (
                  <DropdownMenuItem onClick={onResume}>
                    <Play className="h-4 w-4 mr-2" />
                    Resume Schedule
                  </DropdownMenuItem>
                )}
                <DropdownMenuSeparator />
                <DropdownMenuItem onClick={onDelete} className="text-destructive">
                  <Trash2 className="h-4 w-4 mr-2" />
                  Delete
                </DropdownMenuItem>
              </DropdownMenuContent>
            </DropdownMenu>
          </div>
        </div>

        <div className="flex items-center gap-3 text-xs text-muted-foreground mb-3">
          <span className="flex items-center gap-1">
            <Mail className="h-3 w-3" />
            {schedule.recipients?.length || 0} recipients
          </span>
          {schedule.nextSendAt && (
            <span className="flex items-center gap-1">
              <Calendar className="h-3 w-3" />
              Next: {format(new Date(schedule.nextSendAt), 'MMM d, HH:mm')}
            </span>
          )}
        </div>

        {schedule.lastSentAt && (
          <div className="text-xs text-muted-foreground">
            Last sent: {format(new Date(schedule.lastSentAt), 'MMM d, yyyy HH:mm')}
          </div>
        )}
      </CardContent>
    </Card>
  );
}

interface DeliveryRowProps {
  delivery: {
    id: string;
    reportName?: string;
    dateRangeStart: string;
    dateRangeEnd: string;
    fileUrl?: string;
    deliveryStatus: string;
    createdAt: string;
  };
}

function DeliveryRow({ delivery }: DeliveryRowProps) {
  return (
    <div className="flex items-center justify-between p-3 rounded-lg border hover:bg-muted/50 transition-colors">
      <div className="flex items-center gap-3">
        <FileText className="h-5 w-5 text-muted-foreground" />
        <div>
          <p className="font-medium text-sm">{delivery.reportName || 'Report'}</p>
          <p className="text-xs text-muted-foreground">
            {format(new Date(delivery.dateRangeStart), 'MMM d')} - {format(new Date(delivery.dateRangeEnd), 'MMM d, yyyy')}
          </p>
        </div>
      </div>
      <div className="flex items-center gap-3">
        <Badge variant={delivery.deliveryStatus === 'SENT' ? 'default' : 'secondary'}>
          {delivery.deliveryStatus}
        </Badge>
        <span className="text-xs text-muted-foreground">
          {format(new Date(delivery.createdAt), 'MMM d, HH:mm')}
        </span>
        {delivery.fileUrl && (
          <Button variant="ghost" size="icon" className="h-8 w-8" asChild>
            <a href={delivery.fileUrl} target="_blank" rel="noopener noreferrer">
              <Download className="h-4 w-4" />
            </a>
          </Button>
        )}
      </div>
    </div>
  );
}

export default function ReportsPage() {
  const router = useRouter();
  const [activeTab, setActiveTab] = useState('reports');
  const [isCreateDialogOpen, setIsCreateDialogOpen] = useState(false);
  const [isGenerateDialogOpen, setIsGenerateDialogOpen] = useState(false);
  const [selectedReportId, setSelectedReportId] = useState<string | null>(null);

  const { data: reportsData, isLoading: reportsLoading } = useReports();
  const { data: templates } = useReportTemplates();
  const { data: deliveriesData, isLoading: deliveriesLoading } = useReportDeliveries();
  const { data: scheduledData, isLoading: scheduledLoading } = useScheduledReports();

  const { mutate: createReport, isPending: isCreating } = useCreateReport();
  const { mutate: generateReport, isPending: isGenerating } = useGenerateReport();
  const { mutate: pauseSchedule } = usePauseScheduledReport();
  const { mutate: resumeSchedule } = useResumeScheduledReport();

  const [createFormData, setCreateFormData] = useState<Partial<ReportRequest>>({
    reportType: 'PERFORMANCE',
    dateRangeType: 'LAST_30_DAYS',
    includeAiInsights: true,
    includeRecommendations: true,
    sections: [],
  });

  const [generateEmails, setGenerateEmails] = useState('');

  const handleCreateReport = () => {
    if (createFormData.name && createFormData.reportType && createFormData.dateRangeType) {
      createReport({
        name: createFormData.name,
        description: createFormData.description,
        reportType: createFormData.reportType as ReportType,
        dateRangeType: createFormData.dateRangeType as DateRangeType,
        sections: createFormData.sections || [],
        includeAiInsights: createFormData.includeAiInsights,
        includeRecommendations: createFormData.includeRecommendations,
      }, {
        onSuccess: () => {
          setIsCreateDialogOpen(false);
          setCreateFormData({
            reportType: 'PERFORMANCE',
            dateRangeType: 'LAST_30_DAYS',
            includeAiInsights: true,
            includeRecommendations: true,
            sections: [],
          });
        },
      });
    }
  };

  const handleGenerateReport = () => {
    if (selectedReportId) {
      const emails = generateEmails.split(',').map(e => e.trim()).filter(Boolean);
      generateReport({
        reportId: selectedReportId,
        sendToEmails: emails.length > 0 ? emails : undefined,
        includeComparison: true,
      }, {
        onSuccess: () => {
          setIsGenerateDialogOpen(false);
          setSelectedReportId(null);
          setGenerateEmails('');
        },
      });
    }
  };

  const openGenerateDialog = (reportId: string) => {
    setSelectedReportId(reportId);
    setIsGenerateDialogOpen(true);
  };

  return (
    <div className="space-y-6">
      {/* Header */}
      <motion.div
        initial={{ opacity: 0, y: -10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ duration: 0.3 }}
        className="flex flex-col gap-4 md:flex-row md:items-center md:justify-between"
      >
        <div className="flex items-center gap-4">
          <Button variant="ghost" size="icon" onClick={() => router.push('/analytics')}>
            <ArrowLeft className="h-4 w-4" />
          </Button>
          <div>
            <h1 className="text-2xl font-bold tracking-tight">Reports</h1>
            <p className="text-muted-foreground text-sm">
              Create, schedule, and manage your reports
            </p>
          </div>
        </div>
        <Dialog open={isCreateDialogOpen} onOpenChange={setIsCreateDialogOpen}>
          <DialogTrigger asChild>
            <Button>
              <Plus className="h-4 w-4 mr-2" />
              Create Report
            </Button>
          </DialogTrigger>
          <DialogContent className="max-w-lg">
            <DialogHeader>
              <DialogTitle>Create New Report</DialogTitle>
              <DialogDescription>
                Define a report to track your marketing performance
              </DialogDescription>
            </DialogHeader>
            <div className="space-y-4 py-4">
              <div>
                <Label htmlFor="name">Report Name</Label>
                <Input
                  id="name"
                  value={createFormData.name || ''}
                  onChange={(e) => setCreateFormData({ ...createFormData, name: e.target.value })}
                  placeholder="e.g., Monthly Performance Report"
                />
              </div>

              <div>
                <Label htmlFor="description">Description</Label>
                <Textarea
                  id="description"
                  value={createFormData.description || ''}
                  onChange={(e) => setCreateFormData({ ...createFormData, description: e.target.value })}
                  placeholder="Brief description of this report..."
                  rows={2}
                />
              </div>

              <div className="grid grid-cols-2 gap-4">
                <div>
                  <Label>Report Type</Label>
                  <Select
                    value={createFormData.reportType}
                    onValueChange={(v: ReportType) => setCreateFormData({ ...createFormData, reportType: v })}
                  >
                    <SelectTrigger>
                      <SelectValue />
                    </SelectTrigger>
                    <SelectContent>
                      {REPORT_TYPES.map((type) => (
                        <SelectItem key={type.value} value={type.value}>
                          {type.label}
                        </SelectItem>
                      ))}
                    </SelectContent>
                  </Select>
                </div>

                <div>
                  <Label>Date Range</Label>
                  <Select
                    value={createFormData.dateRangeType}
                    onValueChange={(v: DateRangeType) => setCreateFormData({ ...createFormData, dateRangeType: v })}
                  >
                    <SelectTrigger>
                      <SelectValue />
                    </SelectTrigger>
                    <SelectContent>
                      {DATE_RANGES.map((range) => (
                        <SelectItem key={range.value} value={range.value}>
                          {range.label}
                        </SelectItem>
                      ))}
                    </SelectContent>
                  </Select>
                </div>
              </div>

              <div className="space-y-2">
                <div className="flex items-center space-x-2">
                  <Checkbox
                    id="aiInsights"
                    checked={createFormData.includeAiInsights}
                    onCheckedChange={(checked: boolean) =>
                      setCreateFormData({ ...createFormData, includeAiInsights: checked })
                    }
                  />
                  <Label htmlFor="aiInsights" className="text-sm font-normal">
                    Include AI Insights
                  </Label>
                </div>
                <div className="flex items-center space-x-2">
                  <Checkbox
                    id="recommendations"
                    checked={createFormData.includeRecommendations}
                    onCheckedChange={(checked: boolean) =>
                      setCreateFormData({ ...createFormData, includeRecommendations: checked })
                    }
                  />
                  <Label htmlFor="recommendations" className="text-sm font-normal">
                    Include Recommendations
                  </Label>
                </div>
              </div>
            </div>
            <DialogFooter>
              <Button variant="outline" onClick={() => setIsCreateDialogOpen(false)}>
                Cancel
              </Button>
              <Button onClick={handleCreateReport} disabled={isCreating || !createFormData.name}>
                {isCreating ? 'Creating...' : 'Create Report'}
              </Button>
            </DialogFooter>
          </DialogContent>
        </Dialog>
      </motion.div>

      {/* Tabs */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ duration: 0.3, delay: 0.1 }}
      >
        <Tabs value={activeTab} onValueChange={setActiveTab}>
          <TabsList>
            <TabsTrigger value="reports">
              <FileText className="h-4 w-4 mr-2" />
              Reports
            </TabsTrigger>
            <TabsTrigger value="scheduled">
              <Clock className="h-4 w-4 mr-2" />
              Scheduled
            </TabsTrigger>
            <TabsTrigger value="history">
              <Calendar className="h-4 w-4 mr-2" />
              History
            </TabsTrigger>
            <TabsTrigger value="templates">
              <LayoutTemplate className="h-4 w-4 mr-2" />
              Templates
            </TabsTrigger>
          </TabsList>

          <TabsContent value="reports" className="mt-4">
            {reportsLoading ? (
              <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
                {[1, 2, 3].map((i) => (
                  <Card key={i}>
                    <CardContent className="p-4">
                      <Skeleton className="h-24 w-full" />
                    </CardContent>
                  </Card>
                ))}
              </div>
            ) : (reportsData?.content || []).length > 0 ? (
              <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
                {(reportsData?.content || []).map((report) => (
                  <ReportCard
                    key={report.id}
                    report={report}
                    onGenerate={() => openGenerateDialog(report.id)}
                    onEdit={() => router.push(`/analytics/reports/${report.id}/edit`)}
                    onDelete={() => {}}
                  />
                ))}
              </div>
            ) : (
              <Card>
                <CardContent className="flex flex-col items-center justify-center py-12">
                  <FileText className="h-12 w-12 text-muted-foreground/50 mb-4" />
                  <h3 className="text-lg font-medium mb-1">No reports yet</h3>
                  <p className="text-sm text-muted-foreground mb-4">
                    Create your first report or start from a template
                  </p>
                  <Button onClick={() => setIsCreateDialogOpen(true)}>
                    <Plus className="h-4 w-4 mr-2" />
                    Create Report
                  </Button>
                </CardContent>
              </Card>
            )}
          </TabsContent>

          <TabsContent value="scheduled" className="mt-4">
            {scheduledLoading ? (
              <div className="grid gap-4 md:grid-cols-2">
                {[1, 2].map((i) => (
                  <Card key={i}>
                    <CardContent className="p-4">
                      <Skeleton className="h-20 w-full" />
                    </CardContent>
                  </Card>
                ))}
              </div>
            ) : (scheduledData?.content || []).length > 0 ? (
              <div className="grid gap-4 md:grid-cols-2">
                {(scheduledData?.content || []).map((schedule) => (
                  <ScheduledReportCard
                    key={schedule.id}
                    schedule={schedule}
                    onPause={() => pauseSchedule(schedule.id)}
                    onResume={() => resumeSchedule(schedule.id)}
                    onDelete={() => {}}
                  />
                ))}
              </div>
            ) : (
              <Card>
                <CardContent className="flex flex-col items-center justify-center py-12">
                  <Clock className="h-12 w-12 text-muted-foreground/50 mb-4" />
                  <h3 className="text-lg font-medium mb-1">No scheduled reports</h3>
                  <p className="text-sm text-muted-foreground">
                    Schedule a report to have it sent automatically
                  </p>
                </CardContent>
              </Card>
            )}
          </TabsContent>

          <TabsContent value="history" className="mt-4">
            <Card>
              <CardHeader>
                <CardTitle className="text-lg">Delivery History</CardTitle>
                <CardDescription>Previously generated and sent reports</CardDescription>
              </CardHeader>
              <CardContent>
                {deliveriesLoading ? (
                  <div className="space-y-3">
                    {[1, 2, 3].map((i) => (
                      <Skeleton key={i} className="h-16 w-full" />
                    ))}
                  </div>
                ) : (deliveriesData?.content || []).length > 0 ? (
                  <div className="space-y-3">
                    {(deliveriesData?.content || []).map((delivery) => (
                      <DeliveryRow key={delivery.id} delivery={delivery} />
                    ))}
                  </div>
                ) : (
                  <div className="text-center py-8">
                    <Calendar className="h-10 w-10 mx-auto text-muted-foreground/50 mb-2" />
                    <p className="text-sm text-muted-foreground">No reports generated yet</p>
                  </div>
                )}
              </CardContent>
            </Card>
          </TabsContent>

          <TabsContent value="templates" className="mt-4">
            <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
              {(templates || []).map((template) => (
                <Card key={template.id} className="hover:shadow-md transition-shadow cursor-pointer">
                  <CardContent className="p-4">
                    <div className="flex items-center gap-3 mb-3">
                      <div className="p-2 rounded-lg bg-primary/10">
                        <LayoutTemplate className="h-5 w-5 text-primary" />
                      </div>
                      <div>
                        <h3 className="font-medium">{template.name}</h3>
                        <p className="text-xs text-muted-foreground">{template.description}</p>
                      </div>
                    </div>
                    <Badge variant="outline">{template.reportType}</Badge>
                  </CardContent>
                </Card>
              ))}
              {(!templates || templates.length === 0) && (
                <Card className="col-span-full">
                  <CardContent className="text-center py-8">
                    <LayoutTemplate className="h-10 w-10 mx-auto text-muted-foreground/50 mb-2" />
                    <p className="text-sm text-muted-foreground">No templates available</p>
                  </CardContent>
                </Card>
              )}
            </div>
          </TabsContent>
        </Tabs>
      </motion.div>

      {/* Generate Report Dialog */}
      <Dialog open={isGenerateDialogOpen} onOpenChange={setIsGenerateDialogOpen}>
        <DialogContent>
          <DialogHeader>
            <DialogTitle>Generate Report</DialogTitle>
            <DialogDescription>
              Generate the report now and optionally send to recipients
            </DialogDescription>
          </DialogHeader>
          <div className="space-y-4 py-4">
            <div>
              <Label htmlFor="emails">Send to (optional)</Label>
              <Input
                id="emails"
                value={generateEmails}
                onChange={(e) => setGenerateEmails(e.target.value)}
                placeholder="email@example.com, another@example.com"
              />
              <p className="text-xs text-muted-foreground mt-1">
                Separate multiple emails with commas
              </p>
            </div>
          </div>
          <DialogFooter>
            <Button variant="outline" onClick={() => setIsGenerateDialogOpen(false)}>
              Cancel
            </Button>
            <Button onClick={handleGenerateReport} disabled={isGenerating}>
              {isGenerating ? 'Generating...' : 'Generate Report'}
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>
    </div>
  );
}
