'use client';

import { useState } from 'react';
import { motion, AnimatePresence } from 'framer-motion';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { Skeleton } from '@/components/ui/skeleton';
import { Badge } from '@/components/ui/badge';
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogHeader,
  DialogTitle,
  DialogTrigger,
} from '@/components/ui/dialog';
import {
  DropdownMenu,
  DropdownMenuContent,
  DropdownMenuItem,
  DropdownMenuSeparator,
  DropdownMenuTrigger,
} from '@/components/ui/dropdown-menu';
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
  Users,
  PlusCircle,
  CheckCircle2,
  AlertCircle,
  Clock,
  MoreVertical,
  RefreshCw,
  Trash2,
  ExternalLink,
  Linkedin,
  Twitter,
  Facebook,
  Instagram,
  TrendingUp,
  AlertTriangle,
} from 'lucide-react';
import {
  useSocialAccounts,
  useSocialAccountsSummary,
  useAccountHealth,
  useInitiateOAuth,
  useRefreshToken,
  useDisconnectAccount,
} from '@/hooks/useDistribution';
import { formatNumber, cn } from '@/lib/utils';
import type { SocialAccount, SocialPlatform } from '@/types/distribution';

const platformConfig: Record<SocialPlatform, {
  icon: React.ComponentType<{ className?: string }>;
  color: string;
  bgColor: string;
  label: string;
  description: string;
}> = {
  linkedin: {
    icon: Linkedin,
    color: 'text-[#0A66C2]',
    bgColor: 'bg-[#0A66C2]',
    label: 'LinkedIn',
    description: 'Professional networking platform',
  },
  twitter: {
    icon: Twitter,
    color: 'text-[#1DA1F2]',
    bgColor: 'bg-[#1DA1F2]',
    label: 'Twitter / X',
    description: 'Real-time social updates',
  },
  facebook: {
    icon: Facebook,
    color: 'text-[#1877F2]',
    bgColor: 'bg-[#1877F2]',
    label: 'Facebook',
    description: 'Connect with your audience',
  },
  instagram: {
    icon: Instagram,
    color: 'text-[#E4405F]',
    bgColor: 'bg-gradient-to-br from-[#F58529] via-[#DD2A7B] to-[#8134AF]',
    label: 'Instagram',
    description: 'Visual content sharing',
  },
};

function AccountCard({
  account,
  onRefreshToken,
  onDisconnect,
}: {
  account: SocialAccount;
  onRefreshToken: () => void;
  onDisconnect: () => void;
}) {
  const [showDisconnectDialog, setShowDisconnectDialog] = useState(false);
  const config = platformConfig[account.platform];
  const Icon = config?.icon || Users;

  const isTokenExpiringSoon = account.tokenExpiresAt &&
    new Date(account.tokenExpiresAt).getTime() - Date.now() < 7 * 24 * 60 * 60 * 1000;

  const isTokenExpired = account.tokenExpiresAt &&
    new Date(account.tokenExpiresAt) < new Date();

  const getStatusBadge = () => {
    if (isTokenExpired || account.status === 'expired') {
      return (
        <Badge variant="destructive" className="gap-1">
          <AlertCircle className="h-3 w-3" />
          Expired
        </Badge>
      );
    }
    if (account.status === 'error' || account.status === 'revoked') {
      return (
        <Badge variant="destructive" className="gap-1">
          <AlertCircle className="h-3 w-3" />
          Error
        </Badge>
      );
    }
    if (isTokenExpiringSoon) {
      return (
        <Badge variant="outline" className="gap-1 border-amber-500 text-amber-600 bg-amber-50">
          <AlertTriangle className="h-3 w-3" />
          Expiring Soon
        </Badge>
      );
    }
    if (account.isActive) {
      return (
        <Badge variant="outline" className="gap-1 border-emerald-500 text-emerald-700 bg-emerald-50">
          <CheckCircle2 className="h-3 w-3" />
          Active
        </Badge>
      );
    }
    return (
      <Badge variant="secondary">Inactive</Badge>
    );
  };

  return (
    <>
      <motion.div
        initial={{ opacity: 0, scale: 0.95 }}
        animate={{ opacity: 1, scale: 1 }}
        exit={{ opacity: 0, scale: 0.95 }}
      >
        <Card className="hover:shadow-md transition-shadow">
          <CardContent className="p-4">
            <div className="flex items-start justify-between gap-4">
              <div className="flex items-start gap-4">
                <div className={cn(
                  'flex h-12 w-12 items-center justify-center rounded-xl text-white flex-shrink-0',
                  config?.bgColor || 'bg-gray-500'
                )}>
                  <Icon className="h-6 w-6" />
                </div>
                <div className="flex-1 min-w-0">
                  <div className="flex items-center gap-2">
                    <h3 className="font-semibold truncate">{account.accountName}</h3>
                    {getStatusBadge()}
                  </div>
                  {account.accountHandle && (
                    <p className="text-sm text-muted-foreground">@{account.accountHandle}</p>
                  )}
                  <div className="flex items-center gap-4 mt-2 text-sm text-muted-foreground">
                    <div className="flex items-center gap-1">
                      <Users className="h-3.5 w-3.5" />
                      <span>{formatNumber(account.followerCount)} followers</span>
                    </div>
                    <div className="flex items-center gap-1">
                      <TrendingUp className="h-3.5 w-3.5" />
                      <span>{((account.avgEngagementRate || 0) * 100).toFixed(1)}% engagement</span>
                    </div>
                  </div>
                  {account.lastSyncAt && (
                    <p className="text-xs text-muted-foreground mt-1">
                      <Clock className="inline h-3 w-3 mr-1" />
                      Last synced: {new Date(account.lastSyncAt).toLocaleDateString()}
                    </p>
                  )}
                </div>
              </div>
              <DropdownMenu>
                <DropdownMenuTrigger asChild>
                  <Button variant="ghost" size="icon" className="h-8 w-8 flex-shrink-0">
                    <MoreVertical className="h-4 w-4" />
                  </Button>
                </DropdownMenuTrigger>
                <DropdownMenuContent align="end">
                  <DropdownMenuItem onClick={onRefreshToken}>
                    <RefreshCw className="mr-2 h-4 w-4" />
                    Refresh Token
                  </DropdownMenuItem>
                  <DropdownMenuItem>
                    <ExternalLink className="mr-2 h-4 w-4" />
                    View Profile
                  </DropdownMenuItem>
                  <DropdownMenuSeparator />
                  <DropdownMenuItem
                    className="text-destructive focus:text-destructive"
                    onClick={() => setShowDisconnectDialog(true)}
                  >
                    <Trash2 className="mr-2 h-4 w-4" />
                    Disconnect
                  </DropdownMenuItem>
                </DropdownMenuContent>
              </DropdownMenu>
            </div>
          </CardContent>
        </Card>
      </motion.div>

      <AlertDialog open={showDisconnectDialog} onOpenChange={setShowDisconnectDialog}>
        <AlertDialogContent>
          <AlertDialogHeader>
            <AlertDialogTitle>Disconnect Account</AlertDialogTitle>
            <AlertDialogDescription>
              Are you sure you want to disconnect {account.accountName}? This will remove access
              to post and view analytics for this account.
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel>Cancel</AlertDialogCancel>
            <AlertDialogAction
              className="bg-destructive hover:bg-destructive/90"
              onClick={onDisconnect}
            >
              Disconnect
            </AlertDialogAction>
          </AlertDialogFooter>
        </AlertDialogContent>
      </AlertDialog>
    </>
  );
}

function ConnectPlatformCard({
  platform,
  onConnect,
  isLoading,
}: {
  platform: SocialPlatform;
  onConnect: () => void;
  isLoading: boolean;
}) {
  const config = platformConfig[platform];
  const Icon = config?.icon || Users;

  return (
    <motion.div
      initial={{ opacity: 0, y: 10 }}
      animate={{ opacity: 1, y: 0 }}
    >
      <Card className="border-dashed hover:border-primary/50 transition-colors">
        <CardContent className="p-4">
          <div className="flex items-center justify-between gap-4">
            <div className="flex items-center gap-4">
              <div className={cn(
                'flex h-12 w-12 items-center justify-center rounded-xl text-white',
                config?.bgColor || 'bg-gray-500'
              )}>
                <Icon className="h-6 w-6" />
              </div>
              <div>
                <h3 className="font-semibold">{config?.label}</h3>
                <p className="text-sm text-muted-foreground">{config?.description}</p>
              </div>
            </div>
            <Button onClick={onConnect} disabled={isLoading}>
              {isLoading ? (
                <>
                  <RefreshCw className="mr-2 h-4 w-4 animate-spin" />
                  Connecting...
                </>
              ) : (
                <>
                  <PlusCircle className="mr-2 h-4 w-4" />
                  Connect
                </>
              )}
            </Button>
          </div>
        </CardContent>
      </Card>
    </motion.div>
  );
}

export default function SocialAccountsPage() {
  const [connectingPlatform, setConnectingPlatform] = useState<SocialPlatform | null>(null);
  const { data: accounts, isLoading: isLoadingAccounts } = useSocialAccounts();
  const { data: summary, isLoading: isLoadingSummary } = useSocialAccountsSummary();
  const initiateOAuth = useInitiateOAuth();
  const refreshToken = useRefreshToken();
  const disconnectAccount = useDisconnectAccount();

  const connectedPlatforms = new Set(accounts?.map((a) => a.platform) || []);
  const availablePlatforms: SocialPlatform[] = ['linkedin', 'twitter', 'facebook', 'instagram']
    .filter((p) => !connectedPlatforms.has(p as SocialPlatform)) as SocialPlatform[];

  const handleConnect = async (platform: SocialPlatform) => {
    setConnectingPlatform(platform);
    try {
      await initiateOAuth.mutateAsync({
        platform,
        redirectUri: `${window.location.origin}/distribution/accounts/callback`,
      });
    } finally {
      setConnectingPlatform(null);
    }
  };

  const handleRefreshToken = (accountId: string) => {
    refreshToken.mutate(accountId);
  };

  const handleDisconnect = (accountId: string) => {
    disconnectAccount.mutate(accountId);
  };

  return (
    <div className="space-y-8">
      {/* Page Header */}
      <motion.div
        initial={{ opacity: 0, y: -10 }}
        animate={{ opacity: 1, y: 0 }}
        className="flex flex-col gap-4 md:flex-row md:items-center md:justify-between"
      >
        <div>
          <h1 className="text-3xl font-bold tracking-tight">Social Accounts</h1>
          <p className="text-muted-foreground">
            Connect and manage your social media profiles
          </p>
        </div>
      </motion.div>

      {/* Summary Stats */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.05 }}
        className="grid gap-4 md:grid-cols-4"
      >
        {isLoadingSummary ? (
          Array.from({ length: 4 }).map((_, i) => (
            <Skeleton key={i} className="h-24" />
          ))
        ) : (
          [
            {
              label: 'Connected Accounts',
              value: summary?.activeAccounts || 0,
              total: summary?.totalAccounts || 0,
              icon: Users,
              color: 'text-blue-600',
              bg: 'bg-blue-100',
            },
            {
              label: 'Total Followers',
              value: summary?.totalFollowers || 0,
              icon: TrendingUp,
              color: 'text-emerald-600',
              bg: 'bg-emerald-100',
            },
            {
              label: 'Expiring Soon',
              value: summary?.expiringAccounts || 0,
              icon: AlertTriangle,
              color: 'text-amber-600',
              bg: 'bg-amber-100',
            },
            {
              label: 'Available to Connect',
              value: availablePlatforms.length,
              icon: PlusCircle,
              color: 'text-purple-600',
              bg: 'bg-purple-100',
            },
          ].map((stat) => (
            <Card key={stat.label}>
              <CardContent className="p-4">
                <div className="flex items-center gap-3">
                  <div className={cn('flex h-10 w-10 items-center justify-center rounded-lg', stat.bg)}>
                    <stat.icon className={cn('h-5 w-5', stat.color)} />
                  </div>
                  <div>
                    <p className="text-xs text-muted-foreground">{stat.label}</p>
                    <p className="text-2xl font-bold">
                      {formatNumber(stat.value)}
                      {'total' in stat && (stat.total ?? 0) > 0 && (
                        <span className="text-sm font-normal text-muted-foreground">
                          /{stat.total}
                        </span>
                      )}
                    </p>
                  </div>
                </div>
              </CardContent>
            </Card>
          ))
        )}
      </motion.div>

      {/* Connected Accounts */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.1 }}
      >
        <h2 className="text-lg font-semibold mb-4">Connected Accounts</h2>
        {isLoadingAccounts ? (
          <div className="grid gap-4 md:grid-cols-2">
            {Array.from({ length: 2 }).map((_, i) => (
              <Skeleton key={i} className="h-32" />
            ))}
          </div>
        ) : accounts && accounts.length > 0 ? (
          <div className="grid gap-4 md:grid-cols-2">
            <AnimatePresence mode="popLayout">
              {accounts.map((account) => (
                <AccountCard
                  key={account.id}
                  account={account}
                  onRefreshToken={() => handleRefreshToken(account.id)}
                  onDisconnect={() => handleDisconnect(account.id)}
                />
              ))}
            </AnimatePresence>
          </div>
        ) : (
          <Card className="border-dashed">
            <CardContent className="flex flex-col items-center justify-center py-12">
              <Users className="h-12 w-12 text-muted-foreground mb-4" />
              <h3 className="font-semibold text-lg mb-1">No accounts connected</h3>
              <p className="text-sm text-muted-foreground text-center max-w-sm">
                Connect your social media accounts to start scheduling posts and tracking
                performance.
              </p>
            </CardContent>
          </Card>
        )}
      </motion.div>

      {/* Available Platforms */}
      {availablePlatforms.length > 0 && (
        <motion.div
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          transition={{ delay: 0.15 }}
        >
          <h2 className="text-lg font-semibold mb-4">Connect More Platforms</h2>
          <div className="grid gap-4 md:grid-cols-2">
            {availablePlatforms.map((platform) => (
              <ConnectPlatformCard
                key={platform}
                platform={platform}
                onConnect={() => handleConnect(platform)}
                isLoading={connectingPlatform === platform}
              />
            ))}
          </div>
        </motion.div>
      )}

      {/* Tips */}
      <motion.div
        initial={{ opacity: 0, y: 10 }}
        animate={{ opacity: 1, y: 0 }}
        transition={{ delay: 0.2 }}
      >
        <Card className="bg-gradient-to-r from-blue-50 to-indigo-50 dark:from-blue-950/20 dark:to-indigo-950/20 border-blue-100 dark:border-blue-900">
          <CardHeader className="pb-2">
            <CardTitle className="text-base">Tips for Managing Accounts</CardTitle>
          </CardHeader>
          <CardContent>
            <ul className="text-sm text-muted-foreground space-y-2">
              <li className="flex items-start gap-2">
                <CheckCircle2 className="h-4 w-4 text-blue-600 mt-0.5 flex-shrink-0" />
                <span>Keep tokens refreshed to avoid posting interruptions</span>
              </li>
              <li className="flex items-start gap-2">
                <CheckCircle2 className="h-4 w-4 text-blue-600 mt-0.5 flex-shrink-0" />
                <span>Connect multiple accounts per platform for different brands</span>
              </li>
              <li className="flex items-start gap-2">
                <CheckCircle2 className="h-4 w-4 text-blue-600 mt-0.5 flex-shrink-0" />
                <span>Check account health regularly for optimal performance</span>
              </li>
            </ul>
          </CardContent>
        </Card>
      </motion.div>
    </div>
  );
}
