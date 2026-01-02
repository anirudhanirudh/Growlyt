'use client';

import { useState } from 'react';
import { motion } from 'framer-motion';
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query';
import {
  Shield,
  Smartphone,
  Key,
  Monitor,
  Globe,
  Clock,
  AlertTriangle,
  CheckCircle2,
  LogOut,
  Trash2,
  Plus,
  RefreshCw,
  Eye,
  EyeOff,
  Settings,
  Lock,
  Users,
  Fingerprint,
  Link2,
  ExternalLink,
  Copy,
  Upload,
} from 'lucide-react';
import { useForm, Controller } from 'react-hook-form';
import { zodResolver } from '@hookform/resolvers/zod';
import { z } from 'zod';
import { toast } from 'sonner';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { Switch } from '@/components/ui/switch';
import { Skeleton } from '@/components/ui/skeleton';
import { PageLayout } from '@/components/layouts/page-layout';
import { Tabs, TabsContent, TabsList, TabsTrigger } from '@/components/ui/tabs';
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { Textarea } from '@/components/ui/textarea';
import { Separator } from '@/components/ui/separator';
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
  securityApi,
  ssoApi,
  type SecuritySettings,
  type SsoConfig,
  type Session,
} from '@/lib/api/enterprise';

const ssoConfigSchema = z.object({
  provider: z.string().min(1, 'Provider is required'),
  isEnabled: z.boolean(),
  isEnforced: z.boolean(),
  metadataUrl: z.string().url('Enter a valid URL').optional().or(z.literal('')),
  entityId: z.string().optional(),
  ssoUrl: z.string().url('Enter a valid URL').optional().or(z.literal('')),
  sloUrl: z.string().url('Enter a valid URL').optional().or(z.literal('')),
  autoProvisionUsers: z.boolean(),
  defaultRoleId: z.string().optional(),
  allowedDomains: z.string().optional(),
});

const securitySettingsSchema = z.object({
  mfaRequired: z.boolean(),
  passwordMinLength: z.number().min(8).max(128),
  passwordRequireUppercase: z.boolean(),
  passwordRequireLowercase: z.boolean(),
  passwordRequireNumber: z.boolean(),
  passwordRequireSpecial: z.boolean(),
  passwordExpiryDays: z.number().min(0).max(365).optional(),
  sessionTimeoutMinutes: z.number().min(5).max(1440),
  maxConcurrentSessions: z.number().min(1).max(10),
  loginAttemptLimit: z.number().min(3).max(10),
  loginLockoutMinutes: z.number().min(5).max(60),
});

type SsoConfigFormData = z.infer<typeof ssoConfigSchema>;
type SecuritySettingsFormData = z.infer<typeof securitySettingsSchema>;

export default function SecurityPage() {
  const queryClient = useQueryClient();
  const [activeTab, setActiveTab] = useState('overview');
  const [showSetup2FA, setShowSetup2FA] = useState(false);
  const [showRevokeSession, setShowRevokeSession] = useState<string | null>(null);
  const [showRevokeAll, setShowRevokeAll] = useState(false);
  const [showSsoDialog, setShowSsoDialog] = useState(false);

  // Fetch security settings
  const { data: securitySettings, isLoading: isSettingsLoading } = useQuery({
    queryKey: ['security-settings'],
    queryFn: () => securityApi.getSettings(),
  });

  // Fetch SSO config
  const { data: ssoConfig, isLoading: isSsoLoading } = useQuery({
    queryKey: ['sso-config'],
    queryFn: () => ssoApi.getConfig(),
  });

  // Fetch sessions
  const { data: sessionsData, isLoading: isSessionsLoading, refetch: refetchSessions } = useQuery({
    queryKey: ['security-sessions'],
    queryFn: () => securityApi.getSessions({ page: 0, size: 50 }),
  });

  // Update security settings mutation
  const updateSettingsMutation = useMutation({
    mutationFn: (data: Partial<SecuritySettingsFormData>) => securityApi.updateSettings(data),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['security-settings'] });
      toast.success('Security settings updated');
    },
    onError: () => {
      toast.error('Failed to update settings');
    },
  });

  // Update SSO config mutation
  const updateSsoMutation = useMutation({
    mutationFn: (data: SsoConfigFormData) =>
      ssoApi.updateConfig({
        provider: data.provider,
        isEnabled: data.isEnabled,
        isEnforced: data.isEnforced,
        metadataUrl: data.metadataUrl || undefined,
        entityId: data.entityId || undefined,
        ssoUrl: data.ssoUrl || undefined,
        sloUrl: data.sloUrl || undefined,
        autoProvisionUsers: data.autoProvisionUsers,
        defaultRoleId: data.defaultRoleId || undefined,
        allowedDomains: data.allowedDomains
          ? data.allowedDomains.split(',').map((d) => d.trim())
          : undefined,
      }),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['sso-config'] });
      toast.success('SSO configuration updated');
      setShowSsoDialog(false);
    },
    onError: () => {
      toast.error('Failed to update SSO configuration');
    },
  });

  // Test SSO mutation
  const testSsoMutation = useMutation({
    mutationFn: () => ssoApi.testConfig(),
    onSuccess: (data) => {
      if (data.success) {
        toast.success('SSO configuration is valid');
        if (data.testUrl) {
          window.open(data.testUrl, '_blank');
        }
      } else {
        toast.error('SSO test failed', {
          description: data.errors?.join(', '),
        });
      }
    },
    onError: () => {
      toast.error('Failed to test SSO configuration');
    },
  });

  // Terminate session mutation
  const terminateSessionMutation = useMutation({
    mutationFn: (sessionId: string) => securityApi.terminateSession(sessionId),
    onSuccess: () => {
      queryClient.invalidateQueries({ queryKey: ['security-sessions'] });
      toast.success('Session terminated');
      setShowRevokeSession(null);
    },
    onError: () => {
      toast.error('Failed to terminate session');
    },
  });

  // Terminate all sessions mutation
  const terminateAllMutation = useMutation({
    mutationFn: (userId: string) => securityApi.terminateAllSessions(userId),
    onSuccess: (data) => {
      queryClient.invalidateQueries({ queryKey: ['security-sessions'] });
      toast.success(`${data.terminatedCount} sessions terminated`);
      setShowRevokeAll(false);
    },
    onError: () => {
      toast.error('Failed to terminate sessions');
    },
  });

  const sessions = sessionsData?.content || [];
  const isLoading = isSettingsLoading || isSsoLoading;

  const formatDate = (dateString: string) => {
    return new Date(dateString).toLocaleString('en-US', {
      month: 'short',
      day: 'numeric',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
    });
  };

  const formatRelativeTime = (dateString: string) => {
    const date = new Date(dateString);
    const now = new Date();
    const diffMs = now.getTime() - date.getTime();
    const diffMins = Math.floor(diffMs / 60000);
    const diffHours = Math.floor(diffMs / 3600000);
    const diffDays = Math.floor(diffMs / 86400000);

    if (diffMins < 1) return 'Just now';
    if (diffMins < 60) return `${diffMins} minutes ago`;
    if (diffHours < 24) return `${diffHours} hours ago`;
    return `${diffDays} days ago`;
  };

  const copyToClipboard = (text: string, label: string) => {
    navigator.clipboard.writeText(text);
    toast.success(`${label} copied to clipboard`);
  };

  if (isLoading) {
    return <SecuritySkeleton />;
  }

  return (
    <PageLayout
      title="Security Settings"
      description="Manage your account security and authentication"
    >
      <Tabs value={activeTab} onValueChange={setActiveTab}>
        <TabsList className="mb-6">
          <TabsTrigger value="overview">Overview</TabsTrigger>
          <TabsTrigger value="sso">Single Sign-On</TabsTrigger>
          <TabsTrigger value="sessions">Sessions</TabsTrigger>
          <TabsTrigger value="policies">Policies</TabsTrigger>
        </TabsList>

        {/* Overview Tab */}
        <TabsContent value="overview" className="space-y-6">
          {/* Two-Factor Authentication */}
          <motion.div
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: 0.1 }}
          >
            <Card>
              <CardHeader>
                <div className="flex items-center justify-between">
                  <div className="flex items-center gap-3">
                    <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-primary/10">
                      <Smartphone className="h-5 w-5 text-primary" />
                    </div>
                    <div>
                      <CardTitle className="text-lg">Two-Factor Authentication</CardTitle>
                      <CardDescription>
                        Add an extra layer of security to your account
                      </CardDescription>
                    </div>
                  </div>
                  <Switch
                    checked={securitySettings?.mfaRequired || false}
                    onCheckedChange={(checked) =>
                      updateSettingsMutation.mutate({ mfaRequired: checked })
                    }
                    disabled={updateSettingsMutation.isPending}
                  />
                </div>
              </CardHeader>
              <CardContent>
                {securitySettings?.mfaRequired ? (
                  <div className="flex items-center gap-2 text-sm text-green-600">
                    <CheckCircle2 className="h-4 w-4" />
                    <span>Two-factor authentication is required for all users</span>
                  </div>
                ) : (
                  <div className="flex items-center gap-2 text-sm text-amber-600">
                    <AlertTriangle className="h-4 w-4" />
                    <span>Two-factor authentication is not enforced</span>
                  </div>
                )}
                {securitySettings?.mfaMethods && securitySettings.mfaMethods.length > 0 && (
                  <div className="mt-3 flex flex-wrap gap-2">
                    {securitySettings.mfaMethods.map((method) => (
                      <Badge key={method} variant="outline">
                        {method}
                      </Badge>
                    ))}
                  </div>
                )}
              </CardContent>
            </Card>
          </motion.div>

          {/* SSO Status */}
          <motion.div
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: 0.15 }}
          >
            <Card>
              <CardHeader>
                <div className="flex items-center justify-between">
                  <div className="flex items-center gap-3">
                    <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-blue-100 dark:bg-blue-900/30">
                      <Key className="h-5 w-5 text-blue-600 dark:text-blue-400" />
                    </div>
                    <div>
                      <CardTitle className="text-lg">Single Sign-On (SSO)</CardTitle>
                      <CardDescription>
                        Enterprise authentication with your identity provider
                      </CardDescription>
                    </div>
                  </div>
                  <Button variant="outline" onClick={() => setActiveTab('sso')}>
                    Configure
                  </Button>
                </div>
              </CardHeader>
              <CardContent>
                {ssoConfig?.isEnabled ? (
                  <div className="space-y-2">
                    <div className="flex items-center gap-2 text-sm text-green-600">
                      <CheckCircle2 className="h-4 w-4" />
                      <span>SSO is enabled via {ssoConfig.provider}</span>
                    </div>
                    {ssoConfig.isEnforced && (
                      <div className="flex items-center gap-2 text-sm text-muted-foreground">
                        <Lock className="h-4 w-4" />
                        <span>SSO login is enforced for all users</span>
                      </div>
                    )}
                  </div>
                ) : (
                  <div className="flex items-center gap-2 text-sm text-muted-foreground">
                    <AlertTriangle className="h-4 w-4" />
                    <span>SSO is not configured</span>
                  </div>
                )}
              </CardContent>
            </Card>
          </motion.div>

          {/* Security Recommendations */}
          <motion.div
            initial={{ opacity: 0, y: 10 }}
            animate={{ opacity: 1, y: 0 }}
            transition={{ delay: 0.2 }}
          >
            <Card className="border-amber-200 bg-amber-50 dark:border-amber-900 dark:bg-amber-950/20">
              <CardHeader>
                <div className="flex items-center gap-3">
                  <Shield className="h-5 w-5 text-amber-600" />
                  <CardTitle className="text-lg text-amber-800 dark:text-amber-200">
                    Security Recommendations
                  </CardTitle>
                </div>
              </CardHeader>
              <CardContent>
                <div className="space-y-3">
                  {!securitySettings?.mfaRequired && (
                    <div className="flex items-center justify-between p-3 bg-white dark:bg-gray-900 rounded-lg border">
                      <div className="flex items-center gap-3">
                        <Smartphone className="h-5 w-5 text-amber-600" />
                        <div>
                          <p className="text-sm font-medium">Enforce two-factor authentication</p>
                          <p className="text-xs text-muted-foreground">
                            Require all users to set up 2FA
                          </p>
                        </div>
                      </div>
                      <Button
                        size="sm"
                        onClick={() =>
                          updateSettingsMutation.mutate({ mfaRequired: true })
                        }
                      >
                        Enable
                      </Button>
                    </div>
                  )}
                  {!ssoConfig?.isEnabled && (
                    <div className="flex items-center justify-between p-3 bg-white dark:bg-gray-900 rounded-lg border">
                      <div className="flex items-center gap-3">
                        <Key className="h-5 w-5 text-amber-600" />
                        <div>
                          <p className="text-sm font-medium">Configure Single Sign-On</p>
                          <p className="text-xs text-muted-foreground">
                            Connect your identity provider for centralized auth
                          </p>
                        </div>
                      </div>
                      <Button size="sm" variant="outline" onClick={() => setActiveTab('sso')}>
                        Setup
                      </Button>
                    </div>
                  )}
                </div>
              </CardContent>
            </Card>
          </motion.div>
        </TabsContent>

        {/* SSO Tab */}
        <TabsContent value="sso" className="space-y-6">
          {/* SSO Configuration Card */}
          <Card>
            <CardHeader>
              <div className="flex items-center justify-between">
                <div>
                  <CardTitle>SSO Configuration</CardTitle>
                  <CardDescription>
                    Configure SAML or OIDC authentication for your organization
                  </CardDescription>
                </div>
                <div className="flex items-center gap-2">
                  {ssoConfig?.isEnabled && (
                    <Button
                      variant="outline"
                      size="sm"
                      onClick={() => testSsoMutation.mutate()}
                      disabled={testSsoMutation.isPending}
                    >
                      <RefreshCw className={`h-4 w-4 mr-2 ${testSsoMutation.isPending ? 'animate-spin' : ''}`} />
                      Test Connection
                    </Button>
                  )}
                  <Button onClick={() => setShowSsoDialog(true)}>
                    {ssoConfig?.isEnabled ? 'Edit Configuration' : 'Configure SSO'}
                  </Button>
                </div>
              </div>
            </CardHeader>
            <CardContent>
              {ssoConfig?.isEnabled ? (
                <div className="space-y-4">
                  <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
                    <div className="p-4 border rounded-lg">
                      <Label className="text-muted-foreground">Provider</Label>
                      <p className="font-medium mt-1">{ssoConfig.provider}</p>
                    </div>
                    <div className="p-4 border rounded-lg">
                      <Label className="text-muted-foreground">Status</Label>
                      <div className="flex items-center gap-2 mt-1">
                        <Badge variant={ssoConfig.status === 'ACTIVE' ? 'default' : 'secondary'}>
                          {ssoConfig.status}
                        </Badge>
                        {ssoConfig.isEnforced && (
                          <Badge variant="outline">Enforced</Badge>
                        )}
                      </div>
                    </div>
                  </div>

                  <Separator />

                  <div>
                    <h4 className="font-medium mb-3">Service Provider Details</h4>
                    <p className="text-sm text-muted-foreground mb-4">
                      Use these values to configure your identity provider
                    </p>
                    <div className="space-y-3">
                      <div className="flex items-center justify-between p-3 bg-muted rounded-lg">
                        <div>
                          <Label className="text-xs text-muted-foreground">SP Entity ID</Label>
                          <p className="text-sm font-mono">{ssoConfig.spEntityId}</p>
                        </div>
                        <Button
                          variant="ghost"
                          size="sm"
                          onClick={() => copyToClipboard(ssoConfig.spEntityId, 'Entity ID')}
                        >
                          <Copy className="h-4 w-4" />
                        </Button>
                      </div>
                      <div className="flex items-center justify-between p-3 bg-muted rounded-lg">
                        <div>
                          <Label className="text-xs text-muted-foreground">ACS URL</Label>
                          <p className="text-sm font-mono truncate max-w-md">{ssoConfig.acsUrl}</p>
                        </div>
                        <Button
                          variant="ghost"
                          size="sm"
                          onClick={() => copyToClipboard(ssoConfig.acsUrl, 'ACS URL')}
                        >
                          <Copy className="h-4 w-4" />
                        </Button>
                      </div>
                      {ssoConfig.spMetadataUrl && (
                        <div className="flex items-center justify-between p-3 bg-muted rounded-lg">
                          <div>
                            <Label className="text-xs text-muted-foreground">SP Metadata URL</Label>
                            <p className="text-sm font-mono truncate max-w-md">
                              {ssoConfig.spMetadataUrl}
                            </p>
                          </div>
                          <div className="flex items-center gap-1">
                            <Button
                              variant="ghost"
                              size="sm"
                              onClick={() =>
                                copyToClipboard(ssoConfig.spMetadataUrl!, 'Metadata URL')
                              }
                            >
                              <Copy className="h-4 w-4" />
                            </Button>
                            <Button
                              variant="ghost"
                              size="sm"
                              onClick={() => window.open(ssoConfig.spMetadataUrl, '_blank')}
                            >
                              <ExternalLink className="h-4 w-4" />
                            </Button>
                          </div>
                        </div>
                      )}
                    </div>
                  </div>
                </div>
              ) : (
                <div className="text-center py-8">
                  <Key className="h-12 w-12 mx-auto text-muted-foreground/50 mb-4" />
                  <h3 className="text-lg font-medium mb-2">SSO Not Configured</h3>
                  <p className="text-sm text-muted-foreground mb-4 max-w-md mx-auto">
                    Enable Single Sign-On to allow users to authenticate using your organization&apos;s
                    identity provider (Okta, Azure AD, Google Workspace, etc.)
                  </p>
                  <Button onClick={() => setShowSsoDialog(true)}>
                    <Plus className="h-4 w-4 mr-2" />
                    Configure SSO
                  </Button>
                </div>
              )}
            </CardContent>
          </Card>
        </TabsContent>

        {/* Sessions Tab */}
        <TabsContent value="sessions" className="space-y-6">
          <Card>
            <CardHeader>
              <div className="flex items-center justify-between">
                <div className="flex items-center gap-3">
                  <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-blue-100 dark:bg-blue-900/30">
                    <Monitor className="h-5 w-5 text-blue-600 dark:text-blue-400" />
                  </div>
                  <div>
                    <CardTitle className="text-lg">Active Sessions</CardTitle>
                    <CardDescription>
                      Manage devices where you&apos;re currently logged in
                    </CardDescription>
                  </div>
                </div>
                <div className="flex items-center gap-2">
                  <Button variant="outline" size="sm" onClick={() => refetchSessions()}>
                    <RefreshCw className="h-4 w-4 mr-2" />
                    Refresh
                  </Button>
                  <Button
                    variant="outline"
                    size="sm"
                    onClick={() => setShowRevokeAll(true)}
                    disabled={sessions.filter((s) => !s.isCurrent).length === 0}
                  >
                    <LogOut className="h-4 w-4 mr-2" />
                    Sign out all
                  </Button>
                </div>
              </div>
            </CardHeader>
            <CardContent>
              {isSessionsLoading ? (
                <div className="space-y-4">
                  {[1, 2, 3].map((i) => (
                    <Skeleton key={i} className="h-20 w-full" />
                  ))}
                </div>
              ) : sessions.length > 0 ? (
                <div className="space-y-4">
                  {sessions.map((session) => (
                    <div
                      key={session.id}
                      className="flex items-center justify-between p-4 border rounded-lg"
                    >
                      <div className="flex items-center gap-4">
                        <div className="flex h-10 w-10 items-center justify-center rounded-full bg-muted">
                          <Monitor className="h-5 w-5 text-muted-foreground" />
                        </div>
                        <div>
                          <div className="flex items-center gap-2">
                            <p className="font-medium">
                              {session.browser} on {session.os}
                            </p>
                            {session.isCurrent && (
                              <Badge variant="secondary" className="text-xs">
                                Current
                              </Badge>
                            )}
                          </div>
                          <div className="flex items-center gap-3 text-sm text-muted-foreground">
                            <span className="flex items-center gap-1">
                              <Globe className="h-3 w-3" />
                              {session.ipAddress}
                            </span>
                            <span className="flex items-center gap-1">
                              <Clock className="h-3 w-3" />
                              {formatRelativeTime(session.startedAt)}
                            </span>
                          </div>
                        </div>
                      </div>
                      {!session.isCurrent && (
                        <Button
                          variant="ghost"
                          size="sm"
                          className="text-destructive hover:text-destructive"
                          onClick={() => setShowRevokeSession(session.sessionId)}
                        >
                          <LogOut className="h-4 w-4" />
                        </Button>
                      )}
                    </div>
                  ))}
                </div>
              ) : (
                <p className="text-center text-muted-foreground py-8">
                  No active sessions found
                </p>
              )}
            </CardContent>
          </Card>
        </TabsContent>

        {/* Policies Tab */}
        <TabsContent value="policies" className="space-y-6">
          <SecurityPoliciesForm
            settings={securitySettings}
            onSubmit={(data) => updateSettingsMutation.mutate(data)}
            isLoading={updateSettingsMutation.isPending}
          />
        </TabsContent>
      </Tabs>

      {/* SSO Configuration Dialog */}
      <Dialog open={showSsoDialog} onOpenChange={setShowSsoDialog}>
        <DialogContent className="max-w-2xl max-h-[90vh] overflow-y-auto">
          <DialogHeader>
            <DialogTitle>Configure Single Sign-On</DialogTitle>
            <DialogDescription>
              Set up SAML or OIDC authentication for your organization
            </DialogDescription>
          </DialogHeader>
          <SsoConfigForm
            initialData={ssoConfig || undefined}
            onSubmit={(data) => updateSsoMutation.mutate(data)}
            isLoading={updateSsoMutation.isPending}
            onCancel={() => setShowSsoDialog(false)}
          />
        </DialogContent>
      </Dialog>

      {/* Revoke Session Dialog */}
      <AlertDialog open={!!showRevokeSession} onOpenChange={() => setShowRevokeSession(null)}>
        <AlertDialogContent>
          <AlertDialogHeader>
            <AlertDialogTitle>Revoke Session</AlertDialogTitle>
            <AlertDialogDescription>
              Are you sure you want to sign out this device? They will need to sign in again to
              access your account.
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel>Cancel</AlertDialogCancel>
            <AlertDialogAction
              onClick={() =>
                showRevokeSession && terminateSessionMutation.mutate(showRevokeSession)
              }
              className="bg-destructive text-destructive-foreground hover:bg-destructive/90"
            >
              Revoke Session
            </AlertDialogAction>
          </AlertDialogFooter>
        </AlertDialogContent>
      </AlertDialog>

      {/* Revoke All Sessions Dialog */}
      <AlertDialog open={showRevokeAll} onOpenChange={setShowRevokeAll}>
        <AlertDialogContent>
          <AlertDialogHeader>
            <AlertDialogTitle>Sign out all other sessions</AlertDialogTitle>
            <AlertDialogDescription>
              This will sign out all devices except your current one. You&apos;ll stay logged in on
              this device.
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel>Cancel</AlertDialogCancel>
            <AlertDialogAction
              onClick={() => terminateAllMutation.mutate('current-user')}
              className="bg-destructive text-destructive-foreground hover:bg-destructive/90"
            >
              Sign out all
            </AlertDialogAction>
          </AlertDialogFooter>
        </AlertDialogContent>
      </AlertDialog>
    </PageLayout>
  );
}

function SsoConfigForm({
  initialData,
  onSubmit,
  isLoading,
  onCancel,
}: {
  initialData?: SsoConfig;
  onSubmit: (data: SsoConfigFormData) => void;
  isLoading: boolean;
  onCancel: () => void;
}) {
  const {
    register,
    handleSubmit,
    control,
    watch,
    formState: { errors },
  } = useForm<SsoConfigFormData>({
    resolver: zodResolver(ssoConfigSchema),
    defaultValues: {
      provider: initialData?.provider || 'SAML',
      isEnabled: initialData?.isEnabled || false,
      isEnforced: initialData?.isEnforced || false,
      metadataUrl: initialData?.metadataUrl || '',
      entityId: initialData?.entityId || '',
      ssoUrl: initialData?.ssoUrl || '',
      sloUrl: initialData?.sloUrl || '',
      autoProvisionUsers: initialData?.autoProvisionUsers || false,
      defaultRoleId: initialData?.defaultRoleId || '',
      allowedDomains: initialData?.allowedDomains?.join(', ') || '',
    },
  });

  const provider = watch('provider');

  return (
    <form onSubmit={handleSubmit(onSubmit)} className="space-y-6">
      {/* Provider Selection */}
      <div className="space-y-2">
        <Label>Identity Provider Type</Label>
        <Controller
          name="provider"
          control={control}
          render={({ field }) => (
            <Select value={field.value} onValueChange={field.onChange}>
              <SelectTrigger>
                <SelectValue placeholder="Select provider type" />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="SAML">SAML 2.0</SelectItem>
                <SelectItem value="OIDC">OpenID Connect (OIDC)</SelectItem>
                <SelectItem value="OKTA">Okta</SelectItem>
                <SelectItem value="AZURE_AD">Azure Active Directory</SelectItem>
                <SelectItem value="GOOGLE">Google Workspace</SelectItem>
              </SelectContent>
            </Select>
          )}
        />
      </div>

      {/* Status Toggles */}
      <div className="space-y-4">
        <div className="flex items-center justify-between p-4 border rounded-lg">
          <div>
            <p className="font-medium">Enable SSO</p>
            <p className="text-sm text-muted-foreground">Allow users to sign in with SSO</p>
          </div>
          <Controller
            name="isEnabled"
            control={control}
            render={({ field }) => (
              <Switch checked={field.value} onCheckedChange={field.onChange} />
            )}
          />
        </div>

        <div className="flex items-center justify-between p-4 border rounded-lg">
          <div>
            <p className="font-medium">Enforce SSO</p>
            <p className="text-sm text-muted-foreground">
              Require all users to sign in via SSO (disable password login)
            </p>
          </div>
          <Controller
            name="isEnforced"
            control={control}
            render={({ field }) => (
              <Switch checked={field.value} onCheckedChange={field.onChange} />
            )}
          />
        </div>
      </div>

      <Separator />

      {/* IdP Configuration */}
      <div className="space-y-4">
        <h4 className="font-medium">Identity Provider Configuration</h4>

        <div className="space-y-2">
          <Label htmlFor="metadataUrl">Metadata URL</Label>
          <Input
            id="metadataUrl"
            placeholder="https://idp.example.com/metadata.xml"
            error={!!errors.metadataUrl}
            {...register('metadataUrl')}
          />
          <p className="text-xs text-muted-foreground">
            URL to your IdP&apos;s metadata XML (recommended for automatic configuration)
          </p>
          {errors.metadataUrl && (
            <p className="text-xs text-destructive">{errors.metadataUrl.message}</p>
          )}
        </div>

        <div className="text-center text-sm text-muted-foreground">or configure manually</div>

        <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
          <div className="space-y-2">
            <Label htmlFor="entityId">Entity ID / Issuer</Label>
            <Input
              id="entityId"
              placeholder="https://idp.example.com"
              {...register('entityId')}
            />
          </div>
          <div className="space-y-2">
            <Label htmlFor="ssoUrl">SSO URL</Label>
            <Input
              id="ssoUrl"
              placeholder="https://idp.example.com/sso"
              error={!!errors.ssoUrl}
              {...register('ssoUrl')}
            />
            {errors.ssoUrl && (
              <p className="text-xs text-destructive">{errors.ssoUrl.message}</p>
            )}
          </div>
        </div>

        <div className="space-y-2">
          <Label htmlFor="sloUrl">Single Logout URL (optional)</Label>
          <Input
            id="sloUrl"
            placeholder="https://idp.example.com/logout"
            error={!!errors.sloUrl}
            {...register('sloUrl')}
          />
          {errors.sloUrl && (
            <p className="text-xs text-destructive">{errors.sloUrl.message}</p>
          )}
        </div>
      </div>

      <Separator />

      {/* User Provisioning */}
      <div className="space-y-4">
        <h4 className="font-medium">User Provisioning</h4>

        <div className="flex items-center justify-between p-4 border rounded-lg">
          <div>
            <p className="font-medium">Auto-provision users</p>
            <p className="text-sm text-muted-foreground">
              Automatically create accounts for new SSO users
            </p>
          </div>
          <Controller
            name="autoProvisionUsers"
            control={control}
            render={({ field }) => (
              <Switch checked={field.value} onCheckedChange={field.onChange} />
            )}
          />
        </div>

        <div className="space-y-2">
          <Label htmlFor="allowedDomains">Allowed Email Domains</Label>
          <Input
            id="allowedDomains"
            placeholder="example.com, company.org"
            {...register('allowedDomains')}
          />
          <p className="text-xs text-muted-foreground">
            Comma-separated list of allowed email domains
          </p>
        </div>
      </div>

      <DialogFooter>
        <Button type="button" variant="outline" onClick={onCancel}>
          Cancel
        </Button>
        <Button type="submit" loading={isLoading}>
          {initialData?.isEnabled ? 'Save Changes' : 'Configure SSO'}
        </Button>
      </DialogFooter>
    </form>
  );
}

function SecurityPoliciesForm({
  settings,
  onSubmit,
  isLoading,
}: {
  settings?: SecuritySettings;
  onSubmit: (data: Partial<SecuritySettingsFormData>) => void;
  isLoading: boolean;
}) {
  const {
    register,
    handleSubmit,
    control,
    formState: { errors, isDirty },
  } = useForm<SecuritySettingsFormData>({
    resolver: zodResolver(securitySettingsSchema),
    defaultValues: {
      mfaRequired: settings?.mfaRequired || false,
      passwordMinLength: settings?.passwordMinLength || 8,
      passwordRequireUppercase: settings?.passwordRequireUppercase || true,
      passwordRequireLowercase: settings?.passwordRequireLowercase || true,
      passwordRequireNumber: settings?.passwordRequireNumber || true,
      passwordRequireSpecial: settings?.passwordRequireSpecial || false,
      passwordExpiryDays: settings?.passwordExpiryDays || 0,
      sessionTimeoutMinutes: settings?.sessionTimeoutMinutes || 60,
      maxConcurrentSessions: settings?.maxConcurrentSessions || 5,
      loginAttemptLimit: settings?.loginAttemptLimit || 5,
      loginLockoutMinutes: settings?.loginLockoutMinutes || 15,
    },
  });

  return (
    <form onSubmit={handleSubmit(onSubmit)} className="space-y-6">
      {/* Password Policy */}
      <Card>
        <CardHeader>
          <CardTitle className="flex items-center gap-2">
            <Lock className="h-5 w-5" />
            Password Policy
          </CardTitle>
          <CardDescription>Configure password requirements for your organization</CardDescription>
        </CardHeader>
        <CardContent className="space-y-4">
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div className="space-y-2">
              <Label htmlFor="passwordMinLength">Minimum Length</Label>
              <Input
                id="passwordMinLength"
                type="number"
                min={8}
                max={128}
                {...register('passwordMinLength', { valueAsNumber: true })}
              />
            </div>
            <div className="space-y-2">
              <Label htmlFor="passwordExpiryDays">Password Expiry (days)</Label>
              <Input
                id="passwordExpiryDays"
                type="number"
                min={0}
                max={365}
                placeholder="0 = never"
                {...register('passwordExpiryDays', { valueAsNumber: true })}
              />
            </div>
          </div>

          <div className="grid grid-cols-2 gap-4">
            <div className="flex items-center justify-between p-3 border rounded-lg">
              <Label>Require uppercase</Label>
              <Controller
                name="passwordRequireUppercase"
                control={control}
                render={({ field }) => (
                  <Switch checked={field.value} onCheckedChange={field.onChange} />
                )}
              />
            </div>
            <div className="flex items-center justify-between p-3 border rounded-lg">
              <Label>Require lowercase</Label>
              <Controller
                name="passwordRequireLowercase"
                control={control}
                render={({ field }) => (
                  <Switch checked={field.value} onCheckedChange={field.onChange} />
                )}
              />
            </div>
            <div className="flex items-center justify-between p-3 border rounded-lg">
              <Label>Require number</Label>
              <Controller
                name="passwordRequireNumber"
                control={control}
                render={({ field }) => (
                  <Switch checked={field.value} onCheckedChange={field.onChange} />
                )}
              />
            </div>
            <div className="flex items-center justify-between p-3 border rounded-lg">
              <Label>Require special character</Label>
              <Controller
                name="passwordRequireSpecial"
                control={control}
                render={({ field }) => (
                  <Switch checked={field.value} onCheckedChange={field.onChange} />
                )}
              />
            </div>
          </div>
        </CardContent>
      </Card>

      {/* Session Policy */}
      <Card>
        <CardHeader>
          <CardTitle className="flex items-center gap-2">
            <Clock className="h-5 w-5" />
            Session Policy
          </CardTitle>
          <CardDescription>Configure session timeout and limits</CardDescription>
        </CardHeader>
        <CardContent className="space-y-4">
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div className="space-y-2">
              <Label htmlFor="sessionTimeoutMinutes">Session Timeout (minutes)</Label>
              <Input
                id="sessionTimeoutMinutes"
                type="number"
                min={5}
                max={1440}
                {...register('sessionTimeoutMinutes', { valueAsNumber: true })}
              />
            </div>
            <div className="space-y-2">
              <Label htmlFor="maxConcurrentSessions">Max Concurrent Sessions</Label>
              <Input
                id="maxConcurrentSessions"
                type="number"
                min={1}
                max={10}
                {...register('maxConcurrentSessions', { valueAsNumber: true })}
              />
            </div>
          </div>
        </CardContent>
      </Card>

      {/* Login Security */}
      <Card>
        <CardHeader>
          <CardTitle className="flex items-center gap-2">
            <Shield className="h-5 w-5" />
            Login Security
          </CardTitle>
          <CardDescription>Configure login attempt limits and lockout</CardDescription>
        </CardHeader>
        <CardContent className="space-y-4">
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div className="space-y-2">
              <Label htmlFor="loginAttemptLimit">Failed Login Attempts Before Lockout</Label>
              <Input
                id="loginAttemptLimit"
                type="number"
                min={3}
                max={10}
                {...register('loginAttemptLimit', { valueAsNumber: true })}
              />
            </div>
            <div className="space-y-2">
              <Label htmlFor="loginLockoutMinutes">Lockout Duration (minutes)</Label>
              <Input
                id="loginLockoutMinutes"
                type="number"
                min={5}
                max={60}
                {...register('loginLockoutMinutes', { valueAsNumber: true })}
              />
            </div>
          </div>
        </CardContent>
      </Card>

      {/* Save Button */}
      <div className="flex justify-end">
        <Button type="submit" loading={isLoading} disabled={!isDirty}>
          Save Security Policies
        </Button>
      </div>
    </form>
  );
}

function SecuritySkeleton() {
  return (
    <PageLayout
      title="Security Settings"
      description="Manage your account security and authentication"
    >
      <div className="space-y-6">
        <Skeleton className="h-10 w-64" />
        <Skeleton className="h-32 w-full" />
        <Skeleton className="h-32 w-full" />
        <Skeleton className="h-48 w-full" />
      </div>
    </PageLayout>
  );
}
