'use client';

import { useState } from 'react';
import { motion } from 'framer-motion';
import Link from 'next/link';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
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
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogHeader,
  DialogTitle,
} from '@/components/ui/dialog';
import {
  Plus,
  FormInput,
  MoreHorizontal,
  Edit,
  Copy,
  Trash2,
  Eye,
  Code,
  ToggleRight,
  Users,
  TrendingUp,
} from 'lucide-react';
import { useCaptureForms, useDeleteCaptureForm, useToggleCaptureForm, useFormEmbedCode } from '@/hooks/useLeads';
import { formatNumber, cn } from '@/lib/utils';
import type { CaptureForm, FormType } from '@/types/lead';

const formTypeLabels: Record<FormType, string> = {
  CONTACT: 'Contact Form',
  NEWSLETTER: 'Newsletter',
  LEAD_MAGNET: 'Lead Magnet',
  BOOKING: 'Booking',
  SURVEY: 'Survey',
  CUSTOM: 'Custom',
};

function FormCard({
  form,
  onDelete,
  onToggle,
  onShowEmbed,
}: {
  form: CaptureForm;
  onDelete: (id: string) => void;
  onToggle: (id: string) => void;
  onShowEmbed: (id: string) => void;
}) {
  return (
    <motion.div
      initial={{ opacity: 0, y: 10 }}
      animate={{ opacity: 1, y: 0 }}
      whileHover={{ y: -2 }}
      transition={{ duration: 0.2 }}
    >
      <Card className={cn(
        'relative overflow-hidden transition-shadow hover:shadow-lg',
        !form.isActive && 'opacity-60'
      )}>
        <div className={cn(
          'absolute top-0 left-0 right-0 h-1',
          form.isActive ? 'bg-primary' : 'bg-muted'
        )} />
        <CardHeader className="pb-2">
          <div className="flex items-start justify-between">
            <div className="flex items-center gap-3">
              <div className={cn(
                'h-10 w-10 rounded-lg flex items-center justify-center',
                form.isActive ? 'bg-primary/10 text-primary' : 'bg-muted text-muted-foreground'
              )}>
                <FormInput className="h-5 w-5" />
              </div>
              <div>
                <CardTitle className="text-base">{form.name}</CardTitle>
                <CardDescription>{formTypeLabels[form.formType]}</CardDescription>
              </div>
            </div>
            <DropdownMenu>
              <DropdownMenuTrigger asChild>
                <Button variant="ghost" size="icon-sm">
                  <MoreHorizontal className="h-4 w-4" />
                </Button>
              </DropdownMenuTrigger>
              <DropdownMenuContent align="end">
                <DropdownMenuItem asChild>
                  <Link href={`/leads/forms/${form.id}/edit`}>
                    <Edit className="h-4 w-4 mr-2" />
                    Edit Form
                  </Link>
                </DropdownMenuItem>
                <DropdownMenuItem onClick={() => onShowEmbed(form.id)}>
                  <Code className="h-4 w-4 mr-2" />
                  Get Embed Code
                </DropdownMenuItem>
                <DropdownMenuItem onClick={() => onToggle(form.id)}>
                  <ToggleRight className="h-4 w-4 mr-2" />
                  {form.isActive ? 'Deactivate' : 'Activate'}
                </DropdownMenuItem>
                <DropdownMenuSeparator />
                <DropdownMenuItem onClick={() => onDelete(form.id)} className="text-destructive">
                  <Trash2 className="h-4 w-4 mr-2" />
                  Delete
                </DropdownMenuItem>
              </DropdownMenuContent>
            </DropdownMenu>
          </div>
        </CardHeader>
        <CardContent>
          <div className="grid grid-cols-2 gap-4 mt-2">
            <div className="flex items-center gap-2">
              <Users className="h-4 w-4 text-muted-foreground" />
              <div>
                <p className="text-xs text-muted-foreground">Submissions</p>
                <p className="font-semibold">{formatNumber(form.submissionCount)}</p>
              </div>
            </div>
            <div className="flex items-center gap-2">
              <TrendingUp className="h-4 w-4 text-muted-foreground" />
              <div>
                <p className="text-xs text-muted-foreground">Conversion</p>
                <p className="font-semibold">{form.conversionRate ? `${form.conversionRate.toFixed(1)}%` : 'N/A'}</p>
              </div>
            </div>
          </div>
          <div className="flex items-center gap-2 mt-4">
            <Badge variant={form.isActive ? 'default' : 'secondary'}>
              {form.isActive ? 'Active' : 'Inactive'}
            </Badge>
            <Badge variant="outline">{form.fields.length} fields</Badge>
          </div>
        </CardContent>
      </Card>
    </motion.div>
  );
}

export default function FormsPage() {
  const [deleteFormId, setDeleteFormId] = useState<string | null>(null);
  const [embedFormId, setEmbedFormId] = useState<string | null>(null);

  const { data, isLoading } = useCaptureForms();
  const deleteForm = useDeleteCaptureForm();
  const toggleForm = useToggleCaptureForm();
  const { data: embedCode } = useFormEmbedCode(embedFormId || '');

  const forms = data?.content || [];

  const handleDelete = async () => {
    if (deleteFormId) {
      await deleteForm.mutateAsync(deleteFormId);
      setDeleteFormId(null);
    }
  };

  const handleToggle = async (formId: string) => {
    await toggleForm.mutateAsync(formId);
  };

  const copyToClipboard = (text: string) => {
    navigator.clipboard.writeText(text);
  };

  return (
    <div className="space-y-6">
      {/* Header */}
      <motion.div
        initial={{ opacity: 0, y: -10 }}
        animate={{ opacity: 1, y: 0 }}
        className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4"
      >
        <div>
          <h1 className="text-2xl font-bold tracking-tight">Capture Forms</h1>
          <p className="text-muted-foreground">
            Create and manage lead capture forms for your website
          </p>
        </div>
        <Link href="/leads/forms/new">
          <Button className="gap-2">
            <Plus className="h-4 w-4" />
            Create Form
          </Button>
        </Link>
      </motion.div>

      {/* Forms Grid */}
      {isLoading ? (
        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
          {Array.from({ length: 6 }).map((_, i) => (
            <Skeleton key={i} className="h-52" />
          ))}
        </div>
      ) : forms.length === 0 ? (
        <Card className="py-12">
          <CardContent className="flex flex-col items-center justify-center text-center">
            <FormInput className="h-12 w-12 text-muted-foreground/50 mb-4" />
            <h3 className="text-lg font-semibold mb-2">No forms yet</h3>
            <p className="text-muted-foreground mb-4 max-w-sm">
              Create your first capture form to start collecting leads from your website.
            </p>
            <Link href="/leads/forms/new">
              <Button>
                <Plus className="h-4 w-4 mr-2" />
                Create Your First Form
              </Button>
            </Link>
          </CardContent>
        </Card>
      ) : (
        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
          {forms.map((form) => (
            <FormCard
              key={form.id}
              form={form}
              onDelete={setDeleteFormId}
              onToggle={handleToggle}
              onShowEmbed={setEmbedFormId}
            />
          ))}
        </div>
      )}

      {/* Delete Dialog */}
      <AlertDialog open={!!deleteFormId} onOpenChange={() => setDeleteFormId(null)}>
        <AlertDialogContent>
          <AlertDialogHeader>
            <AlertDialogTitle>Delete Form</AlertDialogTitle>
            <AlertDialogDescription>
              Are you sure you want to delete this form? This action cannot be undone.
              Existing submissions will not be deleted.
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

      {/* Embed Code Dialog */}
      <Dialog open={!!embedFormId} onOpenChange={() => setEmbedFormId(null)}>
        <DialogContent className="max-w-2xl">
          <DialogHeader>
            <DialogTitle>Embed Code</DialogTitle>
            <DialogDescription>
              Copy the code below to add this form to your website
            </DialogDescription>
          </DialogHeader>
          <div className="space-y-4 mt-4">
            <div>
              <div className="flex items-center justify-between mb-2">
                <h4 className="text-sm font-medium">HTML</h4>
                <Button
                  variant="ghost"
                  size="sm"
                  onClick={() => embedCode?.html && copyToClipboard(embedCode.html)}
                >
                  <Copy className="h-4 w-4 mr-2" />
                  Copy
                </Button>
              </div>
              <pre className="bg-muted p-4 rounded-lg overflow-x-auto text-xs">
                {embedCode?.html || 'Loading...'}
              </pre>
            </div>
            <div>
              <div className="flex items-center justify-between mb-2">
                <h4 className="text-sm font-medium">JavaScript</h4>
                <Button
                  variant="ghost"
                  size="sm"
                  onClick={() => embedCode?.javascript && copyToClipboard(embedCode.javascript)}
                >
                  <Copy className="h-4 w-4 mr-2" />
                  Copy
                </Button>
              </div>
              <pre className="bg-muted p-4 rounded-lg overflow-x-auto text-xs">
                {embedCode?.javascript || 'Loading...'}
              </pre>
            </div>
            <div>
              <div className="flex items-center justify-between mb-2">
                <h4 className="text-sm font-medium">iFrame</h4>
                <Button
                  variant="ghost"
                  size="sm"
                  onClick={() => embedCode?.iframe && copyToClipboard(embedCode.iframe)}
                >
                  <Copy className="h-4 w-4 mr-2" />
                  Copy
                </Button>
              </div>
              <pre className="bg-muted p-4 rounded-lg overflow-x-auto text-xs">
                {embedCode?.iframe || 'Loading...'}
              </pre>
            </div>
          </div>
        </DialogContent>
      </Dialog>
    </div>
  );
}
