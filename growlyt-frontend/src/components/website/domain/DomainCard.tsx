'use client';

import * as React from 'react';
import { motion } from 'framer-motion';
import {
  Globe,
  Lock,
  Shield,
  ShieldCheck,
  ShieldAlert,
  ShieldOff,
  Star,
  MoreVertical,
  Trash2,
  RefreshCcw,
  CheckCircle2,
  XCircle,
  Clock,
  Loader2,
} from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Badge } from '@/components/ui/badge';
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
import type { DomainConfig, SslStatus } from '@/types/models';
import { cn } from '@/lib/utils';

interface DomainCardProps {
  domain: DomainConfig;
  onVerifyDns: (domain: DomainConfig) => Promise<void>;
  onSetPrimary: (domain: DomainConfig) => Promise<void>;
  onRemove: (domain: DomainConfig) => Promise<void>;
  isVerifying?: boolean;
  isSettingPrimary?: boolean;
  isRemoving?: boolean;
}

function getSslStatusIcon(status: SslStatus) {
  switch (status) {
    case 'ACTIVE':
      return ShieldCheck;
    case 'PROVISIONING':
      return Shield;
    case 'EXPIRED':
      return ShieldAlert;
    case 'FAILED':
      return ShieldOff;
    default:
      return Shield;
  }
}

function getSslStatusColor(status: SslStatus) {
  switch (status) {
    case 'ACTIVE':
      return 'text-green-600';
    case 'PROVISIONING':
      return 'text-yellow-600';
    case 'EXPIRED':
    case 'FAILED':
      return 'text-red-600';
    default:
      return 'text-muted-foreground';
  }
}

function getSslStatusText(status: SslStatus, expiresAt?: string) {
  switch (status) {
    case 'ACTIVE':
      return expiresAt
        ? `SSL Active (expires ${new Date(expiresAt).toLocaleDateString()})`
        : 'SSL Active';
    case 'PROVISIONING':
      return 'SSL Provisioning...';
    case 'EXPIRED':
      return 'SSL Expired';
    case 'FAILED':
      return 'SSL Failed';
    default:
      return 'SSL Pending';
  }
}

export function DomainCard({
  domain,
  onVerifyDns,
  onSetPrimary,
  onRemove,
  isVerifying = false,
  isSettingPrimary = false,
  isRemoving = false,
}: DomainCardProps) {
  const [showDeleteDialog, setShowDeleteDialog] = React.useState(false);

  const SslIcon = getSslStatusIcon(domain.sslStatus);
  const sslColor = getSslStatusColor(domain.sslStatus);
  const isSubdomain = domain.domainType === 'SUBDOMAIN';
  const needsDnsVerification = !domain.dnsConfigured && !isSubdomain;

  const handleVerifyDns = async () => {
    await onVerifyDns(domain);
  };

  const handleSetPrimary = async () => {
    await onSetPrimary(domain);
  };

  const handleRemove = async () => {
    await onRemove(domain);
    setShowDeleteDialog(false);
  };

  return (
    <motion.div
      initial={{ opacity: 0, y: 10 }}
      animate={{ opacity: 1, y: 0 }}
      className={cn(
        'p-4 rounded-lg border bg-card',
        domain.isPrimary && 'ring-2 ring-primary'
      )}
    >
      <div className="flex items-start justify-between">
        <div className="flex items-start gap-3">
          <div
            className={cn(
              'h-10 w-10 rounded-full flex items-center justify-center',
              domain.isPrimary ? 'bg-primary/10' : 'bg-muted'
            )}
          >
            <Globe
              className={cn('h-5 w-5', domain.isPrimary ? 'text-primary' : 'text-muted-foreground')}
            />
          </div>

          <div>
            <div className="flex items-center gap-2">
              <span className="font-semibold">{domain.domain}</span>
              {domain.isPrimary && (
                <Badge variant="default" className="gap-1">
                  <Star className="h-3 w-3" />
                  Primary
                </Badge>
              )}
              {isSubdomain && (
                <Badge variant="secondary">Growlyt subdomain</Badge>
              )}
            </div>

            <div className="flex items-center gap-4 mt-1 text-sm text-muted-foreground">
              {/* SSL Status */}
              <div className={cn('flex items-center gap-1', sslColor)}>
                <SslIcon className="h-4 w-4" />
                <span>{getSslStatusText(domain.sslStatus, domain.sslExpiresAt)}</span>
              </div>

              {/* DNS Status */}
              {!isSubdomain && (
                <div className="flex items-center gap-1">
                  {domain.dnsConfigured ? (
                    <>
                      <CheckCircle2 className="h-4 w-4 text-green-600" />
                      <span className="text-green-600">DNS Verified</span>
                    </>
                  ) : (
                    <>
                      <Clock className="h-4 w-4 text-yellow-600" />
                      <span className="text-yellow-600">DNS Pending</span>
                    </>
                  )}
                </div>
              )}
            </div>
          </div>
        </div>

        {/* Actions */}
        <div className="flex items-center gap-2">
          {needsDnsVerification && (
            <Button
              variant="outline"
              size="sm"
              onClick={handleVerifyDns}
              disabled={isVerifying}
            >
              {isVerifying ? (
                <Loader2 className="h-4 w-4 animate-spin" />
              ) : (
                <>
                  <RefreshCcw className="h-4 w-4 mr-1" />
                  Verify DNS
                </>
              )}
            </Button>
          )}

          <DropdownMenu>
            <DropdownMenuTrigger asChild>
              <Button variant="ghost" size="icon" className="h-8 w-8">
                <MoreVertical className="h-4 w-4" />
              </Button>
            </DropdownMenuTrigger>
            <DropdownMenuContent align="end">
              {!domain.isPrimary && domain.dnsConfigured && (
                <DropdownMenuItem
                  onClick={handleSetPrimary}
                  disabled={isSettingPrimary}
                >
                  <Star className="h-4 w-4 mr-2" />
                  Set as Primary
                </DropdownMenuItem>
              )}
              {!domain.isPrimary && (
                <>
                  <DropdownMenuSeparator />
                  <DropdownMenuItem
                    className="text-destructive focus:text-destructive"
                    onClick={() => setShowDeleteDialog(true)}
                  >
                    <Trash2 className="h-4 w-4 mr-2" />
                    Remove Domain
                  </DropdownMenuItem>
                </>
              )}
            </DropdownMenuContent>
          </DropdownMenu>
        </div>
      </div>

      {/* DNS Records (if pending) */}
      {needsDnsVerification && domain.dnsRecords && domain.dnsRecords.length > 0 && (
        <div className="mt-4 pt-4 border-t">
          <p className="text-sm font-medium mb-2">Required DNS Records:</p>
          <div className="space-y-2">
            {domain.dnsRecords.map((record, index) => (
              <DnsRecordDisplay key={index} record={record} />
            ))}
          </div>
        </div>
      )}

      {/* Delete Dialog */}
      <AlertDialog open={showDeleteDialog} onOpenChange={setShowDeleteDialog}>
        <AlertDialogContent>
          <AlertDialogHeader>
            <AlertDialogTitle>Remove Domain</AlertDialogTitle>
            <AlertDialogDescription>
              Are you sure you want to remove <strong>{domain.domain}</strong>?
              {domain.sslStatus === 'ACTIVE' && (
                <> The SSL certificate will be revoked.</>
              )}
            </AlertDialogDescription>
          </AlertDialogHeader>
          <AlertDialogFooter>
            <AlertDialogCancel>Cancel</AlertDialogCancel>
            <AlertDialogAction
              onClick={handleRemove}
              className="bg-destructive text-destructive-foreground hover:bg-destructive/90"
              disabled={isRemoving}
            >
              {isRemoving ? (
                <>
                  <Loader2 className="h-4 w-4 mr-2 animate-spin" />
                  Removing...
                </>
              ) : (
                'Remove'
              )}
            </AlertDialogAction>
          </AlertDialogFooter>
        </AlertDialogContent>
      </AlertDialog>
    </motion.div>
  );
}

interface DnsRecordDisplayProps {
  record: {
    type: string;
    name: string;
    value: string;
    status: 'PENDING' | 'VERIFIED' | 'FAILED';
  };
}

function DnsRecordDisplay({ record }: DnsRecordDisplayProps) {
  const [copied, setCopied] = React.useState(false);

  const handleCopy = (text: string) => {
    navigator.clipboard.writeText(text);
    setCopied(true);
    setTimeout(() => setCopied(false), 2000);
  };

  return (
    <div className="p-3 rounded bg-muted/50 text-sm font-mono">
      <div className="grid grid-cols-3 gap-2">
        <div>
          <span className="text-xs text-muted-foreground block">Type</span>
          <span>{record.type}</span>
        </div>
        <div>
          <span className="text-xs text-muted-foreground block">Name</span>
          <span>{record.name}</span>
        </div>
        <div className="flex items-start justify-between">
          <div>
            <span className="text-xs text-muted-foreground block">Value</span>
            <span className="break-all">{record.value}</span>
          </div>
          <Button
            variant="ghost"
            size="sm"
            className="h-6 px-2 text-xs"
            onClick={() => handleCopy(record.value)}
          >
            {copied ? 'Copied' : 'Copy'}
          </Button>
        </div>
      </div>
      <div className="mt-2 flex items-center gap-1 text-xs">
        {record.status === 'VERIFIED' ? (
          <>
            <CheckCircle2 className="h-3 w-3 text-green-600" />
            <span className="text-green-600">Verified</span>
          </>
        ) : record.status === 'FAILED' ? (
          <>
            <XCircle className="h-3 w-3 text-red-600" />
            <span className="text-red-600">Not Found</span>
          </>
        ) : (
          <>
            <Clock className="h-3 w-3 text-yellow-600" />
            <span className="text-yellow-600">Pending</span>
          </>
        )}
      </div>
    </div>
  );
}
