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
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import {
  Plus,
  Mail,
  MoreHorizontal,
  Edit,
  Copy,
  Trash2,
  Eye,
  Send,
  TrendingUp,
  MousePointer,
} from 'lucide-react';
import {
  useEmailTemplates,
  useDeleteEmailTemplate,
  usePreviewEmailTemplate,
  useSendTestEmail,
} from '@/hooks/useLeads';
import { formatNumber, cn } from '@/lib/utils';
import type { EmailTemplate } from '@/types/lead';

function TemplateCard({
  template,
  onDelete,
  onPreview,
  onSendTest,
}: {
  template: EmailTemplate;
  onDelete: (id: string) => void;
  onPreview: (id: string) => void;
  onSendTest: (id: string) => void;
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
        !template.isActive && 'opacity-60'
      )}>
        <div className={cn(
          'absolute top-0 left-0 right-0 h-1',
          template.isActive ? 'bg-primary' : 'bg-muted'
        )} />
        <CardHeader className="pb-2">
          <div className="flex items-start justify-between">
            <div className="flex items-center gap-3">
              <div className={cn(
                'h-10 w-10 rounded-lg flex items-center justify-center',
                template.isActive ? 'bg-primary/10 text-primary' : 'bg-muted text-muted-foreground'
              )}>
                <Mail className="h-5 w-5" />
              </div>
              <div>
                <CardTitle className="text-base">{template.name}</CardTitle>
                {template.category && (
                  <CardDescription>{template.category}</CardDescription>
                )}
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
                  <Link href={`/leads/templates/${template.id}/edit`}>
                    <Edit className="h-4 w-4 mr-2" />
                    Edit Template
                  </Link>
                </DropdownMenuItem>
                <DropdownMenuItem onClick={() => onPreview(template.id)}>
                  <Eye className="h-4 w-4 mr-2" />
                  Preview
                </DropdownMenuItem>
                <DropdownMenuItem onClick={() => onSendTest(template.id)}>
                  <Send className="h-4 w-4 mr-2" />
                  Send Test
                </DropdownMenuItem>
                <DropdownMenuSeparator />
                <DropdownMenuItem onClick={() => onDelete(template.id)} className="text-destructive">
                  <Trash2 className="h-4 w-4 mr-2" />
                  Delete
                </DropdownMenuItem>
              </DropdownMenuContent>
            </DropdownMenu>
          </div>
        </CardHeader>
        <CardContent>
          {/* Subject Line Preview */}
          <div className="bg-muted/50 rounded-lg p-3 my-3">
            <p className="text-xs text-muted-foreground mb-1">Subject</p>
            <p className="text-sm font-medium line-clamp-1">{template.subject}</p>
          </div>

          {/* Stats */}
          <div className="grid grid-cols-3 gap-2 mt-4">
            <div className="text-center">
              <p className="text-lg font-semibold">{formatNumber(template.sendCount)}</p>
              <p className="text-xs text-muted-foreground">Sent</p>
            </div>
            <div className="text-center">
              <div className="flex items-center justify-center gap-1">
                <TrendingUp className="h-3 w-3 text-muted-foreground" />
                <p className="text-lg font-semibold">
                  {template.openRate ? `${template.openRate.toFixed(1)}%` : 'N/A'}
                </p>
              </div>
              <p className="text-xs text-muted-foreground">Open Rate</p>
            </div>
            <div className="text-center">
              <div className="flex items-center justify-center gap-1">
                <MousePointer className="h-3 w-3 text-muted-foreground" />
                <p className="text-lg font-semibold">
                  {template.clickRate ? `${template.clickRate.toFixed(1)}%` : 'N/A'}
                </p>
              </div>
              <p className="text-xs text-muted-foreground">Click Rate</p>
            </div>
          </div>

          {/* Footer */}
          <div className="flex items-center justify-between mt-4 pt-4 border-t">
            <div className="flex items-center gap-2">
              <Badge variant={template.isActive ? 'default' : 'secondary'}>
                {template.isActive ? 'Active' : 'Inactive'}
              </Badge>
              {template.isDefault && (
                <Badge variant="outline">Default</Badge>
              )}
            </div>
            <span className="text-xs text-muted-foreground">
              {template.variables.length} variables
            </span>
          </div>
        </CardContent>
      </Card>
    </motion.div>
  );
}

export default function TemplatesPage() {
  const [deleteTemplateId, setDeleteTemplateId] = useState<string | null>(null);
  const [previewTemplateId, setPreviewTemplateId] = useState<string | null>(null);
  const [testEmailTemplateId, setTestEmailTemplateId] = useState<string | null>(null);
  const [testEmail, setTestEmail] = useState('');
  const [previewContent, setPreviewContent] = useState<{ subject: string; htmlContent: string } | null>(null);

  const { data, isLoading } = useEmailTemplates();
  const deleteTemplate = useDeleteEmailTemplate();
  const previewTemplate = usePreviewEmailTemplate();
  const sendTestEmail = useSendTestEmail();

  const templates = data?.content || [];

  const handleDelete = async () => {
    if (deleteTemplateId) {
      await deleteTemplate.mutateAsync(deleteTemplateId);
      setDeleteTemplateId(null);
    }
  };

  const handlePreview = async (templateId: string) => {
    setPreviewTemplateId(templateId);
    const preview = await previewTemplate.mutateAsync({ templateId });
    setPreviewContent(preview);
  };

  const handleSendTest = async () => {
    if (testEmailTemplateId && testEmail) {
      await sendTestEmail.mutateAsync({
        templateId: testEmailTemplateId,
        data: { email: testEmail },
      });
      setTestEmailTemplateId(null);
      setTestEmail('');
    }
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
          <h1 className="text-2xl font-bold tracking-tight">Email Templates</h1>
          <p className="text-muted-foreground">
            Design and manage email templates for your nurture sequences
          </p>
        </div>
        <Link href="/leads/templates/new">
          <Button className="gap-2">
            <Plus className="h-4 w-4" />
            Create Template
          </Button>
        </Link>
      </motion.div>

      {/* Templates Grid */}
      {isLoading ? (
        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
          {Array.from({ length: 6 }).map((_, i) => (
            <Skeleton key={i} className="h-72" />
          ))}
        </div>
      ) : templates.length === 0 ? (
        <Card className="py-12">
          <CardContent className="flex flex-col items-center justify-center text-center">
            <Mail className="h-12 w-12 text-muted-foreground/50 mb-4" />
            <h3 className="text-lg font-semibold mb-2">No templates yet</h3>
            <p className="text-muted-foreground mb-4 max-w-sm">
              Create your first email template to use in your nurture sequences.
            </p>
            <Link href="/leads/templates/new">
              <Button>
                <Plus className="h-4 w-4 mr-2" />
                Create Your First Template
              </Button>
            </Link>
          </CardContent>
        </Card>
      ) : (
        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
          {templates.map((template) => (
            <TemplateCard
              key={template.id}
              template={template}
              onDelete={setDeleteTemplateId}
              onPreview={handlePreview}
              onSendTest={setTestEmailTemplateId}
            />
          ))}
        </div>
      )}

      {/* Delete Dialog */}
      <AlertDialog open={!!deleteTemplateId} onOpenChange={() => setDeleteTemplateId(null)}>
        <AlertDialogContent>
          <AlertDialogHeader>
            <AlertDialogTitle>Delete Template</AlertDialogTitle>
            <AlertDialogDescription>
              Are you sure you want to delete this template? This action cannot be undone.
              Sequences using this template will need to be updated.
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

      {/* Preview Dialog */}
      <Dialog open={!!previewTemplateId} onOpenChange={() => { setPreviewTemplateId(null); setPreviewContent(null); }}>
        <DialogContent className="max-w-3xl max-h-[80vh] overflow-hidden">
          <DialogHeader>
            <DialogTitle>Email Preview</DialogTitle>
            <DialogDescription>
              Subject: {previewContent?.subject}
            </DialogDescription>
          </DialogHeader>
          <div className="mt-4 overflow-auto max-h-[60vh] border rounded-lg p-4 bg-white">
            {previewContent?.htmlContent ? (
              <div dangerouslySetInnerHTML={{ __html: previewContent.htmlContent }} />
            ) : (
              <p className="text-center text-muted-foreground py-8">Loading preview...</p>
            )}
          </div>
        </DialogContent>
      </Dialog>

      {/* Send Test Dialog */}
      <Dialog open={!!testEmailTemplateId} onOpenChange={() => { setTestEmailTemplateId(null); setTestEmail(''); }}>
        <DialogContent>
          <DialogHeader>
            <DialogTitle>Send Test Email</DialogTitle>
            <DialogDescription>
              Send a test email to verify how it looks
            </DialogDescription>
          </DialogHeader>
          <div className="space-y-4 mt-4">
            <div className="space-y-2">
              <Label htmlFor="testEmail">Email Address</Label>
              <Input
                id="testEmail"
                type="email"
                placeholder="your@email.com"
                value={testEmail}
                onChange={(e) => setTestEmail(e.target.value)}
              />
            </div>
            <div className="flex justify-end gap-2">
              <Button variant="outline" onClick={() => { setTestEmailTemplateId(null); setTestEmail(''); }}>
                Cancel
              </Button>
              <Button onClick={handleSendTest} disabled={!testEmail || sendTestEmail.isPending}>
                <Send className="h-4 w-4 mr-2" />
                Send Test
              </Button>
            </div>
          </div>
        </DialogContent>
      </Dialog>
    </div>
  );
}
