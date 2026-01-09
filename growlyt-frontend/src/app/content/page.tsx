'use client';

import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { PageLayout } from '@/components/layouts/page-layout';
import { StatCard, StatCardGrid } from '@/components/ui/stat-card';
import {
  FileText,
  Search,
  Target,
  Wand2,
  Calendar,
  RefreshCw,
  TrendingUp,
  ArrowRight,
  Globe,
  Edit3,
  Eye,
  Sparkles,
} from 'lucide-react';
import { useArticleStats } from '@/hooks/useContent';
import Link from 'next/link';
import { InlineSiteSelector } from '@/components/sites';
import { useSelectedSite } from '@/lib/hooks/useSelectedSite';

const quickActions = [
  {
    name: 'Create Article',
    description: 'Generate new content with AI',
    href: '/content/create',
    icon: Wand2,
    color: 'bg-gradient-to-br from-violet-500 to-purple-600',
  },
  {
    name: 'Keyword Research',
    description: 'Find opportunities',
    href: '/content/keywords',
    icon: Search,
    color: 'bg-gradient-to-br from-blue-500 to-cyan-600',
  },
  {
    name: 'Content Strategy',
    description: 'Plan your content',
    href: '/content/strategy',
    icon: Target,
    color: 'bg-gradient-to-br from-emerald-500 to-teal-600',
  },
  {
    name: 'View Library',
    description: 'Browse all articles',
    href: '/content/library',
    icon: FileText,
    color: 'bg-gradient-to-br from-amber-500 to-orange-600',
  },
];

const contentSections = [
  {
    name: 'Keywords',
    description: 'Research and track target keywords for SEO optimization',
    href: '/content/keywords',
    icon: Search,
    stats: 'keyword research',
  },
  {
    name: 'Strategy',
    description: 'Create content briefs and plan your content strategy',
    href: '/content/strategy',
    icon: Target,
    stats: 'content briefs',
  },
  {
    name: 'Create',
    description: 'Generate high-quality articles using AI assistance',
    href: '/content/create',
    icon: Wand2,
    stats: 'AI generation',
  },
  {
    name: 'Library',
    description: 'Manage all your articles, drafts, and published content',
    href: '/content/library',
    icon: FileText,
    stats: 'all articles',
  },
  {
    name: 'Calendar',
    description: 'Schedule and manage your content publishing timeline',
    href: '/content/calendar',
    icon: Calendar,
    stats: 'schedule',
  },
  {
    name: 'Refresh',
    description: 'Track and update content that needs refreshing',
    href: '/content/refresh',
    icon: RefreshCw,
    stats: 'content updates',
  },
];

export default function ContentDashboardPage() {
  const { selectedSiteId, selectedSite, setSelectedSite, isAllSites } = useSelectedSite({
    showAllSitesOption: true,
  });

  const { data: stats, isLoading: isLoadingStats } = useArticleStats();

  return (
    <PageLayout
      title="Content Hub"
      description="Create, manage, and optimize your content for maximum impact"
      actions={
        <div className="flex items-center gap-3">
          <InlineSiteSelector
            selectedSiteId={selectedSiteId}
            onSiteChange={setSelectedSite}
            showAllSitesOption={true}
          />
          <Button onClick={() => window.location.href = '/content/create'} className="gap-2">
            <Sparkles className="h-4 w-4" />
            Generate Content
          </Button>
        </div>
      }
    >
      {/* Stats Overview */}
      <StatCardGrid columns={4}>
        <StatCard
          title="Total Articles"
          value={stats?.totalArticles || 0}
          icon={FileText}
          loading={isLoadingStats}
        />
        <StatCard
          title="Published"
          value={stats?.publishedArticles || 0}
          icon={Globe}
          variant="success"
          loading={isLoadingStats}
        />
        <StatCard
          title="Drafts"
          value={stats?.draftArticles || 0}
          icon={Edit3}
          variant="warning"
          loading={isLoadingStats}
        />
        <StatCard
          title="Avg SEO Score"
          value={stats?.avgSeoScore || 0}
          icon={TrendingUp}
          description="out of 100"
          loading={isLoadingStats}
        />
      </StatCardGrid>

      {/* Quick Actions */}
      <div className="mt-8">
        <h2 className="text-lg font-semibold mb-4">Quick Actions</h2>
        <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-4">
          {quickActions.map((action) => (
            <Link key={action.name} href={action.href}>
              <Card variant="interactive" className="group overflow-hidden">
                <CardContent className="p-0">
                  <div className={`${action.color} p-4 text-white`}>
                    <action.icon className="h-8 w-8 mb-2" />
                    <h3 className="font-semibold text-lg">{action.name}</h3>
                    <p className="text-white/80 text-sm">{action.description}</p>
                  </div>
                  <div className="p-3 flex items-center justify-between bg-card">
                    <span className="text-sm text-muted-foreground">Get started</span>
                    <ArrowRight className="h-4 w-4 text-muted-foreground group-hover:translate-x-1 transition-transform" />
                  </div>
                </CardContent>
              </Card>
            </Link>
          ))}
        </div>
      </div>

      {/* All Content Sections */}
      <div className="mt-8">
        <h2 className="text-lg font-semibold mb-4">Content Sections</h2>
        <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
          {contentSections.map((section) => (
            <Link key={section.name} href={section.href}>
              <Card variant="interactive" className="group h-full">
                <CardHeader className="pb-2">
                  <div className="flex items-center gap-3">
                    <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-primary/10 text-primary group-hover:bg-primary group-hover:text-primary-foreground transition-colors">
                      <section.icon className="h-5 w-5" />
                    </div>
                    <div>
                      <CardTitle className="text-base">{section.name}</CardTitle>
                      <CardDescription className="text-xs">{section.stats}</CardDescription>
                    </div>
                  </div>
                </CardHeader>
                <CardContent>
                  <p className="text-sm text-muted-foreground">{section.description}</p>
                </CardContent>
              </Card>
            </Link>
          ))}
        </div>
      </div>

      {/* Getting Started Tips */}
      <Card className="mt-8 bg-gradient-to-r from-primary/5 to-primary/10 border-primary/20">
        <CardHeader>
          <CardTitle className="flex items-center gap-2">
            <Sparkles className="h-5 w-5 text-primary" />
            Content Creation Workflow
          </CardTitle>
          <CardDescription>Follow these steps to create optimized content</CardDescription>
        </CardHeader>
        <CardContent>
          <div className="grid gap-4 md:grid-cols-4">
            {[
              { step: 1, title: 'Research Keywords', description: 'Find high-value keywords to target' },
              { step: 2, title: 'Create Strategy', description: 'Plan content briefs and outlines' },
              { step: 3, title: 'Generate Content', description: 'Use AI to create drafts quickly' },
              { step: 4, title: 'Publish & Track', description: 'Monitor performance and refresh' },
            ].map((item) => (
              <div key={item.step} className="flex gap-3">
                <div className="flex h-8 w-8 items-center justify-center rounded-full bg-primary text-primary-foreground font-bold text-sm flex-shrink-0">
                  {item.step}
                </div>
                <div>
                  <h4 className="font-medium text-sm">{item.title}</h4>
                  <p className="text-xs text-muted-foreground">{item.description}</p>
                </div>
              </div>
            ))}
          </div>
        </CardContent>
      </Card>
    </PageLayout>
  );
}
