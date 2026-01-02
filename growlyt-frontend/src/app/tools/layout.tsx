import { Metadata } from 'next';

export const metadata: Metadata = {
  title: 'Free SEO Tools | Growlyt',
  description: 'Free SEO tools to help you analyze and improve your content. No signup required.',
};

export default function ToolsLayout({
  children,
}: {
  children: React.ReactNode;
}) {
  return (
    <div className="min-h-screen bg-gradient-to-b from-background to-muted/30">
      {children}
    </div>
  );
}
