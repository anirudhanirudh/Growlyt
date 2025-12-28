'use client';

import { useState } from 'react';
import { motion } from 'framer-motion';
import {
  Lightbulb,
  TrendingUp,
  CheckCircle2,
  Clock,
  ArrowRight,
  ThumbsUp,
  ThumbsDown,
  Sparkles,
  Target,
  MousePointer,
  FormInput,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { Progress } from '@/components/ui/progress';

// Mock recommendations data
const mockRecommendations = [
  {
    id: '1',
    type: 'cta_optimization',
    title: 'Improve Hero CTA Visibility',
    description: 'Your hero section CTA button has low contrast. Increasing color contrast could improve click-through rate by 15-25%.',
    impact: 'high',
    effort: 'low',
    confidence: 92,
    category: 'conversion',
    page: '/homepage',
    status: 'pending',
    potentialImprovement: '+18%',
    basedOn: 'Heatmap analysis showing low engagement',
  },
  {
    id: '2',
    type: 'form_optimization',
    title: 'Simplify Checkout Form',
    description: 'Form analytics show 45% drop-off at the address field. Consider using address autocomplete to reduce friction.',
    impact: 'high',
    effort: 'medium',
    confidence: 88,
    category: 'conversion',
    page: '/checkout',
    status: 'pending',
    potentialImprovement: '+12%',
    basedOn: 'Form analytics showing high abandonment',
  },
  {
    id: '3',
    type: 'layout_change',
    title: 'Add Trust Badges Near CTA',
    description: 'Session recordings show users hesitating before clicking "Buy Now". Adding trust badges could increase confidence.',
    impact: 'medium',
    effort: 'low',
    confidence: 85,
    category: 'trust',
    page: '/pricing',
    status: 'pending',
    potentialImprovement: '+8%',
    basedOn: 'Session recording analysis',
  },
  {
    id: '4',
    type: 'content_optimization',
    title: 'Shorten Product Descriptions',
    description: 'Scroll depth heatmaps show users rarely read past the first paragraph. Consider bullet points for key features.',
    impact: 'medium',
    effort: 'low',
    confidence: 78,
    category: 'engagement',
    page: '/products/*',
    status: 'implemented',
    potentialImprovement: '+6%',
    basedOn: 'Scroll heatmap analysis',
  },
  {
    id: '5',
    type: 'mobile_optimization',
    title: 'Increase Mobile Button Size',
    description: 'Mobile sessions show rage clicks on small buttons. Increasing touch target size could improve mobile conversions.',
    impact: 'high',
    effort: 'low',
    confidence: 95,
    category: 'mobile',
    page: 'site-wide',
    status: 'pending',
    potentialImprovement: '+22%',
    basedOn: 'Mobile frustration analysis',
  },
];

function getImpactBadge(impact: string) {
  switch (impact) {
    case 'high':
      return <Badge className="bg-green-500">High Impact</Badge>;
    case 'medium':
      return <Badge className="bg-yellow-500">Medium Impact</Badge>;
    case 'low':
      return <Badge variant="secondary">Low Impact</Badge>;
    default:
      return <Badge variant="outline">{impact}</Badge>;
  }
}

function getEffortBadge(effort: string) {
  switch (effort) {
    case 'low':
      return <Badge variant="outline" className="border-green-500 text-green-600">Low Effort</Badge>;
    case 'medium':
      return <Badge variant="outline" className="border-yellow-500 text-yellow-600">Medium Effort</Badge>;
    case 'high':
      return <Badge variant="outline" className="border-red-500 text-red-600">High Effort</Badge>;
    default:
      return <Badge variant="outline">{effort}</Badge>;
  }
}

function getCategoryIcon(category: string) {
  switch (category) {
    case 'conversion':
      return Target;
    case 'engagement':
      return MousePointer;
    case 'trust':
      return CheckCircle2;
    case 'mobile':
      return FormInput;
    default:
      return Lightbulb;
  }
}

export default function RecommendationsPage() {
  const [filter, setFilter] = useState<'all' | 'pending' | 'implemented'>('all');

  const filteredRecommendations = mockRecommendations.filter(r => {
    if (filter === 'all') return true;
    return r.status === filter;
  });

  const pendingCount = mockRecommendations.filter(r => r.status === 'pending').length;
  const implementedCount = mockRecommendations.filter(r => r.status === 'implemented').length;
  const highImpactCount = mockRecommendations.filter(r => r.impact === 'high').length;

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold">AI Recommendations</h1>
          <p className="text-muted-foreground">
            Data-driven suggestions to improve your conversion rate
          </p>
        </div>
        <Button variant="outline">
          <Sparkles className="h-4 w-4 mr-2" />
          Generate New
        </Button>
      </div>

      {/* Stats */}
      <div className="grid gap-4 md:grid-cols-4">
        <Card>
          <CardHeader className="flex flex-row items-center justify-between pb-2">
            <CardTitle className="text-sm font-medium">Pending</CardTitle>
            <Clock className="h-4 w-4 text-muted-foreground" />
          </CardHeader>
          <CardContent>
            <div className="text-2xl font-bold">{pendingCount}</div>
            <p className="text-xs text-muted-foreground">Awaiting review</p>
          </CardContent>
        </Card>

        <Card>
          <CardHeader className="flex flex-row items-center justify-between pb-2">
            <CardTitle className="text-sm font-medium">High Impact</CardTitle>
            <TrendingUp className="h-4 w-4 text-muted-foreground" />
          </CardHeader>
          <CardContent>
            <div className="text-2xl font-bold text-green-600">{highImpactCount}</div>
            <p className="text-xs text-muted-foreground">Priority recommendations</p>
          </CardContent>
        </Card>

        <Card>
          <CardHeader className="flex flex-row items-center justify-between pb-2">
            <CardTitle className="text-sm font-medium">Implemented</CardTitle>
            <CheckCircle2 className="h-4 w-4 text-muted-foreground" />
          </CardHeader>
          <CardContent>
            <div className="text-2xl font-bold">{implementedCount}</div>
            <p className="text-xs text-muted-foreground">Changes applied</p>
          </CardContent>
        </Card>

        <Card>
          <CardHeader className="flex flex-row items-center justify-between pb-2">
            <CardTitle className="text-sm font-medium">Est. Improvement</CardTitle>
            <Target className="h-4 w-4 text-muted-foreground" />
          </CardHeader>
          <CardContent>
            <div className="text-2xl font-bold text-green-600">+32%</div>
            <p className="text-xs text-muted-foreground">If all implemented</p>
          </CardContent>
        </Card>
      </div>

      {/* Filters */}
      <div className="flex gap-2">
        <Button
          variant={filter === 'all' ? 'default' : 'outline'}
          size="sm"
          onClick={() => setFilter('all')}
        >
          All ({mockRecommendations.length})
        </Button>
        <Button
          variant={filter === 'pending' ? 'default' : 'outline'}
          size="sm"
          onClick={() => setFilter('pending')}
        >
          Pending ({pendingCount})
        </Button>
        <Button
          variant={filter === 'implemented' ? 'default' : 'outline'}
          size="sm"
          onClick={() => setFilter('implemented')}
        >
          Implemented ({implementedCount})
        </Button>
      </div>

      {/* Recommendations List */}
      <div className="space-y-4">
        {filteredRecommendations.map((rec, index) => {
          const CategoryIcon = getCategoryIcon(rec.category);

          return (
            <motion.div
              key={rec.id}
              initial={{ opacity: 0, y: 20 }}
              animate={{ opacity: 1, y: 0 }}
              transition={{ delay: index * 0.1 }}
            >
              <Card className={rec.status === 'implemented' ? 'opacity-60' : ''}>
                <CardContent className="p-6">
                  <div className="flex items-start gap-4">
                    <div className="h-12 w-12 rounded-lg bg-primary/10 flex items-center justify-center flex-shrink-0">
                      <CategoryIcon className="h-6 w-6 text-primary" />
                    </div>

                    <div className="flex-1">
                      <div className="flex items-start justify-between mb-2">
                        <div>
                          <div className="flex items-center gap-2 mb-1">
                            <h3 className="font-semibold text-lg">{rec.title}</h3>
                            {rec.status === 'implemented' && (
                              <Badge variant="outline" className="border-green-500 text-green-600">
                                <CheckCircle2 className="h-3 w-3 mr-1" />
                                Implemented
                              </Badge>
                            )}
                          </div>
                          <p className="text-sm text-muted-foreground mb-3">{rec.description}</p>
                          <div className="flex items-center gap-2 flex-wrap">
                            {getImpactBadge(rec.impact)}
                            {getEffortBadge(rec.effort)}
                            <Badge variant="secondary">{rec.page}</Badge>
                            <span className="text-sm text-green-600 font-medium">
                              {rec.potentialImprovement} potential
                            </span>
                          </div>
                        </div>

                        <div className="text-right">
                          <div className="text-sm text-muted-foreground mb-1">Confidence</div>
                          <div className="flex items-center gap-2">
                            <Progress value={rec.confidence} className="w-20 h-2" />
                            <span className="font-medium text-sm">{rec.confidence}%</span>
                          </div>
                        </div>
                      </div>

                      <div className="flex items-center justify-between mt-4 pt-4 border-t">
                        <p className="text-xs text-muted-foreground">
                          Based on: {rec.basedOn}
                        </p>

                        {rec.status === 'pending' && (
                          <div className="flex items-center gap-2">
                            <Button variant="ghost" size="sm">
                              <ThumbsDown className="h-4 w-4 mr-1" />
                              Dismiss
                            </Button>
                            <Button size="sm">
                              Create Experiment
                              <ArrowRight className="h-4 w-4 ml-1" />
                            </Button>
                          </div>
                        )}
                      </div>
                    </div>
                  </div>
                </CardContent>
              </Card>
            </motion.div>
          );
        })}
      </div>
    </div>
  );
}
