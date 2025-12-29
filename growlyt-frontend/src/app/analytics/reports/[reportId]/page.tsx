'use client';

import { useState } from 'react';
import { useRouter, useParams } from 'next/navigation';
import { motion, AnimatePresence } from 'framer-motion';
import {
  ArrowLeft,
  Edit2,
  Send,
  Download,
  Calendar,
  Clock,
  FileText,
  LayoutTemplate,
  Mail,
  Plus,
  Settings,
  Trash2,
  Copy,
  ExternalLink,
  CheckCircle2,
  BarChart3,
  TrendingUp,
  Target,
  Users,
  Search,
  Lightbulb,
} from 'lucide-react';
import { format, subDays } from 'date-fns';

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
import { Separator } from '@/components/ui/separator';
import { Switch } from '@/components/ui/switch';
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from '@/components/ui/table';

import {
  useReport,
  useGenerateReport,
  useReportDeliveries,
  useCreateScheduledReport,
} from '@/hooks/useAnalytics';
import type { ReportSection, ScheduleType, DeliveryFormat, ReportRecipient } from '@/types/analytics';

const REPORT_TYPE_ICONS: Record<string, typeof FileText> = {
  PERFORMANCE: BarChart3,
  SEO: Search,
  CONTENT: FileText,
  LEADS: Users,
  EXECUTIVE: TrendingUp,
  CUSTOM: LayoutTemplate,
};

const SECTION_TYPES = [
  { type: 'TRAFFIC_OVERVIEW', label: 'Traffic Overview', icon: Users },
  { type: 'SEO_HEALTH', label: 'SEO Health', icon: Search },
  { type: 'KEYWORD_RANKINGS', label: 'Keyword Rankings', icon: TrendingUp },
  { type: 'CONTENT_PERFORMANCE', label: 'Content Performance', icon: FileText },
  { type: 'LEAD_METRICS', label: 'Lead Metrics', icon: Target },
  { type: 'GOAL_PROGRESS', label: 'Goal Progress', icon: CheckCircle2 },
  { type: 'AI_INSIGHTS', label: 'AI Insights', icon: Lightbulb },
  { type: 'RECOMMENDATIONS', label: 'Recommendations', icon: BarChart3 },
];

const DATE_RANGES: { value: string; label: string }[] = [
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

const DELIVERY_FORMATS: { value: DeliveryFormat; label: string }[] = [
  { value: 'PDF', label: 'PDF' },
  { value: 'CSV', label: 'CSV' },
  { value: 'HTML', label: 'HTML' },
  { value: 'JSON', label: 'JSON' },
];

interface SectionCardProps {
  section: ReportSection;
  onRemove: () => void;
  onMoveUp: () => void;
  onMoveDown: () => void;
  isFirst: boolean;
  isLast: boolean;
}

function SectionCard({ section, onRemove, onMoveUp, onMoveDown, isFirst, isLast }: SectionCardProps) {
  const sectionInfo = SECTION_TYPES.find(s => s.type === section.type);
  const Icon = sectionInfo?.icon || LayoutTemplate;

  return (
    <motion.div
      layout
      initial={{ opacity: 0, scale: 0.95 }}
      animate={{ opacity: 1, scale: 1 }}
      exit={{ opacity: 0, scale: 0.95 }}
      className="flex items-center gap-3 p-3 rounded-lg border bg-card hover:shadow-sm transition-shadow"
    >
      <div className="p-2 rounded-lg bg-primary/10">
        <Icon className="h-4 w-4 text-primary" />
      </div>
      <div className="flex-1">
        <p className="font-medium text-sm">{section.title || sectionInfo?.label || section.type}</p>
        <p className="text-xs text-muted-foreground">Order: {section.order}</p>
      </div>
      <div className="flex items-center gap-1">
        <Button
          variant="ghost"
          size="icon"
          className="h-7 w-7"
          onClick={onMoveUp}
          disabled={isFirst}
        >
          <svg className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M5 15l7-7 7 7" />
          </svg>
        </Button>
        <Button
          variant="ghost"
          size="icon"
          className="h-7 w-7"
          onClick={onMoveDown}
          disabled={isLast}
        >
          <svg className="h-4 w-4" fill="none" viewBox="0 0 24 24" stroke="currentColor">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19 9l-7 7-7-7" />
          </svg>
        </Button>
        <Button
          variant="ghost"
          size="icon"
          className="h-7 w-7 text-destructive hover:text-destructive"
          onClick={onRemove}
        >
          <Trash2 className="h-4 w-4" />
        </Button>
      </div>
    </motion.div>
  );
}

export default function ReportViewerPage() {
  const router = useRouter();
  const params = useParams();
  const reportId = params.reportId as string;

  const [activeTab, setActiveTab] = useState('overview');
  const [isGenerateDialogOpen, setIsGenerateDialogOpen] = useState(false);
  const [isScheduleDialogOpen, setIsScheduleDialogOpen] = useState(false);
  const [generateEmails, setGenerateEmails] = useState('');
  const [includeComparison, setIncludeComparison] = useState(true);

  const [scheduleForm, setScheduleForm] = useState<{
    scheduleType: ScheduleType;
    scheduleDay: number;
    scheduleTime: string;
    timezone: string;
    recipients: string;
    deliveryFormat: DeliveryFormat;
  }>({
    scheduleType: 'WEEKLY',
    scheduleDay: 1,
    scheduleTime: '09:00',
    timezone: Intl.DateTimeFormat().resolvedOptions().timeZone,
    recipients: '',
    deliveryFormat: 'PDF',
  });

  const { data: report, isLoading: reportLoading } = useReport(reportId);
  const { data: deliveriesData, isLoading: deliveriesLoading } = useReportDeliveries();
  const { mutate: generateReport, isPending: isGenerating } = useGenerateReport();
  const { mutate: createSchedule, isPending: isCreatingSchedule } = useCreateScheduledReport();

  const reportDeliveries = (deliveriesData?.content || []).filter(d => d.reportId === reportId);
  const ReportIcon = report ? REPORT_TYPE_ICONS[report.reportType] || FileText : FileText;

  const handleGenerateReport = () => {
    const emails = generateEmails.split(',').map(e => e.trim()).filter(Boolean);
    generateReport({
      reportId,
      sendToEmails: emails.length > 0 ? emails : undefined,
      includeComparison,
    }, {
      onSuccess: () => {
        setIsGenerateDialogOpen(false);
        setGenerateEmails('');
      },
    });
  };

  const handleCreateSchedule = () => {
    const recipients: ReportRecipient[] = scheduleForm.recipients
      .split(',')
      .map(e => e.trim())
      .filter(Boolean)
      .map(email => ({ email }));

    if (recipients.length === 0) {
      return;
    }

    createSchedule({
      reportId,
      scheduleType: scheduleForm.scheduleType,
      scheduleDay: scheduleForm.scheduleDay,
      scheduleTime: scheduleForm.scheduleTime,
      timezone: scheduleForm.timezone,
      recipients,
      deliveryFormat: scheduleForm.deliveryFormat,
    }, {
      onSuccess: () => {
        setIsScheduleDialogOpen(false);
        setScheduleForm({
          scheduleType: 'WEEKLY',
          scheduleDay: 1,
          scheduleTime: '09:00',
          timezone: Intl.DateTimeFormat().resolvedOptions().timeZone,
          recipients: '',
          deliveryFormat: 'PDF',
        });
      },
    });
  };

  const copyReportLink = () => {
    navigator.clipboard.writeText(window.location.href);
  };

  if (reportLoading) {
    return (
      <div className="space-y-6">
        <div className="flex items-center gap-4">
          <Skeleton className="h-10 w-10" />
          <div className="space-y-2">
            <Skeleton className="h-6 w-48" />
            <Skeleton className="h-4 w-64" />
          </div>
        </div>
        <div className="grid gap-6 md:grid-cols-2">
          <Skeleton className="h-64" />
          <Skeleton className="h-64" />
        </div>
      </div>
    );
  }

  if (!report) {
    return (
      <div className="space-y-6">
        <div className="flex items-center gap-4">
          <Button variant="ghost" size="icon" onClick={() => router.push('/analytics/reports')}>
            <ArrowLeft className="h-4 w-4" />
          </Button>
          <div>
            <h1 className="text-2xl font-bold tracking-tight">Report Not Found</h1>
            <p className="text-muted-foreground text-sm">
              The report you are looking for does not exist or has been deleted.
            </p>
          </div>
        </div>
      </div>
    );
  }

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
          <Button variant="ghost" size="icon" onClick={() => router.push('/analytics/reports')}>
            <ArrowLeft className="h-4 w-4" />
          </Button>
          <div className="p-3 rounded-xl bg-primary/10">
            <ReportIcon className="h-6 w-6 text-primary" />
          </div>
          <div>
            <div className="flex items-center gap-2">
              <h1 className="text-2xl font-bold tracking-tight">{report.name}</h1>
              {report.isTemplate && (
                <Badge variant="secondary">Template</Badge>
              )}
            </div>
            <p className="text-muted-foreground text-sm">
              {report.description || 'No description provided'}
            </p>
          </div>
        </div>
        <div className="flex items-center gap-2">
          <DropdownMenu>
            <DropdownMenuTrigger asChild>
              <Button variant="outline">
                <Settings className="h-4 w-4 mr-2" />
                Actions
              </Button>
            </DropdownMenuTrigger>
            <DropdownMenuContent align="end">
              <DropdownMenuItem onClick={() => router.push(`/analytics/reports/${reportId}/edit`)}>
                <Edit2 className="h-4 w-4 mr-2" />
                Edit Report
              </DropdownMenuItem>
              <DropdownMenuItem onClick={copyReportLink}>
                <Copy className="h-4 w-4 mr-2" />
                Copy Link
              </DropdownMenuItem>
              <DropdownMenuItem onClick={() => setIsScheduleDialogOpen(true)}>
                <Clock className="h-4 w-4 mr-2" />
                Schedule Delivery
              </DropdownMenuItem>
              <DropdownMenuSeparator />
              <DropdownMenuItem className="text-destructive">
                <Trash2 className="h-4 w-4 mr-2" />
                Delete Report
              </DropdownMenuItem>
            </DropdownMenuContent>
          </DropdownMenu>
          <Button onClick={() => setIsGenerateDialogOpen(true)}>
            <Send className="h-4 w-4 mr-2" />
            Generate Now
          </Button>
        </div>
      </motion.div>

      {/* Report Details */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ duration: 0.3, delay: 0.1 }}
      >
        <Tabs value={activeTab} onValueChange={setActiveTab}>
          <TabsList>
            <TabsTrigger value="overview">Overview</TabsTrigger>
            <TabsTrigger value="sections">Sections</TabsTrigger>
            <TabsTrigger value="history">History</TabsTrigger>
            <TabsTrigger value="settings">Settings</TabsTrigger>
          </TabsList>

          <TabsContent value="overview" className="mt-4 space-y-6">
            {/* Info Cards */}
            <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-4">
              <Card>
                <CardContent className="p-4">
                  <div className="flex items-center gap-3">
                    <div className="p-2 rounded-lg bg-blue-500/10">
                      <FileText className="h-5 w-5 text-blue-500" />
                    </div>
                    <div>
                      <p className="text-sm text-muted-foreground">Report Type</p>
                      <p className="font-semibold">{report.reportType}</p>
                    </div>
                  </div>
                </CardContent>
              </Card>

              <Card>
                <CardContent className="p-4">
                  <div className="flex items-center gap-3">
                    <div className="p-2 rounded-lg bg-green-500/10">
                      <Calendar className="h-5 w-5 text-green-500" />
                    </div>
                    <div>
                      <p className="text-sm text-muted-foreground">Date Range</p>
                      <p className="font-semibold">
                        {DATE_RANGES.find(d => d.value === report.dateRangeType)?.label || report.dateRangeType}
                      </p>
                    </div>
                  </div>
                </CardContent>
              </Card>

              <Card>
                <CardContent className="p-4">
                  <div className="flex items-center gap-3">
                    <div className="p-2 rounded-lg bg-purple-500/10">
                      <LayoutTemplate className="h-5 w-5 text-purple-500" />
                    </div>
                    <div>
                      <p className="text-sm text-muted-foreground">Sections</p>
                      <p className="font-semibold">{report.sections?.length || 0} sections</p>
                    </div>
                  </div>
                </CardContent>
              </Card>

              <Card>
                <CardContent className="p-4">
                  <div className="flex items-center gap-3">
                    <div className="p-2 rounded-lg bg-orange-500/10">
                      <Clock className="h-5 w-5 text-orange-500" />
                    </div>
                    <div>
                      <p className="text-sm text-muted-foreground">Created</p>
                      <p className="font-semibold">{format(new Date(report.createdAt), 'MMM d, yyyy')}</p>
                    </div>
                  </div>
                </CardContent>
              </Card>
            </div>

            {/* Features */}
            <Card>
              <CardHeader>
                <CardTitle className="text-lg">Report Features</CardTitle>
                <CardDescription>Features enabled for this report</CardDescription>
              </CardHeader>
              <CardContent>
                <div className="grid gap-4 md:grid-cols-2">
                  <div className="flex items-center justify-between p-3 rounded-lg border">
                    <div className="flex items-center gap-3">
                      <Lightbulb className="h-5 w-5 text-muted-foreground" />
                      <div>
                        <p className="font-medium text-sm">AI Insights</p>
                        <p className="text-xs text-muted-foreground">Include AI-generated insights</p>
                      </div>
                    </div>
                    <Badge variant={report.includeAiInsights ? 'default' : 'secondary'}>
                      {report.includeAiInsights ? 'Enabled' : 'Disabled'}
                    </Badge>
                  </div>

                  <div className="flex items-center justify-between p-3 rounded-lg border">
                    <div className="flex items-center gap-3">
                      <Target className="h-5 w-5 text-muted-foreground" />
                      <div>
                        <p className="font-medium text-sm">Recommendations</p>
                        <p className="text-xs text-muted-foreground">Include actionable recommendations</p>
                      </div>
                    </div>
                    <Badge variant={report.includeRecommendations ? 'default' : 'secondary'}>
                      {report.includeRecommendations ? 'Enabled' : 'Disabled'}
                    </Badge>
                  </div>
                </div>
              </CardContent>
            </Card>

            {/* Recent Deliveries Preview */}
            <Card>
              <CardHeader className="flex flex-row items-center justify-between">
                <div>
                  <CardTitle className="text-lg">Recent Deliveries</CardTitle>
                  <CardDescription>Last 5 report generations</CardDescription>
                </div>
                <Button variant="outline" size="sm" onClick={() => setActiveTab('history')}>
                  View All
                </Button>
              </CardHeader>
              <CardContent>
                {reportDeliveries.length > 0 ? (
                  <div className="space-y-3">
                    {reportDeliveries.slice(0, 5).map((delivery) => (
                      <div
                        key={delivery.id}
                        className="flex items-center justify-between p-3 rounded-lg border hover:bg-muted/50 transition-colors"
                      >
                        <div className="flex items-center gap-3">
                          <FileText className="h-5 w-5 text-muted-foreground" />
                          <div>
                            <p className="font-medium text-sm">
                              {format(new Date(delivery.dateRangeStart), 'MMM d')} - {format(new Date(delivery.dateRangeEnd), 'MMM d, yyyy')}
                            </p>
                            <p className="text-xs text-muted-foreground">
                              Generated {format(new Date(delivery.createdAt), 'MMM d, yyyy HH:mm')}
                            </p>
                          </div>
                        </div>
                        <div className="flex items-center gap-2">
                          <Badge variant={delivery.deliveryStatus === 'SENT' ? 'default' : 'secondary'}>
                            {delivery.deliveryStatus}
                          </Badge>
                          {delivery.fileUrl && (
                            <Button variant="ghost" size="icon" className="h-8 w-8" asChild>
                              <a href={delivery.fileUrl} target="_blank" rel="noopener noreferrer">
                                <Download className="h-4 w-4" />
                              </a>
                            </Button>
                          )}
                        </div>
                      </div>
                    ))}
                  </div>
                ) : (
                  <div className="text-center py-8">
                    <FileText className="h-10 w-10 mx-auto text-muted-foreground/50 mb-2" />
                    <p className="text-sm text-muted-foreground">No reports generated yet</p>
                    <Button variant="outline" size="sm" className="mt-3" onClick={() => setIsGenerateDialogOpen(true)}>
                      Generate First Report
                    </Button>
                  </div>
                )}
              </CardContent>
            </Card>
          </TabsContent>

          <TabsContent value="sections" className="mt-4">
            <Card>
              <CardHeader className="flex flex-row items-center justify-between">
                <div>
                  <CardTitle className="text-lg">Report Sections</CardTitle>
                  <CardDescription>Sections included in this report</CardDescription>
                </div>
                <Button variant="outline" size="sm" onClick={() => router.push(`/analytics/reports/${reportId}/edit`)}>
                  <Edit2 className="h-4 w-4 mr-2" />
                  Edit Sections
                </Button>
              </CardHeader>
              <CardContent>
                {(report.sections || []).length > 0 ? (
                  <div className="space-y-3">
                    <AnimatePresence mode="popLayout">
                      {(report.sections || [])
                        .sort((a, b) => a.order - b.order)
                        .map((section, index) => (
                          <SectionCard
                            key={`${section.type}-${section.order}`}
                            section={section}
                            onRemove={() => {}}
                            onMoveUp={() => {}}
                            onMoveDown={() => {}}
                            isFirst={index === 0}
                            isLast={index === (report.sections?.length || 0) - 1}
                          />
                        ))}
                    </AnimatePresence>
                  </div>
                ) : (
                  <div className="text-center py-8">
                    <LayoutTemplate className="h-10 w-10 mx-auto text-muted-foreground/50 mb-2" />
                    <p className="text-sm text-muted-foreground">No sections configured</p>
                    <Button variant="outline" size="sm" className="mt-3" onClick={() => router.push(`/analytics/reports/${reportId}/edit`)}>
                      Add Sections
                    </Button>
                  </div>
                )}
              </CardContent>
            </Card>
          </TabsContent>

          <TabsContent value="history" className="mt-4">
            <Card>
              <CardHeader>
                <CardTitle className="text-lg">Delivery History</CardTitle>
                <CardDescription>All generated reports and their delivery status</CardDescription>
              </CardHeader>
              <CardContent>
                {deliveriesLoading ? (
                  <div className="space-y-3">
                    {[1, 2, 3].map((i) => (
                      <Skeleton key={i} className="h-16 w-full" />
                    ))}
                  </div>
                ) : reportDeliveries.length > 0 ? (
                  <Table>
                    <TableHeader>
                      <TableRow>
                        <TableHead>Date Range</TableHead>
                        <TableHead>Generated</TableHead>
                        <TableHead>Status</TableHead>
                        <TableHead>Size</TableHead>
                        <TableHead className="text-right">Actions</TableHead>
                      </TableRow>
                    </TableHeader>
                    <TableBody>
                      {reportDeliveries.map((delivery) => (
                        <TableRow key={delivery.id}>
                          <TableCell className="font-medium">
                            {format(new Date(delivery.dateRangeStart), 'MMM d')} - {format(new Date(delivery.dateRangeEnd), 'MMM d, yyyy')}
                          </TableCell>
                          <TableCell>{format(new Date(delivery.createdAt), 'MMM d, yyyy HH:mm')}</TableCell>
                          <TableCell>
                            <Badge variant={delivery.deliveryStatus === 'SENT' ? 'default' : delivery.deliveryStatus === 'FAILED' ? 'destructive' : 'secondary'}>
                              {delivery.deliveryStatus}
                            </Badge>
                          </TableCell>
                          <TableCell>
                            {delivery.fileSize ? `${Math.round(delivery.fileSize / 1024)} KB` : '-'}
                          </TableCell>
                          <TableCell className="text-right">
                            {delivery.fileUrl && (
                              <Button variant="ghost" size="sm" asChild>
                                <a href={delivery.fileUrl} target="_blank" rel="noopener noreferrer">
                                  <Download className="h-4 w-4 mr-1" />
                                  Download
                                </a>
                              </Button>
                            )}
                          </TableCell>
                        </TableRow>
                      ))}
                    </TableBody>
                  </Table>
                ) : (
                  <div className="text-center py-8">
                    <Calendar className="h-10 w-10 mx-auto text-muted-foreground/50 mb-2" />
                    <p className="text-sm text-muted-foreground">No delivery history</p>
                  </div>
                )}
              </CardContent>
            </Card>
          </TabsContent>

          <TabsContent value="settings" className="mt-4 space-y-6">
            {/* Branding */}
            <Card>
              <CardHeader>
                <CardTitle className="text-lg">Report Branding</CardTitle>
                <CardDescription>Customize the look and feel of generated reports</CardDescription>
              </CardHeader>
              <CardContent>
                <div className="grid gap-4 md:grid-cols-2">
                  <div>
                    <Label className="text-sm text-muted-foreground">Logo URL</Label>
                    <p className="font-medium">{report.branding?.logoUrl || 'Not set'}</p>
                  </div>
                  <div>
                    <Label className="text-sm text-muted-foreground">Primary Color</Label>
                    <div className="flex items-center gap-2">
                      {report.branding?.primaryColor ? (
                        <>
                          <div
                            className="w-6 h-6 rounded border"
                            style={{ backgroundColor: report.branding.primaryColor }}
                          />
                          <span className="font-medium">{report.branding.primaryColor}</span>
                        </>
                      ) : (
                        <span className="font-medium">Not set</span>
                      )}
                    </div>
                  </div>
                  <div className="md:col-span-2">
                    <Label className="text-sm text-muted-foreground">Header Text</Label>
                    <p className="font-medium">{report.branding?.headerText || 'Not set'}</p>
                  </div>
                  <div className="md:col-span-2">
                    <Label className="text-sm text-muted-foreground">Footer Text</Label>
                    <p className="font-medium">{report.branding?.footerText || 'Not set'}</p>
                  </div>
                </div>
              </CardContent>
            </Card>

            {/* Metadata */}
            <Card>
              <CardHeader>
                <CardTitle className="text-lg">Report Metadata</CardTitle>
                <CardDescription>Additional information about this report</CardDescription>
              </CardHeader>
              <CardContent>
                <div className="grid gap-4 md:grid-cols-2">
                  <div>
                    <Label className="text-sm text-muted-foreground">Report ID</Label>
                    <p className="font-mono text-sm">{report.id}</p>
                  </div>
                  <div>
                    <Label className="text-sm text-muted-foreground">Organization ID</Label>
                    <p className="font-mono text-sm">{report.organizationId}</p>
                  </div>
                  <div>
                    <Label className="text-sm text-muted-foreground">Created By</Label>
                    <p className="font-medium">{report.createdBy || 'Unknown'}</p>
                  </div>
                  <div>
                    <Label className="text-sm text-muted-foreground">Last Updated</Label>
                    <p className="font-medium">{format(new Date(report.updatedAt), 'MMM d, yyyy HH:mm')}</p>
                  </div>
                </div>
              </CardContent>
            </Card>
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
            <div className="flex items-center justify-between">
              <div>
                <Label htmlFor="comparison">Include comparison</Label>
                <p className="text-xs text-muted-foreground">
                  Compare with previous period
                </p>
              </div>
              <Switch
                id="comparison"
                checked={includeComparison}
                onCheckedChange={setIncludeComparison}
              />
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

      {/* Schedule Report Dialog */}
      <Dialog open={isScheduleDialogOpen} onOpenChange={setIsScheduleDialogOpen}>
        <DialogContent className="max-w-lg">
          <DialogHeader>
            <DialogTitle>Schedule Report Delivery</DialogTitle>
            <DialogDescription>
              Set up automatic report generation and delivery
            </DialogDescription>
          </DialogHeader>
          <div className="space-y-4 py-4">
            <div className="grid grid-cols-2 gap-4">
              <div>
                <Label>Frequency</Label>
                <Select
                  value={scheduleForm.scheduleType}
                  onValueChange={(v: ScheduleType) => setScheduleForm({ ...scheduleForm, scheduleType: v })}
                >
                  <SelectTrigger>
                    <SelectValue />
                  </SelectTrigger>
                  <SelectContent>
                    {SCHEDULE_TYPES.map((type) => (
                      <SelectItem key={type.value} value={type.value}>
                        {type.label}
                      </SelectItem>
                    ))}
                  </SelectContent>
                </Select>
              </div>

              <div>
                <Label>Format</Label>
                <Select
                  value={scheduleForm.deliveryFormat}
                  onValueChange={(v: DeliveryFormat) => setScheduleForm({ ...scheduleForm, deliveryFormat: v })}
                >
                  <SelectTrigger>
                    <SelectValue />
                  </SelectTrigger>
                  <SelectContent>
                    {DELIVERY_FORMATS.map((format) => (
                      <SelectItem key={format.value} value={format.value}>
                        {format.label}
                      </SelectItem>
                    ))}
                  </SelectContent>
                </Select>
              </div>
            </div>

            {scheduleForm.scheduleType !== 'DAILY' && (
              <div>
                <Label>Day</Label>
                <Select
                  value={scheduleForm.scheduleDay.toString()}
                  onValueChange={(v) => setScheduleForm({ ...scheduleForm, scheduleDay: parseInt(v) })}
                >
                  <SelectTrigger>
                    <SelectValue />
                  </SelectTrigger>
                  <SelectContent>
                    {scheduleForm.scheduleType === 'WEEKLY' ? (
                      ['Sunday', 'Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday'].map((day, i) => (
                        <SelectItem key={i} value={i.toString()}>
                          {day}
                        </SelectItem>
                      ))
                    ) : (
                      Array.from({ length: 28 }, (_, i) => (
                        <SelectItem key={i + 1} value={(i + 1).toString()}>
                          Day {i + 1}
                        </SelectItem>
                      ))
                    )}
                  </SelectContent>
                </Select>
              </div>
            )}

            <div>
              <Label>Time</Label>
              <Input
                type="time"
                value={scheduleForm.scheduleTime}
                onChange={(e) => setScheduleForm({ ...scheduleForm, scheduleTime: e.target.value })}
              />
            </div>

            <div>
              <Label>Recipients</Label>
              <Input
                value={scheduleForm.recipients}
                onChange={(e) => setScheduleForm({ ...scheduleForm, recipients: e.target.value })}
                placeholder="email@example.com, another@example.com"
              />
              <p className="text-xs text-muted-foreground mt-1">
                At least one recipient is required
              </p>
            </div>
          </div>
          <DialogFooter>
            <Button variant="outline" onClick={() => setIsScheduleDialogOpen(false)}>
              Cancel
            </Button>
            <Button
              onClick={handleCreateSchedule}
              disabled={isCreatingSchedule || !scheduleForm.recipients.trim()}
            >
              {isCreatingSchedule ? 'Creating...' : 'Create Schedule'}
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>
    </div>
  );
}
