'use client';

import { useState } from 'react';
import { motion } from 'framer-motion';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import {
  Wand2,
  FileText,
  Sparkles,
  PenLine,
  Target,
  Layers,
  ArrowRight,
  Zap,
  BookOpen,
  ListChecks,
  MessageSquare,
  BarChart3,
} from 'lucide-react';
import { GenerateArticleModal } from '@/components/content/articles/GenerateArticleModal';
import { GenerateBriefModal } from '@/components/content/briefs/GenerateBriefModal';
import { useBriefs, useArticleStats } from '@/hooks/useContent';

export default function ContentCreationStudioPage() {
  const [showGenerateArticle, setShowGenerateArticle] = useState(false);
  const [showGenerateBrief, setShowGenerateBrief] = useState(false);

  const { data: briefsData } = useBriefs({ status: 'APPROVED' });
  const { data: stats } = useArticleStats();

  const approvedBriefs = briefsData?.content?.length || 0;

  const creationOptions = [
    {
      id: 'ai-article',
      title: 'AI Article Generation',
      description: 'Generate a complete, SEO-optimized article using AI',
      icon: Wand2,
      color: 'from-purple-500 to-indigo-500',
      bgColor: 'bg-gradient-to-br from-purple-50 to-indigo-50',
      features: [
        'Generate from brief or keywords',
        'Multiple writing tones',
        'SEO optimization included',
        'Auto-generated images',
      ],
      action: () => setShowGenerateArticle(true),
      buttonText: 'Start AI Generation',
      recommended: true,
    },
    {
      id: 'brief-first',
      title: 'Brief First Approach',
      description: 'Create a detailed content brief, then generate or write',
      icon: FileText,
      color: 'from-blue-500 to-cyan-500',
      bgColor: 'bg-gradient-to-br from-blue-50 to-cyan-50',
      features: [
        'AI-powered brief generation',
        'Competitor analysis',
        'Content outline creation',
        'Better content strategy',
      ],
      action: () => setShowGenerateBrief(true),
      buttonText: 'Generate Brief',
      badge: approvedBriefs > 0 ? `${approvedBriefs} briefs ready` : undefined,
    },
    {
      id: 'manual',
      title: 'Manual Writing',
      description: 'Write your article from scratch with AI assistance',
      icon: PenLine,
      color: 'from-emerald-500 to-teal-500',
      bgColor: 'bg-gradient-to-br from-emerald-50 to-teal-50',
      features: [
        'Full control over content',
        'AI writing suggestions',
        'Real-time SEO scoring',
        'Version history',
      ],
      action: () => window.location.href = '/content/articles/new',
      buttonText: 'Start Writing',
    },
  ];

  const quickActions = [
    {
      title: 'From Quick Win Keywords',
      description: 'Create content targeting low-competition opportunities',
      icon: Zap,
      href: '/content/keywords?tab=quick-wins',
      color: 'text-emerald-600',
      bg: 'bg-emerald-100',
    },
    {
      title: 'From Content Clusters',
      description: 'Build topical authority with cluster-based content',
      icon: Layers,
      href: '/content/keywords?tab=clusters',
      color: 'text-indigo-600',
      bg: 'bg-indigo-100',
    },
    {
      title: 'From Approved Briefs',
      description: 'Generate articles from your ready-to-go briefs',
      icon: BookOpen,
      href: '/content/strategy?tab=approved',
      color: 'text-purple-600',
      bg: 'bg-purple-100',
      count: approvedBriefs,
    },
  ];

  return (
    <div className="space-y-8">
      {/* Page Header */}
      <motion.div
        initial={{ opacity: 0, y: -10 }}
        animate={{ opacity: 1, y: 0 }}
        className="text-center max-w-2xl mx-auto"
      >
        <div className="flex justify-center mb-4">
          <div className="flex h-16 w-16 items-center justify-center rounded-2xl bg-gradient-to-br from-purple-500 to-indigo-500 shadow-lg shadow-purple-500/25">
            <Sparkles className="h-8 w-8 text-white" />
          </div>
        </div>
        <h1 className="text-3xl font-bold tracking-tight mb-2">Content Creation Studio</h1>
        <p className="text-muted-foreground text-lg">
          Choose how you want to create your next piece of content
        </p>
      </motion.div>

      {/* Creation Options */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.1 }}
        className="grid gap-6 md:grid-cols-3"
      >
        {creationOptions.map((option, index) => (
          <motion.div
            key={option.id}
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: 0.1 + index * 0.05 }}
          >
            <Card className={`relative h-full hover:shadow-xl transition-all duration-300 ${option.bgColor} border-0 overflow-hidden group`}>
              {option.recommended && (
                <div className="absolute top-3 right-3">
                  <span className="px-2 py-1 text-xs font-semibold rounded-full bg-gradient-to-r from-purple-500 to-indigo-500 text-white">
                    Recommended
                  </span>
                </div>
              )}
              {option.badge && (
                <div className="absolute top-3 right-3">
                  <span className="px-2 py-1 text-xs font-semibold rounded-full bg-blue-500 text-white">
                    {option.badge}
                  </span>
                </div>
              )}
              <CardHeader className="pb-3">
                <div className={`flex h-14 w-14 items-center justify-center rounded-xl bg-gradient-to-br ${option.color} mb-3 shadow-lg shadow-black/10`}>
                  <option.icon className="h-7 w-7 text-white" />
                </div>
                <CardTitle className="text-xl">{option.title}</CardTitle>
                <CardDescription className="text-base">{option.description}</CardDescription>
              </CardHeader>
              <CardContent className="space-y-4">
                <ul className="space-y-2">
                  {option.features.map((feature, i) => (
                    <li key={i} className="flex items-center gap-2 text-sm">
                      <div className="h-1.5 w-1.5 rounded-full bg-current opacity-50" />
                      {feature}
                    </li>
                  ))}
                </ul>
                <Button
                  onClick={option.action}
                  className={`w-full gap-2 ${option.recommended ? 'bg-gradient-to-r from-purple-500 to-indigo-500 hover:from-purple-600 hover:to-indigo-600' : ''}`}
                  variant={option.recommended ? 'default' : 'secondary'}
                >
                  {option.buttonText}
                  <ArrowRight className="h-4 w-4 group-hover:translate-x-1 transition-transform" />
                </Button>
              </CardContent>
            </Card>
          </motion.div>
        ))}
      </motion.div>

      {/* Quick Actions */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.3 }}
        className="space-y-4"
      >
        <h2 className="text-xl font-semibold">Quick Start From...</h2>
        <div className="grid gap-4 md:grid-cols-3">
          {quickActions.map((action, index) => (
            <motion.div
              key={action.title}
              initial={{ opacity: 0, y: 10 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ delay: 0.35 + index * 0.05 }}
            >
              <Card
                className="cursor-pointer hover:shadow-md transition-all group"
                onClick={() => window.location.href = action.href}
              >
                <CardContent className="p-4">
                  <div className="flex items-start gap-3">
                    <div className={`flex h-10 w-10 items-center justify-center rounded-lg ${action.bg} flex-shrink-0`}>
                      <action.icon className={`h-5 w-5 ${action.color}`} />
                    </div>
                    <div className="flex-1 min-w-0">
                      <div className="flex items-center gap-2">
                        <p className="font-medium group-hover:text-primary transition-colors">{action.title}</p>
                        {action.count !== undefined && action.count > 0 && (
                          <span className="px-1.5 py-0.5 text-xs font-semibold rounded bg-primary/10 text-primary">
                            {action.count}
                          </span>
                        )}
                      </div>
                      <p className="text-sm text-muted-foreground mt-0.5">{action.description}</p>
                    </div>
                    <ArrowRight className="h-4 w-4 text-muted-foreground opacity-0 group-hover:opacity-100 transition-opacity flex-shrink-0 mt-3" />
                  </div>
                </CardContent>
              </Card>
            </motion.div>
          ))}
        </div>
      </motion.div>

      {/* Stats Row */}
      {stats && (
        <motion.div
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.5 }}
          className="grid gap-4 md:grid-cols-4"
        >
          {[
            { label: 'Total Articles', value: stats.totalArticles ?? 0, icon: FileText, color: 'text-blue-600' },
            { label: 'Published', value: stats.publishedArticles ?? 0, icon: BarChart3, color: 'text-emerald-600' },
            { label: 'Avg SEO Score', value: stats.avgSeoScore ?? 0, icon: Target, color: 'text-purple-600' },
            { label: 'Total Views', value: stats.totalViews ?? 0, icon: MessageSquare, color: 'text-amber-600' },
          ].map((stat) => (
            <Card key={stat.label}>
              <CardContent className="p-4 flex items-center gap-3">
                <stat.icon className={`h-5 w-5 ${stat.color}`} />
                <div>
                  <p className="text-2xl font-bold">{(stat.value ?? 0).toLocaleString()}</p>
                  <p className="text-xs text-muted-foreground">{stat.label}</p>
                </div>
              </CardContent>
            </Card>
          ))}
        </motion.div>
      )}

      {/* Modals */}
      <GenerateArticleModal
        open={showGenerateArticle}
        onOpenChange={setShowGenerateArticle}
      />
      <GenerateBriefModal
        open={showGenerateBrief}
        onOpenChange={setShowGenerateBrief}
      />
    </div>
  );
}
