'use client';

import { useState, useCallback, useRef } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { motion, AnimatePresence } from 'framer-motion';
import {
  Upload,
  Download,
  FileUp,
  FileDown,
  CheckCircle,
  AlertCircle,
  XCircle,
  Clock,
  Loader2,
  ArrowLeft,
  FileText,
  Table as TableIcon,
  Database,
  MoreHorizontal,
  Trash2,
  RefreshCw,
  ExternalLink,
  X,
  File,
} from 'lucide-react';
import Link from 'next/link';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Input } from '@/components/ui/input';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import { Progress } from '@/components/ui/progress';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from '@/components/ui/table';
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
  Form,
  FormControl,
  FormDescription,
  FormField,
  FormItem,
  FormLabel,
  FormMessage,
} from '@/components/ui/form';
import { Checkbox } from '@/components/ui/checkbox';
import { toast } from 'sonner';
import {
  useImportJobs,
  useExportJobs,
  useDownloadableExports,
  useStartImport,
  useStartExport,
  useCancelImport,
} from '@/hooks/integrations';
import type {
  ImportJob,
  ExportJob,
  ImportType,
  ExportType,
  ExportFormat,
} from '@/types/integrations';

const container = {
  hidden: { opacity: 0 },
  show: {
    opacity: 1,
    transition: { staggerChildren: 0.1 },
  },
};

const item = {
  hidden: { opacity: 0, y: 20 },
  show: { opacity: 1, y: 0 },
};

const exportSchema = z.object({
  exportType: z.enum(['leads', 'content', 'analytics', 'keywords', 'full_backup']),
  format: z.enum(['csv', 'json', 'xlsx']),
  dateFrom: z.string().optional(),
  dateTo: z.string().optional(),
});

type ExportFormValues = z.infer<typeof exportSchema>;

const importTypes: { value: ImportType; label: string; icon: typeof FileText }[] = [
  { value: 'leads', label: 'Leads', icon: Database },
  { value: 'content', label: 'Content', icon: FileText },
  { value: 'keywords', label: 'Keywords', icon: TableIcon },
  { value: 'contacts', label: 'Contacts', icon: Database },
];

const exportTypes: { value: ExportType; label: string; description: string }[] = [
  { value: 'leads', label: 'Leads', description: 'Export all lead data' },
  { value: 'content', label: 'Content', description: 'Export content library' },
  { value: 'analytics', label: 'Analytics', description: 'Export analytics reports' },
  { value: 'keywords', label: 'Keywords', description: 'Export keyword research' },
  { value: 'full_backup', label: 'Full Backup', description: 'Complete data backup' },
];

const formatOptions: { value: ExportFormat; label: string }[] = [
  { value: 'csv', label: 'CSV' },
  { value: 'json', label: 'JSON' },
  { value: 'xlsx', label: 'Excel (XLSX)' },
];

export default function ImportExportPage() {
  const [activeTab, setActiveTab] = useState('import');
  const [importModalOpen, setImportModalOpen] = useState(false);
  const [exportModalOpen, setExportModalOpen] = useState(false);
  const [selectedImportType, setSelectedImportType] = useState<ImportType | null>(null);
  const [selectedFile, setSelectedFile] = useState<File | null>(null);

  const { data: importJobsData, isLoading: importLoading } = useImportJobs();
  const { data: exportJobsData, isLoading: exportLoading } = useExportJobs();
  const { data: downloadableExports } = useDownloadableExports();

  const startImportMutation = useStartImport();
  const startExportMutation = useStartExport();
  const cancelImportMutation = useCancelImport();

  const importJobs = importJobsData?.content ?? [];
  const exportJobs = exportJobsData?.content ?? [];

  const exportForm = useForm<ExportFormValues>({
    resolver: zodResolver(exportSchema),
    defaultValues: {
      exportType: 'leads',
      format: 'csv',
    },
  });

  const fileInputRef = useRef<HTMLInputElement>(null);
  const [isDragActive, setIsDragActive] = useState(false);

  const handleFileSelect = (event: React.ChangeEvent<HTMLInputElement>) => {
    const files = event.target.files;
    if (files && files.length > 0) {
      setSelectedFile(files[0]);
    }
  };

  const handleDragOver = (event: React.DragEvent) => {
    event.preventDefault();
    setIsDragActive(true);
  };

  const handleDragLeave = (event: React.DragEvent) => {
    event.preventDefault();
    setIsDragActive(false);
  };

  const handleDrop = (event: React.DragEvent) => {
    event.preventDefault();
    setIsDragActive(false);
    const files = event.dataTransfer.files;
    if (files && files.length > 0) {
      const file = files[0];
      const validTypes = ['text/csv', 'application/json', 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'];
      const validExtensions = ['.csv', '.json', '.xlsx'];
      const isValidType = validTypes.includes(file.type) || validExtensions.some(ext => file.name.toLowerCase().endsWith(ext));
      if (isValidType && file.size <= 50 * 1024 * 1024) {
        setSelectedFile(file);
      }
    }
  };

  const handleStartImport = () => {
    if (!selectedFile || !selectedImportType) return;

    startImportMutation.mutate(
      {
        type: selectedImportType,
        file: selectedFile,
        config: {
          importType: selectedImportType,
        },
      },
      {
        onSuccess: () => {
          setImportModalOpen(false);
          setSelectedFile(null);
          setSelectedImportType(null);
          toast.success('Import started');
        },
      }
    );
  };

  const handleStartExport = (data: ExportFormValues) => {
    startExportMutation.mutate(
      {
        type: data.exportType,
        data: {
          exportType: data.exportType,
          format: data.format,
          filters: {
            dateFrom: data.dateFrom,
            dateTo: data.dateTo,
          },
        },
      },
      {
        onSuccess: () => {
          setExportModalOpen(false);
          exportForm.reset();
          toast.success('Export started');
        },
      }
    );
  };

  const handleCancelImport = (jobId: string) => {
    cancelImportMutation.mutate(jobId, {
      onSuccess: () => {
        toast.success('Import cancelled');
      },
    });
  };

  const formatFileSize = (bytes: number | undefined) => {
    if (!bytes) return '-';
    if (bytes < 1024) return `${bytes} B`;
    if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(1)} KB`;
    return `${(bytes / (1024 * 1024)).toFixed(1)} MB`;
  };

  const formatDate = (date: string | undefined) => {
    if (!date) return '-';
    return new Date(date).toLocaleString('en-US', {
      month: 'short',
      day: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
    });
  };

  const getStatusBadge = (status: string) => {
    switch (status) {
      case 'completed':
        return (
          <Badge variant="outline" className="text-green-600 border-green-300">
            <CheckCircle className="h-3 w-3 mr-1" />
            Completed
          </Badge>
        );
      case 'processing':
        return (
          <Badge variant="outline" className="text-blue-600 border-blue-300">
            <Loader2 className="h-3 w-3 mr-1 animate-spin" />
            Processing
          </Badge>
        );
      case 'failed':
        return (
          <Badge variant="outline" className="text-red-600 border-red-300">
            <XCircle className="h-3 w-3 mr-1" />
            Failed
          </Badge>
        );
      case 'cancelled':
        return (
          <Badge variant="outline" className="text-muted-foreground">
            <X className="h-3 w-3 mr-1" />
            Cancelled
          </Badge>
        );
      default:
        return (
          <Badge variant="outline" className="text-amber-600 border-amber-300">
            <Clock className="h-3 w-3 mr-1" />
            Pending
          </Badge>
        );
    }
  };

  return (
    <div className="container mx-auto py-8 px-4 max-w-7xl">
      <motion.div initial="hidden" animate="show" variants={container}>
        {/* Header */}
        <motion.div variants={item} className="mb-8">
          <Link
            href="/integrations"
            className="inline-flex items-center text-sm text-muted-foreground hover:text-foreground mb-4"
          >
            <ArrowLeft className="h-4 w-4 mr-1" />
            Back to Integrations
          </Link>
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-3">
              <div className="p-2 bg-primary/10 rounded-lg">
                <Database className="h-6 w-6 text-primary" />
              </div>
              <div>
                <h1 className="text-3xl font-bold">Data Import & Export</h1>
                <p className="text-muted-foreground">
                  Import data from files or export your data for backup
                </p>
              </div>
            </div>
            <div className="flex gap-2">
              <Button variant="outline" onClick={() => setImportModalOpen(true)}>
                <Upload className="h-4 w-4 mr-2" />
                Import Data
              </Button>
              <Button onClick={() => setExportModalOpen(true)}>
                <Download className="h-4 w-4 mr-2" />
                Export Data
              </Button>
            </div>
          </div>
        </motion.div>

        {/* Stats */}
        <motion.div variants={item} className="grid grid-cols-1 md:grid-cols-4 gap-4 mb-8">
          <Card>
            <CardContent className="p-4">
              <div className="flex items-center gap-3">
                <div className="p-2 bg-blue-100 dark:bg-blue-900/30 rounded-lg">
                  <FileUp className="h-5 w-5 text-blue-600 dark:text-blue-400" />
                </div>
                <div>
                  <p className="text-2xl font-bold">{importJobs.length}</p>
                  <p className="text-sm text-muted-foreground">Total Imports</p>
                </div>
              </div>
            </CardContent>
          </Card>
          <Card>
            <CardContent className="p-4">
              <div className="flex items-center gap-3">
                <div className="p-2 bg-green-100 dark:bg-green-900/30 rounded-lg">
                  <CheckCircle className="h-5 w-5 text-green-600 dark:text-green-400" />
                </div>
                <div>
                  <p className="text-2xl font-bold">
                    {importJobs.filter((j) => j.status === 'completed').length}
                  </p>
                  <p className="text-sm text-muted-foreground">Successful Imports</p>
                </div>
              </div>
            </CardContent>
          </Card>
          <Card>
            <CardContent className="p-4">
              <div className="flex items-center gap-3">
                <div className="p-2 bg-purple-100 dark:bg-purple-900/30 rounded-lg">
                  <FileDown className="h-5 w-5 text-purple-600 dark:text-purple-400" />
                </div>
                <div>
                  <p className="text-2xl font-bold">{exportJobs.length}</p>
                  <p className="text-sm text-muted-foreground">Total Exports</p>
                </div>
              </div>
            </CardContent>
          </Card>
          <Card>
            <CardContent className="p-4">
              <div className="flex items-center gap-3">
                <div className="p-2 bg-amber-100 dark:bg-amber-900/30 rounded-lg">
                  <Download className="h-5 w-5 text-amber-600 dark:text-amber-400" />
                </div>
                <div>
                  <p className="text-2xl font-bold">{downloadableExports?.length ?? 0}</p>
                  <p className="text-sm text-muted-foreground">Ready to Download</p>
                </div>
              </div>
            </CardContent>
          </Card>
        </motion.div>

        {/* Downloadable Exports */}
        {downloadableExports && downloadableExports.length > 0 && (
          <motion.div variants={item} className="mb-6">
            <Card className="border-green-500 bg-green-50 dark:bg-green-900/20">
              <CardHeader className="pb-2">
                <CardTitle className="text-lg flex items-center gap-2">
                  <Download className="h-5 w-5 text-green-600" />
                  Ready for Download
                </CardTitle>
              </CardHeader>
              <CardContent>
                <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-3">
                  {downloadableExports.map((exp) => (
                    <div
                      key={exp.id}
                      className="flex items-center justify-between p-3 bg-white dark:bg-gray-800 rounded-lg border"
                    >
                      <div className="flex items-center gap-3">
                        <File className="h-8 w-8 text-green-600" />
                        <div>
                          <p className="font-medium text-sm">{exp.fileName || 'Export'}</p>
                          <p className="text-xs text-muted-foreground">
                            {exp.fileSizeFormatted || formatFileSize(exp.fileSize)}
                          </p>
                        </div>
                      </div>
                      {exp.fileUrl && (
                        <Button size="sm" asChild>
                          <a href={exp.fileUrl} download>
                            <Download className="h-4 w-4" />
                          </a>
                        </Button>
                      )}
                    </div>
                  ))}
                </div>
              </CardContent>
            </Card>
          </motion.div>
        )}

        {/* Jobs Tabs */}
        <motion.div variants={item}>
          <Card>
            <Tabs value={activeTab} onValueChange={setActiveTab}>
              <CardHeader>
                <div className="flex items-center justify-between">
                  <div>
                    <CardTitle>Job History</CardTitle>
                    <CardDescription>View your import and export jobs</CardDescription>
                  </div>
                  <TabsList>
                    <TabsTrigger value="import">
                      <Upload className="h-4 w-4 mr-2" />
                      Imports
                    </TabsTrigger>
                    <TabsTrigger value="export">
                      <Download className="h-4 w-4 mr-2" />
                      Exports
                    </TabsTrigger>
                  </TabsList>
                </div>
              </CardHeader>
              <CardContent>
                <TabsContent value="import" className="mt-0">
                  {importLoading ? (
                    <div className="space-y-4">
                      {[...Array(3)].map((_, i) => (
                        <Skeleton key={i} className="h-16 w-full" />
                      ))}
                    </div>
                  ) : importJobs.length === 0 ? (
                    <div className="text-center py-12">
                      <div className="mx-auto w-16 h-16 bg-muted rounded-full flex items-center justify-center mb-4">
                        <FileUp className="h-8 w-8 text-muted-foreground" />
                      </div>
                      <h3 className="text-lg font-semibold mb-2">No imports yet</h3>
                      <p className="text-muted-foreground mb-4">
                        Import data from CSV, JSON, or Excel files
                      </p>
                      <Button onClick={() => setImportModalOpen(true)}>
                        <Upload className="h-4 w-4 mr-2" />
                        Start your first import
                      </Button>
                    </div>
                  ) : (
                    <Table>
                      <TableHeader>
                        <TableRow>
                          <TableHead>Type</TableHead>
                          <TableHead>File</TableHead>
                          <TableHead>Progress</TableHead>
                          <TableHead>Records</TableHead>
                          <TableHead>Status</TableHead>
                          <TableHead>Started</TableHead>
                          <TableHead className="w-[70px]"></TableHead>
                        </TableRow>
                      </TableHeader>
                      <TableBody>
                        {importJobs.map((job) => (
                          <TableRow key={job.id}>
                            <TableCell>
                              <Badge variant="outline" className="capitalize">
                                {job.importType}
                              </Badge>
                            </TableCell>
                            <TableCell>
                              <div className="flex items-center gap-2">
                                <File className="h-4 w-4 text-muted-foreground" />
                                <span className="text-sm truncate max-w-[150px]">
                                  {job.fileName || 'Uploaded file'}
                                </span>
                              </div>
                            </TableCell>
                            <TableCell>
                              <div className="flex items-center gap-2 min-w-[120px]">
                                <Progress
                                  value={job.progressPercentage}
                                  className="w-20 h-2"
                                />
                                <span className="text-xs text-muted-foreground">
                                  {job.progressPercentage}%
                                </span>
                              </div>
                            </TableCell>
                            <TableCell>
                              <div className="text-sm">
                                <span className="text-green-600">{job.successfulRecords}</span>
                                {job.failedRecords > 0 && (
                                  <>
                                    {' / '}
                                    <span className="text-red-600">{job.failedRecords}</span>
                                  </>
                                )}
                                {job.totalRecords && (
                                  <span className="text-muted-foreground">
                                    {' '}of {job.totalRecords}
                                  </span>
                                )}
                              </div>
                            </TableCell>
                            <TableCell>{getStatusBadge(job.status)}</TableCell>
                            <TableCell className="text-sm text-muted-foreground">
                              {formatDate(job.startedAt || job.createdAt)}
                            </TableCell>
                            <TableCell>
                              {(job.status === 'pending' || job.status === 'processing') && (
                                <Button
                                  variant="ghost"
                                  size="icon"
                                  onClick={() => handleCancelImport(job.id)}
                                >
                                  <X className="h-4 w-4" />
                                </Button>
                              )}
                            </TableCell>
                          </TableRow>
                        ))}
                      </TableBody>
                    </Table>
                  )}
                </TabsContent>

                <TabsContent value="export" className="mt-0">
                  {exportLoading ? (
                    <div className="space-y-4">
                      {[...Array(3)].map((_, i) => (
                        <Skeleton key={i} className="h-16 w-full" />
                      ))}
                    </div>
                  ) : exportJobs.length === 0 ? (
                    <div className="text-center py-12">
                      <div className="mx-auto w-16 h-16 bg-muted rounded-full flex items-center justify-center mb-4">
                        <FileDown className="h-8 w-8 text-muted-foreground" />
                      </div>
                      <h3 className="text-lg font-semibold mb-2">No exports yet</h3>
                      <p className="text-muted-foreground mb-4">
                        Export your data for backup or analysis
                      </p>
                      <Button onClick={() => setExportModalOpen(true)}>
                        <Download className="h-4 w-4 mr-2" />
                        Create your first export
                      </Button>
                    </div>
                  ) : (
                    <Table>
                      <TableHeader>
                        <TableRow>
                          <TableHead>Type</TableHead>
                          <TableHead>Format</TableHead>
                          <TableHead>Records</TableHead>
                          <TableHead>Size</TableHead>
                          <TableHead>Status</TableHead>
                          <TableHead>Created</TableHead>
                          <TableHead className="w-[100px]"></TableHead>
                        </TableRow>
                      </TableHeader>
                      <TableBody>
                        {exportJobs.map((job) => (
                          <TableRow key={job.id}>
                            <TableCell>
                              <Badge variant="outline" className="capitalize">
                                {job.exportType.replace('_', ' ')}
                              </Badge>
                            </TableCell>
                            <TableCell>
                              <code className="text-xs bg-muted px-2 py-1 rounded uppercase">
                                {job.format}
                              </code>
                            </TableCell>
                            <TableCell>
                              {job.totalRecords?.toLocaleString() ?? '-'}
                            </TableCell>
                            <TableCell>
                              {job.fileSizeFormatted || formatFileSize(job.fileSize)}
                            </TableCell>
                            <TableCell>{getStatusBadge(job.status)}</TableCell>
                            <TableCell className="text-sm text-muted-foreground">
                              {formatDate(job.createdAt)}
                            </TableCell>
                            <TableCell>
                              {job.status === 'completed' && job.fileUrl && (
                                <Button size="sm" variant="outline" asChild>
                                  <a href={job.fileUrl} download>
                                    <Download className="h-4 w-4 mr-2" />
                                    Download
                                  </a>
                                </Button>
                              )}
                            </TableCell>
                          </TableRow>
                        ))}
                      </TableBody>
                    </Table>
                  )}
                </TabsContent>
              </CardContent>
            </Tabs>
          </Card>
        </motion.div>
      </motion.div>

      {/* Import Modal */}
      <Dialog open={importModalOpen} onOpenChange={setImportModalOpen}>
        <DialogContent className="sm:max-w-[500px]">
          <DialogHeader>
            <DialogTitle>Import Data</DialogTitle>
            <DialogDescription>
              Upload a file to import data into Growlyt
            </DialogDescription>
          </DialogHeader>

          <div className="space-y-4">
            {/* Import Type Selection */}
            <div>
              <label className="text-sm font-medium mb-2 block">Data Type</label>
              <div className="grid grid-cols-2 gap-2">
                {importTypes.map((type) => (
                  <Button
                    key={type.value}
                    type="button"
                    variant={selectedImportType === type.value ? 'default' : 'outline'}
                    className="justify-start"
                    onClick={() => setSelectedImportType(type.value)}
                  >
                    <type.icon className="h-4 w-4 mr-2" />
                    {type.label}
                  </Button>
                ))}
              </div>
            </div>

            {/* File Drop Zone */}
            <div>
              <label className="text-sm font-medium mb-2 block">File</label>
              <div
                onClick={() => fileInputRef.current?.click()}
                onDragOver={handleDragOver}
                onDragLeave={handleDragLeave}
                onDrop={handleDrop}
                className={`border-2 border-dashed rounded-lg p-8 text-center cursor-pointer transition-colors ${
                  isDragActive
                    ? 'border-primary bg-primary/5'
                    : 'border-muted-foreground/25 hover:border-primary/50'
                }`}
              >
                <input
                  ref={fileInputRef}
                  type="file"
                  accept=".csv,.json,.xlsx"
                  onChange={handleFileSelect}
                  className="hidden"
                />
                {selectedFile ? (
                  <div className="flex items-center justify-center gap-3">
                    <File className="h-8 w-8 text-primary" />
                    <div className="text-left">
                      <p className="font-medium">{selectedFile.name}</p>
                      <p className="text-sm text-muted-foreground">
                        {formatFileSize(selectedFile.size)}
                      </p>
                    </div>
                    <Button
                      variant="ghost"
                      size="icon"
                      onClick={(e) => {
                        e.stopPropagation();
                        setSelectedFile(null);
                      }}
                    >
                      <X className="h-4 w-4" />
                    </Button>
                  </div>
                ) : (
                  <>
                    <Upload className="h-10 w-10 text-muted-foreground mx-auto mb-3" />
                    <p className="font-medium">Drop your file here or click to browse</p>
                    <p className="text-sm text-muted-foreground mt-1">
                      Supports CSV, JSON, and Excel files (max 50MB)
                    </p>
                  </>
                )}
              </div>
            </div>
          </div>

          <DialogFooter>
            <Button variant="outline" onClick={() => setImportModalOpen(false)}>
              Cancel
            </Button>
            <Button
              onClick={handleStartImport}
              disabled={!selectedFile || !selectedImportType || startImportMutation.isPending}
            >
              {startImportMutation.isPending ? (
                <Loader2 className="h-4 w-4 animate-spin mr-2" />
              ) : (
                <Upload className="h-4 w-4 mr-2" />
              )}
              Start Import
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>

      {/* Export Modal */}
      <Dialog open={exportModalOpen} onOpenChange={setExportModalOpen}>
        <DialogContent className="sm:max-w-[500px]">
          <DialogHeader>
            <DialogTitle>Export Data</DialogTitle>
            <DialogDescription>
              Choose what data to export and in which format
            </DialogDescription>
          </DialogHeader>

          <Form {...exportForm}>
            <form onSubmit={exportForm.handleSubmit(handleStartExport)} className="space-y-4">
              <FormField
                control={exportForm.control}
                name="exportType"
                render={({ field }) => (
                  <FormItem>
                    <FormLabel>Export Type</FormLabel>
                    <Select onValueChange={field.onChange} defaultValue={field.value}>
                      <FormControl>
                        <SelectTrigger>
                          <SelectValue placeholder="Select what to export" />
                        </SelectTrigger>
                      </FormControl>
                      <SelectContent>
                        {exportTypes.map((type) => (
                          <SelectItem key={type.value} value={type.value}>
                            <div>
                              <p className="font-medium">{type.label}</p>
                              <p className="text-xs text-muted-foreground">
                                {type.description}
                              </p>
                            </div>
                          </SelectItem>
                        ))}
                      </SelectContent>
                    </Select>
                    <FormMessage />
                  </FormItem>
                )}
              />

              <FormField
                control={exportForm.control}
                name="format"
                render={({ field }) => (
                  <FormItem>
                    <FormLabel>Format</FormLabel>
                    <Select onValueChange={field.onChange} defaultValue={field.value}>
                      <FormControl>
                        <SelectTrigger>
                          <SelectValue placeholder="Select format" />
                        </SelectTrigger>
                      </FormControl>
                      <SelectContent>
                        {formatOptions.map((format) => (
                          <SelectItem key={format.value} value={format.value}>
                            {format.label}
                          </SelectItem>
                        ))}
                      </SelectContent>
                    </Select>
                    <FormMessage />
                  </FormItem>
                )}
              />

              <div className="grid grid-cols-2 gap-4">
                <FormField
                  control={exportForm.control}
                  name="dateFrom"
                  render={({ field }) => (
                    <FormItem>
                      <FormLabel>From Date (Optional)</FormLabel>
                      <FormControl>
                        <Input type="date" {...field} />
                      </FormControl>
                      <FormMessage />
                    </FormItem>
                  )}
                />

                <FormField
                  control={exportForm.control}
                  name="dateTo"
                  render={({ field }) => (
                    <FormItem>
                      <FormLabel>To Date (Optional)</FormLabel>
                      <FormControl>
                        <Input type="date" {...field} />
                      </FormControl>
                      <FormMessage />
                    </FormItem>
                  )}
                />
              </div>

              <DialogFooter>
                <Button
                  type="button"
                  variant="outline"
                  onClick={() => setExportModalOpen(false)}
                >
                  Cancel
                </Button>
                <Button type="submit" disabled={startExportMutation.isPending}>
                  {startExportMutation.isPending ? (
                    <Loader2 className="h-4 w-4 animate-spin mr-2" />
                  ) : (
                    <Download className="h-4 w-4 mr-2" />
                  )}
                  Start Export
                </Button>
              </DialogFooter>
            </form>
          </Form>
        </DialogContent>
      </Dialog>
    </div>
  );
}
