'use client';

import { useState, useEffect } from 'react';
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
import { ScrollArea } from '@/components/ui/scroll-area';
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from '@/components/ui/dialog';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import {
  Phone,
  PhoneCall,
  PhoneOff,
  PhoneIncoming,
  PhoneOutgoing,
  Mic,
  MicOff,
  Volume2,
  VolumeX,
  Play,
  Pause,
  Square,
  Clock,
  Users,
  Bot,
  Target,
  TrendingUp,
  MessageSquare,
  FileText,
  Calendar,
  CheckCircle,
  XCircle,
  AlertCircle,
  Activity,
  Zap,
  Flame,
  RefreshCw,
  Download,
  Search,
  MoreVertical,
  ChevronRight,
  ArrowRight,
  History,
  ListOrdered,
  Sparkles,
  Plus,
} from 'lucide-react';
import { useRouter, useSearchParams } from 'next/navigation';
import {
  useVoiceCalls,
  useActiveCalls,
  useCallQueue,
  useCallTranscript,
  useVoiceAgents,
  useHotLeads,
  useInitiateCall,
  useEndCall,
  useAddToCallQueue,
  useRemoveFromCallQueue,
  useTranscribeCall,
  useAnalyzeCall,
} from '@/hooks/useSales';
import type { VoiceCall, CallQueueItem } from '@/types/sales';

export default function CallCenterPage() {
  const router = useRouter();
  const searchParams = useSearchParams();
  const preSelectedLeadId = searchParams.get('leadId');
  const preSelectedAgentId = searchParams.get('agentId');

  const [activeTab, setActiveTab] = useState('active');
  const [selectedCall, setSelectedCall] = useState<VoiceCall | null>(null);
  const [showInitiateDialog, setShowInitiateDialog] = useState(false);
  const [showTranscriptDialog, setShowTranscriptDialog] = useState(false);

  // Call initiation form
  const [callForm, setCallForm] = useState<{
    leadId: number | undefined;
    agentId: number | undefined;
    scriptId: number | undefined;
    phoneNumber: string;
    priority: 'URGENT' | 'HIGH' | 'NORMAL' | 'LOW';
  }>({
    leadId: preSelectedLeadId ? parseInt(preSelectedLeadId) : undefined,
    agentId: preSelectedAgentId ? parseInt(preSelectedAgentId) : undefined,
    scriptId: undefined,
    phoneNumber: '',
    priority: 'NORMAL',
  });

  // Queries
  const { data: activeCalls, isLoading: activeCallsLoading, refetch: refetchActiveCalls } = useActiveCalls();
  const { data: callsResponse, isLoading: callsLoading, refetch: refetchCalls } = useVoiceCalls({ size: 50 });
  const { data: queueResponse, isLoading: queueLoading, refetch: refetchQueue } = useCallQueue({ size: 50 });
  const { data: agentsResponse } = useVoiceAgents({ activeOnly: true });
  const { data: hotLeads } = useHotLeads(20);
  const { data: transcript, isLoading: transcriptLoading } = useCallTranscript(selectedCall?.id || 0);

  // Mutations
  const initiateCall = useInitiateCall();
  const endCall = useEndCall();
  const addToQueue = useAddToCallQueue();
  const removeFromQueue = useRemoveFromCallQueue();
  const transcribeCall = useTranscribeCall();
  const analyzeCall = useAnalyzeCall();

  const calls = callsResponse?.content || [];
  const queue = queueResponse?.content || [];
  const agents = agentsResponse?.content || [];

  // Auto-refresh active calls
  useEffect(() => {
    const interval = setInterval(() => {
      refetchActiveCalls();
    }, 5000);
    return () => clearInterval(interval);
  }, [refetchActiveCalls]);

  const callStatusConfig: Record<string, { color: string; bgColor: string; icon: typeof Phone }> = {
    INITIATED: { color: 'text-blue-700', bgColor: 'bg-blue-100 dark:bg-blue-900/30', icon: PhoneOutgoing },
    RINGING: { color: 'text-amber-700', bgColor: 'bg-amber-100 dark:bg-amber-900/30', icon: PhoneIncoming },
    IN_PROGRESS: { color: 'text-green-700', bgColor: 'bg-green-100 dark:bg-green-900/30', icon: PhoneCall },
    ON_HOLD: { color: 'text-yellow-700', bgColor: 'bg-yellow-100 dark:bg-yellow-900/30', icon: Pause },
    COMPLETED: { color: 'text-gray-700', bgColor: 'bg-gray-100 dark:bg-gray-800', icon: CheckCircle },
    FAILED: { color: 'text-red-700', bgColor: 'bg-red-100 dark:bg-red-900/30', icon: XCircle },
    NO_ANSWER: { color: 'text-orange-700', bgColor: 'bg-orange-100 dark:bg-orange-900/30', icon: PhoneOff },
    BUSY: { color: 'text-purple-700', bgColor: 'bg-purple-100 dark:bg-purple-900/30', icon: Phone },
    VOICEMAIL: { color: 'text-cyan-700', bgColor: 'bg-cyan-100 dark:bg-cyan-900/30', icon: MessageSquare },
  };

  const outcomeConfig: Record<string, { color: string; bgColor: string }> = {
    MEETING_BOOKED: { color: 'text-green-700', bgColor: 'bg-green-100 dark:bg-green-900/30' },
    INTERESTED: { color: 'text-blue-700', bgColor: 'bg-blue-100 dark:bg-blue-900/30' },
    CALLBACK_REQUESTED: { color: 'text-amber-700', bgColor: 'bg-amber-100 dark:bg-amber-900/30' },
    NOT_INTERESTED: { color: 'text-gray-700', bgColor: 'bg-gray-100 dark:bg-gray-800' },
    WRONG_NUMBER: { color: 'text-red-700', bgColor: 'bg-red-100 dark:bg-red-900/30' },
    DO_NOT_CALL: { color: 'text-red-700', bgColor: 'bg-red-100 dark:bg-red-900/30' },
    LEFT_VOICEMAIL: { color: 'text-purple-700', bgColor: 'bg-purple-100 dark:bg-purple-900/30' },
  };

  const handleInitiateCall = async () => {
    if (!callForm.agentId || (!callForm.leadId && !callForm.phoneNumber)) return;

    await initiateCall.mutateAsync({
      leadId: callForm.leadId,
      agentId: callForm.agentId,
      scriptId: callForm.scriptId,
      phoneNumber: callForm.phoneNumber || undefined,
    });
    setShowInitiateDialog(false);
    setCallForm({
      leadId: undefined,
      agentId: undefined,
      scriptId: undefined,
      phoneNumber: '',
      priority: 'NORMAL',
    });
  };

  const formatDuration = (seconds?: number) => {
    if (!seconds) return '0:00';
    const mins = Math.floor(seconds / 60);
    const secs = seconds % 60;
    return `${mins}:${secs.toString().padStart(2, '0')}`;
  };

  const ActiveCallCard = ({ call }: { call: VoiceCall }) => {
    const statusInfo = callStatusConfig[call.status] || callStatusConfig.IN_PROGRESS;
    const StatusIcon = statusInfo.icon;

    return (
      <motion.div
        initial={{ opacity: 0, scale: 0.95 }}
        animate={{ opacity: 1, scale: 1 }}
        exit={{ opacity: 0, scale: 0.95 }}
        className="relative"
      >
        <Card className="border-2 border-green-200 dark:border-green-800 bg-gradient-to-br from-green-50 to-emerald-50 dark:from-green-950/30 dark:to-emerald-950/30">
          <CardContent className="p-5">
            <div className="flex items-start gap-4">
              {/* Animated Call Icon */}
              <div className="h-14 w-14 rounded-xl bg-green-100 dark:bg-green-900/50 flex items-center justify-center relative">
                <PhoneCall className="h-7 w-7 text-green-600 dark:text-green-400" />
                <span className="absolute -top-1 -right-1 h-4 w-4 bg-green-500 rounded-full animate-pulse" />
              </div>

              {/* Call Info */}
              <div className="flex-1 min-w-0">
                <div className="flex items-center gap-2 mb-1">
                  <h4 className="font-semibold text-lg">
                    {call.lead?.firstName} {call.lead?.lastName}
                  </h4>
                  <Badge className={`${statusInfo.bgColor} ${statusInfo.color} border-0`}>
                    <StatusIcon className="h-3 w-3 mr-1" />
                    {call.status?.replace(/_/g, ' ')}
                  </Badge>
                </div>
                <p className="text-sm text-muted-foreground mb-2">
                  {call.phoneNumber || call.lead?.phone}
                </p>
                <div className="flex items-center gap-4 text-sm">
                  <span className="flex items-center gap-1.5">
                    <Bot className="h-3.5 w-3.5 text-purple-500" />
                    {call.voiceAgent?.name || 'Unknown Agent'}
                  </span>
                  <span className="flex items-center gap-1.5 font-mono">
                    <Clock className="h-3.5 w-3.5" />
                    {formatDuration(call.durationSeconds)}
                  </span>
                </div>
              </div>

              {/* Actions */}
              <div className="flex flex-col gap-2">
                <Button
                  variant="destructive"
                  size="sm"
                  onClick={() => endCall.mutate({ id: call.id })}
                >
                  <PhoneOff className="h-4 w-4 mr-1" />
                  End Call
                </Button>
                <Button
                  variant="outline"
                  size="sm"
                  onClick={() => {
                    setSelectedCall(call);
                    setShowTranscriptDialog(true);
                  }}
                >
                  <MessageSquare className="h-4 w-4 mr-1" />
                  View Live
                </Button>
              </div>
            </div>

            {/* Live Transcript Preview */}
            {call.transcriptPreview && (
              <div className="mt-4 p-3 bg-white/50 dark:bg-black/20 rounded-lg border">
                <p className="text-sm text-muted-foreground italic">
                  "{call.transcriptPreview}"
                </p>
              </div>
            )}
          </CardContent>
        </Card>
      </motion.div>
    );
  };

  const CallHistoryCard = ({ call }: { call: VoiceCall }) => {
    const statusInfo = callStatusConfig[call.status] || callStatusConfig.COMPLETED;
    const outcomeInfo = call.outcome ? outcomeConfig[call.outcome] : null;
    const StatusIcon = statusInfo.icon;

    return (
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        exit={{ opacity: 0, y: -10 }}
        layout
      >
        <Card className="hover:shadow-md transition-all group cursor-pointer" onClick={() => {
          setSelectedCall(call);
          setShowTranscriptDialog(true);
        }}>
          <CardContent className="p-4">
            <div className="flex items-center gap-4">
              {/* Status Icon */}
              <div className={`h-10 w-10 rounded-lg ${statusInfo.bgColor} flex items-center justify-center shrink-0`}>
                <StatusIcon className={`h-5 w-5 ${statusInfo.color}`} />
              </div>

              {/* Call Info */}
              <div className="flex-1 min-w-0">
                <div className="flex items-center gap-2 mb-0.5">
                  <span className="font-medium truncate">
                    {call.lead?.firstName} {call.lead?.lastName}
                  </span>
                  <Badge variant="outline" className="text-xs">
                    {call.status?.replace(/_/g, ' ')}
                  </Badge>
                  {outcomeInfo && (
                    <Badge className={`${outcomeInfo.bgColor} ${outcomeInfo.color} border-0 text-xs`}>
                      {call.outcome?.replace(/_/g, ' ')}
                    </Badge>
                  )}
                </div>
                <div className="flex items-center gap-3 text-xs text-muted-foreground">
                  <span className="flex items-center gap-1">
                    <Bot className="h-3 w-3" />
                    {call.voiceAgent?.name}
                  </span>
                  <span className="flex items-center gap-1">
                    <Clock className="h-3 w-3" />
                    {formatDuration(call.durationSeconds)}
                  </span>
                  <span>
                    {call.startedAt ? new Date(call.startedAt).toLocaleString() : '--'}
                  </span>
                </div>
              </div>

              {/* Sentiment & Score */}
              {call.analysisInfo && (
                <div className="flex items-center gap-3 shrink-0">
                  <div className="text-center">
                    <p className="text-sm font-medium">
                      {(call.analysisInfo.sentimentScore * 100).toFixed(0)}
                    </p>
                    <p className="text-[10px] text-muted-foreground">Sentiment</p>
                  </div>
                  <div className="text-center">
                    <p className="text-sm font-medium">
                      {(call.analysisInfo.conversionProbability * 100).toFixed(0)}%
                    </p>
                    <p className="text-[10px] text-muted-foreground">Convert</p>
                  </div>
                </div>
              )}

              <ChevronRight className="h-4 w-4 text-muted-foreground opacity-0 group-hover:opacity-100 transition-opacity" />
            </div>
          </CardContent>
        </Card>
      </motion.div>
    );
  };

  const QueueItemCard = ({ item }: { item: CallQueueItem }) => {
    const priorityColors: Record<string, string> = {
      URGENT: 'bg-red-100 text-red-700 dark:bg-red-900/30 dark:text-red-400',
      HIGH: 'bg-orange-100 text-orange-700 dark:bg-orange-900/30 dark:text-orange-400',
      NORMAL: 'bg-blue-100 text-blue-700 dark:bg-blue-900/30 dark:text-blue-400',
      LOW: 'bg-gray-100 text-gray-700 dark:bg-gray-800 dark:text-gray-400',
    };

    return (
      <motion.div
        initial={{ opacity: 0, x: -10 }}
        animate={{ opacity: 1, x: 0 }}
        exit={{ opacity: 0, x: 10 }}
        layout
      >
        <Card className="hover:shadow-md transition-all">
          <CardContent className="p-4">
            <div className="flex items-center gap-4">
              <div className="h-10 w-10 rounded-lg bg-amber-100 dark:bg-amber-900/30 flex items-center justify-center shrink-0">
                <ListOrdered className="h-5 w-5 text-amber-600 dark:text-amber-400" />
              </div>

              <div className="flex-1 min-w-0">
                <div className="flex items-center gap-2 mb-0.5">
                  <span className="font-medium truncate">
                    {item.lead?.firstName} {item.lead?.lastName}
                  </span>
                  <Badge className={`${priorityColors[item.priority || 'UNSCORED'] || priorityColors.NORMAL} border-0 text-xs`}>
                    {item.priority || 'NORMAL'}
                  </Badge>
                </div>
                <p className="text-xs text-muted-foreground">
                  {item.lead?.company || item.lead?.phone || 'Unknown'}
                </p>
              </div>

              <div className="flex items-center gap-2 shrink-0">
                <Button
                  size="sm"
                  onClick={() =>
                    initiateCall.mutate({
                      leadId: item.leadId || item.lead?.id,
                      agentId: item.agentId || item.agent?.id,
                    })
                  }
                >
                  <PhoneCall className="h-4 w-4 mr-1" />
                  Call Now
                </Button>
                <Button
                  variant="outline"
                  size="sm"
                  onClick={() => removeFromQueue.mutate(item.id)}
                >
                  <XCircle className="h-4 w-4" />
                </Button>
              </div>
            </div>
          </CardContent>
        </Card>
      </motion.div>
    );
  };

  return (
    <PageLayout
      title="Call Center"
      description="Monitor active calls, manage queue, and review call history"
      actions={
        <div className="flex items-center gap-2">
          <Button variant="outline" onClick={() => refetchCalls()}>
            <RefreshCw className="h-4 w-4 mr-2" />
            Refresh
          </Button>
          <Button
            onClick={() => setShowInitiateDialog(true)}
            className="gap-2 bg-gradient-to-r from-green-500 to-emerald-500 hover:from-green-600 hover:to-emerald-600"
          >
            <PhoneCall className="h-4 w-4" />
            Start Call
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
            <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-green-100 dark:bg-green-900/30">
              <Activity className="h-5 w-5 text-green-600 dark:text-green-400" />
            </div>
            <div>
              <p className="text-2xl font-bold">{activeCalls?.length || 0}</p>
              <p className="text-sm text-muted-foreground">Active Calls</p>
            </div>
          </CardContent>
        </Card>
        <Card>
          <CardContent className="p-4 flex items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-amber-100 dark:bg-amber-900/30">
              <ListOrdered className="h-5 w-5 text-amber-600 dark:text-amber-400" />
            </div>
            <div>
              <p className="text-2xl font-bold">{queue.length}</p>
              <p className="text-sm text-muted-foreground">In Queue</p>
            </div>
          </CardContent>
        </Card>
        <Card>
          <CardContent className="p-4 flex items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-blue-100 dark:bg-blue-900/30">
              <Phone className="h-5 w-5 text-blue-600 dark:text-blue-400" />
            </div>
            <div>
              <p className="text-2xl font-bold">{calls.length}</p>
              <p className="text-sm text-muted-foreground">Total Calls</p>
            </div>
          </CardContent>
        </Card>
        <Card>
          <CardContent className="p-4 flex items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-emerald-100 dark:bg-emerald-900/30">
              <Calendar className="h-5 w-5 text-emerald-600 dark:text-emerald-400" />
            </div>
            <div>
              <p className="text-2xl font-bold">
                {calls.filter((c) => c.outcome === 'MEETING_BOOKED').length}
              </p>
              <p className="text-sm text-muted-foreground">Meetings Booked</p>
            </div>
          </CardContent>
        </Card>
        <Card>
          <CardContent className="p-4 flex items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-purple-100 dark:bg-purple-900/30">
              <TrendingUp className="h-5 w-5 text-purple-600 dark:text-purple-400" />
            </div>
            <div>
              <p className="text-2xl font-bold">
                {calls.length > 0
                  ? ((calls.filter((c) => ['MEETING_BOOKED', 'INTERESTED'].includes(c.outcome || '')).length / calls.length) * 100).toFixed(0)
                  : 0}%
              </p>
              <p className="text-sm text-muted-foreground">Success Rate</p>
            </div>
          </CardContent>
        </Card>
      </motion.div>

      {/* Active Calls */}
      {activeCalls && activeCalls.length > 0 && (
        <motion.div
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.1 }}
        >
          <Card className="border-green-200 dark:border-green-800">
            <CardHeader className="pb-3">
              <CardTitle className="flex items-center gap-2">
                <Activity className="h-5 w-5 text-green-500 animate-pulse" />
                Active Calls
                <Badge className="bg-green-500 text-white">{activeCalls.length}</Badge>
              </CardTitle>
            </CardHeader>
            <CardContent>
              <div className="space-y-3">
                <AnimatePresence mode="popLayout">
                  {activeCalls.map((call) => (
                    <ActiveCallCard key={call.id} call={call} />
                  ))}
                </AnimatePresence>
              </div>
            </CardContent>
          </Card>
        </motion.div>
      )}

      {/* Tabs: Queue & History */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.2 }}
      >
        <Card>
          <CardHeader className="pb-3">
            <Tabs value={activeTab} onValueChange={setActiveTab}>
              <TabsList>
                <TabsTrigger value="queue" className="gap-1.5">
                  <ListOrdered className="h-4 w-4" />
                  Queue
                  {queue.length > 0 && (
                    <Badge variant="secondary" className="ml-1">
                      {queue.length}
                    </Badge>
                  )}
                </TabsTrigger>
                <TabsTrigger value="history" className="gap-1.5">
                  <History className="h-4 w-4" />
                  History
                </TabsTrigger>
              </TabsList>
            </Tabs>
          </CardHeader>
          <CardContent>
            {activeTab === 'queue' && (
              <>
                {queueLoading ? (
                  <div className="space-y-3">
                    {Array.from({ length: 3 }).map((_, i) => (
                      <Card key={i}>
                        <CardContent className="p-4 flex items-center gap-4">
                          <Skeleton className="h-10 w-10 rounded-lg" />
                          <div className="flex-1 space-y-2">
                            <Skeleton className="h-4 w-48" />
                            <Skeleton className="h-3 w-32" />
                          </div>
                        </CardContent>
                      </Card>
                    ))}
                  </div>
                ) : queue.length > 0 ? (
                  <div className="space-y-3">
                    <AnimatePresence mode="popLayout">
                      {queue.map((item) => (
                        <QueueItemCard key={item.id} item={item} />
                      ))}
                    </AnimatePresence>
                  </div>
                ) : (
                  <div className="text-center py-12">
                    <ListOrdered className="h-12 w-12 text-muted-foreground mx-auto mb-3" />
                    <p className="text-muted-foreground mb-4">No calls in queue</p>
                    <Button onClick={() => setShowInitiateDialog(true)}>
                      <Plus className="h-4 w-4 mr-2" />
                      Add to Queue
                    </Button>
                  </div>
                )}
              </>
            )}

            {activeTab === 'history' && (
              <>
                {callsLoading ? (
                  <div className="space-y-3">
                    {Array.from({ length: 5 }).map((_, i) => (
                      <Card key={i}>
                        <CardContent className="p-4 flex items-center gap-4">
                          <Skeleton className="h-10 w-10 rounded-lg" />
                          <div className="flex-1 space-y-2">
                            <Skeleton className="h-4 w-48" />
                            <Skeleton className="h-3 w-64" />
                          </div>
                        </CardContent>
                      </Card>
                    ))}
                  </div>
                ) : calls.length > 0 ? (
                  <div className="space-y-3">
                    <AnimatePresence mode="popLayout">
                      {calls.map((call) => (
                        <CallHistoryCard key={call.id} call={call} />
                      ))}
                    </AnimatePresence>
                  </div>
                ) : (
                  <div className="text-center py-12">
                    <History className="h-12 w-12 text-muted-foreground mx-auto mb-3" />
                    <p className="text-muted-foreground">No call history yet</p>
                  </div>
                )}
              </>
            )}
          </CardContent>
        </Card>
      </motion.div>

      {/* Initiate Call Dialog */}
      <Dialog open={showInitiateDialog} onOpenChange={setShowInitiateDialog}>
        <DialogContent className="sm:max-w-[500px]">
          <DialogHeader>
            <DialogTitle>Start New Call</DialogTitle>
            <DialogDescription>
              Select a lead and voice agent to initiate an AI-powered call.
            </DialogDescription>
          </DialogHeader>
          <div className="space-y-4 py-4">
            <div className="space-y-2">
              <Label>Voice Agent *</Label>
              <Select
                value={callForm.agentId?.toString() || ''}
                onValueChange={(value) => setCallForm({ ...callForm, agentId: parseInt(value) })}
              >
                <SelectTrigger>
                  <SelectValue placeholder="Select an agent..." />
                </SelectTrigger>
                <SelectContent>
                  {agents.map((agent) => (
                    <SelectItem key={agent.id} value={agent.id.toString()}>
                      <div className="flex items-center gap-2">
                        <Bot className="h-4 w-4" />
                        {agent.name}
                      </div>
                    </SelectItem>
                  ))}
                </SelectContent>
              </Select>
            </div>

            <div className="space-y-2">
              <Label>Lead</Label>
              <Select
                value={callForm.leadId?.toString() || ''}
                onValueChange={(value) => setCallForm({ ...callForm, leadId: parseInt(value) })}
              >
                <SelectTrigger>
                  <SelectValue placeholder="Select a lead..." />
                </SelectTrigger>
                <SelectContent>
                  {hotLeads?.map((lead) => (
                    <SelectItem key={lead.id} value={lead.id.toString()}>
                      <div className="flex items-center gap-2">
                        {lead.priority === 'HOT' && <Flame className="h-4 w-4 text-red-500" />}
                        {lead.firstName} {lead.lastName}
                        <span className="text-xs text-muted-foreground">
                          ({lead.company || lead.phone})
                        </span>
                      </div>
                    </SelectItem>
                  ))}
                </SelectContent>
              </Select>
            </div>

            <div className="space-y-2">
              <Label>Or enter phone number</Label>
              <Input
                type="tel"
                value={callForm.phoneNumber}
                onChange={(e) => setCallForm({ ...callForm, phoneNumber: e.target.value })}
                placeholder="+1 (555) 123-4567"
              />
            </div>

            <div className="space-y-2">
              <Label>Priority</Label>
              <Select
                value={callForm.priority}
                onValueChange={(value: 'URGENT' | 'HIGH' | 'NORMAL' | 'LOW') =>
                  setCallForm({ ...callForm, priority: value })
                }
              >
                <SelectTrigger>
                  <SelectValue />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value="URGENT">Urgent</SelectItem>
                  <SelectItem value="HIGH">High</SelectItem>
                  <SelectItem value="NORMAL">Normal</SelectItem>
                  <SelectItem value="LOW">Low</SelectItem>
                </SelectContent>
              </Select>
            </div>
          </div>
          <DialogFooter>
            <Button variant="outline" onClick={() => setShowInitiateDialog(false)}>
              Cancel
            </Button>
            <Button
              onClick={handleInitiateCall}
              disabled={!callForm.agentId || (!callForm.leadId && !callForm.phoneNumber) || initiateCall.isPending}
              className="bg-gradient-to-r from-green-500 to-emerald-500 hover:from-green-600 hover:to-emerald-600"
            >
              <PhoneCall className="h-4 w-4 mr-2" />
              Start Call
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>

      {/* Transcript Dialog */}
      <Dialog open={showTranscriptDialog} onOpenChange={setShowTranscriptDialog}>
        <DialogContent className="sm:max-w-[700px] max-h-[80vh]">
          <DialogHeader>
            <DialogTitle className="flex items-center gap-2">
              <MessageSquare className="h-5 w-5" />
              Call Transcript
            </DialogTitle>
            <DialogDescription>
              {selectedCall?.lead?.firstName} {selectedCall?.lead?.lastName} - {formatDuration(selectedCall?.durationSeconds)}
            </DialogDescription>
          </DialogHeader>
          <ScrollArea className="h-[400px] mt-4">
            {transcriptLoading ? (
              <div className="space-y-4 p-4">
                {Array.from({ length: 5 }).map((_, i) => (
                  <div key={i} className="flex gap-3">
                    <Skeleton className="h-8 w-8 rounded-full" />
                    <div className="flex-1 space-y-2">
                      <Skeleton className="h-4 w-24" />
                      <Skeleton className="h-16 w-full rounded-lg" />
                    </div>
                  </div>
                ))}
              </div>
            ) : transcript && transcript.entries ? (
              <div className="space-y-4 p-4">
                {transcript.entries.map((entry, index) => (
                  <motion.div
                    key={index}
                    initial={{ opacity: 0, x: entry.speaker === 'AGENT' ? -10 : 10 }}
                    animate={{ opacity: 1, x: 0 }}
                    transition={{ delay: index * 0.05 }}
                    className={`flex gap-3 ${entry.speaker === 'AGENT' ? '' : 'flex-row-reverse'}`}
                  >
                    <div className={`h-8 w-8 rounded-full flex items-center justify-center shrink-0 ${
                      entry.speaker === 'AGENT'
                        ? 'bg-purple-100 dark:bg-purple-900/30'
                        : 'bg-blue-100 dark:bg-blue-900/30'
                    }`}>
                      {entry.speaker === 'AGENT' ? (
                        <Bot className="h-4 w-4 text-purple-600 dark:text-purple-400" />
                      ) : (
                        <Users className="h-4 w-4 text-blue-600 dark:text-blue-400" />
                      )}
                    </div>
                    <div className={`flex-1 max-w-[80%] ${entry.speaker === 'AGENT' ? '' : 'text-right'}`}>
                      <div className="flex items-center gap-2 mb-1">
                        <span className="text-xs font-medium">
                          {entry.speaker === 'AGENT' ? selectedCall?.voiceAgent?.name : 'Lead'}
                        </span>
                        <span className="text-xs text-muted-foreground">
                          {entry.timestamp ? new Date(entry.timestamp).toLocaleTimeString() : ''}
                        </span>
                      </div>
                      <div className={`p-3 rounded-lg ${
                        entry.speaker === 'AGENT'
                          ? 'bg-purple-50 dark:bg-purple-950/30'
                          : 'bg-blue-50 dark:bg-blue-950/30'
                      }`}>
                        <p className="text-sm">{entry.text}</p>
                      </div>
                    </div>
                  </motion.div>
                ))}
              </div>
            ) : (
              <div className="text-center py-12">
                <MessageSquare className="h-12 w-12 text-muted-foreground mx-auto mb-3" />
                <p className="text-muted-foreground">No transcript available</p>
                {selectedCall && (
                  <Button
                    variant="outline"
                    className="mt-4"
                    onClick={() => transcribeCall.mutate(selectedCall.id)}
                  >
                    <Sparkles className="h-4 w-4 mr-2" />
                    Generate Transcript
                  </Button>
                )}
              </div>
            )}
          </ScrollArea>
          {selectedCall?.analysisInfo && (
            <div className="border-t pt-4 mt-4">
              <h4 className="font-medium mb-3 flex items-center gap-2">
                <Sparkles className="h-4 w-4" />
                AI Analysis
              </h4>
              <div className="grid grid-cols-3 gap-4">
                <div className="p-3 rounded-lg bg-muted">
                  <p className="text-2xl font-bold text-center">
                    {(selectedCall.analysisInfo.sentimentScore * 100).toFixed(0)}%
                  </p>
                  <p className="text-xs text-center text-muted-foreground">Sentiment</p>
                </div>
                <div className="p-3 rounded-lg bg-muted">
                  <p className="text-2xl font-bold text-center">
                    {(selectedCall.analysisInfo.conversionProbability * 100).toFixed(0)}%
                  </p>
                  <p className="text-xs text-center text-muted-foreground">Conversion Prob.</p>
                </div>
                <div className="p-3 rounded-lg bg-muted">
                  <p className="text-2xl font-bold text-center">
                    {selectedCall.analysisInfo.keyMoments?.length || 0}
                  </p>
                  <p className="text-xs text-center text-muted-foreground">Key Moments</p>
                </div>
              </div>
              {selectedCall.analysisInfo.summary && (
                <div className="mt-3 p-3 rounded-lg bg-muted">
                  <p className="text-sm">{selectedCall.analysisInfo.summary}</p>
                </div>
              )}
            </div>
          )}
        </DialogContent>
      </Dialog>
    </PageLayout>
  );
}
