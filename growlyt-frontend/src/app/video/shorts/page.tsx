'use client';

import { useState } from 'react';
import { motion } from 'framer-motion';
import { useRouter } from 'next/navigation';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Textarea } from '@/components/ui/textarea';
import { Badge } from '@/components/ui/badge';
import { Progress } from '@/components/ui/progress';
import { Skeleton } from '@/components/ui/skeleton';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { PageLayout } from '@/components/layouts/page-layout';
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
  DialogTrigger,
} from '@/components/ui/dialog';
import { Checkbox } from '@/components/ui/checkbox';
import {
  Zap,
  Plus,
  Play,
  Clock,
  Target,
  Sparkles,
  TrendingUp,
  Film,
  ArrowRight,
  Lightbulb,
  AlertCircle,
} from 'lucide-react';
import {
  useShortForms,
  useShortFormStats,
  useCreateShortForm,
  useStartShortFormGeneration,
  useAnalyzeHook,
  useDeleteShortForm,
} from '@/hooks/useVideo';

const PLATFORMS = [
  { id: 'TIKTOK', name: 'TikTok', icon: 'T' },
  { id: 'YOUTUBE_SHORTS', name: 'YouTube Shorts', icon: 'Y' },
  { id: 'INSTAGRAM_REELS', name: 'Instagram Reels', icon: 'I' },
];

export default function ShortFormStudioPage() {
  const router = useRouter();
  const [showCreateModal, setShowCreateModal] = useState(false);
  const [activeTab, setActiveTab] = useState('all');
  const [hookText, setHookText] = useState('');
  const [script, setScript] = useState('');
  const [selectedPlatforms, setSelectedPlatforms] = useState<string[]>(['TIKTOK']);

  const { data: shortForms, isLoading } = useShortForms();
  const { data: stats } = useShortFormStats();
  const createShortForm = useCreateShortForm();
  const startGeneration = useStartShortFormGeneration();
  const analyzeHook = useAnalyzeHook();
  const deleteShortForm = useDeleteShortForm();

  const statusColors: Record<string, string> = {
    PENDING: 'bg-yellow-100 text-yellow-700 dark:bg-yellow-900/30 dark:text-yellow-400',
    GENERATING: 'bg-blue-100 text-blue-700 dark:bg-blue-900/30 dark:text-blue-400',
    READY: 'bg-green-100 text-green-700 dark:bg-green-900/30 dark:text-green-400',
    PUBLISHED: 'bg-purple-100 text-purple-700 dark:bg-purple-900/30 dark:text-purple-400',
    FAILED: 'bg-red-100 text-red-700 dark:bg-red-900/30 dark:text-red-400',
  };

  const handleAnalyzeHook = async () => {
    if (hookText) {
      await analyzeHook.mutateAsync({ hookText, platforms: selectedPlatforms });
    }
  };

  const handleCreate = async () => {
    await createShortForm.mutateAsync({
      hookText,
      script,
      targetPlatforms: selectedPlatforms,
      videoFormat: 'PORTRAIT',
      targetDurationSeconds: 60,
    });
    setShowCreateModal(false);
    setHookText('');
    setScript('');
  };

  const filteredShortForms = shortForms?.content?.filter((sf) => {
    if (activeTab === 'all') return true;
    return sf.status.toLowerCase() === activeTab;
  });

  return (
    <PageLayout
      title="Short-Form Studio"
      description="Create viral TikToks, Reels, and Shorts with AI-powered hooks"
      actions={
        <Dialog open={showCreateModal} onOpenChange={setShowCreateModal}>
          <DialogTrigger asChild>
            <Button className="gap-2 bg-gradient-to-r from-pink-500 to-rose-500 hover:from-pink-600 hover:to-rose-600">
              <Plus className="h-4 w-4" />
              Create Short
            </Button>
          </DialogTrigger>
          <DialogContent className="max-w-2xl">
            <DialogHeader>
              <DialogTitle>Create Short-Form Video</DialogTitle>
              <DialogDescription>
                Write an engaging hook and script for your short video
              </DialogDescription>
            </DialogHeader>
            <div className="space-y-4 py-4">
              <div className="space-y-2">
                <div className="flex items-center justify-between">
                  <Label htmlFor="hook">Hook Text</Label>
                  <Button
                    variant="ghost"
                    size="sm"
                    className="gap-1 h-7"
                    onClick={handleAnalyzeHook}
                    disabled={!hookText || analyzeHook.isPending}
                  >
                    <Lightbulb className="h-3 w-3" />
                    Analyze Hook
                  </Button>
                </div>
                <Textarea
                  id="hook"
                  placeholder="Start with a hook that grabs attention..."
                  value={hookText}
                  onChange={(e) => setHookText(e.target.value)}
                  className="min-h-[80px]"
                />
                {analyzeHook.data && (
                  <div className="p-3 rounded-lg bg-muted">
                    <div className="flex items-center justify-between mb-2">
                      <span className="text-sm font-medium">Hook Score</span>
                      <Badge
                        className={
                          analyzeHook.data.score >= 70
                            ? 'bg-green-500'
                            : analyzeHook.data.score >= 50
                              ? 'bg-yellow-500'
                              : 'bg-red-500'
                        }
                      >
                        {analyzeHook.data.score}/100
                      </Badge>
                    </div>
                    {analyzeHook.data.suggestions.length > 0 && (
                      <ul className="space-y-1">
                        {analyzeHook.data.suggestions.map((s, i) => (
                          <li key={i} className="text-xs text-muted-foreground flex items-start gap-1">
                            <AlertCircle className="h-3 w-3 mt-0.5 flex-shrink-0" />
                            {s}
                          </li>
                        ))}
                      </ul>
                    )}
                  </div>
                )}
              </div>
              <div className="space-y-2">
                <Label htmlFor="script">Script</Label>
                <Textarea
                  id="script"
                  placeholder="Write your video script..."
                  value={script}
                  onChange={(e) => setScript(e.target.value)}
                  className="min-h-[120px]"
                />
              </div>
              <div className="space-y-2">
                <Label>Target Platforms</Label>
                <div className="flex gap-3">
                  {PLATFORMS.map((platform) => (
                    <Label
                      key={platform.id}
                      className={`flex items-center gap-2 px-4 py-2 rounded-lg border cursor-pointer transition-colors ${
                        selectedPlatforms.includes(platform.id)
                          ? 'border-primary bg-primary/5'
                          : 'hover:bg-muted'
                      }`}
                    >
                      <Checkbox
                        checked={selectedPlatforms.includes(platform.id)}
                        onCheckedChange={(checked) => {
                          if (checked) {
                            setSelectedPlatforms([...selectedPlatforms, platform.id]);
                          } else {
                            setSelectedPlatforms(selectedPlatforms.filter((p) => p !== platform.id));
                          }
                        }}
                      />
                      <span className="text-sm">{platform.name}</span>
                    </Label>
                  ))}
                </div>
              </div>
            </div>
            <DialogFooter>
              <Button variant="outline" onClick={() => setShowCreateModal(false)}>
                Cancel
              </Button>
              <Button
                onClick={handleCreate}
                disabled={!hookText || !script || selectedPlatforms.length === 0 || createShortForm.isPending}
              >
                {createShortForm.isPending ? 'Creating...' : 'Create Short'}
              </Button>
            </DialogFooter>
          </DialogContent>
        </Dialog>
      }
    >
      {/* Stats Cards */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        className="grid gap-4 md:grid-cols-5"
      >
        {[
          { label: 'Total', value: stats?.total || 0, icon: Film, color: 'text-purple-600' },
          { label: 'Pending', value: stats?.pending || 0, icon: Clock, color: 'text-yellow-600' },
          { label: 'Generating', value: stats?.generating || 0, icon: Zap, color: 'text-blue-600' },
          { label: 'Ready', value: stats?.ready || 0, icon: Play, color: 'text-green-600' },
          { label: 'Published', value: stats?.published || 0, icon: TrendingUp, color: 'text-pink-600' },
        ].map((stat) => (
          <Card key={stat.label}>
            <CardContent className="p-4">
              <div className="flex items-center gap-3">
                <stat.icon className={`h-5 w-5 ${stat.color}`} />
                <div>
                  <p className="text-2xl font-bold">{stat.value}</p>
                  <p className="text-xs text-muted-foreground">{stat.label}</p>
                </div>
              </div>
            </CardContent>
          </Card>
        ))}
      </motion.div>

      {/* Content Tabs */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.1 }}
      >
        <Tabs value={activeTab} onValueChange={setActiveTab}>
          <TabsList>
            <TabsTrigger value="all">All</TabsTrigger>
            <TabsTrigger value="pending">Pending</TabsTrigger>
            <TabsTrigger value="generating">Generating</TabsTrigger>
            <TabsTrigger value="ready">Ready</TabsTrigger>
            <TabsTrigger value="published">Published</TabsTrigger>
          </TabsList>

          <TabsContent value={activeTab} className="mt-4">
            {isLoading ? (
              <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
                {Array.from({ length: 6 }).map((_, i) => (
                  <Card key={i}>
                    <CardContent className="p-4">
                      <Skeleton className="h-40 w-full rounded-lg mb-3" />
                      <Skeleton className="h-4 w-48 mb-2" />
                      <Skeleton className="h-3 w-32" />
                    </CardContent>
                  </Card>
                ))}
              </div>
            ) : filteredShortForms && filteredShortForms.length > 0 ? (
              <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
                {filteredShortForms.map((shortForm) => (
                  <Card key={shortForm.id} className="group hover:shadow-lg transition-shadow">
                    <CardContent className="p-4">
                      <div className="relative mb-3">
                        <div className="aspect-[9/16] max-h-48 rounded-lg bg-muted flex items-center justify-center overflow-hidden">
                          {shortForm.thumbnailUrl ? (
                            <img
                              src={shortForm.thumbnailUrl}
                              alt={shortForm.hookText}
                              className="h-full w-full object-cover"
                            />
                          ) : (
                            <Film className="h-10 w-10 text-muted-foreground" />
                          )}
                        </div>
                        <Badge
                          className={`absolute top-2 right-2 ${statusColors[shortForm.status] || ''}`}
                        >
                          {shortForm.status}
                        </Badge>
                        {shortForm.status === 'GENERATING' && (
                          <div className="absolute bottom-0 left-0 right-0 p-2 bg-gradient-to-t from-black/50">
                            <Progress value={shortForm.progress} className="h-1" />
                          </div>
                        )}
                      </div>
                      <div>
                        <p className="font-medium line-clamp-2 mb-2">{shortForm.hookText}</p>
                        <div className="flex items-center gap-2 flex-wrap">
                          {shortForm.targetPlatforms?.map((platform) => (
                            <Badge key={platform} variant="outline" className="text-xs">
                              {platform.replace('_', ' ')}
                            </Badge>
                          ))}
                        </div>
                        {shortForm.hookScore && (
                          <div className="flex items-center gap-2 mt-2">
                            <Target className="h-3 w-3 text-muted-foreground" />
                            <span className="text-xs text-muted-foreground">
                              Hook Score: {shortForm.hookScore}
                            </span>
                          </div>
                        )}
                      </div>
                      <div className="flex items-center gap-2 mt-4 opacity-0 group-hover:opacity-100 transition-opacity">
                        {shortForm.status === 'PENDING' && (
                          <Button
                            size="sm"
                            className="flex-1"
                            onClick={() => startGeneration.mutate(shortForm.id)}
                          >
                            <Sparkles className="h-3 w-3 mr-1" />
                            Generate
                          </Button>
                        )}
                        {shortForm.status === 'READY' && (
                          <Button size="sm" className="flex-1">
                            <Play className="h-3 w-3 mr-1" />
                            View
                          </Button>
                        )}
                        <Button
                          size="sm"
                          variant="outline"
                          onClick={() => deleteShortForm.mutate(shortForm.id)}
                        >
                          Delete
                        </Button>
                      </div>
                    </CardContent>
                  </Card>
                ))}
              </div>
            ) : (
              <div className="text-center py-12">
                <Zap className="h-12 w-12 text-muted-foreground mx-auto mb-3" />
                <h3 className="font-semibold text-lg mb-2">No short-form videos yet</h3>
                <p className="text-muted-foreground mb-4">
                  Create your first viral short with AI-powered hooks
                </p>
                <Button onClick={() => setShowCreateModal(true)}>
                  <Plus className="h-4 w-4 mr-2" />
                  Create Short
                </Button>
              </div>
            )}
          </TabsContent>
        </Tabs>
      </motion.div>
    </PageLayout>
  );
}
