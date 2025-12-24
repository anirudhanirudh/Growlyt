'use client';

import * as React from 'react';
import { useParams, useRouter } from 'next/navigation';
import Link from 'next/link';
import { motion } from 'framer-motion';
import { ArrowLeft } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Skeleton } from '@/components/ui/skeleton';
import { DomainManagement } from '@/components/website/domain';
import {
  useWebsite,
  useDomains,
  useAddDomain,
  useVerifyDns,
  useSetPrimaryDomain,
  useRemoveDomain,
} from '@/hooks/website';
import type { DomainConfig } from '@/types/models';
import { toast } from 'sonner';

export default function WebsiteDomainsPage() {
  const params = useParams();
  const router = useRouter();
  const websiteId = params.websiteId as string;

  // Queries
  const { data: website, isLoading: isLoadingWebsite } = useWebsite(websiteId);
  const { data: domains, isLoading: isLoadingDomains, refetch: refetchDomains } = useDomains(websiteId);

  // Mutations
  const addDomain = useAddDomain(websiteId);
  const verifyDns = useVerifyDns(websiteId);
  const setPrimaryDomain = useSetPrimaryDomain(websiteId);
  const removeDomain = useRemoveDomain(websiteId);

  const isLoading = isLoadingWebsite || isLoadingDomains;

  const handleAddDomain = async (domain: string, isPrimary: boolean) => {
    try {
      const result = await addDomain.mutateAsync({ domain, isPrimary });
      refetchDomains();
      return {
        success: true,
        domain: {
          id: result.id,
          dnsRecords: result.dnsRecords,
        },
      };
    } catch (error) {
      return {
        success: false,
        error: (error as Error).message || 'Failed to add domain',
      };
    }
  };

  const handleVerifyDns = async (domainId: string) => {
    try {
      const result = await verifyDns.mutateAsync(domainId);
      refetchDomains();
      return { verified: result.dnsConfigured };
    } catch (error) {
      return { verified: false };
    }
  };

  const handleSetPrimary = async (domain: DomainConfig) => {
    await setPrimaryDomain.mutateAsync(domain.id);
    refetchDomains();
  };

  const handleRemove = async (domain: DomainConfig) => {
    await removeDomain.mutateAsync(domain.id);
    refetchDomains();
  };

  if (isLoading) {
    return <DomainsPageSkeleton />;
  }

  if (!website) {
    return (
      <div className="flex flex-col items-center justify-center h-[calc(100vh-4rem)] text-center">
        <h2 className="text-xl font-semibold mb-2">Website not found</h2>
        <p className="text-muted-foreground mb-4">
          The website you're looking for doesn't exist.
        </p>
        <Button asChild>
          <Link href="/websites">
            <ArrowLeft className="h-4 w-4 mr-2" />
            Back to Websites
          </Link>
        </Button>
      </div>
    );
  }

  return (
    <div className="flex flex-col h-[calc(100vh-4rem)]">
      {/* Header */}
      <motion.div
        initial={{ opacity: 0, y: -10 }}
        animate={{ opacity: 1, y: 0 }}
        className="flex items-center gap-4 px-6 py-4 border-b bg-background"
      >
        <Button variant="ghost" size="sm" asChild>
          <Link href={`/websites/${websiteId}`}>
            <ArrowLeft className="h-4 w-4" />
          </Link>
        </Button>
        <div>
          <h1 className="text-lg font-semibold">{website.name}</h1>
          <p className="text-sm text-muted-foreground">Domain Settings</p>
        </div>
      </motion.div>

      {/* Content */}
      <div className="flex-1 overflow-auto p-6">
        <div className="max-w-3xl mx-auto">
          <DomainManagement
            domains={domains || []}
            onAddDomain={handleAddDomain}
            onVerifyDns={handleVerifyDns}
            onSetPrimary={handleSetPrimary}
            onRemove={handleRemove}
          />
        </div>
      </div>
    </div>
  );
}

function DomainsPageSkeleton() {
  return (
    <div className="flex flex-col h-[calc(100vh-4rem)]">
      <div className="flex items-center gap-4 px-6 py-4 border-b">
        <Skeleton className="h-8 w-8" />
        <div>
          <Skeleton className="h-5 w-48 mb-1" />
          <Skeleton className="h-4 w-32" />
        </div>
      </div>
      <div className="flex-1 p-6">
        <div className="max-w-3xl mx-auto space-y-6">
          <div className="flex items-center justify-between">
            <div>
              <Skeleton className="h-8 w-48 mb-1" />
              <Skeleton className="h-4 w-64" />
            </div>
            <Skeleton className="h-10 w-40" />
          </div>
          <Skeleton className="h-24 w-full rounded-lg" />
          <Skeleton className="h-20 w-full rounded-lg" />
        </div>
      </div>
    </div>
  );
}
