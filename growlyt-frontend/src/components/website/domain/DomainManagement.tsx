'use client';

import * as React from 'react';
import { motion } from 'framer-motion';
import { Plus, Globe, Loader2 } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Skeleton } from '@/components/ui/skeleton';
import { DomainCard } from './DomainCard';
import { AddDomainModal } from './AddDomainModal';
import type { DomainConfig } from '@/types/models';
import { cn } from '@/lib/utils';

interface DomainManagementProps {
  domains: DomainConfig[];
  isLoading?: boolean;
  onAddDomain: (domain: string, isPrimary: boolean) => Promise<{
    success: boolean;
    domain?: {
      id: string;
      dnsRecords: { type: string; name: string; value: string; status: string }[];
    };
    error?: string;
  }>;
  onVerifyDns: (domainId: string) => Promise<{ verified: boolean }>;
  onSetPrimary: (domain: DomainConfig) => Promise<void>;
  onRemove: (domain: DomainConfig) => Promise<void>;
  className?: string;
}

export function DomainManagement({
  domains,
  isLoading = false,
  onAddDomain,
  onVerifyDns,
  onSetPrimary,
  onRemove,
  className,
}: DomainManagementProps) {
  const [showAddModal, setShowAddModal] = React.useState(false);
  const [verifyingDomainId, setVerifyingDomainId] = React.useState<string | null>(null);
  const [settingPrimaryId, setSettingPrimaryId] = React.useState<string | null>(null);
  const [removingDomainId, setRemovingDomainId] = React.useState<string | null>(null);

  // Separate primary and other domains
  const primaryDomain = domains.find((d) => d.isPrimary);
  const otherDomains = domains.filter((d) => !d.isPrimary);

  const handleVerifyDns = async (domain: DomainConfig) => {
    setVerifyingDomainId(domain.id);
    try {
      await onVerifyDns(domain.id);
    } finally {
      setVerifyingDomainId(null);
    }
  };

  const handleSetPrimary = async (domain: DomainConfig) => {
    setSettingPrimaryId(domain.id);
    try {
      await onSetPrimary(domain);
    } finally {
      setSettingPrimaryId(null);
    }
  };

  const handleRemove = async (domain: DomainConfig) => {
    setRemovingDomainId(domain.id);
    try {
      await onRemove(domain);
    } finally {
      setRemovingDomainId(null);
    }
  };

  const handleAddDomain = async (domain: string, isPrimary: boolean) => {
    return onAddDomain(domain, isPrimary);
  };

  const handleVerifyDnsFromModal = async (domainId: string) => {
    const result = await onVerifyDns(domainId);
    return { verified: result.verified };
  };

  if (isLoading) {
    return <DomainManagementSkeleton />;
  }

  return (
    <div className={cn('space-y-6', className)}>
      {/* Header */}
      <div className="flex items-center justify-between">
        <div>
          <h2 className="text-2xl font-bold tracking-tight">Domain Settings</h2>
          <p className="text-sm text-muted-foreground">
            Manage custom domains for your website
          </p>
        </div>
        <Button onClick={() => setShowAddModal(true)}>
          <Plus className="h-4 w-4 mr-2" />
          Add Custom Domain
        </Button>
      </div>

      {/* Primary Domain */}
      {primaryDomain && (
        <div className="space-y-2">
          <h3 className="text-sm font-medium text-muted-foreground">Primary Domain</h3>
          <DomainCard
            domain={primaryDomain}
            onVerifyDns={handleVerifyDns}
            onSetPrimary={handleSetPrimary}
            onRemove={handleRemove}
            isVerifying={verifyingDomainId === primaryDomain.id}
            isSettingPrimary={settingPrimaryId === primaryDomain.id}
            isRemoving={removingDomainId === primaryDomain.id}
          />
        </div>
      )}

      {/* Other Domains */}
      {otherDomains.length > 0 && (
        <div className="space-y-2">
          <h3 className="text-sm font-medium text-muted-foreground">
            Additional Domains
          </h3>
          <div className="space-y-3">
            {otherDomains.map((domain) => (
              <DomainCard
                key={domain.id}
                domain={domain}
                onVerifyDns={handleVerifyDns}
                onSetPrimary={handleSetPrimary}
                onRemove={handleRemove}
                isVerifying={verifyingDomainId === domain.id}
                isSettingPrimary={settingPrimaryId === domain.id}
                isRemoving={removingDomainId === domain.id}
              />
            ))}
          </div>
        </div>
      )}

      {/* Empty State */}
      {domains.length === 0 && (
        <motion.div
          initial={{ opacity: 0, y: 10 }}
          animate={{ opacity: 1, y: 0 }}
          className="flex flex-col items-center justify-center py-16 text-center"
        >
          <div className="h-16 w-16 rounded-full bg-muted flex items-center justify-center mb-4">
            <Globe className="h-8 w-8 text-muted-foreground" />
          </div>
          <h3 className="font-semibold text-lg mb-2">No domains configured</h3>
          <p className="text-sm text-muted-foreground max-w-sm mb-6">
            Add a custom domain to make your website accessible at your own URL.
          </p>
          <Button onClick={() => setShowAddModal(true)}>
            <Plus className="h-4 w-4 mr-2" />
            Add Custom Domain
          </Button>
        </motion.div>
      )}

      {/* Add Domain Modal */}
      <AddDomainModal
        isOpen={showAddModal}
        onClose={() => setShowAddModal(false)}
        onAddDomain={handleAddDomain}
        onVerifyDns={handleVerifyDnsFromModal}
      />
    </div>
  );
}

function DomainManagementSkeleton() {
  return (
    <div className="space-y-6">
      <div className="flex items-center justify-between">
        <div>
          <Skeleton className="h-8 w-48 mb-1" />
          <Skeleton className="h-4 w-64" />
        </div>
        <Skeleton className="h-10 w-40" />
      </div>

      <div className="space-y-2">
        <Skeleton className="h-4 w-32" />
        <Skeleton className="h-24 w-full rounded-lg" />
      </div>

      <div className="space-y-2">
        <Skeleton className="h-4 w-40" />
        <Skeleton className="h-20 w-full rounded-lg" />
      </div>
    </div>
  );
}
