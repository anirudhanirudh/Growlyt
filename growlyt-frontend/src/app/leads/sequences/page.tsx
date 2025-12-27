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
  Plus,
  Workflow,
  MoreHorizontal,
  Edit,
  Copy,
  Trash2,
  Play,
  Pause,
  Users,
  CheckCircle2,
  Mail,
  Clock,
  Zap,
} from 'lucide-react';
import {
  useNurtureSequences,
  useDeleteNurtureSequence,
  useActivateNurtureSequence,
  useDeactivateNurtureSequence,
} from '@/hooks/useLeads';
import { formatNumber, cn } from '@/lib/utils';
import type { NurtureSequence, TriggerType } from '@/types/lead';

const triggerLabels: Record<TriggerType, { label: string; icon: typeof Zap }> = {
  MANUAL: { label: 'Manual', icon: Users },
  FORM_SUBMISSION: { label: 'Form Submit', icon: Mail },
  TAG_ADDED: { label: 'Tag Added', icon: Zap },
  SCORE_REACHED: { label: 'Score Reached', icon: CheckCircle2 },
  STATUS_CHANGE: { label: 'Status Change', icon: Workflow },
  WEBHOOK: { label: 'Webhook', icon: Zap },
};

function SequenceCard({
  sequence,
  onDelete,
  onToggle,
}: {
  sequence: NurtureSequence;
  onDelete: (id: string) => void;
  onToggle: (id: string, isActive: boolean) => void;
}) {
  const trigger = triggerLabels[sequence.triggerType];
  const TriggerIcon = trigger.icon;

  return (
    <motion.div
      initial={{ opacity: 0, y: 10 }}
      animate={{ opacity: 1, y: 0 }}
      whileHover={{ y: -2 }}
      transition={{ duration: 0.2 }}
    >
      <Card className={cn(
        'relative overflow-hidden transition-shadow hover:shadow-lg',
        !sequence.isActive && 'opacity-60'
      )}>
        <div className={cn(
          'absolute top-0 left-0 right-0 h-1',
          sequence.isActive ? 'bg-primary' : 'bg-muted'
        )} />
        <CardHeader className="pb-2">
          <div className="flex items-start justify-between">
            <div className="flex items-center gap-3">
              <div className={cn(
                'h-10 w-10 rounded-lg flex items-center justify-center',
                sequence.isActive ? 'bg-primary/10 text-primary' : 'bg-muted text-muted-foreground'
              )}>
                <Workflow className="h-5 w-5" />
              </div>
              <div>
                <CardTitle className="text-base">{sequence.name}</CardTitle>
                {sequence.description && (
                  <CardDescription className="line-clamp-1">{sequence.description}</CardDescription>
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
                  <Link href={`/leads/sequences/${sequence.id}/edit`}>
                    <Edit className="h-4 w-4 mr-2" />
                    Edit Sequence
                  </Link>
                </DropdownMenuItem>
                <DropdownMenuItem onClick={() => onToggle(sequence.id, sequence.isActive)}>
                  {sequence.isActive ? (
                    <>
                      <Pause className="h-4 w-4 mr-2" />
                      Deactivate
                    </>
                  ) : (
                    <>
                      <Play className="h-4 w-4 mr-2" />
                      Activate
                    </>
                  )}
                </DropdownMenuItem>
                <DropdownMenuSeparator />
                <DropdownMenuItem onClick={() => onDelete(sequence.id)} className="text-destructive">
                  <Trash2 className="h-4 w-4 mr-2" />
                  Delete
                </DropdownMenuItem>
              </DropdownMenuContent>
            </DropdownMenu>
          </div>
        </CardHeader>
        <CardContent>
          {/* Steps Preview */}
          <div className="flex items-center gap-1 my-3 overflow-hidden">
            {Array.from({ length: Math.min(5, sequence.stepCount) }).map((_, i) => (
              <div
                key={i}
                className={cn(
                  'h-2 flex-1 rounded-full',
                  sequence.isActive ? 'bg-primary/30' : 'bg-muted'
                )}
              />
            ))}
            {sequence.stepCount > 5 && (
              <span className="text-xs text-muted-foreground ml-1">+{sequence.stepCount - 5}</span>
            )}
          </div>

          {/* Stats */}
          <div className="grid grid-cols-3 gap-2 mt-4">
            <div className="text-center">
              <p className="text-lg font-semibold">{formatNumber(sequence.stepCount)}</p>
              <p className="text-xs text-muted-foreground">Steps</p>
            </div>
            <div className="text-center">
              <p className="text-lg font-semibold">{formatNumber(sequence.enrolledCount)}</p>
              <p className="text-xs text-muted-foreground">Enrolled</p>
            </div>
            <div className="text-center">
              <p className="text-lg font-semibold">{formatNumber(sequence.completedCount)}</p>
              <p className="text-xs text-muted-foreground">Completed</p>
            </div>
          </div>

          {/* Footer */}
          <div className="flex items-center justify-between mt-4 pt-4 border-t">
            <div className="flex items-center gap-2">
              <Badge variant={sequence.isActive ? 'default' : 'secondary'}>
                {sequence.isActive ? 'Active' : 'Inactive'}
              </Badge>
            </div>
            <div className="flex items-center gap-1 text-xs text-muted-foreground">
              <TriggerIcon className="h-3 w-3" />
              {trigger.label}
            </div>
          </div>
        </CardContent>
      </Card>
    </motion.div>
  );
}

export default function SequencesPage() {
  const [deleteSequenceId, setDeleteSequenceId] = useState<string | null>(null);

  const { data, isLoading } = useNurtureSequences();
  const deleteSequence = useDeleteNurtureSequence();
  const activateSequence = useActivateNurtureSequence();
  const deactivateSequence = useDeactivateNurtureSequence();

  const sequences = data?.content || [];

  const handleDelete = async () => {
    if (deleteSequenceId) {
      await deleteSequence.mutateAsync(deleteSequenceId);
      setDeleteSequenceId(null);
    }
  };

  const handleToggle = async (sequenceId: string, isActive: boolean) => {
    if (isActive) {
      await deactivateSequence.mutateAsync(sequenceId);
    } else {
      await activateSequence.mutateAsync(sequenceId);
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
          <h1 className="text-2xl font-bold tracking-tight">Nurture Sequences</h1>
          <p className="text-muted-foreground">
            Automated email workflows to nurture your leads
          </p>
        </div>
        <Link href="/leads/sequences/new">
          <Button className="gap-2">
            <Plus className="h-4 w-4" />
            Create Sequence
          </Button>
        </Link>
      </motion.div>

      {/* Sequences Grid */}
      {isLoading ? (
        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
          {Array.from({ length: 6 }).map((_, i) => (
            <Skeleton key={i} className="h-64" />
          ))}
        </div>
      ) : sequences.length === 0 ? (
        <Card className="py-12">
          <CardContent className="flex flex-col items-center justify-center text-center">
            <Workflow className="h-12 w-12 text-muted-foreground/50 mb-4" />
            <h3 className="text-lg font-semibold mb-2">No sequences yet</h3>
            <p className="text-muted-foreground mb-4 max-w-sm">
              Create your first nurture sequence to automatically engage with your leads.
            </p>
            <Link href="/leads/sequences/new">
              <Button>
                <Plus className="h-4 w-4 mr-2" />
                Create Your First Sequence
              </Button>
            </Link>
          </CardContent>
        </Card>
      ) : (
        <div className="grid gap-4 sm:grid-cols-2 lg:grid-cols-3">
          {sequences.map((sequence) => (
            <SequenceCard
              key={sequence.id}
              sequence={sequence}
              onDelete={setDeleteSequenceId}
              onToggle={handleToggle}
            />
          ))}
        </div>
      )}

      {/* Delete Dialog */}
      <AlertDialog open={!!deleteSequenceId} onOpenChange={() => setDeleteSequenceId(null)}>
        <AlertDialogContent>
          <AlertDialogHeader>
            <AlertDialogTitle>Delete Sequence</AlertDialogTitle>
            <AlertDialogDescription>
              Are you sure you want to delete this sequence? This action cannot be undone.
              Currently enrolled leads will be removed from the sequence.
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
