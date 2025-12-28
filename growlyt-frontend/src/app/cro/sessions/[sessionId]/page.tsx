'use client';

import { useState, useRef, useEffect } from 'react';
import { useParams, useRouter } from 'next/navigation';
import { motion } from 'framer-motion';
import {
  ArrowLeft,
  Play,
  Pause,
  SkipBack,
  SkipForward,
  FastForward,
  Maximize2,
  Minimize2,
  Star,
  Tag,
  Download,
  Share2,
  AlertTriangle,
  CheckCircle2,
  MousePointer2,
  Scroll,
  Keyboard,
  XCircle,
  Monitor,
  Smartphone,
  Tablet,
  Clock,
  Layers,
  MapPin,
  Chrome,
  Globe,
  Eye,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import { Slider } from '@/components/ui/slider';
import { Input } from '@/components/ui/input';
import {
  Tooltip,
  TooltipContent,
  TooltipProvider,
  TooltipTrigger,
} from '@/components/ui/tooltip';
import {
  Sheet,
  SheetContent,
  SheetDescription,
  SheetHeader,
  SheetTitle,
  SheetTrigger,
} from '@/components/ui/sheet';
import { useSessionRecording, useSessionEvents, useToggleSessionStar, useUpdateSessionTags } from '@/hooks/useCro';
import { cn, formatDuration, formatDate } from '@/lib/utils';
import type { SessionEvent, SessionEventType, DeviceType } from '@/types/cro';

// Seed data for demo
const SEED_SESSION = {
  id: 's1',
  websiteId: 'website-1',
  visitorId: 'v-abc123def456',
  sessionId: 'sess-xyz789',
  startedAt: new Date(Date.now() - 1800000).toISOString(),
  endedAt: new Date().toISOString(),
  durationSeconds: 285,
  pageCount: 8,
  entryPage: '/pricing',
  exitPage: '/checkout',
  deviceType: 'DESKTOP' as DeviceType,
  browser: 'Chrome',
  os: 'macOS',
  country: 'United States',
  city: 'San Francisco',
  converted: true,
  conversionValue: 99.00,
  frustrationScore: 32,
  isStarred: false,
  tags: ['high-value', 'new-visitor'],
  metadata: { referrer: 'google.com', campaign: 'summer-sale' },
  eventCount: 156,
};

const SEED_EVENTS: SessionEvent[] = [
  { id: 'e1', recordingId: 's1', timestamp: new Date(Date.now() - 280000).toISOString(), eventType: 'NAVIGATION', pageUrl: '/pricing', metadata: { title: 'Pricing' } },
  { id: 'e2', recordingId: 's1', timestamp: new Date(Date.now() - 275000).toISOString(), eventType: 'SCROLL', scrollTop: 400 },
  { id: 'e3', recordingId: 's1', timestamp: new Date(Date.now() - 270000).toISOString(), eventType: 'CLICK', x: 580, y: 320, targetElement: 'button.cta', targetText: 'Start Free Trial' },
  { id: 'e4', recordingId: 's1', timestamp: new Date(Date.now() - 265000).toISOString(), eventType: 'NAVIGATION', pageUrl: '/signup', metadata: { title: 'Sign Up' } },
  { id: 'e5', recordingId: 's1', timestamp: new Date(Date.now() - 260000).toISOString(), eventType: 'FORM_INTERACTION', targetElement: 'input[name="email"]' },
  { id: 'e6', recordingId: 's1', timestamp: new Date(Date.now() - 250000).toISOString(), eventType: 'KEY_PRESS', targetElement: 'input[name="email"]' },
  { id: 'e7', recordingId: 's1', timestamp: new Date(Date.now() - 240000).toISOString(), eventType: 'CLICK', x: 620, y: 480, targetElement: 'button[type="submit"]', targetText: 'Create Account' },
  { id: 'e8', recordingId: 's1', timestamp: new Date(Date.now() - 230000).toISOString(), eventType: 'CLICK', x: 620, y: 480, targetElement: 'button[type="submit"]', targetText: 'Create Account' },
  { id: 'e9', recordingId: 's1', timestamp: new Date(Date.now() - 225000).toISOString(), eventType: 'CLICK', x: 620, y: 480, targetElement: 'button[type="submit"]', targetText: 'Create Account' },
  { id: 'e10', recordingId: 's1', timestamp: new Date(Date.now() - 220000).toISOString(), eventType: 'ERROR', errorMessage: 'Email already exists', targetElement: 'form.signup' },
  { id: 'e11', recordingId: 's1', timestamp: new Date(Date.now() - 200000).toISOString(), eventType: 'NAVIGATION', pageUrl: '/checkout', metadata: { title: 'Checkout' } },
  { id: 'e12', recordingId: 's1', timestamp: new Date(Date.now() - 180000).toISOString(), eventType: 'FORM_INTERACTION', targetElement: 'input[name="card"]' },
  { id: 'e13', recordingId: 's1', timestamp: new Date(Date.now() - 150000).toISOString(), eventType: 'CLICK', x: 700, y: 600, targetElement: 'button.checkout', targetText: 'Complete Purchase' },
  { id: 'e14', recordingId: 's1', timestamp: new Date(Date.now() - 100000).toISOString(), eventType: 'NAVIGATION', pageUrl: '/thank-you', metadata: { title: 'Thank You' } },
  { id: 'e15', recordingId: 's1', timestamp: new Date(Date.now() - 50000).toISOString(), eventType: 'CUSTOM', metadata: { event: 'conversion', value: 99.00 } },
];

const PLAYBACK_SPEEDS = [0.5, 1, 1.5, 2, 4];

export default function SessionPlayerPage() {
  const params = useParams();
  const router = useRouter();
  const sessionId = params.sessionId as string;

  // Playback state
  const [isPlaying, setIsPlaying] = useState(false);
  const [currentTime, setCurrentTime] = useState(0);
  const [playbackSpeed, setPlaybackSpeed] = useState(1);
  const [isFullscreen, setIsFullscreen] = useState(false);
  const [showEventPanel, setShowEventPanel] = useState(true);

  // Tag input state
  const [tagInput, setTagInput] = useState('');

  // Use seed data
  const session = SEED_SESSION;
  const events = SEED_EVENTS;
  const isLoading = false;

  // Mutations
  const toggleStar = useToggleSessionStar();
  const updateTags = useUpdateSessionTags();

  // Calculate current event based on playback time
  const currentEventIndex = events.findIndex((event, index) => {
    const eventTime = (new Date(event.timestamp).getTime() - new Date(session.startedAt).getTime()) / 1000;
    const nextEventTime = events[index + 1]
      ? (new Date(events[index + 1].timestamp).getTime() - new Date(session.startedAt).getTime()) / 1000
      : session.durationSeconds;
    return currentTime >= eventTime && currentTime < nextEventTime;
  });

  // Playback timer
  useEffect(() => {
    let interval: NodeJS.Timeout;
    if (isPlaying && currentTime < (session?.durationSeconds || 0)) {
      interval = setInterval(() => {
        setCurrentTime(prev => {
          const next = prev + (0.1 * playbackSpeed);
          if (next >= (session?.durationSeconds || 0)) {
            setIsPlaying(false);
            return session?.durationSeconds || 0;
          }
          return next;
        });
      }, 100);
    }
    return () => clearInterval(interval);
  }, [isPlaying, playbackSpeed, session?.durationSeconds]);

  const handleAddTag = () => {
    if (tagInput.trim() && session) {
      const newTags = [...(session.tags || []), tagInput.trim()];
      updateTags.mutate({ sessionId, tags: newTags });
      setTagInput('');
    }
  };

  const handleRemoveTag = (tag: string) => {
    if (session) {
      const newTags = (session.tags || []).filter(t => t !== tag);
      updateTags.mutate({ sessionId, tags: newTags });
    }
  };

  const jumpToEvent = (eventIndex: number) => {
    const event = events[eventIndex];
    if (event && session) {
      const eventTime = (new Date(event.timestamp).getTime() - new Date(session.startedAt).getTime()) / 1000;
      setCurrentTime(eventTime);
    }
  };

  const skipForward = () => {
    setCurrentTime(prev => Math.min(prev + 10, session?.durationSeconds || 0));
  };

  const skipBackward = () => {
    setCurrentTime(prev => Math.max(prev - 10, 0));
  };

  if (isLoading) {
    return <SessionPlayerSkeleton />;
  }

  if (!session) {
    return (
      <div className="flex items-center justify-center min-h-[60vh]">
        <div className="text-center">
          <AlertTriangle className="h-12 w-12 mx-auto text-muted-foreground mb-4" />
          <h2 className="text-lg font-semibold">Session not found</h2>
          <Button className="mt-4" onClick={() => router.push('/cro')}>
            Back to CRO
          </Button>
        </div>
      </div>
    );
  }

  const DeviceIcon = session.deviceType === 'MOBILE' ? Smartphone :
    session.deviceType === 'TABLET' ? Tablet : Monitor;

  return (
    <div className="flex-1 flex flex-col h-[calc(100vh-64px)]">
      {/* Header */}
      <div className="border-b bg-card/50 backdrop-blur-sm px-6 py-4">
        <div className="flex items-center justify-between">
          <div className="flex items-center gap-4">
            <Button variant="ghost" size="icon" onClick={() => router.push('/cro')}>
              <ArrowLeft className="h-4 w-4" />
            </Button>
            <div>
              <div className="flex items-center gap-2">
                <h1 className="text-lg font-semibold">Session Recording</h1>
                <Badge variant="outline" className="font-mono text-xs">
                  {session.visitorId.substring(0, 12)}...
                </Badge>
                {session.converted && (
                  <Badge className="bg-green-600">
                    <CheckCircle2 className="h-3 w-3 mr-1" />
                    Converted
                  </Badge>
                )}
                {session.frustrationScore >= 50 && (
                  <Badge variant="destructive">
                    <AlertTriangle className="h-3 w-3 mr-1" />
                    Frustrated
                  </Badge>
                )}
              </div>
              <div className="flex items-center gap-4 text-sm text-muted-foreground mt-1">
                <span className="flex items-center gap-1">
                  <DeviceIcon className="h-3 w-3" />
                  {session.deviceType}
                </span>
                <span className="flex items-center gap-1">
                  <Chrome className="h-3 w-3" />
                  {session.browser}
                </span>
                <span className="flex items-center gap-1">
                  <MapPin className="h-3 w-3" />
                  {session.city}, {session.country}
                </span>
                <span className="flex items-center gap-1">
                  <Clock className="h-3 w-3" />
                  {formatDuration(session.durationSeconds || 0)}
                </span>
                <span className="flex items-center gap-1">
                  <Layers className="h-3 w-3" />
                  {session.pageCount} pages
                </span>
              </div>
            </div>
          </div>
          <div className="flex items-center gap-2">
            <TooltipProvider>
              <Tooltip>
                <TooltipTrigger asChild>
                  <Button
                    variant={session.isStarred ? 'default' : 'outline'}
                    size="icon"
                    onClick={() => toggleStar.mutate(sessionId)}
                  >
                    <Star className={cn("h-4 w-4", session.isStarred && "fill-current")} />
                  </Button>
                </TooltipTrigger>
                <TooltipContent>
                  {session.isStarred ? 'Remove star' : 'Star this session'}
                </TooltipContent>
              </Tooltip>
            </TooltipProvider>

            <Sheet>
              <SheetTrigger asChild>
                <Button variant="outline" size="icon">
                  <Tag className="h-4 w-4" />
                </Button>
              </SheetTrigger>
              <SheetContent>
                <SheetHeader>
                  <SheetTitle>Session Tags</SheetTitle>
                  <SheetDescription>Add tags to organize and filter sessions</SheetDescription>
                </SheetHeader>
                <div className="mt-4 space-y-4">
                  <div className="flex gap-2">
                    <Input
                      placeholder="Add a tag..."
                      value={tagInput}
                      onChange={(e) => setTagInput(e.target.value)}
                      onKeyDown={(e) => e.key === 'Enter' && handleAddTag()}
                    />
                    <Button onClick={handleAddTag}>Add</Button>
                  </div>
                  <div className="flex flex-wrap gap-2">
                    {session.tags?.map((tag) => (
                      <Badge
                        key={tag}
                        variant="secondary"
                        className="cursor-pointer"
                        onClick={() => handleRemoveTag(tag)}
                      >
                        {tag}
                        <XCircle className="h-3 w-3 ml-1" />
                      </Badge>
                    ))}
                  </div>
                </div>
              </SheetContent>
            </Sheet>

            <Button variant="outline" size="icon">
              <Share2 className="h-4 w-4" />
            </Button>
            <Button variant="outline" size="icon">
              <Download className="h-4 w-4" />
            </Button>
          </div>
        </div>
      </div>

      {/* Main Content */}
      <div className="flex-1 flex overflow-hidden">
        {/* Player */}
        <div className="flex-1 flex flex-col bg-muted/30">
          {/* Video Player Area */}
          <div className="flex-1 flex items-center justify-center p-6">
            <div className={cn(
              "relative bg-white rounded-lg shadow-xl overflow-hidden transition-all",
              isFullscreen ? "w-full h-full" : "w-[900px] h-[600px]"
            )}>
              {/* Simulated browser viewport */}
              <div className="absolute inset-0 flex flex-col">
                {/* Browser chrome */}
                <div className="h-8 bg-gray-100 border-b flex items-center px-3 gap-2">
                  <div className="flex gap-1.5">
                    <div className="w-3 h-3 rounded-full bg-red-400" />
                    <div className="w-3 h-3 rounded-full bg-yellow-400" />
                    <div className="w-3 h-3 rounded-full bg-green-400" />
                  </div>
                  <div className="flex-1 mx-8">
                    <div className="h-5 bg-white rounded-md flex items-center px-2 text-xs text-muted-foreground">
                      <Globe className="h-3 w-3 mr-1" />
                      {events[currentEventIndex]?.pageUrl || session.entryPage}
                    </div>
                  </div>
                </div>

                {/* Page content simulation */}
                <div className="flex-1 bg-gray-50 relative">
                  {/* Cursor indicator */}
                  {events[currentEventIndex]?.x && events[currentEventIndex]?.y && (
                    <motion.div
                      className="absolute z-10"
                      initial={false}
                      animate={{
                        left: events[currentEventIndex].x,
                        top: events[currentEventIndex].y - 32, // offset for browser chrome
                      }}
                      transition={{ type: 'spring', stiffness: 200, damping: 30 }}
                    >
                      <MousePointer2 className="h-5 w-5 text-primary fill-primary/30" />
                      {events[currentEventIndex]?.eventType === 'CLICK' && (
                        <motion.div
                          className="absolute inset-0 rounded-full bg-primary/30"
                          initial={{ scale: 0 }}
                          animate={{ scale: 2, opacity: 0 }}
                          transition={{ duration: 0.5 }}
                        />
                      )}
                    </motion.div>
                  )}

                  {/* Placeholder content */}
                  <div className="absolute inset-0 flex items-center justify-center">
                    <div className="text-center text-muted-foreground">
                      <Eye className="h-12 w-12 mx-auto mb-4 opacity-30" />
                      <p className="text-lg font-medium">Session Playback</p>
                      <p className="text-sm">Viewing: {events[currentEventIndex]?.pageUrl || session.entryPage}</p>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>

          {/* Playback Controls */}
          <div className="border-t bg-card px-6 py-4">
            {/* Progress bar */}
            <div className="mb-4">
              <Slider
                value={[currentTime]}
                max={session.durationSeconds || 1}
                step={0.1}
                onValueChange={([value]) => setCurrentTime(value)}
                className="cursor-pointer"
              />
              <div className="flex justify-between text-xs text-muted-foreground mt-1">
                <span>{formatDuration(Math.floor(currentTime))}</span>
                <span>{formatDuration(session.durationSeconds || 0)}</span>
              </div>
            </div>

            {/* Controls */}
            <div className="flex items-center justify-between">
              <div className="flex items-center gap-2">
                <Button variant="outline" size="icon" onClick={skipBackward}>
                  <SkipBack className="h-4 w-4" />
                </Button>
                <Button
                  size="icon"
                  onClick={() => setIsPlaying(!isPlaying)}
                >
                  {isPlaying ? (
                    <Pause className="h-4 w-4" />
                  ) : (
                    <Play className="h-4 w-4" />
                  )}
                </Button>
                <Button variant="outline" size="icon" onClick={skipForward}>
                  <SkipForward className="h-4 w-4" />
                </Button>

                <div className="flex items-center gap-1 ml-4">
                  <FastForward className="h-4 w-4 text-muted-foreground" />
                  {PLAYBACK_SPEEDS.map((speed) => (
                    <Button
                      key={speed}
                      variant={playbackSpeed === speed ? 'default' : 'ghost'}
                      size="sm"
                      className="h-7 px-2"
                      onClick={() => setPlaybackSpeed(speed)}
                    >
                      {speed}x
                    </Button>
                  ))}
                </div>
              </div>

              <div className="flex items-center gap-2">
                <Button
                  variant="outline"
                  size="sm"
                  onClick={() => setShowEventPanel(!showEventPanel)}
                >
                  Events
                </Button>
                <Button
                  variant="outline"
                  size="icon"
                  onClick={() => setIsFullscreen(!isFullscreen)}
                >
                  {isFullscreen ? (
                    <Minimize2 className="h-4 w-4" />
                  ) : (
                    <Maximize2 className="h-4 w-4" />
                  )}
                </Button>
              </div>
            </div>
          </div>
        </div>

        {/* Event Panel */}
        {showEventPanel && (
          <div className="w-80 border-l bg-card overflow-hidden flex flex-col">
            <div className="p-4 border-b">
              <h3 className="font-semibold">Event Timeline</h3>
              <p className="text-sm text-muted-foreground">{events.length} events recorded</p>
            </div>
            <div className="flex-1 overflow-y-auto">
              {events.map((event, index) => {
                const eventTime = (new Date(event.timestamp).getTime() - new Date(session.startedAt).getTime()) / 1000;
                const isActive = index === currentEventIndex;

                return (
                  <button
                    key={event.id}
                    className={cn(
                      "w-full p-3 text-left border-b hover:bg-accent/50 transition-colors",
                      isActive && "bg-accent"
                    )}
                    onClick={() => jumpToEvent(index)}
                  >
                    <div className="flex items-start gap-3">
                      <div className="pt-0.5">
                        <EventIcon eventType={event.eventType} />
                      </div>
                      <div className="flex-1 min-w-0">
                        <div className="flex items-center justify-between">
                          <span className="font-medium text-sm capitalize">
                            {event.eventType.toLowerCase().replace('_', ' ')}
                          </span>
                          <span className="text-xs text-muted-foreground">
                            {formatDuration(Math.floor(eventTime))}
                          </span>
                        </div>
                        {event.targetElement && (
                          <p className="text-xs text-muted-foreground truncate font-mono">
                            {event.targetElement}
                          </p>
                        )}
                        {event.targetText && (
                          <p className="text-xs text-muted-foreground truncate">
                            "{event.targetText}"
                          </p>
                        )}
                        {event.errorMessage && (
                          <p className="text-xs text-red-500 truncate">
                            {event.errorMessage}
                          </p>
                        )}
                        {event.pageUrl && (
                          <p className="text-xs text-primary truncate">
                            {event.pageUrl}
                          </p>
                        )}
                      </div>
                    </div>
                  </button>
                );
              })}
            </div>
          </div>
        )}
      </div>
    </div>
  );
}

function EventIcon({ eventType }: { eventType: SessionEventType }) {
  const iconClass = "h-4 w-4";

  switch (eventType) {
    case 'CLICK':
      return <MousePointer2 className={cn(iconClass, "text-blue-500")} />;
    case 'SCROLL':
      return <Scroll className={cn(iconClass, "text-gray-500")} />;
    case 'KEY_PRESS':
      return <Keyboard className={cn(iconClass, "text-purple-500")} />;
    case 'NAVIGATION':
      return <Globe className={cn(iconClass, "text-green-500")} />;
    case 'FORM_INTERACTION':
      return <Tag className={cn(iconClass, "text-orange-500")} />;
    case 'ERROR':
      return <XCircle className={cn(iconClass, "text-red-500")} />;
    case 'CUSTOM':
      return <CheckCircle2 className={cn(iconClass, "text-primary")} />;
    default:
      return <Eye className={cn(iconClass, "text-muted-foreground")} />;
  }
}

function SessionPlayerSkeleton() {
  return (
    <div className="flex-1 flex flex-col h-[calc(100vh-64px)]">
      <div className="border-b px-6 py-4">
        <div className="flex items-center gap-4">
          <Skeleton className="h-10 w-10 rounded" />
          <div className="space-y-2">
            <Skeleton className="h-5 w-64" />
            <Skeleton className="h-4 w-48" />
          </div>
        </div>
      </div>
      <div className="flex-1 flex">
        <div className="flex-1 flex items-center justify-center">
          <Skeleton className="w-[900px] h-[600px] rounded-lg" />
        </div>
        <div className="w-80 border-l">
          <div className="p-4 border-b">
            <Skeleton className="h-5 w-32" />
          </div>
          <div className="p-4 space-y-3">
            {Array(10).fill(0).map((_, i) => (
              <Skeleton key={i} className="h-16 w-full" />
            ))}
          </div>
        </div>
      </div>
    </div>
  );
}
