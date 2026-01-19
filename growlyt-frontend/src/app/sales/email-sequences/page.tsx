'use client';

import { useState } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle, CardFooter } from '@/components/ui/card';
import { PageLayout } from '@/components/layouts/page-layout';
import { Badge } from '@/components/ui/badge';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Skeleton } from '@/components/ui/skeleton';
import { Progress } from '@/components/ui/progress';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { Textarea } from '@/components/ui/textarea';
import { Switch } from '@/components/ui/switch';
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
  DropdownMenuLabel,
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
import {
  Mail,
  Plus,
  Search,
  MoreVertical,
  Send,
  Clock,
  Users,
  Target,
  TrendingUp,
  CheckCircle,
  XCircle,
  Eye,
  MousePointerClick,
  Reply,
  AlertTriangle,
  Sparkles,
  Edit,
  Trash2,
  Copy,
  Play,
  Pause,
  RefreshCw,
  ArrowRight,
  Zap,
  MailPlus,
  FileText,
  Calendar,
  ChevronDown,
  ChevronRight,
} from 'lucide-react';
import { useRouter, useSearchParams } from 'next/navigation';
import {
  useEmailSequences,
  useCreateEmailSequence,
  useUpdateEmailSequence,
  useDeleteEmailSequence,
  useSendEmail,
  useGenerateEmail,
  useEnrollInSequence,
  useHotLeads,
} from '@/hooks/useSales';
import type { EmailSequence } from '@/types/sales';

export default function EmailSequencesPage() {
  const router = useRouter();
  const searchParams = useSearchParams();
  const preSelectedLeadId = searchParams.get('leadId');

  const [searchQuery, setSearchQuery] = useState('');
  const [showCreateDialog, setShowCreateDialog] = useState(false);
  const [showSendDialog, setShowSendDialog] = useState(false);
  const [showGenerateDialog, setShowGenerateDialog] = useState(false);
  const [showEnrollDialog, setShowEnrollDialog] = useState(false);
  const [selectedSequence, setSelectedSequence] = useState<EmailSequence | null>(null);
  const [expandedSequence, setExpandedSequence] = useState<number | null>(null);

  // Queries
  const { data: sequencesResponse, isLoading: sequencesLoading, refetch: refetchSequences } = useEmailSequences();
  const { data: hotLeads } = useHotLeads(50);

  // Mutations
  const createSequence = useCreateEmailSequence();
  const updateSequence = useUpdateEmailSequence();
  const deleteSequence = useDeleteEmailSequence();
  const sendEmail = useSendEmail();
  const generateEmail = useGenerateEmail();
  const enrollInSequence = useEnrollInSequence();

  const sequences = sequencesResponse?.content || [];

  // Form states
  const [newSequence, setNewSequence] = useState({
    name: '',
    description: '',
    steps: [
      { stepNumber: 1, subject: '', body: '', delayDays: 0, delayHours: 0 },
    ],
    active: true,
  });

  const [emailForm, setEmailForm] = useState({
    leadId: preSelectedLeadId ? parseInt(preSelectedLeadId) : undefined,
    subject: '',
    body: '',
    fromName: '',
    fromEmail: '',
  });

  const [generateForm, setGenerateForm] = useState({
    leadId: undefined as number | undefined,
    purpose: 'INITIAL_OUTREACH',
    tone: 'PROFESSIONAL',
    includeCalendarLink: false,
    customInstructions: '',
  });

  const [enrollForm, setEnrollForm] = useState({
    sequenceId: undefined as number | undefined,
    leadId: preSelectedLeadId ? parseInt(preSelectedLeadId) : undefined,
  });

  const handleCreateSequence = async () => {
    if (!newSequence.name || newSequence.steps.length === 0) return;

    await createSequence.mutateAsync({
      name: newSequence.name,
      description: newSequence.description,
      steps: newSequence.steps,
      active: newSequence.active,
    });
    setShowCreateDialog(false);
    setNewSequence({
      name: '',
      description: '',
      steps: [{ stepNumber: 1, subject: '', body: '', delayDays: 0, delayHours: 0 }],
      active: true,
    });
  };

  const handleSendEmail = async () => {
    if (!emailForm.leadId || !emailForm.subject || !emailForm.body) return;

    await sendEmail.mutateAsync(emailForm);
    setShowSendDialog(false);
    setEmailForm({
      leadId: undefined,
      subject: '',
      body: '',
      fromName: '',
      fromEmail: '',
    });
  };

  const handleGenerateEmail = async () => {
    if (!generateForm.leadId) return;

    const result = await generateEmail.mutateAsync(generateForm);
    if (result) {
      setEmailForm({
        ...emailForm,
        leadId: generateForm.leadId,
        subject: result.subject,
        body: result.body,
      });
      setShowGenerateDialog(false);
      setShowSendDialog(true);
    }
  };

  const handleEnroll = async () => {
    if (!enrollForm.sequenceId || !enrollForm.leadId) return;

    await enrollInSequence.mutateAsync({
      sequenceId: enrollForm.sequenceId,
      leadId: enrollForm.leadId,
    });
    setShowEnrollDialog(false);
    setEnrollForm({ sequenceId: undefined, leadId: undefined });
  };

  const addStep = () => {
    setNewSequence({
      ...newSequence,
      steps: [
        ...newSequence.steps,
        {
          stepNumber: newSequence.steps.length + 1,
          subject: '',
          body: '',
          delayDays: newSequence.steps.length > 0 ? 2 : 0,
          delayHours: 0,
        },
      ],
    });
  };

  const removeStep = (index: number) => {
    const updatedSteps = newSequence.steps.filter((_, i) => i !== index);
    setNewSequence({
      ...newSequence,
      steps: updatedSteps.map((step, i) => ({ ...step, stepNumber: i + 1 })),
    });
  };

  const updateStep = (index: number, field: string, value: string | number) => {
    const updatedSteps = [...newSequence.steps];
    updatedSteps[index] = { ...updatedSteps[index], [field]: value };
    setNewSequence({ ...newSequence, steps: updatedSteps });
  };

  const SequenceCard = ({ sequence }: { sequence: EmailSequence }) => {
    const isExpanded = expandedSequence === sequence.id;
    const metrics = sequence.performanceMetrics;

    return (
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        exit={{ opacity: 0, y: -10 }}
        layout
      >
        <Card className="hover:shadow-md transition-all">
          <CardContent className="p-5">
            <div className="flex items-start gap-4">
              {/* Icon */}
              <div className="h-12 w-12 rounded-xl bg-gradient-to-br from-orange-500 to-amber-500 flex items-center justify-center shrink-0 shadow-lg shadow-orange-500/20">
                <Mail className="h-6 w-6 text-white" />
              </div>

              {/* Main Info */}
              <div className="flex-1 min-w-0">
                <div className="flex items-center gap-2 mb-1">
                  <h4 className="font-semibold text-lg truncate">{sequence.name}</h4>
                  {sequence.active ? (
                    <Badge className="bg-green-100 text-green-700 dark:bg-green-900/30 dark:text-green-400 border-0">
                      Active
                    </Badge>
                  ) : (
                    <Badge variant="outline">Paused</Badge>
                  )}
                </div>
                {sequence.description && (
                  <p className="text-sm text-muted-foreground mb-2 line-clamp-1">
                    {sequence.description}
                  </p>
                )}
                <div className="flex flex-wrap items-center gap-x-4 gap-y-1 text-sm text-muted-foreground">
                  <span className="flex items-center gap-1.5">
                    <FileText className="h-3.5 w-3.5" />
                    {sequence.steps?.length || 0} steps
                  </span>
                  <span className="flex items-center gap-1.5">
                    <Users className="h-3.5 w-3.5" />
                    {metrics?.totalEnrolled || 0} enrolled
                  </span>
                  <span className="flex items-center gap-1.5">
                    <Send className="h-3.5 w-3.5" />
                    {metrics?.totalSent || 0} sent
                  </span>
                </div>
              </div>

              {/* Metrics */}
              {metrics && (
                <div className="flex items-center gap-4 shrink-0">
                  <div className="text-center">
                    <div className="flex items-center gap-1">
                      <Eye className="h-3.5 w-3.5 text-blue-500" />
                      <p className="font-semibold">{(metrics.openRate * 100).toFixed(0)}%</p>
                    </div>
                    <p className="text-[10px] text-muted-foreground">Open</p>
                  </div>
                  <div className="text-center">
                    <div className="flex items-center gap-1">
                      <MousePointerClick className="h-3.5 w-3.5 text-green-500" />
                      <p className="font-semibold">{(metrics.clickRate * 100).toFixed(0)}%</p>
                    </div>
                    <p className="text-[10px] text-muted-foreground">Click</p>
                  </div>
                  <div className="text-center">
                    <div className="flex items-center gap-1">
                      <Reply className="h-3.5 w-3.5 text-purple-500" />
                      <p className="font-semibold">{(metrics.replyRate * 100).toFixed(0)}%</p>
                    </div>
                    <p className="text-[10px] text-muted-foreground">Reply</p>
                  </div>
                </div>
              )}

              {/* Actions */}
              <div className="flex items-center gap-1 shrink-0">
                <Button
                  variant="ghost"
                  size="icon"
                  className="h-8 w-8"
                  onClick={() => setExpandedSequence(isExpanded ? null : sequence.id)}
                >
                  {isExpanded ? (
                    <ChevronDown className="h-4 w-4" />
                  ) : (
                    <ChevronRight className="h-4 w-4" />
                  )}
                </Button>
                <Button
                  variant="ghost"
                  size="icon"
                  className="h-8 w-8"
                  onClick={() => {
                    setSelectedSequence(sequence);
                    setEnrollForm({ ...enrollForm, sequenceId: sequence.id });
                    setShowEnrollDialog(true);
                  }}
                >
                  <MailPlus className="h-4 w-4" />
                </Button>
                <DropdownMenu>
                  <DropdownMenuTrigger asChild>
                    <Button variant="ghost" size="icon" className="h-8 w-8">
                      <MoreVertical className="h-4 w-4" />
                    </Button>
                  </DropdownMenuTrigger>
                  <DropdownMenuContent align="end">
                    <DropdownMenuLabel>Actions</DropdownMenuLabel>
                    <DropdownMenuSeparator />
                    <DropdownMenuItem onClick={() => {
                      setSelectedSequence(sequence);
                      setEnrollForm({ ...enrollForm, sequenceId: sequence.id });
                      setShowEnrollDialog(true);
                    }}>
                      <MailPlus className="h-4 w-4 mr-2" />
                      Enroll Lead
                    </DropdownMenuItem>
                    <DropdownMenuItem>
                      <Edit className="h-4 w-4 mr-2" />
                      Edit Sequence
                    </DropdownMenuItem>
                    <DropdownMenuItem>
                      <Copy className="h-4 w-4 mr-2" />
                      Duplicate
                    </DropdownMenuItem>
                    <DropdownMenuItem onClick={() => {
                      updateSequence.mutate({
                        id: sequence.id,
                        data: {
                          name: sequence.name,
                          description: sequence.description,
                          purpose: sequence.purpose,
                          steps: sequence.steps as unknown as Array<Record<string, unknown>>,
                          settings: sequence.settings,
                          personalization: sequence.personalization,
                          active: !sequence.active,
                        },
                      });
                    }}>
                      {sequence.active ? (
                        <>
                          <Pause className="h-4 w-4 mr-2" />
                          Pause
                        </>
                      ) : (
                        <>
                          <Play className="h-4 w-4 mr-2" />
                          Activate
                        </>
                      )}
                    </DropdownMenuItem>
                    <DropdownMenuSeparator />
                    <DropdownMenuItem
                      className="text-red-600"
                      onClick={() => deleteSequence.mutate(sequence.id)}
                    >
                      <Trash2 className="h-4 w-4 mr-2" />
                      Delete
                    </DropdownMenuItem>
                  </DropdownMenuContent>
                </DropdownMenu>
              </div>
            </div>

            {/* Expanded Steps View */}
            <AnimatePresence>
              {isExpanded && sequence.steps && (
                <motion.div
                  initial={{ opacity: 0, height: 0 }}
                  animate={{ opacity: 1, height: 'auto' }}
                  exit={{ opacity: 0, height: 0 }}
                  className="mt-4 pt-4 border-t"
                >
                  <h5 className="text-sm font-medium mb-3">Sequence Steps</h5>
                  <div className="space-y-3">
                    {sequence.steps.map((step, index) => (
                      <div
                        key={step.stepNumber}
                        className="flex items-start gap-3 p-3 rounded-lg bg-muted/50"
                      >
                        <div className="h-8 w-8 rounded-full bg-orange-100 dark:bg-orange-900/30 flex items-center justify-center text-sm font-medium text-orange-600 dark:text-orange-400 shrink-0">
                          {step.stepNumber}
                        </div>
                        <div className="flex-1 min-w-0">
                          <div className="flex items-center gap-2 mb-1">
                            <p className="font-medium truncate">{step.subject || 'No subject'}</p>
                            {index > 0 && (
                              <Badge variant="outline" className="text-xs">
                                <Clock className="h-3 w-3 mr-1" />
                                {step.delayDays}d {step.delayHours}h delay
                              </Badge>
                            )}
                          </div>
                          <p className="text-sm text-muted-foreground line-clamp-2">
                            {step.body || 'No content'}
                          </p>
                        </div>
                      </div>
                    ))}
                  </div>
                </motion.div>
              )}
            </AnimatePresence>
          </CardContent>
        </Card>
      </motion.div>
    );
  };

  return (
    <PageLayout
      title="Email Sequences"
      description="Create and manage automated multi-touch email campaigns"
      actions={
        <div className="flex items-center gap-2">
          <Button variant="outline" onClick={() => setShowGenerateDialog(true)}>
            <Sparkles className="h-4 w-4 mr-2" />
            AI Generate
          </Button>
          <Button variant="outline" onClick={() => setShowSendDialog(true)}>
            <Send className="h-4 w-4 mr-2" />
            Send Email
          </Button>
          <Button
            onClick={() => setShowCreateDialog(true)}
            className="gap-2 bg-gradient-to-r from-orange-500 to-amber-500 hover:from-orange-600 hover:to-amber-600"
          >
            <Plus className="h-4 w-4" />
            Create Sequence
          </Button>
        </div>
      }
    >
      {/* Stats Row */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        className="grid gap-4 md:grid-cols-5"
      >
        <Card>
          <CardContent className="p-4 flex items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-orange-100 dark:bg-orange-900/30">
              <Mail className="h-5 w-5 text-orange-600 dark:text-orange-400" />
            </div>
            <div>
              <p className="text-2xl font-bold">{sequences.length}</p>
              <p className="text-sm text-muted-foreground">Sequences</p>
            </div>
          </CardContent>
        </Card>
        <Card>
          <CardContent className="p-4 flex items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-green-100 dark:bg-green-900/30">
              <CheckCircle className="h-5 w-5 text-green-600 dark:text-green-400" />
            </div>
            <div>
              <p className="text-2xl font-bold">{sequences.filter((s) => s.active).length}</p>
              <p className="text-sm text-muted-foreground">Active</p>
            </div>
          </CardContent>
        </Card>
        <Card>
          <CardContent className="p-4 flex items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-blue-100 dark:bg-blue-900/30">
              <Eye className="h-5 w-5 text-blue-600 dark:text-blue-400" />
            </div>
            <div>
              <p className="text-2xl font-bold">
                {sequences.length > 0
                  ? (
                      sequences.reduce((sum, s) => sum + (s.performanceMetrics?.openRate || 0), 0) /
                      sequences.length *
                      100
                    ).toFixed(0)
                  : 0}%
              </p>
              <p className="text-sm text-muted-foreground">Avg Open Rate</p>
            </div>
          </CardContent>
        </Card>
        <Card>
          <CardContent className="p-4 flex items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-purple-100 dark:bg-purple-900/30">
              <Reply className="h-5 w-5 text-purple-600 dark:text-purple-400" />
            </div>
            <div>
              <p className="text-2xl font-bold">
                {sequences.length > 0
                  ? (
                      sequences.reduce((sum, s) => sum + (s.performanceMetrics?.replyRate || 0), 0) /
                      sequences.length *
                      100
                    ).toFixed(0)
                  : 0}%
              </p>
              <p className="text-sm text-muted-foreground">Avg Reply Rate</p>
            </div>
          </CardContent>
        </Card>
        <Card>
          <CardContent className="p-4 flex items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-amber-100 dark:bg-amber-900/30">
              <Users className="h-5 w-5 text-amber-600 dark:text-amber-400" />
            </div>
            <div>
              <p className="text-2xl font-bold">
                {sequences.reduce((sum, s) => sum + (s.performanceMetrics?.totalEnrolled || 0), 0)}
              </p>
              <p className="text-sm text-muted-foreground">Total Enrolled</p>
            </div>
          </CardContent>
        </Card>
      </motion.div>

      {/* Sequences List */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.1 }}
      >
        <Card>
          <CardHeader className="pb-3">
            <div className="flex flex-col gap-4 md:flex-row md:items-center md:justify-between">
              <CardTitle>Email Sequences</CardTitle>
              <div className="flex items-center gap-2">
                <div className="relative flex-1 md:w-64">
                  <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
                  <Input
                    placeholder="Search sequences..."
                    value={searchQuery}
                    onChange={(e) => setSearchQuery(e.target.value)}
                    className="pl-9"
                  />
                </div>
                <Button variant="outline" size="icon" onClick={() => refetchSequences()}>
                  <RefreshCw className="h-4 w-4" />
                </Button>
              </div>
            </div>
          </CardHeader>
          <CardContent>
            {sequencesLoading ? (
              <div className="space-y-4">
                {Array.from({ length: 3 }).map((_, i) => (
                  <Card key={i}>
                    <CardContent className="p-5 flex items-center gap-4">
                      <Skeleton className="h-12 w-12 rounded-xl" />
                      <div className="flex-1 space-y-2">
                        <Skeleton className="h-5 w-48" />
                        <Skeleton className="h-4 w-64" />
                      </div>
                      <Skeleton className="h-8 w-24" />
                    </CardContent>
                  </Card>
                ))}
              </div>
            ) : (
              <AnimatePresence mode="popLayout">
                {sequences.length > 0 ? (
                  <div className="space-y-3">
                    {sequences
                      .filter((seq) =>
                        searchQuery
                          ? seq.name.toLowerCase().includes(searchQuery.toLowerCase()) ||
                            seq.description?.toLowerCase().includes(searchQuery.toLowerCase())
                          : true
                      )
                      .map((sequence) => (
                        <SequenceCard key={sequence.id} sequence={sequence} />
                      ))}
                  </div>
                ) : (
                  <div className="text-center py-12">
                    <Mail className="h-12 w-12 text-muted-foreground mx-auto mb-3" />
                    <p className="text-muted-foreground mb-4">No email sequences yet</p>
                    <Button onClick={() => setShowCreateDialog(true)}>
                      <Plus className="h-4 w-4 mr-2" />
                      Create Your First Sequence
                    </Button>
                  </div>
                )}
              </AnimatePresence>
            )}
          </CardContent>
        </Card>
      </motion.div>

      {/* Create Sequence Dialog */}
      <Dialog open={showCreateDialog} onOpenChange={setShowCreateDialog}>
        <DialogContent className="sm:max-w-[700px] max-h-[90vh] overflow-y-auto">
          <DialogHeader>
            <DialogTitle>Create Email Sequence</DialogTitle>
            <DialogDescription>
              Build an automated multi-step email campaign.
            </DialogDescription>
          </DialogHeader>
          <div className="space-y-4 py-4">
            <div className="grid grid-cols-2 gap-4">
              <div className="space-y-2">
                <Label htmlFor="name">Sequence Name *</Label>
                <Input
                  id="name"
                  value={newSequence.name}
                  onChange={(e) => setNewSequence({ ...newSequence, name: e.target.value })}
                  placeholder="Welcome Sequence"
                />
              </div>
              <div className="space-y-2">
                <Label>Status</Label>
                <div className="flex items-center gap-2 h-9">
                  <Switch
                    checked={newSequence.active}
                    onCheckedChange={(checked) => setNewSequence({ ...newSequence, active: checked })}
                  />
                  <span className="text-sm">{newSequence.active ? 'Active' : 'Paused'}</span>
                </div>
              </div>
            </div>
            <div className="space-y-2">
              <Label htmlFor="description">Description</Label>
              <Textarea
                id="description"
                value={newSequence.description}
                onChange={(e) => setNewSequence({ ...newSequence, description: e.target.value })}
                placeholder="Describe what this sequence does..."
                rows={2}
              />
            </div>

            <div className="space-y-3">
              <div className="flex items-center justify-between">
                <Label>Email Steps</Label>
                <Button variant="outline" size="sm" onClick={addStep}>
                  <Plus className="h-4 w-4 mr-1" />
                  Add Step
                </Button>
              </div>
              {newSequence.steps.map((step, index) => (
                <Card key={index}>
                  <CardContent className="p-4 space-y-3">
                    <div className="flex items-center justify-between">
                      <div className="flex items-center gap-2">
                        <div className="h-6 w-6 rounded-full bg-orange-100 dark:bg-orange-900/30 flex items-center justify-center text-xs font-medium text-orange-600">
                          {step.stepNumber}
                        </div>
                        <span className="font-medium text-sm">Step {step.stepNumber}</span>
                      </div>
                      {index > 0 && (
                        <div className="flex items-center gap-2">
                          <Label className="text-xs">Delay:</Label>
                          <Input
                            type="number"
                            value={step.delayDays}
                            onChange={(e) => updateStep(index, 'delayDays', parseInt(e.target.value) || 0)}
                            className="w-16 h-7 text-xs"
                            min={0}
                          />
                          <span className="text-xs">days</span>
                          <Input
                            type="number"
                            value={step.delayHours}
                            onChange={(e) => updateStep(index, 'delayHours', parseInt(e.target.value) || 0)}
                            className="w-16 h-7 text-xs"
                            min={0}
                            max={23}
                          />
                          <span className="text-xs">hours</span>
                        </div>
                      )}
                      {newSequence.steps.length > 1 && (
                        <Button
                          variant="ghost"
                          size="icon"
                          className="h-6 w-6"
                          onClick={() => removeStep(index)}
                        >
                          <Trash2 className="h-3.5 w-3.5 text-red-500" />
                        </Button>
                      )}
                    </div>
                    <div className="space-y-2">
                      <Input
                        value={step.subject}
                        onChange={(e) => updateStep(index, 'subject', e.target.value)}
                        placeholder="Email subject..."
                      />
                      <Textarea
                        value={step.body}
                        onChange={(e) => updateStep(index, 'body', e.target.value)}
                        placeholder="Email body... Use {{firstName}}, {{company}} for personalization"
                        rows={3}
                      />
                    </div>
                  </CardContent>
                </Card>
              ))}
            </div>
          </div>
          <DialogFooter>
            <Button variant="outline" onClick={() => setShowCreateDialog(false)}>
              Cancel
            </Button>
            <Button
              onClick={handleCreateSequence}
              disabled={!newSequence.name || newSequence.steps.length === 0 || createSequence.isPending}
              className="bg-gradient-to-r from-orange-500 to-amber-500 hover:from-orange-600 hover:to-amber-600"
            >
              <Plus className="h-4 w-4 mr-2" />
              Create Sequence
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>

      {/* Send Email Dialog */}
      <Dialog open={showSendDialog} onOpenChange={setShowSendDialog}>
        <DialogContent className="sm:max-w-[600px]">
          <DialogHeader>
            <DialogTitle>Send Email</DialogTitle>
            <DialogDescription>
              Send a one-off email to a lead.
            </DialogDescription>
          </DialogHeader>
          <div className="space-y-4 py-4">
            <div className="space-y-2">
              <Label>Lead *</Label>
              <Select
                value={emailForm.leadId?.toString() || ''}
                onValueChange={(value) => setEmailForm({ ...emailForm, leadId: parseInt(value) })}
              >
                <SelectTrigger>
                  <SelectValue placeholder="Select a lead..." />
                </SelectTrigger>
                <SelectContent>
                  {hotLeads?.map((lead) => (
                    <SelectItem key={lead.id} value={lead.id.toString()}>
                      {lead.firstName} {lead.lastName} ({lead.email})
                    </SelectItem>
                  ))}
                </SelectContent>
              </Select>
            </div>
            <div className="space-y-2">
              <Label htmlFor="subject">Subject *</Label>
              <Input
                id="subject"
                value={emailForm.subject}
                onChange={(e) => setEmailForm({ ...emailForm, subject: e.target.value })}
                placeholder="Email subject..."
              />
            </div>
            <div className="space-y-2">
              <Label htmlFor="body">Body *</Label>
              <Textarea
                id="body"
                value={emailForm.body}
                onChange={(e) => setEmailForm({ ...emailForm, body: e.target.value })}
                placeholder="Email body..."
                rows={8}
              />
            </div>
          </div>
          <DialogFooter>
            <Button variant="outline" onClick={() => setShowSendDialog(false)}>
              Cancel
            </Button>
            <Button
              onClick={handleSendEmail}
              disabled={!emailForm.leadId || !emailForm.subject || !emailForm.body || sendEmail.isPending}
              className="bg-gradient-to-r from-blue-500 to-cyan-500 hover:from-blue-600 hover:to-cyan-600"
            >
              <Send className="h-4 w-4 mr-2" />
              Send Email
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>

      {/* Generate Email Dialog */}
      <Dialog open={showGenerateDialog} onOpenChange={setShowGenerateDialog}>
        <DialogContent className="sm:max-w-[500px]">
          <DialogHeader>
            <DialogTitle className="flex items-center gap-2">
              <Sparkles className="h-5 w-5" />
              AI Generate Email
            </DialogTitle>
            <DialogDescription>
              Let AI create a personalized email for your lead.
            </DialogDescription>
          </DialogHeader>
          <div className="space-y-4 py-4">
            <div className="space-y-2">
              <Label>Lead *</Label>
              <Select
                value={generateForm.leadId?.toString() || ''}
                onValueChange={(value) => setGenerateForm({ ...generateForm, leadId: parseInt(value) })}
              >
                <SelectTrigger>
                  <SelectValue placeholder="Select a lead..." />
                </SelectTrigger>
                <SelectContent>
                  {hotLeads?.map((lead) => (
                    <SelectItem key={lead.id} value={lead.id.toString()}>
                      {lead.firstName} {lead.lastName} ({lead.company || lead.email})
                    </SelectItem>
                  ))}
                </SelectContent>
              </Select>
            </div>
            <div className="space-y-2">
              <Label>Purpose</Label>
              <Select
                value={generateForm.purpose}
                onValueChange={(value) => setGenerateForm({ ...generateForm, purpose: value })}
              >
                <SelectTrigger>
                  <SelectValue />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value="INITIAL_OUTREACH">Initial Outreach</SelectItem>
                  <SelectItem value="FOLLOW_UP">Follow Up</SelectItem>
                  <SelectItem value="MEETING_REQUEST">Meeting Request</SelectItem>
                  <SelectItem value="VALUE_PROPOSITION">Value Proposition</SelectItem>
                  <SelectItem value="RE_ENGAGEMENT">Re-engagement</SelectItem>
                </SelectContent>
              </Select>
            </div>
            <div className="space-y-2">
              <Label>Tone</Label>
              <Select
                value={generateForm.tone}
                onValueChange={(value) => setGenerateForm({ ...generateForm, tone: value })}
              >
                <SelectTrigger>
                  <SelectValue />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value="PROFESSIONAL">Professional</SelectItem>
                  <SelectItem value="FRIENDLY">Friendly</SelectItem>
                  <SelectItem value="CASUAL">Casual</SelectItem>
                  <SelectItem value="URGENT">Urgent</SelectItem>
                </SelectContent>
              </Select>
            </div>
            <div className="flex items-center justify-between">
              <div className="space-y-0.5">
                <Label>Include Calendar Link</Label>
                <p className="text-xs text-muted-foreground">Add meeting scheduling link</p>
              </div>
              <Switch
                checked={generateForm.includeCalendarLink}
                onCheckedChange={(checked) =>
                  setGenerateForm({ ...generateForm, includeCalendarLink: checked })
                }
              />
            </div>
            <div className="space-y-2">
              <Label>Custom Instructions</Label>
              <Textarea
                value={generateForm.customInstructions}
                onChange={(e) => setGenerateForm({ ...generateForm, customInstructions: e.target.value })}
                placeholder="Any specific points to include..."
                rows={3}
              />
            </div>
          </div>
          <DialogFooter>
            <Button variant="outline" onClick={() => setShowGenerateDialog(false)}>
              Cancel
            </Button>
            <Button
              onClick={handleGenerateEmail}
              disabled={!generateForm.leadId || generateEmail.isPending}
              className="bg-gradient-to-r from-purple-500 to-indigo-500 hover:from-purple-600 hover:to-indigo-600"
            >
              <Sparkles className="h-4 w-4 mr-2" />
              Generate
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>

      {/* Enroll in Sequence Dialog */}
      <Dialog open={showEnrollDialog} onOpenChange={setShowEnrollDialog}>
        <DialogContent className="sm:max-w-[400px]">
          <DialogHeader>
            <DialogTitle>Enroll Lead in Sequence</DialogTitle>
            <DialogDescription>
              {selectedSequence?.name || 'Select a sequence and lead'}
            </DialogDescription>
          </DialogHeader>
          <div className="space-y-4 py-4">
            <div className="space-y-2">
              <Label>Sequence</Label>
              <Select
                value={enrollForm.sequenceId?.toString() || ''}
                onValueChange={(value) => setEnrollForm({ ...enrollForm, sequenceId: parseInt(value) })}
              >
                <SelectTrigger>
                  <SelectValue placeholder="Select sequence..." />
                </SelectTrigger>
                <SelectContent>
                  {sequences.filter((s) => s.active).map((seq) => (
                    <SelectItem key={seq.id} value={seq.id.toString()}>
                      {seq.name}
                    </SelectItem>
                  ))}
                </SelectContent>
              </Select>
            </div>
            <div className="space-y-2">
              <Label>Lead</Label>
              <Select
                value={enrollForm.leadId?.toString() || ''}
                onValueChange={(value) => setEnrollForm({ ...enrollForm, leadId: parseInt(value) })}
              >
                <SelectTrigger>
                  <SelectValue placeholder="Select a lead..." />
                </SelectTrigger>
                <SelectContent>
                  {hotLeads?.map((lead) => (
                    <SelectItem key={lead.id} value={lead.id.toString()}>
                      {lead.firstName} {lead.lastName}
                    </SelectItem>
                  ))}
                </SelectContent>
              </Select>
            </div>
          </div>
          <DialogFooter>
            <Button variant="outline" onClick={() => setShowEnrollDialog(false)}>
              Cancel
            </Button>
            <Button
              onClick={handleEnroll}
              disabled={!enrollForm.sequenceId || !enrollForm.leadId || enrollInSequence.isPending}
              className="bg-gradient-to-r from-orange-500 to-amber-500 hover:from-orange-600 hover:to-amber-600"
            >
              <MailPlus className="h-4 w-4 mr-2" />
              Enroll
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>
    </PageLayout>
  );
}
