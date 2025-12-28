'use client';

import { useState, useMemo } from 'react';
import { motion } from 'framer-motion';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Skeleton } from '@/components/ui/skeleton';
import { Badge } from '@/components/ui/badge';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogHeader,
  DialogTitle,
  DialogTrigger,
} from '@/components/ui/dialog';
import {
  Calendar,
  ChevronLeft,
  ChevronRight,
  PlusCircle,
  Clock,
  Eye,
  Share2,
  Linkedin,
  Twitter,
  Facebook,
  Instagram,
  CheckCircle2,
  AlertCircle,
  XCircle,
  MoreHorizontal,
} from 'lucide-react';
import { usePostCalendar, useUpcomingPosts } from '@/hooks/useDistribution';
import { cn, formatNumber } from '@/lib/utils';
import type { SocialPost, SocialPlatform, PostCalendarDay } from '@/types/distribution';
import { format, startOfMonth, endOfMonth, eachDayOfInterval, addMonths, subMonths, isSameDay, isSameMonth, isToday, startOfWeek, endOfWeek } from 'date-fns';
import Link from 'next/link';

const platformIcons: Record<SocialPlatform, React.ComponentType<{ className?: string }>> = {
  linkedin: Linkedin,
  twitter: Twitter,
  facebook: Facebook,
  instagram: Instagram,
};

const platformColors: Record<SocialPlatform, string> = {
  linkedin: 'bg-[#0A66C2]',
  twitter: 'bg-[#1DA1F2]',
  facebook: 'bg-[#1877F2]',
  instagram: 'bg-gradient-to-br from-[#F58529] via-[#DD2A7B] to-[#8134AF]',
};

const statusConfig = {
  scheduled: { icon: Clock, color: 'text-blue-600', bg: 'bg-blue-100', label: 'Scheduled' },
  published: { icon: CheckCircle2, color: 'text-emerald-600', bg: 'bg-emerald-100', label: 'Published' },
  failed: { icon: XCircle, color: 'text-destructive', bg: 'bg-red-100', label: 'Failed' },
  draft: { icon: Eye, color: 'text-gray-600', bg: 'bg-gray-100', label: 'Draft' },
  publishing: { icon: Clock, color: 'text-amber-600', bg: 'bg-amber-100', label: 'Publishing' },
  cancelled: { icon: XCircle, color: 'text-gray-600', bg: 'bg-gray-100', label: 'Cancelled' },
};

function CalendarDay({
  day,
  posts,
  isCurrentMonth,
  onDayClick,
}: {
  day: Date;
  posts: SocialPost[];
  isCurrentMonth: boolean;
  onDayClick: (day: Date) => void;
}) {
  const dayPosts = posts.filter((post) => {
    const postDate = post.scheduledAt ? new Date(post.scheduledAt) : new Date(post.createdAt);
    return isSameDay(postDate, day);
  });

  const isCurrentDay = isToday(day);

  return (
    <motion.div
      whileHover={{ scale: 1.02 }}
      className={cn(
        'min-h-[100px] border rounded-lg p-2 transition-colors cursor-pointer',
        isCurrentMonth ? 'bg-card hover:bg-muted/50' : 'bg-muted/30 text-muted-foreground',
        isCurrentDay && 'ring-2 ring-primary',
      )}
      onClick={() => onDayClick(day)}
    >
      <div className="flex items-center justify-between mb-1">
        <span
          className={cn(
            'text-sm font-medium',
            isCurrentDay && 'h-6 w-6 rounded-full bg-primary text-primary-foreground flex items-center justify-center'
          )}
        >
          {format(day, 'd')}
        </span>
        {dayPosts.length > 0 && (
          <Badge variant="secondary" className="text-xs h-5">
            {dayPosts.length}
          </Badge>
        )}
      </div>
      <div className="space-y-1">
        {dayPosts.slice(0, 3).map((post) => {
          const Icon = platformIcons[post.platform] || Share2;
          const config = statusConfig[post.status] || statusConfig.draft;
          return (
            <div
              key={post.id}
              className={cn(
                'flex items-center gap-1 rounded px-1.5 py-0.5 text-xs truncate',
                config.bg
              )}
            >
              <Icon className={cn('h-3 w-3 flex-shrink-0', platformColors[post.platform]?.replace('bg-', 'text-').split(' ')[0] || 'text-gray-500')} />
              <span className="truncate">{post.content.slice(0, 20)}...</span>
            </div>
          );
        })}
        {dayPosts.length > 3 && (
          <p className="text-xs text-muted-foreground text-center">
            +{dayPosts.length - 3} more
          </p>
        )}
      </div>
    </motion.div>
  );
}

function PostCard({ post }: { post: SocialPost }) {
  const Icon = platformIcons[post.platform] || Share2;
  const config = statusConfig[post.status] || statusConfig.draft;
  const StatusIcon = config.icon;

  return (
    <div className="flex items-start gap-3 p-3 rounded-lg border bg-card hover:shadow-sm transition-shadow">
      <div className={cn('flex h-10 w-10 items-center justify-center rounded-lg text-white flex-shrink-0', platformColors[post.platform])}>
        <Icon className="h-5 w-5" />
      </div>
      <div className="flex-1 min-w-0">
        <div className="flex items-center gap-2 mb-1">
          <Badge variant="outline" className={cn('text-xs', config.bg, config.color)}>
            <StatusIcon className="h-3 w-3 mr-1" />
            {config.label}
          </Badge>
          {post.scheduledAt && (
            <span className="text-xs text-muted-foreground">
              {format(new Date(post.scheduledAt), 'h:mm a')}
            </span>
          )}
        </div>
        <p className="text-sm truncate">{post.content}</p>
        {post.hashtags && post.hashtags.length > 0 && (
          <div className="flex flex-wrap gap-1 mt-1">
            {post.hashtags.slice(0, 3).map((tag, i) => (
              <span key={i} className="text-xs text-primary">#{tag}</span>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}

export default function SocialCalendarPage() {
  const [currentMonth, setCurrentMonth] = useState(new Date());
  const [selectedDate, setSelectedDate] = useState<Date | null>(null);
  const [platformFilter, setPlatformFilter] = useState<string>('all');

  const startDate = format(startOfMonth(currentMonth), 'yyyy-MM-dd');
  const endDate = format(endOfMonth(currentMonth), 'yyyy-MM-dd');

  const { data: calendarData, isLoading } = usePostCalendar(startDate, endDate, platformFilter !== 'all' ? platformFilter : undefined);

  const calendarDays = useMemo(() => {
    const monthStart = startOfMonth(currentMonth);
    const monthEnd = endOfMonth(currentMonth);
    const calStart = startOfWeek(monthStart);
    const calEnd = endOfWeek(monthEnd);
    return eachDayOfInterval({ start: calStart, end: calEnd });
  }, [currentMonth]);

  const allPosts = useMemo(() => {
    if (!calendarData?.days) return [];
    return calendarData.days.flatMap((day) => day.posts || []);
  }, [calendarData]);

  const selectedDayPosts = useMemo(() => {
    if (!selectedDate) return [];
    return allPosts.filter((post) => {
      const postDate = post.scheduledAt ? new Date(post.scheduledAt) : new Date(post.createdAt);
      return isSameDay(postDate, selectedDate);
    });
  }, [selectedDate, allPosts]);

  const goToPreviousMonth = () => setCurrentMonth(subMonths(currentMonth, 1));
  const goToNextMonth = () => setCurrentMonth(addMonths(currentMonth, 1));
  const goToToday = () => setCurrentMonth(new Date());

  return (
    <div className="space-y-8">
      {/* Page Header */}
      <motion.div
        initial={{ opacity: 0, y: -10 }}
        animate={{ opacity: 1, y: 0 }}
        className="flex flex-col gap-4 md:flex-row md:items-center md:justify-between"
      >
        <div>
          <h1 className="text-3xl font-bold tracking-tight">Content Calendar</h1>
          <p className="text-muted-foreground">
            View and manage your scheduled social posts
          </p>
        </div>
        <div className="flex gap-2">
          <Select value={platformFilter} onValueChange={setPlatformFilter}>
            <SelectTrigger className="w-[140px]">
              <SelectValue placeholder="All platforms" />
            </SelectTrigger>
            <SelectContent>
              <SelectItem value="all">All platforms</SelectItem>
              <SelectItem value="linkedin">LinkedIn</SelectItem>
              <SelectItem value="twitter">Twitter</SelectItem>
              <SelectItem value="facebook">Facebook</SelectItem>
              <SelectItem value="instagram">Instagram</SelectItem>
            </SelectContent>
          </Select>
          <Button asChild>
            <Link href="/distribution/compose">
              <PlusCircle className="mr-2 h-4 w-4" />
              Create Post
            </Link>
          </Button>
        </div>
      </motion.div>

      {/* Stats */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.05 }}
        className="grid gap-4 md:grid-cols-4"
      >
        {isLoading ? (
          Array.from({ length: 4 }).map((_, i) => (
            <Skeleton key={i} className="h-20" />
          ))
        ) : (
          [
            {
              label: 'Scheduled',
              value: calendarData?.totalScheduled || 0,
              icon: Clock,
              color: 'text-blue-600',
              bg: 'bg-blue-100',
            },
            {
              label: 'Published',
              value: calendarData?.totalPublished || 0,
              icon: CheckCircle2,
              color: 'text-emerald-600',
              bg: 'bg-emerald-100',
            },
            {
              label: 'Failed',
              value: calendarData?.totalFailed || 0,
              icon: AlertCircle,
              color: 'text-destructive',
              bg: 'bg-red-100',
            },
            {
              label: 'Total Posts',
              value: allPosts.length,
              icon: Share2,
              color: 'text-purple-600',
              bg: 'bg-purple-100',
            },
          ].map((stat) => (
            <Card key={stat.label}>
              <CardContent className="p-4">
                <div className="flex items-center gap-3">
                  <div className={cn('flex h-10 w-10 items-center justify-center rounded-lg', stat.bg)}>
                    <stat.icon className={cn('h-5 w-5', stat.color)} />
                  </div>
                  <div>
                    <p className="text-xs text-muted-foreground">{stat.label}</p>
                    <p className="text-2xl font-bold">{stat.value}</p>
                  </div>
                </div>
              </CardContent>
            </Card>
          ))
        )}
      </motion.div>

      <div className="grid gap-6 lg:grid-cols-4">
        {/* Calendar */}
        <div className="lg:col-span-3">
          <motion.div
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: 0.1 }}
          >
            <Card>
              <CardHeader className="pb-2">
                <div className="flex items-center justify-between">
                  <div className="flex items-center gap-4">
                    <Button variant="outline" size="icon" onClick={goToPreviousMonth}>
                      <ChevronLeft className="h-4 w-4" />
                    </Button>
                    <h2 className="text-lg font-semibold min-w-[160px] text-center">
                      {format(currentMonth, 'MMMM yyyy')}
                    </h2>
                    <Button variant="outline" size="icon" onClick={goToNextMonth}>
                      <ChevronRight className="h-4 w-4" />
                    </Button>
                  </div>
                  <Button variant="outline" size="sm" onClick={goToToday}>
                    Today
                  </Button>
                </div>
              </CardHeader>
              <CardContent>
                {isLoading ? (
                  <div className="grid grid-cols-7 gap-2">
                    {Array.from({ length: 35 }).map((_, i) => (
                      <Skeleton key={i} className="h-24" />
                    ))}
                  </div>
                ) : (
                  <>
                    {/* Day Headers */}
                    <div className="grid grid-cols-7 gap-2 mb-2">
                      {['Sun', 'Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat'].map((day) => (
                        <div
                          key={day}
                          className="text-center text-sm font-medium text-muted-foreground py-2"
                        >
                          {day}
                        </div>
                      ))}
                    </div>
                    {/* Calendar Grid */}
                    <div className="grid grid-cols-7 gap-2">
                      {calendarDays.map((day) => (
                        <CalendarDay
                          key={day.toISOString()}
                          day={day}
                          posts={allPosts}
                          isCurrentMonth={isSameMonth(day, currentMonth)}
                          onDayClick={setSelectedDate}
                        />
                      ))}
                    </div>
                  </>
                )}
              </CardContent>
            </Card>
          </motion.div>
        </div>

        {/* Side Panel */}
        <div className="space-y-6">
          {/* Selected Day Posts */}
          <motion.div
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: 0.15 }}
          >
            <Card>
              <CardHeader className="pb-2">
                <CardTitle className="text-base">
                  {selectedDate
                    ? format(selectedDate, 'EEEE, MMM d')
                    : 'Select a day'}
                </CardTitle>
                <CardDescription>
                  {selectedDate
                    ? `${selectedDayPosts.length} post${selectedDayPosts.length !== 1 ? 's' : ''}`
                    : 'Click on a day to view posts'}
                </CardDescription>
              </CardHeader>
              <CardContent>
                {selectedDate ? (
                  selectedDayPosts.length > 0 ? (
                    <div className="space-y-3">
                      {selectedDayPosts.map((post) => (
                        <PostCard key={post.id} post={post} />
                      ))}
                    </div>
                  ) : (
                    <div className="text-center py-6">
                      <Calendar className="h-8 w-8 text-muted-foreground mx-auto mb-2" />
                      <p className="text-sm text-muted-foreground">No posts on this day</p>
                      <Button variant="link" size="sm" asChild className="mt-1">
                        <Link href="/distribution/compose">Schedule a post</Link>
                      </Button>
                    </div>
                  )
                ) : (
                  <div className="text-center py-6">
                    <Calendar className="h-8 w-8 text-muted-foreground mx-auto mb-2" />
                    <p className="text-sm text-muted-foreground">
                      Select a day to view scheduled posts
                    </p>
                  </div>
                )}
              </CardContent>
            </Card>
          </motion.div>

          {/* Platform Breakdown */}
          {calendarData?.byPlatform && calendarData.byPlatform.length > 0 && (
            <motion.div
              initial={{ opacity: 0, y: 10 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ delay: 0.2 }}
            >
              <Card>
                <CardHeader className="pb-2">
                  <CardTitle className="text-base">By Platform</CardTitle>
                </CardHeader>
                <CardContent>
                  <div className="space-y-3">
                    {calendarData.byPlatform.map((platform) => {
                      const Icon = platformIcons[platform.platform] || Share2;
                      const total = platform.scheduled + platform.published;
                      return (
                        <div key={platform.platform} className="flex items-center justify-between">
                          <div className="flex items-center gap-2">
                            <Icon className={cn('h-4 w-4', platformColors[platform.platform]?.replace('bg-', 'text-').split(' ')[0])} />
                            <span className="text-sm capitalize">{platform.platform}</span>
                          </div>
                          <div className="flex items-center gap-2 text-xs">
                            <Badge variant="outline" className="bg-blue-50 text-blue-700">
                              {platform.scheduled} scheduled
                            </Badge>
                            <Badge variant="outline" className="bg-emerald-50 text-emerald-700">
                              {platform.published} published
                            </Badge>
                          </div>
                        </div>
                      );
                    })}
                  </div>
                </CardContent>
              </Card>
            </motion.div>
          )}
        </div>
      </div>
    </div>
  );
}
