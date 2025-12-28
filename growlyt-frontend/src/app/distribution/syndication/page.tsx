'use client';

import { useState } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Skeleton } from '@/components/ui/skeleton';
import { Badge } from '@/components/ui/badge';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogHeader,
  DialogTitle,
  DialogTrigger,
} from '@/components/ui/dialog';
import {
  ExternalLink,
  CheckCircle2,
  Clock,
  XCircle,
  AlertCircle,
  Send,
  Globe,
  Link2,
  Sparkles,
  TrendingUp,
  Users,
  FileText,
  Linkedin,
  BookOpen,
  MessageSquare,
} from 'lucide-react';
import {
  useSyndicationChannels,
  useSyndicationSummary,
  useSyndicationSubmissions,
  useHaroQueries,
} from '@/hooks/useDistribution';
import { cn, formatNumber } from '@/lib/utils';
import type { SyndicationChannel, SyndicationSubmission, SyndicationSubmissionStatus, SyndicationChannelType, HaroQuery } from '@/types/distribution';
import { format } from 'date-fns';

const channelTypeConfig: Record<SyndicationChannelType, {
  icon: React.ComponentType<{ className?: string }>;
  color: string;
  bg: string;
  label: string;
}> = {
  medium: { icon: BookOpen, color: 'text-[#00AB6C]', bg: 'bg-emerald-100', label: 'Medium' },
  linkedin_article: { icon: Linkedin, color: 'text-[#0A66C2]', bg: 'bg-blue-100', label: 'LinkedIn Article' },
  dev_to: { icon: FileText, color: 'text-gray-800', bg: 'bg-gray-100', label: 'Dev.to' },
  hashnode: { icon: FileText, color: 'text-blue-600', bg: 'bg-blue-100', label: 'Hashnode' },
  haro: { icon: MessageSquare, color: 'text-purple-600', bg: 'bg-purple-100', label: 'HARO' },
  custom: { icon: Globe, color: 'text-gray-600', bg: 'bg-gray-100', label: 'Custom' },
};

const statusConfig: Record<SyndicationSubmissionStatus, {
  label: string;
  color: string;
  bg: string;
  icon: React.ComponentType<{ className?: string }>;
}> = {
  pending: { label: 'Pending', color: 'text-amber-600', bg: 'bg-amber-100', icon: Clock },
  submitted: { label: 'Submitted', color: 'text-blue-600', bg: 'bg-blue-100', icon: Send },
  published: { label: 'Published', color: 'text-emerald-600', bg: 'bg-emerald-100', icon: CheckCircle2 },
  rejected: { label: 'Rejected', color: 'text-destructive', bg: 'bg-red-100', icon: XCircle },
  failed: { label: 'Failed', color: 'text-destructive', bg: 'bg-red-100', icon: AlertCircle },
};

function ChannelCard({ channel }: { channel: SyndicationChannel }) {
  const config = channelTypeConfig[channel.channelType] || channelTypeConfig.custom;
  const Icon = config.icon;

  return (
    <Card className="hover:shadow-md transition-shadow">
      <CardContent className="p-4">
        <div className="flex items-center gap-4">
          <div className={cn('flex h-12 w-12 items-center justify-center rounded-xl', config.bg)}>
            <Icon className={cn('h-6 w-6', config.color)} />
          </div>
          <div className="flex-1">
            <div className="flex items-center gap-2">
              <h3 className="font-semibold">{channel.name}</h3>
              {channel.isActive ? (
                <Badge variant="outline" className="bg-emerald-50 text-emerald-700 text-xs">
                  Active
                </Badge>
              ) : (
                <Badge variant="secondary" className="text-xs">Inactive</Badge>
              )}
            </div>
            <p className="text-sm text-muted-foreground">{config.label}</p>
            {channel.domainAuthority && (
              <p className="text-xs text-muted-foreground mt-1">
                DA: {channel.domainAuthority} | Reach: {formatNumber(channel.estimatedReach || 0)}
              </p>
            )}
          </div>
          <Button variant="ghost" size="sm" asChild>
            <a href={channel.websiteUrl} target="_blank" rel="noopener noreferrer">
              <ExternalLink className="h-4 w-4" />
            </a>
          </Button>
        </div>
      </CardContent>
    </Card>
  );
}

function SubmissionCard({ submission }: { submission: SyndicationSubmission }) {
  const config = statusConfig[submission.status];
  const StatusIcon = config.icon;
  const channelConfig = submission.channel
    ? channelTypeConfig[submission.channel.channelType as SyndicationChannelType]
    : channelTypeConfig.custom;
  const ChannelIcon = channelConfig?.icon || Globe;

  return (
    <motion.div
      initial={{ opacity: 0, y: 10 }}
      animate={{ opacity: 1, y: 0 }}
    >
      <Card className="hover:shadow-md transition-shadow">
        <CardContent className="p-4">
          <div className="flex items-start gap-4">
            <div className={cn('flex h-10 w-10 items-center justify-center rounded-lg', channelConfig?.bg || 'bg-gray-100')}>
              <ChannelIcon className={cn('h-5 w-5', channelConfig?.color || 'text-gray-600')} />
            </div>
            <div className="flex-1 min-w-0">
              <div className="flex items-center gap-2 mb-1">
                <h3 className="font-medium truncate">{submission.sourceTitle}</h3>
                <Badge variant="outline" className={cn('text-xs flex-shrink-0', config.bg, config.color)}>
                  <StatusIcon className="h-3 w-3 mr-1" />
                  {config.label}
                </Badge>
              </div>
              <p className="text-sm text-muted-foreground">
                {submission.channel?.name || 'Unknown channel'}
              </p>
              {submission.publishedUrl && (
                <a
                  href={submission.publishedUrl}
                  target="_blank"
                  rel="noopener noreferrer"
                  className="text-xs text-primary hover:underline flex items-center gap-1 mt-1"
                >
                  <Link2 className="h-3 w-3" />
                  View published
                </a>
              )}
              <div className="flex items-center gap-4 mt-2 text-xs text-muted-foreground">
                {submission.trafficGenerated > 0 && (
                  <span className="flex items-center gap-1">
                    <TrendingUp className="h-3 w-3" />
                    {formatNumber(submission.trafficGenerated)} visits
                  </span>
                )}
                {submission.backlinksGained > 0 && (
                  <span className="flex items-center gap-1">
                    <Link2 className="h-3 w-3" />
                    {submission.backlinksGained} backlinks
                  </span>
                )}
              </div>
            </div>
          </div>
        </CardContent>
      </Card>
    </motion.div>
  );
}

function HaroQueryCard({ query }: { query: HaroQuery }) {
  const hoursUntilDeadline = Math.max(0, Math.floor(
    (new Date(query.deadline).getTime() - Date.now()) / (1000 * 60 * 60)
  ));

  return (
    <Card className="hover:shadow-md transition-shadow">
      <CardContent className="p-4">
        <div className="space-y-3">
          <div className="flex items-start justify-between gap-4">
            <div>
              <Badge variant="secondary" className="mb-2 text-xs">
                {query.category}
              </Badge>
              <h3 className="font-medium">{query.subject}</h3>
              {query.outlet && (
                <p className="text-sm text-muted-foreground">{query.outlet}</p>
              )}
            </div>
            {query.relevanceScore && (
              <Badge variant="outline" className="flex-shrink-0">
                {Math.round(query.relevanceScore * 100)}% match
              </Badge>
            )}
          </div>
          <p className="text-sm text-muted-foreground line-clamp-2">{query.query}</p>
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-2 text-xs text-muted-foreground">
              <Clock className="h-3 w-3" />
              <span className={cn(hoursUntilDeadline < 12 && 'text-amber-600 font-medium')}>
                {hoursUntilDeadline}h until deadline
              </span>
            </div>
            <Button size="sm">
              Respond
            </Button>
          </div>
        </div>
      </CardContent>
    </Card>
  );
}

export default function SyndicationPage() {
  const [activeTab, setActiveTab] = useState('channels');

  const { data: channels, isLoading: isLoadingChannels } = useSyndicationChannels();
  const { data: summary, isLoading: isLoadingSummary } = useSyndicationSummary();
  const { data: submissionsData, isLoading: isLoadingSubmissions } = useSyndicationSubmissions();
  const { data: haroQueries, isLoading: isLoadingHaro } = useHaroQueries();

  const submissions = submissionsData?.content || [];

  return (
    <div className="space-y-8">
      {/* Page Header */}
      <motion.div
        initial={{ opacity: 0, y: -10 }}
        animate={{ opacity: 1, y: 0 }}
        className="flex flex-col gap-4 md:flex-row md:items-center md:justify-between"
      >
        <div>
          <h1 className="text-3xl font-bold tracking-tight">Content Syndication</h1>
          <p className="text-muted-foreground">
            Publish your content to Medium, LinkedIn, and respond to HARO queries
          </p>
        </div>
        <Button className="gap-2">
          <Send className="h-4 w-4" />
          Submit Content
        </Button>
      </motion.div>

      {/* Stats */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.05 }}
        className="grid gap-4 md:grid-cols-5"
      >
        {isLoadingSummary ? (
          Array.from({ length: 5 }).map((_, i) => (
            <Skeleton key={i} className="h-24" />
          ))
        ) : (
          [
            {
              label: 'Active Channels',
              value: summary?.activeChannels || 0,
              icon: Globe,
              color: 'text-blue-600',
              bg: 'bg-blue-100',
            },
            {
              label: 'Pending',
              value: summary?.pendingSubmissions || 0,
              icon: Clock,
              color: 'text-amber-600',
              bg: 'bg-amber-100',
            },
            {
              label: 'Published',
              value: summary?.publishedSubmissions || 0,
              icon: CheckCircle2,
              color: 'text-emerald-600',
              bg: 'bg-emerald-100',
            },
            {
              label: 'Traffic Generated',
              value: summary?.totalTrafficGenerated || 0,
              icon: TrendingUp,
              color: 'text-purple-600',
              bg: 'bg-purple-100',
            },
            {
              label: 'Backlinks',
              value: summary?.totalBacklinksGained || 0,
              icon: Link2,
              color: 'text-pink-600',
              bg: 'bg-pink-100',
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
                    <p className="text-2xl font-bold">{formatNumber(stat.value)}</p>
                  </div>
                </div>
              </CardContent>
            </Card>
          ))
        )}
      </motion.div>

      {/* Tabs */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.1 }}
      >
        <Tabs value={activeTab} onValueChange={setActiveTab}>
          <TabsList>
            <TabsTrigger value="channels">Channels</TabsTrigger>
            <TabsTrigger value="submissions">Submissions</TabsTrigger>
            <TabsTrigger value="haro">
              HARO
              {haroQueries && haroQueries.length > 0 && (
                <Badge variant="destructive" className="ml-2 h-5 px-1.5 text-xs">
                  {haroQueries.length}
                </Badge>
              )}
            </TabsTrigger>
          </TabsList>

          {/* Channels Tab */}
          <TabsContent value="channels" className="mt-6">
            {isLoadingChannels ? (
              <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
                {Array.from({ length: 6 }).map((_, i) => (
                  <Skeleton key={i} className="h-24" />
                ))}
              </div>
            ) : channels && channels.length > 0 ? (
              <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
                {channels.map((channel) => (
                  <ChannelCard key={channel.id} channel={channel} />
                ))}
              </div>
            ) : (
              <Card className="border-dashed">
                <CardContent className="flex flex-col items-center justify-center py-12">
                  <Globe className="h-12 w-12 text-muted-foreground mb-4" />
                  <h3 className="font-semibold text-lg mb-1">No channels configured</h3>
                  <p className="text-sm text-muted-foreground text-center max-w-sm">
                    Connect to syndication channels like Medium or LinkedIn to distribute your content.
                  </p>
                </CardContent>
              </Card>
            )}
          </TabsContent>

          {/* Submissions Tab */}
          <TabsContent value="submissions" className="mt-6">
            {isLoadingSubmissions ? (
              <div className="space-y-4">
                {Array.from({ length: 4 }).map((_, i) => (
                  <Skeleton key={i} className="h-24" />
                ))}
              </div>
            ) : submissions.length > 0 ? (
              <div className="space-y-4">
                <AnimatePresence mode="popLayout">
                  {submissions.map((submission) => (
                    <SubmissionCard key={submission.id} submission={submission} />
                  ))}
                </AnimatePresence>
              </div>
            ) : (
              <Card className="border-dashed">
                <CardContent className="flex flex-col items-center justify-center py-12">
                  <Send className="h-12 w-12 text-muted-foreground mb-4" />
                  <h3 className="font-semibold text-lg mb-1">No submissions yet</h3>
                  <p className="text-sm text-muted-foreground text-center max-w-sm">
                    Submit your articles and pages to syndication channels to reach a wider audience.
                  </p>
                </CardContent>
              </Card>
            )}
          </TabsContent>

          {/* HARO Tab */}
          <TabsContent value="haro" className="mt-6">
            <div className="space-y-4">
              <Card className="bg-gradient-to-r from-purple-50 to-indigo-50 dark:from-purple-950/20 dark:to-indigo-950/20 border-purple-200">
                <CardContent className="p-4">
                  <div className="flex items-center gap-4">
                    <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-purple-100">
                      <Sparkles className="h-5 w-5 text-purple-600" />
                    </div>
                    <div className="flex-1">
                      <h3 className="font-medium">Help A Reporter Out (HARO)</h3>
                      <p className="text-sm text-muted-foreground">
                        Respond to journalist queries to get featured in publications and earn backlinks.
                      </p>
                    </div>
                  </div>
                </CardContent>
              </Card>

              {isLoadingHaro ? (
                <div className="grid gap-4 md:grid-cols-2">
                  {Array.from({ length: 4 }).map((_, i) => (
                    <Skeleton key={i} className="h-40" />
                  ))}
                </div>
              ) : haroQueries && haroQueries.length > 0 ? (
                <div className="grid gap-4 md:grid-cols-2">
                  {haroQueries.map((query) => (
                    <HaroQueryCard key={query.id} query={query} />
                  ))}
                </div>
              ) : (
                <Card className="border-dashed">
                  <CardContent className="flex flex-col items-center justify-center py-12">
                    <MessageSquare className="h-12 w-12 text-muted-foreground mb-4" />
                    <h3 className="font-semibold text-lg mb-1">No HARO queries</h3>
                    <p className="text-sm text-muted-foreground text-center max-w-sm">
                      Connect your HARO account to receive journalist queries relevant to your business.
                    </p>
                  </CardContent>
                </Card>
              )}
            </div>
          </TabsContent>
        </Tabs>
      </motion.div>
    </div>
  );
}
