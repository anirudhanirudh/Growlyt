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
import { Slider } from '@/components/ui/slider';
import { Switch } from '@/components/ui/switch';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { Textarea } from '@/components/ui/textarea';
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
  Bot,
  Plus,
  Search,
  MoreVertical,
  Play,
  Pause,
  Settings,
  Mic,
  Volume2,
  Wand2,
  Sparkles,
  Copy,
  Edit,
  Trash2,
  Phone,
  Star,
  TrendingUp,
  Clock,
  CheckCircle,
  Activity,
  Zap,
  Upload,
  RefreshCw,
  FileText,
  AudioLines,
  Gauge,
} from 'lucide-react';
import { useRouter } from 'next/navigation';
import {
  useVoiceAgents,
  useAvailableVoices,
  useTopPerformingAgents,
  useCreateVoiceAgent,
  useUpdateVoiceAgent,
  useDeleteVoiceAgent,
  usePreviewVoice,
  useCloneVoice,
  useSalesScripts,
} from '@/hooks/useSales';
import type { VoiceAgent } from '@/types/sales';

export default function VoiceAgentStudioPage() {
  const router = useRouter();
  const [activeTab, setActiveTab] = useState('agents');
  const [searchQuery, setSearchQuery] = useState('');
  const [showCreateDialog, setShowCreateDialog] = useState(false);
  const [showConfigDialog, setShowConfigDialog] = useState(false);
  const [selectedAgent, setSelectedAgent] = useState<VoiceAgent | null>(null);
  const [previewText, setPreviewText] = useState('Hello! This is a preview of how I will sound during calls.');
  const [isPlaying, setIsPlaying] = useState(false);

  // Queries
  const { data: agentsResponse, isLoading: agentsLoading, refetch: refetchAgents } = useVoiceAgents();
  const { data: voices, isLoading: voicesLoading } = useAvailableVoices();
  const { data: topAgents, isLoading: topAgentsLoading } = useTopPerformingAgents(5);
  const { data: scriptsResponse, isLoading: scriptsLoading } = useSalesScripts({ size: 50 });

  // Mutations
  const createAgent = useCreateVoiceAgent();
  const updateAgent = useUpdateVoiceAgent();
  const deleteAgent = useDeleteVoiceAgent();
  const previewVoice = usePreviewVoice();
  const cloneVoice = useCloneVoice();

  const agents = agentsResponse?.content || [];
  const scripts = scriptsResponse?.content || [];

  // New agent form state
  const [newAgent, setNewAgent] = useState<{
    name: string;
    description: string;
    voiceId: string;
    ttsProvider: string;
    language: string;
    voiceSettings: {
      speed: number;
      pitch: number;
      volume: number;
      stability: number;
      clarity: number;
    };
    speechSettings: {
      pauseBetweenSentences: number;
      emphasisLevel: 'NORMAL' | 'MODERATE' | 'HIGH';
      fillerWordsEnabled: boolean;
      naturalPausesEnabled: boolean;
    };
    behaviorSettings: {
      interruptionHandling: 'POLITE_WAIT' | 'IMMEDIATE_STOP' | 'COMPLETE_SENTENCE';
      silenceThresholdSeconds: number;
      maxCallDurationMinutes: number;
      transferToHumanEnabled: boolean;
      transferTriggers: string[];
    };
    defaultScriptId: number | undefined;
    active: boolean;
  }>({
    name: '',
    description: '',
    voiceId: '',
    ttsProvider: 'CHATTERBOX',
    language: 'en-US',
    voiceSettings: {
      speed: 1.0,
      pitch: 1.0,
      volume: 1.0,
      stability: 0.75,
      clarity: 0.85,
    },
    speechSettings: {
      pauseBetweenSentences: 0.3,
      emphasisLevel: 'NORMAL',
      fillerWordsEnabled: true,
      naturalPausesEnabled: true,
    },
    behaviorSettings: {
      interruptionHandling: 'POLITE_WAIT',
      silenceThresholdSeconds: 2,
      maxCallDurationMinutes: 15,
      transferToHumanEnabled: true,
      transferTriggers: ['human', 'representative', 'manager'],
    },
    defaultScriptId: undefined,
    active: true,
  });

  const ttsProviders = [
    { id: 'CHATTERBOX', name: 'Chatterbox', quality: 95, free: true, description: 'Best quality FREE option' },
    { id: 'ORPHEUS', name: 'Orpheus', quality: 93, free: true, description: 'Lowest latency FREE option' },
    { id: 'ELEVENLABS', name: 'ElevenLabs', quality: 98, free: false, description: 'Premium quality' },
    { id: 'PLAYHT', name: 'Play.ht', quality: 96, free: false, description: 'Ultra-realistic' },
    { id: 'OPENAI', name: 'OpenAI TTS', quality: 92, free: false, description: 'Fast and reliable' },
  ];

  const handleCreateAgent = async () => {
    if (!newAgent.name) return;

    await createAgent.mutateAsync(newAgent);
    setShowCreateDialog(false);
    setNewAgent({
      name: '',
      description: '',
      voiceId: '',
      ttsProvider: 'CHATTERBOX',
      language: 'en-US',
      voiceSettings: {
        speed: 1.0,
        pitch: 1.0,
        volume: 1.0,
        stability: 0.75,
        clarity: 0.85,
      },
      speechSettings: {
        pauseBetweenSentences: 0.3,
        emphasisLevel: 'NORMAL',
        fillerWordsEnabled: true,
        naturalPausesEnabled: true,
      },
      behaviorSettings: {
        interruptionHandling: 'POLITE_WAIT',
        silenceThresholdSeconds: 2,
        maxCallDurationMinutes: 15,
        transferToHumanEnabled: true,
        transferTriggers: ['human', 'representative', 'manager'],
      },
      defaultScriptId: undefined,
      active: true,
    });
  };

  const handlePreviewVoice = async () => {
    if (!previewText) return;
    setIsPlaying(true);
    try {
      const audioData = await previewVoice.mutateAsync({
        text: previewText,
        voiceId: newAgent.voiceId || selectedAgent?.voiceId,
        provider: newAgent.ttsProvider || selectedAgent?.ttsProvider,
        settings: newAgent.voiceSettings || selectedAgent?.voiceSettings,
      });
      // Play the audio
      if (audioData?.audioUrl) {
        const audio = new Audio(audioData.audioUrl);
        audio.onended = () => setIsPlaying(false);
        audio.play();
      } else {
        setIsPlaying(false);
      }
    } catch {
      setIsPlaying(false);
    }
  };

  const AgentCard = ({ agent }: { agent: VoiceAgent }) => {
    const provider = ttsProviders.find((p) => p.id === agent.ttsProvider);

    return (
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        exit={{ opacity: 0, y: -10 }}
        layout
      >
        <Card className="hover:shadow-md transition-all group">
          <CardContent className="p-5">
            <div className="flex items-start gap-4">
              {/* Avatar */}
              <div className="h-14 w-14 rounded-xl bg-gradient-to-br from-purple-500 to-indigo-500 flex items-center justify-center shrink-0 shadow-lg shadow-purple-500/20">
                <Bot className="h-7 w-7 text-white" />
              </div>

              {/* Main Info */}
              <div className="flex-1 min-w-0">
                <div className="flex items-center gap-2 mb-1">
                  <h4 className="font-semibold text-lg truncate">{agent.name}</h4>
                  {agent.active ? (
                    <Badge className="bg-green-100 text-green-700 dark:bg-green-900/30 dark:text-green-400 border-0">
                      Active
                    </Badge>
                  ) : (
                    <Badge variant="outline">Inactive</Badge>
                  )}
                </div>
                {agent.description && (
                  <p className="text-sm text-muted-foreground mb-2 line-clamp-1">
                    {agent.description}
                  </p>
                )}
                <div className="flex flex-wrap items-center gap-x-4 gap-y-1 text-sm">
                  <span className="flex items-center gap-1.5 text-muted-foreground">
                    <Mic className="h-3.5 w-3.5" />
                    {agent.ttsProvider}
                    {provider?.free && (
                      <Badge variant="outline" className="text-[10px] px-1 py-0 text-green-600 border-green-200">
                        FREE
                      </Badge>
                    )}
                  </span>
                  <span className="flex items-center gap-1.5 text-muted-foreground">
                    <AudioLines className="h-3.5 w-3.5" />
                    {agent.language || 'en-US'}
                  </span>
                  {agent.defaultScript && (
                    <span className="flex items-center gap-1.5 text-muted-foreground">
                      <FileText className="h-3.5 w-3.5" />
                      {agent.defaultScript.name}
                    </span>
                  )}
                </div>
              </div>

              {/* Stats & Actions */}
              <div className="flex flex-col items-end gap-2 shrink-0">
                {agent.performanceMetrics && (
                  <div className="flex items-center gap-3 text-sm">
                    <div className="text-center">
                      <p className="font-semibold">{agent.performanceMetrics.totalCalls || 0}</p>
                      <p className="text-xs text-muted-foreground">Calls</p>
                    </div>
                    <div className="text-center">
                      <p className="font-semibold text-green-600">
                        {((agent.performanceMetrics.successRate || 0) * 100).toFixed(0)}%
                      </p>
                      <p className="text-xs text-muted-foreground">Success</p>
                    </div>
                    <div className="text-center">
                      <p className="font-semibold text-amber-600">
                        {(agent.performanceMetrics.avgSentimentScore || 0).toFixed(1)}
                      </p>
                      <p className="text-xs text-muted-foreground">Sentiment</p>
                    </div>
                  </div>
                )}

                <div className="flex items-center gap-1 opacity-0 group-hover:opacity-100 transition-opacity">
                  <Button
                    variant="ghost"
                    size="icon"
                    className="h-8 w-8"
                    onClick={() => {
                      setSelectedAgent(agent);
                      setShowConfigDialog(true);
                    }}
                  >
                    <Settings className="h-4 w-4" />
                  </Button>
                  <Button
                    variant="ghost"
                    size="icon"
                    className="h-8 w-8"
                    onClick={() => router.push(`/sales/call-center?agentId=${agent.id}`)}
                  >
                    <Phone className="h-4 w-4" />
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
                        setSelectedAgent(agent);
                        handlePreviewVoice();
                      }}>
                        <Play className="h-4 w-4 mr-2" />
                        Preview Voice
                      </DropdownMenuItem>
                      <DropdownMenuItem onClick={() => {
                        setSelectedAgent(agent);
                        setShowConfigDialog(true);
                      }}>
                        <Edit className="h-4 w-4 mr-2" />
                        Edit Agent
                      </DropdownMenuItem>
                      <DropdownMenuItem>
                        <Copy className="h-4 w-4 mr-2" />
                        Duplicate
                      </DropdownMenuItem>
                      <DropdownMenuSeparator />
                      <DropdownMenuItem
                        className="text-red-600"
                        onClick={() => deleteAgent.mutate(agent.id)}
                      >
                        <Trash2 className="h-4 w-4 mr-2" />
                        Delete
                      </DropdownMenuItem>
                    </DropdownMenuContent>
                  </DropdownMenu>
                </div>
              </div>
            </div>
          </CardContent>
        </Card>
      </motion.div>
    );
  };

  return (
    <PageLayout
      title="Voice Agent Studio"
      description="Create, configure, and manage AI voice agents for autonomous sales calls"
      actions={
        <div className="flex items-center gap-2">
          <Button variant="outline" onClick={() => router.push('/sales/voice-agents/scripts')}>
            <FileText className="h-4 w-4 mr-2" />
            Scripts
          </Button>
          <Button
            onClick={() => setShowCreateDialog(true)}
            className="gap-2 bg-gradient-to-r from-purple-500 to-indigo-500 hover:from-purple-600 hover:to-indigo-600"
          >
            <Plus className="h-4 w-4" />
            Create Agent
          </Button>
        </div>
      }
    >
      {/* Stats & Quick Info */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        className="grid gap-4 md:grid-cols-4"
      >
        <Card>
          <CardContent className="p-4 flex items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-purple-100 dark:bg-purple-900/30">
              <Bot className="h-5 w-5 text-purple-600 dark:text-purple-400" />
            </div>
            <div>
              <p className="text-2xl font-bold">{agents.length}</p>
              <p className="text-sm text-muted-foreground">Voice Agents</p>
            </div>
          </CardContent>
        </Card>
        <Card>
          <CardContent className="p-4 flex items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-green-100 dark:bg-green-900/30">
              <Activity className="h-5 w-5 text-green-600 dark:text-green-400" />
            </div>
            <div>
              <p className="text-2xl font-bold">{agents.filter((a) => a.active).length}</p>
              <p className="text-sm text-muted-foreground">Active</p>
            </div>
          </CardContent>
        </Card>
        <Card>
          <CardContent className="p-4 flex items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-amber-100 dark:bg-amber-900/30">
              <FileText className="h-5 w-5 text-amber-600 dark:text-amber-400" />
            </div>
            <div>
              <p className="text-2xl font-bold">{scripts.length}</p>
              <p className="text-sm text-muted-foreground">Scripts</p>
            </div>
          </CardContent>
        </Card>
        <Card className="bg-gradient-to-br from-green-50 to-emerald-50 dark:from-green-950/30 dark:to-emerald-950/30 border-green-200 dark:border-green-800">
          <CardContent className="p-4 flex items-center gap-3">
            <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-green-100 dark:bg-green-900/30">
              <Zap className="h-5 w-5 text-green-600 dark:text-green-400" />
            </div>
            <div>
              <p className="text-sm font-medium text-green-700 dark:text-green-400">FREE Tier Active</p>
              <p className="text-xs text-green-600/70 dark:text-green-500/70">Chatterbox + Groq</p>
            </div>
          </CardContent>
        </Card>
      </motion.div>

      {/* TTS Provider Cards */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.1 }}
      >
        <Card>
          <CardHeader>
            <CardTitle className="flex items-center gap-2">
              <Volume2 className="h-5 w-5" />
              Voice Providers
            </CardTitle>
            <CardDescription>
              Choose from multiple TTS providers. FREE options recommended for cost-effective operation.
            </CardDescription>
          </CardHeader>
          <CardContent>
            <div className="grid gap-3 md:grid-cols-5">
              {ttsProviders.map((provider) => (
                <div
                  key={provider.id}
                  className={`p-3 rounded-lg border-2 transition-all cursor-pointer ${
                    provider.free
                      ? 'border-green-200 bg-green-50 dark:border-green-800 dark:bg-green-950/30'
                      : 'border-muted hover:border-primary/50'
                  }`}
                >
                  <div className="flex items-center justify-between mb-2">
                    <span className="font-medium">{provider.name}</span>
                    {provider.free && (
                      <Badge className="bg-green-500 text-white text-[10px]">FREE</Badge>
                    )}
                  </div>
                  <div className="flex items-center gap-2 mb-1">
                    <Gauge className="h-3.5 w-3.5 text-muted-foreground" />
                    <div className="flex-1 h-1.5 bg-muted rounded-full">
                      <div
                        className="h-full rounded-full bg-gradient-to-r from-blue-500 to-cyan-500"
                        style={{ width: `${provider.quality}%` }}
                      />
                    </div>
                    <span className="text-xs font-medium">{provider.quality}</span>
                  </div>
                  <p className="text-xs text-muted-foreground">{provider.description}</p>
                </div>
              ))}
            </div>
          </CardContent>
        </Card>
      </motion.div>

      {/* Agents List */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.2 }}
      >
        <Card>
          <CardHeader className="pb-3">
            <div className="flex flex-col gap-4 md:flex-row md:items-center md:justify-between">
              <CardTitle>Voice Agents</CardTitle>
              <div className="flex items-center gap-2">
                <div className="relative flex-1 md:w-64">
                  <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
                  <Input
                    placeholder="Search agents..."
                    value={searchQuery}
                    onChange={(e) => setSearchQuery(e.target.value)}
                    className="pl-9"
                  />
                </div>
                <Button variant="outline" size="icon" onClick={() => refetchAgents()}>
                  <RefreshCw className="h-4 w-4" />
                </Button>
              </div>
            </div>
          </CardHeader>
          <CardContent>
            {agentsLoading ? (
              <div className="space-y-4">
                {Array.from({ length: 3 }).map((_, i) => (
                  <Card key={i}>
                    <CardContent className="p-5 flex items-center gap-4">
                      <Skeleton className="h-14 w-14 rounded-xl" />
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
                {agents.length > 0 ? (
                  <div className="space-y-3">
                    {agents
                      .filter((agent) =>
                        searchQuery
                          ? agent.name.toLowerCase().includes(searchQuery.toLowerCase()) ||
                            agent.description?.toLowerCase().includes(searchQuery.toLowerCase())
                          : true
                      )
                      .map((agent) => (
                        <AgentCard key={agent.id} agent={agent} />
                      ))}
                  </div>
                ) : (
                  <div className="text-center py-12">
                    <Bot className="h-12 w-12 text-muted-foreground mx-auto mb-3" />
                    <p className="text-muted-foreground mb-4">No voice agents yet</p>
                    <Button onClick={() => setShowCreateDialog(true)}>
                      <Plus className="h-4 w-4 mr-2" />
                      Create Your First Agent
                    </Button>
                  </div>
                )}
              </AnimatePresence>
            )}
          </CardContent>
        </Card>
      </motion.div>

      {/* Create Agent Dialog */}
      <Dialog open={showCreateDialog} onOpenChange={setShowCreateDialog}>
        <DialogContent className="sm:max-w-[600px] max-h-[90vh] overflow-y-auto">
          <DialogHeader>
            <DialogTitle>Create Voice Agent</DialogTitle>
            <DialogDescription>
              Configure your AI voice agent's voice, behavior, and script.
            </DialogDescription>
          </DialogHeader>
          <Tabs defaultValue="basic" className="mt-4">
            <TabsList className="grid w-full grid-cols-3">
              <TabsTrigger value="basic">Basic</TabsTrigger>
              <TabsTrigger value="voice">Voice</TabsTrigger>
              <TabsTrigger value="behavior">Behavior</TabsTrigger>
            </TabsList>

            <TabsContent value="basic" className="space-y-4 mt-4">
              <div className="space-y-2">
                <Label htmlFor="name">Agent Name *</Label>
                <Input
                  id="name"
                  value={newAgent.name}
                  onChange={(e) => setNewAgent({ ...newAgent, name: e.target.value })}
                  placeholder="Sales Agent Sarah"
                />
              </div>
              <div className="space-y-2">
                <Label htmlFor="description">Description</Label>
                <Textarea
                  id="description"
                  value={newAgent.description}
                  onChange={(e) => setNewAgent({ ...newAgent, description: e.target.value })}
                  placeholder="Describe what this agent does..."
                  rows={3}
                />
              </div>
              <div className="space-y-2">
                <Label>TTS Provider</Label>
                <Select
                  value={newAgent.ttsProvider}
                  onValueChange={(value) => setNewAgent({ ...newAgent, ttsProvider: value })}
                >
                  <SelectTrigger>
                    <SelectValue />
                  </SelectTrigger>
                  <SelectContent>
                    {ttsProviders.map((provider) => (
                      <SelectItem key={provider.id} value={provider.id}>
                        <div className="flex items-center gap-2">
                          {provider.name}
                          {provider.free && (
                            <Badge className="bg-green-500 text-white text-[10px]">FREE</Badge>
                          )}
                        </div>
                      </SelectItem>
                    ))}
                  </SelectContent>
                </Select>
                <p className="text-xs text-muted-foreground">
                  {ttsProviders.find((p) => p.id === newAgent.ttsProvider)?.description}
                </p>
              </div>
              <div className="space-y-2">
                <Label>Default Script</Label>
                <Select
                  value={newAgent.defaultScriptId?.toString() || ''}
                  onValueChange={(value) =>
                    setNewAgent({ ...newAgent, defaultScriptId: value ? parseInt(value) : undefined })
                  }
                >
                  <SelectTrigger>
                    <SelectValue placeholder="Select a script..." />
                  </SelectTrigger>
                  <SelectContent>
                    {scripts.map((script) => (
                      <SelectItem key={script.id} value={script.id.toString()}>
                        {script.name}
                      </SelectItem>
                    ))}
                  </SelectContent>
                </Select>
              </div>
              <div className="flex items-center justify-between">
                <div className="space-y-0.5">
                  <Label>Active</Label>
                  <p className="text-xs text-muted-foreground">Enable this agent for calls</p>
                </div>
                <Switch
                  checked={newAgent.active}
                  onCheckedChange={(checked) => setNewAgent({ ...newAgent, active: checked })}
                />
              </div>
            </TabsContent>

            <TabsContent value="voice" className="space-y-4 mt-4">
              <div className="space-y-2">
                <Label>Language</Label>
                <Select
                  value={newAgent.language}
                  onValueChange={(value) => setNewAgent({ ...newAgent, language: value })}
                >
                  <SelectTrigger>
                    <SelectValue />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="en-US">English (US)</SelectItem>
                    <SelectItem value="en-GB">English (UK)</SelectItem>
                    <SelectItem value="es-ES">Spanish</SelectItem>
                    <SelectItem value="fr-FR">French</SelectItem>
                    <SelectItem value="de-DE">German</SelectItem>
                    <SelectItem value="it-IT">Italian</SelectItem>
                    <SelectItem value="pt-BR">Portuguese (Brazil)</SelectItem>
                    <SelectItem value="ja-JP">Japanese</SelectItem>
                    <SelectItem value="ko-KR">Korean</SelectItem>
                    <SelectItem value="zh-CN">Chinese (Simplified)</SelectItem>
                  </SelectContent>
                </Select>
              </div>

              <div className="space-y-3">
                <div className="space-y-2">
                  <div className="flex items-center justify-between">
                    <Label>Speed</Label>
                    <span className="text-sm text-muted-foreground">
                      {newAgent.voiceSettings.speed.toFixed(1)}x
                    </span>
                  </div>
                  <Slider
                    value={[newAgent.voiceSettings.speed]}
                    onValueChange={([value]) =>
                      setNewAgent({
                        ...newAgent,
                        voiceSettings: { ...newAgent.voiceSettings, speed: value },
                      })
                    }
                    min={0.5}
                    max={2.0}
                    step={0.1}
                  />
                </div>

                <div className="space-y-2">
                  <div className="flex items-center justify-between">
                    <Label>Pitch</Label>
                    <span className="text-sm text-muted-foreground">
                      {newAgent.voiceSettings.pitch.toFixed(1)}x
                    </span>
                  </div>
                  <Slider
                    value={[newAgent.voiceSettings.pitch]}
                    onValueChange={([value]) =>
                      setNewAgent({
                        ...newAgent,
                        voiceSettings: { ...newAgent.voiceSettings, pitch: value },
                      })
                    }
                    min={0.5}
                    max={2.0}
                    step={0.1}
                  />
                </div>

                <div className="space-y-2">
                  <div className="flex items-center justify-between">
                    <Label>Stability</Label>
                    <span className="text-sm text-muted-foreground">
                      {(newAgent.voiceSettings.stability * 100).toFixed(0)}%
                    </span>
                  </div>
                  <Slider
                    value={[newAgent.voiceSettings.stability]}
                    onValueChange={([value]) =>
                      setNewAgent({
                        ...newAgent,
                        voiceSettings: { ...newAgent.voiceSettings, stability: value },
                      })
                    }
                    min={0}
                    max={1}
                    step={0.05}
                  />
                </div>

                <div className="space-y-2">
                  <div className="flex items-center justify-between">
                    <Label>Clarity</Label>
                    <span className="text-sm text-muted-foreground">
                      {(newAgent.voiceSettings.clarity * 100).toFixed(0)}%
                    </span>
                  </div>
                  <Slider
                    value={[newAgent.voiceSettings.clarity]}
                    onValueChange={([value]) =>
                      setNewAgent({
                        ...newAgent,
                        voiceSettings: { ...newAgent.voiceSettings, clarity: value },
                      })
                    }
                    min={0}
                    max={1}
                    step={0.05}
                  />
                </div>
              </div>

              <div className="space-y-2">
                <Label>Preview Text</Label>
                <Textarea
                  value={previewText}
                  onChange={(e) => setPreviewText(e.target.value)}
                  placeholder="Enter text to preview..."
                  rows={2}
                />
                <Button
                  variant="outline"
                  className="w-full"
                  onClick={handlePreviewVoice}
                  disabled={isPlaying || previewVoice.isPending}
                >
                  {isPlaying ? (
                    <>
                      <Pause className="h-4 w-4 mr-2" />
                      Playing...
                    </>
                  ) : (
                    <>
                      <Play className="h-4 w-4 mr-2" />
                      Preview Voice
                    </>
                  )}
                </Button>
              </div>
            </TabsContent>

            <TabsContent value="behavior" className="space-y-4 mt-4">
              <div className="space-y-2">
                <Label>Interruption Handling</Label>
                <Select
                  value={newAgent.behaviorSettings.interruptionHandling}
                  onValueChange={(value: 'POLITE_WAIT' | 'IMMEDIATE_STOP' | 'COMPLETE_SENTENCE') =>
                    setNewAgent({
                      ...newAgent,
                      behaviorSettings: { ...newAgent.behaviorSettings, interruptionHandling: value },
                    })
                  }
                >
                  <SelectTrigger>
                    <SelectValue />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="POLITE_WAIT">Polite Wait</SelectItem>
                    <SelectItem value="IMMEDIATE_STOP">Immediate Stop</SelectItem>
                    <SelectItem value="COMPLETE_SENTENCE">Complete Sentence</SelectItem>
                  </SelectContent>
                </Select>
              </div>

              <div className="space-y-2">
                <div className="flex items-center justify-between">
                  <Label>Silence Threshold (seconds)</Label>
                  <span className="text-sm text-muted-foreground">
                    {newAgent.behaviorSettings.silenceThresholdSeconds}s
                  </span>
                </div>
                <Slider
                  value={[newAgent.behaviorSettings.silenceThresholdSeconds]}
                  onValueChange={([value]) =>
                    setNewAgent({
                      ...newAgent,
                      behaviorSettings: { ...newAgent.behaviorSettings, silenceThresholdSeconds: value },
                    })
                  }
                  min={1}
                  max={10}
                  step={0.5}
                />
              </div>

              <div className="space-y-2">
                <div className="flex items-center justify-between">
                  <Label>Max Call Duration (minutes)</Label>
                  <span className="text-sm text-muted-foreground">
                    {newAgent.behaviorSettings.maxCallDurationMinutes}min
                  </span>
                </div>
                <Slider
                  value={[newAgent.behaviorSettings.maxCallDurationMinutes]}
                  onValueChange={([value]) =>
                    setNewAgent({
                      ...newAgent,
                      behaviorSettings: { ...newAgent.behaviorSettings, maxCallDurationMinutes: value },
                    })
                  }
                  min={5}
                  max={60}
                  step={5}
                />
              </div>

              <div className="flex items-center justify-between">
                <div className="space-y-0.5">
                  <Label>Transfer to Human</Label>
                  <p className="text-xs text-muted-foreground">Allow transferring to human agents</p>
                </div>
                <Switch
                  checked={newAgent.behaviorSettings.transferToHumanEnabled}
                  onCheckedChange={(checked) =>
                    setNewAgent({
                      ...newAgent,
                      behaviorSettings: { ...newAgent.behaviorSettings, transferToHumanEnabled: checked },
                    })
                  }
                />
              </div>

              <div className="flex items-center justify-between">
                <div className="space-y-0.5">
                  <Label>Filler Words</Label>
                  <p className="text-xs text-muted-foreground">Use "um", "uh" for natural speech</p>
                </div>
                <Switch
                  checked={newAgent.speechSettings.fillerWordsEnabled}
                  onCheckedChange={(checked) =>
                    setNewAgent({
                      ...newAgent,
                      speechSettings: { ...newAgent.speechSettings, fillerWordsEnabled: checked },
                    })
                  }
                />
              </div>

              <div className="flex items-center justify-between">
                <div className="space-y-0.5">
                  <Label>Natural Pauses</Label>
                  <p className="text-xs text-muted-foreground">Add pauses for more human-like speech</p>
                </div>
                <Switch
                  checked={newAgent.speechSettings.naturalPausesEnabled}
                  onCheckedChange={(checked) =>
                    setNewAgent({
                      ...newAgent,
                      speechSettings: { ...newAgent.speechSettings, naturalPausesEnabled: checked },
                    })
                  }
                />
              </div>
            </TabsContent>
          </Tabs>
          <DialogFooter className="mt-4">
            <Button variant="outline" onClick={() => setShowCreateDialog(false)}>
              Cancel
            </Button>
            <Button
              onClick={handleCreateAgent}
              disabled={!newAgent.name || createAgent.isPending}
              className="bg-gradient-to-r from-purple-500 to-indigo-500 hover:from-purple-600 hover:to-indigo-600"
            >
              <Plus className="h-4 w-4 mr-2" />
              Create Agent
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>
    </PageLayout>
  );
}
