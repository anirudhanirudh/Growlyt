'use client';

import { useState } from 'react';
import { motion } from 'framer-motion';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { PageLayout } from '@/components/layouts/page-layout';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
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
  DialogFooter,
} from '@/components/ui/dialog';
import {
  Eye,
  Search,
  Plus,
  ExternalLink,
  Calendar,
  DollarSign,
  TrendingUp,
  Globe,
  Image as ImageIcon,
  Video,
  Loader2,
  RefreshCw,
  Target,
  Megaphone,
  BarChart3,
  Tag,
  Sparkles,
} from 'lucide-react';
import { useRouter } from 'next/navigation';
import {
  useCompetitorAds,
  useCompetitorAdsAnalysis,
  useDiscoverCompetitorAds,
  useTrackCompetitor,
} from '@/hooks/useAds';
import type { CompetitorAd, AdPlatform, AdFormat } from '@/types/ads';

export default function CompetitorAdsPage() {
  const router = useRouter();
  const [search, setSearch] = useState('');
  const [platformFilter, setPlatformFilter] = useState<string>('all');
  const [addCompetitorOpen, setAddCompetitorOpen] = useState(false);
  const [newCompetitor, setNewCompetitor] = useState({ domain: '', name: '' });

  const { data: adsData, isLoading: adsLoading } = useCompetitorAds({
    platform: platformFilter !== 'all' ? platformFilter : undefined,
    competitorDomain: search || undefined,
    size: 20,
  });

  const { data: analysis, isLoading: analysisLoading } = useCompetitorAdsAnalysis();
  const discoverMutation = useDiscoverCompetitorAds();
  const trackMutation = useTrackCompetitor();

  const ads = adsData?.content || [];

  const formatCurrency = (value?: number) => {
    if (!value) return 'N/A';
    return new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency: 'USD',
      minimumFractionDigits: 0,
      maximumFractionDigits: 0,
    }).format(value);
  };

  const formatNumber = (value?: number) => {
    if (!value) return 'N/A';
    if (value >= 1000000) return `${(value / 1000000).toFixed(1)}M`;
    if (value >= 1000) return `${(value / 1000).toFixed(1)}K`;
    return value.toLocaleString();
  };

  const handleAddCompetitor = async () => {
    await trackMutation.mutateAsync(newCompetitor);
    setAddCompetitorOpen(false);
    setNewCompetitor({ domain: '', name: '' });
  };

  const formatIcons: Record<string, React.ElementType> = {
    IMAGE: ImageIcon,
    VIDEO: Video,
    CAROUSEL: ImageIcon,
    SEARCH: Search,
    DISPLAY: ImageIcon,
    STORY: ImageIcon,
  };

  return (
    <PageLayout
      title="Competitor Ad Spy"
      description="Discover and analyze competitor advertising strategies"
      actions={
        <div className="flex gap-2">
          <Button
            variant="outline"
            onClick={() =>
              discoverMutation.mutate({
                domains: analysis?.topCompetitors?.map((c) => c.domain) || [],
              })
            }
            disabled={discoverMutation.isPending}
            className="gap-2"
          >
            {discoverMutation.isPending ? (
              <Loader2 className="h-4 w-4 animate-spin" />
            ) : (
              <RefreshCw className="h-4 w-4" />
            )}
            Refresh Ads
          </Button>
          <Dialog open={addCompetitorOpen} onOpenChange={setAddCompetitorOpen}>
            <DialogTrigger asChild>
              <Button className="gap-2 bg-gradient-to-r from-rose-500 to-pink-500 hover:from-rose-600 hover:to-pink-600">
                <Plus className="h-4 w-4" />
                Track Competitor
              </Button>
            </DialogTrigger>
            <DialogContent>
              <DialogHeader>
                <DialogTitle>Track Competitor</DialogTitle>
                <DialogDescription>
                  Add a competitor to monitor their ad activity
                </DialogDescription>
              </DialogHeader>
              <div className="space-y-4 py-4">
                <div className="space-y-2">
                  <Label>Competitor Domain</Label>
                  <Input
                    placeholder="e.g., competitor.com"
                    value={newCompetitor.domain}
                    onChange={(e) =>
                      setNewCompetitor({ ...newCompetitor, domain: e.target.value })
                    }
                  />
                </div>
                <div className="space-y-2">
                  <Label>Company Name (Optional)</Label>
                  <Input
                    placeholder="e.g., Competitor Inc."
                    value={newCompetitor.name}
                    onChange={(e) =>
                      setNewCompetitor({ ...newCompetitor, name: e.target.value })
                    }
                  />
                </div>
              </div>
              <DialogFooter>
                <Button variant="outline" onClick={() => setAddCompetitorOpen(false)}>
                  Cancel
                </Button>
                <Button
                  onClick={handleAddCompetitor}
                  disabled={trackMutation.isPending || !newCompetitor.domain}
                >
                  {trackMutation.isPending && <Loader2 className="h-4 w-4 animate-spin mr-2" />}
                  Add Competitor
                </Button>
              </DialogFooter>
            </DialogContent>
          </Dialog>
        </div>
      }
    >
      {/* Analysis Overview */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        className="grid gap-4 md:grid-cols-4"
      >
        {analysisLoading ? (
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
                <div className="flex items-center justify-between">
                  <div>
                    <p className="text-sm text-muted-foreground">Total Ads Tracked</p>
                    <p className="text-2xl font-bold">{analysis?.totalAds || 0}</p>
                  </div>
                  <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-blue-100 dark:bg-blue-900/30">
                    <Megaphone className="h-5 w-5 text-blue-600 dark:text-blue-400" />
                  </div>
                </div>
              </CardContent>
            </Card>
            <Card>
              <CardContent className="p-4">
                <div className="flex items-center justify-between">
                  <div>
                    <p className="text-sm text-muted-foreground">Active Ads</p>
                    <p className="text-2xl font-bold">{analysis?.activeAds || 0}</p>
                  </div>
                  <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-green-100 dark:bg-green-900/30">
                    <Eye className="h-5 w-5 text-green-600 dark:text-green-400" />
                  </div>
                </div>
              </CardContent>
            </Card>
            <Card>
              <CardContent className="p-4">
                <div className="flex items-center justify-between">
                  <div>
                    <p className="text-sm text-muted-foreground">Est. Total Spend</p>
                    <p className="text-2xl font-bold">
                      {formatCurrency(analysis?.totalEstimatedSpend)}
                    </p>
                  </div>
                  <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-purple-100 dark:bg-purple-900/30">
                    <DollarSign className="h-5 w-5 text-purple-600 dark:text-purple-400" />
                  </div>
                </div>
              </CardContent>
            </Card>
            <Card>
              <CardContent className="p-4">
                <div className="flex items-center justify-between">
                  <div>
                    <p className="text-sm text-muted-foreground">Competitors</p>
                    <p className="text-2xl font-bold">{analysis?.topCompetitors?.length || 0}</p>
                  </div>
                  <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-orange-100 dark:bg-orange-900/30">
                    <Target className="h-5 w-5 text-orange-600 dark:text-orange-400" />
                  </div>
                </div>
              </CardContent>
            </Card>
          </>
        )}
      </motion.div>

      {/* Insights Row */}
      {analysis && (
        <motion.div
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.1 }}
          className="grid gap-4 md:grid-cols-3"
        >
          {/* Platform Distribution */}
          <Card>
            <CardHeader className="pb-2">
              <CardTitle className="text-sm font-medium">By Platform</CardTitle>
            </CardHeader>
            <CardContent>
              {analysis.byPlatform && analysis.byPlatform.length > 0 ? (
                <div className="space-y-3">
                  {analysis.byPlatform.map((p) => (
                    <div key={p.platform} className="space-y-1">
                      <div className="flex justify-between text-sm">
                        <span>{p.platform.replace('_', ' ')}</span>
                        <span className="font-medium">{p.adCount} ads</span>
                      </div>
                      <div className="h-2 rounded-full bg-muted overflow-hidden">
                        <div
                          className="h-full bg-gradient-to-r from-rose-500 to-pink-500 rounded-full"
                          style={{ width: `${p.percentage}%` }}
                        />
                      </div>
                    </div>
                  ))}
                </div>
              ) : (
                <p className="text-sm text-muted-foreground text-center py-4">No data</p>
              )}
            </CardContent>
          </Card>

          {/* Trending Keywords */}
          <Card>
            <CardHeader className="pb-2">
              <CardTitle className="text-sm font-medium flex items-center gap-2">
                <TrendingUp className="h-4 w-4" />
                Trending Keywords
              </CardTitle>
            </CardHeader>
            <CardContent>
              {analysis.trendingKeywords && analysis.trendingKeywords.length > 0 ? (
                <div className="flex flex-wrap gap-2">
                  {analysis.trendingKeywords.map((keyword) => (
                    <Badge key={keyword} variant="secondary">
                      {keyword}
                    </Badge>
                  ))}
                </div>
              ) : (
                <p className="text-sm text-muted-foreground text-center py-4">No trending keywords</p>
              )}
            </CardContent>
          </Card>

          {/* Common CTAs */}
          <Card>
            <CardHeader className="pb-2">
              <CardTitle className="text-sm font-medium flex items-center gap-2">
                <Sparkles className="h-4 w-4" />
                Popular CTAs
              </CardTitle>
            </CardHeader>
            <CardContent>
              {analysis.commonCtas && analysis.commonCtas.length > 0 ? (
                <div className="flex flex-wrap gap-2">
                  {analysis.commonCtas.map((cta) => (
                    <Badge key={cta} variant="outline">
                      {cta}
                    </Badge>
                  ))}
                </div>
              ) : (
                <p className="text-sm text-muted-foreground text-center py-4">No CTA data</p>
              )}
            </CardContent>
          </Card>
        </motion.div>
      )}

      {/* Filters */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.2 }}
        className="flex flex-col sm:flex-row gap-4"
      >
        <div className="relative flex-1">
          <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
          <Input
            placeholder="Search by competitor domain..."
            value={search}
            onChange={(e) => setSearch(e.target.value)}
            className="pl-9"
          />
        </div>
        <Select value={platformFilter} onValueChange={setPlatformFilter}>
          <SelectTrigger className="w-full sm:w-40">
            <SelectValue placeholder="Platform" />
          </SelectTrigger>
          <SelectContent>
            <SelectItem value="all">All Platforms</SelectItem>
            <SelectItem value="GOOGLE_ADS">Google Ads</SelectItem>
            <SelectItem value="META">Meta</SelectItem>
            <SelectItem value="LINKEDIN">LinkedIn</SelectItem>
            <SelectItem value="TWITTER">Twitter</SelectItem>
            <SelectItem value="TIKTOK">TikTok</SelectItem>
          </SelectContent>
        </Select>
      </motion.div>

      {/* Competitor Ads Grid */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.3 }}
      >
        {adsLoading ? (
          <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
            {Array.from({ length: 6 }).map((_, i) => (
              <Card key={i}>
                <Skeleton className="h-48 rounded-t-lg" />
                <CardContent className="p-4">
                  <Skeleton className="h-5 w-32 mb-2" />
                  <Skeleton className="h-4 w-48" />
                </CardContent>
              </Card>
            ))}
          </div>
        ) : ads.length > 0 ? (
          <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
            {ads.map((ad, index) => {
              const FormatIcon = formatIcons[ad.format || 'IMAGE'] || ImageIcon;
              return (
                <motion.div
                  key={ad.id}
                  initial={{ opacity: 0, scale: 0.95 }}
                  animate={{ opacity: 1, scale: 1 }}
                  transition={{ delay: index * 0.05 }}
                >
                  <Card className="group overflow-hidden hover:shadow-lg transition-all">
                    {/* Ad Preview */}
                    <div className="relative h-48 bg-muted">
                      {ad.imageUrl ? (
                        <img
                          src={ad.imageUrl}
                          alt={ad.headline || 'Competitor ad'}
                          className="w-full h-full object-cover"
                        />
                      ) : ad.videoUrl ? (
                        <div className="w-full h-full flex items-center justify-center bg-gray-900">
                          <Video className="h-12 w-12 text-white" />
                        </div>
                      ) : (
                        <div className="w-full h-full flex items-center justify-center">
                          <FormatIcon className="h-12 w-12 text-muted-foreground" />
                        </div>
                      )}
                      {/* Badges */}
                      <div className="absolute top-2 left-2 flex gap-1">
                        <Badge variant="secondary" className="bg-black/50 text-white border-0">
                          {ad.platform.replace('_', ' ')}
                        </Badge>
                        {ad.isActive && (
                          <Badge className="bg-green-500 text-white border-0">Active</Badge>
                        )}
                      </div>
                      {/* Overlay on hover */}
                      <div className="absolute inset-0 bg-black/50 opacity-0 group-hover:opacity-100 transition-opacity flex items-center justify-center">
                        {ad.destinationUrl && (
                          <Button
                            variant="secondary"
                            size="sm"
                            onClick={() => window.open(ad.destinationUrl, '_blank')}
                          >
                            <ExternalLink className="h-4 w-4 mr-1" />
                            Visit
                          </Button>
                        )}
                      </div>
                    </div>

                    {/* Ad Details */}
                    <CardContent className="p-4">
                      <div className="flex items-center gap-2 mb-2">
                        <Globe className="h-4 w-4 text-muted-foreground" />
                        <span className="text-sm font-medium">
                          {ad.competitorName || ad.competitorDomain}
                        </span>
                      </div>

                      {ad.headline && (
                        <h4 className="font-semibold mb-1 line-clamp-2">{ad.headline}</h4>
                      )}

                      {ad.description && (
                        <p className="text-sm text-muted-foreground line-clamp-2 mb-3">
                          {ad.description}
                        </p>
                      )}

                      <div className="flex items-center justify-between text-xs text-muted-foreground">
                        <div className="flex items-center gap-3">
                          {ad.estimatedSpend !== undefined && (
                            <span className="flex items-center gap-1">
                              <DollarSign className="h-3 w-3" />
                              ~{formatCurrency(ad.estimatedSpend)}
                            </span>
                          )}
                          {ad.format && (
                            <Badge variant="outline" className="text-xs">
                              {ad.format}
                            </Badge>
                          )}
                        </div>
                        {ad.firstSeenAt && (
                          <span className="flex items-center gap-1">
                            <Calendar className="h-3 w-3" />
                            {new Date(ad.firstSeenAt).toLocaleDateString()}
                          </span>
                        )}
                      </div>

                      {/* Keywords */}
                      {ad.keywords && ad.keywords.length > 0 && (
                        <div className="flex flex-wrap gap-1 mt-3">
                          {ad.keywords.slice(0, 3).map((kw) => (
                            <Badge key={kw} variant="secondary" className="text-xs">
                              <Tag className="h-2 w-2 mr-1" />
                              {kw}
                            </Badge>
                          ))}
                          {ad.keywords.length > 3 && (
                            <Badge variant="secondary" className="text-xs">
                              +{ad.keywords.length - 3}
                            </Badge>
                          )}
                        </div>
                      )}

                      {ad.callToAction && (
                        <div className="mt-3">
                          <Badge variant="outline">{ad.callToAction}</Badge>
                        </div>
                      )}
                    </CardContent>
                  </Card>
                </motion.div>
              );
            })}
          </div>
        ) : (
          <Card>
            <CardContent className="py-16 text-center">
              <Eye className="h-16 w-16 text-muted-foreground mx-auto mb-4" />
              <h3 className="text-lg font-semibold mb-2">No competitor ads found</h3>
              <p className="text-muted-foreground mb-6">
                {search
                  ? 'Try a different search term'
                  : 'Add competitors to start tracking their ads'}
              </p>
              <Button onClick={() => setAddCompetitorOpen(true)}>
                <Plus className="h-4 w-4 mr-2" />
                Track Competitor
              </Button>
            </CardContent>
          </Card>
        )}
      </motion.div>
    </PageLayout>
  );
}
