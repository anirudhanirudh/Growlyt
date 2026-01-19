'use client';

import { useState } from 'react';
import { motion } from 'framer-motion';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { PageLayout } from '@/components/layouts/page-layout';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import { Progress } from '@/components/ui/progress';
import { Switch } from '@/components/ui/switch';
import { Label } from '@/components/ui/label';
import { Input } from '@/components/ui/input';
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
  Tooltip,
  TooltipContent,
  TooltipProvider,
  TooltipTrigger,
} from '@/components/ui/tooltip';
import {
  Wallet,
  TrendingUp,
  TrendingDown,
  ArrowUpRight,
  ArrowDownRight,
  Sparkles,
  Target,
  DollarSign,
  AlertTriangle,
  CheckCircle,
  Info,
  RefreshCw,
  Zap,
  Settings,
  Plus,
  Play,
  Pause,
  Trash2,
} from 'lucide-react';
import { useRouter } from 'next/navigation';
import {
  useBudgetRecommendations,
  useBidOptimizationRules,
  useCreateBidRule,
  useUpdateBidRule,
  useDeleteBidRule,
  useExecuteBidRule,
} from '@/hooks/useAds';

export default function BudgetOptimizerPage() {
  const router = useRouter();
  const [createRuleOpen, setCreateRuleOpen] = useState(false);
  const [newRule, setNewRule] = useState({
    name: '',
    conditionType: 'CPA',
    conditionOperator: 'GREATER_THAN',
    conditionValue: 50,
    lookbackDays: 7,
    actionType: 'DECREASE_BID',
    actionValue: 10,
    minBid: 0.5,
    maxBid: 10,
  });

  const { data: recommendations, isLoading: recsLoading, refetch: refetchRecs } = useBudgetRecommendations();
  const { data: rules, isLoading: rulesLoading } = useBidOptimizationRules();
  const createRuleMutation = useCreateBidRule();
  const updateRuleMutation = useUpdateBidRule();
  const deleteRuleMutation = useDeleteBidRule();
  const executeRuleMutation = useExecuteBidRule();

  const formatCurrency = (value: number) => {
    return new Intl.NumberFormat('en-US', {
      style: 'currency',
      currency: 'USD',
      minimumFractionDigits: 0,
      maximumFractionDigits: 0,
    }).format(value);
  };

  const formatPercent = (value: number) => {
    const sign = value >= 0 ? '+' : '';
    return `${sign}${value.toFixed(1)}%`;
  };

  const priorityColors: Record<string, string> = {
    high: 'bg-red-100 text-red-700 dark:bg-red-900/30 dark:text-red-400',
    medium: 'bg-yellow-100 text-yellow-700 dark:bg-yellow-900/30 dark:text-yellow-400',
    low: 'bg-green-100 text-green-700 dark:bg-green-900/30 dark:text-green-400',
  };

  const handleCreateRule = async () => {
    await createRuleMutation.mutateAsync(newRule);
    setCreateRuleOpen(false);
    setNewRule({
      name: '',
      conditionType: 'CPA',
      conditionOperator: 'GREATER_THAN',
      conditionValue: 50,
      lookbackDays: 7,
      actionType: 'DECREASE_BID',
      actionValue: 10,
      minBid: 0.5,
      maxBid: 10,
    });
  };

  const handleToggleRule = async (ruleId: string, isEnabled: boolean) => {
    await updateRuleMutation.mutateAsync({
      ruleId,
      data: { isEnabled },
    });
  };

  return (
    <PageLayout
      title="Budget Optimizer"
      description="AI-powered budget and bid optimization recommendations"
      actions={
        <div className="flex gap-2">
          <Button variant="outline" onClick={() => refetchRecs()} className="gap-2">
            <RefreshCw className="h-4 w-4" />
            Refresh
          </Button>
          <Dialog open={createRuleOpen} onOpenChange={setCreateRuleOpen}>
            <DialogTrigger asChild>
              <Button className="gap-2 bg-gradient-to-r from-orange-500 to-amber-500 hover:from-orange-600 hover:to-amber-600">
                <Plus className="h-4 w-4" />
                Create Rule
              </Button>
            </DialogTrigger>
            <DialogContent className="max-w-xl">
              <DialogHeader>
                <DialogTitle>Create Optimization Rule</DialogTitle>
                <DialogDescription>
                  Set up automated bid adjustments based on performance metrics
                </DialogDescription>
              </DialogHeader>
              <div className="space-y-4 py-4">
                <div className="space-y-2">
                  <Label>Rule Name</Label>
                  <Input
                    placeholder="e.g., Reduce bids when CPA is too high"
                    value={newRule.name}
                    onChange={(e) => setNewRule({ ...newRule, name: e.target.value })}
                  />
                </div>

                <div className="p-4 rounded-lg bg-muted space-y-4">
                  <Label className="text-sm font-semibold">When this condition is met:</Label>
                  <div className="grid gap-4 md:grid-cols-3">
                    <Select
                      value={newRule.conditionType}
                      onValueChange={(v) => setNewRule({ ...newRule, conditionType: v })}
                    >
                      <SelectTrigger>
                        <SelectValue />
                      </SelectTrigger>
                      <SelectContent>
                        <SelectItem value="CPA">CPA</SelectItem>
                        <SelectItem value="ROAS">ROAS</SelectItem>
                        <SelectItem value="CTR">CTR</SelectItem>
                        <SelectItem value="CONVERSIONS">Conversions</SelectItem>
                        <SelectItem value="SPEND">Spend</SelectItem>
                      </SelectContent>
                    </Select>
                    <Select
                      value={newRule.conditionOperator}
                      onValueChange={(v) => setNewRule({ ...newRule, conditionOperator: v })}
                    >
                      <SelectTrigger>
                        <SelectValue />
                      </SelectTrigger>
                      <SelectContent>
                        <SelectItem value="GREATER_THAN">is greater than</SelectItem>
                        <SelectItem value="LESS_THAN">is less than</SelectItem>
                        <SelectItem value="EQUALS">equals</SelectItem>
                      </SelectContent>
                    </Select>
                    <Input
                      type="number"
                      value={newRule.conditionValue}
                      onChange={(e) =>
                        setNewRule({ ...newRule, conditionValue: parseFloat(e.target.value) })
                      }
                    />
                  </div>
                  <div className="flex items-center gap-2">
                    <Label>over the last</Label>
                    <Input
                      type="number"
                      value={newRule.lookbackDays}
                      onChange={(e) =>
                        setNewRule({ ...newRule, lookbackDays: parseInt(e.target.value) })
                      }
                      className="w-20"
                    />
                    <Label>days</Label>
                  </div>
                </div>

                <div className="p-4 rounded-lg bg-muted space-y-4">
                  <Label className="text-sm font-semibold">Then take this action:</Label>
                  <div className="grid gap-4 md:grid-cols-2">
                    <Select
                      value={newRule.actionType}
                      onValueChange={(v) => setNewRule({ ...newRule, actionType: v })}
                    >
                      <SelectTrigger>
                        <SelectValue />
                      </SelectTrigger>
                      <SelectContent>
                        <SelectItem value="INCREASE_BID">Increase bid by</SelectItem>
                        <SelectItem value="DECREASE_BID">Decrease bid by</SelectItem>
                        <SelectItem value="SET_BID">Set bid to</SelectItem>
                        <SelectItem value="PAUSE">Pause ad set</SelectItem>
                      </SelectContent>
                    </Select>
                    {newRule.actionType !== 'PAUSE' && (
                      <div className="flex items-center gap-2">
                        <Input
                          type="number"
                          value={newRule.actionValue}
                          onChange={(e) =>
                            setNewRule({ ...newRule, actionValue: parseFloat(e.target.value) })
                          }
                        />
                        <span className="text-muted-foreground">
                          {newRule.actionType === 'SET_BID' ? '$' : '%'}
                        </span>
                      </div>
                    )}
                  </div>
                  {newRule.actionType !== 'PAUSE' && (
                    <div className="grid gap-4 md:grid-cols-2">
                      <div className="space-y-2">
                        <Label>Min Bid</Label>
                        <Input
                          type="number"
                          value={newRule.minBid}
                          onChange={(e) =>
                            setNewRule({ ...newRule, minBid: parseFloat(e.target.value) })
                          }
                          step="0.1"
                        />
                      </div>
                      <div className="space-y-2">
                        <Label>Max Bid</Label>
                        <Input
                          type="number"
                          value={newRule.maxBid}
                          onChange={(e) =>
                            setNewRule({ ...newRule, maxBid: parseFloat(e.target.value) })
                          }
                          step="0.1"
                        />
                      </div>
                    </div>
                  )}
                </div>
              </div>
              <DialogFooter>
                <Button variant="outline" onClick={() => setCreateRuleOpen(false)}>
                  Cancel
                </Button>
                <Button onClick={handleCreateRule} disabled={createRuleMutation.isPending || !newRule.name}>
                  Create Rule
                </Button>
              </DialogFooter>
            </DialogContent>
          </Dialog>
        </div>
      }
    >
      {/* Impact Summary */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        className="grid gap-4 md:grid-cols-4"
      >
        {recsLoading ? (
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
                    <p className="text-sm text-muted-foreground">Current Budget</p>
                    <p className="text-2xl font-bold">
                      {formatCurrency(recommendations?.totalCurrentBudget || 0)}
                    </p>
                  </div>
                  <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-blue-100 dark:bg-blue-900/30">
                    <DollarSign className="h-5 w-5 text-blue-600 dark:text-blue-400" />
                  </div>
                </div>
              </CardContent>
            </Card>
            <Card>
              <CardContent className="p-4">
                <div className="flex items-center justify-between">
                  <div>
                    <p className="text-sm text-muted-foreground">Recommended</p>
                    <p className="text-2xl font-bold">
                      {formatCurrency(recommendations?.totalRecommendedBudget || 0)}
                    </p>
                    {recommendations?.totalRecommendedBudget && recommendations?.totalCurrentBudget && (
                      <div className={`flex items-center gap-1 text-xs mt-1 ${
                        recommendations.totalRecommendedBudget >= recommendations.totalCurrentBudget
                          ? 'text-green-500'
                          : 'text-orange-500'
                      }`}>
                        {recommendations.totalRecommendedBudget >= recommendations.totalCurrentBudget ? (
                          <ArrowUpRight className="h-3 w-3" />
                        ) : (
                          <ArrowDownRight className="h-3 w-3" />
                        )}
                        {formatCurrency(Math.abs(recommendations.totalRecommendedBudget - recommendations.totalCurrentBudget))}
                      </div>
                    )}
                  </div>
                  <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-purple-100 dark:bg-purple-900/30">
                    <Target className="h-5 w-5 text-purple-600 dark:text-purple-400" />
                  </div>
                </div>
              </CardContent>
            </Card>
            <Card>
              <CardContent className="p-4">
                <div className="flex items-center justify-between">
                  <div>
                    <p className="text-sm text-muted-foreground">Projected ROAS</p>
                    <p className="text-2xl font-bold">
                      {(recommendations?.expectedImpact?.projectedRoas || 0).toFixed(2)}x
                    </p>
                    {recommendations?.expectedImpact?.expectedRoasChange !== undefined && (
                      <div className={`flex items-center gap-1 text-xs mt-1 ${
                        recommendations.expectedImpact.expectedRoasChange >= 0 ? 'text-green-500' : 'text-red-500'
                      }`}>
                        {recommendations.expectedImpact.expectedRoasChange >= 0 ? (
                          <TrendingUp className="h-3 w-3" />
                        ) : (
                          <TrendingDown className="h-3 w-3" />
                        )}
                        {formatPercent(recommendations.expectedImpact.expectedRoasChange)}
                      </div>
                    )}
                  </div>
                  <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-green-100 dark:bg-green-900/30">
                    <TrendingUp className="h-5 w-5 text-green-600 dark:text-green-400" />
                  </div>
                </div>
              </CardContent>
            </Card>
            <Card>
              <CardContent className="p-4">
                <div className="flex items-center justify-between">
                  <div>
                    <p className="text-sm text-muted-foreground">Est. Conversions</p>
                    <p className="text-2xl font-bold">
                      {recommendations?.expectedImpact?.projectedConversions || 0}
                    </p>
                    {recommendations?.expectedImpact?.expectedConversionChange !== undefined && (
                      <div className={`flex items-center gap-1 text-xs mt-1 ${
                        recommendations.expectedImpact.expectedConversionChange >= 0 ? 'text-green-500' : 'text-red-500'
                      }`}>
                        {recommendations.expectedImpact.expectedConversionChange >= 0 ? (
                          <ArrowUpRight className="h-3 w-3" />
                        ) : (
                          <ArrowDownRight className="h-3 w-3" />
                        )}
                        {formatPercent(recommendations.expectedImpact.expectedConversionChange)}
                      </div>
                    )}
                  </div>
                  <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-orange-100 dark:bg-orange-900/30">
                    <Zap className="h-5 w-5 text-orange-600 dark:text-orange-400" />
                  </div>
                </div>
              </CardContent>
            </Card>
          </>
        )}
      </motion.div>

      <div className="grid gap-6 lg:grid-cols-3">
        {/* Budget Recommendations */}
        <motion.div
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.1 }}
          className="lg:col-span-2"
        >
          <Card>
            <CardHeader>
              <CardTitle className="flex items-center gap-2">
                <Sparkles className="h-5 w-5 text-yellow-500" />
                AI Budget Recommendations
              </CardTitle>
              <CardDescription>
                Suggestions to optimize your ad spend for better ROI
              </CardDescription>
            </CardHeader>
            <CardContent>
              {recsLoading ? (
                <div className="space-y-4">
                  {Array.from({ length: 3 }).map((_, i) => (
                    <div key={i} className="p-4 border rounded-lg">
                      <Skeleton className="h-5 w-48 mb-2" />
                      <Skeleton className="h-4 w-full mb-4" />
                      <div className="flex gap-4">
                        <Skeleton className="h-8 w-24" />
                        <Skeleton className="h-8 w-24" />
                      </div>
                    </div>
                  ))}
                </div>
              ) : recommendations?.recommendations && recommendations.recommendations.length > 0 ? (
                <div className="space-y-4">
                  {recommendations.recommendations.map((rec, index) => (
                    <motion.div
                      key={rec.campaignId}
                      initial={{ opacity: 0, x: -10 }}
                      animate={{ opacity: 1, x: 0 }}
                      transition={{ delay: index * 0.1 }}
                      className="p-4 border rounded-lg hover:bg-muted/50 transition-colors"
                    >
                      <div className="flex items-start justify-between mb-3">
                        <div>
                          <div className="flex items-center gap-2 mb-1">
                            <h4 className="font-semibold">{rec.campaignName}</h4>
                            <Badge className={priorityColors[rec.priority]}>
                              {rec.priority} priority
                            </Badge>
                          </div>
                          <p className="text-sm text-muted-foreground">{rec.reasoning}</p>
                        </div>
                        <TooltipProvider>
                          <Tooltip>
                            <TooltipTrigger>
                              <div className="flex items-center gap-1">
                                <div className="h-2 w-16 rounded-full bg-muted overflow-hidden">
                                  <div
                                    className="h-full bg-green-500 rounded-full"
                                    style={{ width: `${rec.confidence * 100}%` }}
                                  />
                                </div>
                                <span className="text-xs text-muted-foreground">
                                  {(rec.confidence * 100).toFixed(0)}%
                                </span>
                              </div>
                            </TooltipTrigger>
                            <TooltipContent>Confidence Score</TooltipContent>
                          </Tooltip>
                        </TooltipProvider>
                      </div>

                      <div className="flex items-center gap-6 mb-3">
                        <div>
                          <p className="text-xs text-muted-foreground">Current</p>
                          <p className="font-semibold">{formatCurrency(rec.currentBudget)}</p>
                        </div>
                        <div className="flex items-center">
                          {rec.changeAmount >= 0 ? (
                            <ArrowUpRight className="h-5 w-5 text-green-500" />
                          ) : (
                            <ArrowDownRight className="h-5 w-5 text-orange-500" />
                          )}
                        </div>
                        <div>
                          <p className="text-xs text-muted-foreground">Recommended</p>
                          <p className="font-semibold text-primary">
                            {formatCurrency(rec.recommendedBudget)}
                          </p>
                        </div>
                        <div className={`text-sm font-medium ${
                          rec.changePercent >= 0 ? 'text-green-500' : 'text-orange-500'
                        }`}>
                          {formatPercent(rec.changePercent)}
                        </div>
                      </div>

                      <div className="flex items-center gap-2 text-sm text-muted-foreground">
                        {rec.expectedRoasChange !== undefined && (
                          <span className={rec.expectedRoasChange >= 0 ? 'text-green-500' : 'text-red-500'}>
                            ROAS {formatPercent(rec.expectedRoasChange)}
                          </span>
                        )}
                        {rec.expectedConversionChange !== undefined && (
                          <>
                            <span>|</span>
                            <span className={rec.expectedConversionChange >= 0 ? 'text-green-500' : 'text-red-500'}>
                              Conversions {formatPercent(rec.expectedConversionChange)}
                            </span>
                          </>
                        )}
                      </div>

                      <div className="flex gap-2 mt-3">
                        <Button size="sm" variant="outline">
                          Apply
                        </Button>
                        <Button size="sm" variant="ghost">
                          Dismiss
                        </Button>
                      </div>
                    </motion.div>
                  ))}
                </div>
              ) : (
                <div className="py-8 text-center">
                  <CheckCircle className="h-12 w-12 text-green-500 mx-auto mb-3" />
                  <h4 className="font-semibold mb-2">All Optimized!</h4>
                  <p className="text-muted-foreground">
                    Your budgets are currently well-optimized. Check back later for new
                    recommendations.
                  </p>
                </div>
              )}
            </CardContent>
          </Card>
        </motion.div>

        {/* Automation Rules */}
        <motion.div
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.2 }}
        >
          <Card>
            <CardHeader>
              <CardTitle className="flex items-center gap-2">
                <Settings className="h-5 w-5" />
                Automation Rules
              </CardTitle>
              <CardDescription>Automatic bid adjustments</CardDescription>
            </CardHeader>
            <CardContent>
              {rulesLoading ? (
                <div className="space-y-3">
                  {Array.from({ length: 3 }).map((_, i) => (
                    <div key={i} className="p-3 border rounded-lg">
                      <Skeleton className="h-4 w-32 mb-2" />
                      <Skeleton className="h-3 w-24" />
                    </div>
                  ))}
                </div>
              ) : rules && rules.length > 0 ? (
                <div className="space-y-3">
                  {rules.map((rule) => (
                    <div
                      key={rule.id}
                      className="p-3 border rounded-lg hover:bg-muted/50 transition-colors"
                    >
                      <div className="flex items-center justify-between mb-2">
                        <h5 className="font-medium text-sm">{rule.name}</h5>
                        <Switch
                          checked={rule.isEnabled}
                          onCheckedChange={(checked) => handleToggleRule(rule.id, checked)}
                        />
                      </div>
                      <p className="text-xs text-muted-foreground mb-2">
                        If {rule.conditionType} {rule.conditionOperator.toLowerCase().replace('_', ' ')}{' '}
                        {rule.conditionValue} over {rule.lookbackDays} days, then{' '}
                        {rule.actionType.toLowerCase().replace('_', ' ')} by {rule.actionValue}%
                      </p>
                      <div className="flex items-center justify-between text-xs text-muted-foreground">
                        <span>Executed {rule.executionCount} times</span>
                        <div className="flex gap-1">
                          <Button
                            variant="ghost"
                            size="icon-sm"
                            onClick={() => executeRuleMutation.mutate(rule.id)}
                          >
                            <Play className="h-3 w-3" />
                          </Button>
                          <Button
                            variant="ghost"
                            size="icon-sm"
                            onClick={() => deleteRuleMutation.mutate(rule.id)}
                          >
                            <Trash2 className="h-3 w-3" />
                          </Button>
                        </div>
                      </div>
                    </div>
                  ))}
                </div>
              ) : (
                <div className="py-6 text-center">
                  <Settings className="h-10 w-10 text-muted-foreground mx-auto mb-2" />
                  <p className="text-sm text-muted-foreground mb-3">No automation rules yet</p>
                  <Button size="sm" variant="outline" onClick={() => setCreateRuleOpen(true)}>
                    <Plus className="h-3 w-3 mr-1" />
                    Create Rule
                  </Button>
                </div>
              )}
            </CardContent>
          </Card>
        </motion.div>
      </div>
    </PageLayout>
  );
}
