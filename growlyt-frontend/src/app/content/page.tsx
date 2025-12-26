'use client';

import { motion } from 'framer-motion';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Skeleton } from '@/components/ui/skeleton';
import {
  FileText,
  Search,
  Target,
  Wand2,
  Calendar,
  RefreshCw,
  TrendingUp,
  Plus,
  ArrowRight,
  Globe,
  Edit3,
  Eye,
  BarChart3,
  Sparkles,
} from 'lucide-react';
import { useArticleStats } from '@/hooks/useContent';
import { formatNumber } from '@/lib/utils';
import Link from 'next/link';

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
  const { data: stats, isLoading: isLoadingStats } = useArticleStats();

  return (
    <div className="space-y-8">
      {/* Page Header */}
      <motion.div
        initial={{ opacity: 0, y: -10 }}
        animate={{ opacity: 1, y: 0 }}
        className="flex flex-col gap-4 md:flex-row md:items-center md:justify-between"
      >
        <div>
          <h1 className="text-3xl font-bold tracking-tight">Content Hub</h1>
          <p className="text-muted-foreground">
            Create, manage, and optimize your content for maximum impact
          </p>
        </div>
        <Button onClick={() => window.location.href = '/content/create'} className="gap-2">
          <Sparkles className="h-4 w-4" />
          Generate Content
        </Button>
      </motion.div>

      {/* Stats Overview */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.05 }}
        className="grid gap-4 md:grid-cols-2 lg:grid-cols-5"
      >
        {isLoadingStats ? (
          Array.from({ length: 5 }).map((_, i) => (
            <Skeleton key={i} className="h-24" />
          ))
        ) : (
          [
            { label: 'Total Articles', value: stats?.totalArticles || 0, icon: FileText, color: 'text-blue-600', bg: 'bg-blue-100' },
            { label: 'Published', value: stats?.publishedArticles || 0, icon: Globe, color: 'text-emerald-600', bg: 'bg-emerald-100' },
            { label: 'Drafts', value: stats?.draftArticles || 0, icon: Edit3, color: 'text-amber-600', bg: 'bg-amber-100' },
            { label: 'Total Views', value: stats?.totalViews || 0, icon: Eye, color: 'text-purple-600', bg: 'bg-purple-100' },
            { label: 'Avg SEO Score', value: stats?.avgSeoScore || 0, icon: TrendingUp, color: 'text-rose-600', bg: 'bg-rose-100' },
          ].map((stat) => (
            <Card key={stat.label}>
              <CardContent className="p-4">
                <div className="flex items-center gap-3">
                  <div className={`flex h-10 w-10 items-center justify-center rounded-lg ${stat.bg}`}>
                    <stat.icon className={`h-5 w-5 ${stat.color}`} />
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

      {/* Quick Actions */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.1 }}
      >
        <h2 className="text-lg font-semibold mb-4">Quick Actions</h2>
        <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-4">
          {quickActions.map((action, index) => (
            <motion.div
              key={action.name}
              initial={{ opacity: 0, scale: 0.95 }}
              animate={{ opacity: 1, scale: 1 }}
              transition={{ delay: 0.1 + index * 0.05 }}
            >
              <Link href={action.href}>
                <Card className="group cursor-pointer hover:shadow-lg transition-all duration-300 overflow-hidden">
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
            </motion.div>
          ))}
        </div>
      </motion.div>

      {/* All Content Sections */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.2 }}
      >
        <h2 className="text-lg font-semibold mb-4">Content Sections</h2>
        <div className="grid gap-4 md:grid-cols-2 lg:grid-cols-3">
          {contentSections.map((section, index) => (
            <motion.div
              key={section.name}
              initial={{ opacity: 0, y: 10 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ delay: 0.2 + index * 0.03 }}
            >
              <Link href={section.href}>
                <Card className="group cursor-pointer hover:shadow-md hover:border-primary/50 transition-all duration-200">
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
            </motion.div>
          ))}
        </div>
      </motion.div>

      {/* Getting Started Tips */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.3 }}
      >
        <Card className="bg-gradient-to-r from-primary/5 to-primary/10 border-primary/20">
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
      </motion.div>
    </div>
  );
}
