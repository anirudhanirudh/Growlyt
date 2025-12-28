'use client';

import { useState } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Skeleton } from '@/components/ui/skeleton';
import { Badge } from '@/components/ui/badge';
import { Tabs, TabsList, TabsTrigger } from '@/components/ui/tabs';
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
  Mail,
  PlusCircle,
  Clock,
  Send,
  CheckCircle2,
  Eye,
  MoreVertical,
  Copy,
  Trash2,
  Calendar,
  Users,
  MousePointerClick,
  XCircle,
  BarChart3,
  Edit3,
  Play,
} from 'lucide-react';
import {
  useNewsletters,
  useEmailIntegrationSummary,
  useDeleteNewsletter,
  useSendNewsletterNow,
  useDuplicateNewsletter,
} from '@/hooks/useDistribution';
import { cn, formatNumber } from '@/lib/utils';
import type { Newsletter, NewsletterStatus } from '@/types/distribution';
import { format } from 'date-fns';
import Link from 'next/link';

const statusConfig: Record<NewsletterStatus, {
  label: string;
  color: string;
  bg: string;
  icon: React.ComponentType<{ className?: string }>;
}> = {
  draft: { label: 'Draft', color: 'text-gray-600', bg: 'bg-gray-100', icon: Edit3 },
  scheduled: { label: 'Scheduled', color: 'text-blue-600', bg: 'bg-blue-100', icon: Calendar },
  sending: { label: 'Sending', color: 'text-amber-600', bg: 'bg-amber-100', icon: Send },
  sent: { label: 'Sent', color: 'text-emerald-600', bg: 'bg-emerald-100', icon: CheckCircle2 },
  failed: { label: 'Failed', color: 'text-destructive', bg: 'bg-red-100', icon: XCircle },
  cancelled: { label: 'Cancelled', color: 'text-gray-600', bg: 'bg-gray-100', icon: XCircle },
};

function NewsletterCard({
  newsletter,
  onDelete,
  onSendNow,
  onDuplicate,
}: {
  newsletter: Newsletter;
  onDelete: () => void;
  onSendNow: () => void;
  onDuplicate: () => void;
}) {
  const [showDeleteDialog, setShowDeleteDialog] = useState(false);
  const config = statusConfig[newsletter.status];
  const StatusIcon = config.icon;

  const openRate = newsletter.totalRecipients > 0
    ? ((newsletter.opened / newsletter.totalRecipients) * 100).toFixed(1)
    : '0.0';
  const clickRate = newsletter.opened > 0
    ? ((newsletter.clicked / newsletter.opened) * 100).toFixed(1)
    : '0.0';

  return (
    <>
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        exit={{ opacity: 0, y: -10 }}
      >
        <Card className="hover:shadow-md transition-shadow">
          <CardContent className="p-4">
            <div className="flex items-start justify-between gap-4">
              <div className="flex items-start gap-4 flex-1 min-w-0">
                <div className="flex h-12 w-12 items-center justify-center rounded-xl bg-primary/10 text-primary flex-shrink-0">
                  <Mail className="h-6 w-6" />
                </div>
                <div className="flex-1 min-w-0">
                  <div className="flex items-center gap-2 mb-1">
                    <h3 className="font-semibold truncate">{newsletter.title}</h3>
                    <Badge variant="outline" className={cn('text-xs', config.bg, config.color)}>
                      <StatusIcon className="h-3 w-3 mr-1" />
                      {config.label}
                    </Badge>
                  </div>
                  <p className="text-sm text-muted-foreground truncate">{newsletter.subject}</p>

                  {/* Stats */}
                  {newsletter.status === 'sent' && (
                    <div className="flex items-center gap-4 mt-2 text-xs text-muted-foreground">
                      <div className="flex items-center gap-1">
                        <Users className="h-3.5 w-3.5" />
                        <span>{formatNumber(newsletter.totalRecipients)} recipients</span>
                      </div>
                      <div className="flex items-center gap-1">
                        <Eye className="h-3.5 w-3.5" />
                        <span>{openRate}% open rate</span>
                      </div>
                      <div className="flex items-center gap-1">
                        <MousePointerClick className="h-3.5 w-3.5" />
                        <span>{clickRate}% click rate</span>
                      </div>
                    </div>
                  )}

                  {/* Scheduled info */}
                  {newsletter.status === 'scheduled' && newsletter.scheduledAt && (
                    <p className="text-xs text-muted-foreground mt-2 flex items-center gap-1">
                      <Calendar className="h-3 w-3" />
                      Scheduled for {format(new Date(newsletter.scheduledAt), 'PPp')}
                    </p>
                  )}

                  {/* Sent info */}
                  {newsletter.status === 'sent' && newsletter.sentAt && (
                    <p className="text-xs text-muted-foreground mt-2">
                      Sent on {format(new Date(newsletter.sentAt), 'PPp')}
                    </p>
                  )}
                </div>
              </div>
              <DropdownMenu>
                <DropdownMenuTrigger asChild>
                  <Button variant="ghost" size="icon" className="h-8 w-8 flex-shrink-0">
                    <MoreVertical className="h-4 w-4" />
                  </Button>
                </DropdownMenuTrigger>
                <DropdownMenuContent align="end">
                  {(newsletter.status === 'draft' || newsletter.status === 'scheduled') && (
                    <DropdownMenuItem asChild>
                      <Link href={`/distribution/newsletters/${newsletter.id}/edit`}>
                        <Edit3 className="mr-2 h-4 w-4" />
                        Edit
                      </Link>
                    </DropdownMenuItem>
                  )}
                  <DropdownMenuItem asChild>
                    <Link href={`/distribution/newsletters/${newsletter.id}`}>
                      <Eye className="mr-2 h-4 w-4" />
                      View
                    </Link>
                  </DropdownMenuItem>
                  {newsletter.status === 'draft' && (
                    <DropdownMenuItem onClick={onSendNow}>
                      <Send className="mr-2 h-4 w-4" />
                      Send Now
                    </DropdownMenuItem>
                  )}
                  {newsletter.status === 'sent' && (
                    <DropdownMenuItem asChild>
                      <Link href={`/distribution/newsletters/${newsletter.id}/analytics`}>
                        <BarChart3 className="mr-2 h-4 w-4" />
                        Analytics
                      </Link>
                    </DropdownMenuItem>
                  )}
                  <DropdownMenuItem onClick={onDuplicate}>
                    <Copy className="mr-2 h-4 w-4" />
                    Duplicate
                  </DropdownMenuItem>
                  <DropdownMenuSeparator />
                  <DropdownMenuItem
                    className="text-destructive focus:text-destructive"
                    onClick={() => setShowDeleteDialog(true)}
                  >
                    <Trash2 className="mr-2 h-4 w-4" />
                    Delete
                  </DropdownMenuItem>
                </DropdownMenuContent>
              </DropdownMenu>
            </div>
          </CardContent>
        </Card>
      </motion.div>

      <AlertDialog open={showDeleteDialog} onOpenChange={setShowDeleteDialog}>
        <AlertDialogContent>
          <AlertDialogHeader>
            <AlertDialogTitle>Delete Newsletter</AlertDialogTitle>
            <AlertDialogDescription>
              Are you sure you want to delete "{newsletter.title}"? This action cannot be undone.
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel>Cancel</AlertDialogCancel>
            <AlertDialogAction
              className="bg-destructive hover:bg-destructive/90"
              onClick={onDelete}
            >
              Delete
            </AlertDialogAction>
          </AlertDialogFooter>
        </AlertDialogContent>
      </AlertDialog>
    </>
  );
}

export default function NewslettersPage() {
  const [statusFilter, setStatusFilter] = useState<NewsletterStatus | 'all'>('all');
  const { data: newslettersData, isLoading: isLoadingNewsletters } = useNewsletters({
    status: statusFilter !== 'all' ? statusFilter : undefined,
  });
  const { data: integrationSummary, isLoading: isLoadingSummary } = useEmailIntegrationSummary();
  const deleteNewsletter = useDeleteNewsletter();
  const sendNewsletterNow = useSendNewsletterNow();
  const duplicateNewsletter = useDuplicateNewsletter();

  const newsletters = newslettersData?.content || [];

  const handleDelete = (newsletterId: string) => {
    deleteNewsletter.mutate(newsletterId);
  };

  const handleSendNow = (newsletterId: string) => {
    sendNewsletterNow.mutate(newsletterId);
  };

  const handleDuplicate = (newsletterId: string) => {
    duplicateNewsletter.mutate(newsletterId);
  };

  return (
    <div className="space-y-8">
      {/* Page Header */}
      <motion.div
        initial={{ opacity: 0, y: -10 }}
        animate={{ opacity: 1, y: 0 }}
        className="flex flex-col gap-4 md:flex-row md:items-center md:justify-between"
      >
        <div>
          <h1 className="text-3xl font-bold tracking-tight">Newsletters</h1>
          <p className="text-muted-foreground">
            Create and send email newsletters to your subscribers
          </p>
        </div>
        <Button asChild>
          <Link href="/distribution/newsletters/new">
            <PlusCircle className="mr-2 h-4 w-4" />
            Create Newsletter
          </Link>
        </Button>
      </motion.div>

      {/* Stats */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.05 }}
        className="grid gap-4 md:grid-cols-4"
      >
        {isLoadingSummary ? (
          Array.from({ length: 4 }).map((_, i) => (
            <Skeleton key={i} className="h-24" />
          ))
        ) : (
          [
            {
              label: 'Connected Platforms',
              value: integrationSummary?.connectedPlatforms || 0,
              icon: Mail,
              color: 'text-blue-600',
              bg: 'bg-blue-100',
            },
            {
              label: 'Total Subscribers',
              value: integrationSummary?.totalSubscribers || 0,
              icon: Users,
              color: 'text-emerald-600',
              bg: 'bg-emerald-100',
            },
            {
              label: 'Mailing Lists',
              value: integrationSummary?.totalLists || 0,
              icon: Clock,
              color: 'text-purple-600',
              bg: 'bg-purple-100',
            },
            {
              label: 'Total Newsletters',
              value: newsletters.length,
              icon: Send,
              color: 'text-amber-600',
              bg: 'bg-amber-100',
            },
          ].map((stat) => (
            <Card key={stat.label}>
              <CardContent className="p-4">
                <div className="flex items-center gap-3">
                  <div className={cn('flex h-10 w-10 items-center justify-center rounded-lg', stat.bg)}>
                    <stat.icon className={cn('h-5 w-5', stat.color)} />
                  </div>
                  <div>
                    <p className="text-xs text-muted-foreground">{stat.label}</p>
                    <p className="text-2xl font-bold">{formatNumber(stat.value)}</p>
                  </div>
                </div>
              </CardContent>
            </Card>
          ))
        )}
      </motion.div>

      {/* Check for email integration */}
      {integrationSummary && integrationSummary.connectedPlatforms === 0 && (
        <motion.div
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.1 }}
        >
          <Card className="border-amber-200 bg-amber-50 dark:bg-amber-950/20">
            <CardContent className="flex items-center gap-4 p-4">
              <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-amber-100">
                <Mail className="h-5 w-5 text-amber-600" />
              </div>
              <div className="flex-1">
                <h3 className="font-medium">Connect an Email Platform</h3>
                <p className="text-sm text-muted-foreground">
                  Connect Mailchimp, ConvertKit, or another email platform to start sending newsletters.
                </p>
              </div>
              <Button variant="outline" asChild>
                <Link href="/distribution/newsletters/integrations">
                  Connect Platform
                </Link>
              </Button>
            </CardContent>
          </Card>
        </motion.div>
      )}

      {/* Filter Tabs */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.15 }}
      >
        <Tabs value={statusFilter} onValueChange={(v) => setStatusFilter(v as NewsletterStatus | 'all')}>
          <TabsList>
            <TabsTrigger value="all">All</TabsTrigger>
            <TabsTrigger value="draft">Drafts</TabsTrigger>
            <TabsTrigger value="scheduled">Scheduled</TabsTrigger>
            <TabsTrigger value="sent">Sent</TabsTrigger>
          </TabsList>
        </Tabs>
      </motion.div>

      {/* Newsletters List */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.2 }}
      >
        {isLoadingNewsletters ? (
          <div className="space-y-4">
            {Array.from({ length: 3 }).map((_, i) => (
              <Skeleton key={i} className="h-32" />
            ))}
          </div>
        ) : newsletters.length > 0 ? (
          <div className="space-y-4">
            <AnimatePresence mode="popLayout">
              {newsletters.map((newsletter) => (
                <NewsletterCard
                  key={newsletter.id}
                  newsletter={newsletter}
                  onDelete={() => handleDelete(newsletter.id)}
                  onSendNow={() => handleSendNow(newsletter.id)}
                  onDuplicate={() => handleDuplicate(newsletter.id)}
                />
              ))}
            </AnimatePresence>
          </div>
        ) : (
          <Card className="border-dashed">
            <CardContent className="flex flex-col items-center justify-center py-12">
              <Mail className="h-12 w-12 text-muted-foreground mb-4" />
              <h3 className="font-semibold text-lg mb-1">No newsletters yet</h3>
              <p className="text-sm text-muted-foreground text-center max-w-sm mb-4">
                {statusFilter === 'all'
                  ? 'Create your first newsletter to engage with your audience.'
                  : `No ${statusFilter} newsletters at the moment.`}
              </p>
              {statusFilter === 'all' && (
                <Button asChild>
                  <Link href="/distribution/newsletters/new">
                    <PlusCircle className="mr-2 h-4 w-4" />
                    Create Newsletter
                  </Link>
                </Button>
              )}
            </CardContent>
          </Card>
        )}
      </motion.div>
    </div>
  );
}
