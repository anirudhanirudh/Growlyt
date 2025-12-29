'use client';

import { useState } from 'react';
import Link from 'next/link';
import { motion } from 'framer-motion';
import {
  FlaskConical,
  Plus,
  Play,
  Pause,
  CheckCircle2,
  Clock,
  TrendingUp,
  Users,
  Filter,
  Search,
  MoreHorizontal,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Card, CardContent, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { Progress } from '@/components/ui/progress';

// Mock data for experiments
const mockExperiments = [
  {
    id: '1',
    name: 'Hero CTA Button Color',
    description: 'Testing green vs blue CTA button on homepage hero',
    status: 'running',
    type: 'ab_test',
    startedAt: '2024-12-20T10:00:00Z',
    visitors: 2450,
    conversions: 186,
    conversionRate: 7.6,
    improvement: 12.5,
    confidence: 94,
    variants: [
      { name: 'Control (Blue)', visitors: 1225, conversions: 85 },
      { name: 'Variant A (Green)', visitors: 1225, conversions: 101 },
    ],
  },
  {
    id: '2',
    name: 'Pricing Page Layout',
    description: 'Testing horizontal vs vertical pricing cards',
    status: 'running',
    type: 'ab_test',
    startedAt: '2024-12-15T08:00:00Z',
    visitors: 5680,
    conversions: 312,
    conversionRate: 5.5,
    improvement: -3.2,
    confidence: 78,
    variants: [
      { name: 'Control (Horizontal)', visitors: 2840, conversions: 162 },
      { name: 'Variant A (Vertical)', visitors: 2840, conversions: 150 },
    ],
  },
  {
    id: '3',
    name: 'Checkout Form Steps',
    description: 'Single page vs multi-step checkout',
    status: 'completed',
    type: 'ab_test',
    startedAt: '2024-12-01T10:00:00Z',
    endedAt: '2024-12-14T10:00:00Z',
    visitors: 12450,
    conversions: 1120,
    conversionRate: 9.0,
    improvement: 18.4,
    confidence: 99,
    winner: 'Variant A',
    variants: [
      { name: 'Control (Single Page)', visitors: 6225, conversions: 498 },
      { name: 'Variant A (Multi-step)', visitors: 6225, conversions: 622 },
    ],
  },
  {
    id: '4',
    name: 'Newsletter Popup Timing',
    description: 'Testing 5s vs 15s delay for newsletter popup',
    status: 'draft',
    type: 'ab_test',
    visitors: 0,
    conversions: 0,
    conversionRate: 0,
    variants: [
      { name: 'Control (5 seconds)', visitors: 0, conversions: 0 },
      { name: 'Variant A (15 seconds)', visitors: 0, conversions: 0 },
    ],
  },
];

function getStatusBadge(status: string) {
  switch (status) {
    case 'running':
      return <Badge className="bg-green-500"><Play className="h-3 w-3 mr-1" />Running</Badge>;
    case 'paused':
      return <Badge variant="secondary"><Pause className="h-3 w-3 mr-1" />Paused</Badge>;
    case 'completed':
      return <Badge variant="outline"><CheckCircle2 className="h-3 w-3 mr-1" />Completed</Badge>;
    case 'draft':
      return <Badge variant="secondary"><Clock className="h-3 w-3 mr-1" />Draft</Badge>;
    default:
      return <Badge variant="outline">{status}</Badge>;
  }
}

export default function ExperimentsPage() {
  const [searchQuery, setSearchQuery] = useState('');

  const runningCount = mockExperiments.filter(e => e.status === 'running').length;
  const totalVisitors = mockExperiments.reduce((sum, e) => sum + e.visitors, 0);

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex items-center justify-between">
        <div>
          <h1 className="text-2xl font-bold">A/B Experiments</h1>
          <p className="text-muted-foreground">
            Create and manage conversion experiments
          </p>
        </div>
        <Link href="/cro/experiments/new">
          <Button>
            <Plus className="h-4 w-4 mr-2" />
            New Experiment
          </Button>
        </Link>
      </div>

      {/* Stats */}
      <div className="grid gap-4 md:grid-cols-4">
        <Card>
          <CardHeader className="flex flex-row items-center justify-between pb-2">
            <CardTitle className="text-sm font-medium">Active Experiments</CardTitle>
            <FlaskConical className="h-4 w-4 text-muted-foreground" />
          </CardHeader>
          <CardContent>
            <div className="text-2xl font-bold">{runningCount}</div>
            <p className="text-xs text-muted-foreground">Currently running</p>
          </CardContent>
        </Card>

        <Card>
          <CardHeader className="flex flex-row items-center justify-between pb-2">
            <CardTitle className="text-sm font-medium">Total Visitors</CardTitle>
            <Users className="h-4 w-4 text-muted-foreground" />
          </CardHeader>
          <CardContent>
            <div className="text-2xl font-bold">{totalVisitors.toLocaleString()}</div>
            <p className="text-xs text-muted-foreground">Across all experiments</p>
          </CardContent>
        </Card>

        <Card>
          <CardHeader className="flex flex-row items-center justify-between pb-2">
            <CardTitle className="text-sm font-medium">Avg. Improvement</CardTitle>
            <TrendingUp className="h-4 w-4 text-muted-foreground" />
          </CardHeader>
          <CardContent>
            <div className="text-2xl font-bold text-green-600">+9.2%</div>
            <p className="text-xs text-muted-foreground">From winning variants</p>
          </CardContent>
        </Card>

        <Card>
          <CardHeader className="flex flex-row items-center justify-between pb-2">
            <CardTitle className="text-sm font-medium">Win Rate</CardTitle>
            <CheckCircle2 className="h-4 w-4 text-muted-foreground" />
          </CardHeader>
          <CardContent>
            <div className="text-2xl font-bold">67%</div>
            <p className="text-xs text-muted-foreground">Experiments with winners</p>
          </CardContent>
        </Card>
      </div>

      {/* Filters */}
      <div className="flex flex-col gap-4 sm:flex-row sm:items-center">
        <div className="relative flex-1 max-w-sm">
          <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
          <Input
            placeholder="Search experiments..."
            value={searchQuery}
            onChange={(e) => setSearchQuery(e.target.value)}
            className="pl-9"
          />
        </div>
        <Button variant="outline" size="sm">
          <Filter className="h-4 w-4 mr-2" />
          Filters
        </Button>
      </div>

      {/* Experiments List */}
      <div className="space-y-4">
        {mockExperiments.map((experiment, index) => (
          <motion.div
            key={experiment.id}
            initial={{ opacity: 0, y: 20 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: index * 0.1 }}
          >
            <Link href={`/cro/experiments/${experiment.id}`}>
              <Card className="hover:shadow-md transition-shadow cursor-pointer">
                <CardContent className="p-6">
                  <div className="flex items-start justify-between mb-4">
                    <div>
                      <div className="flex items-center gap-3 mb-1">
                        <h3 className="font-semibold text-lg">{experiment.name}</h3>
                        {getStatusBadge(experiment.status)}
                        {experiment.winner && (
                          <Badge variant="default" className="bg-green-500">
                            Winner: {experiment.winner}
                          </Badge>
                        )}
                      </div>
                      <p className="text-sm text-muted-foreground">{experiment.description}</p>
                    </div>
                    <Button variant="ghost" size="icon">
                      <MoreHorizontal className="h-4 w-4" />
                    </Button>
                  </div>

                  {experiment.status !== 'draft' && (
                    <div className="grid grid-cols-4 gap-4 mb-4">
                      <div>
                        <p className="text-sm text-muted-foreground">Visitors</p>
                        <p className="font-semibold">{experiment.visitors.toLocaleString()}</p>
                      </div>
                      <div>
                        <p className="text-sm text-muted-foreground">Conversions</p>
                        <p className="font-semibold">{experiment.conversions.toLocaleString()}</p>
                      </div>
                      <div>
                        <p className="text-sm text-muted-foreground">Conversion Rate</p>
                        <p className="font-semibold">{experiment.conversionRate}%</p>
                      </div>
                      <div>
                        <p className="text-sm text-muted-foreground">Improvement</p>
                        <p className={`font-semibold ${(experiment.improvement ?? 0) >= 0 ? 'text-green-600' : 'text-red-600'}`}>
                          {(experiment.improvement ?? 0) >= 0 ? '+' : ''}{experiment.improvement ?? 0}%
                        </p>
                      </div>
                    </div>
                  )}

                  {experiment.confidence && (
                    <div className="space-y-2">
                      <div className="flex items-center justify-between text-sm">
                        <span className="text-muted-foreground">Statistical Confidence</span>
                        <span className="font-medium">{experiment.confidence}%</span>
                      </div>
                      <Progress value={experiment.confidence} className="h-2" />
                    </div>
                  )}
                </CardContent>
              </Card>
            </Link>
          </motion.div>
        ))}
      </div>
    </div>
  );
}
