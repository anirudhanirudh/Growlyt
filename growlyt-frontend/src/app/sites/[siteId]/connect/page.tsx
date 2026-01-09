'use client';

import * as React from 'react';
import { useParams, useRouter } from 'next/navigation';
import { ArrowLeft, Plug2 } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { Skeleton } from '@/components/ui/skeleton';
import { CmsConnectionWizard } from '@/components/sites';
import { useUnifiedSite } from '@/lib/hooks/useUnifiedSites';

/**
 * CMS Connection Page
 *
 * Dedicated page for connecting CMS to external sites.
 * Opens the CmsConnectionWizard in a full-page context.
 */
export default function ConnectCmsPage() {
  const params = useParams();
  const router = useRouter();
  const siteId = params.siteId as string;

  const { data: site, isLoading, error } = useUnifiedSite(siteId);
  const [wizardOpen, setWizardOpen] = React.useState(true);

  // Handle wizard close
  const handleWizardClose = (open: boolean) => {
    if (!open) {
      router.push('/sites');
    }
  };

  // Handle success
  const handleSuccess = () => {
    router.push('/sites');
  };

  if (isLoading) {
    return (
      <div className="container max-w-lg py-12">
        <Skeleton className="h-8 w-48 mb-4" />
        <Skeleton className="h-64 w-full" />
      </div>
    );
  }

  if (error || !site) {
    return (
      <div className="container max-w-lg py-12 text-center">
        <h1 className="text-xl font-semibold mb-2">Site Not Found</h1>
        <p className="text-muted-foreground mb-4">
          The site you are trying to connect does not exist.
        </p>
        <Button onClick={() => router.push('/sites')}>
          <ArrowLeft className="h-4 w-4 mr-2" />
          Back to Sites
        </Button>
      </div>
    );
  }

  if (site.hostingType !== 'EXTERNAL') {
    return (
      <div className="container max-w-lg py-12 text-center">
        <h1 className="text-xl font-semibold mb-2">Not an External Site</h1>
        <p className="text-muted-foreground mb-4">
          CMS connection is only available for external sites.
        </p>
        <Button onClick={() => router.push('/sites')}>
          <ArrowLeft className="h-4 w-4 mr-2" />
          Back to Sites
        </Button>
      </div>
    );
  }

  return (
    <>
      {/* Background content */}
      <div className="container max-w-lg py-12 text-center">
        <div className="flex justify-center mb-4">
          <div className="h-16 w-16 rounded-full bg-primary/10 flex items-center justify-center">
            <Plug2 className="h-8 w-8 text-primary" />
          </div>
        </div>
        <h1 className="text-xl font-semibold mb-2">Connect CMS</h1>
        <p className="text-muted-foreground">
          Setting up connection for {site.name}...
        </p>
      </div>

      {/* CMS Connection Wizard */}
      <CmsConnectionWizard
        open={wizardOpen}
        onOpenChange={handleWizardClose}
        site={site}
        onSuccess={handleSuccess}
      />
    </>
  );
}
