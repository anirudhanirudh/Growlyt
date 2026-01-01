'use client';

import { useState } from 'react';
import { motion } from 'framer-motion';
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
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Badge } from '@/components/ui/badge';
import { Switch } from '@/components/ui/switch';
import { Skeleton } from '@/components/ui/skeleton';
import { PageLayout } from '@/components/layouts/page-layout';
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
import { Input } from '@/components/ui/input';
import { Label } from '@/components/ui/label';
import { toast } from 'sonner';

// Mock data for sessions
const mockSessions = [
  {
    id: '1',
    device: 'Chrome on MacOS',
    location: 'San Francisco, CA',
    ip: '192.168.1.1',
    lastActive: '2024-12-31T10:30:00Z',
    isCurrent: true,
  },
  {
    id: '2',
    device: 'Safari on iPhone',
    location: 'San Francisco, CA',
    ip: '192.168.1.2',
    lastActive: '2024-12-30T15:45:00Z',
    isCurrent: false,
  },
  {
    id: '3',
    device: 'Firefox on Windows',
    location: 'New York, NY',
    ip: '10.0.0.5',
    lastActive: '2024-12-28T09:15:00Z',
    isCurrent: false,
  },
];

// Mock data for login history
const mockLoginHistory = [
  {
    id: '1',
    device: 'Chrome on MacOS',
    location: 'San Francisco, CA',
    ip: '192.168.1.1',
    timestamp: '2024-12-31T10:30:00Z',
    status: 'success',
  },
  {
    id: '2',
    device: 'Unknown Device',
    location: 'Moscow, Russia',
    ip: '45.67.89.10',
    timestamp: '2024-12-30T03:22:00Z',
    status: 'blocked',
  },
  {
    id: '3',
    device: 'Safari on iPhone',
    location: 'San Francisco, CA',
    ip: '192.168.1.2',
    timestamp: '2024-12-30T15:45:00Z',
    status: 'success',
  },
];

export default function SecurityPage() {
  const [isLoading, setIsLoading] = useState(false);
  const [twoFactorEnabled, setTwoFactorEnabled] = useState(false);
  const [showSetup2FA, setShowSetup2FA] = useState(false);
  const [showRevokeSession, setShowRevokeSession] = useState<string | null>(null);
  const [showRevokeAll, setShowRevokeAll] = useState(false);

  const sessions = mockSessions;
  const loginHistory = mockLoginHistory;

  const handleToggle2FA = () => {
    if (!twoFactorEnabled) {
      setShowSetup2FA(true);
    } else {
      // Disable 2FA
      setTwoFactorEnabled(false);
      toast.success('Two-factor authentication disabled');
    }
  };

  const handleSetup2FA = () => {
    setTwoFactorEnabled(true);
    setShowSetup2FA(false);
    toast.success('Two-factor authentication enabled');
  };

  const handleRevokeSession = (sessionId: string) => {
    toast.success('Session revoked successfully');
    setShowRevokeSession(null);
  };

  const handleRevokeAllSessions = () => {
    toast.success('All other sessions have been revoked');
    setShowRevokeAll(false);
  };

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

  if (isLoading) {
    return <SecuritySkeleton />;
  }

  return (
    <PageLayout
      title="Security Settings"
      description="Manage your account security and authentication"
    >
      <div className="space-y-6">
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
                  checked={twoFactorEnabled}
                  onCheckedChange={handleToggle2FA}
                />
              </div>
            </CardHeader>
            <CardContent>
              {twoFactorEnabled ? (
                <div className="flex items-center gap-2 text-sm text-green-600">
                  <CheckCircle2 className="h-4 w-4" />
                  <span>Two-factor authentication is enabled</span>
                </div>
              ) : (
                <div className="flex items-center gap-2 text-sm text-amber-600">
                  <AlertTriangle className="h-4 w-4" />
                  <span>Your account is not protected with two-factor authentication</span>
                </div>
              )}
            </CardContent>
          </Card>
        </motion.div>

        {/* Active Sessions */}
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
                    <Monitor className="h-5 w-5 text-blue-600 dark:text-blue-400" />
                  </div>
                  <div>
                    <CardTitle className="text-lg">Active Sessions</CardTitle>
                    <CardDescription>
                      Manage devices where you're currently logged in
                    </CardDescription>
                  </div>
                </div>
                <Button variant="outline" size="sm" onClick={() => setShowRevokeAll(true)}>
                  <LogOut className="h-4 w-4 mr-2" />
                  Sign out all
                </Button>
              </div>
            </CardHeader>
            <CardContent>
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
                          <p className="font-medium">{session.device}</p>
                          {session.isCurrent && (
                            <Badge variant="secondary" className="text-xs">
                              Current
                            </Badge>
                          )}
                        </div>
                        <div className="flex items-center gap-3 text-sm text-muted-foreground">
                          <span className="flex items-center gap-1">
                            <Globe className="h-3 w-3" />
                            {session.location}
                          </span>
                          <span className="flex items-center gap-1">
                            <Clock className="h-3 w-3" />
                            {formatRelativeTime(session.lastActive)}
                          </span>
                        </div>
                      </div>
                    </div>
                    {!session.isCurrent && (
                      <Button
                        variant="ghost"
                        size="sm"
                        className="text-destructive hover:text-destructive"
                        onClick={() => setShowRevokeSession(session.id)}
                      >
                        <LogOut className="h-4 w-4" />
                      </Button>
                    )}
                  </div>
                ))}
              </div>
            </CardContent>
          </Card>
        </motion.div>

        {/* Login History */}
        <motion.div
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.2 }}
        >
          <Card>
            <CardHeader>
              <div className="flex items-center gap-3">
                <div className="flex h-10 w-10 items-center justify-center rounded-lg bg-purple-100 dark:bg-purple-900/30">
                  <Key className="h-5 w-5 text-purple-600 dark:text-purple-400" />
                </div>
                <div>
                  <CardTitle className="text-lg">Login History</CardTitle>
                  <CardDescription>
                    Recent login attempts to your account
                  </CardDescription>
                </div>
              </div>
            </CardHeader>
            <CardContent>
              <div className="space-y-3">
                {loginHistory.map((login) => (
                  <div
                    key={login.id}
                    className="flex items-center justify-between p-3 border rounded-lg"
                  >
                    <div className="flex items-center gap-3">
                      {login.status === 'success' ? (
                        <CheckCircle2 className="h-5 w-5 text-green-500" />
                      ) : (
                        <AlertTriangle className="h-5 w-5 text-red-500" />
                      )}
                      <div>
                        <p className="text-sm font-medium">{login.device}</p>
                        <div className="flex items-center gap-2 text-xs text-muted-foreground">
                          <span>{login.location}</span>
                          <span>•</span>
                          <span>{login.ip}</span>
                        </div>
                      </div>
                    </div>
                    <div className="text-right">
                      <Badge
                        variant={login.status === 'success' ? 'outline' : 'destructive'}
                        className={login.status === 'success' ? 'text-green-600 border-green-300' : ''}
                      >
                        {login.status === 'success' ? 'Success' : 'Blocked'}
                      </Badge>
                      <p className="text-xs text-muted-foreground mt-1">
                        {formatDate(login.timestamp)}
                      </p>
                    </div>
                  </div>
                ))}
              </div>
            </CardContent>
          </Card>
        </motion.div>

        {/* Security Recommendations */}
        <motion.div
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.25 }}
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
                {!twoFactorEnabled && (
                  <div className="flex items-center justify-between p-3 bg-white dark:bg-gray-900 rounded-lg border">
                    <div className="flex items-center gap-3">
                      <Smartphone className="h-5 w-5 text-amber-600" />
                      <div>
                        <p className="text-sm font-medium">Enable two-factor authentication</p>
                        <p className="text-xs text-muted-foreground">
                          Protect your account with an additional security layer
                        </p>
                      </div>
                    </div>
                    <Button size="sm" onClick={() => setShowSetup2FA(true)}>
                      Enable
                    </Button>
                  </div>
                )}
                <div className="flex items-center justify-between p-3 bg-white dark:bg-gray-900 rounded-lg border">
                  <div className="flex items-center gap-3">
                    <Key className="h-5 w-5 text-amber-600" />
                    <div>
                      <p className="text-sm font-medium">Review connected applications</p>
                      <p className="text-xs text-muted-foreground">
                        Check which apps have access to your account
                      </p>
                    </div>
                  </div>
                  <Button size="sm" variant="outline">
                    Review
                  </Button>
                </div>
              </div>
            </CardContent>
          </Card>
        </motion.div>
      </div>

      {/* 2FA Setup Dialog */}
      <Dialog open={showSetup2FA} onOpenChange={setShowSetup2FA}>
        <DialogContent>
          <DialogHeader>
            <DialogTitle>Set up two-factor authentication</DialogTitle>
            <DialogDescription>
              Scan the QR code with your authenticator app to enable 2FA
            </DialogDescription>
          </DialogHeader>
          <div className="space-y-4 py-4">
            <div className="flex justify-center">
              <div className="w-48 h-48 bg-muted rounded-lg flex items-center justify-center">
                <span className="text-muted-foreground text-sm">QR Code Placeholder</span>
              </div>
            </div>
            <div className="space-y-2">
              <Label htmlFor="verifyCode">Verification Code</Label>
              <Input
                id="verifyCode"
                placeholder="Enter 6-digit code"
                maxLength={6}
              />
            </div>
          </div>
          <DialogFooter>
            <Button variant="outline" onClick={() => setShowSetup2FA(false)}>
              Cancel
            </Button>
            <Button onClick={handleSetup2FA}>
              Verify & Enable
            </Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>

      {/* Revoke Session Dialog */}
      <AlertDialog open={!!showRevokeSession} onOpenChange={() => setShowRevokeSession(null)}>
        <AlertDialogContent>
          <AlertDialogHeader>
            <AlertDialogTitle>Revoke Session</AlertDialogTitle>
            <AlertDialogDescription>
              Are you sure you want to sign out this device? They will need to sign in again to access your account.
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel>Cancel</AlertDialogCancel>
            <AlertDialogAction
              onClick={() => handleRevokeSession(showRevokeSession!)}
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
              This will sign out all devices except your current one. You'll stay logged in on this device.
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel>Cancel</AlertDialogCancel>
            <AlertDialogAction
              onClick={handleRevokeAllSessions}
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

function SecuritySkeleton() {
  return (
    <PageLayout
      title="Security Settings"
      description="Manage your account security and authentication"
    >
      <div className="space-y-6">
        <Skeleton className="h-32 w-full" />
        <Skeleton className="h-64 w-full" />
        <Skeleton className="h-48 w-full" />
      </div>
    </PageLayout>
  );
}
