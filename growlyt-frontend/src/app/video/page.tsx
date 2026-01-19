'use client';

import { useState } from 'react';
import { motion } from 'framer-motion';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { PageLayout } from '@/components/layouts/page-layout';
import { Badge } from '@/components/ui/badge';
import { Progress } from '@/components/ui/progress';
import { Skeleton } from '@/components/ui/skeleton';
import {
  Video,
  Play,
  Users,
  Mic,
  Sparkles,
  ArrowRight,
  Plus,
  Clock,
  Eye,
  ThumbsUp,
  TrendingUp,
  Zap,
  Film,
  Clapperboard,
  Settings,
  BarChart3,
  Upload,
} from 'lucide-react';
import { useRouter } from 'next/navigation';
import {
  useVideoStats,
  useRecentVideoProjects,
  useVideoAnalytics,
  useAvatars,
  useVoices,
} from '@/hooks/useVideo';

export default function VideoDashboardPage() {
  const router = useRouter();

  const { data: stats, isLoading: statsLoading } = useVideoStats();
  const { data: recentProjects, isLoading: projectsLoading } = useRecentVideoProjects(5);
  const { data: analytics, isLoading: analyticsLoading } = useVideoAnalytics('30d');
  const { data: avatars } = useAvatars();
  const { data: voices } = useVoices();

  const quickActions = [
    {
      id: 'create-video',
      title: 'Create AI Video',
      description: 'Generate a professional video with AI avatars',
      icon: Video,
      color: 'from-purple-500 to-indigo-500',
      bgColor: 'bg-gradient-to-br from-purple-50 to-indigo-50 dark:from-purple-950/30 dark:to-indigo-950/30',
      href: '/video/create',
      recommended: true,
    },
    {
      id: 'short-form',
      title: 'Short-Form Studio',
      description: 'Create TikToks, Reels & Shorts',
      icon: Zap,
      color: 'from-pink-500 to-rose-500',
      bgColor: 'bg-gradient-to-br from-pink-50 to-rose-50 dark:from-pink-950/30 dark:to-rose-950/30',
      href: '/video/shorts',
    },
    {
      id: 'avatar-studio',
      title: 'Avatar Studio',
      description: 'Manage and create AI avatars',
      icon: Users,
      color: 'from-blue-500 to-cyan-500',
      bgColor: 'bg-gradient-to-br from-blue-50 to-cyan-50 dark:from-blue-950/30 dark:to-cyan-950/30',
      href: '/video/avatars',
    },
    {
      id: 'voice-studio',
      title: 'Voice Studio',
      description: 'Clone voices and manage TTS profiles',
      icon: Mic,
      color: 'from-emerald-500 to-teal-500',
      bgColor: 'bg-gradient-to-br from-emerald-50 to-teal-50 dark:from-emerald-950/30 dark:to-teal-950/30',
      href: '/video/voices',
    },
  ];

  const statusColors: Record<string, string> = {
    DRAFT: 'bg-gray-100 text-gray-700 dark:bg-gray-800 dark:text-gray-300',
    PENDING: 'bg-yellow-100 text-yellow-700 dark:bg-yellow-900/30 dark:text-yellow-400',
    GENERATING: 'bg-blue-100 text-blue-700 dark:bg-blue-900/30 dark:text-blue-400',
    READY: 'bg-green-100 text-green-700 dark:bg-green-900/30 dark:text-green-400',
    PUBLISHED: 'bg-purple-100 text-purple-700 dark:bg-purple-900/30 dark:text-purple-400',
    FAILED: 'bg-red-100 text-red-700 dark:bg-red-900/30 dark:text-red-400',
  };

  return (
    <PageLayout
      title="Video Studio"
      description="Create AI-powered videos with talking avatars, voice cloning, and automatic lip-sync"
      actions={
        <Button
          onClick={() => router.push('/video/create')}
          className="gap-2 bg-gradient-to-r from-purple-500 to-indigo-500 hover:from-purple-600 hover:to-indigo-600"
        >
          <Plus className="h-4 w-4" />
          Create Video
        </Button>
      }
    >
      {/* Stats Overview */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        className="grid gap-4 md:grid-cols-4"
      >
        {statsLoading ? (
          Array.from({ length: 4 }).map((_, i) => (
            <Card key={i}>
              <CardContent className="p-4">
                <Skeleton className="h-8 w-24 mb-2" />
                <Skeleton className="h-4 w-16" />
              </CardContent>
            </Card>
          ))
        ) : (
          <>
            <Card>
              <CardContent className="p-4">
                <div className="flex items-center gap-3">
                  <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-purple-100 dark:bg-purple-900/30">
                    <Video className="h-5 w-5 text-purple-600 dark:text-purple-400" />
                  </div>
                  <div>
                    <p className="text-2xl font-bold">{stats?.totalProjects || 0}</p>
                    <p className="text-sm text-muted-foreground">Total Videos</p>
                  </div>
                </div>
              </CardContent>
            </Card>
            <Card>
              <CardContent className="p-4">
                <div className="flex items-center gap-3">
                  <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-green-100 dark:bg-green-900/30">
                    <Play className="h-5 w-5 text-green-600 dark:text-green-400" />
                  </div>
                  <div>
                    <p className="text-2xl font-bold">{stats?.readyProjects || 0}</p>
                    <p className="text-sm text-muted-foreground">Ready to Publish</p>
                  </div>
                </div>
              </CardContent>
            </Card>
            <Card>
              <CardContent className="p-4">
                <div className="flex items-center gap-3">
                  <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-blue-100 dark:bg-blue-900/30">
                    <Users className="h-5 w-5 text-blue-600 dark:text-blue-400" />
                  </div>
                  <div>
                    <p className="text-2xl font-bold">{avatars?.length || 0}</p>
                    <p className="text-sm text-muted-foreground">Avatars</p>
                  </div>
                </div>
              </CardContent>
            </Card>
            <Card>
              <CardContent className="p-4">
                <div className="flex items-center gap-3">
                  <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-emerald-100 dark:bg-emerald-900/30">
                    <Mic className="h-5 w-5 text-emerald-600 dark:text-emerald-400" />
                  </div>
                  <div>
                    <p className="text-2xl font-bold">{voices?.length || 0}</p>
                    <p className="text-sm text-muted-foreground">Voice Profiles</p>
                  </div>
                </div>
              </CardContent>
            </Card>
          </>
        )}
      </motion.div>

      {/* Quick Actions */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.1 }}
        className="grid gap-4 md:grid-cols-4"
      >
        {quickActions.map((action, index) => (
          <motion.div
            key={action.id}
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: 0.1 + index * 0.05 }}
          >
            <Card
              className={`cursor-pointer hover:shadow-lg transition-all duration-300 ${action.bgColor} border-0 group`}
              onClick={() => router.push(action.href)}
            >
              {action.recommended && (
                <div className="absolute top-2 right-2">
                  <Badge className="bg-gradient-to-r from-purple-500 to-indigo-500 text-white border-0">
                    <Sparkles className="h-3 w-3 mr-1" />
                    Recommended
                  </Badge>
                </div>
              )}
              <CardContent className="p-5">
                <div className={`flex h-12 w-12 items-center justify-center rounded-xl bg-gradient-to-br ${action.color} mb-3 shadow-lg shadow-black/10`}>
                  <action.icon className="h-6 w-6 text-white" />
                </div>
                <h3 className="font-semibold text-lg mb-1">{action.title}</h3>
                <p className="text-sm text-muted-foreground">{action.description}</p>
                <div className="flex items-center mt-3 text-sm font-medium text-primary opacity-0 group-hover:opacity-100 transition-opacity">
                  Get started
                  <ArrowRight className="h-4 w-4 ml-1 group-hover:translate-x-1 transition-transform" />
                </div>
              </CardContent>
            </Card>
          </motion.div>
        ))}
      </motion.div>

      {/* Recent Projects & Analytics */}
      <div className="grid gap-6 lg:grid-cols-3">
        {/* Recent Projects */}
        <motion.div
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.2 }}
          className="lg:col-span-2"
        >
          <Card>
            <CardHeader className="flex flex-row items-center justify-between">
              <div>
                <CardTitle className="flex items-center gap-2">
                  <Clapperboard className="h-5 w-5" />
                  Recent Projects
                </CardTitle>
                <CardDescription>Your latest video projects</CardDescription>
              </div>
              <Button variant="outline" size="sm" onClick={() => router.push('/video/projects')}>
                View All
              </Button>
            </CardHeader>
            <CardContent>
              {projectsLoading ? (
                <div className="space-y-4">
                  {Array.from({ length: 3 }).map((_, i) => (
                    <div key={i} className="flex items-center gap-4">
                      <Skeleton className="h-16 w-24 rounded-lg" />
                      <div className="flex-1 space-y-2">
                        <Skeleton className="h-4 w-48" />
                        <Skeleton className="h-3 w-24" />
                      </div>
                    </div>
                  ))}
                </div>
              ) : recentProjects && recentProjects.length > 0 ? (
                <div className="space-y-4">
                  {recentProjects.map((project) => (
                    <div
                      key={project.id}
                      className="flex items-center gap-4 p-3 rounded-lg hover:bg-muted/50 cursor-pointer transition-colors"
                      onClick={() => router.push(`/video/projects/${project.id}`)}
                    >
                      <div className="h-16 w-24 rounded-lg bg-muted flex items-center justify-center overflow-hidden">
                        {project.thumbnailUrl ? (
                          <img
                            src={project.thumbnailUrl}
                            alt={project.title}
                            className="h-full w-full object-cover"
                          />
                        ) : (
                          <Film className="h-6 w-6 text-muted-foreground" />
                        )}
                      </div>
                      <div className="flex-1 min-w-0">
                        <div className="flex items-center gap-2">
                          <h4 className="font-medium truncate">{project.title}</h4>
                          <Badge className={statusColors[project.status] || statusColors.DRAFT}>
                            {project.status}
                          </Badge>
                        </div>
                        <div className="flex items-center gap-4 mt-1 text-sm text-muted-foreground">
                          <span className="flex items-center gap-1">
                            <Clock className="h-3 w-3" />
                            {project.actualDurationSeconds
                              ? `${Math.floor(project.actualDurationSeconds / 60)}:${(project.actualDurationSeconds % 60).toString().padStart(2, '0')}`
                              : 'N/A'}
                          </span>
                          <span>{project.videoType?.replace('_', ' ')}</span>
                        </div>
                      </div>
                      {project.status === 'GENERATING' && (
                        <div className="w-24">
                          <Progress value={50} className="h-1" />
                        </div>
                      )}
                    </div>
                  ))}
                </div>
              ) : (
                <div className="text-center py-8">
                  <Film className="h-12 w-12 text-muted-foreground mx-auto mb-3" />
                  <p className="text-muted-foreground mb-4">No video projects yet</p>
                  <Button onClick={() => router.push('/video/create')}>
                    <Plus className="h-4 w-4 mr-2" />
                    Create Your First Video
                  </Button>
                </div>
              )}
            </CardContent>
          </Card>
        </motion.div>

        {/* Analytics Summary */}
        <motion.div
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.3 }}
        >
          <Card>
            <CardHeader>
              <CardTitle className="flex items-center gap-2">
                <BarChart3 className="h-5 w-5" />
                Performance
              </CardTitle>
              <CardDescription>Last 30 days</CardDescription>
            </CardHeader>
            <CardContent>
              {analyticsLoading ? (
                <div className="space-y-4">
                  {Array.from({ length: 4 }).map((_, i) => (
                    <div key={i} className="flex items-center justify-between">
                      <Skeleton className="h-4 w-20" />
                      <Skeleton className="h-6 w-16" />
                    </div>
                  ))}
                </div>
              ) : analytics ? (
                <div className="space-y-4">
                  <div className="flex items-center justify-between">
                    <div className="flex items-center gap-2 text-muted-foreground">
                      <Eye className="h-4 w-4" />
                      <span>Total Views</span>
                    </div>
                    <span className="font-semibold">
                      {(analytics.overview?.totalViews || 0).toLocaleString()}
                    </span>
                  </div>
                  <div className="flex items-center justify-between">
                    <div className="flex items-center gap-2 text-muted-foreground">
                      <ThumbsUp className="h-4 w-4" />
                      <span>Total Likes</span>
                    </div>
                    <span className="font-semibold">
                      {(analytics.overview?.totalLikes || 0).toLocaleString()}
                    </span>
                  </div>
                  <div className="flex items-center justify-between">
                    <div className="flex items-center gap-2 text-muted-foreground">
                      <Clock className="h-4 w-4" />
                      <span>Watch Time</span>
                    </div>
                    <span className="font-semibold">
                      {(analytics.overview?.totalWatchTimeHours || 0).toFixed(1)}h
                    </span>
                  </div>
                  <div className="flex items-center justify-between">
                    <div className="flex items-center gap-2 text-muted-foreground">
                      <TrendingUp className="h-4 w-4" />
                      <span>Engagement</span>
                    </div>
                    <span className="font-semibold">
                      {(analytics.overview?.avgEngagementRate || 0).toFixed(1)}%
                    </span>
                  </div>
                  <div className="pt-4 border-t">
                    <Button
                      variant="outline"
                      className="w-full"
                      onClick={() => router.push('/video/analytics')}
                    >
                      View Full Analytics
                    </Button>
                  </div>
                </div>
              ) : (
                <div className="text-center py-6">
                  <BarChart3 className="h-8 w-8 text-muted-foreground mx-auto mb-2" />
                  <p className="text-sm text-muted-foreground">No analytics data yet</p>
                </div>
              )}
            </CardContent>
          </Card>
        </motion.div>
      </div>

      {/* Bottom Actions */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.4 }}
        className="grid gap-4 md:grid-cols-3"
      >
        <Card
          className="cursor-pointer hover:shadow-md transition-all group"
          onClick={() => router.push('/video/publish')}
        >
          <CardContent className="p-4 flex items-center gap-4">
            <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-orange-100 dark:bg-orange-900/30">
              <Upload className="h-5 w-5 text-orange-600 dark:text-orange-400" />
            </div>
            <div className="flex-1">
              <h4 className="font-medium group-hover:text-primary transition-colors">
                Publish Videos
              </h4>
              <p className="text-sm text-muted-foreground">
                Distribute to YouTube, TikTok, Instagram
              </p>
            </div>
            <ArrowRight className="h-4 w-4 text-muted-foreground group-hover:translate-x-1 transition-transform" />
          </CardContent>
        </Card>

        <Card
          className="cursor-pointer hover:shadow-md transition-all group"
          onClick={() => router.push('/video/lipsync')}
        >
          <CardContent className="p-4 flex items-center gap-4">
            <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-cyan-100 dark:bg-cyan-900/30">
              <Sparkles className="h-5 w-5 text-cyan-600 dark:text-cyan-400" />
            </div>
            <div className="flex-1">
              <h4 className="font-medium group-hover:text-primary transition-colors">
                Lip-Sync Studio
              </h4>
              <p className="text-sm text-muted-foreground">
                Photo-to-video and translation dubbing
              </p>
            </div>
            <ArrowRight className="h-4 w-4 text-muted-foreground group-hover:translate-x-1 transition-transform" />
          </CardContent>
        </Card>

        <Card
          className="cursor-pointer hover:shadow-md transition-all group"
          onClick={() => router.push('/video/settings')}
        >
          <CardContent className="p-4 flex items-center gap-4">
            <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-gray-100 dark:bg-gray-800">
              <Settings className="h-5 w-5 text-gray-600 dark:text-gray-400" />
            </div>
            <div className="flex-1">
              <h4 className="font-medium group-hover:text-primary transition-colors">
                Provider Settings
              </h4>
              <p className="text-sm text-muted-foreground">
                Configure AI providers and API keys
              </p>
            </div>
            <ArrowRight className="h-4 w-4 text-muted-foreground group-hover:translate-x-1 transition-transform" />
          </CardContent>
        </Card>
      </motion.div>
    </PageLayout>
  );
}
