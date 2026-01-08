'use client';

import * as React from 'react';
import { Suspense } from 'react';
import { useRouter } from 'next/navigation';
import { SocialPublishingHub } from '@/components/social';
import { Skeleton } from '@/components/ui/skeleton';

function SocialHubContent() {
  const router = useRouter();

  const handleCreatePost = () => {
    router.push('/distribution/compose');
  };

  return <SocialPublishingHub onCreatePost={handleCreatePost} />;
}

function SocialHubSkeleton() {
  return (
    <div className="space-y-6">
      <div className="flex justify-between items-center">
        <div>
          <Skeleton className="h-8 w-64 mb-2" />
          <Skeleton className="h-4 w-96" />
        </div>
        <Skeleton className="h-10 w-32" />
      </div>
      <div className="grid gap-4 md:grid-cols-4">
        {Array.from({ length: 4 }).map((_, i) => (
          <Skeleton key={i} className="h-24" />
        ))}
      </div>
      <Skeleton className="h-64" />
    </div>
  );
}

/**
 * Social Publishing Hub Page
 */
export default function SocialHubPage() {
  return (
    <Suspense fallback={<SocialHubSkeleton />}>
      <SocialHubContent />
    </Suspense>
  );
}
