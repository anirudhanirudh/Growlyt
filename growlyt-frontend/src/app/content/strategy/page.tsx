'use client';

import { useState } from 'react';
import { motion } from 'framer-motion';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { Skeleton } from '@/components/ui/skeleton';
import {
  FileText,
  Plus,
  Sparkles,
  CheckCircle2,
  Clock,
  Edit3,
  Wand2,
  Lightbulb,
  Target,
  TrendingUp,
} from 'lucide-react';
import { BriefCard } from '@/components/content/briefs/BriefCard';
import { GenerateBriefModal } from '@/components/content/briefs/GenerateBriefModal';
import { EmptyContentState } from '@/components/content/shared/EmptyContentState';
import { useBriefs, useDeleteBrief, useGenerateArticle } from '@/hooks/useContent';
import { formatNumber } from '@/lib/utils';
import type { ContentBrief, BriefStatus } from '@/types/content';

export default function ContentStrategyPage() {
  const [showGenerateModal, setShowGenerateModal] = useState(false);
  const [activeTab, setActiveTab] = useState<BriefStatus | 'all'>('all');

  const { data: briefsData, isLoading } = useBriefs();
  const deleteBrief = useDeleteBrief();
  const generateArticle = useGenerateArticle();

  const briefs = briefsData?.content || [];

  const filteredBriefs = activeTab === 'all'
    ? briefs
    : briefs.filter((b) => b.status === activeTab);

  const stats = {
    total: briefs.length,
    draft: briefs.filter((b) => b.status === 'DRAFT').length,
    approved: briefs.filter((b) => b.status === 'APPROVED').length,
    inProgress: briefs.filter((b) => b.status === 'IN_PROGRESS').length,
    completed: briefs.filter((b) => b.status === 'COMPLETED').length,
  };

  const handleGenerateArticle = async (brief: ContentBrief) => {
    await generateArticle.mutateAsync({
      briefId: brief.id,
      options: {
        targetWordCount: brief.targetWordCount,
        includeFaq: true,
        citeSources: true,
      },
    });
  };

  const handleDeleteBrief = async (brief: ContentBrief) => {
    await deleteBrief.mutateAsync(brief.id);
  };

  return (
    <div className="space-y-6">
      {/* Page Header */}
      <motion.div
        initial={{ opacity: 0, y: -10 }}
        animate={{ opacity: 1, y: 0 }}
        className="flex flex-col gap-4 md:flex-row md:items-center md:justify-between"
      >
        <div>
          <h1 className="text-3xl font-bold tracking-tight">Content Strategy</h1>
          <p className="text-muted-foreground">
            Plan and manage your content briefs before writing
          </p>
        </div>
        <div className="flex gap-2">
          <Button variant="outline" onClick={() => setShowGenerateModal(true)}>
            <Sparkles className="mr-2 h-4 w-4" />
            AI Generate Brief
          </Button>
          <Button>
            <Plus className="mr-2 h-4 w-4" />
            New Brief
          </Button>
        </div>
      </motion.div>

      {/* Stats Cards */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.05 }}
        className="grid gap-4 md:grid-cols-4"
      >
        {[
          { label: 'Total Briefs', value: stats.total, icon: FileText, color: 'text-blue-600', bg: 'bg-blue-100' },
          { label: 'Pending Approval', value: stats.draft, icon: Clock, color: 'text-amber-600', bg: 'bg-amber-100' },
          { label: 'In Progress', value: stats.inProgress, icon: Edit3, color: 'text-purple-600', bg: 'bg-purple-100' },
          { label: 'Completed', value: stats.completed, icon: CheckCircle2, color: 'text-emerald-600', bg: 'bg-emerald-100' },
        ].map((stat, i) => (
          <Card key={stat.label}>
            <CardContent className="p-4">
              <div className="flex items-center gap-3">
                <div className={`flex h-10 w-10 items-center justify-center rounded-lg ${stat.bg}`}>
                  <stat.icon className={`h-5 w-5 ${stat.color}`} />
                </div>
                <div>
                  <p className="text-xs text-muted-foreground">{stat.label}</p>
                  <p className="text-2xl font-bold">{stat.value}</p>
                </div>
              </div>
            </CardContent>
          </Card>
        ))}
      </motion.div>

      {/* Strategy Tips */}
      {briefs.length > 0 && briefs.length < 5 && (
        <motion.div
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.1 }}
        >
          <Card className="border-amber-200 bg-amber-50">
            <CardContent className="p-4">
              <div className="flex items-start gap-3">
                <Lightbulb className="h-5 w-5 text-amber-600 mt-0.5" />
                <div className="space-y-1">
                  <p className="font-medium text-amber-900">Content Strategy Tip</p>
                  <p className="text-sm text-amber-700">
                    Build a content buffer by creating at least 4-8 briefs ahead of your publishing schedule.
                    This ensures consistent content quality and gives time for proper research.
                  </p>
                </div>
              </div>
            </CardContent>
          </Card>
        </motion.div>
      )}

      {/* Main Content */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.15 }}
      >
        <Tabs value={activeTab} onValueChange={(v) => setActiveTab(v as BriefStatus | 'all')}>
          <TabsList>
            <TabsTrigger value="all" className="gap-2">
              <FileText className="h-4 w-4" />
              All Briefs
              {stats.total > 0 && (
                <span className="ml-1 rounded-full bg-primary/10 px-2 py-0.5 text-xs">
                  {stats.total}
                </span>
              )}
            </TabsTrigger>
            <TabsTrigger value="DRAFT" className="gap-2">
              <Edit3 className="h-4 w-4" />
              Draft
              {stats.draft > 0 && (
                <span className="ml-1 rounded-full bg-amber-100 text-amber-700 px-2 py-0.5 text-xs">
                  {stats.draft}
                </span>
              )}
            </TabsTrigger>
            <TabsTrigger value="APPROVED" className="gap-2">
              <CheckCircle2 className="h-4 w-4" />
              Approved
            </TabsTrigger>
            <TabsTrigger value="IN_PROGRESS" className="gap-2">
              <Wand2 className="h-4 w-4" />
              In Progress
            </TabsTrigger>
          </TabsList>

          <TabsContent value={activeTab} className="mt-6">
            {isLoading ? (
              <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
                {Array.from({ length: 6 }).map((_, i) => (
                  <Skeleton key={i} className="h-64" />
                ))}
              </div>
            ) : filteredBriefs.length === 0 ? (
              <Card>
                <CardContent className="py-0">
                  <EmptyContentState
                    icon={FileText}
                    title={activeTab === 'all' ? "No content briefs yet" : `No ${activeTab.toLowerCase().replace('_', ' ')} briefs`}
                    description={activeTab === 'all'
                      ? "Create content briefs to plan your articles before writing. AI can help generate comprehensive briefs from your target keywords."
                      : "Briefs in this status will appear here."
                    }
                    action={activeTab === 'all' ? {
                      label: 'Generate Brief with AI',
                      onClick: () => setShowGenerateModal(true),
                      icon: Sparkles,
                    } : undefined}
                    secondaryAction={activeTab === 'all' ? {
                      label: 'Create Manually',
                      onClick: () => console.log('Create manually'),
                    } : undefined}
                  />
                </CardContent>
              </Card>
            ) : (
              <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
                {filteredBriefs.map((brief, index) => (
                  <BriefCard
                    key={brief.id}
                    brief={brief}
                    index={index}
                    onClick={() => window.location.href = `/content/strategy/${brief.id}`}
                    onEdit={() => window.location.href = `/content/strategy/${brief.id}/edit`}
                    onGenerate={() => handleGenerateArticle(brief)}
                    onDelete={() => handleDeleteBrief(brief)}
                  />
                ))}
              </div>
            )}
          </TabsContent>
        </Tabs>
      </motion.div>

      {/* Quick Actions */}
      {briefs.length > 0 && (
        <motion.div
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.2 }}
          className="grid gap-4 md:grid-cols-3"
        >
          <Card className="cursor-pointer hover:shadow-md transition-shadow" onClick={() => window.location.href = '/content/keywords'}>
            <CardContent className="p-4">
              <div className="flex items-center gap-3">
                <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-blue-100">
                  <Target className="h-5 w-5 text-blue-600" />
                </div>
                <div>
                  <p className="font-medium">Find Keywords</p>
                  <p className="text-xs text-muted-foreground">Discover new content opportunities</p>
                </div>
              </div>
            </CardContent>
          </Card>

          <Card className="cursor-pointer hover:shadow-md transition-shadow" onClick={() => window.location.href = '/content/create'}>
            <CardContent className="p-4">
              <div className="flex items-center gap-3">
                <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-purple-100">
                  <Wand2 className="h-5 w-5 text-purple-600" />
                </div>
                <div>
                  <p className="font-medium">Generate Content</p>
                  <p className="text-xs text-muted-foreground">AI-powered article creation</p>
                </div>
              </div>
            </CardContent>
          </Card>

          <Card className="cursor-pointer hover:shadow-md transition-shadow" onClick={() => window.location.href = '/content/calendar'}>
            <CardContent className="p-4">
              <div className="flex items-center gap-3">
                <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-emerald-100">
                  <TrendingUp className="h-5 w-5 text-emerald-600" />
                </div>
                <div>
                  <p className="font-medium">Plan Schedule</p>
                  <p className="text-xs text-muted-foreground">Organize your content calendar</p>
                </div>
              </div>
            </CardContent>
          </Card>
        </motion.div>
      )}

      {/* Generate Brief Modal */}
      <GenerateBriefModal
        open={showGenerateModal}
        onOpenChange={setShowGenerateModal}
      />
    </div>
  );
}
