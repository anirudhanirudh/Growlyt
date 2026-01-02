'use client';

import { useState } from 'react';
import { useRouter } from 'next/navigation';
import { motion } from 'framer-motion';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import {
  Zap,
  Settings,
  Play,
  Pause,
  Plus,
  Trash2,
  RefreshCw,
  FileText,
  Target,
  Clock,
  Bell,
  DollarSign,
  Activity,
  CheckCircle2,
  XCircle,
  AlertTriangle,
  ChevronRight,
  Calendar,
  Loader2,
  Save,
  History,
} from 'lucide-react';
import { toast } from 'sonner';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';

import { Card, CardContent, CardDescription, CardHeader, CardTitle, CardFooter } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Badge } from '@/components/ui/badge';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Switch } from '@/components/ui/switch';
import { Slider } from '@/components/ui/slider';
import { Skeleton } from '@/components/ui/skeleton';
import { Separator } from '@/components/ui/separator';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { PageLayout } from '@/components/layouts/page-layout';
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
  DialogTrigger,
} from '@/components/ui/dialog';
import {
  Table,
  TableBody,
  TableCell,
  TableHead,
  TableHeader,
  TableRow,
} from '@/components/ui/table';

import { differentiationApi } from '@/lib/api/differentiation';
import type { AutopilotConfig, AutopilotRule, AutopilotExecution, CreateAutopilotRuleRequest, UpdateAutopilotConfigRequest } from '@/lib/api/differentiation';
import { useAuthStore } from '@/stores/authStore';

// Form schema
const configFormSchema = z.object({
  name: z.string().min(1, 'Name is required'),
  targetArticlesPerMonth: z.number().min(1).max(100),
  minWordCount: z.number().min(300).max(10000),
  maxWordCount: z.number().min(500).max(15000),
  tone: z.string(),
  minSeoScore: z.number().min(0).max(100),
  requireHumanReview: z.boolean(),
  autoPublishThreshold: z.number().min(0).max(100),
});

type ConfigFormValues = z.infer<typeof configFormSchema>;

// Rule form schema
const ruleFormSchema = z.object({
  name: z.string().min(1, 'Name is required'),
  description: z.string().optional(),
  conditionType: z.string(),
  actionType: z.string(),
  priority: z.number().min(1).max(100),
});

type RuleFormValues = z.infer<typeof ruleFormSchema>;

interface ExecutionStatusBadgeProps {
  status: string;
}

function ExecutionStatusBadge({ status }: ExecutionStatusBadgeProps) {
  const config = {
    COMPLETED: { color: 'bg-green-500/10 text-green-700', icon: CheckCircle2 },
    PENDING: { color: 'bg-yellow-500/10 text-yellow-700', icon: Clock },
    GENERATING: { color: 'bg-blue-500/10 text-blue-700', icon: Loader2 },
    FAILED: { color: 'bg-red-500/10 text-red-700', icon: XCircle },
    CANCELLED: { color: 'bg-gray-500/10 text-gray-700', icon: XCircle },
  }[status] || { color: 'bg-gray-500/10 text-gray-700', icon: Activity };

  const Icon = config.icon;

  return (
    <Badge variant="outline" className={config.color}>
      <Icon className={`h-3 w-3 mr-1 ${status === 'GENERATING' ? 'animate-spin' : ''}`} />
      {status.toLowerCase()}
    </Badge>
  );
}

export default function AutopilotConfigPage() {
  const router = useRouter();
  const queryClient = useQueryClient();
  const organization = useAuthStore((state) => state.organization);

  const [isRuleDialogOpen, setIsRuleDialogOpen] = useState(false);
  const [editingRule, setEditingRule] = useState<AutopilotRule | null>(null);

  const organizationId = organization?.id || '';

  // Fetch autopilot config
  const { data: config, isLoading: configLoading } = useQuery({
    queryKey: ['autopilot-config', organizationId],
    queryFn: () => differentiationApi.getAutopilotConfig(organizationId),
    enabled: !!organizationId,
  });

  // Fetch rules
  const { data: rules, isLoading: rulesLoading } = useQuery({
    queryKey: ['autopilot-rules', organizationId],
    queryFn: () => differentiationApi.getAutopilotRules(organizationId),
    enabled: !!organizationId,
  });

  // Fetch executions
  const { data: executions, isLoading: executionsLoading } = useQuery({
    queryKey: ['autopilot-executions', organizationId],
    queryFn: () => differentiationApi.getAutopilotExecutions(organizationId),
    enabled: !!organizationId,
  });

  // Update config mutation
  const updateConfigMutation = useMutation({
    mutationFn: (data: UpdateAutopilotConfigRequest) =>
      differentiationApi.updateAutopilotConfig(organizationId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['autopilot-config', organizationId] });
      toast.success('Autopilot configuration updated');
    },
    onError: () => {
      toast.error('Failed to update configuration');
    },
  });

  // Toggle enabled mutation
  const toggleEnabledMutation = useMutation({
    mutationFn: (enabled: boolean) =>
      differentiationApi.updateAutopilotConfig(organizationId, { isEnabled: enabled }),
    onSuccess: (_, enabled) => {
      queryClient.invalidateQueries({ queryKey: ['autopilot-config', organizationId] });
      toast.success(enabled ? 'Autopilot enabled' : 'Autopilot paused');
    },
    onError: () => {
      toast.error('Failed to toggle autopilot');
    },
  });

  // Create rule mutation
  const createRuleMutation = useMutation({
    mutationFn: (data: CreateAutopilotRuleRequest) =>
      differentiationApi.createAutopilotRule(organizationId, data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['autopilot-rules', organizationId] });
      setIsRuleDialogOpen(false);
      toast.success('Rule created');
    },
    onError: () => {
      toast.error('Failed to create rule');
    },
  });

  // Delete rule mutation
  const deleteRuleMutation = useMutation({
    mutationFn: (ruleId: string) =>
      differentiationApi.deleteAutopilotRule(organizationId, ruleId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['autopilot-rules', organizationId] });
      toast.success('Rule deleted');
    },
    onError: () => {
      toast.error('Failed to delete rule');
    },
  });

  // Trigger execution mutation
  const triggerMutation = useMutation({
    mutationFn: () => differentiationApi.triggerAutopilot(organizationId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['autopilot-executions', organizationId] });
      toast.success('Autopilot execution triggered');
    },
    onError: () => {
      toast.error('Failed to trigger autopilot');
    },
  });

  // Config form
  const configForm = useForm<ConfigFormValues>({
    resolver: zodResolver(configFormSchema),
    defaultValues: {
      name: config?.name || 'Default Autopilot',
      targetArticlesPerMonth: config?.targetArticlesPerMonth || 4,
      minWordCount: config?.minWordCount || 1000,
      maxWordCount: config?.maxWordCount || 2500,
      tone: config?.tone || 'professional',
      minSeoScore: config?.minSeoScore || 70,
      requireHumanReview: config?.requireHumanReview ?? true,
      autoPublishThreshold: config?.autoPublishThreshold || 85,
    },
  });

  // Rule form
  const ruleForm = useForm<RuleFormValues>({
    resolver: zodResolver(ruleFormSchema),
    defaultValues: {
      name: '',
      description: '',
      conditionType: 'KEYWORD_GAP',
      actionType: 'GENERATE_BRIEF',
      priority: 50,
    },
  });

  const onConfigSubmit = (data: ConfigFormValues) => {
    updateConfigMutation.mutate(data);
  };

  const onRuleSubmit = (data: RuleFormValues) => {
    createRuleMutation.mutate({
      name: data.name,
      description: data.description,
      conditionType: data.conditionType,
      conditionConfig: {},
      actionType: data.actionType,
      actionConfig: {},
      priority: data.priority,
    });
  };

  if (!organizationId) {
    return (
      <PageLayout title="Autopilot Mode" description="Configure automated content generation">
        <Card>
          <CardContent className="flex items-center justify-center py-12">
            <p className="text-muted-foreground">Please select an organization first.</p>
          </CardContent>
        </Card>
      </PageLayout>
    );
  }

  return (
    <PageLayout
      title="Autopilot Mode"
      description="Configure automated content generation based on your rules"
      actions={
        <div className="flex items-center gap-2">
          <Button
            variant="outline"
            onClick={() => triggerMutation.mutate()}
            disabled={triggerMutation.isPending || !config?.isEnabled}
          >
            {triggerMutation.isPending ? (
              <Loader2 className="h-4 w-4 mr-2 animate-spin" />
            ) : (
              <Play className="h-4 w-4 mr-2" />
            )}
            Run Now
          </Button>
          <Button
            variant={config?.isEnabled ? 'destructive' : 'default'}
            onClick={() => toggleEnabledMutation.mutate(!config?.isEnabled)}
            disabled={toggleEnabledMutation.isPending}
          >
            {config?.isEnabled ? (
              <>
                <Pause className="h-4 w-4 mr-2" />
                Pause Autopilot
              </>
            ) : (
              <>
                <Zap className="h-4 w-4 mr-2" />
                Enable Autopilot
              </>
            )}
          </Button>
        </div>
      }
    >
      {/* Status Overview */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        className="grid gap-4 md:grid-cols-4"
      >
        <Card>
          <CardHeader className="pb-2">
            <CardTitle className="text-sm font-medium text-muted-foreground">Status</CardTitle>
          </CardHeader>
          <CardContent>
            {configLoading ? (
              <Skeleton className="h-8 w-24" />
            ) : (
              <Badge
                variant={config?.isEnabled ? 'default' : 'secondary'}
                className="text-lg px-3 py-1"
              >
                {config?.isEnabled ? 'Active' : 'Paused'}
              </Badge>
            )}
          </CardContent>
        </Card>

        <Card>
          <CardHeader className="pb-2">
            <CardTitle className="text-sm font-medium text-muted-foreground">This Month</CardTitle>
          </CardHeader>
          <CardContent>
            {configLoading ? (
              <Skeleton className="h-8 w-24" />
            ) : (
              <div className="text-2xl font-bold">
                {config?.articlesThisMonth || 0} / {config?.targetArticlesPerMonth || 4}
              </div>
            )}
            <p className="text-xs text-muted-foreground">articles generated</p>
          </CardContent>
        </Card>

        <Card>
          <CardHeader className="pb-2">
            <CardTitle className="text-sm font-medium text-muted-foreground">Total Generated</CardTitle>
          </CardHeader>
          <CardContent>
            {configLoading ? (
              <Skeleton className="h-8 w-16" />
            ) : (
              <div className="text-2xl font-bold">{config?.articlesGenerated || 0}</div>
            )}
            <p className="text-xs text-muted-foreground">all time</p>
          </CardContent>
        </Card>

        <Card>
          <CardHeader className="pb-2">
            <CardTitle className="text-sm font-medium text-muted-foreground">Published</CardTitle>
          </CardHeader>
          <CardContent>
            {configLoading ? (
              <Skeleton className="h-8 w-16" />
            ) : (
              <div className="text-2xl font-bold">{config?.articlesPublished || 0}</div>
            )}
            <p className="text-xs text-muted-foreground">auto-published</p>
          </CardContent>
        </Card>
      </motion.div>

      {/* Tabs for Configuration */}
      <Tabs defaultValue="settings" className="mt-6">
        <TabsList>
          <TabsTrigger value="settings" className="flex items-center gap-2">
            <Settings className="h-4 w-4" />
            Settings
          </TabsTrigger>
          <TabsTrigger value="rules" className="flex items-center gap-2">
            <Target className="h-4 w-4" />
            Rules
            {rules && rules.length > 0 && (
              <Badge variant="secondary" className="ml-1">{rules.length}</Badge>
            )}
          </TabsTrigger>
          <TabsTrigger value="history" className="flex items-center gap-2">
            <History className="h-4 w-4" />
            History
          </TabsTrigger>
        </TabsList>

        {/* Settings Tab */}
        <TabsContent value="settings" className="mt-4">
          <Card>
            <CardHeader>
              <CardTitle>Autopilot Configuration</CardTitle>
              <CardDescription>
                Configure how autopilot generates and publishes content
              </CardDescription>
            </CardHeader>
            <CardContent className="space-y-6">
              {configLoading ? (
                <div className="space-y-4">
                  {[...Array(5)].map((_, i) => (
                    <Skeleton key={i} className="h-12 w-full" />
                  ))}
                </div>
              ) : (
                <form onSubmit={configForm.handleSubmit(onConfigSubmit)} className="space-y-6">
                  {/* Content Settings */}
                  <div className="space-y-4">
                    <h3 className="text-lg font-medium">Content Settings</h3>

                    <div className="grid gap-4 md:grid-cols-2">
                      <div className="space-y-2">
                        <Label htmlFor="targetArticles">Articles per Month</Label>
                        <Input
                          id="targetArticles"
                          type="number"
                          min={1}
                          max={100}
                          {...configForm.register('targetArticlesPerMonth', { valueAsNumber: true })}
                        />
                      </div>

                      <div className="space-y-2">
                        <Label htmlFor="tone">Content Tone</Label>
                        <Select
                          value={configForm.watch('tone')}
                          onValueChange={(value) => configForm.setValue('tone', value)}
                        >
                          <SelectTrigger>
                            <SelectValue />
                          </SelectTrigger>
                          <SelectContent>
                            <SelectItem value="professional">Professional</SelectItem>
                            <SelectItem value="casual">Casual</SelectItem>
                            <SelectItem value="authoritative">Authoritative</SelectItem>
                            <SelectItem value="friendly">Friendly</SelectItem>
                          </SelectContent>
                        </Select>
                      </div>
                    </div>

                    <div className="grid gap-4 md:grid-cols-2">
                      <div className="space-y-2">
                        <Label>Min Word Count: {configForm.watch('minWordCount')}</Label>
                        <Slider
                          value={[configForm.watch('minWordCount')]}
                          onValueChange={([value]) => configForm.setValue('minWordCount', value)}
                          min={300}
                          max={5000}
                          step={100}
                        />
                      </div>

                      <div className="space-y-2">
                        <Label>Max Word Count: {configForm.watch('maxWordCount')}</Label>
                        <Slider
                          value={[configForm.watch('maxWordCount')]}
                          onValueChange={([value]) => configForm.setValue('maxWordCount', value)}
                          min={500}
                          max={10000}
                          step={100}
                        />
                      </div>
                    </div>
                  </div>

                  <Separator />

                  {/* Quality Settings */}
                  <div className="space-y-4">
                    <h3 className="text-lg font-medium">Quality Control</h3>

                    <div className="space-y-2">
                      <Label>Minimum SEO Score: {configForm.watch('minSeoScore')}</Label>
                      <Slider
                        value={[configForm.watch('minSeoScore')]}
                        onValueChange={([value]) => configForm.setValue('minSeoScore', value)}
                        min={0}
                        max={100}
                        step={5}
                      />
                      <p className="text-xs text-muted-foreground">
                        Content below this score will be flagged for review
                      </p>
                    </div>

                    <div className="flex items-center justify-between rounded-lg border p-4">
                      <div className="space-y-0.5">
                        <Label>Require Human Review</Label>
                        <p className="text-sm text-muted-foreground">
                          All generated content must be reviewed before publishing
                        </p>
                      </div>
                      <Switch
                        checked={configForm.watch('requireHumanReview')}
                        onCheckedChange={(checked) => configForm.setValue('requireHumanReview', checked)}
                      />
                    </div>

                    {!configForm.watch('requireHumanReview') && (
                      <div className="space-y-2">
                        <Label>Auto-publish Threshold: {configForm.watch('autoPublishThreshold')}</Label>
                        <Slider
                          value={[configForm.watch('autoPublishThreshold')]}
                          onValueChange={([value]) => configForm.setValue('autoPublishThreshold', value)}
                          min={0}
                          max={100}
                          step={5}
                        />
                        <p className="text-xs text-muted-foreground">
                          Content scoring above this threshold will be auto-published
                        </p>
                      </div>
                    )}
                  </div>

                  <div className="flex justify-end">
                    <Button type="submit" disabled={updateConfigMutation.isPending}>
                      {updateConfigMutation.isPending ? (
                        <Loader2 className="h-4 w-4 mr-2 animate-spin" />
                      ) : (
                        <Save className="h-4 w-4 mr-2" />
                      )}
                      Save Configuration
                    </Button>
                  </div>
                </form>
              )}
            </CardContent>
          </Card>
        </TabsContent>

        {/* Rules Tab */}
        <TabsContent value="rules" className="mt-4">
          <Card>
            <CardHeader className="flex flex-row items-center justify-between">
              <div>
                <CardTitle>Automation Rules</CardTitle>
                <CardDescription>
                  Define when and how autopilot should generate content
                </CardDescription>
              </div>
              <Dialog open={isRuleDialogOpen} onOpenChange={setIsRuleDialogOpen}>
                <DialogTrigger asChild>
                  <Button>
                    <Plus className="h-4 w-4 mr-2" />
                    Add Rule
                  </Button>
                </DialogTrigger>
                <DialogContent>
                  <DialogHeader>
                    <DialogTitle>Create Automation Rule</DialogTitle>
                    <DialogDescription>
                      Define conditions and actions for automated content generation
                    </DialogDescription>
                  </DialogHeader>
                  <form onSubmit={ruleForm.handleSubmit(onRuleSubmit)} className="space-y-4">
                    <div className="space-y-2">
                      <Label htmlFor="ruleName">Rule Name</Label>
                      <Input
                        id="ruleName"
                        placeholder="e.g., Fill Keyword Gaps"
                        {...ruleForm.register('name')}
                      />
                    </div>

                    <div className="space-y-2">
                      <Label htmlFor="ruleDescription">Description</Label>
                      <Input
                        id="ruleDescription"
                        placeholder="Optional description"
                        {...ruleForm.register('description')}
                      />
                    </div>

                    <div className="grid gap-4 grid-cols-2">
                      <div className="space-y-2">
                        <Label>When</Label>
                        <Select
                          value={ruleForm.watch('conditionType')}
                          onValueChange={(value) => ruleForm.setValue('conditionType', value)}
                        >
                          <SelectTrigger>
                            <SelectValue />
                          </SelectTrigger>
                          <SelectContent>
                            <SelectItem value="KEYWORD_GAP">Keyword gap detected</SelectItem>
                            <SelectItem value="COMPETITOR_CONTENT">Competitor publishes</SelectItem>
                            <SelectItem value="SCHEDULED">Scheduled time</SelectItem>
                            <SelectItem value="CONTENT_DECAY">Content decay detected</SelectItem>
                          </SelectContent>
                        </Select>
                      </div>

                      <div className="space-y-2">
                        <Label>Then</Label>
                        <Select
                          value={ruleForm.watch('actionType')}
                          onValueChange={(value) => ruleForm.setValue('actionType', value)}
                        >
                          <SelectTrigger>
                            <SelectValue />
                          </SelectTrigger>
                          <SelectContent>
                            <SelectItem value="GENERATE_BRIEF">Generate brief</SelectItem>
                            <SelectItem value="GENERATE_ARTICLE">Generate article</SelectItem>
                            <SelectItem value="NOTIFY">Send notification</SelectItem>
                            <SelectItem value="REFRESH_CONTENT">Refresh content</SelectItem>
                          </SelectContent>
                        </Select>
                      </div>
                    </div>

                    <div className="space-y-2">
                      <Label>Priority: {ruleForm.watch('priority')}</Label>
                      <Slider
                        value={[ruleForm.watch('priority')]}
                        onValueChange={([value]) => ruleForm.setValue('priority', value)}
                        min={1}
                        max={100}
                        step={1}
                      />
                    </div>

                    <DialogFooter>
                      <Button type="button" variant="outline" onClick={() => setIsRuleDialogOpen(false)}>
                        Cancel
                      </Button>
                      <Button type="submit" disabled={createRuleMutation.isPending}>
                        {createRuleMutation.isPending && <Loader2 className="h-4 w-4 mr-2 animate-spin" />}
                        Create Rule
                      </Button>
                    </DialogFooter>
                  </form>
                </DialogContent>
              </Dialog>
            </CardHeader>
            <CardContent>
              {rulesLoading ? (
                <div className="space-y-3">
                  {[...Array(3)].map((_, i) => (
                    <Skeleton key={i} className="h-16" />
                  ))}
                </div>
              ) : rules && rules.length > 0 ? (
                <div className="space-y-3">
                  {rules.map((rule) => (
                    <div
                      key={rule.id}
                      className="flex items-center justify-between p-4 rounded-lg border"
                    >
                      <div className="flex items-center gap-4">
                        <div className={`p-2 rounded-lg ${rule.isEnabled ? 'bg-primary/10' : 'bg-muted'}`}>
                          <Target className={`h-5 w-5 ${rule.isEnabled ? 'text-primary' : 'text-muted-foreground'}`} />
                        </div>
                        <div>
                          <div className="flex items-center gap-2">
                            <p className="font-medium">{rule.name}</p>
                            <Badge variant={rule.isEnabled ? 'default' : 'secondary'}>
                              {rule.isEnabled ? 'Active' : 'Disabled'}
                            </Badge>
                          </div>
                          <p className="text-sm text-muted-foreground">
                            {rule.conditionType} &rarr; {rule.actionType}
                            {rule.timesTriggered > 0 && ` | Triggered ${rule.timesTriggered} times`}
                          </p>
                        </div>
                      </div>
                      <Button
                        variant="ghost"
                        size="icon"
                        onClick={() => deleteRuleMutation.mutate(rule.id)}
                        disabled={deleteRuleMutation.isPending}
                      >
                        <Trash2 className="h-4 w-4 text-destructive" />
                      </Button>
                    </div>
                  ))}
                </div>
              ) : (
                <div className="text-center py-12">
                  <Target className="h-12 w-12 mx-auto text-muted-foreground/50 mb-4" />
                  <p className="text-muted-foreground">No rules configured yet</p>
                  <p className="text-sm text-muted-foreground">
                    Add rules to automate content generation
                  </p>
                </div>
              )}
            </CardContent>
          </Card>
        </TabsContent>

        {/* History Tab */}
        <TabsContent value="history" className="mt-4">
          <Card>
            <CardHeader>
              <CardTitle>Execution History</CardTitle>
              <CardDescription>
                View past autopilot executions and their results
              </CardDescription>
            </CardHeader>
            <CardContent>
              {executionsLoading ? (
                <div className="space-y-3">
                  {[...Array(5)].map((_, i) => (
                    <Skeleton key={i} className="h-16" />
                  ))}
                </div>
              ) : executions?.content && executions.content.length > 0 ? (
                <Table>
                  <TableHeader>
                    <TableRow>
                      <TableHead>Date</TableHead>
                      <TableHead>Type</TableHead>
                      <TableHead>Keyword</TableHead>
                      <TableHead>Article</TableHead>
                      <TableHead>Status</TableHead>
                    </TableRow>
                  </TableHeader>
                  <TableBody>
                    {executions.content.map((execution) => (
                      <TableRow key={execution.id}>
                        <TableCell className="text-sm">
                          {new Date(execution.createdAt).toLocaleString()}
                        </TableCell>
                        <TableCell>
                          <Badge variant="outline">{execution.executionType}</Badge>
                        </TableCell>
                        <TableCell className="font-medium">
                          {execution.selectedKeyword || '-'}
                        </TableCell>
                        <TableCell>
                          {execution.articleTitle ? (
                            <Button
                              variant="link"
                              className="p-0 h-auto"
                              onClick={() => router.push(`/content/articles/${execution.articleId}`)}
                            >
                              {execution.articleTitle}
                            </Button>
                          ) : (
                            <span className="text-muted-foreground">-</span>
                          )}
                        </TableCell>
                        <TableCell>
                          <ExecutionStatusBadge status={execution.status} />
                        </TableCell>
                      </TableRow>
                    ))}
                  </TableBody>
                </Table>
              ) : (
                <div className="text-center py-12">
                  <History className="h-12 w-12 mx-auto text-muted-foreground/50 mb-4" />
                  <p className="text-muted-foreground">No executions yet</p>
                  <p className="text-sm text-muted-foreground">
                    Run autopilot to see execution history
                  </p>
                </div>
              )}
            </CardContent>
          </Card>
        </TabsContent>
      </Tabs>
    </PageLayout>
  );
}
