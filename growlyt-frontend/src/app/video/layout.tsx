'use client';

import { PageLayout } from '@/components/layouts/page-layout';

interface VideoLayoutProps {
  children: React.ReactNode;
}

export default function VideoLayout({ children }: VideoLayoutProps) {
  return <>{children}</>;
}
