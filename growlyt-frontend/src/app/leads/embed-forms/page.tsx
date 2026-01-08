'use client';

import * as React from 'react';
import Link from 'next/link';
import { useRouter } from 'next/navigation';
import { motion, AnimatePresence } from 'framer-motion';
import { formatDistanceToNow } from 'date-fns';
import {
  Plus,
  Code,
  Eye,
  Edit2,
  Trash2,
  MoreHorizontal,
  ExternalLink,
  Users,
  TrendingUp,
  RefreshCw,
  Copy,
  Check,
} from 'lucide-react';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from '@/components/ui/dropdown-menu';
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
import { SiteSelector, InlineSiteSelector } from '@/components/sites';
import { useSelectedSite } from '@/lib/hooks/useSelectedSite';
import { useEmbedForms, useDeleteEmbedForm } from '@/lib/hooks/useUnifiedSites';
import type { EmbedForm } from '@/types/unified-sites';
import { cn } from '@/lib/utils';
import { toast } from 'sonner';

const formTypeConfig = {
  LEAD_CAPTURE: { label: 'Lead Capture', color: 'bg-blue-100 text-blue-700 dark:bg-blue-900/30 dark:text-blue-400' },
  NEWSLETTER: { label: 'Newsletter', color: 'bg-purple-100 text-purple-700 dark:bg-purple-900/30 dark:text-purple-400' },
  CONTACT: { label: 'Contact', color: 'bg-green-100 text-green-700 dark:bg-green-900/30 dark:text-green-400' },
  SURVEY: { label: 'Survey', color: 'bg-amber-100 text-amber-700 dark:bg-amber-900/30 dark:text-amber-400' },
};

export default function EmbedFormsPage() {
  const router = useRouter();
  const { selectedSiteId, setSelectedSite, isAllSites } = useSelectedSite({
    showAllSitesOption: true,
  });

  const [formToDelete, setFormToDelete] = React.useState<EmbedForm | null>(null);
  const [copied, setCopied] = React.useState<string | null>(null);

  const {
    data: formsData,
    isLoading,
    refetch,
  } = useEmbedForms({
    externalSiteId: selectedSiteId || undefined,
  });

  const deleteMutation = useDeleteEmbedForm();

  const forms = formsData?.content || [];

  const handleDelete = async () => {
    if (!formToDelete) return;
    try {
      await deleteMutation.mutateAsync(formToDelete.id);
      toast.success('Form deleted successfully');
      setFormToDelete(null);
      refetch();
    } catch (error) {
      toast.error('Failed to delete form');
    }
  };

  const handleCopyEmbed = (formId: string) => {
    const embedCode = `<script src="https://forms.growlyt.io/${formId}.js" async></script>`;
    navigator.clipboard.writeText(embedCode);
    setCopied(formId);
    setTimeout(() => setCopied(null), 2000);
    toast.success('Embed code copied to clipboard');
  };

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <h1 className="text-2xl font-bold tracking-tight">Embed Forms</h1>
          <p className="text-muted-foreground">
            Create lead capture forms to embed on any website
          </p>
        </div>
        <div className="flex items-center gap-3">
          <InlineSiteSelector
            selectedSiteId={selectedSiteId}
            onSiteChange={setSelectedSite}
            showAllSitesOption={true}
          />
          <Button onClick={() => router.push('/leads/embed-forms/new')}>
            <Plus className="h-4 w-4 mr-2" />
            Create Form
          </Button>
        </div>
      </div>

      {/* Stats Cards */}
      <div className="grid gap-4 md:grid-cols-3">
        <StatsCard
          title="Total Forms"
          value={forms.length}
          icon={Code}
          description="Active embed forms"
        />
        <StatsCard
          title="Total Submissions"
          value={forms.reduce((sum, f) => sum + f.submissionCount, 0)}
          icon={Users}
          description="All time submissions"
        />
        <StatsCard
          title="Avg. Conversion Rate"
          value={
            forms.length > 0
              ? `${(
                  forms.reduce((sum, f) => sum + (f.conversionRate || 0), 0) /
                  forms.length
                ).toFixed(1)}%`
              : '--'
          }
          icon={TrendingUp}
          description="View to submission"
        />
      </div>

      {/* Loading State */}
      {isLoading && (
        <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
          {[...Array(6)].map((_, i) => (
            <Card key={i}>
              <CardHeader>
                <Skeleton className="h-6 w-3/4" />
              </CardHeader>
              <CardContent>
                <Skeleton className="h-4 w-full mb-2" />
                <Skeleton className="h-4 w-2/3" />
              </CardContent>
            </Card>
          ))}
        </div>
      )}

      {/* Empty State */}
      {!isLoading && forms.length === 0 && (
        <Card className="py-12">
          <CardContent className="flex flex-col items-center text-center">
            <div className="h-12 w-12 rounded-full bg-primary/10 flex items-center justify-center mb-4">
              <Code className="h-6 w-6 text-primary" />
            </div>
            <h3 className="text-lg font-semibold mb-2">No embed forms yet</h3>
            <p className="text-sm text-muted-foreground mb-4 max-w-sm">
              Create your first embed form to start capturing leads from any website.
            </p>
            <Button onClick={() => router.push('/leads/embed-forms/new')}>
              <Plus className="h-4 w-4 mr-2" />
              Create Your First Form
            </Button>
          </CardContent>
        </Card>
      )}

      {/* Forms Grid */}
      {forms.length > 0 && (
        <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
          <AnimatePresence>
            {forms.map((form) => (
              <motion.div
                key={form.id}
                initial={{ opacity: 0, y: 10 }}
                animate={{ opacity: 1, y: 0 }}
                exit={{ opacity: 0, y: -10 }}
              >
                <Card className="group relative overflow-hidden hover:shadow-md transition-shadow">
                  <CardHeader className="pb-3">
                    <div className="flex items-start justify-between">
                      <div>
                        <CardTitle className="text-base">{form.name}</CardTitle>
                        <Badge
                          className={cn(
                            'mt-1 text-xs',
                            formTypeConfig[form.formType].color
                          )}
                        >
                          {formTypeConfig[form.formType].label}
                        </Badge>
                      </div>
                      <DropdownMenu>
                        <DropdownMenuTrigger asChild>
                          <Button variant="ghost" size="icon" className="h-8 w-8">
                            <MoreHorizontal className="h-4 w-4" />
                          </Button>
                        </DropdownMenuTrigger>
                        <DropdownMenuContent align="end">
                          <DropdownMenuItem
                            onClick={() =>
                              router.push(`/leads/embed-forms/${form.id}`)
                            }
                          >
                            <Edit2 className="h-4 w-4 mr-2" />
                            Edit
                          </DropdownMenuItem>
                          <DropdownMenuItem onClick={() => handleCopyEmbed(form.id)}>
                            <Code className="h-4 w-4 mr-2" />
                            Copy Embed Code
                          </DropdownMenuItem>
                          <DropdownMenuItem
                            onClick={() =>
                              router.push(`/leads/embed-forms/${form.id}/submissions`)
                            }
                          >
                            <Users className="h-4 w-4 mr-2" />
                            View Submissions
                          </DropdownMenuItem>
                          <DropdownMenuSeparator />
                          <DropdownMenuItem
                            onClick={() => setFormToDelete(form)}
                            className="text-destructive focus:text-destructive"
                          >
                            <Trash2 className="h-4 w-4 mr-2" />
                            Delete
                          </DropdownMenuItem>
                        </DropdownMenuContent>
                      </DropdownMenu>
                    </div>
                  </CardHeader>
                  <CardContent>
                    <div className="space-y-3">
                      {/* Stats */}
                      <div className="grid grid-cols-3 gap-4 text-center">
                        <div>
                          <p className="text-2xl font-semibold">
                            {form.submissionCount}
                          </p>
                          <p className="text-xs text-muted-foreground">
                            Submissions
                          </p>
                        </div>
                        <div>
                          <p className="text-2xl font-semibold">{form.viewCount}</p>
                          <p className="text-xs text-muted-foreground">Views</p>
                        </div>
                        <div>
                          <p className="text-2xl font-semibold">
                            {form.conversionRate
                              ? `${form.conversionRate.toFixed(1)}%`
                              : '--'}
                          </p>
                          <p className="text-xs text-muted-foreground">CVR</p>
                        </div>
                      </div>

                      {/* Status */}
                      <div className="flex items-center justify-between text-sm">
                        <Badge
                          variant={form.isActive ? 'default' : 'secondary'}
                          className="text-xs"
                        >
                          {form.isActive ? 'Active' : 'Inactive'}
                        </Badge>
                        <span className="text-xs text-muted-foreground">
                          {formatDistanceToNow(new Date(form.createdAt), {
                            addSuffix: true,
                          })}
                        </span>
                      </div>

                      {/* Quick Actions */}
                      <div className="flex gap-2 pt-2">
                        <Button
                          variant="outline"
                          size="sm"
                          className="flex-1"
                          onClick={() => handleCopyEmbed(form.id)}
                        >
                          {copied === form.id ? (
                            <Check className="h-3.5 w-3.5 mr-1.5" />
                          ) : (
                            <Copy className="h-3.5 w-3.5 mr-1.5" />
                          )}
                          Embed
                        </Button>
                        <Button
                          variant="outline"
                          size="sm"
                          className="flex-1"
                          onClick={() =>
                            router.push(`/leads/embed-forms/${form.id}`)
                          }
                        >
                          <Edit2 className="h-3.5 w-3.5 mr-1.5" />
                          Edit
                        </Button>
                      </div>
                    </div>
                  </CardContent>
                </Card>
              </motion.div>
            ))}
          </AnimatePresence>
        </div>
      )}

      {/* Delete Confirmation */}
      <AlertDialog
        open={!!formToDelete}
        onOpenChange={(open) => !open && setFormToDelete(null)}
      >
        <AlertDialogContent>
          <AlertDialogHeader>
            <AlertDialogTitle>Delete Form</AlertDialogTitle>
            <AlertDialogDescription>
              Are you sure you want to delete "{formToDelete?.name}"? This will
              permanently remove the form and all submission data.
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel>Cancel</AlertDialogCancel>
            <AlertDialogAction
              onClick={handleDelete}
              className="bg-destructive text-destructive-foreground hover:bg-destructive/90"
            >
              Delete
            </AlertDialogAction>
          </AlertDialogFooter>
        </AlertDialogContent>
      </AlertDialog>
    </div>
  );
}

function StatsCard({
  title,
  value,
  icon: Icon,
  description,
}: {
  title: string;
  value: string | number;
  icon: React.ElementType;
  description: string;
}) {
  return (
    <Card>
      <CardContent className="pt-6">
        <div className="flex items-center justify-between">
          <div>
            <p className="text-sm text-muted-foreground">{title}</p>
            <p className="text-2xl font-bold mt-1">{value}</p>
            <p className="text-xs text-muted-foreground mt-1">{description}</p>
          </div>
          <div className="h-10 w-10 rounded-full bg-primary/10 flex items-center justify-center">
            <Icon className="h-5 w-5 text-primary" />
          </div>
        </div>
      </CardContent>
    </Card>
  );
}
