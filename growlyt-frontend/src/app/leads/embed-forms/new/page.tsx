'use client';

import * as React from 'react';
import { useRouter, useSearchParams } from 'next/navigation';
import { ArrowLeft } from 'lucide-react';
import { Button } from '@/components/ui/button';
import { EmbedFormBuilder } from '@/components/embed-forms';
import type { EmbedForm } from '@/types/unified-sites';

/**
 * Create New Embed Form Page
 */
export default function NewEmbedFormPage() {
  const router = useRouter();
  const searchParams = useSearchParams();
  const siteId = searchParams.get('siteId');

  const handleSave = (form: EmbedForm) => {
    router.push(`/leads/embed-forms/${form.id}`);
  };

  const handleCancel = () => {
    router.push('/leads/embed-forms');
  };

  return (
    <div className="space-y-6">
      {/* Header */}
      <div className="flex items-center gap-4">
        <Button variant="ghost" size="icon" onClick={handleCancel}>
          <ArrowLeft className="h-5 w-5" />
        </Button>
        <div>
          <h1 className="text-2xl font-bold tracking-tight">Create Embed Form</h1>
          <p className="text-muted-foreground">
            Build a new lead capture form to embed on any website
          </p>
        </div>
      </div>

      {/* Form Builder */}
      <EmbedFormBuilder
        externalSiteId={siteId || undefined}
        onSave={handleSave}
        onCancel={handleCancel}
      />
    </div>
  );
}
