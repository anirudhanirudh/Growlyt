'use client';

import { useEffect, useState, useCallback } from 'react';
import { useRouter } from 'next/navigation';
import { motion, AnimatePresence } from 'framer-motion';
import {
  FileCode2,
  Plus,
  Search,
  MoreHorizontal,
  Pencil,
  Trash2,
  Copy,
  Play,
  Filter,
  X,
  RefreshCw,
  Globe,
  Lock,
  Users,
  Calendar,
  ChevronRight,
  CheckCircle2,
  XCircle,
  Clock,
  Palette,
  LayoutDashboard,
  Mail,
  Target,
} from 'lucide-react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { toast } from 'sonner';

import { PageLayout } from '@/components/layouts/page-layout';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Badge } from '@/components/ui/badge';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Skeleton } from '@/components/ui/skeleton';
import { EmptyState } from '@/components/ui/empty-state';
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
import { Textarea } from '@/components/ui/textarea';
import {
  Form,
  FormControl,
  FormDescription,
  FormField,
  FormItem,
  FormLabel,
  FormMessage,
} from '@/components/ui/form';
import { Switch } from '@/components/ui/switch';
import { Checkbox } from '@/components/ui/checkbox';
import { ScrollArea } from '@/components/ui/scroll-area';
import { Separator } from '@/components/ui/separator';
import {
  agencyApi,
  AgencyTemplate,
  CreateTemplateRequest,
  ApplyTemplateRequest,
  TemplateApplicationResult,
  AgencyClient,
} from '@/lib/api/agency';
import { cn } from '@/lib/utils';

const templateTypes = [
  { value: 'content_strategy', label: 'Content Strategy', icon: FileCode2 },
  { value: 'website_theme', label: 'Website Theme', icon: Palette },
  { value: 'dashboard_layout', label: 'Dashboard Layout', icon: LayoutDashboard },
  { value: 'email_sequence', label: 'Email Sequence', icon: Mail },
  { value: 'seo_config', label: 'SEO Configuration', icon: Target },
] as const;

const templateSchema = z.object({
  type: z.string().min(1, 'Template type is required'),
  name: z.string().min(2, 'Name must be at least 2 characters'),
  description: z.string().optional(),
  industry: z.string().optional(),
  templateData: z.string().min(2, 'Template data is required'),
  isPublic: z.boolean().default(false),
});

type TemplateFormValues = z.infer<typeof templateSchema>;

function formatDate(date: string) {
  return new Intl.DateTimeFormat('en-US', {
    month: 'short',
    day: 'numeric',
    year: 'numeric',
  }).format(new Date(date));
}

function getTypeIcon(type: string) {
  const found = templateTypes.find((t) => t.value === type);
  return found?.icon || FileCode2;
}

function getTypeLabel(type: string) {
  const found = templateTypes.find((t) => t.value === type);
  return found?.label || type;
}

export default function AgencyTemplatesPage() {
  const router = useRouter();

  const [templates, setTemplates] = useState<AgencyTemplate[]>([]);
  const [clients, setClients] = useState<AgencyClient[]>([]);
  const [loading, setLoading] = useState(true);
  const [searchQuery, setSearchQuery] = useState('');
  const [typeFilter, setTypeFilter] = useState<string>('all');
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(1);
  const [totalElements, setTotalElements] = useState(0);

  const [isCreateDialogOpen, setIsCreateDialogOpen] = useState(false);
  const [isEditDialogOpen, setIsEditDialogOpen] = useState(false);
  const [isDeleteDialogOpen, setIsDeleteDialogOpen] = useState(false);
  const [isApplyDialogOpen, setIsApplyDialogOpen] = useState(false);
  const [selectedTemplate, setSelectedTemplate] = useState<AgencyTemplate | null>(null);
  const [selectedClients, setSelectedClients] = useState<string[]>([]);
  const [applyResults, setApplyResults] = useState<TemplateApplicationResult[] | null>(null);
  const [isSubmitting, setIsSubmitting] = useState(false);

  const form = useForm<TemplateFormValues>({
    resolver: zodResolver(templateSchema),
    defaultValues: {
      type: 'content_strategy',
      isPublic: false,
      templateData: '{}',
    },
  });

  const loadTemplates = useCallback(async () => {
    try {
      setLoading(true);
      const response = await agencyApi.getTemplates(
        page,
        20,
        typeFilter === 'all' ? undefined : typeFilter,
        searchQuery || undefined
      );
      setTemplates(response.content);
      setTotalPages(response.totalPages);
      setTotalElements(response.totalElements);
    } catch (error) {
      toast.error('Failed to load templates');
      console.error('Error loading templates:', error);
    } finally {
      setLoading(false);
    }
  }, [page, typeFilter, searchQuery]);

  const loadClients = useCallback(async () => {
    try {
      const response = await agencyApi.getClients(0, 100, 'active');
      setClients(response.content);
    } catch (error) {
      console.error('Error loading clients:', error);
    }
  }, []);

  useEffect(() => {
    loadTemplates();
    loadClients();
  }, [loadTemplates, loadClients]);

  const handleCreateTemplate = async (data: TemplateFormValues) => {
    try {
      setIsSubmitting(true);
      let templateData: Record<string, unknown>;
      try {
        templateData = JSON.parse(data.templateData);
      } catch {
        toast.error('Invalid JSON in template data');
        return;
      }

      const request: CreateTemplateRequest = {
        type: data.type,
        name: data.name,
        description: data.description,
        industry: data.industry,
        templateData,
        isPublic: data.isPublic,
      };
      await agencyApi.createTemplate(request);
      toast.success('Template created successfully');
      setIsCreateDialogOpen(false);
      form.reset();
      loadTemplates();
    } catch (error) {
      toast.error('Failed to create template');
      console.error('Error creating template:', error);
    } finally {
      setIsSubmitting(false);
    }
  };

  const handleUpdateTemplate = async (data: TemplateFormValues) => {
    if (!selectedTemplate) return;
    try {
      setIsSubmitting(true);
      let templateData: Record<string, unknown>;
      try {
        templateData = JSON.parse(data.templateData);
      } catch {
        toast.error('Invalid JSON in template data');
        return;
      }

      const request: CreateTemplateRequest = {
        type: data.type,
        name: data.name,
        description: data.description,
        industry: data.industry,
        templateData,
        isPublic: data.isPublic,
      };
      await agencyApi.updateTemplate(selectedTemplate.id, request);
      toast.success('Template updated successfully');
      setIsEditDialogOpen(false);
      setSelectedTemplate(null);
      loadTemplates();
    } catch (error) {
      toast.error('Failed to update template');
      console.error('Error updating template:', error);
    } finally {
      setIsSubmitting(false);
    }
  };

  const handleDeleteTemplate = async () => {
    if (!selectedTemplate) return;
    try {
      setIsSubmitting(true);
      await agencyApi.deleteTemplate(selectedTemplate.id);
      toast.success('Template deleted successfully');
      setIsDeleteDialogOpen(false);
      setSelectedTemplate(null);
      loadTemplates();
    } catch (error) {
      toast.error('Failed to delete template');
      console.error('Error deleting template:', error);
    } finally {
      setIsSubmitting(false);
    }
  };

  const handleApplyTemplate = async () => {
    if (!selectedTemplate || selectedClients.length === 0) return;
    try {
      setIsSubmitting(true);
      const request: ApplyTemplateRequest = {
        clientIds: selectedClients,
        overwriteExisting: false,
      };
      const results = await agencyApi.applyTemplate(selectedTemplate.id, request);
      setApplyResults(results);
      toast.success('Template applied');
      loadTemplates();
    } catch (error) {
      toast.error('Failed to apply template');
      console.error('Error applying template:', error);
    } finally {
      setIsSubmitting(false);
    }
  };

  const openEditDialog = (template: AgencyTemplate) => {
    setSelectedTemplate(template);
    form.reset({
      type: template.type,
      name: template.name,
      description: template.description || undefined,
      industry: template.industry || undefined,
      templateData: JSON.stringify(template.templateData, null, 2),
      isPublic: template.isPublic,
    });
    setIsEditDialogOpen(true);
  };

  const openDeleteDialog = (template: AgencyTemplate) => {
    setSelectedTemplate(template);
    setIsDeleteDialogOpen(true);
  };

  const openApplyDialog = (template: AgencyTemplate) => {
    setSelectedTemplate(template);
    setSelectedClients([]);
    setApplyResults(null);
    setIsApplyDialogOpen(true);
  };

  const duplicateTemplate = async (template: AgencyTemplate) => {
    try {
      const request: CreateTemplateRequest = {
        type: template.type,
        name: `${template.name} (Copy)`,
        description: template.description || undefined,
        industry: template.industry || undefined,
        templateData: template.templateData,
        isPublic: false,
      };
      await agencyApi.createTemplate(request);
      toast.success('Template duplicated');
      loadTemplates();
    } catch (error) {
      toast.error('Failed to duplicate template');
    }
  };

  const clearFilters = () => {
    setSearchQuery('');
    setTypeFilter('all');
    setPage(0);
  };

  const toggleClientSelection = (clientId: string) => {
    setSelectedClients((prev) =>
      prev.includes(clientId) ? prev.filter((id) => id !== clientId) : [...prev, clientId]
    );
  };

  const selectAllClients = () => {
    if (selectedClients.length === clients.length) {
      setSelectedClients([]);
    } else {
      setSelectedClients(clients.map((c) => c.id));
    }
  };

  return (
    <PageLayout
      title="Template Library"
      description="Create and manage reusable templates for your clients"
      actions={
        <Button onClick={() => setIsCreateDialogOpen(true)}>
          <Plus className="h-4 w-4 mr-2" />
          Create Template
        </Button>
      }
    >
      {/* Filters */}
      <Card>
        <CardContent className="p-4">
          <div className="flex flex-col sm:flex-row gap-4">
            <div className="relative flex-1">
              <Search className="absolute left-3 top-1/2 -translate-y-1/2 h-4 w-4 text-muted-foreground" />
              <Input
                placeholder="Search templates..."
                value={searchQuery}
                onChange={(e) => {
                  setSearchQuery(e.target.value);
                  setPage(0);
                }}
                className="pl-9"
              />
            </div>
            <Select
              value={typeFilter}
              onValueChange={(value) => {
                setTypeFilter(value);
                setPage(0);
              }}
            >
              <SelectTrigger className="w-full sm:w-[200px]">
                <Filter className="h-4 w-4 mr-2" />
                <SelectValue placeholder="Filter by type" />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="all">All Types</SelectItem>
                {templateTypes.map((type) => (
                  <SelectItem key={type.value} value={type.value}>
                    {type.label}
                  </SelectItem>
                ))}
              </SelectContent>
            </Select>
            {(searchQuery || typeFilter !== 'all') && (
              <Button variant="ghost" size="sm" onClick={clearFilters}>
                <X className="h-4 w-4 mr-1" />
                Clear
              </Button>
            )}
            <Button variant="outline" size="icon" onClick={loadTemplates}>
              <RefreshCw className="h-4 w-4" />
            </Button>
          </div>
        </CardContent>
      </Card>

      {/* Templates Grid */}
      {loading ? (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
          {[1, 2, 3, 4, 5, 6].map((i) => (
            <Card key={i}>
              <CardContent className="p-6 space-y-4">
                <div className="flex items-start justify-between">
                  <Skeleton className="h-10 w-10 rounded-lg" />
                  <Skeleton className="h-6 w-16" />
                </div>
                <Skeleton className="h-5 w-3/4" />
                <Skeleton className="h-4 w-full" />
                <div className="flex gap-2">
                  <Skeleton className="h-4 w-20" />
                  <Skeleton className="h-4 w-16" />
                </div>
              </CardContent>
            </Card>
          ))}
        </div>
      ) : templates.length === 0 ? (
        <Card>
          <CardContent className="p-0">
            <EmptyState
              icon={FileCode2}
              title="No templates found"
              description={
                searchQuery || typeFilter !== 'all'
                  ? 'Try adjusting your filters to find what you are looking for.'
                  : 'Create your first template to streamline client setup.'
              }
              action={
                searchQuery || typeFilter !== 'all'
                  ? { label: 'Clear Filters', onClick: clearFilters }
                  : { label: 'Create Template', onClick: () => setIsCreateDialogOpen(true) }
              }
              className="py-12"
            />
          </CardContent>
        </Card>
      ) : (
        <>
          <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
            <AnimatePresence mode="popLayout">
              {templates.map((template) => {
                const TypeIcon = getTypeIcon(template.type);
                return (
                  <motion.div
                    key={template.id}
                    initial={{ opacity: 0, scale: 0.95 }}
                    animate={{ opacity: 1, scale: 1 }}
                    exit={{ opacity: 0, scale: 0.95 }}
                  >
                    <Card className="group hover:shadow-md transition-shadow">
                      <CardContent className="p-6">
                        <div className="flex items-start justify-between mb-4">
                          <div className="h-10 w-10 rounded-lg bg-primary/10 flex items-center justify-center">
                            <TypeIcon className="h-5 w-5 text-primary" />
                          </div>
                          <div className="flex items-center gap-2">
                            {template.isPublic ? (
                              <Badge variant="outline" className="text-xs">
                                <Globe className="h-3 w-3 mr-1" />
                                Public
                              </Badge>
                            ) : (
                              <Badge variant="secondary" className="text-xs">
                                <Lock className="h-3 w-3 mr-1" />
                                Private
                              </Badge>
                            )}
                            <DropdownMenu>
                              <DropdownMenuTrigger asChild>
                                <Button
                                  variant="ghost"
                                  size="sm"
                                  className="h-8 w-8 p-0 opacity-0 group-hover:opacity-100 transition-opacity"
                                >
                                  <MoreHorizontal className="h-4 w-4" />
                                </Button>
                              </DropdownMenuTrigger>
                              <DropdownMenuContent align="end">
                                <DropdownMenuItem onClick={() => openApplyDialog(template)}>
                                  <Play className="h-4 w-4 mr-2" />
                                  Apply to Clients
                                </DropdownMenuItem>
                                <DropdownMenuItem onClick={() => duplicateTemplate(template)}>
                                  <Copy className="h-4 w-4 mr-2" />
                                  Duplicate
                                </DropdownMenuItem>
                                <DropdownMenuSeparator />
                                <DropdownMenuItem onClick={() => openEditDialog(template)}>
                                  <Pencil className="h-4 w-4 mr-2" />
                                  Edit
                                </DropdownMenuItem>
                                <DropdownMenuItem
                                  onClick={() => openDeleteDialog(template)}
                                  className="text-destructive focus:text-destructive"
                                >
                                  <Trash2 className="h-4 w-4 mr-2" />
                                  Delete
                                </DropdownMenuItem>
                              </DropdownMenuContent>
                            </DropdownMenu>
                          </div>
                        </div>

                        <h3 className="font-semibold mb-1">{template.name}</h3>
                        {template.description && (
                          <p className="text-sm text-muted-foreground line-clamp-2 mb-3">
                            {template.description}
                          </p>
                        )}

                        <div className="flex flex-wrap items-center gap-2 text-xs text-muted-foreground">
                          <Badge variant="outline" className="text-xs font-normal">
                            {getTypeLabel(template.type)}
                          </Badge>
                          {template.industry && (
                            <Badge variant="outline" className="text-xs font-normal">
                              {template.industry}
                            </Badge>
                          )}
                        </div>

                        <Separator className="my-4" />

                        <div className="flex items-center justify-between text-xs text-muted-foreground">
                          <div className="flex items-center gap-1">
                            <Users className="h-3 w-3" />
                            <span>{template.usageCount} uses</span>
                          </div>
                          <div className="flex items-center gap-1">
                            <Calendar className="h-3 w-3" />
                            <span>{formatDate(template.createdAt)}</span>
                          </div>
                        </div>

                        <Button
                          variant="outline"
                          size="sm"
                          className="w-full mt-4"
                          onClick={() => openApplyDialog(template)}
                        >
                          <Play className="h-4 w-4 mr-2" />
                          Apply Template
                        </Button>
                      </CardContent>
                    </Card>
                  </motion.div>
                );
              })}
            </AnimatePresence>
          </div>

          {/* Pagination */}
          {totalPages > 1 && (
            <div className="flex items-center justify-between">
              <p className="text-sm text-muted-foreground">
                Showing {templates.length} of {totalElements} templates
              </p>
              <div className="flex items-center gap-2">
                <Button
                  variant="outline"
                  size="sm"
                  disabled={page === 0}
                  onClick={() => setPage((p) => p - 1)}
                >
                  Previous
                </Button>
                <span className="text-sm text-muted-foreground">
                  Page {page + 1} of {totalPages}
                </span>
                <Button
                  variant="outline"
                  size="sm"
                  disabled={page >= totalPages - 1}
                  onClick={() => setPage((p) => p + 1)}
                >
                  Next
                </Button>
              </div>
            </div>
          )}
        </>
      )}

      {/* Create/Edit Template Dialog */}
      <Dialog
        open={isCreateDialogOpen || isEditDialogOpen}
        onOpenChange={(open) => {
          if (!open) {
            setIsCreateDialogOpen(false);
            setIsEditDialogOpen(false);
            setSelectedTemplate(null);
            form.reset();
          }
        }}
      >
        <DialogContent className="max-w-2xl max-h-[90vh] overflow-hidden flex flex-col">
          <DialogHeader>
            <DialogTitle>
              {isEditDialogOpen ? 'Edit Template' : 'Create Template'}
            </DialogTitle>
            <DialogDescription>
              {isEditDialogOpen
                ? 'Update your template configuration.'
                : 'Create a reusable template that can be applied to multiple clients.'}
            </DialogDescription>
          </DialogHeader>

          <Form {...form}>
            <form
              onSubmit={form.handleSubmit(
                isEditDialogOpen ? handleUpdateTemplate : handleCreateTemplate
              )}
              className="space-y-6 flex-1 overflow-y-auto"
            >
              <div className="grid grid-cols-2 gap-4">
                <FormField
                  control={form.control}
                  name="type"
                  render={({ field }) => (
                    <FormItem>
                      <FormLabel>Type</FormLabel>
                      <Select onValueChange={field.onChange} value={field.value}>
                        <FormControl>
                          <SelectTrigger>
                            <SelectValue placeholder="Select type" />
                          </SelectTrigger>
                        </FormControl>
                        <SelectContent>
                          {templateTypes.map((type) => (
                            <SelectItem key={type.value} value={type.value}>
                              <div className="flex items-center gap-2">
                                <type.icon className="h-4 w-4" />
                                {type.label}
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
                  control={form.control}
                  name="industry"
                  render={({ field }) => (
                    <FormItem>
                      <FormLabel>Industry (optional)</FormLabel>
                      <FormControl>
                        <Input placeholder="e.g., Healthcare, Finance" {...field} />
                      </FormControl>
                      <FormMessage />
                    </FormItem>
                  )}
                />
              </div>

              <FormField
                control={form.control}
                name="name"
                render={({ field }) => (
                  <FormItem>
                    <FormLabel>Name</FormLabel>
                    <FormControl>
                      <Input placeholder="My Awesome Template" {...field} />
                    </FormControl>
                    <FormMessage />
                  </FormItem>
                )}
              />

              <FormField
                control={form.control}
                name="description"
                render={({ field }) => (
                  <FormItem>
                    <FormLabel>Description (optional)</FormLabel>
                    <FormControl>
                      <Textarea
                        placeholder="Describe what this template does..."
                        {...field}
                      />
                    </FormControl>
                    <FormMessage />
                  </FormItem>
                )}
              />

              <FormField
                control={form.control}
                name="templateData"
                render={({ field }) => (
                  <FormItem>
                    <FormLabel>Template Data (JSON)</FormLabel>
                    <FormControl>
                      <Textarea
                        placeholder='{"key": "value"}'
                        className="font-mono text-sm min-h-[150px]"
                        {...field}
                      />
                    </FormControl>
                    <FormDescription>
                      Enter the template configuration as valid JSON.
                    </FormDescription>
                    <FormMessage />
                  </FormItem>
                )}
              />

              <FormField
                control={form.control}
                name="isPublic"
                render={({ field }) => (
                  <FormItem className="flex flex-row items-center justify-between rounded-lg border p-4">
                    <div className="space-y-0.5">
                      <FormLabel className="text-base">Public Template</FormLabel>
                      <FormDescription>
                        Make this template visible to other agencies.
                      </FormDescription>
                    </div>
                    <FormControl>
                      <Switch checked={field.value} onCheckedChange={field.onChange} />
                    </FormControl>
                  </FormItem>
                )}
              />

              <DialogFooter>
                <Button
                  type="button"
                  variant="outline"
                  onClick={() => {
                    setIsCreateDialogOpen(false);
                    setIsEditDialogOpen(false);
                    setSelectedTemplate(null);
                    form.reset();
                  }}
                >
                  Cancel
                </Button>
                <Button type="submit" disabled={isSubmitting}>
                  {isSubmitting
                    ? 'Saving...'
                    : isEditDialogOpen
                    ? 'Save Changes'
                    : 'Create Template'}
                </Button>
              </DialogFooter>
            </form>
          </Form>
        </DialogContent>
      </Dialog>

      {/* Apply Template Dialog */}
      <Dialog open={isApplyDialogOpen} onOpenChange={setIsApplyDialogOpen}>
        <DialogContent className="max-w-xl">
          <DialogHeader>
            <DialogTitle>Apply Template</DialogTitle>
            <DialogDescription>
              Select clients to apply <strong>{selectedTemplate?.name}</strong> to.
            </DialogDescription>
          </DialogHeader>

          {applyResults ? (
            <div className="space-y-4">
              <div className="text-sm font-medium">Results</div>
              <ScrollArea className="h-[300px] border rounded-md p-4">
                <div className="space-y-3">
                  {applyResults.map((result) => (
                    <div
                      key={result.clientId}
                      className={cn(
                        'flex items-center gap-3 p-3 rounded-lg border',
                        result.success
                          ? 'bg-green-50 border-green-200 dark:bg-green-950/20 dark:border-green-900'
                          : 'bg-red-50 border-red-200 dark:bg-red-950/20 dark:border-red-900'
                      )}
                    >
                      {result.success ? (
                        <CheckCircle2 className="h-5 w-5 text-green-600" />
                      ) : (
                        <XCircle className="h-5 w-5 text-red-600" />
                      )}
                      <div className="flex-1">
                        <p className="font-medium">{result.clientName || result.clientId}</p>
                        <p className="text-sm text-muted-foreground">{result.message}</p>
                      </div>
                    </div>
                  ))}
                </div>
              </ScrollArea>
              <DialogFooter>
                <Button onClick={() => setIsApplyDialogOpen(false)}>Done</Button>
              </DialogFooter>
            </div>
          ) : (
            <div className="space-y-4">
              <div className="flex items-center justify-between">
                <div className="text-sm font-medium">Select Clients</div>
                <Button variant="ghost" size="sm" onClick={selectAllClients}>
                  {selectedClients.length === clients.length ? 'Deselect All' : 'Select All'}
                </Button>
              </div>

              <ScrollArea className="h-[300px] border rounded-md p-4">
                {clients.length === 0 ? (
                  <div className="text-center py-8 text-muted-foreground">
                    <Users className="h-8 w-8 mx-auto mb-2 opacity-50" />
                    <p>No active clients found</p>
                  </div>
                ) : (
                  <div className="space-y-2">
                    {clients.map((client) => (
                      <label
                        key={client.id}
                        className={cn(
                          'flex items-center gap-3 p-3 rounded-lg border cursor-pointer transition-colors',
                          selectedClients.includes(client.id)
                            ? 'bg-primary/5 border-primary'
                            : 'hover:bg-muted/50'
                        )}
                      >
                        <Checkbox
                          checked={selectedClients.includes(client.id)}
                          onCheckedChange={() => toggleClientSelection(client.id)}
                        />
                        <div className="flex-1">
                          <p className="font-medium">{client.name}</p>
                          <p className="text-xs text-muted-foreground capitalize">{client.plan}</p>
                        </div>
                      </label>
                    ))}
                  </div>
                )}
              </ScrollArea>

              <DialogFooter>
                <Button variant="outline" onClick={() => setIsApplyDialogOpen(false)}>
                  Cancel
                </Button>
                <Button
                  onClick={handleApplyTemplate}
                  disabled={isSubmitting || selectedClients.length === 0}
                >
                  {isSubmitting
                    ? 'Applying...'
                    : `Apply to ${selectedClients.length} Client${selectedClients.length !== 1 ? 's' : ''}`}
                </Button>
              </DialogFooter>
            </div>
          )}
        </DialogContent>
      </Dialog>

      {/* Delete Confirmation Dialog */}
      <AlertDialog open={isDeleteDialogOpen} onOpenChange={setIsDeleteDialogOpen}>
        <AlertDialogContent>
          <AlertDialogHeader>
            <AlertDialogTitle>Delete Template</AlertDialogTitle>
            <AlertDialogDescription>
              Are you sure you want to delete <strong>{selectedTemplate?.name}</strong>? This
              action cannot be undone.
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel>Cancel</AlertDialogCancel>
            <AlertDialogAction
              onClick={handleDeleteTemplate}
              className="bg-destructive text-destructive-foreground hover:bg-destructive/90"
            >
              {isSubmitting ? 'Deleting...' : 'Delete Template'}
            </AlertDialogAction>
          </AlertDialogFooter>
        </AlertDialogContent>
      </AlertDialog>
    </PageLayout>
  );
}
