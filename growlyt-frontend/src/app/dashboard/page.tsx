'use client';

import { useRouter } from 'next/navigation';
import {
  BarChart3,
  FileText,
  Users,
  TrendingUp,
  Globe,
  Search,
  Zap,
  Target,
} from 'lucide-react';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Button } from '@/components/ui/button';
import { PageLayout } from '@/components/layouts/page-layout';
import { StatCard, StatCardGrid } from '@/components/ui/stat-card';

export default function DashboardPage() {
  const router = useRouter();

  const stats = [
    {
      title: 'Total Visitors',
      value: '24,521',
      change: { value: 12.5, trend: 'up' as const, label: 'from last month' },
      icon: BarChart3,
    },
    {
      title: 'Content Published',
      value: '156',
      change: { value: 8.2, trend: 'up' as const, label: 'from last month' },
      icon: FileText,
    },
    {
      title: 'Leads Captured',
      value: '2,341',
      change: { value: 18.7, trend: 'up' as const, label: 'from last month' },
      icon: Users,
      variant: 'success' as const,
    },
    {
      title: 'Conversion Rate',
      value: '3.2%',
      change: { value: 2.1, trend: 'down' as const, label: 'from last month' },
      icon: TrendingUp,
      variant: 'warning' as const,
    },
  ];

  const quickActions = [
    { label: 'Create Website', icon: Globe, href: '/websites/new' },
    { label: 'Write Content', icon: FileText, href: '/content/create' },
    { label: 'Run SEO Audit', icon: Search, href: '/seo/audits' },
    { label: 'View Analytics', icon: BarChart3, href: '/analytics' },
  ];

  return (
    <PageLayout
      title="Dashboard"
      description="Welcome back! Here's an overview of your marketing performance."
      actions={
        <>
          <Button variant="outline">Download Report</Button>
          <Button onClick={() => router.push('/content/create')}>Create Content</Button>
        </>
      }
    >
      {/* Stats grid */}
      <StatCardGrid columns={4}>
        {stats.map((stat) => (
          <StatCard
            key={stat.title}
            title={stat.title}
            value={stat.value}
            change={stat.change}
            icon={stat.icon}
            variant={stat.variant}
          />
        ))}
      </StatCardGrid>

      {/* Quick Actions */}
      <div className="grid gap-4 md:grid-cols-4 mt-6">
        {quickActions.map((action) => (
          <Card
            key={action.label}
            variant="interactive"
            className="group"
            onClick={() => router.push(action.href)}
          >
            <CardContent className="flex items-center gap-4 p-4">
              <div className="p-3 rounded-lg bg-primary/10 group-hover:bg-primary/20 transition-colors">
                <action.icon className="h-5 w-5 text-primary" />
              </div>
              <span className="font-medium">{action.label}</span>
            </CardContent>
          </Card>
        ))}
      </div>

      {/* Charts section */}
      <div className="grid gap-6 md:grid-cols-2 mt-6">
        <Card>
          <CardHeader>
            <CardTitle className="text-lg">Traffic Overview</CardTitle>
            <CardDescription>
              Your website traffic over the last 30 days
            </CardDescription>
          </CardHeader>
          <CardContent>
            <div className="h-64 flex items-center justify-center text-muted-foreground">
              <div className="text-center">
                <BarChart3 className="h-12 w-12 mx-auto mb-2 opacity-50" />
                <p className="text-sm">Traffic chart will appear here</p>
              </div>
            </div>
          </CardContent>
        </Card>

        <Card>
          <CardHeader>
            <CardTitle className="text-lg">Lead Sources</CardTitle>
            <CardDescription>
              Where your leads are coming from
            </CardDescription>
          </CardHeader>
          <CardContent>
            <div className="h-64 flex items-center justify-center text-muted-foreground">
              <div className="text-center">
                <Users className="h-12 w-12 mx-auto mb-2 opacity-50" />
                <p className="text-sm">Lead sources chart will appear here</p>
              </div>
            </div>
          </CardContent>
        </Card>
      </div>

      {/* Recent activity */}
      <Card className="mt-6">
        <CardHeader>
          <CardTitle className="text-lg">Recent Activity</CardTitle>
          <CardDescription>
            Latest actions and updates across your sites
          </CardDescription>
        </CardHeader>
        <CardContent>
          <div className="space-y-4">
            {[
              { title: 'New blog post published', desc: '"10 Tips for Better SEO" - 2 hours ago', icon: FileText },
              { title: 'Lead captured', desc: 'john@example.com - 3 hours ago', icon: Users },
              { title: 'SEO audit completed', desc: 'Main website - 5 hours ago', icon: Search },
              { title: 'CRO test started', desc: 'Homepage hero variant - 1 day ago', icon: Zap },
              { title: 'Competitor update', desc: 'New keyword ranking detected - 2 days ago', icon: Target },
            ].map((item, index) => (
              <div
                key={index}
                className="flex items-center gap-4 py-3 border-b last:border-0"
              >
                <div className="h-10 w-10 rounded-full bg-muted flex items-center justify-center">
                  <item.icon className="h-5 w-5 text-muted-foreground" />
                </div>
                <div className="flex-1 min-w-0">
                  <p className="text-sm font-medium truncate">{item.title}</p>
                  <p className="text-xs text-muted-foreground truncate">
                    {item.desc}
                  </p>
                </div>
                <Button variant="ghost" size="sm">
                  View
                </Button>
              </div>
            ))}
          </div>
        </CardContent>
      </Card>
    </PageLayout>
  );
}
