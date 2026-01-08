'use client';

import { useState } from 'react';
import { motion } from 'framer-motion';
import { useQueryClient } from '@tanstack/react-query';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { Skeleton } from '@/components/ui/skeleton';
import { PageLayout } from '@/components/layouts/page-layout';
import {
  Sparkles,
  Search,
  Zap,
  Star,
  Layers,
  FileText,
  TrendingUp,
  ArrowRight,
} from 'lucide-react';
import { KeywordResearchModal } from '@/components/content/keywords/KeywordResearchModal';
import { KeywordTable } from '@/components/content/keywords/KeywordTable';
import { KeywordStatsCards } from '@/components/content/keywords/KeywordStatsCards';
import { EmptyContentState } from '@/components/content/shared/EmptyContentState';
import { useKeywords, useQuickWinKeywords, useTrackedKeywords, useClusters, contentQueryKeys } from '@/hooks/useContent';
import { useAuthStore } from '@/stores/authStore';
import { formatNumber } from '@/lib/utils';
import type { Keyword, KeywordResearchResult } from '@/types/content';

export default function KeywordResearchPage() {
  const [showResearchModal, setShowResearchModal] = useState(false);
  const [activeTab, setActiveTab] = useState('all');
  const queryClient = useQueryClient();
  const organization = useAuthStore((s) => s.organization);

  const { data: keywordsData, isLoading: keywordsLoading, refetch: refetchKeywords } = useKeywords({ size: 100 });
  const { data: quickWins, isLoading: quickWinsLoading, refetch: refetchQuickWins } = useQuickWinKeywords();
  const { data: trackedKeywords, isLoading: trackedLoading } = useTrackedKeywords();
  const { data: clustersData, isLoading: clustersLoading } = useClusters();

  // Handle research completion - refetch all keyword data
  const handleResearchComplete = (result: KeywordResearchResult) => {
    console.log('Research completed, refreshing keywords...', result);
    // Invalidate all keyword-related queries to force refetch
    if (organization?.id) {
      queryClient.invalidateQueries({ queryKey: contentQueryKeys.keywords.all(organization.id) });
    }
    // Also directly refetch
    refetchKeywords();
    refetchQuickWins();
  };

  const keywords = keywordsData?.content || [];
  const clusters = clustersData?.content || [];

  const handleKeywordClick = (keyword: Keyword) => {
    // Navigate to keyword details or show modal
    console.log('Keyword clicked:', keyword);
  };

  const handleCreateBrief = (keyword: Keyword) => {
    // Navigate to brief creation with keyword
    window.location.href = `/content/strategy?keywordId=${keyword.id}`;
  };

  const isLoading = keywordsLoading || clustersLoading;

  return (
    <PageLayout
      title="Keyword Research"
      description="Discover high-value keywords and content opportunities"
      actions={
        <Button onClick={() => setShowResearchModal(true)} className="gap-2">
          <Sparkles className="h-4 w-4" />
          AI Keyword Research
        </Button>
      }
    >

      {/* Stats Cards */}
      <KeywordStatsCards
        keywords={keywords}
        clusters={clusters}
        isLoading={isLoading}
      />

      {/* Main Content */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.1 }}
      >
        <Tabs value={activeTab} onValueChange={setActiveTab}>
          <TabsList>
            <TabsTrigger value="all" className="gap-2">
              <Search className="h-4 w-4" />
              All Keywords
              {keywords.length > 0 && (
                <span className="ml-1 rounded-full bg-primary/10 px-2 py-0.5 text-xs">
                  {keywords.length}
                </span>
              )}
            </TabsTrigger>
            <TabsTrigger value="quick-wins" className="gap-2">
              <Zap className="h-4 w-4" />
              Quick Wins
              {quickWins && quickWins.length > 0 && (
                <span className="ml-1 rounded-full bg-emerald-100 text-emerald-700 px-2 py-0.5 text-xs">
                  {quickWins.length}
                </span>
              )}
            </TabsTrigger>
            <TabsTrigger value="tracked" className="gap-2">
              <Star className="h-4 w-4" />
              Tracked
              {trackedKeywords && trackedKeywords.length > 0 && (
                <span className="ml-1 rounded-full bg-amber-100 text-amber-700 px-2 py-0.5 text-xs">
                  {trackedKeywords.length}
                </span>
              )}
            </TabsTrigger>
            <TabsTrigger value="clusters" className="gap-2">
              <Layers className="h-4 w-4" />
              Clusters
              {clusters.length > 0 && (
                <span className="ml-1 rounded-full bg-indigo-100 text-indigo-700 px-2 py-0.5 text-xs">
                  {clusters.length}
                </span>
              )}
            </TabsTrigger>
          </TabsList>

          <TabsContent value="all" className="mt-6">
            {keywords.length === 0 && !keywordsLoading ? (
              <Card>
                <CardContent className="py-0">
                  <EmptyContentState
                    icon={Search}
                    title="No keywords yet"
                    description="Start by running AI-powered keyword research to discover high-value opportunities for your content strategy."
                    action={{
                      label: 'Start Research',
                      onClick: () => setShowResearchModal(true),
                      icon: Sparkles,
                    }}
                  />
                </CardContent>
              </Card>
            ) : (
              <KeywordTable
                keywords={keywords}
                isLoading={keywordsLoading}
                onKeywordClick={handleKeywordClick}
                onCreateBrief={handleCreateBrief}
              />
            )}
          </TabsContent>

          <TabsContent value="quick-wins" className="mt-6">
            {quickWinsLoading ? (
              <div className="space-y-3">
                {Array.from({ length: 5 }).map((_, i) => (
                  <Skeleton key={i} className="h-16 w-full" />
                ))}
              </div>
            ) : quickWins && quickWins.length > 0 ? (
              <div className="space-y-4">
                <Card>
                  <CardHeader className="pb-3">
                    <CardTitle className="text-lg flex items-center gap-2">
                      <Zap className="h-5 w-5 text-emerald-500" />
                      Quick Win Opportunities
                    </CardTitle>
                    <CardDescription>
                      Low competition keywords with high search volume - perfect for fast ranking wins
                    </CardDescription>
                  </CardHeader>
                  <CardContent>
                    <KeywordTable
                      keywords={quickWins}
                      onKeywordClick={handleKeywordClick}
                      onCreateBrief={handleCreateBrief}
                    />
                  </CardContent>
                </Card>
              </div>
            ) : (
              <Card>
                <CardContent className="py-0">
                  <EmptyContentState
                    icon={Zap}
                    title="No quick wins identified"
                    description="Run keyword research to discover low-competition, high-volume opportunities."
                    action={{
                      label: 'Find Quick Wins',
                      onClick: () => setShowResearchModal(true),
                      icon: Sparkles,
                    }}
                  />
                </CardContent>
              </Card>
            )}
          </TabsContent>

          <TabsContent value="tracked" className="mt-6">
            {trackedLoading ? (
              <div className="space-y-3">
                {Array.from({ length: 5 }).map((_, i) => (
                  <Skeleton key={i} className="h-16 w-full" />
                ))}
              </div>
            ) : trackedKeywords && trackedKeywords.length > 0 ? (
              <Card>
                <CardHeader className="pb-3">
                  <CardTitle className="text-lg flex items-center gap-2">
                    <Star className="h-5 w-5 text-amber-500" />
                    Tracked Keywords
                  </CardTitle>
                  <CardDescription>
                    Monitor SERP positions and performance for your priority keywords
                  </CardDescription>
                </CardHeader>
                <CardContent>
                  <KeywordTable
                    keywords={trackedKeywords}
                    onKeywordClick={handleKeywordClick}
                    onCreateBrief={handleCreateBrief}
                  />
                </CardContent>
              </Card>
            ) : (
              <Card>
                <CardContent className="py-0">
                  <EmptyContentState
                    icon={Star}
                    title="No tracked keywords"
                    description="Star keywords from your research to track their SERP positions over time."
                  />
                </CardContent>
              </Card>
            )}
          </TabsContent>

          <TabsContent value="clusters" className="mt-6">
            {clustersLoading ? (
              <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
                {Array.from({ length: 6 }).map((_, i) => (
                  <Skeleton key={i} className="h-48" />
                ))}
              </div>
            ) : clusters.length > 0 ? (
              <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
                {clusters.map((cluster, index) => (
                  <motion.div
                    key={cluster.id}
                    initial={{ opacity: 0, y: 10 }}
                    animate={{ opacity: 1, y: 0 }}
                    transition={{ delay: index * 0.05 }}
                  >
                    <Card className="hover:shadow-md transition-shadow cursor-pointer group">
                      <CardHeader className="pb-3">
                        <div className="flex items-start justify-between">
                          <div>
                            <CardTitle className="text-lg">{cluster.name}</CardTitle>
                            <CardDescription className="line-clamp-2">
                              {cluster.description || `${cluster.keywordCount} keywords`}
                            </CardDescription>
                          </div>
                          <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-indigo-100 text-indigo-600 font-bold">
                            {cluster.keywordCount}
                          </div>
                        </div>
                      </CardHeader>
                      <CardContent className="space-y-4">
                        <div className="grid grid-cols-2 gap-4 text-sm">
                          <div>
                            <p className="text-muted-foreground">Total Volume</p>
                            <p className="font-semibold">{formatNumber(cluster.totalSearchVolume)}</p>
                          </div>
                          <div>
                            <p className="text-muted-foreground">Avg Difficulty</p>
                            <p className="font-semibold">{cluster.averageDifficulty}</p>
                          </div>
                          <div>
                            <p className="text-muted-foreground">Coverage</p>
                            <p className="font-semibold">{cluster.contentCoverage}%</p>
                          </div>
                          <div>
                            <p className="text-muted-foreground">Published</p>
                            <p className="font-semibold">{cluster.articlesPublished} articles</p>
                          </div>
                        </div>
                        <div className="flex items-center justify-between pt-2 border-t">
                          <Button variant="ghost" size="sm" className="gap-1">
                            <FileText className="h-4 w-4" />
                            View Keywords
                          </Button>
                          <ArrowRight className="h-4 w-4 text-muted-foreground opacity-0 group-hover:opacity-100 transition-opacity" />
                        </div>
                      </CardContent>
                    </Card>
                  </motion.div>
                ))}
              </div>
            ) : (
              <Card>
                <CardContent className="py-0">
                  <EmptyContentState
                    icon={Layers}
                    title="No clusters yet"
                    description="Clusters group related keywords together to help plan comprehensive content coverage."
                    action={{
                      label: 'Research Keywords',
                      onClick: () => setShowResearchModal(true),
                      icon: Sparkles,
                    }}
                  />
                </CardContent>
              </Card>
            )}
          </TabsContent>
        </Tabs>
      </motion.div>

      {/* Research Modal */}
      <KeywordResearchModal
        open={showResearchModal}
        onOpenChange={setShowResearchModal}
        onComplete={handleResearchComplete}
      />
    </PageLayout>
  );
}
