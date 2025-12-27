'use client';

import { useState } from 'react';
import { motion } from 'framer-motion';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Textarea } from '@/components/ui/textarea';
import { Switch } from '@/components/ui/switch';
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
import {
  AlertDialog,
  AlertDialogAction,
  AlertDialogCancel,
  AlertDialogContent,
  AlertDialogDescription,
  AlertDialogFooter,
  AlertDialogHeader,
  AlertDialogTitle,
} from '@/components/ui/alert-dialog';
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from '@/components/ui/table';
import {
  Plus,
  Target,
  Settings,
  Edit,
  Trash2,
  ToggleRight,
  RefreshCw,
  Zap,
  Users,
  Building,
  Activity,
} from 'lucide-react';
import {
  useScoringRules,
  useCreateScoringRule,
  useUpdateScoringRule,
  useDeleteScoringRule,
  useToggleScoringRule,
  useRecalculateScores,
} from '@/hooks/useLeads';
import { cn } from '@/lib/utils';
import type { LeadScoringRule, ScoringCategory } from '@/types/lead';

const categoryConfig: Record<ScoringCategory, { label: string; icon: typeof Zap; color: string }> = {
  ENGAGEMENT: { label: 'Engagement', icon: Activity, color: 'text-blue-500 bg-blue-100' },
  DEMOGRAPHIC: { label: 'Demographics', icon: Users, color: 'text-purple-500 bg-purple-100' },
  BEHAVIOR: { label: 'Behavior', icon: Zap, color: 'text-amber-500 bg-amber-100' },
  FIRMOGRAPHIC: { label: 'Firmographics', icon: Building, color: 'text-emerald-500 bg-emerald-100' },
  CUSTOM: { label: 'Custom', icon: Settings, color: 'text-gray-500 bg-gray-100' },
};

interface RuleFormData {
  name: string;
  description: string;
  category: ScoringCategory;
  condition: string;
  points: number;
  priority: number;
}

const defaultRuleForm: RuleFormData = {
  name: '',
  description: '',
  category: 'ENGAGEMENT',
  condition: '',
  points: 10,
  priority: 1,
};

export default function ScoringPage() {
  const [showCreateDialog, setShowCreateDialog] = useState(false);
  const [editRule, setEditRule] = useState<LeadScoringRule | null>(null);
  const [deleteRuleId, setDeleteRuleId] = useState<string | null>(null);
  const [ruleForm, setRuleForm] = useState<RuleFormData>(defaultRuleForm);

  const { data, isLoading } = useScoringRules();
  const createRule = useCreateScoringRule();
  const updateRule = useUpdateScoringRule();
  const deleteRule = useDeleteScoringRule();
  const toggleRule = useToggleScoringRule();
  const recalculateScores = useRecalculateScores();

  const rules = data?.content || [];

  const handleCreateRule = async () => {
    await createRule.mutateAsync({
      ...ruleForm,
      isActive: true,
    });
    setShowCreateDialog(false);
    setRuleForm(defaultRuleForm);
  };

  const handleUpdateRule = async () => {
    if (editRule) {
      await updateRule.mutateAsync({
        ruleId: editRule.id,
        data: ruleForm,
      });
      setEditRule(null);
      setRuleForm(defaultRuleForm);
    }
  };

  const handleDelete = async () => {
    if (deleteRuleId) {
      await deleteRule.mutateAsync(deleteRuleId);
      setDeleteRuleId(null);
    }
  };

  const handleEditClick = (rule: LeadScoringRule) => {
    setRuleForm({
      name: rule.name,
      description: rule.description || '',
      category: rule.category,
      condition: rule.condition,
      points: rule.points,
      priority: rule.priority,
    });
    setEditRule(rule);
  };

  const groupedRules = rules.reduce((acc, rule) => {
    if (!acc[rule.category]) {
      acc[rule.category] = [];
    }
    acc[rule.category].push(rule);
    return acc;
  }, {} as Record<ScoringCategory, LeadScoringRule[]>);

  return (
    <div className="space-y-6">
      {/* Header */}
      <motion.div
        initial={{ opacity: 0, y: -10 }}
        animate={{ opacity: 1, y: 0 }}
        className="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4"
      >
        <div>
          <h1 className="text-2xl font-bold tracking-tight">Lead Scoring</h1>
          <p className="text-muted-foreground">
            Configure scoring rules to prioritize your leads
          </p>
        </div>
        <div className="flex items-center gap-2">
          <Button
            variant="outline"
            onClick={() => recalculateScores.mutate()}
            disabled={recalculateScores.isPending}
            className="gap-2"
          >
            <RefreshCw className={cn('h-4 w-4', recalculateScores.isPending && 'animate-spin')} />
            Recalculate Scores
          </Button>
          <Button onClick={() => setShowCreateDialog(true)} className="gap-2">
            <Plus className="h-4 w-4" />
            Add Rule
          </Button>
        </div>
      </motion.div>

      {/* Scoring Legend */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.05 }}
      >
        <Card>
          <CardHeader className="pb-3">
            <CardTitle className="flex items-center gap-2 text-base">
              <Target className="h-5 w-5" />
              Scoring Guide
            </CardTitle>
          </CardHeader>
          <CardContent>
            <div className="grid gap-4 sm:grid-cols-3">
              <div className="flex items-center gap-3 p-3 rounded-lg bg-red-50 dark:bg-red-950">
                <div className="h-8 w-8 rounded-full bg-red-500 flex items-center justify-center text-white font-bold text-sm">
                  80+
                </div>
                <div>
                  <p className="font-medium text-red-700 dark:text-red-400">Hot Lead</p>
                  <p className="text-xs text-muted-foreground">Ready to convert</p>
                </div>
              </div>
              <div className="flex items-center gap-3 p-3 rounded-lg bg-amber-50 dark:bg-amber-950">
                <div className="h-8 w-8 rounded-full bg-amber-500 flex items-center justify-center text-white font-bold text-sm">
                  50+
                </div>
                <div>
                  <p className="font-medium text-amber-700 dark:text-amber-400">Warm Lead</p>
                  <p className="text-xs text-muted-foreground">Showing interest</p>
                </div>
              </div>
              <div className="flex items-center gap-3 p-3 rounded-lg bg-blue-50 dark:bg-blue-950">
                <div className="h-8 w-8 rounded-full bg-blue-500 flex items-center justify-center text-white font-bold text-sm">
                  &lt;50
                </div>
                <div>
                  <p className="font-medium text-blue-700 dark:text-blue-400">Cold Lead</p>
                  <p className="text-xs text-muted-foreground">Needs nurturing</p>
                </div>
              </div>
            </div>
          </CardContent>
        </Card>
      </motion.div>

      {/* Rules Table */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.1 }}
      >
        {isLoading ? (
          <Card>
            <CardContent className="p-6">
              <div className="space-y-4">
                {Array.from({ length: 5 }).map((_, i) => (
                  <Skeleton key={i} className="h-16" />
                ))}
              </div>
            </CardContent>
          </Card>
        ) : rules.length === 0 ? (
          <Card className="py-12">
            <CardContent className="flex flex-col items-center justify-center text-center">
              <Target className="h-12 w-12 text-muted-foreground/50 mb-4" />
              <h3 className="text-lg font-semibold mb-2">No scoring rules yet</h3>
              <p className="text-muted-foreground mb-4 max-w-sm">
                Create scoring rules to automatically prioritize leads based on their engagement and profile.
              </p>
              <Button onClick={() => setShowCreateDialog(true)}>
                <Plus className="h-4 w-4 mr-2" />
                Create Your First Rule
              </Button>
            </CardContent>
          </Card>
        ) : (
          Object.entries(categoryConfig).map(([category, config]) => {
            const categoryRules = groupedRules[category as ScoringCategory] || [];
            if (categoryRules.length === 0) return null;

            const CategoryIcon = config.icon;

            return (
              <Card key={category}>
                <CardHeader className="pb-3">
                  <CardTitle className="flex items-center gap-2 text-base">
                    <div className={cn('h-8 w-8 rounded-lg flex items-center justify-center', config.color)}>
                      <CategoryIcon className="h-4 w-4" />
                    </div>
                    {config.label}
                    <Badge variant="secondary" className="ml-2">
                      {categoryRules.length} rules
                    </Badge>
                  </CardTitle>
                </CardHeader>
                <CardContent>
                  <Table>
                    <TableHeader>
                      <TableRow>
                        <TableHead>Rule Name</TableHead>
                        <TableHead>Condition</TableHead>
                        <TableHead className="text-center">Points</TableHead>
                        <TableHead className="text-center">Priority</TableHead>
                        <TableHead className="text-center">Status</TableHead>
                        <TableHead className="w-[100px]" />
                      </TableRow>
                    </TableHeader>
                    <TableBody>
                      {categoryRules.map((rule) => (
                        <TableRow key={rule.id} className={cn(!rule.isActive && 'opacity-50')}>
                          <TableCell>
                            <div>
                              <p className="font-medium">{rule.name}</p>
                              {rule.description && (
                                <p className="text-xs text-muted-foreground">{rule.description}</p>
                              )}
                            </div>
                          </TableCell>
                          <TableCell>
                            <code className="text-xs bg-muted px-2 py-1 rounded">{rule.condition}</code>
                          </TableCell>
                          <TableCell className="text-center">
                            <Badge variant={rule.points > 0 ? 'default' : 'destructive'}>
                              {rule.points > 0 ? '+' : ''}{rule.points}
                            </Badge>
                          </TableCell>
                          <TableCell className="text-center">{rule.priority}</TableCell>
                          <TableCell className="text-center">
                            <Badge variant={rule.isActive ? 'default' : 'secondary'}>
                              {rule.isActive ? 'Active' : 'Inactive'}
                            </Badge>
                          </TableCell>
                          <TableCell>
                            <div className="flex items-center gap-1">
                              <Button
                                variant="ghost"
                                size="icon-sm"
                                onClick={() => handleEditClick(rule)}
                              >
                                <Edit className="h-4 w-4" />
                              </Button>
                              <Button
                                variant="ghost"
                                size="icon-sm"
                                onClick={() => toggleRule.mutate(rule.id)}
                              >
                                <ToggleRight className="h-4 w-4" />
                              </Button>
                              <Button
                                variant="ghost"
                                size="icon-sm"
                                onClick={() => setDeleteRuleId(rule.id)}
                                className="text-destructive"
                              >
                                <Trash2 className="h-4 w-4" />
                              </Button>
                            </div>
                          </TableCell>
                        </TableRow>
                      ))}
                    </TableBody>
                  </Table>
                </CardContent>
              </Card>
            );
          })
        )}
      </motion.div>

      {/* Create/Edit Rule Dialog */}
      <Dialog
        open={showCreateDialog || !!editRule}
        onOpenChange={() => {
          setShowCreateDialog(false);
          setEditRule(null);
          setRuleForm(defaultRuleForm);
        }}
      >
        <DialogContent>
          <DialogHeader>
            <DialogTitle>{editRule ? 'Edit Scoring Rule' : 'Create Scoring Rule'}</DialogTitle>
            <DialogDescription>
              Define when and how points should be assigned to leads
            </DialogDescription>
          </DialogHeader>
          <div className="space-y-4 mt-4">
            <div className="space-y-2">
              <Label htmlFor="name">Rule Name</Label>
              <Input
                id="name"
                value={ruleForm.name}
                onChange={(e) => setRuleForm({ ...ruleForm, name: e.target.value })}
                placeholder="e.g., Email Opened"
              />
            </div>

            <div className="space-y-2">
              <Label htmlFor="description">Description</Label>
              <Textarea
                id="description"
                value={ruleForm.description}
                onChange={(e) => setRuleForm({ ...ruleForm, description: e.target.value })}
                placeholder="Describe what this rule does..."
                rows={2}
              />
            </div>

            <div className="grid grid-cols-2 gap-4">
              <div className="space-y-2">
                <Label htmlFor="category">Category</Label>
                <Select
                  value={ruleForm.category}
                  onValueChange={(value) => setRuleForm({ ...ruleForm, category: value as ScoringCategory })}
                >
                  <SelectTrigger>
                    <SelectValue />
                  </SelectTrigger>
                  <SelectContent>
                    {Object.entries(categoryConfig).map(([value, config]) => (
                      <SelectItem key={value} value={value}>
                        {config.label}
                      </SelectItem>
                    ))}
                  </SelectContent>
                </Select>
              </div>

              <div className="space-y-2">
                <Label htmlFor="points">Points</Label>
                <Input
                  id="points"
                  type="number"
                  value={ruleForm.points}
                  onChange={(e) => setRuleForm({ ...ruleForm, points: parseInt(e.target.value) || 0 })}
                />
              </div>
            </div>

            <div className="space-y-2">
              <Label htmlFor="condition">Condition</Label>
              <Input
                id="condition"
                value={ruleForm.condition}
                onChange={(e) => setRuleForm({ ...ruleForm, condition: e.target.value })}
                placeholder="e.g., EMAIL_OPENED, HAS_PHONE, COMPANY_SIZE_GT_50"
              />
              <p className="text-xs text-muted-foreground">
                Use predefined conditions like EMAIL_OPENED, PAGE_VIEWED, HAS_PHONE, etc.
              </p>
            </div>

            <div className="space-y-2">
              <Label htmlFor="priority">Priority</Label>
              <Input
                id="priority"
                type="number"
                min={1}
                value={ruleForm.priority}
                onChange={(e) => setRuleForm({ ...ruleForm, priority: parseInt(e.target.value) || 1 })}
              />
              <p className="text-xs text-muted-foreground">
                Lower numbers are evaluated first
              </p>
            </div>
          </div>

          <DialogFooter className="mt-6">
            <Button
              variant="outline"
              onClick={() => {
                setShowCreateDialog(false);
                setEditRule(null);
                setRuleForm(defaultRuleForm);
              }}
            >
              Cancel
            </Button>
            <Button
              onClick={editRule ? handleUpdateRule : handleCreateRule}
              disabled={!ruleForm.name || !ruleForm.condition || createRule.isPending || updateRule.isPending}
            >
              {editRule ? 'Update Rule' : 'Create Rule'}
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>

      {/* Delete Dialog */}
      <AlertDialog open={!!deleteRuleId} onOpenChange={() => setDeleteRuleId(null)}>
        <AlertDialogContent>
          <AlertDialogHeader>
            <AlertDialogTitle>Delete Scoring Rule</AlertDialogTitle>
            <AlertDialogDescription>
              Are you sure you want to delete this rule? Lead scores will be recalculated.
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel>Cancel</AlertDialogCancel>
            <AlertDialogAction
              onClick={handleDelete}
              className="bg-destructive text-destructive-foreground hover:bg-destructive/90"
            >
              Delete
            </AlertDialogAction>
          </AlertDialogFooter>
        </AlertDialogContent>
      </AlertDialog>
    </div>
  );
}
