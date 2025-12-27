'use client';

import { useState } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import {
  Bell,
  BellRing,
  Settings,
  Plus,
  Check,
  CheckCheck,
  Trash2,
  ChevronDown,
  Filter,
  FileText,
  TrendingUp,
  TrendingDown,
  Link,
  Users,
  AlertTriangle,
  Info,
  RefreshCw,
  Mail,
  MessageSquare,
  Slack,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { Skeleton } from '@/components/ui/skeleton';
import { Switch } from '@/components/ui/switch';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Separator } from '@/components/ui/separator';
import { Avatar, AvatarFallback, AvatarImage } from '@/components/ui/avatar';
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from '@/components/ui/dialog';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from '@/components/ui/dropdown-menu';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { ScrollArea } from '@/components/ui/scroll-area';
import {
  useAlertConfigs,
  useAlertHistory,
  useUnreadAlertCount,
  useCreateAlertConfig,
  useUpdateAlertConfig,
  useDeleteAlertConfig,
  useMarkAlertRead,
  useMarkAllAlertsRead,
  useCompetitors,
} from '@/hooks/useCompetitor';
import { cn, formatRelativeTime } from '@/lib/utils';
import type {
  CompetitorAlert,
  AlertHistory,
  AlertType,
  AlertSeverity,
  ThresholdOperator,
  AlertConfigRequest,
} from '@/types/competitor';

// ============================================
// Constants
// ============================================

const ALERT_TYPE_CONFIG: Record<AlertType, { label: string; icon: React.ComponentType<{ className?: string }>; description: string }> = {
  CONTENT_PUBLISHED: {
    label: 'New Content Published',
    icon: FileText,
    description: 'Notifies when a competitor publishes new content',
  },
  RANKING_CHANGE: {
    label: 'Ranking Change',
    icon: TrendingUp,
    description: 'Alerts on significant keyword ranking changes',
  },
  TRAFFIC_CHANGE: {
    label: 'Traffic Change',
    icon: Users,
    description: 'Monitors competitor traffic fluctuations',
  },
  BACKLINK_ACQUIRED: {
    label: 'New Backlink',
    icon: Link,
    description: 'Detects when competitors gain high-value backlinks',
  },
  NEW_COMPETITOR: {
    label: 'New Competitor',
    icon: AlertTriangle,
    description: 'Alerts when a new competitor enters your market',
  },
};

const SEVERITY_CONFIG: Record<AlertSeverity, { color: string; bgColor: string }> = {
  LOW: { color: 'text-blue-600', bgColor: 'bg-blue-50 dark:bg-blue-900/20' },
  MEDIUM: { color: 'text-yellow-600', bgColor: 'bg-yellow-50 dark:bg-yellow-900/20' },
  HIGH: { color: 'text-orange-600', bgColor: 'bg-orange-50 dark:bg-orange-900/20' },
  CRITICAL: { color: 'text-red-600', bgColor: 'bg-red-50 dark:bg-red-900/20' },
};

const THRESHOLD_OPERATORS: { value: ThresholdOperator; label: string }[] = [
  { value: 'GT', label: 'Greater than' },
  { value: 'GTE', label: 'Greater than or equal' },
  { value: 'LT', label: 'Less than' },
  { value: 'LTE', label: 'Less than or equal' },
  { value: 'EQ', label: 'Equal to' },
  { value: 'PCT_CHANGE', label: 'Percent change' },
];

// ============================================
// Component
// ============================================

export function AlertsPanel() {
  const [activeTab, setActiveTab] = useState<'history' | 'settings'>('history');
  const [typeFilter, setTypeFilter] = useState<AlertType | 'all'>('all');
  const [configModalOpen, setConfigModalOpen] = useState(false);
  const [editingConfig, setEditingConfig] = useState<CompetitorAlert | null>(null);

  const { data: alertConfigs, isLoading: configsLoading } = useAlertConfigs();
  const { data: alertHistory, isLoading: historyLoading } = useAlertHistory({
    alertType: typeFilter === 'all' ? undefined : typeFilter,
  });
  const { data: unreadCount } = useUnreadAlertCount();

  const markAllRead = useMarkAllAlertsRead();

  const handleOpenConfigModal = (config?: CompetitorAlert) => {
    setEditingConfig(config || null);
    setConfigModalOpen(true);
  };

  const filteredHistory = alertHistory?.content || [];

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex items-center justify-between">
        <div>
          <h2 className="text-xl font-bold flex items-center gap-2">
            <BellRing className="h-5 w-5" />
            Competitor Alerts
            {(unreadCount?.count ?? 0) > 0 && (
              <Badge variant="destructive" className="ml-2">
                {unreadCount?.count} new
              </Badge>
            )}
          </h2>
          <p className="text-muted-foreground">
            Stay informed about competitor activities
          </p>
        </div>
        <div className="flex items-center gap-2">
          {(unreadCount?.count ?? 0) > 0 && (
            <Button
              variant="outline"
              size="sm"
              onClick={() => markAllRead.mutate()}
              disabled={markAllRead.isPending}
            >
              <CheckCheck className="h-4 w-4 mr-2" />
              Mark all read
            </Button>
          )}
          <Button size="sm" onClick={() => handleOpenConfigModal()}>
            <Plus className="h-4 w-4 mr-2" />
            New Alert
          </Button>
        </div>
      </div>

      {/* Tabs */}
      <Tabs value={activeTab} onValueChange={(v) => setActiveTab(v as 'history' | 'settings')}>
        <TabsList>
          <TabsTrigger value="history" className="gap-2">
            <Bell className="h-4 w-4" />
            Alert History
          </TabsTrigger>
          <TabsTrigger value="settings" className="gap-2">
            <Settings className="h-4 w-4" />
            Alert Settings
          </TabsTrigger>
        </TabsList>

        {/* History Tab */}
        <TabsContent value="history" className="mt-4">
          <Card>
            <CardHeader>
              <div className="flex items-center justify-between">
                <div>
                  <CardTitle className="text-lg">Recent Alerts</CardTitle>
                  <CardDescription>
                    {filteredHistory.length} alerts in the last 30 days
                  </CardDescription>
                </div>
                <Select value={typeFilter} onValueChange={(v) => setTypeFilter(v as AlertType | 'all')}>
                  <SelectTrigger className="w-[180px]">
                    <Filter className="h-4 w-4 mr-2" />
                    <SelectValue placeholder="Filter by type" />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="all">All Types</SelectItem>
                    {Object.entries(ALERT_TYPE_CONFIG).map(([type, config]) => (
                      <SelectItem key={type} value={type}>
                        {config.label}
                      </SelectItem>
                    ))}
                  </SelectContent>
                </Select>
              </div>
            </CardHeader>
            <CardContent>
              {historyLoading ? (
                <div className="space-y-4">
                  {Array(5).fill(0).map((_, i) => (
                    <div key={i} className="flex items-start gap-4 p-4 rounded-lg border">
                      <Skeleton className="h-10 w-10 rounded-full" />
                      <div className="flex-1 space-y-2">
                        <Skeleton className="h-4 w-3/4" />
                        <Skeleton className="h-3 w-1/2" />
                      </div>
                    </div>
                  ))}
                </div>
              ) : filteredHistory.length === 0 ? (
                <div className="text-center py-12 text-muted-foreground">
                  <Bell className="h-12 w-12 mx-auto mb-4 opacity-50" />
                  <p className="font-medium">No alerts yet</p>
                  <p className="text-sm">Configure alert rules to start monitoring</p>
                </div>
              ) : (
                <ScrollArea className="h-[500px] pr-4">
                  <AnimatePresence mode="popLayout">
                    <div className="space-y-3">
                      {filteredHistory.map((alert) => (
                        <AlertHistoryItem key={alert.id} alert={alert} />
                      ))}
                    </div>
                  </AnimatePresence>
                </ScrollArea>
              )}
            </CardContent>
          </Card>
        </TabsContent>

        {/* Settings Tab */}
        <TabsContent value="settings" className="mt-4">
          <Card>
            <CardHeader>
              <div className="flex items-center justify-between">
                <div>
                  <CardTitle className="text-lg">Alert Rules</CardTitle>
                  <CardDescription>
                    Configure when and how you receive competitor alerts
                  </CardDescription>
                </div>
                <Button size="sm" onClick={() => handleOpenConfigModal()}>
                  <Plus className="h-4 w-4 mr-2" />
                  Add Rule
                </Button>
              </div>
            </CardHeader>
            <CardContent>
              {configsLoading ? (
                <div className="space-y-4">
                  {Array(3).fill(0).map((_, i) => (
                    <Skeleton key={i} className="h-24 w-full" />
                  ))}
                </div>
              ) : (alertConfigs?.content?.length ?? 0) === 0 ? (
                <div className="text-center py-12 text-muted-foreground">
                  <Settings className="h-12 w-12 mx-auto mb-4 opacity-50" />
                  <p className="font-medium">No alert rules configured</p>
                  <p className="text-sm mb-4">Create rules to monitor your competitors</p>
                  <Button onClick={() => handleOpenConfigModal()}>
                    <Plus className="h-4 w-4 mr-2" />
                    Create First Rule
                  </Button>
                </div>
              ) : (
                <div className="space-y-4">
                  {alertConfigs?.content?.map((config) => (
                    <AlertConfigCard
                      key={config.id}
                      config={config}
                      onEdit={() => handleOpenConfigModal(config)}
                    />
                  ))}
                </div>
              )}
            </CardContent>
          </Card>
        </TabsContent>
      </Tabs>

      {/* Alert Config Modal */}
      <AlertConfigModal
        open={configModalOpen}
        onOpenChange={setConfigModalOpen}
        editingConfig={editingConfig}
      />
    </div>
  );
}

// ============================================
// Sub-components
// ============================================

interface AlertHistoryItemProps {
  alert: AlertHistory;
}

function AlertHistoryItem({ alert }: AlertHistoryItemProps) {
  const markRead = useMarkAlertRead();
  const config = ALERT_TYPE_CONFIG[alert.alertType];
  const severity = SEVERITY_CONFIG[alert.severity];
  const Icon = config?.icon || Info;

  return (
    <motion.div
      layout
      initial={{ opacity: 0, y: 10 }}
      animate={{ opacity: 1, y: 0 }}
      exit={{ opacity: 0, y: -10 }}
      className={cn(
        "flex items-start gap-4 p-4 rounded-lg border transition-colors",
        !alert.isRead && "bg-muted/30 border-primary/20"
      )}
    >
      <div className={cn("p-2 rounded-full", severity.bgColor)}>
        <Icon className={cn("h-5 w-5", severity.color)} />
      </div>
      <div className="flex-1 min-w-0">
        <div className="flex items-start justify-between gap-2">
          <div className="space-y-1">
            <p className={cn("font-medium", !alert.isRead && "text-foreground")}>
              {alert.title}
            </p>
            {alert.description && (
              <p className="text-sm text-muted-foreground line-clamp-2">
                {alert.description}
              </p>
            )}
            <div className="flex items-center gap-2 text-xs text-muted-foreground">
              {alert.competitorName && (
                <>
                  <span>{alert.competitorName}</span>
                  <span>-</span>
                </>
              )}
              <span>{formatRelativeTime(alert.triggeredAt)}</span>
            </div>
          </div>
          <div className="flex items-center gap-2">
            <Badge variant="outline" className="text-xs">
              {config?.label || alert.alertType}
            </Badge>
            {!alert.isRead && (
              <Button
                variant="ghost"
                size="icon"
                className="h-8 w-8"
                onClick={() => markRead.mutate(alert.id)}
                disabled={markRead.isPending}
              >
                <Check className="h-4 w-4" />
              </Button>
            )}
          </div>
        </div>
      </div>
    </motion.div>
  );
}

interface AlertConfigCardProps {
  config: CompetitorAlert;
  onEdit: () => void;
}

function AlertConfigCard({ config, onEdit }: AlertConfigCardProps) {
  const updateConfig = useUpdateAlertConfig();
  const deleteConfig = useDeleteAlertConfig();
  const alertConfig = ALERT_TYPE_CONFIG[config.alertType];
  const Icon = alertConfig?.icon || Bell;

  const handleToggle = (enabled: boolean) => {
    updateConfig.mutate({
      alertId: config.id,
      data: { isEnabled: enabled },
    });
  };

  const handleDelete = () => {
    if (confirm('Are you sure you want to delete this alert rule?')) {
      deleteConfig.mutate(config.id);
    }
  };

  return (
    <div className={cn(
      "p-4 rounded-lg border transition-colors",
      !config.isEnabled && "opacity-60"
    )}>
      <div className="flex items-start justify-between">
        <div className="flex items-start gap-3">
          <div className="p-2 rounded-lg bg-primary/10">
            <Icon className="h-5 w-5 text-primary" />
          </div>
          <div className="space-y-1">
            <div className="flex items-center gap-2">
              <p className="font-medium">{alertConfig?.label || config.alertType}</p>
              {config.competitorName && (
                <Badge variant="outline" className="text-xs">
                  {config.competitorName}
                </Badge>
              )}
            </div>
            <p className="text-sm text-muted-foreground">
              {alertConfig?.description}
            </p>
            {config.thresholdValue !== undefined && config.thresholdOperator && (
              <p className="text-xs text-muted-foreground">
                Threshold: {THRESHOLD_OPERATORS.find(o => o.value === config.thresholdOperator)?.label} {config.thresholdValue}
              </p>
            )}
            <div className="flex items-center gap-3 mt-2">
              {config.notifyEmail && (
                <div className="flex items-center gap-1 text-xs text-muted-foreground">
                  <Mail className="h-3 w-3" />
                  Email
                </div>
              )}
              {config.notifyInApp && (
                <div className="flex items-center gap-1 text-xs text-muted-foreground">
                  <Bell className="h-3 w-3" />
                  In-App
                </div>
              )}
              {config.notifySlack && (
                <div className="flex items-center gap-1 text-xs text-muted-foreground">
                  <MessageSquare className="h-3 w-3" />
                  Slack
                </div>
              )}
            </div>
          </div>
        </div>
        <div className="flex items-center gap-2">
          <Switch
            checked={config.isEnabled}
            onCheckedChange={handleToggle}
            disabled={updateConfig.isPending}
          />
          <DropdownMenu>
            <DropdownMenuTrigger asChild>
              <Button variant="ghost" size="icon" className="h-8 w-8">
                <ChevronDown className="h-4 w-4" />
              </Button>
            </DropdownMenuTrigger>
            <DropdownMenuContent align="end">
              <DropdownMenuItem onClick={onEdit}>
                <Settings className="h-4 w-4 mr-2" />
                Edit Rule
              </DropdownMenuItem>
              <DropdownMenuSeparator />
              <DropdownMenuItem onClick={handleDelete} className="text-destructive">
                <Trash2 className="h-4 w-4 mr-2" />
                Delete Rule
              </DropdownMenuItem>
            </DropdownMenuContent>
          </DropdownMenu>
        </div>
      </div>
    </div>
  );
}

interface AlertConfigModalProps {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  editingConfig: CompetitorAlert | null;
}

function AlertConfigModal({ open, onOpenChange, editingConfig }: AlertConfigModalProps) {
  const isEditing = !!editingConfig;

  const [alertType, setAlertType] = useState<AlertType>(editingConfig?.alertType || 'CONTENT_PUBLISHED');
  const [competitorId, setCompetitorId] = useState<string | undefined>(editingConfig?.competitorId);
  const [thresholdValue, setThresholdValue] = useState<number | undefined>(editingConfig?.thresholdValue);
  const [thresholdOperator, setThresholdOperator] = useState<ThresholdOperator | undefined>(editingConfig?.thresholdOperator);
  const [notifyEmail, setNotifyEmail] = useState(editingConfig?.notifyEmail ?? true);
  const [notifyInApp, setNotifyInApp] = useState(editingConfig?.notifyInApp ?? true);
  const [notifySlack, setNotifySlack] = useState(editingConfig?.notifySlack ?? false);
  const [slackWebhookUrl, setSlackWebhookUrl] = useState(editingConfig?.slackWebhookUrl || '');

  const { data: competitors } = useCompetitors();
  const createConfig = useCreateAlertConfig();
  const updateConfig = useUpdateAlertConfig();

  const handleSubmit = async () => {
    const data: AlertConfigRequest = {
      alertType,
      competitorId: competitorId || undefined,
      thresholdValue,
      thresholdOperator,
      isEnabled: true,
      notifyEmail,
      notifyInApp,
      notifySlack,
      slackWebhookUrl: notifySlack ? slackWebhookUrl : undefined,
    };

    try {
      if (isEditing && editingConfig) {
        await updateConfig.mutateAsync({ alertId: editingConfig.id, data });
      } else {
        await createConfig.mutateAsync(data);
      }
      onOpenChange(false);
      resetForm();
    } catch {
      // Error handled by mutation
    }
  };

  const resetForm = () => {
    setAlertType('CONTENT_PUBLISHED');
    setCompetitorId(undefined);
    setThresholdValue(undefined);
    setThresholdOperator(undefined);
    setNotifyEmail(true);
    setNotifyInApp(true);
    setNotifySlack(false);
    setSlackWebhookUrl('');
  };

  const needsThreshold = alertType === 'RANKING_CHANGE' || alertType === 'TRAFFIC_CHANGE';
  const isLoading = createConfig.isPending || updateConfig.isPending;

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="sm:max-w-[500px]">
        <DialogHeader>
          <DialogTitle>
            {isEditing ? 'Edit Alert Rule' : 'Create Alert Rule'}
          </DialogTitle>
          <DialogDescription>
            {isEditing
              ? 'Update this alert configuration'
              : 'Set up a new alert to monitor competitor activities'}
          </DialogDescription>
        </DialogHeader>

        <div className="space-y-4 py-4">
          {/* Alert Type */}
          <div className="space-y-2">
            <Label>Alert Type</Label>
            <Select value={alertType} onValueChange={(v) => setAlertType(v as AlertType)}>
              <SelectTrigger>
                <SelectValue />
              </SelectTrigger>
              <SelectContent>
                {Object.entries(ALERT_TYPE_CONFIG).map(([type, config]) => {
                  const Icon = config.icon;
                  return (
                    <SelectItem key={type} value={type}>
                      <div className="flex items-center gap-2">
                        <Icon className="h-4 w-4" />
                        {config.label}
                      </div>
                    </SelectItem>
                  );
                })}
              </SelectContent>
            </Select>
            <p className="text-xs text-muted-foreground">
              {ALERT_TYPE_CONFIG[alertType]?.description}
            </p>
          </div>

          {/* Competitor Selection */}
          <div className="space-y-2">
            <Label>Competitor (Optional)</Label>
            <Select value={competitorId || 'all'} onValueChange={(v) => setCompetitorId(v === 'all' ? undefined : v)}>
              <SelectTrigger>
                <SelectValue placeholder="All competitors" />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="all">All Competitors</SelectItem>
                {competitors?.content?.map((c) => (
                  <SelectItem key={c.id} value={c.id}>
                    <div className="flex items-center gap-2">
                      <Avatar className="h-5 w-5">
                        <AvatarImage src={c.logoUrl} />
                        <AvatarFallback className="text-[8px]">
                          {c.name.charAt(0)}
                        </AvatarFallback>
                      </Avatar>
                      {c.name}
                    </div>
                  </SelectItem>
                ))}
              </SelectContent>
            </Select>
          </div>

          {/* Threshold Settings */}
          {needsThreshold && (
            <div className="grid grid-cols-2 gap-4">
              <div className="space-y-2">
                <Label>Condition</Label>
                <Select
                  value={thresholdOperator || ''}
                  onValueChange={(v) => setThresholdOperator(v as ThresholdOperator)}
                >
                  <SelectTrigger>
                    <SelectValue placeholder="Select..." />
                  </SelectTrigger>
                  <SelectContent>
                    {THRESHOLD_OPERATORS.map((op) => (
                      <SelectItem key={op.value} value={op.value}>
                        {op.label}
                      </SelectItem>
                    ))}
                  </SelectContent>
                </Select>
              </div>
              <div className="space-y-2">
                <Label>Value</Label>
                <Input
                  type="number"
                  placeholder="e.g., 10"
                  value={thresholdValue || ''}
                  onChange={(e) => setThresholdValue(e.target.value ? Number(e.target.value) : undefined)}
                />
              </div>
            </div>
          )}

          <Separator />

          {/* Notification Channels */}
          <div className="space-y-4">
            <Label>Notification Channels</Label>

            <div className="flex items-center justify-between">
              <div className="flex items-center gap-2">
                <Bell className="h-4 w-4 text-muted-foreground" />
                <span className="text-sm">In-App Notifications</span>
              </div>
              <Switch checked={notifyInApp} onCheckedChange={setNotifyInApp} />
            </div>

            <div className="flex items-center justify-between">
              <div className="flex items-center gap-2">
                <Mail className="h-4 w-4 text-muted-foreground" />
                <span className="text-sm">Email Notifications</span>
              </div>
              <Switch checked={notifyEmail} onCheckedChange={setNotifyEmail} />
            </div>

            <div className="space-y-2">
              <div className="flex items-center justify-between">
                <div className="flex items-center gap-2">
                  <MessageSquare className="h-4 w-4 text-muted-foreground" />
                  <span className="text-sm">Slack Notifications</span>
                </div>
                <Switch checked={notifySlack} onCheckedChange={setNotifySlack} />
              </div>
              {notifySlack && (
                <Input
                  placeholder="Slack webhook URL"
                  value={slackWebhookUrl}
                  onChange={(e) => setSlackWebhookUrl(e.target.value)}
                  className="mt-2"
                />
              )}
            </div>
          </div>
        </div>

        <DialogFooter>
          <Button variant="outline" onClick={() => onOpenChange(false)} disabled={isLoading}>
            Cancel
          </Button>
          <Button onClick={handleSubmit} disabled={isLoading}>
            {isLoading ? (
              <>
                <RefreshCw className="h-4 w-4 mr-2 animate-spin" />
                {isEditing ? 'Updating...' : 'Creating...'}
              </>
            ) : (
              isEditing ? 'Update Rule' : 'Create Rule'
            )}
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  );
}
