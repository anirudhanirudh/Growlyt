'use client';

import { useState, useCallback, useEffect } from 'react';
import { useParams, useRouter } from 'next/navigation';
import { motion, AnimatePresence, Reorder } from 'framer-motion';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Textarea } from '@/components/ui/textarea';
import { Badge } from '@/components/ui/badge';
import { Progress } from '@/components/ui/progress';
import { Skeleton } from '@/components/ui/skeleton';
import { Slider } from '@/components/ui/slider';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import {
  Sheet,
  SheetContent,
  SheetDescription,
  SheetHeader,
  SheetTitle,
  SheetTrigger,
} from '@/components/ui/sheet';
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
  DialogTrigger,
} from '@/components/ui/dialog';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import {
  Play,
  Pause,
  SkipBack,
  SkipForward,
  Volume2,
  VolumeX,
  Maximize,
  Plus,
  Trash2,
  GripVertical,
  Image,
  Video,
  Type,
  Music,
  Sparkles,
  Save,
  Eye,
  Undo,
  Redo,
  Settings,
  Layers,
  Palette,
  ArrowLeft,
  Clock,
  Film,
  ChevronLeft,
  ChevronRight,
  Wand2,
} from 'lucide-react';
import {
  useVideoProject,
  useVideoScenes,
  useAddVideoScene,
  useUpdateVideoScene,
  useDeleteVideoScene,
  useUpdateVideoProject,
  useStartVideoGeneration,
  useVideoGenerationStatus,
} from '@/hooks/useVideo';
import type { VideoScene } from '@/types/video';

const TRANSITION_TYPES = [
  { value: 'NONE', label: 'None' },
  { value: 'FADE', label: 'Fade' },
  { value: 'SLIDE_LEFT', label: 'Slide Left' },
  { value: 'SLIDE_RIGHT', label: 'Slide Right' },
  { value: 'SLIDE_UP', label: 'Slide Up' },
  { value: 'SLIDE_DOWN', label: 'Slide Down' },
  { value: 'ZOOM', label: 'Zoom' },
  { value: 'DISSOLVE', label: 'Dissolve' },
];

const TEXT_ANIMATIONS = [
  { value: 'NONE', label: 'None' },
  { value: 'FADE_IN', label: 'Fade In' },
  { value: 'TYPE', label: 'Typewriter' },
  { value: 'SLIDE_UP', label: 'Slide Up' },
  { value: 'BOUNCE', label: 'Bounce' },
  { value: 'POP', label: 'Pop' },
];

interface TextOverlay {
  text: string;
  x: number;
  y: number;
  fontSize: number;
  fontColor: string;
  animation?: string;
}

export default function VideoEditorPage() {
  const params = useParams();
  const router = useRouter();
  const projectId = params.projectId as string;

  const [isPlaying, setIsPlaying] = useState(false);
  const [isMuted, setIsMuted] = useState(false);
  const [currentTime, setCurrentTime] = useState(0);
  const [selectedSceneIndex, setSelectedSceneIndex] = useState(0);
  const [showAddSceneDialog, setShowAddSceneDialog] = useState(false);
  const [showTextOverlayDialog, setShowTextOverlayDialog] = useState(false);
  const [activeTab, setActiveTab] = useState('content');

  // Scene editing state
  const [editingScene, setEditingScene] = useState<Partial<VideoScene>>({});
  const [newTextOverlay, setNewTextOverlay] = useState<TextOverlay>({
    text: '',
    x: 50,
    y: 50,
    fontSize: 24,
    fontColor: '#FFFFFF',
    animation: 'FADE_IN',
  });

  const { data: project, isLoading: projectLoading } = useVideoProject(projectId);
  const { data: scenes, isLoading: scenesLoading } = useVideoScenes(projectId);
  const addScene = useAddVideoScene();
  const updateScene = useUpdateVideoScene();
  const deleteScene = useDeleteVideoScene();
  const updateProject = useUpdateVideoProject();
  const startGeneration = useStartVideoGeneration();
  const { data: generationStatus } = useVideoGenerationStatus(
    project?.status === 'GENERATING' ? projectId : null
  );

  const isLoading = projectLoading || scenesLoading;
  const currentScene = scenes?.[selectedSceneIndex];
  const totalDuration = scenes?.reduce((acc, s) => acc + (s.durationSeconds || 0), 0) || 0;

  // Initialize editing scene when selection changes
  useEffect(() => {
    if (currentScene) {
      setEditingScene({ ...currentScene });
    }
  }, [currentScene]);

  const handleAddScene = async () => {
    await addScene.mutateAsync({
      projectId,
      data: {
        sequenceNumber: (scenes?.length || 0) + 1,
        script: '',
        voiceOverText: '',
        durationSeconds: 5,
        transitionType: 'FADE',
        transitionDurationMs: 500,
      },
    });
    setShowAddSceneDialog(false);
  };

  const handleUpdateScene = async () => {
    if (!currentScene || !editingScene) return;

    await updateScene.mutateAsync({
      projectId,
      sceneId: currentScene.id,
      data: {
        sequenceNumber: editingScene.sequenceNumber || currentScene.sequenceNumber,
        script: editingScene.script,
        voiceOverText: editingScene.voiceOverText,
        durationSeconds: editingScene.durationSeconds,
        backgroundImageUrl: editingScene.backgroundImageUrl,
        backgroundVideoUrl: editingScene.backgroundVideoUrl,
        transitionType: editingScene.transitionType,
        transitionDurationMs: editingScene.transitionDurationMs,
        textOverlays: editingScene.textOverlays,
      },
    });
  };

  const handleDeleteScene = async (sceneId: string) => {
    await deleteScene.mutateAsync({ projectId, sceneId });
    if (selectedSceneIndex > 0) {
      setSelectedSceneIndex(selectedSceneIndex - 1);
    }
  };

  const handleAddTextOverlay = () => {
    const overlays = [...(editingScene.textOverlays || []), newTextOverlay];
    setEditingScene({ ...editingScene, textOverlays: overlays });
    setNewTextOverlay({
      text: '',
      x: 50,
      y: 50,
      fontSize: 24,
      fontColor: '#FFFFFF',
      animation: 'FADE_IN',
    });
    setShowTextOverlayDialog(false);
  };

  const handleRemoveTextOverlay = (index: number) => {
    const overlays = [...(editingScene.textOverlays || [])];
    overlays.splice(index, 1);
    setEditingScene({ ...editingScene, textOverlays: overlays });
  };

  const handleStartGeneration = async () => {
    await handleUpdateScene();
    await startGeneration.mutateAsync(projectId);
  };

  const formatTime = (seconds: number) => {
    const mins = Math.floor(seconds / 60);
    const secs = Math.floor(seconds % 60);
    return `${mins}:${secs.toString().padStart(2, '0')}`;
  };

  if (isLoading) {
    return (
      <div className="min-h-screen bg-background p-4">
        <div className="flex items-center gap-4 mb-6">
          <Skeleton className="h-8 w-8" />
          <Skeleton className="h-6 w-48" />
        </div>
        <div className="grid grid-cols-[1fr_350px] gap-4">
          <Skeleton className="aspect-video rounded-lg" />
          <Skeleton className="h-[600px] rounded-lg" />
        </div>
        <Skeleton className="h-32 mt-4 rounded-lg" />
      </div>
    );
  }

  if (!project) {
    return (
      <div className="min-h-screen bg-background flex items-center justify-center">
        <div className="text-center">
          <Film className="h-16 w-16 text-muted-foreground mx-auto mb-4" />
          <h2 className="text-xl font-semibold mb-2">Project not found</h2>
          <p className="text-muted-foreground mb-4">
            The video project you're looking for doesn't exist.
          </p>
          <Button onClick={() => router.push('/video')}>
            <ArrowLeft className="h-4 w-4 mr-2" />
            Back to Videos
          </Button>
        </div>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-background">
      {/* Header */}
      <div className="border-b bg-background/95 backdrop-blur supports-[backdrop-filter]:bg-background/60 sticky top-0 z-50">
        <div className="flex items-center justify-between px-4 h-14">
          <div className="flex items-center gap-4">
            <Button variant="ghost" size="icon" onClick={() => router.push('/video')}>
              <ArrowLeft className="h-4 w-4" />
            </Button>
            <div>
              <h1 className="font-semibold">{project.title}</h1>
              <p className="text-xs text-muted-foreground">
                {project.videoType} | {formatTime(totalDuration)}
              </p>
            </div>
          </div>
          <div className="flex items-center gap-2">
            <Badge
              variant={
                project.status === 'COMPLETED'
                  ? 'default'
                  : project.status === 'GENERATING'
                    ? 'secondary'
                    : 'outline'
              }
            >
              {project.status}
            </Badge>
            <Button variant="outline" size="sm" className="gap-1" onClick={handleUpdateScene}>
              <Save className="h-3 w-3" />
              Save
            </Button>
            <Button
              size="sm"
              className="gap-1"
              onClick={handleStartGeneration}
              disabled={project.status === 'GENERATING' || startGeneration.isPending}
            >
              <Sparkles className="h-3 w-3" />
              Generate
            </Button>
          </div>
        </div>

        {/* Generation Progress */}
        {project.status === 'GENERATING' && generationStatus && (
          <div className="px-4 pb-2">
            <div className="flex items-center gap-3">
              <Progress value={generationStatus.progress} className="flex-1 h-2" />
              <span className="text-sm text-muted-foreground">
                {generationStatus.progress}% - {generationStatus.currentStep}
              </span>
            </div>
          </div>
        )}
      </div>

      {/* Main Content */}
      <div className="grid grid-cols-[1fr_380px] h-[calc(100vh-3.5rem)]">
        {/* Preview Area */}
        <div className="flex flex-col p-4">
          {/* Video Preview */}
          <div className="relative flex-1 bg-black rounded-lg overflow-hidden flex items-center justify-center">
            {currentScene?.backgroundVideoUrl || currentScene?.backgroundImageUrl ? (
              <div className="relative w-full h-full">
                {currentScene.backgroundVideoUrl ? (
                  <video
                    src={currentScene.backgroundVideoUrl}
                    className="w-full h-full object-contain"
                    muted={isMuted}
                    loop
                  />
                ) : (
                  <img
                    src={currentScene.backgroundImageUrl}
                    alt="Scene background"
                    className="w-full h-full object-contain"
                  />
                )}

                {/* Text Overlays Preview */}
                <div className="absolute inset-0 pointer-events-none">
                  {editingScene.textOverlays?.map((overlay, i) => (
                    <div
                      key={i}
                      className="absolute"
                      style={{
                        left: `${overlay.x}%`,
                        top: `${overlay.y}%`,
                        transform: 'translate(-50%, -50%)',
                        fontSize: overlay.fontSize,
                        color: overlay.fontColor,
                        textShadow: '2px 2px 4px rgba(0,0,0,0.5)',
                        fontWeight: 'bold',
                      }}
                    >
                      {overlay.text}
                    </div>
                  ))}
                </div>
              </div>
            ) : (
              <div className="text-center text-white/50">
                <Video className="h-16 w-16 mx-auto mb-4 opacity-50" />
                <p>No media added to this scene</p>
                <p className="text-sm mt-1">Add an image or video background</p>
              </div>
            )}

            {/* Playback Controls Overlay */}
            <div className="absolute bottom-0 left-0 right-0 p-4 bg-gradient-to-t from-black/80 to-transparent">
              <div className="flex items-center gap-3">
                <Button
                  variant="ghost"
                  size="icon"
                  className="text-white hover:bg-white/20"
                  onClick={() => setIsPlaying(!isPlaying)}
                >
                  {isPlaying ? (
                    <Pause className="h-5 w-5" />
                  ) : (
                    <Play className="h-5 w-5" />
                  )}
                </Button>
                <div className="flex-1 flex items-center gap-2">
                  <span className="text-white text-xs">{formatTime(currentTime)}</span>
                  <Slider
                    value={[currentTime]}
                    max={currentScene?.durationSeconds || 10}
                    step={0.1}
                    className="flex-1"
                    onValueChange={([v]) => setCurrentTime(v)}
                  />
                  <span className="text-white text-xs">
                    {formatTime(currentScene?.durationSeconds || 0)}
                  </span>
                </div>
                <Button
                  variant="ghost"
                  size="icon"
                  className="text-white hover:bg-white/20"
                  onClick={() => setIsMuted(!isMuted)}
                >
                  {isMuted ? (
                    <VolumeX className="h-5 w-5" />
                  ) : (
                    <Volume2 className="h-5 w-5" />
                  )}
                </Button>
              </div>
            </div>
          </div>

          {/* Timeline */}
          <div className="mt-4 bg-muted/50 rounded-lg p-4">
            <div className="flex items-center justify-between mb-3">
              <div className="flex items-center gap-2">
                <Layers className="h-4 w-4 text-muted-foreground" />
                <span className="text-sm font-medium">Scenes</span>
                <Badge variant="secondary" className="text-xs">
                  {scenes?.length || 0}
                </Badge>
              </div>
              <Button size="sm" variant="outline" onClick={() => setShowAddSceneDialog(true)}>
                <Plus className="h-3 w-3 mr-1" />
                Add Scene
              </Button>
            </div>

            <div className="flex gap-2 overflow-x-auto pb-2">
              {scenes?.map((scene, index) => (
                <motion.div
                  key={scene.id}
                  initial={{ opacity: 0, scale: 0.9 }}
                  animate={{ opacity: 1, scale: 1 }}
                  className={`relative flex-shrink-0 w-32 h-20 rounded-lg overflow-hidden cursor-pointer border-2 transition-all ${
                    selectedSceneIndex === index
                      ? 'border-primary ring-2 ring-primary/20'
                      : 'border-transparent hover:border-muted-foreground/30'
                  }`}
                  onClick={() => setSelectedSceneIndex(index)}
                >
                  {scene.backgroundImageUrl || scene.backgroundVideoUrl ? (
                    <img
                      src={scene.thumbnailUrl || scene.backgroundImageUrl}
                      alt={`Scene ${index + 1}`}
                      className="w-full h-full object-cover"
                    />
                  ) : (
                    <div className="w-full h-full bg-muted flex items-center justify-center">
                      <Film className="h-6 w-6 text-muted-foreground" />
                    </div>
                  )}
                  <div className="absolute bottom-0 left-0 right-0 px-2 py-1 bg-black/60 text-white text-xs flex items-center justify-between">
                    <span>Scene {index + 1}</span>
                    <span>{scene.durationSeconds}s</span>
                  </div>
                  {selectedSceneIndex === index && (
                    <div className="absolute top-1 right-1">
                      <Button
                        size="icon"
                        variant="destructive"
                        className="h-5 w-5"
                        onClick={(e) => {
                          e.stopPropagation();
                          handleDeleteScene(scene.id);
                        }}
                      >
                        <Trash2 className="h-3 w-3" />
                      </Button>
                    </div>
                  )}
                </motion.div>
              ))}

              {/* Add Scene Button */}
              <motion.div
                initial={{ opacity: 0 }}
                animate={{ opacity: 1 }}
                className="flex-shrink-0 w-32 h-20 rounded-lg border-2 border-dashed border-muted-foreground/30 flex items-center justify-center cursor-pointer hover:bg-muted/50 transition-colors"
                onClick={() => setShowAddSceneDialog(true)}
              >
                <Plus className="h-6 w-6 text-muted-foreground" />
              </motion.div>
            </div>
          </div>
        </div>

        {/* Properties Panel */}
        <div className="border-l bg-muted/30 overflow-y-auto">
          <Tabs value={activeTab} onValueChange={setActiveTab}>
            <TabsList className="w-full justify-start p-2 bg-transparent border-b rounded-none">
              <TabsTrigger value="content" className="gap-1">
                <Type className="h-3 w-3" />
                Content
              </TabsTrigger>
              <TabsTrigger value="media" className="gap-1">
                <Image className="h-3 w-3" />
                Media
              </TabsTrigger>
              <TabsTrigger value="style" className="gap-1">
                <Palette className="h-3 w-3" />
                Style
              </TabsTrigger>
            </TabsList>

            <div className="p-4">
              <TabsContent value="content" className="mt-0 space-y-4">
                {currentScene ? (
                  <>
                    {/* Script/Voiceover */}
                    <div className="space-y-2">
                      <Label>Voice-over Text</Label>
                      <Textarea
                        placeholder="Enter the narration text for this scene..."
                        value={editingScene.voiceOverText || ''}
                        onChange={(e) =>
                          setEditingScene({ ...editingScene, voiceOverText: e.target.value })
                        }
                        className="min-h-[120px] resize-none"
                      />
                      <p className="text-xs text-muted-foreground">
                        {(editingScene.voiceOverText?.length || 0)} characters
                      </p>
                    </div>

                    {/* Duration */}
                    <div className="space-y-2">
                      <div className="flex items-center justify-between">
                        <Label>Duration</Label>
                        <span className="text-sm text-muted-foreground">
                          {editingScene.durationSeconds || 5}s
                        </span>
                      </div>
                      <Slider
                        value={[editingScene.durationSeconds || 5]}
                        min={1}
                        max={60}
                        step={1}
                        onValueChange={([v]) =>
                          setEditingScene({ ...editingScene, durationSeconds: v })
                        }
                      />
                    </div>

                    {/* Text Overlays */}
                    <div className="space-y-2">
                      <div className="flex items-center justify-between">
                        <Label>Text Overlays</Label>
                        <Button
                          size="sm"
                          variant="outline"
                          onClick={() => setShowTextOverlayDialog(true)}
                        >
                          <Plus className="h-3 w-3 mr-1" />
                          Add
                        </Button>
                      </div>
                      {editingScene.textOverlays && editingScene.textOverlays.length > 0 ? (
                        <div className="space-y-2">
                          {editingScene.textOverlays.map((overlay, i) => (
                            <div
                              key={i}
                              className="flex items-center gap-2 p-2 rounded border bg-background"
                            >
                              <Type className="h-4 w-4 text-muted-foreground flex-shrink-0" />
                              <span className="flex-1 text-sm truncate">{overlay.text}</span>
                              <Button
                                size="icon"
                                variant="ghost"
                                className="h-6 w-6"
                                onClick={() => handleRemoveTextOverlay(i)}
                              >
                                <Trash2 className="h-3 w-3" />
                              </Button>
                            </div>
                          ))}
                        </div>
                      ) : (
                        <p className="text-sm text-muted-foreground">No text overlays added</p>
                      )}
                    </div>
                  </>
                ) : (
                  <div className="text-center py-8">
                    <p className="text-muted-foreground">Select a scene to edit</p>
                  </div>
                )}
              </TabsContent>

              <TabsContent value="media" className="mt-0 space-y-4">
                {currentScene ? (
                  <>
                    {/* Background Image */}
                    <div className="space-y-2">
                      <Label>Background Image</Label>
                      <Input
                        placeholder="Enter image URL..."
                        value={editingScene.backgroundImageUrl || ''}
                        onChange={(e) =>
                          setEditingScene({ ...editingScene, backgroundImageUrl: e.target.value })
                        }
                      />
                      <Button variant="outline" className="w-full gap-2">
                        <Image className="h-4 w-4" />
                        Upload Image
                      </Button>
                    </div>

                    {/* Background Video */}
                    <div className="space-y-2">
                      <Label>Background Video</Label>
                      <Input
                        placeholder="Enter video URL..."
                        value={editingScene.backgroundVideoUrl || ''}
                        onChange={(e) =>
                          setEditingScene({ ...editingScene, backgroundVideoUrl: e.target.value })
                        }
                      />
                      <Button variant="outline" className="w-full gap-2">
                        <Video className="h-4 w-4" />
                        Upload Video
                      </Button>
                    </div>

                    {/* AI Media Generation */}
                    <Card className="bg-gradient-to-br from-purple-50 to-blue-50 dark:from-purple-950/20 dark:to-blue-950/20 border-0">
                      <CardContent className="p-4">
                        <div className="flex items-center gap-3 mb-3">
                          <Wand2 className="h-5 w-5 text-purple-500" />
                          <span className="font-medium">AI Generate</span>
                        </div>
                        <p className="text-sm text-muted-foreground mb-3">
                          Generate backgrounds using AI based on your script
                        </p>
                        <Button size="sm" className="w-full gap-2">
                          <Sparkles className="h-4 w-4" />
                          Generate Background
                        </Button>
                      </CardContent>
                    </Card>
                  </>
                ) : (
                  <div className="text-center py-8">
                    <p className="text-muted-foreground">Select a scene to edit</p>
                  </div>
                )}
              </TabsContent>

              <TabsContent value="style" className="mt-0 space-y-4">
                {currentScene ? (
                  <>
                    {/* Transition */}
                    <div className="space-y-2">
                      <Label>Transition</Label>
                      <Select
                        value={editingScene.transitionType || 'FADE'}
                        onValueChange={(v) =>
                          setEditingScene({ ...editingScene, transitionType: v })
                        }
                      >
                        <SelectTrigger>
                          <SelectValue />
                        </SelectTrigger>
                        <SelectContent>
                          {TRANSITION_TYPES.map((t) => (
                            <SelectItem key={t.value} value={t.value}>
                              {t.label}
                            </SelectItem>
                          ))}
                        </SelectContent>
                      </Select>
                    </div>

                    {/* Transition Duration */}
                    <div className="space-y-2">
                      <div className="flex items-center justify-between">
                        <Label>Transition Duration</Label>
                        <span className="text-sm text-muted-foreground">
                          {(editingScene.transitionDurationMs || 500) / 1000}s
                        </span>
                      </div>
                      <Slider
                        value={[editingScene.transitionDurationMs || 500]}
                        min={100}
                        max={2000}
                        step={100}
                        onValueChange={([v]) =>
                          setEditingScene({ ...editingScene, transitionDurationMs: v })
                        }
                      />
                    </div>

                    {/* Avatar Settings */}
                    {currentScene.avatarId && (
                      <div className="space-y-2">
                        <Label>Avatar Position</Label>
                        <Select defaultValue="bottom-right">
                          <SelectTrigger>
                            <SelectValue />
                          </SelectTrigger>
                          <SelectContent>
                            <SelectItem value="bottom-left">Bottom Left</SelectItem>
                            <SelectItem value="bottom-right">Bottom Right</SelectItem>
                            <SelectItem value="bottom-center">Bottom Center</SelectItem>
                            <SelectItem value="top-left">Top Left</SelectItem>
                            <SelectItem value="top-right">Top Right</SelectItem>
                            <SelectItem value="full">Full Screen</SelectItem>
                          </SelectContent>
                        </Select>
                      </div>
                    )}
                  </>
                ) : (
                  <div className="text-center py-8">
                    <p className="text-muted-foreground">Select a scene to edit</p>
                  </div>
                )}
              </TabsContent>
            </div>
          </Tabs>

          {/* Save Button */}
          {currentScene && (
            <div className="p-4 border-t">
              <Button
                className="w-full"
                onClick={handleUpdateScene}
                disabled={updateScene.isPending}
              >
                {updateScene.isPending ? 'Saving...' : 'Save Changes'}
              </Button>
            </div>
          )}
        </div>
      </div>

      {/* Add Scene Dialog */}
      <Dialog open={showAddSceneDialog} onOpenChange={setShowAddSceneDialog}>
        <DialogContent>
          <DialogHeader>
            <DialogTitle>Add New Scene</DialogTitle>
            <DialogDescription>
              Add a new scene to your video project
            </DialogDescription>
          </DialogHeader>
          <div className="py-4">
            <p className="text-sm text-muted-foreground">
              A new scene will be added at the end of the timeline. You can then customize its
              content, media, and style.
            </p>
          </div>
          <DialogFooter>
            <Button variant="outline" onClick={() => setShowAddSceneDialog(false)}>
              Cancel
            </Button>
            <Button onClick={handleAddScene} disabled={addScene.isPending}>
              {addScene.isPending ? 'Adding...' : 'Add Scene'}
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>

      {/* Add Text Overlay Dialog */}
      <Dialog open={showTextOverlayDialog} onOpenChange={setShowTextOverlayDialog}>
        <DialogContent>
          <DialogHeader>
            <DialogTitle>Add Text Overlay</DialogTitle>
            <DialogDescription>Add text that appears over the video</DialogDescription>
          </DialogHeader>
          <div className="space-y-4 py-4">
            <div className="space-y-2">
              <Label>Text</Label>
              <Input
                placeholder="Enter overlay text..."
                value={newTextOverlay.text}
                onChange={(e) => setNewTextOverlay({ ...newTextOverlay, text: e.target.value })}
              />
            </div>
            <div className="grid grid-cols-2 gap-4">
              <div className="space-y-2">
                <Label>Position X (%)</Label>
                <Slider
                  value={[newTextOverlay.x]}
                  min={0}
                  max={100}
                  onValueChange={([v]) => setNewTextOverlay({ ...newTextOverlay, x: v })}
                />
              </div>
              <div className="space-y-2">
                <Label>Position Y (%)</Label>
                <Slider
                  value={[newTextOverlay.y]}
                  min={0}
                  max={100}
                  onValueChange={([v]) => setNewTextOverlay({ ...newTextOverlay, y: v })}
                />
              </div>
            </div>
            <div className="grid grid-cols-2 gap-4">
              <div className="space-y-2">
                <Label>Font Size</Label>
                <Input
                  type="number"
                  value={newTextOverlay.fontSize}
                  onChange={(e) =>
                    setNewTextOverlay({ ...newTextOverlay, fontSize: parseInt(e.target.value) })
                  }
                />
              </div>
              <div className="space-y-2">
                <Label>Color</Label>
                <Input
                  type="color"
                  value={newTextOverlay.fontColor}
                  onChange={(e) =>
                    setNewTextOverlay({ ...newTextOverlay, fontColor: e.target.value })
                  }
                />
              </div>
            </div>
            <div className="space-y-2">
              <Label>Animation</Label>
              <Select
                value={newTextOverlay.animation}
                onValueChange={(v) => setNewTextOverlay({ ...newTextOverlay, animation: v })}
              >
                <SelectTrigger>
                  <SelectValue />
                </SelectTrigger>
                <SelectContent>
                  {TEXT_ANIMATIONS.map((a) => (
                    <SelectItem key={a.value} value={a.value}>
                      {a.label}
                    </SelectItem>
                  ))}
                </SelectContent>
              </Select>
            </div>
          </div>
          <DialogFooter>
            <Button variant="outline" onClick={() => setShowTextOverlayDialog(false)}>
              Cancel
            </Button>
            <Button onClick={handleAddTextOverlay} disabled={!newTextOverlay.text}>
              Add Overlay
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>
    </div>
  );
}
