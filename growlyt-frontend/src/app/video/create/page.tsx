'use client';

import { useState } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { useRouter } from 'next/navigation';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Textarea } from '@/components/ui/textarea';
import { RadioGroup, RadioGroupItem } from '@/components/ui/radio-group';
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from '@/components/ui/select';
import { PageLayout } from '@/components/layouts/page-layout';
import { Badge } from '@/components/ui/badge';
import { Progress } from '@/components/ui/progress';
import { Skeleton } from '@/components/ui/skeleton';
import {
  Video,
  Users,
  Mic,
  FileText,
  Sparkles,
  ArrowLeft,
  ArrowRight,
  Check,
  Play,
  Clock,
  Wand2,
  Upload,
  Image as ImageIcon,
} from 'lucide-react';
import {
  useAvatars,
  useVoices,
  useCreateVideoProject,
  useStartVideoGeneration,
  useVideoGenerationStatus,
} from '@/hooks/useVideo';

type WizardStep = 'type' | 'content' | 'avatar' | 'voice' | 'settings' | 'generate';

const VIDEO_TYPES = [
  {
    id: 'TALKING_HEAD',
    name: 'Talking Head',
    description: 'Avatar presents content directly to camera',
    icon: Users,
    recommended: true,
  },
  {
    id: 'EXPLAINER',
    name: 'Explainer',
    description: 'Educational content with visuals and narration',
    icon: FileText,
  },
  {
    id: 'PRODUCT_DEMO',
    name: 'Product Demo',
    description: 'Showcase products with avatar presentation',
    icon: Play,
  },
  {
    id: 'TUTORIAL',
    name: 'Tutorial',
    description: 'Step-by-step instructional content',
    icon: Wand2,
  },
];

const VIDEO_FORMATS = [
  { id: 'LANDSCAPE', name: 'Landscape (16:9)', description: 'YouTube, website embeds' },
  { id: 'PORTRAIT', name: 'Portrait (9:16)', description: 'TikTok, Reels, Shorts' },
  { id: 'SQUARE', name: 'Square (1:1)', description: 'Social media feeds' },
];

export default function CreateVideoPage() {
  const router = useRouter();
  const [step, setStep] = useState<WizardStep>('type');
  const [formData, setFormData] = useState({
    title: '',
    videoType: '',
    videoFormat: 'LANDSCAPE',
    script: '',
    avatarId: '',
    voiceId: '',
    targetDurationSeconds: 60,
    resolution: '1080p',
    backgroundMusicUrl: '',
  });
  const [generatingProjectId, setGeneratingProjectId] = useState<string | null>(null);

  const { data: avatars, isLoading: avatarsLoading } = useAvatars();
  const { data: voices, isLoading: voicesLoading } = useVoices();
  const createProject = useCreateVideoProject();
  const startGeneration = useStartVideoGeneration();
  const { data: generationStatus } = useVideoGenerationStatus(generatingProjectId, {
    refetchInterval: generatingProjectId ? 2000 : undefined,
  });

  const steps: { id: WizardStep; name: string; icon: React.ComponentType<{ className?: string }> }[] = [
    { id: 'type', name: 'Video Type', icon: Video },
    { id: 'content', name: 'Content', icon: FileText },
    { id: 'avatar', name: 'Avatar', icon: Users },
    { id: 'voice', name: 'Voice', icon: Mic },
    { id: 'settings', name: 'Settings', icon: Sparkles },
    { id: 'generate', name: 'Generate', icon: Play },
  ];

  const currentStepIndex = steps.findIndex((s) => s.id === step);
  const progress = ((currentStepIndex + 1) / steps.length) * 100;

  const canProceed = () => {
    switch (step) {
      case 'type':
        return !!formData.videoType;
      case 'content':
        return !!formData.title && !!formData.script;
      case 'avatar':
        return !!formData.avatarId;
      case 'voice':
        return !!formData.voiceId;
      case 'settings':
        return true;
      default:
        return true;
    }
  };

  const handleNext = () => {
    const stepOrder: WizardStep[] = ['type', 'content', 'avatar', 'voice', 'settings', 'generate'];
    const currentIndex = stepOrder.indexOf(step);
    if (currentIndex < stepOrder.length - 1) {
      setStep(stepOrder[currentIndex + 1]);
    }
  };

  const handleBack = () => {
    const stepOrder: WizardStep[] = ['type', 'content', 'avatar', 'voice', 'settings', 'generate'];
    const currentIndex = stepOrder.indexOf(step);
    if (currentIndex > 0) {
      setStep(stepOrder[currentIndex - 1]);
    }
  };

  const handleCreateAndGenerate = async () => {
    try {
      const project = await createProject.mutateAsync({
        title: formData.title,
        videoType: formData.videoType,
        videoFormat: formData.videoFormat,
        script: formData.script,
        avatarId: formData.avatarId,
        voiceId: formData.voiceId,
        targetDurationSeconds: formData.targetDurationSeconds,
        resolution: formData.resolution,
        backgroundMusicUrl: formData.backgroundMusicUrl || undefined,
      });

      setGeneratingProjectId(project.id);
      await startGeneration.mutateAsync(project.id);
    } catch (error) {
      console.error('Failed to create video:', error);
    }
  };

  const selectedAvatar = avatars?.find((a) => a.id === formData.avatarId);
  const selectedVoice = voices?.find((v) => v.id === formData.voiceId);

  return (
    <PageLayout
      title="Create AI Video"
      description="Generate professional videos with AI avatars"
      actions={
        <Button variant="outline" onClick={() => router.push('/video')}>
          <ArrowLeft className="h-4 w-4 mr-2" />
          Back to Dashboard
        </Button>
      }
    >
      {/* Progress Bar */}
      <div className="mb-8">
        <div className="flex items-center justify-between mb-4">
          {steps.map((s, index) => (
            <div
              key={s.id}
              className={`flex items-center ${index < steps.length - 1 ? 'flex-1' : ''}`}
            >
              <button
                onClick={() => index <= currentStepIndex && setStep(s.id)}
                className={`flex items-center gap-2 px-3 py-2 rounded-lg transition-colors ${
                  s.id === step
                    ? 'bg-primary text-primary-foreground'
                    : index < currentStepIndex
                      ? 'bg-primary/20 text-primary cursor-pointer hover:bg-primary/30'
                      : 'bg-muted text-muted-foreground'
                }`}
                disabled={index > currentStepIndex}
              >
                <s.icon className="h-4 w-4" />
                <span className="hidden sm:inline text-sm font-medium">{s.name}</span>
              </button>
              {index < steps.length - 1 && (
                <div
                  className={`flex-1 h-0.5 mx-2 ${
                    index < currentStepIndex ? 'bg-primary' : 'bg-muted'
                  }`}
                />
              )}
            </div>
          ))}
        </div>
        <Progress value={progress} className="h-1" />
      </div>

      {/* Step Content */}
      <AnimatePresence mode="wait">
        <motion.div
          key={step}
          initial={{ opacity: 0, x: 20 }}
          animate={{ opacity: 1, x: 0 }}
          exit={{ opacity: 0, x: -20 }}
          transition={{ duration: 0.2 }}
        >
          {/* Step 1: Video Type */}
          {step === 'type' && (
            <div className="space-y-6">
              <div>
                <h2 className="text-2xl font-semibold mb-2">Choose Video Type</h2>
                <p className="text-muted-foreground">
                  Select the style of video you want to create
                </p>
              </div>
              <div className="grid gap-4 md:grid-cols-2">
                {VIDEO_TYPES.map((type) => (
                  <Card
                    key={type.id}
                    className={`cursor-pointer transition-all ${
                      formData.videoType === type.id
                        ? 'ring-2 ring-primary border-primary'
                        : 'hover:shadow-md'
                    }`}
                    onClick={() => setFormData({ ...formData, videoType: type.id })}
                  >
                    <CardContent className="p-6">
                      <div className="flex items-start gap-4">
                        <div
                          className={`flex h-12 w-12 items-center justify-center rounded-lg ${
                            formData.videoType === type.id
                              ? 'bg-primary text-primary-foreground'
                              : 'bg-muted'
                          }`}
                        >
                          <type.icon className="h-6 w-6" />
                        </div>
                        <div className="flex-1">
                          <div className="flex items-center gap-2">
                            <h3 className="font-semibold">{type.name}</h3>
                            {type.recommended && (
                              <Badge variant="secondary">Recommended</Badge>
                            )}
                          </div>
                          <p className="text-sm text-muted-foreground mt-1">
                            {type.description}
                          </p>
                        </div>
                        {formData.videoType === type.id && (
                          <Check className="h-5 w-5 text-primary" />
                        )}
                      </div>
                    </CardContent>
                  </Card>
                ))}
              </div>
            </div>
          )}

          {/* Step 2: Content */}
          {step === 'content' && (
            <div className="space-y-6 max-w-2xl">
              <div>
                <h2 className="text-2xl font-semibold mb-2">Add Your Content</h2>
                <p className="text-muted-foreground">
                  Write your script or let AI generate one for you
                </p>
              </div>
              <div className="space-y-4">
                <div className="space-y-2">
                  <Label htmlFor="title">Video Title</Label>
                  <Input
                    id="title"
                    placeholder="Enter a title for your video"
                    value={formData.title}
                    onChange={(e) => setFormData({ ...formData, title: e.target.value })}
                  />
                </div>
                <div className="space-y-2">
                  <div className="flex items-center justify-between">
                    <Label htmlFor="script">Script</Label>
                    <Button variant="ghost" size="sm" className="gap-1">
                      <Sparkles className="h-3 w-3" />
                      Generate with AI
                    </Button>
                  </div>
                  <Textarea
                    id="script"
                    placeholder="Write your video script here..."
                    className="min-h-[200px]"
                    value={formData.script}
                    onChange={(e) => setFormData({ ...formData, script: e.target.value })}
                  />
                  <p className="text-xs text-muted-foreground">
                    {formData.script.split(/\s+/).filter(Boolean).length} words |
                    Estimated duration: {Math.ceil(formData.script.split(/\s+/).filter(Boolean).length / 150)} min
                  </p>
                </div>
              </div>
            </div>
          )}

          {/* Step 3: Avatar */}
          {step === 'avatar' && (
            <div className="space-y-6">
              <div>
                <h2 className="text-2xl font-semibold mb-2">Choose Your Avatar</h2>
                <p className="text-muted-foreground">
                  Select an AI avatar to present your content
                </p>
              </div>
              {avatarsLoading ? (
                <div className="grid gap-4 md:grid-cols-3 lg:grid-cols-4">
                  {Array.from({ length: 8 }).map((_, i) => (
                    <Card key={i}>
                      <CardContent className="p-4">
                        <Skeleton className="h-32 w-full rounded-lg mb-3" />
                        <Skeleton className="h-4 w-24" />
                      </CardContent>
                    </Card>
                  ))}
                </div>
              ) : (
                <div className="grid gap-4 md:grid-cols-3 lg:grid-cols-4">
                  {avatars?.map((avatar) => (
                    <Card
                      key={avatar.id}
                      className={`cursor-pointer transition-all ${
                        formData.avatarId === avatar.id
                          ? 'ring-2 ring-primary border-primary'
                          : 'hover:shadow-md'
                      }`}
                      onClick={() => setFormData({ ...formData, avatarId: avatar.id })}
                    >
                      <CardContent className="p-4">
                        <div className="relative">
                          <div className="h-32 rounded-lg bg-muted flex items-center justify-center overflow-hidden">
                            {avatar.thumbnailUrl ? (
                              <img
                                src={avatar.thumbnailUrl}
                                alt={avatar.name}
                                className="h-full w-full object-cover"
                              />
                            ) : (
                              <Users className="h-10 w-10 text-muted-foreground" />
                            )}
                          </div>
                          {formData.avatarId === avatar.id && (
                            <div className="absolute top-2 right-2">
                              <div className="h-6 w-6 rounded-full bg-primary flex items-center justify-center">
                                <Check className="h-4 w-4 text-primary-foreground" />
                              </div>
                            </div>
                          )}
                        </div>
                        <div className="mt-3">
                          <h4 className="font-medium">{avatar.name}</h4>
                          <div className="flex items-center gap-2 mt-1">
                            <Badge variant="outline" className="text-xs">
                              {avatar.type}
                            </Badge>
                            {avatar.gender && (
                              <span className="text-xs text-muted-foreground">{avatar.gender}</span>
                            )}
                          </div>
                        </div>
                      </CardContent>
                    </Card>
                  ))}
                </div>
              )}
            </div>
          )}

          {/* Step 4: Voice */}
          {step === 'voice' && (
            <div className="space-y-6">
              <div>
                <h2 className="text-2xl font-semibold mb-2">Select Voice</h2>
                <p className="text-muted-foreground">
                  Choose a voice profile for your video narration
                </p>
              </div>
              {voicesLoading ? (
                <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
                  {Array.from({ length: 6 }).map((_, i) => (
                    <Card key={i}>
                      <CardContent className="p-4">
                        <Skeleton className="h-12 w-12 rounded-lg mb-3" />
                        <Skeleton className="h-4 w-24 mb-2" />
                        <Skeleton className="h-3 w-32" />
                      </CardContent>
                    </Card>
                  ))}
                </div>
              ) : (
                <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
                  {voices?.map((voice) => (
                    <Card
                      key={voice.id}
                      className={`cursor-pointer transition-all ${
                        formData.voiceId === voice.id
                          ? 'ring-2 ring-primary border-primary'
                          : 'hover:shadow-md'
                      }`}
                      onClick={() => setFormData({ ...formData, voiceId: voice.id })}
                    >
                      <CardContent className="p-4">
                        <div className="flex items-start gap-4">
                          <div
                            className={`flex h-12 w-12 items-center justify-center rounded-lg ${
                              formData.voiceId === voice.id
                                ? 'bg-primary text-primary-foreground'
                                : 'bg-muted'
                            }`}
                          >
                            <Mic className="h-6 w-6" />
                          </div>
                          <div className="flex-1">
                            <div className="flex items-center justify-between">
                              <h4 className="font-medium">{voice.name}</h4>
                              {formData.voiceId === voice.id && (
                                <Check className="h-5 w-5 text-primary" />
                              )}
                            </div>
                            <div className="flex items-center gap-2 mt-1">
                              <Badge variant="outline" className="text-xs">
                                {voice.language}
                              </Badge>
                              {voice.gender && (
                                <span className="text-xs text-muted-foreground">{voice.gender}</span>
                              )}
                            </div>
                            {voice.sampleAudioUrl && (
                              <Button
                                variant="ghost"
                                size="sm"
                                className="mt-2 gap-1 h-7 px-2"
                                onClick={(e) => {
                                  e.stopPropagation();
                                  // Play sample audio
                                }}
                              >
                                <Play className="h-3 w-3" />
                                Preview
                              </Button>
                            )}
                          </div>
                        </div>
                      </CardContent>
                    </Card>
                  ))}
                </div>
              )}
            </div>
          )}

          {/* Step 5: Settings */}
          {step === 'settings' && (
            <div className="space-y-6 max-w-2xl">
              <div>
                <h2 className="text-2xl font-semibold mb-2">Video Settings</h2>
                <p className="text-muted-foreground">
                  Configure format, duration, and other options
                </p>
              </div>
              <div className="space-y-6">
                <div className="space-y-3">
                  <Label>Video Format</Label>
                  <RadioGroup
                    value={formData.videoFormat}
                    onValueChange={(value) => setFormData({ ...formData, videoFormat: value })}
                    className="grid gap-3 md:grid-cols-3"
                  >
                    {VIDEO_FORMATS.map((format) => (
                      <Label
                        key={format.id}
                        htmlFor={format.id}
                        className={`flex flex-col items-center p-4 rounded-lg border cursor-pointer transition-colors ${
                          formData.videoFormat === format.id
                            ? 'border-primary bg-primary/5'
                            : 'hover:bg-muted'
                        }`}
                      >
                        <RadioGroupItem value={format.id} id={format.id} className="sr-only" />
                        <div
                          className={`mb-2 rounded border-2 ${
                            format.id === 'LANDSCAPE'
                              ? 'w-16 h-9'
                              : format.id === 'PORTRAIT'
                                ? 'w-9 h-16'
                                : 'w-12 h-12'
                          } ${formData.videoFormat === format.id ? 'border-primary' : 'border-muted-foreground/30'}`}
                        />
                        <span className="font-medium text-sm">{format.name}</span>
                        <span className="text-xs text-muted-foreground">{format.description}</span>
                      </Label>
                    ))}
                  </RadioGroup>
                </div>

                <div className="grid gap-4 md:grid-cols-2">
                  <div className="space-y-2">
                    <Label htmlFor="duration">Target Duration (seconds)</Label>
                    <Input
                      id="duration"
                      type="number"
                      min={15}
                      max={600}
                      value={formData.targetDurationSeconds}
                      onChange={(e) =>
                        setFormData({
                          ...formData,
                          targetDurationSeconds: parseInt(e.target.value) || 60,
                        })
                      }
                    />
                  </div>
                  <div className="space-y-2">
                    <Label htmlFor="resolution">Resolution</Label>
                    <Select
                      value={formData.resolution}
                      onValueChange={(value) => setFormData({ ...formData, resolution: value })}
                    >
                      <SelectTrigger id="resolution">
                        <SelectValue />
                      </SelectTrigger>
                      <SelectContent>
                        <SelectItem value="720p">720p HD</SelectItem>
                        <SelectItem value="1080p">1080p Full HD</SelectItem>
                        <SelectItem value="4k">4K Ultra HD</SelectItem>
                      </SelectContent>
                    </Select>
                  </div>
                </div>
              </div>
            </div>
          )}

          {/* Step 6: Generate */}
          {step === 'generate' && (
            <div className="space-y-6 max-w-2xl mx-auto text-center">
              <div>
                <h2 className="text-2xl font-semibold mb-2">Ready to Generate</h2>
                <p className="text-muted-foreground">
                  Review your settings and generate your AI video
                </p>
              </div>

              {generatingProjectId ? (
                <Card>
                  <CardContent className="p-8">
                    <div className="space-y-6">
                      <div className="flex items-center justify-center">
                        <div className="h-16 w-16 rounded-full bg-primary/10 flex items-center justify-center animate-pulse">
                          <Sparkles className="h-8 w-8 text-primary" />
                        </div>
                      </div>
                      <div>
                        <h3 className="text-lg font-semibold mb-2">
                          {generationStatus?.status === 'COMPLETED'
                            ? 'Video Generated!'
                            : 'Generating Your Video...'}
                        </h3>
                        <p className="text-muted-foreground">
                          {generationStatus?.currentStep || 'Preparing...'}
                        </p>
                      </div>
                      <Progress value={generationStatus?.progress || 0} className="h-2" />
                      <p className="text-sm text-muted-foreground">
                        {generationStatus?.progress || 0}% complete
                      </p>
                      {generationStatus?.status === 'COMPLETED' && (
                        <Button onClick={() => router.push(`/video/projects/${generatingProjectId}`)}>
                          View Video
                        </Button>
                      )}
                    </div>
                  </CardContent>
                </Card>
              ) : (
                <Card>
                  <CardContent className="p-6">
                    <div className="space-y-4 text-left">
                      <div className="flex items-center justify-between py-2 border-b">
                        <span className="text-muted-foreground">Title</span>
                        <span className="font-medium">{formData.title}</span>
                      </div>
                      <div className="flex items-center justify-between py-2 border-b">
                        <span className="text-muted-foreground">Video Type</span>
                        <span className="font-medium">{formData.videoType.replace('_', ' ')}</span>
                      </div>
                      <div className="flex items-center justify-between py-2 border-b">
                        <span className="text-muted-foreground">Format</span>
                        <span className="font-medium">{formData.videoFormat}</span>
                      </div>
                      <div className="flex items-center justify-between py-2 border-b">
                        <span className="text-muted-foreground">Avatar</span>
                        <span className="font-medium">{selectedAvatar?.name || 'Not selected'}</span>
                      </div>
                      <div className="flex items-center justify-between py-2 border-b">
                        <span className="text-muted-foreground">Voice</span>
                        <span className="font-medium">{selectedVoice?.name || 'Not selected'}</span>
                      </div>
                      <div className="flex items-center justify-between py-2">
                        <span className="text-muted-foreground">Duration</span>
                        <span className="font-medium">{formData.targetDurationSeconds}s</span>
                      </div>
                    </div>
                  </CardContent>
                </Card>
              )}
            </div>
          )}
        </motion.div>
      </AnimatePresence>

      {/* Navigation Buttons */}
      <div className="flex items-center justify-between mt-8 pt-6 border-t">
        <Button
          variant="outline"
          onClick={handleBack}
          disabled={step === 'type' || !!generatingProjectId}
        >
          <ArrowLeft className="h-4 w-4 mr-2" />
          Back
        </Button>

        {step === 'generate' ? (
          !generatingProjectId && (
            <Button
              onClick={handleCreateAndGenerate}
              disabled={createProject.isPending || startGeneration.isPending}
              className="gap-2 bg-gradient-to-r from-purple-500 to-indigo-500 hover:from-purple-600 hover:to-indigo-600"
            >
              <Sparkles className="h-4 w-4" />
              {createProject.isPending || startGeneration.isPending
                ? 'Creating...'
                : 'Generate Video'}
            </Button>
          )
        ) : (
          <Button onClick={handleNext} disabled={!canProceed()}>
            Next
            <ArrowRight className="h-4 w-4 ml-2" />
          </Button>
        )}
      </div>
    </PageLayout>
  );
}
