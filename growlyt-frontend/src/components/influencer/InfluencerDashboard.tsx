'use client';

import * as React from 'react';
import { motion } from 'framer-motion';
import {
  TrendingUp,
  Users,
  Heart,
  Eye,
  MessageCircle,
  Hash,
  Sparkles,
  Search,
  RefreshCw,
  Flame,
  Target,
  BarChart3,
  ArrowRight,
  Instagram,
  Twitter,
  Youtube,
  Video,
  Lightbulb,
  ThumbsUp,
  Share2,
  Calendar,
  Zap,
  Award,
  Copy,
  Check,
} from 'lucide-react';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Badge } from '@/components/ui/badge';
import { Input } from '@/components/ui/input';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { Progress } from '@/components/ui/progress';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import { Skeleton } from '@/components/ui/skeleton';
import { cn } from '@/lib/utils';

// Platform configuration
const platformConfig = {
  instagram: {
    icon: Instagram,
    color: 'text-[#E4405F]',
    bgColor: 'bg-[#E4405F]/10',
    name: 'Instagram',
  },
  twitter: {
    icon: Twitter,
    color: 'text-[#1DA1F2]',
    bgColor: 'bg-[#1DA1F2]/10',
    name: 'Twitter / X',
  },
  youtube: {
    icon: Youtube,
    color: 'text-[#FF0000]',
    bgColor: 'bg-[#FF0000]/10',
    name: 'YouTube',
  },
  tiktok: {
    icon: Video,
    color: 'text-[#000000] dark:text-white',
    bgColor: 'bg-[#000000]/10 dark:bg-white/10',
    name: 'TikTok',
  },
};

type PlatformType = keyof typeof platformConfig;

interface InfluencerProfile {
  id: string;
  handle: string;
  name: string;
  niche: string;
  platform: PlatformType;
  followers: number;
  following: number;
  posts: number;
  engagementRate: number;
  avgLikes: number;
  avgComments: number;
  growthThisWeek: number;
  profileImage?: string;
}

interface TrendingTopic {
  id: string;
  hashtag: string;
  posts: number;
  engagement: number;
  isHot: boolean;
  relatedTags: string[];
}

interface ContentIdea {
  id: string;
  format: 'Reel' | 'Carousel' | 'Story' | 'Short' | 'Thread' | 'Video';
  title: string;
  description: string;
  estimatedEngagement: 'High' | 'Medium' | 'Low';
  platform: PlatformType;
}

interface HashtagResult {
  hashtag: string;
  posts: number;
  avgEngagement: number;
  difficulty: 'Easy' | 'Medium' | 'Hard';
  relevance: number;
}

// Sample data
const sampleProfile: InfluencerProfile = {
  id: '1',
  handle: '@growlyt_marketing',
  name: 'Growlyt Marketing',
  niche: 'Digital Marketing',
  platform: 'instagram',
  followers: 15420,
  following: 892,
  posts: 234,
  engagementRate: 4.2,
  avgLikes: 580,
  avgComments: 45,
  growthThisWeek: 245,
};

const sampleTrending: TrendingTopic[] = [
  { id: '1', hashtag: '#AImarketing', posts: 125000, engagement: 8.5, isHot: true, relatedTags: ['#AI', '#marketing'] },
  { id: '2', hashtag: '#ContentCreator', posts: 890000, engagement: 5.2, isHot: false, relatedTags: ['#creator', '#influencer'] },
  { id: '3', hashtag: '#UGCTips', posts: 45000, engagement: 7.8, isHot: true, relatedTags: ['#UGC', '#tips'] },
  { id: '4', hashtag: '#BrandDeals', posts: 67000, engagement: 4.5, isHot: false, relatedTags: ['#brand', '#collaboration'] },
  { id: '5', hashtag: '#SocialMediaStrategy', posts: 320000, engagement: 3.9, isHot: false, relatedTags: ['#socialmedia', '#strategy'] },
];

const sampleIdeas: ContentIdea[] = [
  { id: '1', format: 'Reel', title: '5 Instagram Mistakes You Are Making', description: 'Quick tips format showing common errors', estimatedEngagement: 'High', platform: 'instagram' },
  { id: '2', format: 'Carousel', title: '2025 Marketing Trends', description: 'Educational carousel with predictions', estimatedEngagement: 'High', platform: 'instagram' },
  { id: '3', format: 'Short', title: 'Quick SEO Tips in 60 Seconds', description: 'Bite-sized actionable advice', estimatedEngagement: 'Medium', platform: 'youtube' },
  { id: '4', format: 'Thread', title: 'How I Grew to 10K Followers', description: 'Personal story with tactical advice', estimatedEngagement: 'High', platform: 'twitter' },
];

const sampleHashtagResults: HashtagResult[] = [
  { hashtag: '#marketingtips', posts: 12500000, avgEngagement: 3.2, difficulty: 'Hard', relevance: 95 },
  { hashtag: '#digitalmarketing', posts: 8200000, avgEngagement: 2.8, difficulty: 'Hard', relevance: 90 },
  { hashtag: '#marketingonline', posts: 4100000, avgEngagement: 3.5, difficulty: 'Medium', relevance: 85 },
  { hashtag: '#marketingstrategy', posts: 2800000, avgEngagement: 4.1, difficulty: 'Medium', relevance: 88 },
  { hashtag: '#smallbusinessmarketing', posts: 1500000, avgEngagement: 4.8, difficulty: 'Easy', relevance: 75 },
  { hashtag: '#marketingagency', posts: 980000, avgEngagement: 5.2, difficulty: 'Easy', relevance: 70 },
];

interface InfluencerDashboardProps {
  profileId?: string;
}

export function InfluencerDashboard({ profileId }: InfluencerDashboardProps) {
  const [activeTab, setActiveTab] = React.useState('overview');
  const [selectedPlatform, setSelectedPlatform] = React.useState<PlatformType>('instagram');
  const [hashtagSearch, setHashtagSearch] = React.useState('');
  const [isSearching, setIsSearching] = React.useState(false);
  const [copiedTag, setCopiedTag] = React.useState<string | null>(null);

  const profile = sampleProfile;
  const trending = sampleTrending;
  const ideas = sampleIdeas;
  const hashtagResults = sampleHashtagResults;

  const handleHashtagSearch = () => {
    if (!hashtagSearch.trim()) return;
    setIsSearching(true);
    // Simulate API call
    setTimeout(() => setIsSearching(false), 1000);
  };

  const handleCopyHashtag = (hashtag: string) => {
    navigator.clipboard.writeText(hashtag);
    setCopiedTag(hashtag);
    setTimeout(() => setCopiedTag(null), 2000);
  };

  const formatNumber = (num: number) => {
    if (num >= 1000000) return `${(num / 1000000).toFixed(1)}M`;
    if (num >= 1000) return `${(num / 1000).toFixed(1)}K`;
    return num.toString();
  };

  return (
    <div className="space-y-6">
      {/* Header with Profile Overview */}
      <Card>
        <CardContent className="p-6">
          <div className="flex flex-col md:flex-row md:items-center gap-6">
            {/* Profile Info */}
            <div className="flex items-center gap-4">
              <div className="h-16 w-16 rounded-full bg-gradient-to-br from-primary to-primary/60 flex items-center justify-center text-2xl font-bold text-white">
                {profile.name.charAt(0)}
              </div>
              <div>
                <h1 className="text-xl font-bold">{profile.handle}</h1>
                <p className="text-muted-foreground">{profile.niche}</p>
                <div className="flex items-center gap-2 mt-1">
                  {(() => {
                    const config = platformConfig[profile.platform];
                    const Icon = config.icon;
                    return (
                      <Badge variant="secondary" className={cn('text-xs gap-1', config.bgColor)}>
                        <Icon className={cn('h-3 w-3', config.color)} />
                        {config.name}
                      </Badge>
                    );
                  })()}
                  <Badge variant="outline" className="text-xs">
                    {formatNumber(profile.followers)} followers
                  </Badge>
                </div>
              </div>
            </div>

            {/* Quick Stats */}
            <div className="flex-1 grid grid-cols-2 md:grid-cols-4 gap-4 md:gap-6">
              <div className="text-center">
                <p className="text-2xl font-bold">{formatNumber(profile.followers)}</p>
                <p className="text-xs text-muted-foreground">Followers</p>
              </div>
              <div className="text-center">
                <p className="text-2xl font-bold">{profile.engagementRate}%</p>
                <p className="text-xs text-muted-foreground">Engagement</p>
              </div>
              <div className="text-center">
                <p className="text-2xl font-bold text-green-600">+{profile.growthThisWeek}</p>
                <p className="text-xs text-muted-foreground">This Week</p>
              </div>
              <div className="text-center">
                <p className="text-2xl font-bold">{formatNumber(profile.avgLikes)}</p>
                <p className="text-xs text-muted-foreground">Avg Likes</p>
              </div>
            </div>
          </div>
        </CardContent>
      </Card>

      {/* Tabs */}
      <Tabs value={activeTab} onValueChange={setActiveTab}>
        <TabsList>
          <TabsTrigger value="overview">Overview</TabsTrigger>
          <TabsTrigger value="trending">Trending</TabsTrigger>
          <TabsTrigger value="ideas">Content Ideas</TabsTrigger>
          <TabsTrigger value="hashtags">Hashtag Research</TabsTrigger>
        </TabsList>

        {/* Overview Tab */}
        <TabsContent value="overview" className="space-y-6">
          <div className="grid gap-6 lg:grid-cols-2">
            {/* Trending Now */}
            <Card>
              <CardHeader className="flex flex-row items-center justify-between pb-2">
                <div>
                  <CardTitle className="text-base flex items-center gap-2">
                    <TrendingUp className="h-4 w-4" />
                    Trending Now
                  </CardTitle>
                  <CardDescription>Hot topics in your niche</CardDescription>
                </div>
                <Button variant="ghost" size="sm" onClick={() => setActiveTab('trending')}>
                  View All
                </Button>
              </CardHeader>
              <CardContent>
                <div className="space-y-3">
                  {trending.slice(0, 5).map((topic) => (
                    <div
                      key={topic.id}
                      className="flex items-center justify-between p-2 rounded-lg hover:bg-muted/50 transition-colors cursor-pointer"
                      onClick={() => handleCopyHashtag(topic.hashtag)}
                    >
                      <div className="flex items-center gap-2">
                        <Hash className="h-4 w-4 text-muted-foreground" />
                        <span className="font-medium text-sm">{topic.hashtag}</span>
                        {topic.isHot && (
                          <Badge variant="destructive" className="text-xs gap-1">
                            <Flame className="h-3 w-3" />
                            Hot
                          </Badge>
                        )}
                      </div>
                      <span className="text-xs text-muted-foreground">
                        {formatNumber(topic.posts)} posts
                      </span>
                    </div>
                  ))}
                </div>
              </CardContent>
            </Card>

            {/* Content Ideas */}
            <Card>
              <CardHeader className="flex flex-row items-center justify-between pb-2">
                <div>
                  <CardTitle className="text-base flex items-center gap-2">
                    <Lightbulb className="h-4 w-4" />
                    Content Ideas
                  </CardTitle>
                  <CardDescription>AI-generated suggestions for you</CardDescription>
                </div>
                <Button variant="ghost" size="sm" onClick={() => setActiveTab('ideas')}>
                  View All
                </Button>
              </CardHeader>
              <CardContent>
                <div className="space-y-3">
                  {ideas.slice(0, 4).map((idea) => (
                    <div
                      key={idea.id}
                      className="p-3 rounded-lg border bg-card hover:bg-muted/30 transition-colors"
                    >
                      <div className="flex items-center gap-2 mb-1">
                        <Badge variant="secondary" className="text-xs">
                          {idea.format}
                        </Badge>
                        {(() => {
                          const config = platformConfig[idea.platform];
                          const Icon = config.icon;
                          return <Icon className={cn('h-4 w-4', config.color)} />;
                        })()}
                        <Badge
                          variant={idea.estimatedEngagement === 'High' ? 'default' : 'outline'}
                          className="text-xs"
                        >
                          {idea.estimatedEngagement} Est.
                        </Badge>
                      </div>
                      <p className="text-sm font-medium">{idea.title}</p>
                    </div>
                  ))}
                </div>
              </CardContent>
            </Card>
          </div>

          {/* Performance This Week */}
          <Card>
            <CardHeader>
              <CardTitle className="text-base flex items-center gap-2">
                <BarChart3 className="h-4 w-4" />
                Performance This Week
              </CardTitle>
              <CardDescription>Key metrics compared to last week</CardDescription>
            </CardHeader>
            <CardContent>
              <div className="grid gap-4 md:grid-cols-4">
                <MetricCard
                  icon={Users}
                  label="Followers"
                  value={`+${profile.growthThisWeek}`}
                  change={1.6}
                  positive
                />
                <MetricCard
                  icon={Heart}
                  label="Engagement Rate"
                  value={`${profile.engagementRate}%`}
                  change={0.3}
                  positive
                />
                <MetricCard
                  icon={Eye}
                  label="Reach"
                  value="45.2K"
                  change={-2.1}
                  positive={false}
                />
                <MetricCard
                  icon={Share2}
                  label="Shares"
                  value="1,245"
                  change={12.4}
                  positive
                />
              </div>
            </CardContent>
          </Card>
        </TabsContent>

        {/* Trending Tab */}
        <TabsContent value="trending" className="space-y-4">
          <div className="flex items-center gap-3">
            <Select value={selectedPlatform} onValueChange={(v) => setSelectedPlatform(v as PlatformType)}>
              <SelectTrigger className="w-[180px]">
                <SelectValue />
              </SelectTrigger>
              <SelectContent>
                {Object.entries(platformConfig).map(([key, config]) => {
                  const Icon = config.icon;
                  return (
                    <SelectItem key={key} value={key}>
                      <div className="flex items-center gap-2">
                        <Icon className={cn('h-4 w-4', config.color)} />
                        {config.name}
                      </div>
                    </SelectItem>
                  );
                })}
              </SelectContent>
            </Select>
            <Button variant="outline" size="icon">
              <RefreshCw className="h-4 w-4" />
            </Button>
          </div>

          <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
            {trending.map((topic) => (
              <Card key={topic.id} className="hover:shadow-md transition-shadow">
                <CardContent className="pt-6">
                  <div className="flex items-start justify-between mb-3">
                    <div className="flex items-center gap-2">
                      <Hash className="h-5 w-5 text-primary" />
                      <span className="font-semibold">{topic.hashtag}</span>
                    </div>
                    {topic.isHot && (
                      <Badge variant="destructive" className="gap-1">
                        <Flame className="h-3 w-3" />
                        Hot
                      </Badge>
                    )}
                  </div>

                  <div className="grid grid-cols-2 gap-4 mb-4">
                    <div>
                      <p className="text-2xl font-bold">{formatNumber(topic.posts)}</p>
                      <p className="text-xs text-muted-foreground">Posts</p>
                    </div>
                    <div>
                      <p className="text-2xl font-bold">{topic.engagement}%</p>
                      <p className="text-xs text-muted-foreground">Avg Engagement</p>
                    </div>
                  </div>

                  <div className="flex flex-wrap gap-1 mb-3">
                    {topic.relatedTags.map((tag) => (
                      <Badge key={tag} variant="outline" className="text-xs">
                        {tag}
                      </Badge>
                    ))}
                  </div>

                  <Button
                    variant="outline"
                    size="sm"
                    className="w-full"
                    onClick={() => handleCopyHashtag(topic.hashtag)}
                  >
                    {copiedTag === topic.hashtag ? (
                      <>
                        <Check className="h-3.5 w-3.5 mr-1.5" />
                        Copied!
                      </>
                    ) : (
                      <>
                        <Copy className="h-3.5 w-3.5 mr-1.5" />
                        Copy Hashtag
                      </>
                    )}
                  </Button>
                </CardContent>
              </Card>
            ))}
          </div>
        </TabsContent>

        {/* Content Ideas Tab */}
        <TabsContent value="ideas" className="space-y-4">
          <div className="flex items-center justify-between">
            <div className="flex items-center gap-3">
              <Select value={selectedPlatform} onValueChange={(v) => setSelectedPlatform(v as PlatformType)}>
                <SelectTrigger className="w-[180px]">
                  <SelectValue />
                </SelectTrigger>
                <SelectContent>
                  {Object.entries(platformConfig).map(([key, config]) => {
                    const Icon = config.icon;
                    return (
                      <SelectItem key={key} value={key}>
                        <div className="flex items-center gap-2">
                          <Icon className={cn('h-4 w-4', config.color)} />
                          {config.name}
                        </div>
                      </SelectItem>
                    );
                  })}
                </SelectContent>
              </Select>
            </div>
            <Button>
              <Sparkles className="h-4 w-4 mr-2" />
              Generate More Ideas
            </Button>
          </div>

          <div className="grid gap-4 md:grid-cols-2">
            {ideas.map((idea) => (
              <Card key={idea.id} className="group hover:shadow-md transition-all">
                <CardContent className="pt-6">
                  <div className="flex items-start justify-between mb-3">
                    <div className="flex items-center gap-2">
                      <Badge variant="secondary">{idea.format}</Badge>
                      {(() => {
                        const config = platformConfig[idea.platform];
                        const Icon = config.icon;
                        return (
                          <div className={cn('p-1.5 rounded', config.bgColor)}>
                            <Icon className={cn('h-4 w-4', config.color)} />
                          </div>
                        );
                      })()}
                    </div>
                    <Badge
                      variant={
                        idea.estimatedEngagement === 'High'
                          ? 'default'
                          : idea.estimatedEngagement === 'Medium'
                          ? 'secondary'
                          : 'outline'
                      }
                    >
                      <Zap className="h-3 w-3 mr-1" />
                      {idea.estimatedEngagement} Engagement
                    </Badge>
                  </div>

                  <h3 className="text-lg font-semibold mb-2">{idea.title}</h3>
                  <p className="text-sm text-muted-foreground mb-4">{idea.description}</p>

                  <div className="flex gap-2">
                    <Button variant="outline" size="sm" className="flex-1">
                      <Sparkles className="h-3.5 w-3.5 mr-1.5" />
                      Generate Draft
                    </Button>
                    <Button variant="ghost" size="sm">
                      <Calendar className="h-3.5 w-3.5 mr-1.5" />
                      Schedule
                    </Button>
                  </div>
                </CardContent>
              </Card>
            ))}
          </div>
        </TabsContent>

        {/* Hashtag Research Tab */}
        <TabsContent value="hashtags" className="space-y-4">
          <Card>
            <CardContent className="pt-6">
              <div className="flex gap-3">
                <div className="relative flex-1">
                  <Search className="absolute left-3 top-1/2 -translate-y-1/2 h-4 w-4 text-muted-foreground" />
                  <Input
                    placeholder="Search hashtags (e.g., marketing tips)"
                    value={hashtagSearch}
                    onChange={(e) => setHashtagSearch(e.target.value)}
                    onKeyDown={(e) => e.key === 'Enter' && handleHashtagSearch()}
                    className="pl-9"
                  />
                </div>
                <Button onClick={handleHashtagSearch} disabled={isSearching}>
                  {isSearching ? (
                    <RefreshCw className="h-4 w-4 animate-spin" />
                  ) : (
                    <>
                      <Search className="h-4 w-4 mr-2" />
                      Search
                    </>
                  )}
                </Button>
              </div>
            </CardContent>
          </Card>

          {/* Results Table */}
          <Card>
            <CardHeader>
              <CardTitle className="text-base">Hashtag Results</CardTitle>
              <CardDescription>
                Click any hashtag to copy it to your clipboard
              </CardDescription>
            </CardHeader>
            <CardContent>
              <div className="rounded-md border">
                <table className="w-full">
                  <thead>
                    <tr className="border-b bg-muted/50">
                      <th className="text-left p-3 text-sm font-medium">Hashtag</th>
                      <th className="text-left p-3 text-sm font-medium">Posts</th>
                      <th className="text-left p-3 text-sm font-medium">Avg Engagement</th>
                      <th className="text-left p-3 text-sm font-medium">Difficulty</th>
                      <th className="text-left p-3 text-sm font-medium">Relevance</th>
                      <th className="text-left p-3 text-sm font-medium"></th>
                    </tr>
                  </thead>
                  <tbody>
                    {hashtagResults.map((result, index) => (
                      <motion.tr
                        key={result.hashtag}
                        initial={{ opacity: 0, y: 10 }}
                        animate={{ opacity: 1, y: 0 }}
                        transition={{ delay: index * 0.05 }}
                        className="border-b hover:bg-muted/30 transition-colors cursor-pointer"
                        onClick={() => handleCopyHashtag(result.hashtag)}
                      >
                        <td className="p-3">
                          <div className="flex items-center gap-2">
                            <Hash className="h-4 w-4 text-muted-foreground" />
                            <span className="font-medium">{result.hashtag}</span>
                          </div>
                        </td>
                        <td className="p-3 text-sm">{formatNumber(result.posts)}</td>
                        <td className="p-3 text-sm">{result.avgEngagement}%</td>
                        <td className="p-3">
                          <Badge
                            variant={
                              result.difficulty === 'Easy'
                                ? 'secondary'
                                : result.difficulty === 'Medium'
                                ? 'outline'
                                : 'destructive'
                            }
                            className="text-xs"
                          >
                            {result.difficulty}
                          </Badge>
                        </td>
                        <td className="p-3">
                          <div className="flex items-center gap-2">
                            <Progress value={result.relevance} className="h-2 w-16" />
                            <span className="text-xs text-muted-foreground">
                              {result.relevance}%
                            </span>
                          </div>
                        </td>
                        <td className="p-3">
                          <Button
                            variant="ghost"
                            size="sm"
                            onClick={(e) => {
                              e.stopPropagation();
                              handleCopyHashtag(result.hashtag);
                            }}
                          >
                            {copiedTag === result.hashtag ? (
                              <Check className="h-4 w-4 text-green-500" />
                            ) : (
                              <Copy className="h-4 w-4" />
                            )}
                          </Button>
                        </td>
                      </motion.tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </CardContent>
          </Card>
        </TabsContent>
      </Tabs>
    </div>
  );
}

function MetricCard({
  icon: Icon,
  label,
  value,
  change,
  positive,
}: {
  icon: React.ElementType;
  label: string;
  value: string;
  change: number;
  positive: boolean;
}) {
  return (
    <div className="p-4 rounded-lg border bg-card">
      <div className="flex items-center gap-2 mb-2">
        <Icon className="h-4 w-4 text-muted-foreground" />
        <span className="text-sm text-muted-foreground">{label}</span>
      </div>
      <div className="flex items-baseline gap-2">
        <span className="text-2xl font-bold">{value}</span>
        <span
          className={cn(
            'text-xs font-medium',
            positive ? 'text-green-600' : 'text-red-600'
          )}
        >
          {positive ? '+' : ''}{change}%
        </span>
      </div>
    </div>
  );
}
