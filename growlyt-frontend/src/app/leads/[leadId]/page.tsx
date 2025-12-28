'use client';

import { useState } from 'react';
import { useRouter } from 'next/navigation';
import { motion } from 'framer-motion';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { Textarea } from '@/components/ui/textarea';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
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
  ArrowLeft,
  Mail,
  Phone,
  Building,
  Globe,
  MapPin,
  Tag,
  Edit,
  Trash2,
  Flame,
  Thermometer,
  Snowflake,
  Activity,
  FileText,
  Target,
  Clock,
  Send,
  X,
  Plus,
  User,
  Calendar,
  LinkIcon,
} from 'lucide-react';
import Link from 'next/link';
import { cn, formatDistanceToNow } from '@/lib/utils';
import {
  useLead,
  useLeadScoreBreakdown,
  useLeadActivities,
  useLeadNotes,
  useUpdateLeadStatus,
  useAddLeadTag,
  useRemoveLeadTag,
  useAddLeadNote,
  useDeleteLead,
  useEnrollLeadInSequence,
  useActiveNurtureSequences,
} from '@/hooks/useLeads';
import type { LeadStatus, LeadTemperature, ScoringCategory } from '@/types/lead';

interface LeadDetailPageProps {
  params: { leadId: string };
}

const statusConfig: Record<LeadStatus, { label: string; color: string }> = {
  NEW: { label: 'New', color: 'bg-blue-100 text-blue-700 dark:bg-blue-900/30 dark:text-blue-400' },
  CONTACTED: { label: 'Contacted', color: 'bg-purple-100 text-purple-700 dark:bg-purple-900/30 dark:text-purple-400' },
  ENGAGED: { label: 'Engaged', color: 'bg-indigo-100 text-indigo-700 dark:bg-indigo-900/30 dark:text-indigo-400' },
  QUALIFIED: { label: 'Qualified', color: 'bg-emerald-100 text-emerald-700 dark:bg-emerald-900/30 dark:text-emerald-400' },
  CONVERTED: { label: 'Converted', color: 'bg-green-100 text-green-700 dark:bg-green-900/30 dark:text-green-400' },
  LOST: { label: 'Lost', color: 'bg-gray-100 text-gray-700 dark:bg-gray-900/30 dark:text-gray-400' },
  UNSUBSCRIBED: { label: 'Unsubscribed', color: 'bg-red-100 text-red-700 dark:bg-red-900/30 dark:text-red-400' },
  WON: { label: 'Won', color: 'bg-yellow-100 text-yellow-700 dark:bg-yellow-900/30 dark:text-yellow-400' },
};

const temperatureConfig: Record<LeadTemperature, { icon: typeof Flame; color: string; bgColor: string }> = {
  HOT: { icon: Flame, color: 'text-red-500', bgColor: 'bg-red-500' },
  WARM: { icon: Thermometer, color: 'text-amber-500', bgColor: 'bg-amber-500' },
  COLD: { icon: Snowflake, color: 'text-blue-500', bgColor: 'bg-blue-500' },
};

const categoryLabels: Record<ScoringCategory, string> = {
  ENGAGEMENT: 'Engagement',
  DEMOGRAPHIC: 'Demographics',
  BEHAVIOR: 'Behavior',
  FIRMOGRAPHIC: 'Firmographics',
  CUSTOM: 'Custom',
};

function ScoreGauge({ score, temperature }: { score: number; temperature: LeadTemperature }) {
  const { icon: Icon, color, bgColor } = temperatureConfig[temperature];
  const percentage = Math.min(100, score);

  return (
    <div className="relative w-32 h-32">
      <svg className="w-full h-full transform -rotate-90" viewBox="0 0 100 100">
        <circle
          cx="50"
          cy="50"
          r="40"
          fill="none"
          stroke="currentColor"
          strokeWidth="8"
          className="text-muted"
        />
        <circle
          cx="50"
          cy="50"
          r="40"
          fill="none"
          stroke="currentColor"
          strokeWidth="8"
          strokeLinecap="round"
          strokeDasharray={`${percentage * 2.51} 251`}
          className={bgColor}
        />
      </svg>
      <div className="absolute inset-0 flex flex-col items-center justify-center">
        <Icon className={cn('h-6 w-6', color)} />
        <span className="text-2xl font-bold">{score}</span>
      </div>
    </div>
  );
}

export default function LeadDetailPage({ params }: LeadDetailPageProps) {
  const { leadId } = params;
  const router = useRouter();
  const [showDeleteDialog, setShowDeleteDialog] = useState(false);
  const [tagInput, setTagInput] = useState('');
  const [noteInput, setNoteInput] = useState('');
  const [selectedSequence, setSelectedSequence] = useState<string>('');

  const { data: lead, isLoading: isLoadingLead } = useLead(leadId);
  const { data: scoreBreakdown, isLoading: isLoadingScore } = useLeadScoreBreakdown(leadId);
  const { data: activitiesData, isLoading: isLoadingActivities } = useLeadActivities(leadId);
  const { data: notesData, isLoading: isLoadingNotes } = useLeadNotes(leadId);
  const { data: activeSequences } = useActiveNurtureSequences();

  const updateStatus = useUpdateLeadStatus();
  const addTag = useAddLeadTag();
  const removeTag = useRemoveLeadTag();
  const addNote = useAddLeadNote();
  const deleteLead = useDeleteLead();
  const enrollInSequence = useEnrollLeadInSequence();

  const activities = activitiesData?.content || [];
  const notes = notesData?.content || [];

  const handleStatusChange = async (status: LeadStatus) => {
    await updateStatus.mutateAsync({ leadId, status });
  };

  const handleAddTag = async () => {
    if (tagInput) {
      await addTag.mutateAsync({ leadId, tag: tagInput });
      setTagInput('');
    }
  };

  const handleRemoveTag = async (tag: string) => {
    await removeTag.mutateAsync({ leadId, tag });
  };

  const handleAddNote = async () => {
    if (noteInput) {
      await addNote.mutateAsync({ leadId, data: { content: noteInput } });
      setNoteInput('');
    }
  };

  const handleDelete = async () => {
    await deleteLead.mutateAsync(leadId);
    router.push('/leads/all');
  };

  const handleEnrollInSequence = async () => {
    if (selectedSequence) {
      await enrollInSequence.mutateAsync({ sequenceId: selectedSequence, leadId });
      setSelectedSequence('');
    }
  };

  if (isLoadingLead) {
    return (
      <div className="space-y-6">
        <div className="flex items-center gap-4">
          <Skeleton className="h-10 w-10 rounded-full" />
          <div className="space-y-2">
            <Skeleton className="h-6 w-48" />
            <Skeleton className="h-4 w-32" />
          </div>
        </div>
        <div className="grid gap-6 lg:grid-cols-3">
          <Skeleton className="h-64 lg:col-span-2" />
          <Skeleton className="h-64" />
        </div>
      </div>
    );
  }

  if (!lead) {
    return (
      <div className="flex flex-col items-center justify-center py-12">
        <h2 className="text-xl font-semibold mb-2">Lead not found</h2>
        <p className="text-muted-foreground mb-4">This lead may have been deleted.</p>
        <Link href="/leads/all">
          <Button>Back to All Leads</Button>
        </Link>
      </div>
    );
  }

  const fullName = lead.firstName && lead.lastName
    ? `${lead.firstName} ${lead.lastName}`
    : lead.email;

  // Ensure temperature has a valid value
  const temperature = lead.temperature && temperatureConfig[lead.temperature]
    ? lead.temperature
    : 'COLD';

  return (
    <div className="space-y-6">
      {/* Header */}
      <motion.div
        initial={{ opacity: 0, y: -10 }}
        animate={{ opacity: 1, y: 0 }}
        className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4"
      >
        <div className="flex items-center gap-4">
          <Link href="/leads/all">
            <Button variant="ghost" size="icon">
              <ArrowLeft className="h-5 w-5" />
            </Button>
          </Link>
          <div className="h-14 w-14 rounded-full bg-primary/10 flex items-center justify-center">
            <span className="text-xl font-bold text-primary">
              {(lead.firstName?.[0] || lead.email[0]).toUpperCase()}
            </span>
          </div>
          <div>
            <h1 className="text-2xl font-bold">{fullName}</h1>
            <div className="flex items-center gap-2 text-muted-foreground">
              {lead.company && (
                <>
                  <Building className="h-4 w-4" />
                  <span>{lead.company}</span>
                  {lead.jobTitle && <span>- {lead.jobTitle}</span>}
                </>
              )}
            </div>
          </div>
        </div>

        <div className="flex items-center gap-2">
          <Select value={lead.status} onValueChange={handleStatusChange}>
            <SelectTrigger className="w-[140px]">
              <SelectValue />
            </SelectTrigger>
            <SelectContent>
              {Object.entries(statusConfig).map(([value, config]) => (
                <SelectItem key={value} value={value}>
                  {config.label}
                </SelectItem>
              ))}
            </SelectContent>
          </Select>
          <Button variant="outline" size="icon">
            <Edit className="h-4 w-4" />
          </Button>
          <Button
            variant="outline"
            size="icon"
            onClick={() => setShowDeleteDialog(true)}
            className="text-destructive hover:bg-destructive hover:text-destructive-foreground"
          >
            <Trash2 className="h-4 w-4" />
          </Button>
        </div>
      </motion.div>

      {/* Main Content */}
      <div className="grid gap-6 lg:grid-cols-3">
        {/* Left Column - Details */}
        <motion.div
          initial={{ opacity: 0, x: -10 }}
          animate={{ opacity: 1, x: 0 }}
          transition={{ delay: 0.05 }}
          className="lg:col-span-2 space-y-6"
        >
          {/* Contact Info */}
          <Card>
            <CardHeader>
              <CardTitle className="flex items-center gap-2">
                <User className="h-5 w-5" />
                Contact Information
              </CardTitle>
            </CardHeader>
            <CardContent>
              <div className="grid gap-4 sm:grid-cols-2">
                <div className="flex items-center gap-3">
                  <Mail className="h-4 w-4 text-muted-foreground" />
                  <div>
                    <p className="text-xs text-muted-foreground">Email</p>
                    <a href={`mailto:${lead.email}`} className="text-sm font-medium hover:underline">
                      {lead.email}
                    </a>
                  </div>
                </div>
                {lead.phone && (
                  <div className="flex items-center gap-3">
                    <Phone className="h-4 w-4 text-muted-foreground" />
                    <div>
                      <p className="text-xs text-muted-foreground">Phone</p>
                      <a href={`tel:${lead.phone}`} className="text-sm font-medium hover:underline">
                        {lead.phone}
                      </a>
                    </div>
                  </div>
                )}
                {lead.website && (
                  <div className="flex items-center gap-3">
                    <Globe className="h-4 w-4 text-muted-foreground" />
                    <div>
                      <p className="text-xs text-muted-foreground">Website</p>
                      <a href={lead.website} target="_blank" rel="noopener noreferrer" className="text-sm font-medium hover:underline">
                        {lead.website}
                      </a>
                    </div>
                  </div>
                )}
                {(lead.city || lead.country) && (
                  <div className="flex items-center gap-3">
                    <MapPin className="h-4 w-4 text-muted-foreground" />
                    <div>
                      <p className="text-xs text-muted-foreground">Location</p>
                      <p className="text-sm font-medium">
                        {[lead.city, lead.state, lead.country].filter(Boolean).join(', ')}
                      </p>
                    </div>
                  </div>
                )}
                <div className="flex items-center gap-3">
                  <LinkIcon className="h-4 w-4 text-muted-foreground" />
                  <div>
                    <p className="text-xs text-muted-foreground">Source</p>
                    <p className="text-sm font-medium">
                      {typeof lead.source === 'object' ? lead.source?.type || 'Unknown' : lead.source || lead.sourceType || 'Unknown'}
                    </p>
                    {(lead.sourceDetail || (typeof lead.source === 'object' && lead.source?.detail)) && (
                      <p className="text-xs text-muted-foreground">
                        {lead.sourceDetail || lead.source?.detail}
                      </p>
                    )}
                  </div>
                </div>
                <div className="flex items-center gap-3">
                  <Calendar className="h-4 w-4 text-muted-foreground" />
                  <div>
                    <p className="text-xs text-muted-foreground">Created</p>
                    <p className="text-sm font-medium">{new Date(lead.createdAt).toLocaleDateString()}</p>
                  </div>
                </div>
              </div>
            </CardContent>
          </Card>

          {/* Tags */}
          <Card>
            <CardHeader>
              <CardTitle className="flex items-center gap-2">
                <Tag className="h-5 w-5" />
                Tags
              </CardTitle>
            </CardHeader>
            <CardContent>
              <div className="flex flex-wrap gap-2 mb-4">
                {lead.tags.map((tag) => (
                  <Badge key={tag} variant="secondary" className="gap-1">
                    {tag}
                    <button onClick={() => handleRemoveTag(tag)}>
                      <X className="h-3 w-3" />
                    </button>
                  </Badge>
                ))}
                {lead.tags.length === 0 && (
                  <p className="text-sm text-muted-foreground">No tags yet</p>
                )}
              </div>
              <div className="flex gap-2">
                <input
                  type="text"
                  value={tagInput}
                  onChange={(e) => setTagInput(e.target.value)}
                  placeholder="Add tag..."
                  className="flex h-9 w-full rounded-md border border-input bg-background px-3 py-1 text-sm"
                  onKeyDown={(e) => e.key === 'Enter' && handleAddTag()}
                />
                <Button size="sm" onClick={handleAddTag}>
                  <Plus className="h-4 w-4" />
                </Button>
              </div>
            </CardContent>
          </Card>

          {/* Activity/Notes Tabs */}
          <Tabs defaultValue="activity">
            <TabsList>
              <TabsTrigger value="activity" className="gap-2">
                <Activity className="h-4 w-4" />
                Activity
              </TabsTrigger>
              <TabsTrigger value="notes" className="gap-2">
                <FileText className="h-4 w-4" />
                Notes
              </TabsTrigger>
            </TabsList>

            <TabsContent value="activity" className="mt-4">
              <Card>
                <CardContent className="pt-6">
                  {isLoadingActivities ? (
                    <div className="space-y-4">
                      {Array.from({ length: 3 }).map((_, i) => (
                        <Skeleton key={i} className="h-16" />
                      ))}
                    </div>
                  ) : activities.length === 0 ? (
                    <p className="text-center text-muted-foreground py-8">No activity yet</p>
                  ) : (
                    <div className="relative">
                      <div className="absolute left-4 top-0 bottom-0 w-px bg-border" />
                      <div className="space-y-6">
                        {activities.map((activity) => (
                          <div key={activity.id} className="relative pl-10">
                            <div className="absolute left-2 w-5 h-5 rounded-full bg-primary/10 flex items-center justify-center">
                              <div className="w-2 h-2 rounded-full bg-primary" />
                            </div>
                            <div className="bg-muted/50 rounded-lg p-3">
                              <div className="flex items-center justify-between mb-1">
                                <p className="font-medium text-sm">{activity.activityType}</p>
                                <span className="text-xs text-muted-foreground">
                                  {formatDistanceToNow(new Date(activity.createdAt))}
                                </span>
                              </div>
                              {activity.pageUrl && (
                                <p className="text-xs text-muted-foreground truncate">{activity.pageUrl}</p>
                              )}
                            </div>
                          </div>
                        ))}
                      </div>
                    </div>
                  )}
                </CardContent>
              </Card>
            </TabsContent>

            <TabsContent value="notes" className="mt-4">
              <Card>
                <CardContent className="pt-6">
                  <div className="space-y-4 mb-4">
                    <Textarea
                      value={noteInput}
                      onChange={(e) => setNoteInput(e.target.value)}
                      placeholder="Add a note..."
                      rows={3}
                    />
                    <Button onClick={handleAddNote} disabled={!noteInput} className="gap-2">
                      <Plus className="h-4 w-4" />
                      Add Note
                    </Button>
                  </div>
                  {isLoadingNotes ? (
                    <div className="space-y-4">
                      {Array.from({ length: 2 }).map((_, i) => (
                        <Skeleton key={i} className="h-20" />
                      ))}
                    </div>
                  ) : notes.length === 0 ? (
                    <p className="text-center text-muted-foreground py-8">No notes yet</p>
                  ) : (
                    <div className="space-y-4">
                      {notes.map((note) => (
                        <div key={note.id} className="bg-muted/50 rounded-lg p-4">
                          <p className="text-sm whitespace-pre-wrap">{note.content}</p>
                          <div className="flex items-center gap-2 mt-2 text-xs text-muted-foreground">
                            {note.createdByName && <span>{note.createdByName}</span>}
                            <span>{formatDistanceToNow(new Date(note.createdAt))}</span>
                          </div>
                        </div>
                      ))}
                    </div>
                  )}
                </CardContent>
              </Card>
            </TabsContent>
          </Tabs>
        </motion.div>

        {/* Right Column - Score & Actions */}
        <motion.div
          initial={{ opacity: 0, x: 10 }}
          animate={{ opacity: 1, x: 0 }}
          transition={{ delay: 0.1 }}
          className="space-y-6"
        >
          {/* Score Card */}
          <Card>
            <CardHeader>
              <CardTitle className="flex items-center gap-2">
                <Target className="h-5 w-5" />
                Lead Score
              </CardTitle>
            </CardHeader>
            <CardContent className="flex flex-col items-center">
              <ScoreGauge score={lead.score || 0} temperature={temperature} />
              <Badge className={cn('mt-4', temperatureConfig[temperature].color)}>
                {temperature} Lead
              </Badge>
            </CardContent>
          </Card>

          {/* Score Breakdown */}
          <Card>
            <CardHeader>
              <CardTitle className="text-sm">Score Breakdown</CardTitle>
            </CardHeader>
            <CardContent>
              {isLoadingScore ? (
                <div className="space-y-3">
                  {Array.from({ length: 3 }).map((_, i) => (
                    <Skeleton key={i} className="h-10" />
                  ))}
                </div>
              ) : !scoreBreakdown?.breakdown?.length ? (
                <p className="text-sm text-muted-foreground text-center py-4">No scoring rules applied</p>
              ) : (
                <div className="space-y-3">
                  {scoreBreakdown?.breakdown?.map((item) => (
                    <div key={item.ruleId} className="flex items-center justify-between">
                      <div>
                        <p className="text-sm font-medium">{item.ruleName}</p>
                        <p className="text-xs text-muted-foreground">{categoryLabels[item.category]}</p>
                      </div>
                      <Badge variant={item.points > 0 ? 'default' : 'secondary'}>
                        {item.points > 0 ? '+' : ''}{item.points}
                      </Badge>
                    </div>
                  ))}
                </div>
              )}
            </CardContent>
          </Card>

          {/* Nurture Status */}
          <Card>
            <CardHeader>
              <CardTitle className="flex items-center gap-2">
                <Send className="h-5 w-5" />
                Nurturing
              </CardTitle>
            </CardHeader>
            <CardContent>
              {lead.nurtureStatus === 'ACTIVE' ? (
                <div className="space-y-3">
                  <div className="flex items-center justify-between">
                    <span className="text-sm">Status</span>
                    <Badge variant="default">Active</Badge>
                  </div>
                  {lead.nurtureStep && (
                    <div className="flex items-center justify-between">
                      <span className="text-sm">Current Step</span>
                      <span className="font-medium">{lead.nurtureStep}</span>
                    </div>
                  )}
                  {lead.nurtureNextStepAt && (
                    <div className="flex items-center justify-between">
                      <span className="text-sm">Next Step</span>
                      <span className="text-xs text-muted-foreground">
                        {formatDistanceToNow(new Date(lead.nurtureNextStepAt))}
                      </span>
                    </div>
                  )}
                </div>
              ) : (
                <div className="space-y-3">
                  <p className="text-sm text-muted-foreground">Not enrolled in any sequence</p>
                  <Select value={selectedSequence} onValueChange={setSelectedSequence}>
                    <SelectTrigger>
                      <SelectValue placeholder="Select sequence" />
                    </SelectTrigger>
                    <SelectContent>
                      {activeSequences?.map((seq) => (
                        <SelectItem key={seq.id} value={seq.id}>
                          {seq.name}
                        </SelectItem>
                      ))}
                    </SelectContent>
                  </Select>
                  <Button
                    className="w-full"
                    disabled={!selectedSequence}
                    onClick={handleEnrollInSequence}
                  >
                    Enroll in Sequence
                  </Button>
                </div>
              )}
            </CardContent>
          </Card>

          {/* Quick Actions */}
          <Card>
            <CardHeader>
              <CardTitle className="text-sm">Quick Actions</CardTitle>
            </CardHeader>
            <CardContent className="space-y-2">
              <Button variant="outline" className="w-full justify-start gap-2">
                <Mail className="h-4 w-4" />
                Send Email
              </Button>
              <Button variant="outline" className="w-full justify-start gap-2">
                <Phone className="h-4 w-4" />
                Log Call
              </Button>
              <Button variant="outline" className="w-full justify-start gap-2">
                <Clock className="h-4 w-4" />
                Schedule Follow-up
              </Button>
            </CardContent>
          </Card>
        </motion.div>
      </div>

      {/* Delete Dialog */}
      <AlertDialog open={showDeleteDialog} onOpenChange={setShowDeleteDialog}>
        <AlertDialogContent>
          <AlertDialogHeader>
            <AlertDialogTitle>Delete Lead</AlertDialogTitle>
            <AlertDialogDescription>
              Are you sure you want to delete this lead? This action cannot be undone.
              All associated activities, notes, and enrollment data will be permanently removed.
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
