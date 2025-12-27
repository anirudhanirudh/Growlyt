'use client';

import { useState } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import {
  Lightbulb,
  Search,
  Filter,
  RefreshCw,
  CheckCircle,
  XCircle,
  Play,
  ChevronDown,
  ArrowUpDown,
  Clock,
  TrendingUp,
  Target,
  Link,
  FileText,
  Settings,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import { Checkbox } from '@/components/ui/checkbox';
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from '@/components/ui/table';
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from '@/components/ui/dropdown-menu';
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
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from '@/components/ui/dialog';
import { Textarea } from '@/components/ui/textarea';
import { Label } from '@/components/ui/label';
import {
  useRecommendations,
  useRecommendationAction,
  useRefreshRecommendations,
} from '@/hooks/useCompetitor';
import { useCompetitorStore } from '@/stores/competitorStore';
import { cn, formatNumber } from '@/lib/utils';
import type { StrategyRecommendation, RecommendationType, RecommendationStatus, ImpactLevel } from '@/types/competitor';

// ============================================
// Component
// ============================================

export function RecommendationsTable() {
  const [searchQuery, setSearchQuery] = useState('');
  const [typeFilter, setTypeFilter] = useState<RecommendationType | 'all'>('all');
  const [statusFilter, setStatusFilter] = useState<RecommendationStatus | 'all'>('all');
  const [impactFilter, setImpactFilter] = useState<ImpactLevel | 'all'>('all');
  const [dismissDialog, setDismissDialog] = useState<StrategyRecommendation | null>(null);
  const [dismissReason, setDismissReason] = useState('');

  const {
    selectedRecommendations,
    toggleRecommendationSelection,
    clearRecommendationSelection,
  } = useCompetitorStore();

  const { data: recommendations, isLoading } = useRecommendations({
    type: typeFilter === 'all' ? undefined : typeFilter,
    status: statusFilter === 'all' ? undefined : statusFilter,
    impact: impactFilter === 'all' ? undefined : impactFilter,
  });

  const recAction = useRecommendationAction();
  const refreshRecs = useRefreshRecommendations();

  const handleAction = (rec: StrategyRecommendation, action: string, reason?: string) => {
    recAction.mutate({
      recommendationId: rec.id,
      data: { action, dismissReason: reason },
    });
    if (action === 'dismiss') {
      setDismissDialog(null);
      setDismissReason('');
    }
  };

  const filteredRecs = recommendations?.content?.filter((rec) =>
    rec.title.toLowerCase().includes(searchQuery.toLowerCase())
  );

  const getTypeIcon = (type: RecommendationType) => {
    switch (type) {
      case 'CONTENT':
        return <FileText className="h-4 w-4" />;
      case 'SEO':
        return <Settings className="h-4 w-4" />;
      case 'BACKLINK':
        return <Link className="h-4 w-4" />;
      case 'TECHNICAL':
        return <Settings className="h-4 w-4" />;
      case 'STRATEGY':
        return <Target className="h-4 w-4" />;
      default:
        return <Lightbulb className="h-4 w-4" />;
    }
  };

  const getTypeBadgeColor = (type: RecommendationType) => {
    const colors: Record<RecommendationType, string> = {
      CONTENT: 'bg-blue-100 text-blue-700 dark:bg-blue-900/30 dark:text-blue-400',
      SEO: 'bg-green-100 text-green-700 dark:bg-green-900/30 dark:text-green-400',
      BACKLINK: 'bg-purple-100 text-purple-700 dark:bg-purple-900/30 dark:text-purple-400',
      TECHNICAL: 'bg-orange-100 text-orange-700 dark:bg-orange-900/30 dark:text-orange-400',
      STRATEGY: 'bg-pink-100 text-pink-700 dark:bg-pink-900/30 dark:text-pink-400',
    };
    return colors[type] || '';
  };

  const getImpactBadge = (impact: ImpactLevel) => {
    const config: Record<ImpactLevel, { variant: 'default' | 'secondary' | 'outline'; label: string }> = {
      HIGH: { variant: 'default', label: 'High Impact' },
      MEDIUM: { variant: 'secondary', label: 'Medium Impact' },
      LOW: { variant: 'outline', label: 'Low Impact' },
    };
    return <Badge variant={config[impact].variant}>{config[impact].label}</Badge>;
  };

  const getStatusBadge = (status: RecommendationStatus) => {
    const config: Record<RecommendationStatus, { variant: 'default' | 'secondary' | 'outline' | 'destructive'; label: string }> = {
      PENDING: { variant: 'outline', label: 'Pending' },
      ACCEPTED: { variant: 'secondary', label: 'Accepted' },
      IN_PROGRESS: { variant: 'default', label: 'In Progress' },
      COMPLETED: { variant: 'default', label: 'Completed' },
      DISMISSED: { variant: 'destructive', label: 'Dismissed' },
      EXPIRED: { variant: 'secondary', label: 'Expired' },
    };
    return <Badge variant={config[status].variant}>{config[status].label}</Badge>;
  };

  return (
    <>
      <Card>
        <CardHeader>
          <div className="flex items-center justify-between">
            <div>
              <CardTitle className="flex items-center gap-2">
                <Lightbulb className="h-5 w-5" />
                Strategy Recommendations
              </CardTitle>
              <CardDescription>
                AI-powered suggestions to improve your competitive position
              </CardDescription>
            </div>
            <div className="flex items-center gap-2">
              <Button
                variant="outline"
                size="sm"
                onClick={() => refreshRecs.mutate()}
                disabled={refreshRecs.isPending}
              >
                <RefreshCw className={cn("h-4 w-4 mr-2", refreshRecs.isPending && "animate-spin")} />
                Refresh
              </Button>
            </div>
          </div>
        </CardHeader>
        <CardContent className="space-y-4">
          {/* Filters */}
          <div className="flex flex-wrap items-center gap-4">
            <div className="relative flex-1 max-w-sm">
              <Search className="absolute left-3 top-1/2 h-4 w-4 -translate-y-1/2 text-muted-foreground" />
              <Input
                placeholder="Search recommendations..."
                value={searchQuery}
                onChange={(e) => setSearchQuery(e.target.value)}
                className="pl-9"
              />
            </div>
            <Select value={typeFilter} onValueChange={(v) => setTypeFilter(v as RecommendationType | 'all')}>
              <SelectTrigger className="w-[130px]">
                <SelectValue placeholder="Type" />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="all">All Types</SelectItem>
                <SelectItem value="CONTENT">Content</SelectItem>
                <SelectItem value="SEO">SEO</SelectItem>
                <SelectItem value="BACKLINK">Backlink</SelectItem>
                <SelectItem value="TECHNICAL">Technical</SelectItem>
                <SelectItem value="STRATEGY">Strategy</SelectItem>
              </SelectContent>
            </Select>
            <Select value={statusFilter} onValueChange={(v) => setStatusFilter(v as RecommendationStatus | 'all')}>
              <SelectTrigger className="w-[130px]">
                <SelectValue placeholder="Status" />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="all">All Status</SelectItem>
                <SelectItem value="PENDING">Pending</SelectItem>
                <SelectItem value="ACCEPTED">Accepted</SelectItem>
                <SelectItem value="IN_PROGRESS">In Progress</SelectItem>
                <SelectItem value="COMPLETED">Completed</SelectItem>
              </SelectContent>
            </Select>
            <Select value={impactFilter} onValueChange={(v) => setImpactFilter(v as ImpactLevel | 'all')}>
              <SelectTrigger className="w-[130px]">
                <SelectValue placeholder="Impact" />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="all">All Impact</SelectItem>
                <SelectItem value="HIGH">High</SelectItem>
                <SelectItem value="MEDIUM">Medium</SelectItem>
                <SelectItem value="LOW">Low</SelectItem>
              </SelectContent>
            </Select>
          </div>

          {/* Recommendations List */}
          <div className="space-y-4">
            {isLoading ? (
              Array(3).fill(0).map((_, i) => (
                <RecommendationCardSkeleton key={i} />
              ))
            ) : filteredRecs?.length === 0 ? (
              <div className="text-center py-12">
                <Lightbulb className="h-12 w-12 mx-auto text-muted-foreground opacity-50" />
                <h3 className="mt-4 text-lg font-medium">No recommendations</h3>
                <p className="text-muted-foreground">
                  Add more competitors or wait for the next analysis
                </p>
              </div>
            ) : (
              <AnimatePresence mode="popLayout">
                {filteredRecs?.map((rec, index) => (
                  <motion.div
                    key={rec.id}
                    initial={{ opacity: 0, y: 20 }}
                    animate={{ opacity: 1, y: 0 }}
                    exit={{ opacity: 0, scale: 0.95 }}
                    transition={{ delay: index * 0.05 }}
                  >
                    <RecommendationCard
                      recommendation={rec}
                      onAccept={() => handleAction(rec, 'accept')}
                      onDismiss={() => setDismissDialog(rec)}
                      onStart={() => handleAction(rec, 'start')}
                      onComplete={() => handleAction(rec, 'complete')}
                      getTypeIcon={getTypeIcon}
                      getTypeBadgeColor={getTypeBadgeColor}
                      getImpactBadge={getImpactBadge}
                      getStatusBadge={getStatusBadge}
                    />
                  </motion.div>
                ))}
              </AnimatePresence>
            )}
          </div>
        </CardContent>
      </Card>

      {/* Dismiss Dialog */}
      <Dialog open={!!dismissDialog} onOpenChange={(open) => !open && setDismissDialog(null)}>
        <DialogContent>
          <DialogHeader>
            <DialogTitle>Dismiss Recommendation</DialogTitle>
            <DialogDescription>
              Please provide a reason for dismissing this recommendation.
            </DialogDescription>
          </DialogHeader>
          <div className="py-4">
            <Label htmlFor="dismissReason">Reason</Label>
            <Textarea
              id="dismissReason"
              placeholder="Why are you dismissing this recommendation?"
              value={dismissReason}
              onChange={(e) => setDismissReason(e.target.value)}
              className="mt-2"
            />
          </div>
          <DialogFooter>
            <Button variant="outline" onClick={() => setDismissDialog(null)}>
              Cancel
            </Button>
            <Button
              variant="destructive"
              onClick={() => dismissDialog && handleAction(dismissDialog, 'dismiss', dismissReason)}
              disabled={!dismissReason.trim()}
            >
              Dismiss
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>
    </>
  );
}

// ============================================
// Sub-components
// ============================================

interface RecommendationCardProps {
  recommendation: StrategyRecommendation;
  onAccept: () => void;
  onDismiss: () => void;
  onStart: () => void;
  onComplete: () => void;
  getTypeIcon: (type: RecommendationType) => React.ReactNode;
  getTypeBadgeColor: (type: RecommendationType) => string;
  getImpactBadge: (impact: ImpactLevel) => React.ReactNode;
  getStatusBadge: (status: RecommendationStatus) => React.ReactNode;
}

function RecommendationCard({
  recommendation: rec,
  onAccept,
  onDismiss,
  onStart,
  onComplete,
  getTypeIcon,
  getTypeBadgeColor,
  getImpactBadge,
  getStatusBadge,
}: RecommendationCardProps) {
  const [expanded, setExpanded] = useState(false);

  return (
    <Card className={cn(
      "transition-all hover:border-primary/50",
      rec.status === 'COMPLETED' && "opacity-60"
    )}>
      <CardContent className="p-4">
        <div className="flex items-start gap-4">
          {/* Type Icon */}
          <div className={cn("p-2 rounded-lg", getTypeBadgeColor(rec.recommendationType))}>
            {getTypeIcon(rec.recommendationType)}
          </div>

          {/* Content */}
          <div className="flex-1 min-w-0 space-y-2">
            <div className="flex items-start justify-between gap-4">
              <div>
                <h3 className="font-medium">{rec.title}</h3>
                {rec.competitorName && (
                  <p className="text-sm text-muted-foreground">
                    Related to: {rec.competitorName}
                  </p>
                )}
              </div>
              <div className="flex items-center gap-2 flex-shrink-0">
                {getImpactBadge(rec.expectedImpact)}
                {getStatusBadge(rec.status)}
              </div>
            </div>

            <p className="text-sm text-muted-foreground line-clamp-2">
              {rec.description}
            </p>

            {/* Quick Stats */}
            <div className="flex flex-wrap items-center gap-4 text-sm">
              {rec.estimatedTrafficGain && (
                <div className="flex items-center gap-1 text-green-600 dark:text-green-400">
                  <TrendingUp className="h-4 w-4" />
                  <span>+{formatNumber(rec.estimatedTrafficGain)} traffic</span>
                </div>
              )}
              {rec.estimatedTimeWeeks && (
                <div className="flex items-center gap-1 text-muted-foreground">
                  <Clock className="h-4 w-4" />
                  <span>{rec.estimatedTimeWeeks} weeks</span>
                </div>
              )}
              <Badge variant="outline" className="text-xs capitalize">
                {rec.effortLevel.toLowerCase()} effort
              </Badge>
            </div>

            {/* Expanded Content */}
            {expanded && (
              <motion.div
                initial={{ opacity: 0, height: 0 }}
                animate={{ opacity: 1, height: 'auto' }}
                exit={{ opacity: 0, height: 0 }}
                className="pt-4 space-y-4"
              >
                {/* Reasoning */}
                {rec.reasoning && (
                  <div>
                    <h4 className="text-sm font-medium mb-1">Why this matters</h4>
                    <p className="text-sm text-muted-foreground">{rec.reasoning}</p>
                  </div>
                )}

                {/* Action Items */}
                {rec.actionItems && rec.actionItems.length > 0 && (
                  <div>
                    <h4 className="text-sm font-medium mb-2">Action Items</h4>
                    <ul className="space-y-1">
                      {rec.actionItems.map((item, i) => (
                        <li key={i} className="flex items-start gap-2 text-sm">
                          <CheckCircle className="h-4 w-4 text-muted-foreground mt-0.5 flex-shrink-0" />
                          <span>{item}</span>
                        </li>
                      ))}
                    </ul>
                  </div>
                )}

                {/* Related Keywords */}
                {rec.relatedKeywords && rec.relatedKeywords.length > 0 && (
                  <div>
                    <h4 className="text-sm font-medium mb-2">Related Keywords</h4>
                    <div className="flex flex-wrap gap-1">
                      {rec.relatedKeywords.map((kw, i) => (
                        <Badge key={i} variant="secondary" className="text-xs">
                          {kw}
                        </Badge>
                      ))}
                    </div>
                  </div>
                )}
              </motion.div>
            )}

            {/* Actions */}
            <div className="flex items-center gap-2 pt-2">
              <Button
                variant="ghost"
                size="sm"
                onClick={() => setExpanded(!expanded)}
              >
                {expanded ? 'Show Less' : 'Show More'}
                <ChevronDown className={cn("h-4 w-4 ml-1 transition-transform", expanded && "rotate-180")} />
              </Button>

              <div className="flex-1" />

              {rec.status === 'PENDING' && (
                <>
                  <Button variant="outline" size="sm" onClick={onDismiss}>
                    <XCircle className="h-4 w-4 mr-1" />
                    Dismiss
                  </Button>
                  <Button size="sm" onClick={onAccept}>
                    <CheckCircle className="h-4 w-4 mr-1" />
                    Accept
                  </Button>
                </>
              )}

              {rec.status === 'ACCEPTED' && (
                <Button size="sm" onClick={onStart}>
                  <Play className="h-4 w-4 mr-1" />
                  Start
                </Button>
              )}

              {rec.status === 'IN_PROGRESS' && (
                <Button size="sm" onClick={onComplete}>
                  <CheckCircle className="h-4 w-4 mr-1" />
                  Complete
                </Button>
              )}
            </div>
          </div>
        </div>
      </CardContent>
    </Card>
  );
}

function RecommendationCardSkeleton() {
  return (
    <Card>
      <CardContent className="p-4">
        <div className="flex items-start gap-4">
          <Skeleton className="h-10 w-10 rounded-lg" />
          <div className="flex-1 space-y-3">
            <div className="flex items-start justify-between">
              <div className="space-y-2">
                <Skeleton className="h-5 w-48" />
                <Skeleton className="h-4 w-32" />
              </div>
              <div className="flex gap-2">
                <Skeleton className="h-5 w-20" />
                <Skeleton className="h-5 w-16" />
              </div>
            </div>
            <Skeleton className="h-4 w-full" />
            <Skeleton className="h-4 w-2/3" />
            <div className="flex gap-4">
              <Skeleton className="h-4 w-24" />
              <Skeleton className="h-4 w-20" />
            </div>
          </div>
        </div>
      </CardContent>
    </Card>
  );
}
