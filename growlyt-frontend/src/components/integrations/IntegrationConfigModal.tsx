'use client';

import { useState } from 'react';
import { useForm } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { motion, AnimatePresence } from 'framer-motion';
import {
  Settings,
  RefreshCw,
  Clock,
  ArrowLeftRight,
  ArrowDown,
  ArrowUp,
  CheckCircle,
  AlertCircle,
  Trash2,
  Loader2,
} from 'lucide-react';
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogHeader,
  DialogTitle,
  DialogFooter,
} from '@/components/ui/dialog';
import { Button } from '@/components/ui/button';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Switch } from '@/components/ui/switch';
import { Badge } from '@/components/ui/badge';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { Separator } from '@/components/ui/separator';
import {
  Select,
  SelectContent,
  SelectItem,
  SelectTrigger,
  SelectValue,
} from '@/components/ui/select';
import {
  Form,
  FormControl,
  FormDescription,
  FormField,
  FormItem,
  FormLabel,
  FormMessage,
} from '@/components/ui/form';
import {
  AlertDialog,
  AlertDialogAction,
  AlertDialogCancel,
  AlertDialogContent,
  AlertDialogDescription,
  AlertDialogFooter,
  AlertDialogHeader,
  AlertDialogTitle,
  AlertDialogTrigger,
} from '@/components/ui/alert-dialog';
import { toast } from 'sonner';
import {
  useUpdateIntegrationConfig,
  useDisconnectIntegration,
  useTriggerSync,
  useSyncStatus,
} from '@/hooks/integrations';
import type { Integration, SyncDirection, SyncFrequency } from '@/types/integrations';

const configSchema = z.object({
  syncLeads: z.boolean(),
  syncCompanies: z.boolean(),
  syncDeals: z.boolean(),
  syncActivities: z.boolean(),
  direction: z.enum(['inbound', 'outbound', 'bidirectional']),
  frequency: z.enum(['realtime', 'hourly', 'daily', 'weekly', 'manual']),
});

type ConfigFormValues = z.infer<typeof configSchema>;

interface IntegrationConfigModalProps {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  integration: Integration;
}

export function IntegrationConfigModal({
  open,
  onOpenChange,
  integration,
}: IntegrationConfigModalProps) {
  const [activeTab, setActiveTab] = useState('sync');

  const updateConfigMutation = useUpdateIntegrationConfig();
  const disconnectMutation = useDisconnectIntegration();
  const syncMutation = useTriggerSync();
  const { data: syncStatus } = useSyncStatus(integration.id);

  const form = useForm<ConfigFormValues>({
    resolver: zodResolver(configSchema),
    defaultValues: {
      syncLeads: integration.syncConfig?.syncLeads ?? true,
      syncCompanies: integration.syncConfig?.syncCompanies ?? true,
      syncDeals: integration.syncConfig?.syncDeals ?? false,
      syncActivities: integration.syncConfig?.syncActivities ?? false,
      direction: (integration.syncConfig?.direction as SyncDirection) ?? 'bidirectional',
      frequency: (integration.syncConfig?.frequency as SyncFrequency) ?? 'hourly',
    },
  });

  const onSubmit = (data: ConfigFormValues) => {
    updateConfigMutation.mutate(
      {
        id: integration.id,
        data: {
          syncConfig: {
            syncLeads: data.syncLeads,
            syncCompanies: data.syncCompanies,
            syncDeals: data.syncDeals,
            syncActivities: data.syncActivities,
            direction: data.direction,
            frequency: data.frequency,
          },
        },
      },
      {
        onSuccess: () => {
          toast.success('Configuration saved successfully');
        },
      }
    );
  };

  const handleSync = (syncType: 'full' | 'incremental') => {
    syncMutation.mutate({
      id: integration.id,
      data: { syncType },
    });
  };

  const handleDisconnect = () => {
    disconnectMutation.mutate(integration.id, {
      onSuccess: () => {
        onOpenChange(false);
      },
    });
  };

  const getDirectionIcon = (direction: string) => {
    switch (direction) {
      case 'inbound':
        return <ArrowDown className="h-4 w-4" />;
      case 'outbound':
        return <ArrowUp className="h-4 w-4" />;
      default:
        return <ArrowLeftRight className="h-4 w-4" />;
    }
  };

  const getStatusColor = (status: string) => {
    switch (status) {
      case 'active':
        return 'text-green-600';
      case 'paused':
        return 'text-amber-600';
      case 'error':
        return 'text-red-600';
      default:
        return 'text-muted-foreground';
    }
  };

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="sm:max-w-[600px]">
        <DialogHeader>
          <div className="flex items-center gap-3">
            <div className="p-2 bg-primary/10 rounded-lg">
              <Settings className="h-5 w-5 text-primary" />
            </div>
            <div>
              <DialogTitle>{integration.name} Settings</DialogTitle>
              <DialogDescription>
                Configure sync settings and manage your integration
              </DialogDescription>
            </div>
          </div>
        </DialogHeader>

        <div className="flex items-center gap-4 p-4 bg-muted/50 rounded-lg">
          <div className="flex-1">
            <div className="flex items-center gap-2">
              <span className={`flex items-center gap-1 text-sm font-medium ${getStatusColor(integration.status)}`}>
                {integration.status === 'active' ? (
                  <CheckCircle className="h-4 w-4" />
                ) : (
                  <AlertCircle className="h-4 w-4" />
                )}
                {integration.status.charAt(0).toUpperCase() + integration.status.slice(1)}
              </span>
              {integration.lastSyncAt && (
                <span className="text-sm text-muted-foreground">
                  Last sync: {new Date(integration.lastSyncAt).toLocaleString()}
                </span>
              )}
            </div>
            {syncStatus?.status === 'started' && (
              <div className="flex items-center gap-2 mt-2 text-sm text-blue-600">
                <Loader2 className="h-3 w-3 animate-spin" />
                Sync in progress...
              </div>
            )}
          </div>
          <div className="flex gap-2">
            <Button
              variant="outline"
              size="sm"
              onClick={() => handleSync('incremental')}
              disabled={syncMutation.isPending}
            >
              <RefreshCw className={`h-4 w-4 mr-2 ${syncMutation.isPending ? 'animate-spin' : ''}`} />
              Quick Sync
            </Button>
            <Button
              variant="outline"
              size="sm"
              onClick={() => handleSync('full')}
              disabled={syncMutation.isPending}
            >
              Full Sync
            </Button>
          </div>
        </div>

        <Tabs value={activeTab} onValueChange={setActiveTab}>
          <TabsList className="grid w-full grid-cols-3">
            <TabsTrigger value="sync">Sync Settings</TabsTrigger>
            <TabsTrigger value="data">Data Options</TabsTrigger>
            <TabsTrigger value="danger">Danger Zone</TabsTrigger>
          </TabsList>

          <Form {...form}>
            <form onSubmit={form.handleSubmit(onSubmit)}>
              <TabsContent value="sync" className="space-y-4 mt-4">
                <FormField
                  control={form.control}
                  name="direction"
                  render={({ field }) => (
                    <FormItem>
                      <FormLabel>Sync Direction</FormLabel>
                      <Select onValueChange={field.onChange} defaultValue={field.value}>
                        <FormControl>
                          <SelectTrigger>
                            <SelectValue placeholder="Select direction" />
                          </SelectTrigger>
                        </FormControl>
                        <SelectContent>
                          <SelectItem value="bidirectional">
                            <div className="flex items-center gap-2">
                              <ArrowLeftRight className="h-4 w-4" />
                              Bidirectional
                            </div>
                          </SelectItem>
                          <SelectItem value="inbound">
                            <div className="flex items-center gap-2">
                              <ArrowDown className="h-4 w-4" />
                              Inbound Only (from {integration.name})
                            </div>
                          </SelectItem>
                          <SelectItem value="outbound">
                            <div className="flex items-center gap-2">
                              <ArrowUp className="h-4 w-4" />
                              Outbound Only (to {integration.name})
                            </div>
                          </SelectItem>
                        </SelectContent>
                      </Select>
                      <FormDescription>
                        Choose how data flows between Growlyt and {integration.name}
                      </FormDescription>
                    </FormItem>
                  )}
                />

                <FormField
                  control={form.control}
                  name="frequency"
                  render={({ field }) => (
                    <FormItem>
                      <FormLabel>Sync Frequency</FormLabel>
                      <Select onValueChange={field.onChange} defaultValue={field.value}>
                        <FormControl>
                          <SelectTrigger>
                            <SelectValue placeholder="Select frequency" />
                          </SelectTrigger>
                        </FormControl>
                        <SelectContent>
                          <SelectItem value="realtime">
                            <div className="flex items-center gap-2">
                              <Clock className="h-4 w-4" />
                              Real-time (instant)
                            </div>
                          </SelectItem>
                          <SelectItem value="hourly">Every hour</SelectItem>
                          <SelectItem value="daily">Daily</SelectItem>
                          <SelectItem value="weekly">Weekly</SelectItem>
                          <SelectItem value="manual">Manual only</SelectItem>
                        </SelectContent>
                      </Select>
                      <FormDescription>
                        How often should data sync automatically
                      </FormDescription>
                    </FormItem>
                  )}
                />
              </TabsContent>

              <TabsContent value="data" className="space-y-4 mt-4">
                <div className="space-y-4">
                  <FormField
                    control={form.control}
                    name="syncLeads"
                    render={({ field }) => (
                      <FormItem className="flex flex-row items-center justify-between rounded-lg border p-4">
                        <div className="space-y-0.5">
                          <FormLabel className="text-base">Sync Leads</FormLabel>
                          <FormDescription>
                            Synchronize lead/contact data
                          </FormDescription>
                        </div>
                        <FormControl>
                          <Switch
                            checked={field.value}
                            onCheckedChange={field.onChange}
                          />
                        </FormControl>
                      </FormItem>
                    )}
                  />

                  <FormField
                    control={form.control}
                    name="syncCompanies"
                    render={({ field }) => (
                      <FormItem className="flex flex-row items-center justify-between rounded-lg border p-4">
                        <div className="space-y-0.5">
                          <FormLabel className="text-base">Sync Companies</FormLabel>
                          <FormDescription>
                            Synchronize company/account data
                          </FormDescription>
                        </div>
                        <FormControl>
                          <Switch
                            checked={field.value}
                            onCheckedChange={field.onChange}
                          />
                        </FormControl>
                      </FormItem>
                    )}
                  />

                  <FormField
                    control={form.control}
                    name="syncDeals"
                    render={({ field }) => (
                      <FormItem className="flex flex-row items-center justify-between rounded-lg border p-4">
                        <div className="space-y-0.5">
                          <FormLabel className="text-base">Sync Deals</FormLabel>
                          <FormDescription>
                            Synchronize deals/opportunities data
                          </FormDescription>
                        </div>
                        <FormControl>
                          <Switch
                            checked={field.value}
                            onCheckedChange={field.onChange}
                          />
                        </FormControl>
                      </FormItem>
                    )}
                  />

                  <FormField
                    control={form.control}
                    name="syncActivities"
                    render={({ field }) => (
                      <FormItem className="flex flex-row items-center justify-between rounded-lg border p-4">
                        <div className="space-y-0.5">
                          <FormLabel className="text-base">Sync Activities</FormLabel>
                          <FormDescription>
                            Synchronize activities, notes, and tasks
                          </FormDescription>
                        </div>
                        <FormControl>
                          <Switch
                            checked={field.value}
                            onCheckedChange={field.onChange}
                          />
                        </FormControl>
                      </FormItem>
                    )}
                  />
                </div>
              </TabsContent>

              <TabsContent value="danger" className="mt-4">
                <div className="rounded-lg border border-destructive/50 p-4">
                  <div className="flex items-start gap-4">
                    <div className="p-2 bg-destructive/10 rounded-lg">
                      <Trash2 className="h-5 w-5 text-destructive" />
                    </div>
                    <div className="flex-1">
                      <h4 className="font-semibold text-destructive">Disconnect Integration</h4>
                      <p className="text-sm text-muted-foreground mt-1">
                        This will remove the connection to {integration.name}. Synced data will remain in Growlyt,
                        but no new data will be synchronized.
                      </p>
                      <AlertDialog>
                        <AlertDialogTrigger asChild>
                          <Button variant="destructive" className="mt-4">
                            Disconnect {integration.name}
                          </Button>
                        </AlertDialogTrigger>
                        <AlertDialogContent>
                          <AlertDialogHeader>
                            <AlertDialogTitle>Are you sure?</AlertDialogTitle>
                            <AlertDialogDescription>
                              This will disconnect {integration.name} from Growlyt. You can reconnect at any time,
                              but you may need to re-authenticate and reconfigure sync settings.
                            </AlertDialogDescription>
                          </AlertDialogHeader>
                          <AlertDialogFooter>
                            <AlertDialogCancel>Cancel</AlertDialogCancel>
                            <AlertDialogAction
                              onClick={handleDisconnect}
                              className="bg-destructive hover:bg-destructive/90"
                            >
                              {disconnectMutation.isPending ? (
                                <Loader2 className="h-4 w-4 animate-spin mr-2" />
                              ) : null}
                              Disconnect
                            </AlertDialogAction>
                          </AlertDialogFooter>
                        </AlertDialogContent>
                      </AlertDialog>
                    </div>
                  </div>
                </div>
              </TabsContent>

              <DialogFooter className="mt-6">
                <Button type="button" variant="outline" onClick={() => onOpenChange(false)}>
                  Cancel
                </Button>
                <Button type="submit" disabled={updateConfigMutation.isPending}>
                  {updateConfigMutation.isPending ? (
                    <Loader2 className="h-4 w-4 animate-spin mr-2" />
                  ) : null}
                  Save Changes
                </Button>
              </DialogFooter>
            </form>
          </Form>
        </Tabs>
      </DialogContent>
    </Dialog>
  );
}
