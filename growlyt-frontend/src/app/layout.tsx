import type { Metadata, Viewport } from 'next';
import { ThemeProvider } from '@/components/providers/theme-provider';
import { QueryProvider } from '@/components/providers/query-provider';
import { Toaster } from '@/components/ui/sonner';
import './globals.css';

export const metadata: Metadata = {
  title: {
    default: 'Growlyt - AI-Powered Digital Marketing',
    template: '%s | Growlyt',
  },
  description: 'Your AI-powered digital marketing department in a box. Content, SEO, leads, and analytics - all automated.',
  keywords: ['AI marketing', 'content generation', 'SEO', 'lead generation', 'analytics'],
  authors: [{ name: 'Growlyt' }],
  creator: 'Growlyt',
  publisher: 'Growlyt',
  metadataBase: new URL(process.env.NEXT_PUBLIC_APP_URL || 'http://localhost:3000'),
  openGraph: {
    type: 'website',
    locale: 'en_US',
    url: '/',
    siteName: 'Growlyt',
    title: 'Growlyt - AI-Powered Digital Marketing',
    description: 'Your AI-powered digital marketing department in a box.',
  },
  twitter: {
    card: 'summary_large_image',
    title: 'Growlyt - AI-Powered Digital Marketing',
    description: 'Your AI-powered digital marketing department in a box.',
    creator: '@growlyt',
  },
  robots: {
    index: true,
    follow: true,
  },
  icons: {
    icon: '/favicon.ico',
    shortcut: '/favicon-16x16.png',
    apple: '/apple-touch-icon.png',
  },
  manifest: '/site.webmanifest',
};

export const viewport: Viewport = {
  themeColor: [
    { media: '(prefers-color-scheme: light)', color: '#ffffff' },
    { media: '(prefers-color-scheme: dark)', color: '#0c0a09' },
  ],
  width: 'device-width',
  initialScale: 1,
  maximumScale: 1,
};

export default function RootLayout({
  children,
}: {
  children: React.ReactNode;
}) {
  return (
    <html lang="en" suppressHydrationWarning>
      <body className="min-h-screen bg-background font-sans antialiased" suppressHydrationWarning>
        <ThemeProvider
          attribute="class"
          defaultTheme="system"
          enableSystem
          disableTransitionOnChange
        >
          <QueryProvider>
            {children}
            <Toaster />
          </QueryProvider>
        </ThemeProvider>
      </body>
    </html>
  );
}
